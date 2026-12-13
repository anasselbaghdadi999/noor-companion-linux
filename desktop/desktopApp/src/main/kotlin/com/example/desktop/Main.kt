package com.example.desktop

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.core.NourLog
import com.example.desktop.platform.NourAudio
import com.example.desktop.platform.NourDaemon
import com.example.desktop.platform.Notifier
import com.example.desktop.platform.nova.NovaRadio
import com.example.desktop.platform.PrayerScheduler
import com.example.desktop.ui.NoorApp
import com.example.desktop.ui.nova.NovaIslandWindow
import com.example.platform.SettingsStore
import com.example.platform.XdgPaths
import kotlinx.coroutines.delay
import javax.swing.JFrame

/** Single source of truth for the application version. */
internal const val APP_VERSION = "2.8.1"

fun main(args: Array<String>) {
    when {
        args.any { it == "--daemon" } -> {
            kotlin.system.exitProcess(NourDaemon.run())
        }
        args.any { it == "--version" || it == "-v" } -> {
            println("Nour Companion $APP_VERSION (Linux amd64)")
            return
        }
        args.any { it == "--help" || it == "-h" } -> {
            println(
                """
                Nour Companion $APP_VERSION — رفيقك اليومي
                Usage: nour-companion [--daemon] [--version] [--help]

                  --daemon        run the prayer/khatmah reminder daemon without a window
                  --screen=ROUTE  open a specific screen (quran, prayer, azkar, ...)
                  --surah=N       open the Quran reader at surah N
                  --version       print the version and exit
                  --help          show this message
                """.trimIndent()
            )
            return
        }
    }

    val paths = XdgPaths.default()
    paths.ensureDirectories()
    val store = SettingsStore(paths)
    val cliSurah = args.firstOrNull { it.startsWith("--surah=") }?.substringAfter("=")?.toIntOrNull()
    val cliScreen = args.firstOrNull { it.startsWith("--screen=") }?.substringAfter("=")
        ?.let { route -> DesktopScreen.entries.firstOrNull { it.route == route } }
    val initialScreen = when {
        cliScreen != null -> cliScreen
        cliSurah != null -> DesktopScreen.QURAN
        else -> DesktopScreen.DASHBOARD
    }
    val state = DesktopState(paths, store, initialScreen, cliSurah)
    PrayerScheduler.cleanupMarkers(paths)

    application {
        var mainVisible by remember { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            MainWindowRegistry.onRequestShow = { mainVisible = true }
        }
        val windowState = rememberWindowState(
            size = DpSize(1320.dp, 720.dp),
            position = WindowPosition(Alignment.Center)
        )

        Window(
            onCloseRequest = {
                if (state.snapshot.novaIslandEnabled) {
                    // Keep the process and the island alive in the background.
                    mainVisible = false
                } else {
                    NourAudio.stop()
                    exitApplication()
                }
            },
            visible = mainVisible,
            state = windowState,
            title = "نور — Nour Companion",
            onKeyEvent = { event -> handleShortcut(event, state, ::exitApplication) }
        ) {
            LaunchedEffect(Unit) { MainWindowRegistry.window = window }
            window.minimumSize = java.awt.Dimension(1000, 600)
            runCatching {
                javaClass.getResourceAsStream("/icons/nour-256.png")?.use { stream ->
                    window.iconImage = javax.imageio.ImageIO.read(stream)
                }
            }.onFailure { NourLog.warn("Main.windowIcon", it) }
            SchedulerLoop(state)
            NoorApp(state)
        }

        // A separate always-on-top window: it keeps running while the main window is minimised,
        // hidden or closed, so reminders and the docked arrow stay available.
        if (state.snapshot.novaIslandEnabled) {
            NovaIslandWindow(state) {
                if (!mainVisible) {
                    NourAudio.stop()
                    exitApplication()
                }
            }
        }
    }
}

private fun handleShortcut(
    event: KeyEvent,
    state: DesktopState,
    exit: () -> Unit
): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    if (event.isCtrlPressed) {
        when (event.key) {
            Key.Q -> {
                NourAudio.stop()
                exit()
                return true
            }
            Key.F -> {
                state.navigate(DesktopScreen.QURAN)
                state.searchFocusRequest++
                return true
            }
            Key.Comma -> {
                state.navigate(DesktopScreen.SETTINGS)
                return true
            }
            Key.Equals, Key.Plus -> {
                state.bumpQuranFont(1)
                return true
            }
            Key.Minus -> {
                state.bumpQuranFont(-1)
                return true
            }
            Key.One -> return navigateIndex(state, 0)
            Key.Two -> return navigateIndex(state, 1)
            Key.Three -> return navigateIndex(state, 2)
            Key.Four -> return navigateIndex(state, 3)
            Key.Five -> return navigateIndex(state, 4)
            Key.Six -> return navigateIndex(state, 5)
            Key.Seven -> return navigateIndex(state, 6)
            Key.Eight -> return navigateIndex(state, 7)
            Key.Nine -> return navigateIndex(state, 8)
            Key.Zero -> return navigateIndex(state, 9)
            else -> return false
        }
    }
    if (event.key == Key.Escape && state.quranReaderActive) {
        state.closeSurah()
        return true
    }
    if (event.key == Key.F11) {
        val window = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
            .activeWindow ?: return false
        if (window is JFrame) {
            window.extendedState = if (window.extendedState and JFrame.MAXIMIZED_BOTH != 0) {
                JFrame.NORMAL
            } else {
                JFrame.MAXIMIZED_BOTH
            }
            return true
        }
    }
    return false
}

private fun navigateIndex(state: DesktopState, index: Int): Boolean {
    val screen = DesktopScreen.entries.getOrNull(index) ?: return false
    state.navigate(screen)
    return true
}

@androidx.compose.runtime.Composable
private fun SchedulerLoop(state: DesktopState) {
    LaunchedEffect(state.snapshot.prayerNotificationsEnabled, state.snapshot.userLatitude, state.snapshot.userLongitude) {
        while (true) {
            runCatching {
                PrayerScheduler.runOnce(state.paths, state.snapshot) { event ->
                    Notifier.send(event, state.paths)
                    if (event.isAdhan) NovaRadio.pauseForPrayer()
                    val custom = event.customAudioPath
                    if (custom != null) NourAudio.playFile(java.io.File(custom), event.title, isAdhan = true)
                    else event.audioFile?.let { file ->
                        NourAudio.playBundled(state.paths, file, event.title)
                    }
                }
            }.onFailure { NourLog.warn("Main.schedulerLoop", it) }
            delay(20_000)
        }
    }
}
