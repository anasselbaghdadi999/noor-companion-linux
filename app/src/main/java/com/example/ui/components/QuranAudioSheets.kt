package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.CuratedSurah
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.QuranReciter
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState

/**
 * Clean Audio Recitation, Reciter Picker, Speed, Repeat & Offline Download Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranAudioSheet(
    surah: CuratedSurah,
    currentAyahNumber: Int,
    audioPlayer: QuranAudioPlayerController,
    appState: AppState,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isThisSurahActive = audioPlayer.currentSurahNumber == surah.number &&
        audioPlayer.status != AudioPlaybackStatus.IDLE
    val activeAyahNum = if (isThisSurahActive) (audioPlayer.currentAyahNumber ?: 1) else currentAyahNumber
    val surahDownloadState = audioPlayer.getSurahDownloadState(surah.number, surah.versesCount)
    var showAudioReciterPrompt by remember { mutableStateOf(false) }
    var promptWasFullSurahWarning by remember { mutableStateOf(false) }
    var pendingSheetPlayFromAyah by remember { mutableStateOf<Int?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("quran_audio_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = StringKey.QURAN_AUDIO_CONTROLS_TITLE.resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = StringKey.CLOSE_READER.resolve(language)
                    )
                }
            }

            AudioTransportCard(
                surah = surah,
                currentAyahNumber = currentAyahNumber,
                activeAyahNum = activeAyahNum,
                isThisSurahActive = isThisSurahActive,
                audioPlayer = audioPlayer,
                appState = appState,
                language = language,
                onRequireReciterChoice = { warning, targetAyah ->
                    promptWasFullSurahWarning = warning
                    pendingSheetPlayFromAyah = targetAyah
                    showAudioReciterPrompt = true
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = StringKey.QURAN_CHOOSE_RECITER.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                QuranReciter.entries.forEach { reciter ->
                    val isSelected = appState.selectedReciter == reciter
                    Surface(
                        onClick = {
                            appState.setSelectedReciter(reciter)
                            audioPlayer.setReciter(reciter)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("reciter_menu_${reciter.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reciter.nameKey.resolve(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (reciter.supportsPerAyah) {
                                        StringKey.QURAN_RECITER_PER_AYAH_BADGE.resolve(language)
                                    } else {
                                        StringKey.QURAN_RECITER_FULL_SURAH_ONLY_BADGE.resolve(language)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = StringKey.QURAN_SINGLE_AYAH_RECITER_NOTE.resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = StringKey.QURAN_AUDIO_SPEED.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                        val selected = kotlin.math.abs(audioPlayer.playbackSpeed - speed) < 0.05f
                        Surface(
                            onClick = { audioPlayer.setPlaybackSpeed(speed) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${speed}x",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { audioPlayer.toggleRepeatAyah() }
                        .padding(vertical = 4.dp)
                        .testTag("btn_quran_repeat_ayah"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RepeatOne,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = StringKey.QURAN_REPEAT_AYAH.resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = audioPlayer.repeatAyahEnabled,
                        onCheckedChange = { audioPlayer.toggleRepeatAyah() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            SurahAudioDownloadCard(
                surah = surah,
                surahDownloadState = surahDownloadState,
                audioPlayer = audioPlayer,
                language = language,
                onToast = { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    if (showAudioReciterPrompt) {
        FirstTimeReciterChoiceSheet(
            language = language,
            isFullSurahReciterWarning = promptWasFullSurahWarning,
            currentReciter = appState.selectedReciter,
            onSelectReciter = { chosen ->
                appState.setSelectedReciter(chosen)
                audioPlayer.setReciter(chosen)
                showAudioReciterPrompt = false
                val targetAyah = pendingSheetPlayFromAyah
                pendingSheetPlayFromAyah = null
                if (targetAyah != null) {
                    audioPlayer.playAyah(
                        surahNumber = surah.number,
                        ayahNumber = targetAyah,
                        totalAyahs = surah.versesCount
                    )
                } else {
                    audioPlayer.playFullSurah(surah.number, surah.versesCount)
                }
            },
            onPlayFullSurahInstead = if (promptWasFullSurahWarning) {
                {
                    showAudioReciterPrompt = false
                    pendingSheetPlayFromAyah = null
                    audioPlayer.playFullSurah(surah.number, surah.versesCount)
                }
            } else null,
            onDismiss = {
                showAudioReciterPrompt = false
                pendingSheetPlayFromAyah = null
            }
        )
    }
}
