package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah
import com.example.data.quran.QuranRepository
import com.example.data.quran.TafsirLoadState
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.AmiriFontFamily

/**
 * Play-Store-grade Ayah inspector bottom sheet.
 * Opens cleanly over the reading canvas showing Arabic verse controls and Tafsir Al-Muyassar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahDetailsBottomSheet(
    surah: CuratedSurah,
    ayah: Ayah,
    isBookmarked: Boolean,
    isPlayingThisAyah: Boolean,
    isBufferingThisAyah: Boolean,
    language: AppLanguage,
    canGoPrevious: Boolean = false,
    canGoNext: Boolean = false,
    onPreviousAyah: (() -> Unit)? = null,
    onNextAyah: (() -> Unit)? = null,
    onPlayPause: () -> Unit,
    onPlayContinuousFromHere: (() -> Unit)? = null,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShareImage: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var tafsirState by remember(ayah.id) { mutableStateOf<TafsirLoadState>(TafsirLoadState.Idle) }
    var tafsirRetryKey by remember(ayah.id) { mutableIntStateOf(0) }

    LaunchedEffect(ayah.id, tafsirRetryKey) {
        tafsirState = TafsirLoadState.Loading
        tafsirState = QuranRepository.loadAyahTafsir(context, ayah)
    }

    val titleRef = when (language) {
        AppLanguage.ARABIC -> "سورة ${surah.arabicName} • الآية ${ayah.ayahNumber}"
        AppLanguage.ENGLISH -> "Surah ${surah.englishName} • ${surah.number}:${ayah.ayahNumber}"
        AppLanguage.FRENCH -> "Sourate ${surah.frenchName} • ${surah.number}:${ayah.ayahNumber}"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("mushaf_selected_ayah_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onPreviousAyah != null) {
                        IconButton(
                            onClick = onPreviousAyah,
                            enabled = canGoPrevious,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_sheet_prev_ayah")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = StringKey.QURAN_PREV_AYAH_SHORT.resolve(language)
                            )
                        }
                    }

                    Text(
                        text = titleRef,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (onNextAyah != null) {
                        IconButton(
                            onClick = onNextAyah,
                            enabled = canGoNext,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_sheet_next_ayah")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = StringKey.QURAN_NEXT_AYAH_SHORT.resolve(language)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_dismiss_selected_ayah")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = StringKey.CLOSE_READER.resolve(language),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AyahQuickActionPill(
                    icon = if (isPlayingThisAyah) Icons.Default.Pause else Icons.Default.PlayArrow,
                    label = if (isPlayingThisAyah) {
                        StringKey.QURAN_AUDIO_PAUSE.resolve(language)
                    } else {
                        StringKey.QURAN_PLAY_SINGLE_AYAH.resolve(language)
                    },
                    isHighlighted = isPlayingThisAyah || isBufferingThisAyah,
                    isLoading = isBufferingThisAyah,
                    onClick = onPlayPause,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ayah_play")
                )

                AyahQuickActionPill(
                    icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkAdd,
                    label = if (isBookmarked) {
                        StringKey.QURAN_BOOKMARKED_AYAH.resolve(language)
                    } else {
                        StringKey.QURAN_BOOKMARK_AYAH.resolve(language)
                    },
                    isHighlighted = isBookmarked,
                    onClick = onBookmark,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ayah_bookmark")
                )

                AyahQuickActionPill(
                    icon = Icons.Default.ContentCopy,
                    label = StringKey.AYAH_ACTION_COPY.resolve(language),
                    isHighlighted = false,
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ayah_copy")
                )

                AyahQuickActionPill(
                    icon = Icons.Default.Share,
                    label = StringKey.SHARE_TEXT.resolve(language),
                    isHighlighted = false,
                    onClick = onShareImage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ayah_share_image")
                )
            }

            if (onPlayContinuousFromHere != null) {
                OutlinedButton(
                    onClick = onPlayContinuousFromHere,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("btn_ayah_play_continuous_from_here")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = StringKey.QURAN_PLAY_CONTINUOUS_FROM_AYAH.resolve(language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "${ayah.arabicText} \uFD3F${ayah.ayahNumber}\uFD3E",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            lineHeight = 36.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoStories,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = StringKey.TAFSIR_TITLE.resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("btn_ayah_tafsir")
                )
            }

            when (val tState = tafsirState) {
                is TafsirLoadState.Idle, is TafsirLoadState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = StringKey.TAFSIR_LOADING.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is TafsirLoadState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = StringKey.TAFSIR_LOAD_ERROR.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = { tafsirRetryKey++ },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(StringKey.RETRY.resolve(language))
                        }
                    }
                }

                is TafsirLoadState.Success -> {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = tState.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                lineHeight = 29.sp,
                                textDirection = TextDirection.Rtl
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ayah_tafsir_panel_text")
                        )
                    }
                }
            }
        }
    }
}
