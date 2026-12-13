package com.example.desktop.ui.nova

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.data.azkar.ZikrItem
import com.example.data.prayer.PrayerItem
import com.example.data.prayer.PrayerScheduleService
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.sebha.SebhaPhrases
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.MainWindowRegistry
import com.example.desktop.platform.nova.NovaDownloads
import com.example.desktop.platform.nova.NovaMedia
import com.example.desktop.platform.nova.NovaRadio
import com.example.desktop.platform.nova.NovaSystem
import com.example.desktop.platform.nova.NovaTimer
import com.example.desktop.ui.formatClock
import com.example.desktop.ui.formatGregorianLong
import com.example.desktop.ui.formatTime
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.AmiriFontFamily
import com.example.desktop.ui.theme.CairoFontFamily
import com.example.desktop.ui.theme.NoorDesktopTheme
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.state.AppThemeMode
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.RecentAdhanRed
import java.awt.MouseInfo
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/* -------------------------------------------------------------------------------------------------
 * Nova Island, adapted for Nour Companion on Linux.
 *
 * The original Nova Island (Windows/Electron + Rust) is a glass capsule at the top of the screen:
 * it idles as a slim pill, springs open on hover, shows dhikr/du'a reminders and warns before the
 * adhan.  This port keeps that behaviour in a separate always-on-top Compose window so it survives
 * minimising the main application.  Everything Windows-specific (media sessions, IDM downloads,
 * taskbar/WebView2, full-screen detection) has been left out.
 * ------------------------------------------------------------------------------------------------- */

/* Sizes taken from the original Nova Island CSS: idle 236x32, peek 400x78,
 * expanded 548x232. The docked arrow replaces the idle pill. */
private val DockedSize = DpSize(44.dp, 34.dp)
private val IdleSize = DpSize(400.dp, 78.dp)
private val ExpandedSize = DpSize(548.dp, 232.dp)
private val NoticeSize = DpSize(400.dp, 118.dp)
private val MiniSize = DpSize(360.dp, 68.dp)

/** Original Nova accent (rgb 140,200,255). */
private val IslandAccent = Color(0xFF8CC8FF)

private const val NOTICE_DURATION_MS = 26_000L

private enum class IslandMode { DOCKED, IDLE, EXPANDED, NOTICE, MINI }

private data class IslandDhikr(
    val text: String,
    val reference: String,
    val kind: IslandDhikrKind,
    val category: AzkarCategory? = null
)

private enum class IslandDhikrKind { DHIKR, DUA, AYAH }

private data class DhikrReminder(val item: IslandDhikr, val accent: Color)

private data class PrayerNotice(
    val prayerName: String,
    val time: String,
    val title: String,
    val detail: String,
    val adhan: Boolean
)

@Composable
fun NovaIslandWindow(state: DesktopState, onIslandClosed: () -> Unit = {}) {
    val snapshot = state.snapshot
    val language = state.language

    val hoverSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val hoveredNow by rememberUpdatedState(hovered)
    var dropped by remember { mutableStateOf(false) }
    var miniPlayer by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(IslandTab.MEDIA) }

    var dhikrReminder by remember { mutableStateOf<DhikrReminder?>(null) }
    var dhikrDuration by remember { mutableLongStateOf(NOTICE_DURATION_MS) }
    var dhikrRemaining by remember { mutableLongStateOf(NOTICE_DURATION_MS) }
    var prayerNotice by remember { mutableStateOf<PrayerNotice?>(null) }
    var handledPreview by remember { mutableIntStateOf(state.novaIslandPreviewRequest) }

    val now = com.example.desktop.ui.rememberNow()
    val schedule = remember(snapshot, now / 60_000L) {
        runCatching {
            state.schedule(Calendar.getInstance().apply { timeInMillis = now })
        }.getOrNull()
    }
    val next = remember(schedule, now / 1_000L) {
        runCatching {
            schedule?.let {
                PrayerTimesCalculator.calculateNextPrayer(
                    it.prayers,
                    Calendar.getInstance().apply { timeInMillis = now }
                )
            }
        }.getOrNull()
    }

    val dhikrPool = remember(language) { buildDhikrPool(language) }
    var dhikrBag by remember { mutableStateOf<List<IslandDhikr>>(emptyList()) }
    var shownDhikr by remember { mutableStateOf(dhikrPool.firstOrNull()) }

    fun drawDhikr(): IslandDhikr? {
        if (dhikrPool.isEmpty()) return null
        if (dhikrBag.isEmpty()) {
            dhikrBag = dhikrPool.shuffled()
            if (dhikrBag.size > 1 && dhikrBag.first() == shownDhikr) {
                dhikrBag = dhikrBag.drop(1) + dhikrBag.first()
            }
        }
        val first = dhikrBag.first()
        dhikrBag = dhikrBag.drop(1)
        shownDhikr = first
        return first
    }

    fun showDhikr(item: IslandDhikr?) {
        if (item == null) return
        dhikrDuration = NOTICE_DURATION_MS
        dhikrRemaining = dhikrDuration
        dhikrReminder = DhikrReminder(item, dhikrAccent(item.kind))
    }

    // Periodic dhikr / du'a / ayah card, like Nova's "Dhikr, du'a & Qur'an" reminders.
    LaunchedEffect(
        snapshot.novaIslandDhikrEnabled,
        snapshot.novaIslandDhikrIntervalMinutes,
        language
    ) {
        if (!snapshot.novaIslandDhikrEnabled) return@LaunchedEffect
        val minutes = snapshot.novaIslandDhikrIntervalMinutes.coerceIn(5, 240)
        while (isActive) {
            delay(minutes * 60_000L)
            if (state.snapshot.novaIslandEnabled && state.snapshot.novaIslandDhikrEnabled) {
                if (prayerNotice == null) showDhikr(drawDhikr())
            }
        }
    }

    // "Show one now" from Settings. The window starts idle even if a preview was
    // requested before it was re-enabled.
    LaunchedEffect(state.novaIslandPreviewRequest) {
        if (state.novaIslandPreviewRequest > handledPreview) {
            handledPreview = state.novaIslandPreviewRequest
            showDhikr(drawDhikr())
        }
    }

    // Linux-native services that back the six tabs. They start with the island so
    // downloads, media keys, radio and system monitors keep working whichever tab
    // is open (and while the island is collapsed).
    LaunchedEffect(Unit) { NovaMedia.ensureStarted() }
    LaunchedEffect(snapshot.novaIslandRadioStationId, snapshot.novaIslandRadioVolume, snapshot.novaIslandRadioPauseAtPrayer) {
        NovaRadio.configure(
            snapshot.novaIslandRadioStationId,
            snapshot.novaIslandRadioVolume,
            snapshot.novaIslandRadioPauseAtPrayer
        )
    }
    LaunchedEffect(snapshot.novaIslandTimerFocusMinutes, snapshot.novaIslandTimerBreakMinutes, snapshot.novaIslandTimerLongBreakMinutes) {
        NovaTimer.configure(
            snapshot.novaIslandTimerFocusMinutes,
            snapshot.novaIslandTimerBreakMinutes,
            snapshot.novaIslandTimerLongBreakMinutes
        )
    }
    LaunchedEffect(snapshot.userLatitude, snapshot.userLongitude, snapshot.userCityName, language) {
        NovaDownloads.configure(state.paths, language)
        NovaSystem.configure(
            state.paths,
            snapshot.userLatitude,
            snapshot.userLongitude,
            snapshot.userCityName,
            language
        )
    }

    // Countdown for the dhikr card; hovering pauses it so the text can be read.
    LaunchedEffect(dhikrReminder) {
        val active = dhikrReminder ?: return@LaunchedEffect
        dhikrDuration = NOTICE_DURATION_MS
        dhikrRemaining = dhikrDuration
        var last = System.currentTimeMillis()
        while (dhikrRemaining > 0 && dhikrReminder == active) {
            delay(150)
            val current = System.currentTimeMillis()
            val delta = current - last
            last = current
            if (!hoveredNow) dhikrRemaining = (dhikrRemaining - delta).coerceAtLeast(0)
        }
        if (dhikrReminder == active) dhikrReminder = null
    }

    LaunchedEffect(prayerNotice) {
        val active = prayerNotice ?: return@LaunchedEffect
        delay(if (active.adhan) 30_000L else 14_000L)
        if (prayerNotice == active) prayerNotice = null
    }

    // Prayer heads-up (before the adhan) and the adhan moment itself.
    val firedKeys = remember { mutableSetOf<String>() }
    val preMinutes = snapshot.prePrayerReminderMinutes
    LaunchedEffect(
        now / 1_000L,
        schedule?.dateKey,
        next?.prayer?.id,
        next?.isPostAdhanGrace,
        snapshot.novaIslandPrayerAlertsEnabled,
        snapshot.prayerNotificationsEnabled,
        snapshot.prePrayerReminderEnabled,
        preMinutes,
        snapshot.enabledPrayerIds
    ) {
        val n = next ?: return@LaunchedEffect
        if (!snapshot.novaIslandPrayerAlertsEnabled || !snapshot.prayerNotificationsEnabled) return@LaunchedEffect
        if (!snapshot.enabledPrayerIds.contains(n.prayer.id)) return@LaunchedEffect
        val day = schedule?.dateKey ?: return@LaunchedEffect
        val prayerName = state.t(n.prayer.nameKey)
        val time = formatTime(n.prayer.hour24, n.prayer.minute, language)
        val key = "$day-${n.prayer.id}"
        if (n.isPostAdhanGrace && n.remainingSeconds >= PrayerTimesCalculator.POST_ADHAN_GRACE_SECONDS - 45) {
            if (firedKeys.add("$key-adhan")) {
                dhikrReminder = null
                prayerNotice = PrayerNotice(
                    prayerName = prayerName,
                    time = time,
                    title = tr(language, "حان الآن وقت الصلاة", "It is time to pray", "C'est l'heure de la prière"),
                    detail = tr(language, "أقم الصلاة • تقبل الله منا ومنكم", "Stand for prayer", "Accomplissez la prière"),
                    adhan = true
                )
            }
        } else if (!n.isPostAdhanGrace && snapshot.prePrayerReminderEnabled) {
            val diff = n.remainingHours * 3600 + n.remainingMinutes * 60 + n.remainingSeconds
            val threshold = preMinutes.coerceAtLeast(1) * 60L
            if (diff in 1..threshold && firedKeys.add("$key-soon")) {
                dhikrReminder = null
                prayerNotice = PrayerNotice(
                    prayerName = prayerName,
                    time = time,
                    title = tr(language, "اقتربت الصلاة", "Prayer is near", "La prière approche"),
                    detail = tr(language, "بعد $preMinutes دقائق", "In $preMinutes minutes", "Dans $preMinutes minutes"),
                    adhan = false
                )
            }
        }
    }

    val mode = when {
        prayerNotice != null || dhikrReminder != null -> IslandMode.NOTICE
        miniPlayer -> IslandMode.MINI
        dropped -> IslandMode.EXPANDED
        else -> IslandMode.DOCKED
    }
    val targetSize = when (mode) {
        IslandMode.DOCKED -> DockedSize
        IslandMode.IDLE -> IdleSize
        IslandMode.EXPANDED -> ExpandedSize
        IslandMode.NOTICE -> NoticeSize
        IslandMode.MINI -> MiniSize
    }

    val windowState = rememberWindowState(size = targetSize, position = WindowPosition(Alignment.TopCenter))

    LaunchedEffect(mode) {
        windowState.size = targetSize
    }

    Window(
        onCloseRequest = {
            state.setNovaIslandEnabled(false)
            onIslandClosed()
        },
        state = windowState,
        undecorated = true,
        transparent = true,
        resizable = false,
        alwaysOnTop = true,
        focusable = true,
        title = "Nova Island — نور",
        onPreviewKeyEvent = { event ->
            if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                dropped = false
                miniPlayer = false
                if (dhikrReminder != null) dhikrReminder = null
                if (prayerNotice != null) prayerNotice = null
                true
            } else {
                false
            }
        }
    ) {
        LaunchedEffect(mode) {
            // Give AWT a frame to apply the new size before re-centring.
            delay(40)
            positionTopCentre(window)
            window.isAlwaysOnTop = true
            window.toFront()
        }
        LaunchedEffect(Unit) {
            window.isAutoRequestFocus = false
            runCatching { window.type = java.awt.Window.Type.UTILITY }
            delay(60)
            window.isAlwaysOnTop = true
            positionTopCentre(window)
            window.toFront()
        }
        NoorDesktopTheme(
            themeMode = snapshot.themeMode,
            isRtl = state.isRtl,
            animationsEnabled = snapshot.animationsEnabled,
            colorTheme = snapshot.colorTheme
        ) {
            // The original Nova Island is an LTR window; Arabic text stays RTL inside its blocks.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                IslandRoot(
                    state = state,
                    window = window,
                    mode = mode,
                    hoverSource = hoverSource,
                    onDock = { dropped = false },
                    onDrop = { dropped = true },
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    onMiniPlayer = {
                        miniPlayer = true
                    },
                    onExpandMini = {
                        miniPlayer = false
                        dropped = true
                    },
                    onCloseMini = {
                        miniPlayer = false
                        dropped = false
                    },
                    dhikrReminder = dhikrReminder,
                    dhikrRemaining = dhikrRemaining,
                    dhikrDuration = dhikrDuration,
                    onCloseDhikr = { dhikrReminder = null },
                    prayerNotice = prayerNotice,
                    onClosePrayer = { prayerNotice = null },
                    shownDhikr = shownDhikr,
                    onShuffleDhikr = { shownDhikr = drawDhikr() ?: shownDhikr }
                )
            }
        }
    }
}

/** A static preview for Settings -> Nova Island. Mirrors the collapsed island (400x78). */
@Composable
fun NovaIslandPreview(language: AppLanguage, modifier: Modifier = Modifier) {
    val accent = IslandAccent
    val ivory = Color.White
    val muted = Color(0xFFEAEAF4).copy(alpha = 0.70f)
    val shape = RoundedCornerShape(28.dp)
    val clock = localizeDigits(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), language)
    val countdown = formatClock(5_049, language)

    Box(
        modifier
            .height(78.dp)
            .shadow(14.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF111118), Color(0xFF0A0A10)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                    endY = 90f
                )
            )
        )
        Row(
            Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Eye(Offset.Zero, false, 12.dp)
                Eye(Offset.Zero, false, 12.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    clock,
                    color = ivory,
                    fontSize = 18.sp, lineHeight = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
                Text(islandShortDate(language), color = muted, fontSize = 10.sp, lineHeight = 12.8.sp, maxLines = 1)
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.NightsStay, null, Modifier.size(12.dp), tint = accent)
                    Spacer(Modifier.width(5.dp))
                    Text(
                        tr(language, "الصلاة القادمة • العصر", "Next prayer • Asr", "Prochaine prière • Asr"),
                        color = accent,
                        fontSize = 10.sp, lineHeight = 12.8.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    countdown,
                    color = ivory,
                    fontSize = 16.sp, lineHeight = 20.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
            }
        }
        Box(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth(0.94f)
                .height(2.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(Modifier.fillMaxWidth(0.7f).fillMaxHeight().background(accent))
        }
    }
}

private fun positionTopCentre(window: java.awt.Window) {
    val bounds = window.graphicsConfiguration?.bounds ?: return
    window.setLocation(
        bounds.x + (bounds.width - window.width) / 2,
        bounds.y + 6
    )
}

@Composable
private fun IslandRoot(
    state: DesktopState,
    window: java.awt.Window,
    mode: IslandMode,
    hoverSource: MutableInteractionSource,
    onDock: () -> Unit,
    onDrop: () -> Unit,
    selectedTab: IslandTab,
    onSelectTab: (IslandTab) -> Unit,
    onMiniPlayer: () -> Unit,
    onExpandMini: () -> Unit,
    onCloseMini: () -> Unit,
    dhikrReminder: DhikrReminder?,
    dhikrRemaining: Long,
    dhikrDuration: Long,
    onCloseDhikr: () -> Unit,
    prayerNotice: PrayerNotice?,
    onClosePrayer: () -> Unit,
    shownDhikr: IslandDhikr?,
    onShuffleDhikr: () -> Unit
) {
    val language = state.language
    val snapshot = state.snapshot

    val now = com.example.desktop.ui.rememberNow()
    val schedule = remember(snapshot, now / 60_000L) {
        runCatching {
            state.schedule(Calendar.getInstance().apply { timeInMillis = now })
        }.getOrNull()
    }
    val next = remember(schedule, now / 1_000L) {
        runCatching {
            schedule?.let {
                PrayerTimesCalculator.calculateNextPrayer(
                    it.prayers,
                    Calendar.getInstance().apply { timeInMillis = now }
                )
            }
        }.getOrNull()
    }

    val sepia = snapshot.themeMode == AppThemeMode.SEPIA
    val deepTop = if (sepia) Color(0xFF241B12) else Color(0xFF111118)
    val deepBottom = if (sepia) Color(0xFF2E2114) else Color(0xFF0A0A10)
    val gold = IslamicGoldAccent
    val ivory = Color(0xFFFFFFFF)
    val muted = Color(0xFFEAEAF4).copy(alpha = 0.70f)
    val accent = IslandAccent

    val shape = when (mode) {
        IslandMode.DOCKED -> RoundedCornerShape(50)
        IslandMode.IDLE -> RoundedCornerShape(16.dp)
        IslandMode.EXPANDED -> RoundedCornerShape(34.dp)
        IslandMode.NOTICE -> RoundedCornerShape(26.dp)
        IslandMode.MINI -> RoundedCornerShape(22.dp)
    }
    val noticeAccent = prayerNotice?.let { if (it.adhan) gold else Color(0xFF5EEAD4) }
        ?: dhikrReminder?.accent
        ?: accent

    Box(
        Modifier
            .fillMaxSize()
            .hoverable(hoverSource)
            .padding(3.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .shadow(18.dp, shape)
                .clip(shape)
                .background(
                    Brush.verticalGradient(listOf(deepTop, deepBottom))
                )
                .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
        ) {
            // Sheen: white highlight that fades out, as in the original glass capsule.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                            endY = 180f
                        )
                    )
            )
            if (mode == IslandMode.EXPANDED || mode == IslandMode.NOTICE) {
                // Soft album glow in the bottom corner, like Nova's ambient light.
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(accent.copy(alpha = 0.10f), Color.Transparent),
                                center = Offset(60f, 240f),
                                radius = 420f
                            )
                        )
                )
            }
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.965f))
                        .togetherWith(fadeOut() + scaleOut(targetScale = 0.985f))
                },
                label = "island-mode"
            ) { current ->
                when (current) {
                    IslandMode.DOCKED -> DockedArrow(
                        language = language,
                        onDrop = onDrop
                    )

                    IslandMode.IDLE -> IdleIsland(
                        state = state,
                        window = window,
                        next = next,
                        schedule = schedule,
                        shownDhikr = shownDhikr,
                        ivory = ivory,
                        muted = muted,
                        gold = gold,
                        onOpen = { screen -> state.navigate(screen); MainWindowRegistry.reveal() },
                        onOpenTab = { tab ->
                            onSelectTab(tab)
                            onDrop()
                        }
                    )

                    IslandMode.EXPANDED -> ExpandedIsland(
                        state = state,
                        next = next,
                        schedule = schedule,
                        selectedTab = selectedTab,
                        onSelectTab = onSelectTab,
                        onMiniPlayer = onMiniPlayer,
                        onDock = onDock,
                        ivory = ivory,
                        muted = muted,
                        gold = accent,
                        onOpenScreen = { screen -> state.navigate(screen); MainWindowRegistry.reveal() },
                        onOpenSettings = {
                            state.navigate(DesktopScreen.SETTINGS)
                            MainWindowRegistry.reveal()
                        }
                    )

                    IslandMode.NOTICE -> NoticeIsland(
                        state = state,
                        prayerNotice = prayerNotice,
                        dhikrReminder = dhikrReminder,
                        dhikrRemaining = dhikrRemaining,
                        dhikrDuration = dhikrDuration,
                        onCloseDhikr = onCloseDhikr,
                        onClosePrayer = onClosePrayer,
                        ivory = ivory,
                        muted = muted,
                        onOpenPrayer = {
                            state.navigate(DesktopScreen.PRAYER_TIMES)
                            MainWindowRegistry.reveal()
                        },
                        onOpenAzkar = {
                            state.navigate(DesktopScreen.AZKAR)
                            MainWindowRegistry.reveal()
                        }
                    )

                    IslandMode.MINI -> MiniIsland(
                        state = state,
                        ivory = ivory,
                        muted = muted,
                        gold = accent,
                        onExpand = {
                            onSelectTab(IslandTab.MEDIA)
                            onExpandMini()
                        },
                        onClose = onCloseMini
                    )
                }
            }
        }
    }
}

@Composable
private fun DockedArrow(
    language: AppLanguage,
    onDrop: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(2.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1A1A24), Color(0xFF0C0C12)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable(onClick = onDrop),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.KeyboardArrowDown,
            tr(language, "إظهار جزيرة نور", "Show Nour Island", "Afficher l'île Nour"),
            Modifier.size(19.dp),
            tint = Color.White.copy(alpha = 0.82f)
        )
    }
}

@Composable
private fun IdleIsland(
    state: DesktopState,
    window: java.awt.Window,
    next: com.example.data.prayer.NextPrayerInfo?,
    schedule: com.example.data.prayer.DailyPrayerSchedule?,
    shownDhikr: IslandDhikr?,
    ivory: Color,
    muted: Color,
    gold: Color,
    onOpen: (DesktopScreen) -> Unit,
    onOpenTab: (IslandTab) -> Unit
) {
    val language = state.language
    var slide by remember { mutableStateOf(0) }
    val media = NovaMedia.state
    val slideCount = if (media.available) 3 else 2
    LaunchedEffect(state.snapshot.animationsEnabled, slideCount) {
        if (!state.snapshot.animationsEnabled) return@LaunchedEffect
        while (isActive) {
            delay(7_000)
            slide = (slide + 1) % slideCount
        }
    }
    val currentSlide = slide % slideCount
    val clock = localizeDigits(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), language)
    val date = islandShortDate(language)
    val prayerName = next?.let { state.t(it.prayer.nameKey) } ?: tr(language, "الصلاة", "Prayer", "Prière")
    val recentAdhan = next?.isPostAdhanGrace == true
    val accent = if (recentAdhan) RecentAdhanRed else gold
    val countdown = next?.let {
        if (recentAdhan) localizeDigits(it.postAdhanMmSs, language)
        else formatClock(it.remainingHours * 3600 + it.remainingMinutes * 60 + it.remainingSeconds, language)
    } ?: "--:--"
    val progress = next?.let {
        if (recentAdhan) 1f - it.progressFraction else it.progressFraction
    } ?: 0f
    val downloadsActive = NovaDownloads.active
    val downloadProgress = NovaDownloads.overallProgress

    Box(
        Modifier.fillMaxSize().clickable {
            if (currentSlide == 2 && media.available) {
                onOpenTab(IslandTab.MEDIA)
            } else {
                onOpen(DesktopScreen.PRAYER_TIMES)
            }
        }
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NourEyes(window, state.snapshot.animationsEnabled, 30.dp)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f).fillMaxHeight()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    when {
                        currentSlide == 0 -> {
                            Column {
                                Text(
                                    clock,
                                    color = ivory,
                                    fontSize = 18.sp, lineHeight = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = CairoFontFamily,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    date,
                                    color = muted,
                                    fontSize = 10.sp, lineHeight = 12.8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = CairoFontFamily
                                )
                            }
                        }

                        currentSlide == 1 -> {
                            Column {
                                Text(
                                    tr(language, "ذكر الآن", "Dhikr", "Dhikr"),
                                    color = gold,
                                    fontSize = 10.sp, lineHeight = 12.8.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    shownDhikr?.text ?: tr(language, "سبحان الله وبحمده", "Glory be to Allah", "Gloire à Allah"),
                                    color = ivory,
                                    fontSize = 14.sp, lineHeight = 17.9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = AmiriFontFamily
                                )
                            }
                        }

                        else -> {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.MusicNote, null, Modifier.size(11.dp), tint = gold)
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        media.playerName.ifBlank { "MPRIS" },
                                        color = gold,
                                        fontSize = 9.sp, lineHeight = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    media.title.ifBlank { tr(language, "لا يوجد تشغيل", "Nothing playing", "Rien en lecture") },
                                    color = ivory,
                                    fontSize = 13.sp, lineHeight = 16.6.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = CairoFontFamily
                                )
                                Text(
                                    media.artist.ifBlank { tr(language, "الوسائط", "Media", "Médias") },
                                    color = muted,
                                    fontSize = 9.sp, lineHeight = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.NightsStay,
                        null,
                        Modifier.size(13.dp),
                        tint = gold
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        prayerName,
                        color = gold,
                        fontSize = 12.sp, lineHeight = 15.4.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = CairoFontFamily
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        countdown,
                        color = if (recentAdhan) RecentAdhanRed else ivory,
                        fontSize = 16.sp, lineHeight = 20.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (recentAdhan) tr(language, "قبل", "ago", "avant")
                        else tr(language, "متبقي", "left", "restant"),
                        color = if (recentAdhan) RecentAdhanRed else muted,
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = if (recentAdhan) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
        // Progress line: current prayer window, or the adhan grace window in red.
        Box(
            Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (downloadsActive) 4.dp else 0.dp)
                .fillMaxWidth(0.94f)
                .height(2.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                Modifier.fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.35f), accent)))
            )
        }
        // Downloads keep reporting progress while the island is collapsed.
        if (downloadsActive) {
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth(0.94f)
                    .height(2.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                Box(
                    Modifier.fillMaxWidth(downloadProgress ?: 0.3f)
                        .fillMaxHeight()
                        .background(Color(0xFF5EEAD4))
                )
            }
        }
    }
}


@Composable
private fun ExpandedIsland(
    state: DesktopState,
    next: com.example.data.prayer.NextPrayerInfo?,
    schedule: com.example.data.prayer.DailyPrayerSchedule?,
    selectedTab: IslandTab,
    onSelectTab: (IslandTab) -> Unit,
    onMiniPlayer: () -> Unit,
    onDock: () -> Unit,
    ivory: Color,
    muted: Color,
    gold: Color,
    onOpenScreen: (DesktopScreen) -> Unit,
    onOpenSettings: () -> Unit
) {
    val language = state.language
    val clock = localizeDigits(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), language)
    val date = islandShortDate(language)
    val media = NovaMedia.state

    Column(
        Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 14.dp)
    ) {
        // Top bar: source chip, centred segmented tabs, clock and window actions.
        Box(Modifier.fillMaxWidth().height(32.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.align(Alignment.CenterStart).height(24.dp)
            ) {
                Row(
                    Modifier.padding(start = 8.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(7.dp).clip(CircleShape)
                            .background(if (media.playing) gold else muted.copy(alpha = 0.45f))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        media.playerName.ifBlank {
                            if (selectedTab == IslandTab.MEDIA) "Nour Player" else "Nour"
                        },
                        color = muted,
                        fontSize = 12.sp, lineHeight = 15.4.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 96.dp)
                    )
                }
            }

            IslandTabBar(
                selected = selectedTab,
                language = language,
                muted = muted,
                onSelect = onSelectTab,
                modifier = Modifier.align(Alignment.Center)
            )

            Row(
                Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        clock,
                        color = ivory,
                        fontSize = 13.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = CairoFontFamily
                    )
                    Text(date, color = muted.copy(alpha = 0.78f), fontSize = 8.sp, lineHeight = 10.sp, maxLines = 1)
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = { onOpenScreen(DesktopScreen.DASHBOARD) },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        Icons.Filled.OpenInFull,
                        tr(language, "فتح نور", "Open Nour", "Ouvrir Nour"),
                        Modifier.size(13.dp),
                        tint = muted
                    )
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(26.dp)) {
                    Icon(
                        Icons.Filled.Settings,
                        tr(language, "الإعدادات", "Settings", "Réglages"),
                        Modifier.size(14.dp),
                        tint = muted
                    )
                }
                IconButton(onClick = onDock, modifier = Modifier.size(26.dp)) {
                    Icon(
                        Icons.Filled.KeyboardArrowUp,
                        tr(language, "طي", "Collapse", "Réduire"),
                        Modifier.size(18.dp),
                        tint = muted
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Box(Modifier.fillMaxWidth().weight(1f)) {
            when (selectedTab) {
                IslandTab.MEDIA -> MediaIslandTab(
                    state = state,
                    gold = gold,
                    ivory = ivory,
                    muted = muted,
                    onMiniPlayer = onMiniPlayer
                )

                IslandTab.RADIO -> RadioIslandTab(
                    state = state,
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )

                IslandTab.DOWNLOADS -> DownloadsIslandTab(
                    state = state,
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )

                IslandTab.PRAYER -> PrayerIslandTab(
                    state = state,
                    schedule = schedule,
                    next = next,
                    gold = gold,
                    ivory = ivory,
                    muted = muted,
                    onOpenFull = { onOpenScreen(DesktopScreen.PRAYER_TIMES) }
                )

                IslandTab.TIMER -> TimerIslandTab(
                    state = state,
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )

                IslandTab.SYSTEM -> SystemIslandTab(
                    state = state,
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )
            }
        }
    }
}

@Composable
private fun MiniIsland(
    state: DesktopState,
    ivory: Color,
    muted: Color,
    gold: Color,
    onExpand: () -> Unit,
    onClose: () -> Unit
) {
    val language = state.language
    val media = NovaMedia.state
    Box(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 7.dp)) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2A2A3A), Color(0xFF14141E), Color(0xFF232033))
                        )
                    )
                    .clickable { onExpand() },
                contentAlignment = Alignment.Center
            ) {
                val art = NovaMedia.artwork
                if (art != null) {
                    Image(art, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Filled.MusicNote, null, Modifier.size(22.dp), tint = ivory.copy(alpha = 0.55f))
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f).clickable { onExpand() }) {
                Text(
                    media.title.ifBlank { tr(language, "لا يوجد شيء قيد التشغيل", "Nothing playing", "Rien en lecture") },
                    color = ivory,
                    fontSize = 12.sp, lineHeight = 15.4.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = CairoFontFamily
                )
                Text(
                    media.artist.ifBlank { media.playerName.ifBlank { "MPRIS" } },
                    color = muted,
                    fontSize = 9.sp, lineHeight = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val duration = media.durationMs
                val position = if (media.playing) {
                    (media.positionMs + (System.currentTimeMillis() - media.updatedAt)).coerceAtLeast(0L)
                } else {
                    media.positionMs
                }
                Box(
                    Modifier.fillMaxWidth().padding(top = 4.dp).height(2.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        Modifier.fillMaxWidth(
                            if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
                        ).fillMaxHeight().background(gold)
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = { NovaMedia.previous() }, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Filled.SkipPrevious, null, Modifier.size(15.dp), tint = ivory)
            }
            Surface(
                Modifier.size(34.dp).clickable { NovaMedia.playPause() },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        if (media.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        null,
                        Modifier.size(20.dp),
                        tint = ivory
                    )
                }
            }
            IconButton(onClick = { NovaMedia.next() }, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Filled.SkipNext, null, Modifier.size(15.dp), tint = ivory)
            }
            IconButton(onClick = onExpand, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.OpenInFull, null, Modifier.size(12.dp), tint = muted)
            }
            IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Close, null, Modifier.size(12.dp), tint = muted)
            }
        }
    }
}

@Composable
private fun NoticeIsland(
    state: DesktopState,
    prayerNotice: PrayerNotice?,
    dhikrReminder: DhikrReminder?,
    dhikrRemaining: Long,
    dhikrDuration: Long,
    onCloseDhikr: () -> Unit,
    onClosePrayer: () -> Unit,
    ivory: Color,
    muted: Color,
    onOpenPrayer: () -> Unit,
    onOpenAzkar: () -> Unit
) {
    val language = state.language
    if (prayerNotice != null) {
        val accent = if (prayerNotice.adhan) IslamicGoldAccent else Color(0xFF5EEAD4)
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (prayerNotice.adhan) Icons.Filled.NotificationsActive else Icons.Filled.NightsStay,
                                null,
                                Modifier.size(10.dp),
                                tint = accent
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (prayerNotice.adhan) {
                                    tr(language, "الأذان", "Adhan", "Adhan")
                                } else {
                                    tr(language, "تنبيه الصلاة", "Prayer heads-up", "Rappel de prière")
                                },
                                color = accent,
                                fontSize = 9.sp, lineHeight = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClosePrayer, modifier = Modifier.size(22.dp)) {
                        Icon(Icons.Filled.Close, tr(language, "إغلاق", "Close", "Fermer"), Modifier.size(12.dp), tint = muted)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(prayerNotice.title, color = muted, fontSize = 11.sp, lineHeight = 14.1.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        prayerNotice.prayerName,
                        color = ivory,
                        fontSize = 22.sp, lineHeight = 28.2.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        prayerNotice.time,
                        color = accent,
                        fontSize = 14.sp, lineHeight = 17.9.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onOpenPrayer, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                        Text(
                            tr(language, "أوقات الصلاة", "Prayer times", "Horaires"),
                            color = accent,
                            fontSize = 9.sp, lineHeight = 11.5.sp
                        )
                        Icon(Icons.Filled.ArrowForward, null, Modifier.size(12.dp), tint = accent)
                    }
                }
                Text(
                    prayerNotice.detail,
                    color = muted,
                    fontSize = 9.sp, lineHeight = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        return
    }

    val reminder = dhikrReminder ?: return
    val accent = reminder.accent
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.14f)) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(dhikrIcon(reminder.item.kind), null, Modifier.size(10.dp), tint = accent)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            dhikrKindLabel(reminder.item.kind, language),
                            color = accent,
                            fontSize = 9.sp, lineHeight = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onCloseDhikr, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Filled.Close, tr(language, "إغلاق", "Close", "Fermer"), Modifier.size(12.dp), tint = muted)
                }
            }
            Text(
                reminder.item.text,
                color = ivory,
                fontFamily = AmiriFontFamily,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    reminder.item.reference,
                    color = muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    tr(language, "فتح الأذكار", "Open azkar", "Ouvrir azkar"),
                    color = accent,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    modifier = Modifier.clickable { onOpenAzkar() }
                )
            }
            Box(
                Modifier.fillMaxWidth().padding(top = 3.dp).height(2.dp).clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    Modifier.fillMaxWidth(
                        (dhikrRemaining.toFloat() / dhikrDuration.toFloat()).coerceIn(0f, 1f)
                    ).fillMaxHeight().background(accent)
                )
            }
        }
    }
}

@Composable
private fun NourEyes(window: java.awt.Window, animations: Boolean, size: Dp) {
    var blink by remember { mutableStateOf(false) }
    var look by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(animations) {
        if (!animations) return@LaunchedEffect
        while (isActive) {
            delay(2_600L + (0..2_600L).random())
            blink = true
            delay(110)
            blink = false
        }
    }
    LaunchedEffect(animations, window) {
        if (!animations) return@LaunchedEffect
        while (isActive) {
            runCatching {
                val pointer = MouseInfo.getPointerInfo()?.location
                if (pointer != null) {
                    val bounds = window.bounds
                    if (bounds.width > 0 && bounds.height > 0) {
                        look = Offset(
                            ((pointer.x - bounds.x - bounds.width / 2f) / (bounds.width / 2f)).coerceIn(-1f, 1f),
                            ((pointer.y - bounds.y - bounds.height / 2f) / (bounds.height / 2f)).coerceIn(-1f, 1f)
                        )
                    }
                }
            }
            delay(120)
        }
    }

    Row(
        modifier = Modifier.size(width = size, height = size * 0.72f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((size.value * 0.12f).dp)
    ) {
        Eye(look, blink, size * 0.42f)
        Eye(look, blink, size * 0.42f)
    }
}

@Composable
private fun Eye(look: Offset, blink: Boolean, eyeSize: Dp) {
    Box(
        Modifier
            .size(width = eyeSize, height = if (blink) 2.dp else eyeSize)
            .clip(CircleShape)
            .background(Color(0xFFF6F0E2)),
        contentAlignment = Alignment.Center
    ) {
        if (!blink) {
            val dx = (look.x * 2.2f).dp
            val dy = (look.y * 1.4f).dp
            Box(
                Modifier
                    .size(eyeSize * 0.42f)
                    .offset(dx, dy)
                    .clip(CircleShape)
                    .background(Color(0xFF071B16))
            )
        }
    }
}

private fun buildDhikrPool(language: AppLanguage): List<IslandDhikr> {
    val hour = LocalTime.now().hour
    val preferred = when (hour) {
        in 4..11 -> setOf(AzkarCategory.MORNING)
        in 16..22 -> setOf(AzkarCategory.EVENING)
        else -> emptySet()
    }
    val phrases = SebhaPhrases.list.map { phrase ->
        IslandDhikr(
            text = phrase.arabic,
            reference = when (language) {
                AppLanguage.ARABIC -> "ذكر مطلق"
                AppLanguage.ENGLISH -> "Dhikr"
                AppLanguage.FRENCH -> "Dhikr"
            },
            kind = IslandDhikrKind.DHIKR
        )
    }
    val azkar = AzkarRepository.getAllAzkar()
        .filter { it.arabicText.length in 18..170 }
        .map { it.toIslandDhikr(language) }
    val all = (phrases + azkar).distinctBy { it.text }
    if (preferred.isEmpty()) return all
    val focused = all.filter { it.category in preferred }
    return if (focused.size >= 6) focused + all else all
}

private fun ZikrItem.toIslandDhikr(language: AppLanguage): IslandDhikr {
    val kind = when {
        category == AzkarCategory.QURANIC_DUAS && arabicText.contains("﴿") -> IslandDhikrKind.AYAH
        category == AzkarCategory.QURANIC_DUAS || category == AzkarCategory.ANXIETY_RELIEF -> IslandDhikrKind.DUA
        arabicText.contains("﴿") -> IslandDhikrKind.AYAH
        else -> IslandDhikrKind.DHIKR
    }
    return IslandDhikr(
        text = arabicText,
        reference = reference.ifBlank {
            when (language) {
                AppLanguage.ARABIC -> "من الأذكار"
                AppLanguage.ENGLISH -> "From the azkar"
                AppLanguage.FRENCH -> "Parmi les azkar"
            }
        },
        kind = kind,
        category = category
    )
}

private fun dhikrKindLabel(kind: IslandDhikrKind?, language: AppLanguage): String = when (kind) {
    IslandDhikrKind.AYAH -> tr(language, "آية", "Verse", "Verset")
    IslandDhikrKind.DUA -> tr(language, "دعاء", "Du'a", "Invocation")
    IslandDhikrKind.DHIKR, null -> tr(language, "ذكر", "Dhikr", "Dhikr")
}

private fun dhikrIcon(kind: IslandDhikrKind) = when (kind) {
    IslandDhikrKind.AYAH -> Icons.Filled.AutoStories
    IslandDhikrKind.DUA -> Icons.Filled.TouchApp
    IslandDhikrKind.DHIKR -> Icons.Filled.NightsStay
}

private fun dhikrAccent(kind: IslandDhikrKind): Color = when (kind) {
    IslandDhikrKind.AYAH -> Color(0xFFFFD479)
    IslandDhikrKind.DUA -> Color(0xFFA78BFA)
    IslandDhikrKind.DHIKR -> Color(0xFF5EEAD4)
}

private fun islandShortDate(language: AppLanguage): String {
    val pattern = when (language) {
        AppLanguage.ARABIC -> "EEEE d MMMM"
        AppLanguage.ENGLISH -> "EEEE d MMMM"
        AppLanguage.FRENCH -> "EEEE d MMMM"
    }
    val locale = when (language) {
        AppLanguage.ARABIC -> Locale.forLanguageTag("ar")
        AppLanguage.ENGLISH -> Locale.ENGLISH
        AppLanguage.FRENCH -> Locale.FRENCH
    }
    return localizeDigits(LocalDate.now().format(DateTimeFormatter.ofPattern(pattern, locale)), language)
}
