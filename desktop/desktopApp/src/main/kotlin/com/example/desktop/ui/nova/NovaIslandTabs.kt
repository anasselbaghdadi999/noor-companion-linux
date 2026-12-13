package com.example.desktop.ui.nova

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.PrayerCalculationMethods
import com.example.data.prayer.PrayerScheduleService
import com.example.data.prayer.PrayerTimesCalculator
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.MainWindowRegistry
import com.example.desktop.platform.NourAudio
import com.example.desktop.platform.nova.NovaDownloadItem
import com.example.desktop.platform.nova.NovaDownloadStatus
import com.example.desktop.platform.nova.NovaDownloads
import com.example.desktop.platform.nova.NovaMedia
import com.example.desktop.platform.nova.NovaRadio
import com.example.desktop.platform.nova.NovaRadioPhase
import com.example.desktop.platform.nova.NovaRadioStations
import com.example.desktop.platform.nova.NovaSystem
import com.example.desktop.platform.nova.NovaSystemSnapshot
import com.example.desktop.platform.nova.NovaTimer
import com.example.desktop.platform.nova.NovaTimerPhase
import com.example.desktop.platform.nova.NovaWeather
import com.example.desktop.platform.nova.NovaDownloadItem as DownloadItem
import com.example.desktop.ui.formatClock
import com.example.desktop.ui.formatTime
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.rememberNow
import com.example.desktop.ui.theme.AmiriFontFamily
import com.example.desktop.ui.theme.CairoFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.state.PrayerAlertMode
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.RecentAdhanRed
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.LocalTime
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

enum class IslandTab(val icon: ImageVector) {
    MEDIA(Icons.Filled.MusicNote),
    RADIO(Icons.Filled.Radio),
    DOWNLOADS(Icons.Filled.Download),
    PRAYER(Icons.Filled.NightsStay),
    TIMER(Icons.Filled.Timer),
    SYSTEM(Icons.Filled.MonitorHeart);

    fun label(language: AppLanguage): String = when (this) {
        MEDIA -> tr(language, "الوسائط", "Media", "Médias")
        RADIO -> tr(language, "الإذاعة", "Radio", "Radio")
        DOWNLOADS -> tr(language, "التنزيلات", "Downloads", "Téléch.")
        PRAYER -> tr(language, "الصلاة", "Prayer", "Prière")
        TIMER -> tr(language, "المؤقت", "Timer", "Minuteur")
        SYSTEM -> tr(language, "النظام", "System", "Système")
    }
}

@Composable
fun IslandTabBar(
    selected: IslandTab,
    language: AppLanguage,
    muted: Color,
    onSelect: (IslandTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.30f))
            .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(50))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        IslandTab.entries.forEach { tab ->
            val active = tab == selected
            Row(
                Modifier
                    .height(26.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(start = 8.dp, end = if (active) 10.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    tab.icon,
                    tab.label(language),
                    Modifier.size(14.dp),
                    tint = if (active) Color.White else muted
                )
                if (active) {
                    Spacer(Modifier.width(5.dp))
                    Text(
                        tab.label(language),
                        color = Color.White,
                        fontSize = 11.sp, lineHeight = 14.1.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier,
    borderColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.04f)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun GoldSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    gold: Color
) {
    var barWidth by remember { mutableStateOf(0) }
    val fraction = value.coerceIn(0f, 1f)

    Box(
        modifier
            .height(20.dp)
            .onSizeChanged { barWidth = it.width }
            .pointerInput(enabled, barWidth) {
                if (!enabled || barWidth <= 0) return@pointerInput
                fun update(x: Float) {
                    onValueChange((x / barWidth).coerceIn(0f, 1f))
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    update(down.position.x)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        update(change.position.x)
                        change.consume()
                    }
                    onValueChangeFinished?.invoke()
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val trackHeight = 3.dp.toPx()
            val thumbWidth = 3.dp.toPx()
            val thumbHeight = 13.dp.toPx()
            val usable = (size.width - thumbWidth).coerceAtLeast(1f)
            val thumbX = thumbWidth / 2f + usable * fraction
            val trackColor = if (enabled) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f)

            drawRoundRect(
                color = trackColor,
                topLeft = Offset(thumbWidth / 2f, cy - trackHeight / 2f),
                size = Size(usable, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f)
            )
            if (fraction > 0f) {
                drawRoundRect(
                    color = if (enabled) gold.copy(alpha = 0.85f) else gold.copy(alpha = 0.30f),
                    topLeft = Offset(thumbWidth / 2f, cy - trackHeight / 2f),
                    size = Size(usable * fraction, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f)
                )
            }
            drawRoundRect(
                color = if (enabled) gold else Color.White.copy(alpha = 0.22f),
                topLeft = Offset(thumbX - thumbWidth / 2f, cy - thumbHeight / 2f),
                size = Size(thumbWidth, thumbHeight),
                cornerRadius = CornerRadius(thumbWidth / 2f)
            )
        }
    }
}

@Composable
private fun TinyButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(28.dp).clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.05f)
    ) {
        Row(
            Modifier.padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, Modifier.size(13.dp), tint = if (enabled) tint else tint.copy(alpha = 0.35f))
            Spacer(Modifier.width(5.dp))
            Text(label, color = if (enabled) tint else tint.copy(alpha = 0.35f), fontSize = 9.sp, lineHeight = 11.5.sp, maxLines = 1)
        }
    }
}

private fun mediaTime(ms: Long): String {
    val safe = (ms.coerceAtLeast(0L) / 1000L)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

private fun novaBytes(value: Long): String {
    if (value < 0) return "—"
    if (value < 1024) return "$value B"
    val kb = value / 1024.0
    if (kb < 1024) return "%.0f KB".format(kb)
    val mb = kb / 1024.0
    if (mb < 1024) return "%.1f MB".format(mb)
    return "%.2f GB".format(mb / 1024.0)
}

private fun novaSpeed(value: Long): String = if (value <= 0) "" else "${novaBytes(value)}/s"

private fun localize(value: String, language: AppLanguage): String = localizeDigits(value, language)

/* -------------------------------------------------------------------------------------------------
 * MEDIA
 * ------------------------------------------------------------------------------------------------- */

@Composable
fun MediaIslandTab(
    state: DesktopState,
    gold: Color,
    ivory: Color,
    muted: Color,
    onMiniPlayer: () -> Unit
) {
    val language = state.language
    LaunchedEffect(Unit) { NovaMedia.ensureStarted() }
    val media = NovaMedia.state
    val now = rememberNow(500)
    var seekDraft by remember { mutableStateOf<Float?>(null) }
    var volumeDraft by remember { mutableStateOf(media.volume) }
    LaunchedEffect(media.volume) { volumeDraft = media.volume }

    val duration = media.durationMs
    val livePosition = if (media.playing) {
        media.positionMs + (now - media.updatedAt).coerceAtLeast(0L)
    } else {
        media.positionMs
    }.coerceAtLeast(0L)
    val position = (seekDraft?.let { (it * duration).toLong() } ?: livePosition).coerceAtMost(
        if (duration > 0) duration else Long.MAX_VALUE
    )

    Row(
        Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Artwork with a soft radial glow behind it, like the original player.
        Box(Modifier.size(120.dp)) {
            val shape = RoundedCornerShape(24.dp)
            Canvas(Modifier.fillMaxSize()) {
                val glowRadius = size.minDimension * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF6B4EE6).copy(alpha = 0.42f),
                            Color(0xFF2A6DB5).copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = center + Offset(0f, size.height * 0.10f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center + Offset(0f, size.height * 0.10f)
                )
            }
            Box(
                Modifier.size(120.dp)
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.16f), shape),
                contentAlignment = Alignment.Center
            ) {
                val art = NovaMedia.artwork
                if (art != null) {
                    Image(
                        art,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(shape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Filled.MusicNote,
                        null,
                        Modifier.size(40.dp),
                        tint = ivory.copy(alpha = 0.5f)
                    )
                }
            }
        }

        Column(
            Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            // Title, artist, equaliser and pop-out button.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        media.title.ifBlank {
                            tr(language, "لا يوجد شيء قيد التشغيل", "Nothing playing", "Rien en lecture")
                        },
                        color = ivory,
                        fontSize = 16.sp, lineHeight = 20.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = CairoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        listOf(media.artist, media.album).filter { it.isNotBlank() }.joinToString(" · ")
                            .ifBlank {
                                if (media.available) {
                                    tr(language, "فنان غير معروف", "Unknown artist", "Artiste inconnu")
                                } else {
                                    tr(
                                        language,
                                        "شغّل شيئاً في VLC أو Spotify أو المتصفح",
                                        "Play something in VLC, Spotify or your browser",
                                        "Lancez VLC, Spotify ou votre navigateur"
                                    )
                                }
                            },
                        color = muted,
                        fontSize = 12.sp, lineHeight = 15.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (media.playing) {
                    MusicWaves(gold)
                }
                IconButton(
                    onClick = onMiniPlayer,
                    enabled = media.available,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        Icons.Filled.PictureInPictureAlt,
                        tr(language, "مشغّل مصغّر", "Mini player", "Mini lecteur"),
                        Modifier.size(15.dp),
                        tint = if (media.available) muted else muted.copy(alpha = 0.35f)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Seek row.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    mediaTime(position),
                    color = muted.copy(alpha = 0.85f),
                    fontSize = 10.sp, lineHeight = 12.8.sp,
                    modifier = Modifier.width(36.dp)
                )
                GoldSlider(
                    value = if (duration > 0) position.toFloat() / duration else 0f,
                    onValueChange = { if (duration > 0) seekDraft = it },
                    onValueChangeFinished = {
                        val draft = seekDraft
                        if (draft != null && duration > 0) NovaMedia.seekTo(draft * duration / 1000.0)
                        seekDraft = null
                    },
                    enabled = duration > 0 && media.available,
                    modifier = Modifier.weight(1f),
                    gold = gold
                )
                Text(
                    if (duration > 0) mediaTime(duration) else "--:--",
                    color = muted.copy(alpha = 0.85f),
                    fontSize = 10.sp, lineHeight = 12.8.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(38.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            // Transport + volume, the row that defines the original layout.
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { NovaMedia.previous() }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.SkipPrevious,
                        tr(language, "السابق", "Previous", "Précédent"),
                        Modifier.size(20.dp),
                        tint = ivory
                    )
                }
                Surface(
                    modifier = Modifier.size(42.dp).clickable { NovaMedia.playPause() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            if (media.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            tr(language, "تشغيل", "Play", "Lecture"),
                            Modifier.size(24.dp),
                            tint = ivory
                        )
                    }
                }
                IconButton(onClick = { NovaMedia.next() }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.SkipNext,
                        tr(language, "التالي", "Next", "Suivant"),
                        Modifier.size(20.dp),
                        tint = ivory
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { NovaMedia.toggleMute() },
                    enabled = media.available,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        if (media.muted || volumeDraft <= 0.001f) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                        tr(language, "كتم", "Mute", "Muet"),
                        Modifier.size(16.dp),
                        tint = muted
                    )
                }
                GoldSlider(
                    value = volumeDraft,
                    onValueChange = { volumeDraft = it },
                    onValueChangeFinished = { NovaMedia.setVolume(volumeDraft) },
                    enabled = media.available,
                    modifier = Modifier.width(96.dp),
                    gold = gold
                )
                Text(
                    localize("${(volumeDraft * 100).toInt()}%", language),
                    color = muted,
                    fontSize = 10.sp, lineHeight = 12.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun MusicWaves(color: Color) {
    val transition = rememberInfiniteTransition(label = "eq")
    Row(
        Modifier.height(18.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        listOf(0, 220, 90, 320, 60).forEachIndexed { index, delay ->
            val base = listOf(7, 14, 10, 17, 8)[index].dp
            val height by transition.animateFloat(
                initialValue = base.value * 0.45f,
                targetValue = base.value.toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 620 + index * 90, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(delay)
                ),
                label = "bar$index"
            )
            Box(
                Modifier
                    .width(3.dp)
                    .height(height.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color.copy(alpha = 0.95f))
            )
        }
    }
}

/* -------------------------------------------------------------------------------------------------
 * RADIO
 * ------------------------------------------------------------------------------------------------- */

@Composable
fun RadioIslandTab(
    state: DesktopState,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    val language = state.language
    val snapshot = state.snapshot
    LaunchedEffect(
        snapshot.novaIslandRadioStationId,
        snapshot.novaIslandRadioVolume,
        snapshot.novaIslandRadioPauseAtPrayer
    ) {
        NovaRadio.configure(
            snapshot.novaIslandRadioStationId,
            snapshot.novaIslandRadioVolume,
            snapshot.novaIslandRadioPauseAtPrayer
        )
    }
    val radio = NovaRadio.state
    var search by remember { mutableStateOf("") }
    var volumeDraft by remember { mutableStateOf(radio.volume) }
    LaunchedEffect(radio.volume) { volumeDraft = radio.volume }

    val filtered = remember(search) {
        val q = search.trim()
        NovaRadioStations.all.filter {
            q.isBlank() || it.name.contains(q, ignoreCase = true) ||
                it.group.contains(q, ignoreCase = true) ||
                it.searchTerms.contains(q, ignoreCase = true)
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.group } }

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Now-playing card.
        Column(
            Modifier.width(170.dp).fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.5.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(
                        Brush.radialGradient(listOf(gold.copy(alpha = 0.30f), Color.Transparent))
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Radio, null, Modifier.size(22.dp), tint = gold)
                    if (radio.playing) {
                        Box(
                            Modifier.align(Alignment.TopEnd).size(7.dp)
                                .clip(CircleShape).background(Color(0xFF4ADE80))
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        radio.stationName,
                        color = ivory,
                        fontSize = 11.sp, lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        radio.group.ifBlank { tr(language, "راديو القرآن", "Quran radio", "Radio du Coran") },
                        color = gold.copy(alpha = 0.85f),
                        fontSize = 8.sp, lineHeight = 10.2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        radioPhaseLabel(radio.phase, radio.live, radio.reconnectAttempt, language),
                        color = when (radio.phase) {
                            NovaRadioPhase.PLAYING -> Color(0xFF5EEAD4)
                            NovaRadioPhase.RECONNECTING, NovaRadioPhase.ERROR -> Color(0xFFFF9A8B)
                            else -> muted
                        },
                        fontSize = 8.sp, lineHeight = 10.2.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(34.dp).clickable { NovaRadio.toggle() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            if (radio.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            null,
                            Modifier.size(20.dp),
                            tint = ivory
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.VolumeUp, null, Modifier.size(12.dp), tint = muted)
                Spacer(Modifier.width(3.dp))
                GoldSlider(
                    value = volumeDraft,
                    onValueChange = {
                        volumeDraft = it
                        NovaRadio.setVolume(it)
                    },
                    onValueChangeFinished = {
                        NovaRadio.setVolume(volumeDraft)
                        state.setNovaIslandRadioVolume((volumeDraft * 100).toInt())
                    },
                    modifier = Modifier.weight(1f),
                    gold = gold
                )
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr(language, "إيقاف عند الأذان", "Stop at adhan", "Arrêt à l'adhan"),
                    color = muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = snapshot.novaIslandRadioPauseAtPrayer,
                    onCheckedChange = { state.setNovaIslandRadioPauseAtPrayer(it) },
                    modifier = Modifier.height(20.dp),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = gold,
                        checkedTrackColor = gold.copy(alpha = 0.3f),
                        uncheckedThumbColor = muted,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                    )
                )
            }
        }

        // Station list with search.
        Column(
            Modifier.weight(1f).fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr(language, "محطات القرآن", "Quran stations", "Stations du Coran"),
                    color = Color(0xFF5EEAD4),
                    fontSize = 10.sp, lineHeight = 12.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(localize("${filtered.size}", language), color = muted, fontSize = 8.sp, lineHeight = 10.2.sp)
            }
            Spacer(Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = Color.Black.copy(alpha = 0.22f),
                modifier = Modifier.fillMaxWidth().height(26.dp)
            ) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, null, Modifier.size(12.dp), tint = muted)
                    Spacer(Modifier.width(5.dp))
                    Box(Modifier.weight(1f)) {
                        if (search.isBlank()) {
                            Text(
                                tr(language, "ابحث عن قارئ أو إذاعة", "Search reciters or stations", "Rechercher"),
                                color = muted.copy(alpha = 0.7f),
                                fontSize = 9.sp, lineHeight = 11.5.sp
                            )
                        }
                        BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = ivory, fontSize = 9.sp, lineHeight = 11.5.sp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (search.isNotBlank()) {
                        Icon(
                            Icons.Filled.Close,
                            null,
                            Modifier.size(12.dp).clickable { search = "" },
                            tint = muted
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            LazyColumn(Modifier.fillMaxSize()) {
                grouped.forEach { (group, stations) ->
                    item(key = "g-$group") {
                        Text(
                            group,
                            color = gold.copy(alpha = 0.8f),
                            fontSize = 7.sp, lineHeight = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 3.dp, bottom = 1.dp, start = 2.dp)
                        )
                    }
                    items(stations, key = { it.id }) { station ->
                        val selected = station.id == radio.stationId
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) gold.copy(alpha = 0.13f) else Color.Transparent)
                                .clickable {
                                    state.setNovaIslandRadioStation(station.id)
                                    NovaRadio.openStation(station.id)
                                }
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (selected && radio.playing) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                                null,
                                Modifier.size(11.dp),
                                tint = if (selected) gold else muted.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                station.name,
                                color = if (selected) gold else ivory.copy(alpha = 0.9f),
                                fontSize = 9.sp, lineHeight = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!station.live) {
                                Text(
                                    tr(language, "تلاوة", "Surah", "Sourate"),
                                    color = muted.copy(alpha = 0.6f),
                                    fontSize = 7.sp, lineHeight = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun radioPhaseLabel(
    phase: NovaRadioPhase,
    live: Boolean,
    attempt: Int,
    language: AppLanguage
): String = when (phase) {
    NovaRadioPhase.STOPPED -> tr(language, "اضغط للتشغيل", "Press play", "Appuyez sur lecture")
    NovaRadioPhase.CONNECTING -> tr(language, "جارٍ الاتصال…", "Connecting…", "Connexion…")
    NovaRadioPhase.PLAYING -> if (live) {
        tr(language, "بث مباشر", "Live stream", "En direct")
    } else {
        tr(language, "تلاوة", "Recitation", "Récitation")
    }
    NovaRadioPhase.RECONNECTING ->
        tr(language, "إعادة الاتصال… ($attempt)", "Reconnecting… ($attempt)", "Reconnexion… ($attempt)")
    NovaRadioPhase.PAUSED_FOR_PRAYER ->
        tr(language, "متوقفة لوقت الصلاة", "Stopped for prayer", "Arrêtée pour la prière")
    NovaRadioPhase.ERROR -> tr(language, "تعذّر الاتصال", "Connection failed", "Connexion échouée")
}

/* -------------------------------------------------------------------------------------------------
 * DOWNLOADS
 * ------------------------------------------------------------------------------------------------- */

@Composable
fun DownloadsIslandTab(
    state: DesktopState,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    LaunchedEffect(Unit) { NovaDownloads.configure(state.paths, state.language) }
    val language = state.language
    val items = NovaDownloads.items
    val active = items.count { it.status == NovaDownloadStatus.DOWNLOADING }
    val overall = NovaDownloads.overallProgress
    var urlDraft by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(
            Modifier.fillMaxWidth().height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Summary card.
            Row(
                Modifier.width(216.dp).fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    val ringStroke = 5.dp
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = ringStroke.toPx()
                        val inset = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = Color.White.copy(alpha = 0.10f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                        if (overall != null) {
                            drawArc(
                                color = gold,
                                startAngle = -90f,
                                sweepAngle = 360f * overall.coerceIn(0f, 1f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                        } else if (active > 0) {
                            drawArc(
                                color = gold.copy(alpha = 0.6f),
                                startAngle = -90f,
                                sweepAngle = 96f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        localize("$active", language),
                        color = gold,
                        fontSize = 13.sp, lineHeight = 16.6.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        tr(language, "التنزيلات", "Downloads", "Téléchargements"),
                        color = ivory,
                        fontSize = 12.sp, lineHeight = 15.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        novaSpeed(NovaDownloads.totalSpeed).ifBlank {
                            tr(language, "لا يوجد تنزيل", "idle", "inactif")
                        },
                        color = Color(0xFF5EEAD4),
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            NovaDownloads.folder.fileName?.toString() ?: "Downloads",
                            color = muted,
                            fontSize = 8.sp, lineHeight = 10.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Filled.FolderOpen,
                            tr(language, "المجلد", "Folder", "Dossier"),
                            Modifier.size(13.dp).clickable { NovaDownloads.openFolder() },
                            tint = muted
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Filled.Delete,
                            tr(language, "مسح", "Clear", "Effacer"),
                            Modifier.size(13.dp).clickable { NovaDownloads.dismissCompleted() },
                            tint = muted
                        )
                    }
                }
            }

            // Add link card.
            Column(
                Modifier.weight(1f).fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    tr(language, "إضافة رابط تنزيل", "Add a download link", "Ajouter un lien"),
                    color = Color(0xFF5EEAD4),
                    fontSize = 9.sp, lineHeight = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = Color.Black.copy(alpha = 0.22f),
                        modifier = Modifier.weight(1f).height(28.dp)
                    ) {
                        Box(
                            Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (urlDraft.isBlank()) {
                                Text("https://…", color = muted.copy(alpha = 0.6f), fontSize = 9.sp, lineHeight = 11.5.sp)
                            }
                            BasicTextField(
                                value = urlDraft,
                                onValueChange = { urlDraft = it },
                                textStyle = MaterialTheme.typography.bodySmall.copy(color = ivory, fontSize = 9.sp, lineHeight = 11.5.sp),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.height(28.dp).clickable {
                            if (NovaDownloads.download(urlDraft)) urlDraft = ""
                        },
                        shape = RoundedCornerShape(9.dp),
                        color = gold.copy(alpha = 0.18f)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 9.dp).fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Download, null, Modifier.size(13.dp), tint = gold)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                tr(language, "تنزيل", "Get", "Obtenir"),
                                color = gold,
                                fontSize = 9.sp, lineHeight = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Downloads list.
        Column(
            Modifier.fillMaxWidth().weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Download, null, Modifier.size(16.dp), tint = gold.copy(alpha = 0.5f))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            tr(language, "لا توجد تنزيلات بعد", "No downloads yet", "Aucun téléchargement"),
                            color = muted,
                            fontSize = 10.sp, lineHeight = 12.8.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        DownloadRow(item, language, gold, ivory, muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadRing(progress: Float?, active: Boolean, color: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val stroke = 7.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        drawArc(
            color = Color.White.copy(alpha = 0.08f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        if (progress != null) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        } else if (active) {
            drawArc(
                color = color.copy(alpha = 0.6f),
                startAngle = -90f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun DownloadRow(
    item: NovaDownloadItem,
    language: AppLanguage,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    val statusColor = when (item.status) {
        NovaDownloadStatus.DOWNLOADING -> Color(0xFF5EEAD4)
        NovaDownloadStatus.PAUSED -> Color(0xFFFFD479)
        NovaDownloadStatus.COMPLETED -> Color(0xFF4ADE80)
        NovaDownloadStatus.ERROR -> Color(0xFFFF9A8B)
    }
    val icon = when (item.status) {
        NovaDownloadStatus.DOWNLOADING -> Icons.Filled.Download
        NovaDownloadStatus.PAUSED -> Icons.Filled.Pause
        NovaDownloadStatus.COMPLETED -> Icons.Filled.Download
        NovaDownloadStatus.ERROR -> Icons.Filled.Close
    }
    val meta = when (item.status) {
        NovaDownloadStatus.DOWNLOADING -> {
            val total = if (item.total > 0) novaBytes(item.total) else "?"
            val eta = item.etaSeconds?.let {
                tr(language, " • باقي ${formatClock(it, language)}", " • ${formatClock(it, language)} left", " • ${formatClock(it, language)} restant")
            }.orEmpty()
            "${novaBytes(item.downloaded)} / $total" + eta
        }
        NovaDownloadStatus.PAUSED -> tr(language, "متوقف مؤقتاً", "Paused", "En pause")
        NovaDownloadStatus.COMPLETED -> novaBytes(item.downloaded)
        NovaDownloadStatus.ERROR ->
            item.error ?: tr(language, "فشل التنزيل", "Failed", "Échec")
    }

    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.13f))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(15.dp), tint = statusColor)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.name,
                    color = ivory,
                    fontSize = 10.sp, lineHeight = 12.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (item.managed) {
                    Text(
                        tr(language, "نور", "Nour", "Nour"),
                        color = gold.copy(alpha = 0.7f),
                        fontSize = 7.sp, lineHeight = 9.sp
                    )
                }
            }
            if (item.status == NovaDownloadStatus.DOWNLOADING) {
                val fraction = item.progress
                Spacer(Modifier.height(3.dp))
                if (fraction != null) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                        color = statusColor,
                        trackColor = Color.White.copy(alpha = 0.08f)
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                        color = statusColor,
                        trackColor = Color.White.copy(alpha = 0.08f)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    meta,
                    color = if (item.status == NovaDownloadStatus.ERROR) statusColor else muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val speed = novaSpeed(item.speed)
                if (speed.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Text(speed, color = statusColor, fontSize = 8.sp, lineHeight = 10.2.sp)
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        if (item.managed && item.status == NovaDownloadStatus.DOWNLOADING) {
            IconButton(onClick = { NovaDownloads.pause(item.id) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Pause, null, Modifier.size(14.dp), tint = gold)
            }
        } else if (item.managed && item.status == NovaDownloadStatus.PAUSED) {
            IconButton(onClick = { NovaDownloads.resume(item.id) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.PlayArrow, null, Modifier.size(14.dp), tint = Color(0xFF4ADE80))
            }
        } else if (item.status == NovaDownloadStatus.COMPLETED) {
            IconButton(onClick = { NovaDownloads.open(item) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.OpenInNew, null, Modifier.size(14.dp), tint = gold)
            }
        } else {
            IconButton(onClick = { NovaDownloads.reveal(item) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.FolderOpen, null, Modifier.size(14.dp), tint = muted)
            }
        }
        if (item.managed) {
            IconButton(onClick = { NovaDownloads.remove(item.id) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Delete, null, Modifier.size(13.dp), tint = muted.copy(alpha = 0.7f))
            }
        }
    }
}

/* -------------------------------------------------------------------------------------------------
 * PRAYER
 * ------------------------------------------------------------------------------------------------- */

private data class PrayerRowUi(val id: Int, val name: String, val time: String)

private fun minutesBefore(hour: Int, minute: Int, delta: Int): Pair<Int, Int> {
    val total = (((hour * 60 + minute - delta) % 1440) + 1440) % 1440
    return total / 60 to total % 60
}

@Composable
fun PrayerIslandTab(
    state: DesktopState,
    schedule: com.example.data.prayer.DailyPrayerSchedule?,
    next: com.example.data.prayer.NextPrayerInfo?,
    gold: Color,
    ivory: Color,
    muted: Color,
    onOpenFull: () -> Unit
) {
    val language = state.language
    val snapshot = state.snapshot
    LaunchedEffect(
        snapshot.novaIslandRadioStationId,
        snapshot.novaIslandRadioVolume,
        snapshot.novaIslandRadioPauseAtPrayer
    ) {
        NovaRadio.configure(
            snapshot.novaIslandRadioStationId,
            snapshot.novaIslandRadioVolume,
            snapshot.novaIslandRadioPauseAtPrayer
        )
    }
    val now = rememberNow()
    val nowSeconds = (now / 1000L) % 86_400L
    val hijri = remember(language, snapshot.hijriDayOffset, now / 60_000L) {
        runCatching { PrayerScheduleService.hijriDate(language, snapshot.hijriDayOffset) }.getOrNull()
    }
    val method = PrayerCalculationMethods.byId(snapshot.calculationMethodId)
    val prayerName = next?.let { state.t(it.prayer.nameKey) }
        ?: tr(language, "الصلاة", "Prayer", "Prière")
    val recentAdhan = next?.isPostAdhanGrace == true
    val accent = if (recentAdhan) RecentAdhanRed else gold
    val countdown = next?.let {
        if (recentAdhan) localizeDigits(it.postAdhanMmSs, language)
        else formatClock(it.remainingHours * 3600L + it.remainingMinutes * 60L + it.remainingSeconds, language)
    } ?: "--:--"
    val prayerTime = next?.let { formatTime(it.prayer.hour24, it.prayer.minute, language) } ?: "--:--"
    val progress = next?.let {
        if (recentAdhan) 1f - it.progressFraction else it.progressFraction
    } ?: 0f
    val prayerStatusLabel = if (next != null && next.isPostAdhanGrace) {
        PrayerTimesCalculator.formatPostAdhanElapsedLabel(language, next.postAdhanElapsedSeconds)
    } else {
        tr(language, "متبقي على الأذان", "until the adhan", "avant l'adhan")
    }
    val fajr = schedule?.prayers?.firstOrNull { it.id == 1 }
    val maghrib = schedule?.prayers?.firstOrNull { it.id == 5 }
    val sam = schedule?.let { s ->
        s.prayers.firstOrNull { it.id == 1 }?.let { f ->
            val t = minutesBefore(f.hour24, f.minute, 10)
            PrayerRowUi(0, tr(language, "الإمساك", "Imsak", "Imsak"), formatTime(t.first, t.second, language))
        }
    }
    val rows = buildList {
        sam?.let { add(it) }
        schedule?.prayers?.forEach { prayer ->
            add(PrayerRowUi(prayer.id, state.t(prayer.nameKey), formatTime(prayer.hour24, prayer.minute, language)))
        }
    }
    val ramadan = hijri?.hijriMonth == 9
    val iftarIn = maghrib?.let {
        val target = it.hour24 * 3600L + it.minute * 60L
        ((target - nowSeconds) % 86_400L + 86_400L) % 86_400L
    } ?: 0L
    val imsakIn = fajr?.let {
        val target = it.hour24 * 3600L + it.minute * 60L - 600L
        ((target - nowSeconds) % 86_400L + 86_400L) % 86_400L
    } ?: 0L
    val maghribSeconds = maghrib?.let { it.hour24 * 3600L + it.minute * 60L } ?: 0L
    val beforeIftar = maghrib != null && nowSeconds < maghribSeconds
    val ramadanRemaining = if (beforeIftar) iftarIn else imsakIn
    val radioPlaying = NovaRadio.state.playing

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Next prayer.
        Column(
            Modifier.weight(1.15f).fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.5.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.NightsStay, null, Modifier.size(11.dp), tint = accent)
                Spacer(Modifier.width(5.dp))
                Text(
                    if (recentAdhan) {
                        tr(language, "أُذّن قبل قليل", "Adhan called", "Adhan récent")
                    } else {
                        tr(language, "الصلاة القادمة", "Next prayer", "Prochaine prière")
                    },
                    color = accent,
                    fontSize = 9.sp, lineHeight = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(prayerTime, color = muted, fontSize = 9.sp, lineHeight = 11.5.sp)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                prayerName,
                color = ivory,
                fontSize = 18.sp, lineHeight = 23.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CairoFontFamily
            )
            Text(
                countdown,
                color = accent,
                fontSize = 21.sp, lineHeight = 26.9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CairoFontFamily,
                letterSpacing = 0.6.sp
            )
            Text(
                prayerStatusLabel,
                color = if (recentAdhan) RecentAdhanRed else muted,
                fontSize = 8.sp, lineHeight = 10.2.sp,
                fontWeight = if (recentAdhan) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.08f)
            )
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.WbTwilight, null, Modifier.size(10.dp), tint = muted)
                Spacer(Modifier.width(4.dp))
                Text(
                    schedule?.cityName?.takeIf { it.isNotBlank() }
                        ?: snapshot.userCityName.takeIf { it.isNotBlank() }
                        ?: tr(language, "موقعك", "Your location", "Votre position"),
                    color = muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    state.t(method.nameKey),
                    color = muted,
                    fontSize = 7.sp,
                    lineHeight = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 72.dp)
                )
            }
            if (ramadan) {
                Spacer(Modifier.height(4.dp))
                Text(
                    (if (beforeIftar) tr(language, "الإفطار بعد ", "Iftar in ", "Iftar dans ")
                    else tr(language, "الإمساك بعد ", "Imsak in ", "Imsak dans ")) +
                        formatClock(ramadanRemaining, language),
                    color = gold,
                    fontSize = 9.sp, lineHeight = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = { state.setNovaIslandPrayerAlertsEnabled(!snapshot.novaIslandPrayerAlertsEnabled) },
                    modifier = Modifier.size(22.dp)
                ) {
                    Icon(
                        if (snapshot.novaIslandPrayerAlertsEnabled) Icons.Filled.NotificationsActive
                        else Icons.Filled.NotificationsOff,
                        tr(language, "التنبيهات", "Alerts", "Alertes"),
                        Modifier.size(13.dp),
                        tint = if (snapshot.novaIslandPrayerAlertsEnabled) gold else muted
                    )
                }
                IconButton(
                    onClick = {
                        if (radioPlaying) {
                            NovaRadio.stop()
                        } else {
                            NovaRadio.configure(
                                snapshot.novaIslandRadioStationId,
                                snapshot.novaIslandRadioVolume,
                                snapshot.novaIslandRadioPauseAtPrayer
                            )
                            NovaRadio.play()
                        }
                    },
                    modifier = Modifier.size(22.dp)
                ) {
                    Icon(
                        if (radioPlaying) Icons.Filled.Pause else Icons.Filled.Radio,
                        tr(language, "الإذاعة", "Radio", "Radio"),
                        Modifier.size(13.dp),
                        tint = if (radioPlaying) Color(0xFF5EEAD4) else gold
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    tr(language, "التفاصيل", "Details", "Détails"),
                    color = muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    modifier = Modifier.clickable { onOpenFull() }
                )
                Icon(Icons.Filled.ArrowForward, null, Modifier.size(10.dp), tint = muted)
            }
        }

        // Today's times.
        Column(
            Modifier.weight(0.9f).fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                tr(language, "مواقيت اليوم", "Today's times", "Horaires du jour"),
                color = Color(0xFF5EEAD4),
                fontSize = 9.sp, lineHeight = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            rows.forEach { row ->
                val isNext = next?.prayer?.id == row.id
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isNext) gold.copy(alpha = 0.14f) else Color.Transparent)
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        row.name,
                        color = if (isNext) gold else ivory.copy(alpha = 0.86f),
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        row.time,
                        color = if (isNext) ivory else muted,
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                hijri?.formattedHijri(language) ?: "",
                color = muted.copy(alpha = 0.75f),
                fontSize = 7.sp, lineHeight = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Adhan sound options.
        Column(
            Modifier.width(150.dp).fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                tr(language, "صوت الأذان", "Adhan sound", "Son de l'adhan"),
                color = gold,
                fontSize = 9.sp, lineHeight = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                PrayerAlertMode.entries.forEach { mode ->
                    val label = when (mode) {
                        PrayerAlertMode.FULL_ADHAN -> tr(language, "كامل", "Full", "Complet")
                        PrayerAlertMode.SHORT_TAKBEER -> tr(language, "تكبير", "Takbeer", "Takbir")
                        PrayerAlertMode.VIBRATION_ONLY -> tr(language, "اهتزاز", "Vibe", "Vibreur")
                        PrayerAlertMode.SILENT -> tr(language, "صامت", "Silent", "Muet")
                    }
                    val active = snapshot.prayerAlertMode == mode
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = if (active) gold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
                        modifier = Modifier.weight(1f).clickable { state.setAlertMode(mode) }
                    ) {
                        Text(
                            label,
                            color = if (active) gold else muted,
                            fontSize = 6.5.sp, lineHeight = 8.3.sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            CompactAdhanRow(
                language = language,
                label = tr(language, "أذان مخصص", "Custom adhan", "Adhan perso"),
                path = snapshot.customAdhanPath,
                gold = gold,
                ivory = ivory,
                muted = muted,
                onPick = {
                    pickAudioFile(tr(language, "اختر ملف الأذان", "Choose adhan audio", "Choisir l'adhan")) { path ->
                        state.setCustomAdhanPath(path)
                    }
                },
                onClear = { state.setCustomAdhanPath("") }
            )
            CompactAdhanRow(
                language = language,
                label = tr(language, "أذان الفجر", "Fajr adhan", "Adhan Fajr"),
                path = snapshot.customFajrAdhanPath,
                gold = gold,
                ivory = ivory,
                muted = muted,
                onPick = {
                    pickAudioFile(tr(language, "اختر أذان الفجر", "Choose Fajr audio", "Choisir l'adhan du Fajr")) { path ->
                        state.setCustomFajrAdhanPath(path)
                    }
                },
                onClear = { state.setCustomFajrAdhanPath("") }
            )
        }
    }
}

@Composable
private fun CompactAdhanRow(
    language: AppLanguage,
    label: String,
    path: String,
    gold: Color,
    ivory: Color,
    muted: Color,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = muted,
            fontSize = 7.sp,
            lineHeight = 9.sp,
            maxLines = 1
        )
        Spacer(Modifier.width(5.dp))
        Text(
            if (path.isBlank()) {
                tr(language, "المرفق مع نور", "Bundled", "Fourni")
            } else {
                File(path).name
            },
            color = if (path.isBlank()) muted.copy(alpha = 0.55f) else ivory,
            fontSize = 7.5.sp,
            lineHeight = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (path.isNotBlank()) {
            Icon(
                Icons.Filled.Close,
                tr(language, "مسح", "Clear", "Effacer"),
                Modifier.size(10.dp).clickable { onClear() },
                tint = muted
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            tr(language, "اختيار", "Choose", "Choisir"),
            color = gold,
            fontSize = 7.5.sp,
            lineHeight = 10.sp,
            maxLines = 1,
            modifier = Modifier.clickable { onPick() }
        )
    }
}

@Composable
private fun AdhanFileRow(
    language: AppLanguage,
    label: String,
    path: String,
    gold: Color,
    ivory: Color,
    muted: Color,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = muted, fontSize = 8.sp, lineHeight = 10.2.sp)
            Text(
                if (path.isBlank()) {
                    tr(language, "الأذان المرفق مع نور", "Nour's bundled adhan", "Adhan fourni avec Nour")
                } else {
                    File(path).name
                },
                color = if (path.isBlank()) muted.copy(alpha = 0.6f) else ivory,
                fontSize = 9.sp, lineHeight = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (path.isNotBlank()) {
            IconButton(onClick = {
                NourAudio.playFile(File(path), label, isAdhan = true)
            }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.PlayArrow, null, Modifier.size(14.dp), tint = gold)
            }
            IconButton(onClick = onClear, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Close, null, Modifier.size(12.dp), tint = muted)
            }
        }
        TextButton(onClick = onPick) {
            Text(
                tr(language, "اختيار", "Choose", "Choisir"),
                color = gold,
                fontSize = 8.sp, lineHeight = 10.2.sp
            )
        }
    }
}

private fun pickAudioFile(title: String, onPicked: (String) -> Unit) {
    runCatching {
        val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD)
        dialog.setFilenameFilter { _, name ->
            val lower = name.lowercase()
            lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".m4a") ||
                lower.endsWith(".ogg") || lower.endsWith(".flac") || lower.endsWith(".aac")
        }
        dialog.isVisible = true
        val file = dialog.file ?: return
        val directory = dialog.directory ?: return
        onPicked(File(directory, file).absolutePath)
    }
}

/* -------------------------------------------------------------------------------------------------
 * TIMER
 * ------------------------------------------------------------------------------------------------- */

@Composable
fun TimerIslandTab(
    state: DesktopState,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    val language = state.language
    val snapshot = state.snapshot
    LaunchedEffect(
        snapshot.novaIslandTimerFocusMinutes,
        snapshot.novaIslandTimerBreakMinutes,
        snapshot.novaIslandTimerLongBreakMinutes
    ) {
        NovaTimer.configure(
            snapshot.novaIslandTimerFocusMinutes,
            snapshot.novaIslandTimerBreakMinutes,
            snapshot.novaIslandTimerLongBreakMinutes
        )
    }
    val timer = NovaTimer.state
    val remaining = when {
        timer.remainingSeconds > 0 -> timer.remainingSeconds.toLong()
        timer.totalSeconds > 0 -> timer.totalSeconds.toLong()
        else -> 0L
    }
    val phaseLabel = when (timer.phase) {
        NovaTimerPhase.FOCUS -> tr(language, "جلسة تركيز", "Focus session", "Session focus")
        NovaTimerPhase.BREAK -> tr(language, "استراحة", "Break", "Pause")
        NovaTimerPhase.NONE -> tr(language, "مؤقت حر", "Free timer", "Minuteur libre")
    }
    val alarmColor = if (timer.alarm) Color(0xFF4ADE80) else gold

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Countdown dial.
        Column(
            Modifier.width(184.dp).fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.5.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 6.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = Color.White.copy(alpha = 0.10f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = alarmColor,
                        startAngle = -90f,
                        sweepAngle = 360f * timer.progress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatClock(remaining, language),
                        color = ivory,
                        fontSize = 21.sp, lineHeight = 26.9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily
                    )
                    Text(phaseLabel, color = muted, fontSize = 8.sp, lineHeight = 10.2.sp)
                    if (timer.phase == NovaTimerPhase.FOCUS) {
                        Text(
                            localize("#${timer.focusRound + 1}", language),
                            color = gold.copy(alpha = 0.8f),
                            fontSize = 7.sp, lineHeight = 9.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.size(34.dp).clickable { NovaTimer.toggle() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            if (timer.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            null,
                            Modifier.size(20.dp),
                            tint = ivory
                        )
                    }
                }
                IconButton(onClick = { NovaTimer.reset() }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Refresh, tr(language, "تصفير", "Reset", "Réinitialiser"), Modifier.size(15.dp), tint = muted)
                }
                if (timer.alarm) {
                    Text(
                        tr(language, "إيقاف", "Stop", "Arrêter"),
                        color = Color(0xFF4ADE80),
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { NovaTimer.dismissAlarm() }
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                when {
                    timer.alarm -> tr(language, "انتهى الوقت", "Time is up", "Temps écoulé")
                    timer.running -> tr(language, "المؤقت يعمل", "Running", "Actif")
                    else -> tr(language, "اختر مدة للبدء", "Pick a duration", "Choisissez une durée")
                },
                color = alarmColor,
                fontSize = 8.sp, lineHeight = 10.2.sp,
                maxLines = 1
            )
        }

        // Presets, free adjustment and focus sessions.
        Column(
            Modifier.weight(1f).fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                tr(language, "مؤقت سريع", "Quick timer", "Minuteur rapide"),
                color = Color(0xFF5EEAD4),
                fontSize = 9.sp, lineHeight = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(1, 5, 10, 25).forEach { minutes ->
                    val selected = timer.totalSeconds == minutes * 60 && !timer.running
                    PresetChip(
                        text = tr(language, "$minutes د", "$minutes min", "$minutes min"),
                        selected = selected,
                        gold = gold,
                        ivory = ivory,
                        muted = muted,
                        modifier = Modifier.weight(1f)
                    ) { NovaTimer.selectMinutes(minutes) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(
                    Icons.Filled.Remove,
                    tr(language, "5 دقائق", "5 min", "5 min"),
                    Modifier.size(18.dp).clickable { NovaTimer.adjustSeconds(-300) },
                    tint = muted
                )
                Text(
                    localize("${if (timer.totalSeconds > 0) timer.totalSeconds / 60 else 0}", language) + " " +
                        tr(language, "دقيقة", "min", "min"),
                    color = ivory,
                    fontSize = 14.sp, lineHeight = 17.9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Filled.Add,
                    tr(language, "5 دقائق", "5 min", "5 min"),
                    Modifier.size(18.dp).clickable { NovaTimer.adjustSeconds(300) },
                    tint = gold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                tr(language, "جلسات التركيز", "Focus sessions", "Sessions focus"),
                color = Color(0xFF5EEAD4),
                fontSize = 8.sp, lineHeight = 10.2.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FocusPill("${snapshot.novaIslandTimerFocusMinutes}", tr(language, "تركيز", "focus", "focus"), gold, muted)
                FocusPill("${snapshot.novaIslandTimerBreakMinutes}", tr(language, "قصيرة", "short", "courte"), gold, muted)
                FocusPill("${snapshot.novaIslandTimerLongBreakMinutes}", tr(language, "طويلة", "long", "longue"), gold, muted)
                Spacer(Modifier.weight(1f))
                Surface(
                    modifier = Modifier.height(26.dp).clickable { NovaTimer.startFocus() },
                    shape = RoundedCornerShape(9.dp),
                    color = gold.copy(alpha = 0.18f)
                ) {
                    Row(
                        Modifier.padding(horizontal = 9.dp).fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, Modifier.size(13.dp), tint = gold)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            tr(language, "ابدأ", "Start", "Démarrer"),
                            color = gold,
                            fontSize = 8.sp, lineHeight = 10.2.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    text: String,
    selected: Boolean,
    gold: Color,
    ivory: Color,
    muted: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) gold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
        modifier = modifier.height(32.dp).clickable { onClick() }
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text,
                color = if (selected) gold else ivory,
                fontSize = 10.sp, lineHeight = 12.8.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun FocusPill(value: String, label: String, gold: Color, muted: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = gold, fontSize = 14.sp, lineHeight = 17.9.sp, fontWeight = FontWeight.Bold)
        Text(label, color = muted, fontSize = 7.sp, lineHeight = 9.sp)
    }
}

private fun colorForTimer(alarm: Boolean, running: Boolean, gold: Color): Color = when {
    alarm -> Color(0xFF4ADE80).copy(alpha = 0.1f)
    running -> gold.copy(alpha = 0.08f)
    else -> Color.White.copy(alpha = 0.04f)
}

/* -------------------------------------------------------------------------------------------------
 * SYSTEM
 * ------------------------------------------------------------------------------------------------- */

@Composable
fun SystemIslandTab(
    state: DesktopState,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    val language = state.language
    val snapshot = state.snapshot
    LaunchedEffect(
        snapshot.userLatitude,
        snapshot.userLongitude,
        snapshot.userCityName,
        language
    ) {
        NovaSystem.configure(
            state.paths,
            snapshot.userLatitude,
            snapshot.userLongitude,
            snapshot.userCityName,
            language
        )
    }
    val system = NovaSystem.state
    val weather = system.weather
    var brightnessDraft by remember { mutableStateOf(system.brightness) }
    LaunchedEffect(system.brightness) { brightnessDraft = system.brightness }

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Weather + network.
        Column(Modifier.width(160.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                Modifier.fillMaxWidth().weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        weatherIcon(weather?.code ?: -1, weather?.isDay != false),
                        null,
                        Modifier.size(20.dp),
                        tint = gold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        weather?.let { "${localize("${it.tempC}", language)}°" } ?: "--°",
                        color = ivory,
                        fontSize = 22.sp, lineHeight = 28.2.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        Icons.Filled.Refresh,
                        tr(language, "تحديث", "Refresh", "Actualiser"),
                        Modifier.size(12.dp).clickable { NovaSystem.refreshWeather() },
                        tint = muted
                    )
                }
                Text(
                    weatherLabel(weather?.code, language),
                    color = gold,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1
                )
                Text(
                    weather?.city?.takeIf { it.isNotBlank() }
                        ?: snapshot.userCityName.takeIf { it.isNotBlank() }
                        ?: tr(language, "موقعك", "Your location", "Votre position"),
                    color = muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (weather != null) {
                    Text(
                        "↑ ${localize("${weather.highC}", language)}°  ↓ ${localize("${weather.lowC}", language)}°",
                        color = muted.copy(alpha = 0.75f),
                        fontSize = 7.sp, lineHeight = 9.sp
                    )
                }
            }

            Column(
                Modifier.fillMaxWidth().weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Wifi, null, Modifier.size(12.dp), tint = gold)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        when (system.link) {
                            "wifi" -> tr(language, "واي فاي", "Wi-Fi", "Wi-Fi")
                            "ethernet" -> tr(language, "إيثرنت", "Ethernet", "Ethernet")
                            else -> tr(language, "غير متصل", "Offline", "Hors ligne")
                        },
                        color = ivory,
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        system.pingMs?.let { localize("$it ms", language) } ?: "—",
                        color = if (system.internet) Color(0xFF4ADE80) else muted,
                        fontSize = 8.sp, lineHeight = 10.2.sp
                    )
                }
                Text(
                    tr(language, "تنزيل", "Down", "Desc.") + "  " + novaSpeed(system.downSpeed).ifBlank { "0 KB/s" },
                    color = Color(0xFF5EEAD4),
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    tr(language, "رفع", "Up", "Mont.") + "  " + novaSpeed(system.upSpeed).ifBlank { "0 KB/s" },
                    color = gold.copy(alpha = 0.8f),
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // CPU, RAM and brightness.
        Column(Modifier.width(150.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                Modifier.fillMaxWidth().weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Memory, null, Modifier.size(11.dp), tint = Color(0xFF5EEAD4))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        tr(language, "المعالج", "CPU", "Processeur"),
                        color = muted,
                        fontSize = 8.sp, lineHeight = 10.2.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        localize("${(system.cpu * 100).roundToInt()}%", language),
                        color = ivory,
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { system.cpu.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = Color(0xFF5EEAD4),
                    trackColor = Color.White.copy(alpha = 0.08f)
                )
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Speed, null, Modifier.size(11.dp), tint = gold)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        tr(language, "الذاكرة", "RAM", "Mémoire"),
                        color = muted,
                        fontSize = 8.sp, lineHeight = 10.2.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        localize("${(system.ram * 100).roundToInt()}%", language),
                        color = ivory,
                        fontSize = 9.sp, lineHeight = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { system.ram.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = gold,
                    trackColor = Color.White.copy(alpha = 0.08f)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "${novaBytes(system.ramUsed)} / ${novaBytes(system.ramTotal)}",
                    color = muted.copy(alpha = 0.75f),
                    fontSize = 7.sp, lineHeight = 9.sp
                )
            }

            Row(
                Modifier.fillMaxWidth().height(38.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Brightness6, null, Modifier.size(13.dp), tint = gold)
                Spacer(Modifier.width(4.dp))
                GoldSlider(
                    value = brightnessDraft / 100f,
                    onValueChange = { brightnessDraft = (it * 100).roundToInt().coerceIn(1, 100) },
                    onValueChangeFinished = { NovaSystem.setBrightness(brightnessDraft) },
                    enabled = system.brightnessWritable,
                    modifier = Modifier.weight(1f),
                    gold = gold
                )
                Text(
                    localize("$brightnessDraft%", language),
                    color = ivory,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.End
                )
            }
        }

        // Devices, clipboard and screenshot.
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth().height(40.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniDevice(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Filled.Mic,
                    title = tr(language, "ميكروفون", "Mic", "Micro"),
                    users = system.micUsers,
                    empty = tr(language, "غير مستخدم", "Free", "Libre"),
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )
                MiniDevice(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Filled.Videocam,
                    title = tr(language, "كاميرا", "Camera", "Caméra"),
                    users = system.cameraUsers,
                    empty = if (system.videoDevices.isEmpty()) {
                        tr(language, "لا توجد", "None", "Aucune")
                    } else {
                        tr(language, "غير مستخدمة", "Free", "Libre")
                    },
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )
            }

            Column(
                Modifier.fillMaxWidth().weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ContentCopy, null, Modifier.size(11.dp), tint = Color(0xFF5EEAD4))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        tr(language, "الحافظة", "Clipboard", "Presse-papiers"),
                        color = Color(0xFF5EEAD4),
                        fontSize = 8.sp, lineHeight = 10.2.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (system.clipboard.isNotEmpty()) {
                        Text(
                            tr(language, "مسح", "Clear", "Effacer"),
                            color = muted,
                            fontSize = 7.sp, lineHeight = 9.sp,
                            modifier = Modifier.clickable { NovaSystem.clearClipboard() }
                        )
                    }
                }
                if (system.clipboard.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            tr(language, "انسخ نصاً وسيظهر هنا", "Copy text to see it here", "Copiez un texte ici"),
                            color = muted.copy(alpha = 0.7f),
                            fontSize = 8.sp, lineHeight = 10.2.sp
                        )
                    }
                } else {
                    LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                        items(system.clipboard, key = { it }) { text ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Black.copy(alpha = 0.12f))
                                    .clickable { NovaSystem.copyClipboard(text) }
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text.replace('\n', ' '),
                                    color = ivory.copy(alpha = 0.85f),
                                    fontSize = 8.sp, lineHeight = 10.2.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.Filled.ContentCopy,
                                    null,
                                    Modifier.size(9.dp),
                                    tint = muted.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().height(30.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Screenshot, null, Modifier.size(12.dp), tint = gold)
                Spacer(Modifier.width(5.dp))
                Text(
                    system.screenshotPath?.let { File(it).name }
                        ?: tr(language, "لقطة شاشة", "Screenshot", "Capture"),
                    color = if (system.screenshotPath != null) Color(0xFF86EFAC) else muted,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    tr(language, "التقاط", "Capture", "Capturer"),
                    color = gold,
                    fontSize = 8.sp, lineHeight = 10.2.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { NovaSystem.requestScreenshot() }
                )
            }
        }
    }
}

@Composable
private fun MiniDevice(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    users: List<String>,
    empty: String,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(10.dp), tint = gold)
            Spacer(Modifier.width(3.dp))
            Text(title, color = muted, fontSize = 7.sp, lineHeight = 9.sp)
        }
        Text(
            users.firstOrNull() ?: empty,
            color = if (users.isEmpty()) muted.copy(alpha = 0.7f) else ivory,
            fontSize = 8.sp, lineHeight = 10.2.sp,
            fontWeight = if (users.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeviceCard(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    users: List<String>,
    empty: String,
    gold: Color,
    ivory: Color,
    muted: Color
) {
    GlassCard(modifier, gold.copy(alpha = 0.18f)) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(13.dp), tint = gold)
                Spacer(Modifier.width(5.dp))
                Text(title, color = muted, fontSize = 8.sp, lineHeight = 10.2.sp)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                users.firstOrNull() ?: empty,
                color = if (users.isEmpty()) muted.copy(alpha = 0.7f) else ivory,
                fontSize = 9.sp, lineHeight = 11.5.sp,
                fontWeight = if (users.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (users.size > 1) {
                Text(
                    "+${users.size - 1}",
                    color = gold.copy(alpha = 0.7f),
                    fontSize = 7.sp, lineHeight = 9.sp
                )
            }
        }
    }
}

private fun weatherIcon(code: Int, day: Boolean): ImageVector = when {
    code == 0 || code == 1 -> if (day) Icons.Filled.WbSunny else Icons.Filled.NightsStay
    code == 2 || code == 3 -> Icons.Filled.Cloud
    code == 45 || code == 48 -> Icons.Filled.CloudQueue
    code in 51..67 || code in 80..82 -> Icons.Filled.WaterDrop
    code in 71..77 || code in 85..86 -> Icons.Filled.CloudQueue
    code in 95..99 -> Icons.Filled.CloudQueue
    else -> Icons.Filled.Cloud
}

private fun weatherLabel(code: Int?, language: AppLanguage): String = when {
    code == null || code < 0 -> tr(language, "الطقس", "Weather", "Météo")
    code == 0 -> tr(language, "صافٍ", "Clear", "Dégagé")
    code == 1 -> tr(language, "صافٍ جزئياً", "Mostly clear", "Plutôt dégagé")
    code == 2 -> tr(language, "غيوم متفرقة", "Partly cloudy", "Partiellement nuageux")
    code == 3 -> tr(language, "غائم", "Overcast", "Couvert")
    code == 45 || code == 48 -> tr(language, "ضباب", "Fog", "Brouillard")
    code in 51..57 -> tr(language, "رذاذ", "Drizzle", "Bruine")
    code in 61..67 || code in 80..82 -> tr(language, "أمطار", "Rain", "Pluie")
    code in 71..77 || code in 85..86 -> tr(language, "ثلوج", "Snow", "Neige")
    code in 95..99 -> tr(language, "عواصف رعدية", "Thunderstorm", "Orage")
    else -> tr(language, "الطقس", "Weather", "Météo")
}
