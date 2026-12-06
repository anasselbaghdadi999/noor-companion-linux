package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranAudioPlayerController
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.SepiaPaperSurface
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit

@Composable
internal fun QuranReaderTopBar(
    surah: CuratedSurah,
    surahTitle: String,
    currentMushafPageNumber: Int,
    language: AppLanguage,
    isSepia: Boolean,
    chromeTint: Color,
    subtleTextColor: Color,
    isThisSurahPlaying: Boolean,
    audioStatus: AudioPlaybackStatus,
    isSearchOpen: Boolean,
    onToggleSearch: () -> Unit,
    onClose: () -> Unit,
    onOpenAudioSheet: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenBookmarksSheet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_reader_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = StringKey.CLOSE_READER.resolve(language),
                    tint = chromeTint
                )
            }

            Spacer(modifier = Modifier.width(2.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surahTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val activeJuz = MushafPageMapper.juzForPage(currentMushafPageNumber)
                Text(
                    text = "${StringKey.MUSHAF_PAGE_NUMBER.resolve(language)} $currentMushafPageNumber • ${StringKey.JUZ_LABEL.resolve(language)} $activeJuz • ${surah.versesCount} ${StringKey.VERSES_COUNT.resolve(language)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = subtleTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleSearch,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_reader_search_in_surah")
            ) {
                Icon(
                    imageVector = if (isSearchOpen) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = StringKey.QURAN_SEARCH_IN_SURAH.resolve(language),
                    tint = if (isSearchOpen) chromeTint else subtleTextColor
                )
            }

            IconButton(
                onClick = onOpenAudioSheet,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_open_audio_sheet")
            ) {
                Icon(
                    imageVector = if (isThisSurahPlaying && audioStatus == AudioPlaybackStatus.PLAYING) {
                        Icons.Default.GraphicEq
                    } else {
                        Icons.Default.Headphones
                    },
                    contentDescription = StringKey.QURAN_AUDIO_CONTROLS_TITLE.resolve(language),
                    tint = if (isThisSurahPlaying) chromeTint else subtleTextColor
                )
            }

            IconButton(
                onClick = onOpenDisplaySettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mushaf_toolbar")
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = StringKey.QURAN_READER_SETTINGS.resolve(language),
                    tint = chromeTint
                )
            }

            IconButton(
                onClick = onOpenBookmarksSheet,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_open_bookmarks_in_reader")
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmarks,
                    contentDescription = StringKey.QURAN_BOOKMARKS_TITLE.resolve(language),
                    tint = if (isSepia) SepiaPaperAccent else MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
internal fun QuranSurahSearchPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    matches: List<Ayah>,
    activeMatchIndex: Int,
    showResultsDropdown: Boolean,
    language: AppLanguage,
    isSepia: Boolean,
    chromeTint: Color,
    subtleTextColor: Color,
    onSelectMatch: (Int, Ayah) -> Unit,
    onPrevMatch: () -> Unit,
    onNextMatch: () -> Unit,
    onCloseSearch: () -> Unit
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val panelSurface = if (isSepia) SepiaPaperSurface else MaterialTheme.colorScheme.surfaceContainerLow
    val fieldSurface = if (isSepia) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceContainerHigh
    val borderColor = if (isSepia) SepiaPaperBorder else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val inkColor = if (isSepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
    val highlightBg = chromeTint.copy(alpha = 0.16f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reader_surah_search_panel"),
        color = panelSurface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = fieldSurface,
                    border = BorderStroke(0.75.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = subtleTextColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = StringKey.QURAN_SURAH_SEARCH_HINT.resolve(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = subtleTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        keyboardController?.hide()
                                        if (matches.isNotEmpty()) {
                                            val targetIdx = activeMatchIndex.coerceIn(0, matches.lastIndex)
                                            onSelectMatch(targetIdx, matches[targetIdx])
                                        }
                                    }
                                ),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = inkColor
                                ),
                                cursorBrush = SolidColor(chromeTint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reader_surah_search_field")
                            )
                        }
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_clear_surah_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = StringKey.CLEAR_SEARCH.resolve(language),
                                    tint = subtleTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (query.isNotBlank() && matches.isNotEmpty()) {
                    Text(
                        text = "${activeMatchIndex.coerceIn(0, matches.lastIndex) + 1}/${matches.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = chromeTint,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .testTag("surah_search_match_counter")
                    )

                    IconButton(
                        onClick = onPrevMatch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_surah_search_prev")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = StringKey.QURAN_PREV_AYAH_SHORT.resolve(language),
                            tint = chromeTint
                        )
                    }

                    IconButton(
                        onClick = onNextMatch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_surah_search_next")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = StringKey.QURAN_NEXT_AYAH_SHORT.resolve(language),
                            tint = chromeTint
                        )
                    }
                }

                IconButton(
                    onClick = onCloseSearch,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_close_surah_search")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = StringKey.CLOSE_READER.resolve(language),
                        tint = subtleTextColor
                    )
                }
            }

            AnimatedVisibility(
                visible = query.isNotBlank() && showResultsDropdown,
                enter = noorEnter(animationsEnabled),
                exit = noorExit(animationsEnabled)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSepia) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (matches.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("reader_surah_search_empty"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = StringKey.SEARCH_NO_RESULTS.resolve(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = subtleTextColor
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = StringKey.QURAN_SURAH_SEARCH_MATCHES.resolve(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = chromeTint
                                )
                                Text(
                                    text = "${matches.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = chromeTint
                                )
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = borderColor)
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp)
                                    .testTag("reader_surah_search_results")
                            ) {
                                itemsIndexed(
                                    items = matches,
                                    key = { _, ayah -> ayah.id }
                                ) { idx, ayah ->
                                    val isCurrent = idx == activeMatchIndex
                                    Surface(
                                        onClick = { onSelectMatch(idx, ayah) },
                                        color = if (isCurrent) {
                                            chromeTint.copy(alpha = 0.12f)
                                        } else {
                                            Color.Transparent
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("surah_search_result_${ayah.ayahNumber}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            RubElHizbEmblem(
                                                number = ayah.ayahNumber,
                                                size = 30.dp,
                                                accentColor = chromeTint,
                                                textColor = chromeTint
                                            )
                                            val highlightedText = remember(ayah.arabicText, query, highlightBg, chromeTint) {
                                                buildHighlightedArabicText(
                                                    arabicText = ayah.arabicText,
                                                    query = query,
                                                    highlightBackground = highlightBg,
                                                    highlightColor = chromeTint
                                                )
                                            }
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = highlightedText,
                                                    style = TextStyle(
                                                        fontFamily = AmiriFontFamily,
                                                        fontSize = 17.sp,
                                                        lineHeight = 28.sp,
                                                        textDirection = TextDirection.Rtl
                                                    ),
                                                    color = inkColor,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    if (idx < matches.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            thickness = 0.5.dp,
                                            color = borderColor.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = borderColor)
    }
}

@Composable
internal fun QuranReaderLoadingView(
    language: AppLanguage,
    chromeTint: Color,
    subtleTextColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = chromeTint)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = StringKey.LOADING_SURAH.resolve(language),
                style = MaterialTheme.typography.bodyMedium,
                color = subtleTextColor
            )
        }
    }
}

@Composable
internal fun QuranReaderErrorView(
    language: AppLanguage,
    subtleTextColor: Color,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = StringKey.SURAH_LOAD_ERROR.resolve(language),
                style = MaterialTheme.typography.bodyMedium,
                color = subtleTextColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(StringKey.RETRY.resolve(language))
            }
        }
    }
}

@Composable
internal fun ReaderDockedAudioBar(
    surah: CuratedSurah,
    audioPlayer: QuranAudioPlayerController,
    language: AppLanguage,
    isSepiaMode: Boolean,
    onOpenAudioSheet: () -> Unit
) {
    val activeAyahNum = audioPlayer.currentAyahNumber ?: 1
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenAudioSheet)
            .testTag("quran_audio_player_bar"),
        color = if (isSepiaMode) SepiaPaperSurface else MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = if (isSepiaMode) SepiaPaperBorder else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            audioPlayer.togglePlayPause(
                                surahNumber = surah.number,
                                defaultStartAyah = activeAyahNum.coerceIn(1, surah.versesCount),
                                totalAyahs = surah.versesCount
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_quran_audio_play_pause")
                    ) {
                        when (audioPlayer.status) {
                            AudioPlaybackStatus.BUFFERING -> CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            AudioPlaybackStatus.PLAYING -> Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = StringKey.QURAN_AUDIO_PAUSE.resolve(language)
                            )
                            else -> Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = StringKey.QURAN_AUDIO_PLAY.resolve(language)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        val subtitle = if (audioPlayer.isFullSurahPlayback) {
                            audioPlayer.playbackReciter.nameKey.resolve(language)
                        } else {
                            "${StringKey.AYAH_LABEL.resolve(language)} $activeAyahNum / ${surah.versesCount} • ${audioPlayer.playbackReciter.nameKey.resolve(language)}"
                        }
                        Text(
                            text = when (language) {
                                AppLanguage.ARABIC -> "سورة ${surah.arabicName}"
                                AppLanguage.ENGLISH -> "Surah ${surah.englishName}"
                                AppLanguage.FRENCH -> "Sourate ${surah.frenchName}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!audioPlayer.isFullSurahPlayback) {
                        IconButton(
                            onClick = { audioPlayer.playPrevious() },
                            enabled = activeAyahNum > 1,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_quran_audio_prev")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = StringKey.QURAN_AUDIO_PREV.resolve(language),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { audioPlayer.playNext() },
                            enabled = activeAyahNum < surah.versesCount,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_quran_audio_next")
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
                            .testTag("btn_quran_audio_stop")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = StringKey.QURAN_AUDIO_STOP.resolve(language),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun QuranPaginationFooter(
    loadedCount: Int,
    totalCount: Int,
    hasMore: Boolean,
    language: AppLanguage,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressFraction = if (totalCount > 0) {
        (loadedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 24.dp)
            .testTag("quran_pagination_footer"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${StringKey.QURAN_SHOWING_PROGRESS.resolve(language)}: $loadedCount / $totalCount ${StringKey.VERSES_COUNT.resolve(language)}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        if (hasMore) {
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onLoadMore,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_load_more_ayahs")
            ) {
                Text(
                    text = StringKey.QURAN_LOAD_NEXT_CHUNK.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else if (totalCount > QURAN_PAGE_SIZE) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = StringKey.QURAN_ALL_AYAHS_LOADED.resolve(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
