package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah
import com.example.data.quran.RevelationType
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.SepiaPaperSurface
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

@Composable
internal fun MushafContinuousPage(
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
    selectedAyah: Ayah?,
    playingAyahNumber: Int?,
    highlightedAyahNumber: Int? = null,
    bookmarkedAyahNumbers: Set<Int>,
    targetScrollAyahNumber: Int?,
    targetScrollTrigger: Int = 0,
    onTargetScrollConsumed: () -> Unit,
    onVisibleAyahChanged: (Int) -> Unit,
    onAyahClick: (Ayah) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val animationsEnabled = LocalAnimationsEnabled.current
    val topMarginPx = with(LocalDensity.current) { 20.dp.roundToPx() }
    val primaryColor = if (isSepiaMode) SepiaPaperAccent else MaterialTheme.colorScheme.primary
    val onSurfaceColor = if (isSepiaMode) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
    val mushafBannerColor = if (isSepiaMode) SepiaPaperSurface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    val mushafBannerBorder = if (isSepiaMode) SepiaPaperBorder else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val dividerColor = if (isSepiaMode) SepiaPaperBorder.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val highlightColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
    val playingHighlightColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
    val bookmarkHighlightColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    val hifzMaskBgColor = onSurfaceColor.copy(alpha = 0.14f)

    val ayahChunks = remember(visibleAyahs) {
        visibleAyahs.chunked(QURAN_PAGE_SIZE)
    }

    val chunkAyahStartOffsets = remember(ayahChunks) {
        ayahChunks.map { chunk ->
            val map = LinkedHashMap<Int, Int>(chunk.size)
            var cursor = 0
            for (ayah in chunk) {
                map[ayah.ayahNumber] = cursor
                cursor += ayah.arabicText.length + formatAyahEndOrnament(ayah.ayahNumber).length
            }
            map
        }
    }

    val chunkTextLayouts = remember(surah.number, fontSizeSp) { mutableStateMapOf<Int, TextLayoutResult>() }
    val chunkTextTopOffsets = remember(surah.number, fontSizeSp) { mutableStateMapOf<Int, Int>() }

    suspend fun scrollToExactAyahInChunks(targetAyah: Int, animate: Boolean): Boolean {
        val chunkIdx = ayahChunks.indexOfFirst { chunk ->
            chunk.any { it.ayahNumber == targetAyah }
        }
        if (chunkIdx < 0) return false

        val itemIndex = chunkIdx + 1
        val charOffset = chunkAyahStartOffsets.getOrNull(chunkIdx)?.get(targetAyah) ?: 0

        if (chunkTextLayouts[chunkIdx] == null) {
            listState.scrollToItem(itemIndex)
        }

        val layoutResult = chunkTextLayouts[chunkIdx]
            ?: withTimeoutOrNull(800L) {
                snapshotFlow { chunkTextLayouts[chunkIdx] }.filterNotNull().first()
            }

        val exactScrollOffset = if (layoutResult != null && layoutResult.layoutInput.text.isNotEmpty()) {
            val safeOffset = charOffset.coerceIn(0, layoutResult.layoutInput.text.length - 1)
            val line = layoutResult.getLineForOffset(safeOffset)
            val lineTopPx = layoutResult.getLineTop(line).roundToInt()
            val textTopPx = chunkTextTopOffsets[chunkIdx] ?: 0
            (textTopPx + lineTopPx - topMarginPx).coerceAtLeast(0)
        } else {
            0
        }

        if (animate && animationsEnabled) {
            listState.animateScrollToItem(itemIndex, exactScrollOffset)
        } else {
            listState.scrollToItem(itemIndex, exactScrollOffset)
        }
        return true
    }

    LaunchedEffect(targetScrollAyahNumber, targetScrollTrigger, ayahChunks.size) {
        val targetAyah = targetScrollAyahNumber ?: return@LaunchedEffect
        if (scrollToExactAyahInChunks(targetAyah, animate = true)) {
            onTargetScrollConsumed()
        }
    }

    LaunchedEffect(playingAyahNumber, ayahChunks.size) {
        val active = playingAyahNumber ?: return@LaunchedEffect
        scrollToExactAyahInChunks(active, animate = true)
    }

    LaunchedEffect(listState, ayahChunks, chunkAyahStartOffsets) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (firstIdx, scrollOffsetPx) ->
            val chunkIdx = (firstIdx - 1).coerceAtLeast(0)
            val offsetsMap = chunkAyahStartOffsets.getOrNull(chunkIdx)
            val layoutResult = chunkTextLayouts[chunkIdx]
            val textTopPx = chunkTextTopOffsets[chunkIdx] ?: 0
            val resolvedAyahNumber = if (firstIdx > 0 && layoutResult != null && offsetsMap != null && offsetsMap.isNotEmpty()) {
                val relativeY = (scrollOffsetPx + topMarginPx - textTopPx).coerceAtLeast(0).toFloat()
                val line = layoutResult.getLineForVerticalPosition(relativeY)
                val lineStartOffset = layoutResult.getLineStart(line)
                var matchedAyahNum = ayahChunks[chunkIdx].first().ayahNumber
                for ((ayahNum, startOff) in offsetsMap) {
                    if (startOff <= lineStartOffset) {
                        matchedAyahNum = ayahNum
                    } else {
                        break
                    }
                }
                matchedAyahNum
            } else {
                ayahChunks.getOrNull(chunkIdx)?.firstOrNull()?.ayahNumber
            }
            if (resolvedAyahNumber != null) {
                onVisibleAyahChanged(resolvedAyahNumber)
            }
        }
    }

    LaunchedEffect(listState, hasMoreAyahs, visibleAyahs.size) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val hasScrolled = listState.firstVisibleItemIndex >= 1 ||
                listState.firstVisibleItemScrollOffset > 80
            hasScrolled && totalItems > 0 && lastVisible >= totalItems - 2
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && hasMoreAyahs) {
                onLoadMoreAyahs()
            }
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("mushaf_continuous_scroll")
    ) {
        item(
            key = "mushaf_header_${surah.number}",
            contentType = "mushaf_header"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mushaf_page_container"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = mushafBannerColor,
                    border = BorderStroke(1.dp, mushafBannerBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "۞ سورة ${surah.arabicName} ۞",
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontSize = 25.sp,
                                lineHeight = 38.sp,
                                textDirection = TextDirection.Rtl
                            ),
                            fontWeight = FontWeight.Bold,
                            color = primaryColor,
                            textAlign = TextAlign.Center
                        )
                        val revArabic = if (surah.revelationType == RevelationType.MECCAN) "مكية" else "مدنية"
                        Text(
                            text = "$revArabic • ${surah.versesCount} آية • الجزء ${surah.juz}",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceColor.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isHifzMode) {
                        StringKey.QURAN_HIFZ_REVEAL_HINT.resolve(language)
                    } else {
                        StringKey.QURAN_TAP_AYAH_HINT.resolve(language)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceColor.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center
                )

                if (surah.number != 1 && surah.number != 9) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = (fontSizeSp - 1).coerceAtLeast(18).sp,
                            lineHeight = (fontSizeSp * 1.7f).sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = primaryColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        itemsIndexed(
            items = ayahChunks,
            key = { chunkIdx, _ -> "mushaf_chunk_${surah.number}_$chunkIdx" },
            contentType = { _, _ -> "mushaf_chunk" }
        ) { chunkIdx, chunkAyahs ->
            val chunkStart = chunkAyahs.first().ayahNumber
            val chunkEnd = chunkAyahs.last().ayahNumber

            val chunkAnnotatedText = remember(
                chunkAyahs,
                fontSizeSp,
                selectedAyah?.id,
                playingAyahNumber,
                highlightedAyahNumber,
                bookmarkedAyahNumbers,
                isHifzMode,
                revealedHifzKeys,
                primaryColor,
                onSurfaceColor,
                highlightColor,
                playingHighlightColor,
                bookmarkHighlightColor,
                hifzMaskBgColor
            ) {
                buildAnnotatedString {
                    chunkAyahs.forEach { ayah ->
                        val ayahKey = "${ayah.surahNumber}:${ayah.ayahNumber}"
                        val isSelected = selectedAyah?.id == ayah.id
                        val isPlaying = playingAyahNumber == ayah.ayahNumber
                        val isSearchHighlighted = highlightedAyahNumber == ayah.ayahNumber
                        val isBookmarked = ayah.ayahNumber in bookmarkedAyahNumbers
                        val isHiddenInHifz = isHifzMode &&
                            ayahKey !in revealedHifzKeys &&
                            !isPlaying &&
                            !isSelected &&
                            !isSearchHighlighted
                        val fgColor = if (isHiddenInHifz) Color.Transparent else onSurfaceColor
                        val bgColor = when {
                            isPlaying -> playingHighlightColor
                            isSelected || isSearchHighlighted -> highlightColor
                            isHiddenInHifz -> hifzMaskBgColor
                            isBookmarked -> bookmarkHighlightColor
                            else -> Color.Transparent
                        }
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "ayah_${ayah.ayahNumber}",
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = fgColor,
                                        background = bgColor
                                    )
                                ),
                                linkInteractionListener = { onAyahClick(ayah) }
                            )
                        ) {
                            append(ayah.arabicText)
                        }

                        withStyle(
                            style = SpanStyle(
                                color = if (isBookmarked) IslamicGoldAccent else primaryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = (fontSizeSp * 0.85f).sp
                            )
                        ) {
                            append(formatAyahEndOrnament(ayah.ayahNumber))
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                if (chunkIdx > 0 && totalAyahCount > QURAN_PAGE_SIZE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 0.5.dp,
                            color = dividerColor
                        )
                        Text(
                            text = "$chunkStart – $chunkEnd",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor.copy(alpha = 0.75f),
                            fontWeight = FontWeight.Medium
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 0.5.dp,
                            color = dividerColor
                        )
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SelectionContainer(
                        modifier = Modifier.onPlaced { coords ->
                            chunkTextTopOffsets[chunkIdx] = coords.positionInParent().y.roundToInt()
                        }
                    ) {
                        Text(
                            text = chunkAnnotatedText,
                            onTextLayout = { layoutResult ->
                                chunkTextLayouts[chunkIdx] = layoutResult
                            },
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 2.05f).sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = if (surah.versesCount <= 7) TextAlign.Center else TextAlign.Justify,
                                color = onSurfaceColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mushaf_flowing_text")
                        )
                    }
                }
            }
        }

        item(
            key = "mushaf_pagination_footer_${surah.number}",
            contentType = "pagination_footer"
        ) {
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
