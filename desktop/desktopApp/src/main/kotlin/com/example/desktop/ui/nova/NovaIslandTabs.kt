package com.example.desktop.ui.nova

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
    gold: Color,
    muted: Color,
    onSelect: (IslandTab) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.045f),
        modifier = Modifier.fillMaxWidth().height(38.dp)
    ) {
        Row(Modifier.fillMaxSize().padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
            IslandTab.entries.forEach { tab ->
                val active = tab == selected
                Row(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) gold.copy(alpha = 0.18f) else Color.Transparent)
                        .clickable { onSelect(tab) }
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        tab.icon,
                        null,
                        Modifier.size(13.dp),
                        tint = if (active) gold else muted.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        tab.label(language),
                        color = if (active) gold else muted,
                        fontSize = 9.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
    Slider(
        value = value.coerceIn(0f, 1f),
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        enabled = enabled,
        modifier = modifier.height(24.dp),
        colors = SliderDefaults.colors(
            thumbColor = gold,
            activeTrackColor = gold,
            inactiveTrackColor = Color.White.copy(alpha = 0.12f),
            disabledThumbColor = gold.copy(alpha = 0.35f),
            disabledActiveTrackColor = gold.copy(alpha = 0.25f),
            disabledInactiveTrackColor = Color.White.copy(alpha = 0.06f)
        )
    )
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
            Text(label, color = if (enabled) tint else tint.copy(alpha = 0.35f), fontSize = 9.sp, maxLines = 1)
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

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(
            Modifier
                .width(212.dp)
                .fillMaxHeight()
        ) {
            val shape = RoundedCornerShape(24.dp)
            Box(
                Modifier
                    .size(212.dp)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E5B4A), Color(0xFF12352A), Color(0xFF302415))
                        )
                    )
                    .border(1.dp, gold.copy(alpha = 0.25f), shape),
                contentAlignment = Alignment.Center
            ) {
                val art = NovaMedia.artwork
                if (art != null) {
                    Image(
                        art,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Filled.MusicNote,
                        null,
                        Modifier.size(72.dp),
                        tint = gold.copy(alpha = 0.55f)
                    )
                }
            }
            Column(Modifier.align(Alignment.BottomStart).padding(top = 220.dp)) {
                Text(
                    media.playerName.ifBlank { "MPRIS" },
                    color = gold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    tr(language, "مشغّل سطح المكتب • MPRIS", "Desktop player • MPRIS", "Lecteur du bureau • MPRIS"),
                    color = muted,
                    fontSize = 8.sp
                )
            }
        }

        Column(Modifier.weight(1f).fillMaxHeight()) {
            if (!media.available) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MusicNote, null, Modifier.size(20.dp), tint = gold)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(language, "لا يوجد شيء قيد التشغيل", "Nothing playing", "Rien en lecture"),
                            color = ivory,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            tr(
                                language,
                                "شغّل شيئاً في VLC أو Spotify أو يوتيوب عبر المتصفح وسيظهر هنا.",
                                "Play something in VLC, Spotify or YouTube in your browser and it appears here.",
                                "Lancez VLC, Spotify ou YouTube dans le navigateur : tout apparaît ici."
                            ),
                            color = muted,
                            fontSize = 10.sp
                        )
                    }
                    IconButton(onClick = { NovaMedia.refreshNow() }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Filled.Refresh, null, Modifier.size(15.dp), tint = muted)
                    }
                }
                Spacer(Modifier.weight(1f))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        media.title.ifBlank { "—" },
                        color = ivory,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        listOf(media.artist, media.album).filter { it.isNotBlank() }.joinToString(" · ")
                            .ifBlank { tr(language, "فنان غير معروف", "Unknown artist", "Artiste inconnu") },
                        color = muted,
                        fontSize = 11.sp,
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
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        Icons.Filled.PictureInPictureAlt,
                        tr(language, "مشغّل مصغّر", "Mini player", "Mini lecteur"),
                        Modifier.size(16.dp),
                        tint = if (media.available) gold else muted.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(mediaTime(position), color = muted, fontSize = 9.sp)
                Spacer(Modifier.width(7.dp))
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
                Spacer(Modifier.width(7.dp))
                Text(
                    if (duration > 0) mediaTime(duration) else "--:--",
                    color = muted,
                    fontSize = 9.sp
                )
            }

            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { NovaMedia.previous() }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.SkipPrevious, tr(language, "السابق", "Previous", "Précédent"), Modifier.size(22.dp), tint = ivory)
                }
                Surface(
                    modifier = Modifier.size(46.dp).clickable { NovaMedia.playPause() },
                    shape = CircleShape,
                    color = gold.copy(alpha = 0.2f)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            if (media.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            tr(language, "تشغيل", "Play", "Lecture"),
                            Modifier.size(26.dp),
                            tint = gold
                        )
                    }
                }
                IconButton(onClick = { NovaMedia.next() }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.SkipNext, tr(language, "التالي", "Next", "Suivant"), Modifier.size(22.dp), tint = ivory)
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { NovaMedia.toggleMute() },
                    enabled = media.available,
                    modifier = Modifier.size(28.dp)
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
                    modifier = Modifier.widthIn(min = 90.dp).weight(0.7f),
                    gold = gold
                )
                Text(
                    localize("${(volumeDraft * 100).toInt()}%", language),
                    color = muted,
                    fontSize = 9.sp,
                    modifier = Modifier.width(34.dp),
                    textAlign = TextAlign.End
                )
            }

            Spacer(Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = gold.copy(alpha = 0.07f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.GraphicEq, null, Modifier.size(13.dp), tint = gold.copy(alpha = 0.8f))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        tr(
                            language,
                            "يوتيوب مدعوم عبر MPRIS من المتصفح (Brave/Chrome/Firefox). المشغّل المصغّر يبقى فوق النوافذ.",
                            "YouTube works through the browser's MPRIS (Brave/Chrome/Firefox). The mini player stays above other windows.",
                            "YouTube fonctionne via MPRIS du navigateur (Brave/Chrome/Firefox). Le mini lecteur reste au-dessus des fenêtres."
                        ),
                        color = muted,
                        fontSize = 8.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MusicWaves(color: Color) {
    Row(
        Modifier.height(18.dp).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf(6, 12, 9, 16, 7).forEach { h ->
            Box(
                Modifier
                    .width(2.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color.copy(alpha = 0.8f))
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

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(
            modifier = Modifier.width(292.dp).fillMaxHeight(),
            borderColor = gold.copy(alpha = 0.22f)
        ) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(118.dp).clip(CircleShape).background(
                        Brush.radialGradient(
                            listOf(gold.copy(alpha = 0.28f), gold.copy(alpha = 0.05f), Color.Transparent)
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(shape = CircleShape, color = Color(0xFF0E2A22), modifier = Modifier.size(84.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Radio, null, Modifier.size(40.dp), tint = gold)
                            if (radio.playing) {
                                Box(
                                    Modifier.align(Alignment.TopEnd).padding(8.dp).size(8.dp)
                                        .clip(CircleShape).background(Color(0xFF4ADE80))
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    radio.stationName,
                    color = ivory,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(radio.group, color = gold.copy(alpha = 0.8f), fontSize = 9.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    radioPhaseLabel(radio.phase, radio.live, radio.reconnectAttempt, language),
                    color = when (radio.phase) {
                        NovaRadioPhase.PLAYING -> Color(0xFF5EEAD4)
                        NovaRadioPhase.RECONNECTING, NovaRadioPhase.ERROR -> Color(0xFFFF9A8B)
                        else -> muted
                    },
                    fontSize = 9.sp,
                    maxLines = 1
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    modifier = Modifier.size(56.dp).clickable { NovaRadio.toggle() },
                    shape = CircleShape,
                    color = if (radio.playing) gold.copy(alpha = 0.2f) else gold.copy(alpha = 0.14f)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            if (radio.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            null,
                            Modifier.size(30.dp),
                            tint = gold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.VolumeUp, null, Modifier.size(14.dp), tint = muted)
                    Spacer(Modifier.width(4.dp))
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
                    Text(
                        localize("${(volumeDraft * 100).toInt()}%", language),
                        color = muted,
                        fontSize = 9.sp,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.End
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr(language, "إيقاف عند الأذان", "Stop at adhan", "Arrêt à l'adhan"),
                        color = muted,
                        fontSize = 9.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = snapshot.novaIslandRadioPauseAtPrayer,
                        onCheckedChange = { state.setNovaIslandRadioPauseAtPrayer(it) },
                        modifier = Modifier.height(24.dp),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = gold,
                            checkedTrackColor = gold.copy(alpha = 0.3f),
                            uncheckedThumbColor = muted,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }

        GlassCard(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            borderColor = Color(0xFF5EEAD4).copy(alpha = 0.16f)
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        tr(language, "محطات القرآن", "Quran stations", "Stations du Coran"),
                        color = Color(0xFF5EEAD4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        localize("${filtered.size}", language),
                        color = muted,
                        fontSize = 9.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth().height(30.dp)
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Search, null, Modifier.size(13.dp), tint = muted)
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.weight(1f)) {
                            if (search.isBlank()) {
                                Text(
                                    tr(language, "ابحث عن قارئ أو إذاعة", "Search reciters or stations", "Rechercher un récitateur"),
                                    color = muted.copy(alpha = 0.7f),
                                    fontSize = 9.sp
                                )
                            }
                            BasicTextField(
                                value = search,
                                onValueChange = { search = it },
                                textStyle = MaterialTheme.typography.bodySmall.copy(color = ivory, fontSize = 10.sp),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (search.isNotBlank()) {
                            Icon(
                                Icons.Filled.Close,
                                null,
                                Modifier.size(13.dp).clickable { search = "" },
                                tint = muted
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(Modifier.fillMaxSize()) {
                    grouped.forEach { (group, stations) ->
                        item(key = "g-$group") {
                            Text(
                                group,
                                color = gold.copy(alpha = 0.8f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 5.dp, bottom = 3.dp, start = 2.dp)
                            )
                        }
                        items(stations, key = { it.id }) { station ->
                            val selected = station.id == radio.stationId
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) gold.copy(alpha = 0.13f) else Color.Transparent)
                                    .clickable {
                                        state.setNovaIslandRadioStation(station.id)
                                        NovaRadio.openStation(station.id)
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (selected && radio.playing) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                                    null,
                                    Modifier.size(12.dp),
                                    tint = if (selected) gold else muted.copy(alpha = 0.6f)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    station.name,
                                    color = if (selected) gold else ivory.copy(alpha = 0.9f),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!station.live) {
                                    Text(
                                        tr(language, "تلاوة", "Surah", "Sourate"),
                                        color = muted.copy(alpha = 0.6f),
                                        fontSize = 7.sp
                                    )
                                }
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

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth().height(126.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCard(Modifier.width(238.dp).fillMaxHeight(), gold.copy(alpha = 0.22f)) {
                Row(
                    Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                        DownloadRing(overall, active > 0, gold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                localize("$active", language),
                                color = gold,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                tr(language, "نشط", "active", "actif"),
                                color = muted,
                                fontSize = 8.sp
                            )
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(language, "التنزيلات", "Downloads", "Téléchargements"),
                            color = ivory,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            novaSpeed(NovaDownloads.totalSpeed).ifBlank {
                                tr(language, "لا يوجد تنزيل", "idle", "inactif")
                            },
                            color = Color(0xFF5EEAD4),
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        Text(
                            NovaDownloads.folder.fileName?.toString() ?: "Downloads",
                            color = muted,
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TinyButton(
                                Icons.Filled.FolderOpen,
                                tr(language, "المجلد", "Folder", "Dossier"),
                                tint = gold
                            ) { NovaDownloads.openFolder() }
                            TinyButton(
                                Icons.Filled.Delete,
                                tr(language, "مسح", "Clear", "Effacer"),
                                tint = muted
                            ) { NovaDownloads.dismissCompleted() }
                        }
                    }
                }
            }

            GlassCard(
                Modifier.weight(1f).fillMaxHeight(),
                Color(0xFF5EEAD4).copy(alpha = 0.16f)
            ) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                    Text(
                        tr(language, "إضافة رابط تنزيل", "Add a download link", "Ajouter un lien"),
                        color = Color(0xFF5EEAD4),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(7.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.22f),
                            modifier = Modifier.weight(1f).height(30.dp)
                        ) {
                            Box(
                                Modifier.fillMaxSize().padding(horizontal = 9.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (urlDraft.isBlank()) {
                                    Text(
                                        "https://…",
                                        color = muted.copy(alpha = 0.6f),
                                        fontSize = 9.sp
                                    )
                                }
                                BasicTextField(
                                    value = urlDraft,
                                    onValueChange = { urlDraft = it },
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = ivory,
                                        fontSize = 10.sp
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.height(30.dp).clickable {
                                if (NovaDownloads.download(urlDraft)) urlDraft = ""
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = gold.copy(alpha = 0.18f)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 10.dp).fillMaxHeight(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Download, null, Modifier.size(14.dp), tint = gold)
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    tr(language, "تنزيل", "Get", "Obtenir"),
                                    color = gold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr(
                            language,
                            "يراقب مجلد التنزيلات (.crdownload و.part). الإيقاف والاستكمال للروابط التي يبدأها نور، لأن ملف المتصفح الجزئي لا يقبل الاستئناف من برنامج آخر.",
                            "Watches the XDG download folder (.crdownload/.part). Pause/resume works for links Nour starts; a browser partial file cannot be resumed by another app.",
                            "Surveille le dossier XDG. Pause/reprise pour les liens lancés par Nour ; un fichier partiel du navigateur ne peut pas être repris ailleurs."
                        ),
                        color = muted,
                        fontSize = 7.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        GlassCard(Modifier.fillMaxWidth().weight(1f), Color.White.copy(alpha = 0.08f)) {
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.Download,
                            null,
                            Modifier.size(32.dp),
                            tint = gold.copy(alpha = 0.5f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(language, "لا توجد تنزيلات بعد", "No downloads yet", "Aucun téléchargement"),
                            color = muted,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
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
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (item.managed) {
                    Text(
                        tr(language, "نور", "Nour", "Nour"),
                        color = gold.copy(alpha = 0.7f),
                        fontSize = 7.sp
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
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val speed = novaSpeed(item.speed)
                if (speed.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Text(speed, color = statusColor, fontSize = 8.sp)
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

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(Modifier.width(300.dp).fillMaxHeight(), gold.copy(alpha = 0.22f)) {
            Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.NightsStay, null, Modifier.size(14.dp), tint = accent)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (recentAdhan) {
                            tr(language, "أُذّن قبل قليل", "Adhan called", "Adhan récent")
                        } else {
                            tr(language, "الصلاة القادمة", "Next prayer", "Prochaine prière")
                        },
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(prayerTime, color = muted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    prayerName,
                    color = ivory,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
                Text(
                    countdown,
                    color = accent,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily,
                    letterSpacing = 0.8.sp
                )
                Text(
                    prayerStatusLabel,
                    color = if (recentAdhan) RecentAdhanRed else muted,
                    fontSize = 9.sp,
                    fontWeight = if (recentAdhan) FontWeight.Bold else FontWeight.Normal
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                    color = accent,
                    trackColor = Color.White.copy(alpha = 0.08f)
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WbTwilight, null, Modifier.size(12.dp), tint = muted)
                    Spacer(Modifier.width(5.dp))
                    Text(
                        schedule?.cityName?.takeIf { it.isNotBlank() }
                            ?: snapshot.userCityName.takeIf { it.isNotBlank() }
                            ?: tr(language, "موقعك", "Your location", "Votre position"),
                        color = muted,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        state.t(method.nameKey),
                        color = muted,
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                }
                if (!hijri?.formattedHijri(language).isNullOrBlank()) {
                    Text(
                        hijri.formattedHijri(language),
                        color = ivory.copy(alpha = 0.75f),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                if (ramadan) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = gold.copy(alpha = 0.09f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (beforeIftar) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                    null,
                                    Modifier.size(13.dp),
                                    tint = gold
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (beforeIftar) {
                                        tr(language, "الإفطار بعد", "Iftar in", "Iftar dans")
                                    } else {
                                        tr(language, "الإمساك بعد", "Imsak in", "Imsak dans")
                                    },
                                    color = gold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    formatClock(ramadanRemaining, language),
                                    color = ivory,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = CairoFontFamily
                                )
                            }
                            Text(
                                tr(language, "رمضان مبارك", "Ramadan Mubarak", "Ramadan Mubarak"),
                                color = muted,
                                fontSize = 8.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TinyButton(
                        if (snapshot.novaIslandPrayerAlertsEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                        tr(language, "التنبيهات", "Alerts", "Alertes"),
                        tint = if (snapshot.novaIslandPrayerAlertsEnabled) gold else muted
                    ) {
                        state.setNovaIslandPrayerAlertsEnabled(!snapshot.novaIslandPrayerAlertsEnabled)
                    }
                    TinyButton(
                        if (radioPlaying) Icons.Filled.Pause else Icons.Filled.Radio,
                        tr(language, "الإذاعة", "Radio", "Radio"),
                        tint = if (radioPlaying) Color(0xFF5EEAD4) else gold
                    ) {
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
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onOpenFull) {
                        Text(
                            tr(language, "التفاصيل", "Details", "Détails"),
                            color = muted,
                            fontSize = 8.sp
                        )
                        Icon(Icons.Filled.ArrowForward, null, Modifier.size(12.dp), tint = muted)
                    }
                }
            }
        }

        GlassCard(Modifier.weight(1f).fillMaxHeight(), Color(0xFF5EEAD4).copy(alpha = 0.16f)) {
            Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        tr(language, "مواقيت اليوم", "Today's times", "Horaires du jour"),
                        color = Color(0xFF5EEAD4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        hijri?.formattedHijri(language) ?: "",
                        color = muted,
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(4.dp))
                Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    rows.forEach { row ->
                        val isNext = next?.prayer?.id == row.id
                        Row(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isNext) gold.copy(alpha = 0.14f) else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                row.name,
                                color = if (isNext) gold else ivory.copy(alpha = 0.86f),
                                fontSize = 10.sp,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                row.time,
                                color = if (isNext) ivory else muted,
                                fontSize = 10.sp,
                                fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(Modifier.height(5.dp))
                Text(
                    tr(language, "صوت الأذان", "Adhan sound", "Son de l'adhan"),
                    color = gold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    com.example.state.PrayerAlertMode.entries.forEach { mode ->
                        val label = when (mode) {
                            com.example.state.PrayerAlertMode.FULL_ADHAN -> tr(language, "أذان كامل", "Full", "Complet")
                            com.example.state.PrayerAlertMode.SHORT_TAKBEER -> tr(language, "تكبير", "Takbeer", "Takbir")
                            com.example.state.PrayerAlertMode.VIBRATION_ONLY -> tr(language, "اهتزاز", "Vibrate", "Vibreur")
                            com.example.state.PrayerAlertMode.SILENT -> tr(language, "صامت", "Silent", "Muet")
                        }
                        val active = snapshot.prayerAlertMode == mode
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) gold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
                            modifier = Modifier.weight(1f).clickable { state.setAlertMode(mode) }
                        ) {
                            Text(
                                label,
                                color = if (active) gold else muted,
                                fontSize = 7.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                AdhanFileRow(
                    language = language,
                    label = tr(language, "ملف مخصص للأذان", "Custom adhan file", "Fichier adhan"),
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
                AdhanFileRow(
                    language = language,
                    label = tr(language, "ملف مخصص لأذان الفجر", "Custom Fajr adhan", "Adhan du Fajr"),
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
            Text(label, color = muted, fontSize = 8.sp)
            Text(
                if (path.isBlank()) {
                    tr(language, "الأذان المرفق مع نور", "Nour's bundled adhan", "Adhan fourni avec Nour")
                } else {
                    File(path).name
                },
                color = if (path.isBlank()) muted.copy(alpha = 0.6f) else ivory,
                fontSize = 9.sp,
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
                fontSize = 8.sp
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

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(Modifier.width(292.dp).fillMaxHeight(), gold.copy(alpha = 0.22f)) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(176.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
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
                        drawArc(
                            color = if (timer.alarm) Color(0xFF4ADE80) else gold,
                            startAngle = -90f,
                            sweepAngle = 360f * timer.progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formatClock(remaining, language),
                            color = ivory,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CairoFontFamily
                        )
                        Text(phaseLabel, color = muted, fontSize = 9.sp)
                        if (timer.phase == NovaTimerPhase.FOCUS) {
                            Text(
                                localize("#${timer.focusRound + 1}", language),
                                color = gold.copy(alpha = 0.8f),
                                fontSize = 8.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(54.dp).clickable { NovaTimer.toggle() },
                        shape = CircleShape,
                        color = gold.copy(alpha = 0.2f)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                if (timer.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                null,
                                Modifier.size(28.dp),
                                tint = gold
                            )
                        }
                    }
                    IconButton(onClick = { NovaTimer.reset() }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.Refresh, tr(language, "تصفير", "Reset", "Réinitialiser"), Modifier.size(18.dp), tint = muted)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorForTimer(timer.alarm, timer.running, gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (timer.alarm) Icons.Filled.NotificationsActive else Icons.Filled.AccessTime,
                            null,
                            Modifier.size(13.dp),
                            tint = if (timer.alarm) Color(0xFF4ADE80) else gold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                timer.alarm -> tr(language, "انتهى الوقت — رنّ المنبه", "Time is up — alarm ringing", "Temps écoulé — alarme")
                                timer.running -> tr(language, "المؤقت يعمل", "Timer running", "Minuteur actif")
                                else -> tr(language, "اختر مدة للبدء", "Pick a duration to start", "Choisissez une durée")
                            },
                            color = if (timer.alarm) Color(0xFF4ADE80) else muted,
                            fontSize = 8.sp,
                            maxLines = 1
                        )
                    }
                }
                if (timer.alarm) {
                    TextButton(onClick = { NovaTimer.dismissAlarm() }) {
                        Text(
                            tr(language, "إيقاف المنبه", "Dismiss alarm", "Arrêter l'alarme"),
                            color = gold,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }

        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(Modifier.fillMaxWidth().weight(1f), Color(0xFF5EEAD4).copy(alpha = 0.16f)) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                    Text(
                        tr(language, "مؤقت سريع", "Quick timer", "Minuteur rapide"),
                        color = Color(0xFF5EEAD4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    Spacer(Modifier.height(10.dp))
                    Text(
                        tr(language, "ضبط حر (حتى 3 ساعات)", "Free adjustment (up to 3 hours)", "Réglage libre (3 h max)"),
                        color = gold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TinyButton(Icons.Filled.Remove, tr(language, "5 دقائق", "5 min", "5 min"), tint = muted) {
                            NovaTimer.adjustSeconds(-300)
                        }
                        Text(
                            localize("${if (timer.totalSeconds > 0) timer.totalSeconds / 60 else 0}", language) + " " +
                                tr(language, "دقيقة", "min", "min"),
                            color = ivory,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CairoFontFamily,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        TinyButton(Icons.Filled.Add, tr(language, "5 دقائق", "5 min", "5 min"), tint = gold) {
                            NovaTimer.adjustSeconds(300)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        tr(language, "جلسات التركيز", "Focus sessions", "Sessions focus"),
                        color = Color(0xFF5EEAD4),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FocusPill("${snapshot.novaIslandTimerFocusMinutes}", tr(language, "تركيز", "focus", "focus"), gold, muted)
                        FocusPill("${snapshot.novaIslandTimerBreakMinutes}", tr(language, "قصيرة", "short", "courte"), gold, muted)
                        FocusPill("${snapshot.novaIslandTimerLongBreakMinutes}", tr(language, "طويلة", "long", "longue"), gold, muted)
                        Spacer(Modifier.weight(1f))
                        Surface(
                            modifier = Modifier.height(30.dp).clickable { NovaTimer.startFocus() },
                            shape = RoundedCornerShape(10.dp),
                            color = gold.copy(alpha = 0.18f)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 10.dp).fillMaxHeight(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, Modifier.size(14.dp), tint = gold)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    tr(language, "ابدأ", "Start", "Démarrer"),
                                    color = gold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth().height(92.dp), Color.White.copy(alpha = 0.08f)) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.NotificationsActive,
                        null,
                        Modifier.size(26.dp),
                        tint = gold.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(language, "منبه متكرر كل 30 ثانية", "Repeating 30-second alarm", "Alarme répétée toutes les 30 s"),
                            color = ivory,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            tr(
                                language,
                                "يرن حتى تضغط إيقاف، ثم ينتقل تلقائياً إلى الاستراحة أو الجلسة التالية.",
                                "It rings until dismissed, then moves to the next break or focus round.",
                                "Elle sonne jusqu'à l'arrêt, puis passe à la pause ou au focus suivant."
                            ),
                            color = muted,
                            fontSize = 8.sp,
                            maxLines = 2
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
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun FocusPill(value: String, label: String, gold: Color, muted: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(label, color = muted, fontSize = 7.sp)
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

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(Modifier.fillMaxWidth().height(112.dp), gold.copy(alpha = 0.22f)) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        weatherIcon(weather?.code ?: -1, weather?.isDay != false),
                        null,
                        Modifier.size(42.dp),
                        tint = gold
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                weather?.let { "${localize("${it.tempC}", language)}°" } ?: "--°",
                                color = ivory,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CairoFontFamily
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                weatherLabel(weather?.code, language),
                                color = gold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Text(
                            weather?.city?.takeIf { it.isNotBlank() }
                                ?: snapshot.userCityName.takeIf { it.isNotBlank() }
                                ?: tr(language, "موقعك", "Your location", "Votre position"),
                            color = muted,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (weather != null) {
                            Text(
                                "↑ ${localize("${weather.highC}", language)}°   ↓ ${localize("${weather.lowC}", language)}°",
                                color = muted.copy(alpha = 0.8f),
                                fontSize = 8.sp
                            )
                        }
                    }
                    IconButton(onClick = { NovaSystem.refreshWeather() }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Refresh, null, Modifier.size(14.dp), tint = muted)
                    }
                }
            }

            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(Modifier.weight(1f).fillMaxHeight(), Color(0xFF5EEAD4).copy(alpha = 0.16f)) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Memory, null, Modifier.size(13.dp), tint = Color(0xFF5EEAD4))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                tr(language, "المعالج", "CPU", "Processeur"),
                                color = muted,
                                fontSize = 9.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                localize("${(system.cpu * 100).roundToInt()}%", language),
                                color = ivory,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { system.cpu.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                            color = Color(0xFF5EEAD4),
                            trackColor = Color.White.copy(alpha = 0.08f)
                        )
                        Spacer(Modifier.height(9.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Speed, null, Modifier.size(13.dp), tint = gold)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                tr(language, "الذاكرة", "RAM", "Mémoire"),
                                color = muted,
                                fontSize = 9.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                localize("${(system.ram * 100).roundToInt()}%", language),
                                color = ivory,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { system.ram.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                            color = gold,
                            trackColor = Color.White.copy(alpha = 0.08f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${novaBytes(system.ramUsed)} / ${novaBytes(system.ramTotal)}",
                            color = muted.copy(alpha = 0.75f),
                            fontSize = 7.sp
                        )
                    }
                }

                GlassCard(Modifier.weight(1f).fillMaxHeight(), Color.White.copy(alpha = 0.08f)) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Wifi, null, Modifier.size(14.dp), tint = gold)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (system.link) {
                                    "wifi" -> tr(language, "واي فاي", "Wi-Fi", "Wi-Fi")
                                    "ethernet" -> tr(language, "إيثرنت", "Ethernet", "Ethernet")
                                    else -> tr(language, "غير متصل", "Offline", "Hors ligne")
                                },
                                color = ivory,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                system.pingMs?.let { localize("$it ms", language) } ?: "—",
                                color = if (system.internet) Color(0xFF4ADE80) else muted,
                                fontSize = 9.sp
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            tr(language, "تنزيل", "Down", "Desc.") + "  " + (novaSpeed(system.downSpeed).ifBlank { "0 KB/s" }),
                            color = Color(0xFF5EEAD4),
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            tr(language, "رفع", "Up", "Mont.") + "  " + (novaSpeed(system.upSpeed).ifBlank { "0 KB/s" }),
                            color = gold.copy(alpha = 0.8f),
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (system.internet) {
                                tr(language, "متصل بالإنترنت", "Internet reachable", "Internet accessible")
                            } else {
                                tr(language, "لا يوجد اتصال", "No connection", "Aucune connexion")
                            },
                            color = muted.copy(alpha = 0.75f),
                            fontSize = 7.sp
                        )
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth().height(72.dp), gold.copy(alpha = 0.18f)) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Brightness6, null, Modifier.size(18.dp), tint = gold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr(language, "سطوع الشاشة", "Screen brightness", "Luminosité"),
                        color = muted,
                        fontSize = 9.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    GoldSlider(
                        value = brightnessDraft / 100f,
                        onValueChange = { brightnessDraft = (it * 100).roundToInt().coerceIn(1, 100) },
                        onValueChangeFinished = { NovaSystem.setBrightness(brightnessDraft) },
                        enabled = system.brightnessWritable,
                        modifier = Modifier.weight(1f),
                        gold = gold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        localize("$brightnessDraft%", language),
                        color = ivory,
                        fontSize = 9.sp,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        Column(Modifier.weight(1.05f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DeviceCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Filled.Mic,
                    title = tr(language, "الميكروفون", "Microphone", "Microphone"),
                    users = system.micUsers,
                    empty = tr(language, "غير مستخدم", "Not in use", "Inutilisé"),
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )
                DeviceCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Filled.Videocam,
                    title = tr(language, "الكاميرا", "Camera", "Caméra"),
                    users = system.cameraUsers,
                    empty = if (system.videoDevices.isEmpty()) {
                        tr(language, "لا توجد كاميرا", "No camera", "Aucune caméra")
                    } else {
                        tr(language, "غير مستخدمة", "Not in use", "Inutilisée")
                    },
                    gold = gold,
                    ivory = ivory,
                    muted = muted
                )
            }

            GlassCard(Modifier.fillMaxWidth().weight(1f), Color(0xFF5EEAD4).copy(alpha = 0.16f)) {
                Column(Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ContentCopy, null, Modifier.size(13.dp), tint = Color(0xFF5EEAD4))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            tr(language, "سجل الحافظة", "Clipboard history", "Historique du presse-papiers"),
                            color = Color(0xFF5EEAD4),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (system.clipboard.isNotEmpty()) {
                            TextButton(onClick = { NovaSystem.clearClipboard() }) {
                                Text(
                                    tr(language, "مسح", "Clear", "Effacer"),
                                    color = muted,
                                    fontSize = 7.sp
                                )
                            }
                        }
                    }
                    if (system.clipboard.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text(
                                tr(language, "انسخ نصاً وسيظهر هنا", "Copy text and it appears here", "Copiez un texte pour le voir ici"),
                                color = muted.copy(alpha = 0.7f),
                                fontSize = 8.sp
                            )
                        }
                    } else {
                        LazyColumn(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            items(system.clipboard, key = { it }) { text ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color.Black.copy(alpha = 0.12f))
                                        .clickable { NovaSystem.copyClipboard(text) }
                                        .padding(horizontal = 7.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text.replace('\n', ' '),
                                        color = ivory.copy(alpha = 0.85f),
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        null,
                                        Modifier.size(10.dp),
                                        tint = muted.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth().height(72.dp), Color.White.copy(alpha = 0.08f)) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Screenshot, null, Modifier.size(20.dp), tint = gold)
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(language, "لقطة شاشة", "Screenshot", "Capture d'écran"),
                            color = ivory,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            system.screenshotPath?.let { File(it).name }
                                ?: tr(language, "تُحفظ في الصور/Screenshots", "Saved to Pictures/Screenshots", "Enregistrée dans Images/Screenshots"),
                            color = if (system.screenshotPath != null) Color(0xFF86EFAC) else muted,
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TinyButton(
                        Icons.Filled.Screenshot,
                        tr(language, "التقاط", "Capture", "Capturer"),
                        tint = gold
                    ) { NovaSystem.requestScreenshot() }
                }
            }
        }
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
                Text(title, color = muted, fontSize = 8.sp)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                users.firstOrNull() ?: empty,
                color = if (users.isEmpty()) muted.copy(alpha = 0.7f) else ivory,
                fontSize = 9.sp,
                fontWeight = if (users.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (users.size > 1) {
                Text(
                    "+${users.size - 1}",
                    color = gold.copy(alpha = 0.7f),
                    fontSize = 7.sp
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
