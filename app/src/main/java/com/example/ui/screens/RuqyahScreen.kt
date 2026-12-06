package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.example.data.content.RuqyahData
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.QuranRepository
import com.example.data.quran.rememberQuranAudioPlayer
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorColorSpec
import com.example.ui.theme.noorDirectionalContentTransform

@Composable
fun RuqyahScreen(
    appState: AppState,
    sharedAudioPlayer: QuranAudioPlayerController? = null
) {
    val language = appState.language
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val animationsEnabled = LocalAnimationsEnabled.current

    var selectedTab by remember { mutableIntStateOf(0) }
    val repeatProgress = remember { mutableStateMapOf<Int, Int>() }
    var activeRuqyahItemId by remember { mutableIntStateOf(-1) }

    val audioPlayer = sharedAudioPlayer ?: rememberQuranAudioPlayer(initialReciter = appState.selectedReciter)
    LaunchedEffect(appState.selectedReciter) {
        audioPlayer.setReciter(appState.selectedReciter)
    }

    val effectiveActiveItemId = remember(
        activeRuqyahItemId,
        audioPlayer.currentSurahNumber,
        audioPlayer.currentAyahNumber,
        audioPlayer.status
    ) {
        if (audioPlayer.status == AudioPlaybackStatus.IDLE) {
            -1
        } else {
            val activeSurah = audioPlayer.currentSurahNumber
            val activeAyah = audioPlayer.currentAyahNumber
            val explicitValid = RuqyahData.quranicItems.firstOrNull { item ->
                item.id == activeRuqyahItemId &&
                    item.surahNumber == activeSurah &&
                    (activeAyah == null || activeAyah in item.startAyah..item.endAyah)
            }?.id
            explicitValid ?: RuqyahData.quranicItems.firstOrNull { item ->
                item.surahNumber == activeSurah &&
                    (activeAyah != null && activeAyah in item.startAyah..item.endAyah)
            }?.id ?: -1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ruqyah_header_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = StringKey.TITLE_RUQYAH.resolve(language),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.TITLE_RUQYAH.resolve(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = StringKey.SUBTITLE_RUQYAH.resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                        )
                    }
                    if (audioPlayer.status == AudioPlaybackStatus.PLAYING ||
                        audioPlayer.status == AudioPlaybackStatus.BUFFERING ||
                        audioPlayer.status == AudioPlaybackStatus.PAUSED
                    ) {
                        IconButton(
                            onClick = {
                                audioPlayer.stop()
                                activeRuqyahItemId = -1
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_ruqyah_stop_global")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = StringKey.QURAN_AUDIO_STOP.resolve(language),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple(0, StringKey.RUQYAH_QURAN_TAB, Icons.AutoMirrored.Filled.MenuBook to "tab_ruqyah_quran"),
                        Triple(1, StringKey.RUQYAH_SUNNAH_TAB, Icons.Filled.Shield to "tab_ruqyah_sunnah")
                    ).forEach { (tabIdx, labelKey, iconAndTag) ->
                        val isSelected = selectedTab == tabIdx
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                            animationSpec = noorColorSpec(animationsEnabled),
                            label = "ruqyah_pill_bg_${iconAndTag.second}"
                        )
                        val pillFg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = noorColorSpec(animationsEnabled),
                            label = "ruqyah_pill_fg_${iconAndTag.second}"
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = pillBg,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = tabIdx }
                                .minimumInteractiveComponentSize()
                                .testTag(iconAndTag.second)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = iconAndTag.first,
                                    contentDescription = null,
                                    tint = pillFg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = labelKey.resolve(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillFg
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    noorDirectionalContentTransform(
                        enabled = animationsEnabled,
                        isForward = targetState >= initialState,
                        slideDistanceRatio = 0.14f
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "ruqyah_tab_content"
            ) { tab ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tab == 0) {
                        items(
                            items = RuqyahData.quranicItems,
                            key = { it.id },
                            contentType = { "ruqyah_quran_item" }
                        ) { item ->
                            val isActiveItem = effectiveActiveItemId == item.id &&
                                audioPlayer.currentSurahNumber == item.surahNumber &&
                                audioPlayer.status != AudioPlaybackStatus.IDLE
                            val isPlayingOrBuffering = isActiveItem && (
                                audioPlayer.status == AudioPlaybackStatus.PLAYING ||
                                    audioPlayer.status == AudioPlaybackStatus.BUFFERING
                                )

                            RuqyahQuranCard(
                                item = item,
                                language = language,
                                isActive = isActiveItem,
                                isPlaying = isPlayingOrBuffering,
                                isBuffering = isActiveItem && audioPlayer.status == AudioPlaybackStatus.BUFFERING,
                                activeAyah = if (isActiveItem) audioPlayer.currentAyahNumber else null,
                                onPlayToggle = {
                                    val surahVerses = QuranRepository.curatedSurahs
                                        .firstOrNull { it.number == item.surahNumber }
                                        ?.versesCount
                                        ?: item.endAyah
                                    if (isActiveItem) {
                                        audioPlayer.togglePlayPause(
                                            surahNumber = item.surahNumber,
                                            defaultStartAyah = item.startAyah,
                                            totalAyahs = surahVerses
                                        )
                                    } else {
                                        activeRuqyahItemId = item.id
                                        audioPlayer.playAyahRange(
                                            surahNumber = item.surahNumber,
                                            startAyah = item.startAyah,
                                            endAyah = item.endAyah,
                                            totalAyahs = surahVerses
                                        )
                                    }
                                },
                                onCopy = {
                                    val text = "${item.title(language)}\n${item.arabicText}\n(${item.reference(language)})"
                                    clipboard.setText(AnnotatedString(text))
                                    Toast.makeText(
                                        context,
                                        StringKey.COPIED_TOAST.resolve(language),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    } else {
                        items(
                            items = RuqyahData.sunnahDuas,
                            key = { it.id },
                            contentType = { "ruqyah_sunnah_item" }
                        ) { dua ->
                            val count = repeatProgress[dua.id] ?: 0
                            RuqyahSunnahCard(
                                item = dua,
                                count = count,
                                language = language,
                                onTapCount = {
                                    if (count < dua.repeatCount) {
                                        repeatProgress[dua.id] = count + 1
                                    }
                                },
                                onResetCount = {
                                    repeatProgress[dua.id] = 0
                                },
                                onCopy = {
                                    val text = "${dua.title(language)}\n${dua.arabicText}\n(${dua.source(language)})"
                                    clipboard.setText(AnnotatedString(text))
                                    Toast.makeText(
                                        context,
                                        StringKey.COPIED_TOAST.resolve(language),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
