package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.QuranRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit

@Composable
fun MiniQuranPlayerBar(
    audioPlayer: QuranAudioPlayerController,
    language: AppLanguage,
    onOpenReader: (surahNumber: Int, ayahNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val activeSurahNumber = audioPlayer.currentSurahNumber
    val isVisible = activeSurahNumber != null && audioPlayer.status != AudioPlaybackStatus.IDLE

    AnimatedVisibility(
        visible = isVisible,
        enter = noorEnter(animationsEnabled),
        exit = noorExit(animationsEnabled),
        modifier = modifier
    ) {
        val surahNum = activeSurahNumber ?: return@AnimatedVisibility
        val ayahNum = (audioPlayer.currentAyahNumber ?: 1).coerceAtLeast(1)
        val surahMeta = remember(surahNum) {
            QuranRepository.curatedSurahs.getOrNull(surahNum - 1)
        }
        val totalAyahs = audioPlayer.totalAyahsInSurah.coerceAtLeast(surahMeta?.versesCount ?: 1)
        val surahTitle = when (language) {
            AppLanguage.ARABIC -> surahMeta?.let { "سورة ${it.arabicName}" } ?: "سورة $surahNum"
            AppLanguage.ENGLISH -> surahMeta?.let { "Surah ${it.englishName}" } ?: "Surah $surahNum"
            AppLanguage.FRENCH -> surahMeta?.let { "Sourate ${it.frenchName}" } ?: "Sourate $surahNum"
        }
        val subtitleText = buildString {
            append(audioPlayer.playbackReciter.nameKey.resolve(language))
            if (!audioPlayer.isFullSurahPlayback) {
                append(" • ")
                append(StringKey.AYAH_LABEL.resolve(language))
                append(" ")
                append(ayahNum)
            } else {
                append(" • ")
                append(StringKey.QURAN_PLAYING_NOW.resolve(language))
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpenReader(surahNum, ayahNum) }
                .testTag("mini_quran_player_bar"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 4.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surahTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (audioPlayer.status == AudioPlaybackStatus.ERROR) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!audioPlayer.isFullSurahPlayback) {
                    IconButton(
                        onClick = { audioPlayer.playPrevious() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_mini_player_prev")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = StringKey.QURAN_AUDIO_PREV.resolve(language),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = {
                        audioPlayer.togglePlayPause(
                            surahNumber = surahNum,
                            defaultStartAyah = ayahNum,
                            totalAyahs = totalAyahs
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_mini_player_play_pause")
                ) {
                    when (audioPlayer.status) {
                        AudioPlaybackStatus.BUFFERING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        AudioPlaybackStatus.PLAYING -> {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = StringKey.QURAN_AUDIO_PAUSE.resolve(language),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = StringKey.QURAN_AUDIO_PLAY.resolve(language),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (!audioPlayer.isFullSurahPlayback) {
                    IconButton(
                        onClick = { audioPlayer.playNext() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_mini_player_next")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = StringKey.QURAN_AUDIO_NEXT.resolve(language),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { audioPlayer.stop() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_mini_player_stop")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = StringKey.QURAN_AUDIO_STOP.resolve(language),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
