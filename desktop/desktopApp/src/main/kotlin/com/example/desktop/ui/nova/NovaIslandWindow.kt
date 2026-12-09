package com.example.desktop.ui.nova

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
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

private val IdleSize = DpSize(600.dp, 78.dp)
private val ExpandedSize = DpSize(780.dp, 500.dp)
private val NoticeSize = DpSize(660.dp, 232.dp)

private const val NOTICE_DURATION_MS = 26_000L

private enum class IslandMode { IDLE, EXPANDED, NOTICE }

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
fun NovaIslandWindow(state: DesktopState) {
    val snapshot = state.snapshot
    val language = state.language

    val hoverSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val hoveredNow by rememberUpdatedState(hovered)
    var pinned by remember { mutableStateOf(false) }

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
        hovered || pinned -> IslandMode.EXPANDED
        else -> IslandMode.IDLE
    }
    val targetSize = when (mode) {
        IslandMode.IDLE -> IdleSize
        IslandMode.EXPANDED -> ExpandedSize
        IslandMode.NOTICE -> NoticeSize
    }

    val windowState = rememberWindowState(size = targetSize, position = WindowPosition(Alignment.TopCenter))

    LaunchedEffect(mode) {
        windowState.size = targetSize
    }

    Window(
        onCloseRequest = { state.setNovaIslandEnabled(false) },
        state = windowState,
        undecorated = true,
        transparent = true,
        resizable = false,
        alwaysOnTop = true,
        focusable = true,
        title = "Nova Island — نور",
        onPreviewKeyEvent = { event ->
            if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                pinned = false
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
        }
        LaunchedEffect(Unit) {
            window.isAutoRequestFocus = false
            runCatching { window.type = java.awt.Window.Type.UTILITY }
            delay(60)
            positionTopCentre(window)
        }
        NoorDesktopTheme(
            themeMode = snapshot.themeMode,
            isRtl = state.isRtl,
            animationsEnabled = snapshot.animationsEnabled
        ) {
            IslandRoot(
                state = state,
                window = window,
                mode = mode,
                hoverSource = hoverSource,
                pinned = pinned,
                onPinnedChange = { pinned = it },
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

/** A static preview for Settings -> Nova Island. */
@Composable
fun NovaIslandPreview(language: AppLanguage, modifier: Modifier = Modifier) {
    val gold = IslamicGoldAccent
    val ivory = Color(0xFFF6F0E2)
    val muted = Color(0xFFB9C7BE)
    val shape = RoundedCornerShape(26.dp)
    val clock = localizeDigits(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), language)
    val countdown = formatClock(5_049, language)

    Box(
        modifier
            .height(76.dp)
            .shadow(10.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF071B16), Color(0xFF0B2A21))))
            .border(1.dp, gold.copy(alpha = 0.45f), shape)
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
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
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
                Text(islandShortDate(language), color = muted, fontSize = 9.sp, maxLines = 1)
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    tr(language, "الصلاة القادمة • العصر", "Next prayer • Asr", "Prochaine prière • Asr"),
                    color = gold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    countdown,
                    color = ivory,
                    fontSize = 16.sp,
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
            Box(Modifier.fillMaxWidth(0.7f).fillMaxHeight().background(gold))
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
    pinned: Boolean,
    onPinnedChange: (Boolean) -> Unit,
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
    val deepTop = if (sepia) Color(0xFF2B2116) else Color(0xFF071B16)
    val deepBottom = if (sepia) Color(0xFF3A2B19) else Color(0xFF0B2A21)
    val gold = IslamicGoldAccent
    val ivory = Color(0xFFF6F0E2)
    val muted = Color(0xFFB9C7BE)

    val shape = when (mode) {
        IslandMode.IDLE -> RoundedCornerShape(26.dp)
        IslandMode.EXPANDED -> RoundedCornerShape(34.dp)
        IslandMode.NOTICE -> RoundedCornerShape(32.dp)
    }
    val accent = prayerNotice?.let { if (it.adhan) gold else Color(0xFF5EEAD4) }
        ?: dhikrReminder?.accent
        ?: gold

    Box(
        Modifier
            .fillMaxSize()
            .hoverable(hoverSource)
            .padding(6.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .shadow(18.dp, shape)
                .clip(shape)
                .background(
                    Brush.verticalGradient(listOf(deepTop, deepBottom))
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            gold.copy(alpha = 0.62f),
                            accent.copy(alpha = 0.28f),
                            gold.copy(alpha = 0.10f)
                        )
                    ),
                    shape
                )
        ) {
            // Soft emerald/gold light, like Nova's glass glow.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(gold.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(620f, 0f),
                            radius = 720f
                        )
                    )
            )
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.965f))
                        .togetherWith(fadeOut() + scaleOut(targetScale = 0.985f))
                },
                label = "island-mode"
            ) { current ->
                when (current) {
                    IslandMode.IDLE -> IdleIsland(
                        state = state,
                        window = window,
                        next = next,
                        schedule = schedule,
                        shownDhikr = shownDhikr,
                        ivory = ivory,
                        muted = muted,
                        gold = gold,
                        onOpen = { screen -> state.navigate(screen); MainWindowRegistry.reveal() }
                    )

                    IslandMode.EXPANDED -> ExpandedIsland(
                        state = state,
                        window = window,
                        next = next,
                        schedule = schedule,
                        shownDhikr = shownDhikr,
                        onShuffleDhikr = onShuffleDhikr,
                        pinned = pinned,
                        onPinnedChange = onPinnedChange,
                        ivory = ivory,
                        muted = muted,
                        gold = gold,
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
                }
            }
        }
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
    onOpen: (DesktopScreen) -> Unit
) {
    val language = state.language
    val now = com.example.desktop.ui.rememberNow()
    var slide by remember { mutableStateOf(0) }
    LaunchedEffect(state.snapshot.animationsEnabled) {
        if (!state.snapshot.animationsEnabled) return@LaunchedEffect
        while (isActive) {
            delay(7_000)
            slide = (slide + 1) % 2
        }
    }
    val clock = localizeDigits(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), language)
    val date = islandShortDate(language)
    val prayerName = next?.let { state.t(it.prayer.nameKey) } ?: tr(language, "الصلاة", "Prayer", "Prière")
    val countdown = next?.let {
        formatClock(it.remainingHours * 3600 + it.remainingMinutes * 60 + it.remainingSeconds, language)
    } ?: "--:--"
    val progress = next?.progressFraction ?: 0f

    Box(Modifier.fillMaxSize().clickable { onOpen(DesktopScreen.PRAYER_TIMES) }) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NourEyes(window, state.snapshot.animationsEnabled, 30.dp)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f).fillMaxHeight()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (slide == 0) {
                        Column {
                            Text(
                                clock,
                                color = ivory,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CairoFontFamily,
                                letterSpacing = 0.4.sp
                            )
                            Text(
                                date,
                                color = muted,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = CairoFontFamily
                            )
                        }
                    } else {
                        Column {
                            Text(
                                tr(language, "ذكر الآن", "Dhikr", "Dhikr"),
                                color = gold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                shownDhikr?.text ?: tr(language, "سبحان الله وبحمده", "Glory be to Allah", "Gloire à Allah"),
                                color = ivory,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = AmiriFontFamily
                            )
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
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = CairoFontFamily
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        countdown,
                        color = ivory,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        tr(language, "متبقي", "left", "restant"),
                        color = muted,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
        // Gold progress line: the share of the current prayer window that has elapsed.
        Box(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth(0.94f)
                .height(2.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                Modifier.fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(gold.copy(alpha = 0.35f), gold)))
            )
        }
    }
}

@Composable
private fun ExpandedIsland(
    state: DesktopState,
    window: java.awt.Window,
    next: com.example.data.prayer.NextPrayerInfo?,
    schedule: com.example.data.prayer.DailyPrayerSchedule?,
    shownDhikr: IslandDhikr?,
    onShuffleDhikr: () -> Unit,
    pinned: Boolean,
    onPinnedChange: (Boolean) -> Unit,
    ivory: Color,
    muted: Color,
    gold: Color,
    onOpenScreen: (DesktopScreen) -> Unit,
    onOpenSettings: () -> Unit
) {
    val language = state.language
    val snapshot = state.snapshot
    val hijri = remember(language, snapshot.hijriDayOffset) {
        PrayerScheduleService.hijriDate(language, snapshot.hijriDayOffset).formattedHijri(language)
    }
    val clock = localizeDigits(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), language)
    val date = formatGregorianLong(language)
    val prayerName = next?.let { state.t(it.prayer.nameKey) } ?: tr(language, "الصلاة", "Prayer", "Prière")
    val countdown = next?.let {
        formatClock(it.remainingHours * 3600 + it.remainingMinutes * 60 + it.remainingSeconds, language)
    } ?: "--:--"
    val prayerTime = next?.let { formatTime(it.prayer.hour24, it.prayer.minute, language) } ?: "--:--"
    val progress = next?.progressFraction ?: 0f

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 16.dp)) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            NourEyes(window, snapshot.animationsEnabled, 34.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    tr(language, "جزيرة نور", "Nour Island", "Île Nour"),
                    color = ivory,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
                Text(
                    tr(language, "Nova Island • سطح المكتب", "Nova Island • desktop", "Nova Island • bureau"),
                    color = gold.copy(alpha = 0.85f),
                    fontSize = 9.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    clock,
                    color = ivory,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
                Text(
                    "$date • $hijri",
                    color = muted,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = { onPinnedChange(!pinned) }, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Filled.PushPin,
                    tr(language, "تثبيت", "Pin", "Épingler"),
                    Modifier.size(16.dp),
                    tint = if (pinned) gold else muted
                )
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Settings, tr(language, "الإعدادات", "Settings", "Réglages"), Modifier.size(17.dp), tint = muted)
            }
            IconButton(onClick = { onPinnedChange(false) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.KeyboardArrowUp, tr(language, "طي", "Collapse", "Réduire"), Modifier.size(20.dp), tint = muted)
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Next prayer
            Surface(
                modifier = Modifier.weight(1.05f).fillMaxHeight().clickable {
                    onOpenScreen(DesktopScreen.PRAYER_TIMES)
                },
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.045f)
            ) {
                Column(
                    Modifier.fillMaxSize().border(
                        1.dp,
                        gold.copy(alpha = 0.22f),
                        RoundedCornerShape(24.dp)
                    ).padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NightsStay, null, Modifier.size(16.dp), tint = gold)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            tr(language, "الصلاة القادمة", "Next prayer", "Prochaine prière"),
                            color = gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(prayerTime, color = muted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        prayerName,
                        color = ivory,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily
                    )
                    Text(
                        countdown,
                        color = gold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        tr(language, "متبقي على الأذان", "until the adhan", "avant l'adhan"),
                        color = muted,
                        fontSize = 10.sp
                    )
                    Spacer(Modifier.weight(1f))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = gold,
                        trackColor = Color.White.copy(alpha = 0.08f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            schedule?.cityName?.takeIf { it.isNotBlank() }
                                ?: tr(language, "موقعك", "Your location", "Votre position"),
                            color = muted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            tr(language, "أوقات الصلاة", "Prayer times", "Horaires"),
                            color = gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(Icons.Filled.ArrowForward, null, Modifier.size(13.dp), tint = gold)
                    }
                }
            }

            // Dhikr of the moment
            Surface(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.04f)
            ) {
                Column(
                    Modifier.fillMaxSize().border(
                        1.dp,
                        Color(0xFF5EEAD4).copy(alpha = 0.18f),
                        RoundedCornerShape(24.dp)
                    ).padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr(language, "ذكر اللحظة", "Dhikr of the moment", "Dhikr du moment"),
                            color = Color(0xFF5EEAD4),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            dhikrKindLabel(shownDhikr?.kind, language),
                            color = muted,
                            fontSize = 9.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        shownDhikr?.text ?: tr(
                            language,
                            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                            "Glory be to Allah and praise Him, glory be to Allah the Tremendous",
                            "Gloire et louange à Allah, gloire à Allah l'Immense"
                        ),
                        color = ivory,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 31.sp,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                    Text(
                        shownDhikr?.reference ?: tr(language, "أذكار", "Azkar", "Azkar"),
                        color = muted,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onShuffleDhikr, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.TouchApp, null, Modifier.size(14.dp), tint = Color(0xFF5EEAD4))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                tr(language, "ذكر آخر", "Another", "Un autre"),
                                fontSize = 10.sp,
                                color = Color(0xFF5EEAD4)
                            )
                        }
                        TextButton(onClick = { onOpenScreen(DesktopScreen.AZKAR) }, modifier = Modifier.weight(1f)) {
                            Text(
                                tr(language, "الأذكار", "Azkar", "Azkar"),
                                fontSize = 10.sp,
                                color = gold
                            )
                            Icon(Icons.Filled.ArrowForward, null, Modifier.size(13.dp), tint = gold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Today's obligatory prayers
        val prayers = schedule?.prayers?.filter { it.isObligatory }.orEmpty()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            prayers.forEach { prayer ->
                val isNext = next?.prayer?.id == prayer.id
                Surface(
                    modifier = Modifier.weight(1f).clickable { onOpenScreen(DesktopScreen.PRAYER_TIMES) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isNext) gold.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.035f)
                ) {
                    Column(
                        Modifier.padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            state.t(prayer.nameKey),
                            color = if (isNext) gold else muted,
                            fontSize = 10.sp,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            formatTime(prayer.hour24, prayer.minute, language),
                            color = if (isNext) ivory else muted.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                tr(language, "يعمل حتى عند تصغير النافذة", "Keeps running while minimised", "Reste actif en arrière-plan"),
                color = muted.copy(alpha = 0.7f),
                fontSize = 8.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onOpenScreen(DesktopScreen.QURAN) }) {
                Text(tr(language, "القرآن", "Quran", "Coran"), fontSize = 9.sp, color = muted)
            }
            TextButton(onClick = { onOpenScreen(DesktopScreen.AZKAR) }) {
                Text(tr(language, "الأذكار", "Azkar", "Azkar"), fontSize = 9.sp, color = muted)
            }
            TextButton(onClick = onOpenSettings) {
                Text(tr(language, "الإعدادات", "Settings", "Réglages"), fontSize = 9.sp, color = muted)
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
            Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (prayerNotice.adhan) Icons.Filled.NotificationsActive else Icons.Filled.NightsStay,
                                null,
                                Modifier.size(12.dp),
                                tint = accent
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (prayerNotice.adhan) {
                                    tr(language, "الأذان", "Adhan", "Adhan")
                                } else {
                                    tr(language, "تنبيه الصلاة", "Prayer heads-up", "Rappel de prière")
                                },
                                color = accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClosePrayer, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Filled.Close, tr(language, "إغلاق", "Close", "Fermer"), Modifier.size(14.dp), tint = muted)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    prayerNotice.title,
                    color = muted,
                    fontSize = 12.sp
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        prayerNotice.prayerName,
                        color = ivory,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        prayerNotice.time,
                        color = accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onOpenPrayer) {
                        Text(
                            tr(language, "أوقات الصلاة", "Prayer times", "Horaires"),
                            color = accent,
                            fontSize = 11.sp
                        )
                        Icon(Icons.Filled.ArrowForward, null, Modifier.size(14.dp), tint = accent)
                    }
                }
                Text(prayerNotice.detail, color = muted, fontSize = 10.sp)
            }
        }
        return
    }

    val reminder = dhikrReminder ?: return
    val accent = reminder.accent
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.14f)) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(dhikrIcon(reminder.item.kind), null, Modifier.size(12.dp), tint = accent)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            dhikrKindLabel(reminder.item.kind, language),
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    tr(language, "مرّر المؤشر للإيقاف المؤقت", "Hover to pause", "Survoler pour suspendre"),
                    color = muted.copy(alpha = 0.65f),
                    fontSize = 8.sp
                )
                IconButton(onClick = onCloseDhikr, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Filled.Close, tr(language, "إغلاق", "Close", "Fermer"), Modifier.size(14.dp), tint = muted)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                reminder.item.text,
                color = ivory,
                fontFamily = AmiriFontFamily,
                fontSize = 23.sp,
                lineHeight = 34.sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    reminder.item.reference,
                    color = muted,
                    fontSize = 9.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(onClick = onOpenAzkar) {
                    Text(tr(language, "فتح الأذكار", "Open azkar", "Ouvrir azkar"), fontSize = 9.sp, color = accent)
                }
            }
            Box(
                Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(2.dp))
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
