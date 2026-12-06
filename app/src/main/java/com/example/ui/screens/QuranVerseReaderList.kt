package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk

@Composable
internal fun VerseByVerseReaderList(
    surah: CuratedSurah,
    visibleAyahs: List<Ayah>,
    totalAyahCount: Int,
    hasMoreAyahs: Boolean,
    onLoadMoreAyahs: () -> Unit,
    fontSizeSp: Int,
    language: AppLanguage,
    isSepiaMode: Boolean,
    isHifzMode: Boolean,
    revealedHifzKeys: Set<String>,
    playingAyahNumber: Int?,
    highlightedAyahNumber: Int? = null,
    audioStatus: AudioPlaybackStatus,
    bookmarkedAyahNumbers: Set<Int>,
    targetScrollAyahNumber: Int?,
    targetScrollTrigger: Int = 0,
    onTargetScrollConsumed: () -> Unit,
    onVisibleAyahChanged: (Int) -> Unit,
    onRevealHifz: (String) -> Unit,
    onPlayPauseAyah: (Ayah) -> Unit,
    onBookmarkAyah: (Ayah) -> Unit,
    onOpenAyahSheet: (Ayah) -> Unit,
    modifier: Modifier = Modifier
) {
    val verseListState = rememberLazyListState()
    val animationsEnabled = LocalAnimationsEnabled.current
    val hasBismillahBanner = surah.number != 1 && surah.number != 9
    val headerCount = if (hasBismillahBanner) 1 else 0
    val primaryColor = if (isSepiaMode) SepiaPaperAccent else MaterialTheme.colorScheme.primary
    val onSurfaceColor = if (isSepiaMode) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
    val dividerColor = if (isSepiaMode) SepiaPaperBorder.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    LaunchedEffect(surah.number, visibleAyahs.size, targetScrollAyahNumber, targetScrollTrigger) {
        val targetNum = targetScrollAyahNumber ?: return@LaunchedEffect
        val ayahIdx = visibleAyahs.indexOfFirst { it.ayahNumber == targetNum }
        if (ayahIdx >= 0) {
            if (animationsEnabled) {
                verseListState.animateScrollToItem(ayahIdx + headerCount)
            } else {
                verseListState.scrollToItem(ayahIdx + headerCount)
            }
            onTargetScrollConsumed()
        }
    }

    LaunchedEffect(verseListState, visibleAyahs.size) {
        snapshotFlow { verseListState.firstVisibleItemIndex }
            .collect { rawIdx ->
                val ayahIdx = (rawIdx - headerCount).coerceAtLeast(0)
                visibleAyahs.getOrNull(ayahIdx)?.let { visible ->
                    onVisibleAyahChanged(visible.ayahNumber)
                }
            }
    }

    LaunchedEffect(verseListState, hasMoreAyahs, visibleAyahs.size) {
        snapshotFlow {
            val layoutInfo = verseListState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val hasScrolled = verseListState.firstVisibleItemIndex >= 2 ||
                verseListState.firstVisibleItemScrollOffset > 80
            hasScrolled && totalItems > 0 && lastVisible >= totalItems - 3
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && hasMoreAyahs) {
                onLoadMoreAyahs()
            }
        }
    }

    LazyColumn(
        state = verseListState,
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("verse_by_verse_list")
    ) {
        if (hasBismillahBanner) {
            item(key = "bismillah_banner_${surah.number}", contentType = "bismillah_banner") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 36.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = primaryColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = dividerColor)
                }
            }
        }

        items(
            items = visibleAyahs,
            key = { it.id },
            contentType = { "ayah_row" }
        ) { ayah ->
            val ayahKey = "${ayah.surahNumber}:${ayah.ayahNumber}"
            val isBookmarked = ayah.ayahNumber in bookmarkedAyahNumbers
            val isPlaying = playingAyahNumber == ayah.ayahNumber
            val isSearchHighlighted = highlightedAyahNumber == ayah.ayahNumber
            val isHiddenInHifz = isHifzMode && ayahKey !in revealedHifzKeys && !isPlaying && !isSearchHighlighted
            val rowBackground = when {
                isPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                isSearchHighlighted -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.32f)
                else -> Color.Transparent
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBackground)
                    .clickable {
                        if (isHifzMode) {
                            onRevealHifz(ayahKey)
                        } else {
                            onOpenAyahSheet(ayah)
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RubElHizbEmblem(
                        number = ayah.ayahNumber,
                        size = 34.dp,
                        accentColor = if (isBookmarked) IslamicGoldAccent else primaryColor,
                        textColor = if (isBookmarked) IslamicGoldAccent else primaryColor
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onPlayPauseAyah(ayah) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_verse_play_${ayah.ayahNumber}")
                        ) {
                            Icon(
                                imageVector = if (isPlaying && audioStatus == AudioPlaybackStatus.PLAYING) {
                                    Icons.Default.Pause
                                } else {
                                    Icons.Default.PlayArrow
                                },
                                contentDescription = StringKey.QURAN_AUDIO_PLAY.resolve(language),
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { onBookmarkAyah(ayah) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_verse_bookmark_${ayah.ayahNumber}")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = StringKey.QURAN_BOOKMARK_AYAH.resolve(language),
                                tint = if (isBookmarked) IslamicGoldAccent else onSurfaceColor.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { onOpenAyahSheet(ayah) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_verse_tafsir_${ayah.ayahNumber}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = StringKey.AYAH_ACTION_TAFSIR.resolve(language),
                                tint = primaryColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isHiddenInHifz) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = onSurfaceColor.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = StringKey.QURAN_HIFZ_REVEAL_HINT.resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = primaryColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                        )
                    }
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = ayah.arabicText,
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.9f).sp,
                                textDirection = TextDirection.Rtl
                            ),
                            color = onSurfaceColor,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                thickness = 0.5.dp,
                color = dividerColor
            )
        }

        item(
            key = "verses_pagination_footer_${surah.number}",
            contentType = "pagination_footer"
        ) {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                QuranPaginationFooter(
                    loadedCount = visibleAyahs.size,
                    totalCount = totalAyahCount,
                    hasMore = hasMoreAyahs,
                    language = language,
                    onLoadMore = onLoadMoreAyahs
                )
            }
        }
    }
}
