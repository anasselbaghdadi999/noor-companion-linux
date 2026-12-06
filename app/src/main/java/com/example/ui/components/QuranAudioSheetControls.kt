package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.CuratedSurah
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.SurahDownloadState
import com.example.data.quran.SurahDownloadStatus
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import kotlin.math.roundToInt

@Composable
internal fun AudioTransportCard(
    surah: CuratedSurah,
    currentAyahNumber: Int,
    activeAyahNum: Int,
    isThisSurahActive: Boolean,
    audioPlayer: QuranAudioPlayerController,
    appState: AppState,
    language: AppLanguage,
    onRequireReciterChoice: (Boolean, Int?) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val surahTitle = when (language) {
                        AppLanguage.ARABIC -> "سورة ${surah.arabicName}"
                        AppLanguage.ENGLISH -> "Surah ${surah.englishName}"
                        AppLanguage.FRENCH -> "Sourate ${surah.frenchName}"
                    }
                    Text(
                        text = surahTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val statusSub = when {
                        isThisSurahActive && audioPlayer.status == AudioPlaybackStatus.BUFFERING ->
                            StringKey.QURAN_AUDIO_BUFFERING.resolve(language)
                        isThisSurahActive && audioPlayer.status == AudioPlaybackStatus.ERROR ->
                            StringKey.QURAN_AUDIO_ERROR.resolve(language)
                        isThisSurahActive && !audioPlayer.isFullSurahPlayback ->
                            "${StringKey.AYAH_LABEL.resolve(language)} $activeAyahNum / ${surah.versesCount} • ${audioPlayer.playbackReciter.nameKey.resolve(language)}"
                        isThisSurahActive ->
                            audioPlayer.playbackReciter.nameKey.resolve(language)
                        else ->
                            "${StringKey.AYAH_LABEL.resolve(language)} $currentAyahNumber"
                    }
                    Text(
                        text = statusSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (audioPlayer.status == AudioPlaybackStatus.ERROR && isThisSurahActive) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isThisSurahActive && !audioPlayer.isFullSurahPlayback) {
                        IconButton(
                            onClick = { audioPlayer.playPrevious() },
                            enabled = activeAyahNum > 1,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = StringKey.QURAN_AUDIO_PREV.resolve(language)
                            )
                        }
                    }

                    FilledTonalIconButton(
                        onClick = {
                            audioPlayer.togglePlayPause(
                                surahNumber = surah.number,
                                defaultStartAyah = currentAyahNumber.coerceIn(1, surah.versesCount),
                                totalAyahs = surah.versesCount
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_quran_audio_play_pause")
                    ) {
                        when {
                            isThisSurahActive && audioPlayer.status == AudioPlaybackStatus.BUFFERING -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                            isThisSurahActive && audioPlayer.status == AudioPlaybackStatus.PLAYING -> {
                                Icon(
                                    imageVector = Icons.Default.Pause,
                                    contentDescription = StringKey.QURAN_AUDIO_PAUSE.resolve(language)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = StringKey.QURAN_AUDIO_PLAY.resolve(language)
                                )
                            }
                        }
                    }

                    if (isThisSurahActive && !audioPlayer.isFullSurahPlayback) {
                        IconButton(
                            onClick = { audioPlayer.playNext() },
                            enabled = activeAyahNum < surah.versesCount,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = StringKey.QURAN_AUDIO_NEXT.resolve(language)
                            )
                        }
                    }

                    if (isThisSurahActive) {
                        IconButton(
                            onClick = { audioPlayer.stop() },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = StringKey.QURAN_AUDIO_STOP.resolve(language),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val target = currentAyahNumber.coerceIn(1, surah.versesCount)
                        if (!appState.hasChosenReciter || !appState.selectedReciter.supportsPerAyah) {
                            val warning = appState.hasChosenReciter && !appState.selectedReciter.supportsPerAyah
                            onRequireReciterChoice(warning, target)
                        } else {
                            audioPlayer.playAyah(
                                surahNumber = surah.number,
                                ayahNumber = target,
                                totalAyahs = surah.versesCount
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_play_from_current_ayah")
                ) {
                    Text(
                        text = StringKey.QURAN_PLAY_FROM_AYAH.resolve(language),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (!appState.hasChosenReciter) {
                            onRequireReciterChoice(false, null)
                        } else {
                            audioPlayer.playFullSurah(
                                surahNumber = surah.number,
                                totalAyahs = surah.versesCount
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_play_full_surah")
                ) {
                    Text(
                        text = StringKey.QURAN_PLAY_FROM_START.resolve(language),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun SurahAudioDownloadCard(
    surah: CuratedSurah,
    surahDownloadState: SurahDownloadState,
    audioPlayer: QuranAudioPlayerController,
    language: AppLanguage,
    onToast: (String) -> Unit
) {
    val isDownloading = surahDownloadState.status == SurahDownloadStatus.DOWNLOADING ||
        surahDownloadState.status == SurahDownloadStatus.QUEUED
    val isDownloaded = surahDownloadState.status == SurahDownloadStatus.DOWNLOADED

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        isDownloading -> "${StringKey.QURAN_DOWNLOADING_SURAH.resolve(language)} ${(surahDownloadState.progress * 100).roundToInt()}%"
                        isDownloaded -> StringKey.QURAN_SURAH_DOWNLOADED.resolve(language)
                        else -> StringKey.QURAN_DOWNLOAD_SURAH.resolve(language)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                when {
                    isDownloading -> {
                        IconButton(
                            onClick = { audioPlayer.cancelSurahDownload(surah.number) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = StringKey.RECITER_STOP_CANCEL_BTN.resolve(language),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    isDownloaded -> {
                        IconButton(
                            onClick = {
                                audioPlayer.deleteSurahDownload(surah.number)
                                onToast(StringKey.QURAN_DELETE_OFFLINE_AUDIO.resolve(language))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = StringKey.QURAN_DELETE_OFFLINE_AUDIO.resolve(language),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    else -> {
                        FilledTonalIconButton(
                            onClick = {
                                audioPlayer.downloadSurah(surah.number, surah.versesCount) { ok ->
                                    if (ok) {
                                        onToast(StringKey.QURAN_SURAH_DOWNLOADED.resolve(language))
                                    }
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = StringKey.QURAN_DOWNLOAD_SURAH.resolve(language)
                            )
                        }
                    }
                }
            }

            if (isDownloading) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { surahDownloadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}
