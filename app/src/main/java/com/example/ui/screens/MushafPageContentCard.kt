package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah
import com.example.data.quran.MushafPageContent
import com.example.data.quran.QuranAudioPlayerController
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGoldAccent
import kotlin.math.roundToInt

@Composable
internal fun MushafPageSurface(
    content: MushafPageContent?,
    fontSizeSp: Int,
    language: AppLanguage,
    audioPlayer: QuranAudioPlayerController,
    selectedAyahId: Int?,
    highlightedAyahKey: String? = null,
    targetScrollTrigger: Int = 0,
    bookmarkedKeys: Set<String>,
    isHifz: Boolean,
    revealedHifzKeys: Set<String>,
    primaryColor: Color,
    onSurfaceColor: Color,
    cardSurfaceColor: Color,
    cardBorderColor: Color,
    bannerSurfaceColor: Color,
    highlightColor: Color,
    playingHighlightColor: Color,
    bookmarkHighlightColor: Color,
    hifzMaskBgColor: Color,
    onSelectAyah: (CuratedSurah, Ayah, Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(18.dp),
        color = cardSurfaceColor,
        border = BorderStroke(1.dp, cardBorderColor)
    ) {
        if (content == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val scrollState = rememberScrollState()
            val topMarginPx = with(LocalDensity.current) { 16.dp.roundToPx() }
            val sliceTextLayouts = remember(content.pageNumber, fontSizeSp) { mutableStateMapOf<Int, TextLayoutResult>() }
            val sliceTextTopOffsets = remember(content.pageNumber, fontSizeSp) { mutableStateMapOf<Int, Int>() }
            val sliceAyahOffsets = remember(content) {
                content.slices.map { slice ->
                    val map = HashMap<String, Int>(slice.ayahs.size)
                    var cursor = 0
                    for (ayah in slice.ayahs) {
                        map["${ayah.surahNumber}:${ayah.ayahNumber}"] = cursor
                        cursor += ayah.arabicText.length + formatAyahEndOrnament(ayah.ayahNumber).length
                    }
                    map
                }
            }

            val matchingSliceIdx = remember(content, highlightedAyahKey) {
                if (highlightedAyahKey == null) -1
                else sliceAyahOffsets.indexOfFirst { highlightedAyahKey in it }
            }
            val activeLayout = if (matchingSliceIdx >= 0) sliceTextLayouts[matchingSliceIdx] else null
            val activeTopOffset = if (matchingSliceIdx >= 0) sliceTextTopOffsets[matchingSliceIdx] else null

            LaunchedEffect(highlightedAyahKey, targetScrollTrigger, content.pageNumber, activeLayout, activeTopOffset) {
                val targetKey = highlightedAyahKey ?: return@LaunchedEffect
                if (matchingSliceIdx < 0) return@LaunchedEffect
                val layout = activeLayout ?: return@LaunchedEffect
                val textTop = activeTopOffset ?: return@LaunchedEffect
                val charOffset = sliceAyahOffsets[matchingSliceIdx][targetKey] ?: return@LaunchedEffect
                if (layout.layoutInput.text.isEmpty()) return@LaunchedEffect
                val safeOffset = charOffset.coerceIn(0, layout.layoutInput.text.length - 1)
                val line = layout.getLineForOffset(safeOffset)
                val lineTop = layout.getLineTop(line).roundToInt()
                val scrollTarget = (textTop + lineTop - topMarginPx).coerceAtLeast(0)
                scrollState.animateScrollTo(scrollTarget)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val leadSurah = content.slices.firstOrNull()?.surah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = leadSurah?.let { "سورة ${it.arabicName}" } ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${StringKey.JUZ_LABEL.resolve(language)} ${content.juzNumber} • ${content.pageNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = onSurfaceColor.copy(alpha = 0.65f),
                        maxLines = 1
                    )
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = cardBorderColor
                )

                content.slices.forEachIndexed { sliceIdx, slice ->
                    if (slice.startsSurah) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = bannerSurfaceColor,
                            border = BorderStroke(0.75.dp, cardBorderColor)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "۞ سورة ${slice.surah.arabicName} ۞",
                                    style = TextStyle(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 32.sp,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor,
                                    textAlign = TextAlign.Center
                                )
                                if (slice.surah.number != 1 && slice.surah.number != 9) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        style = TextStyle(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = (fontSizeSp - 2).coerceAtLeast(16).sp,
                                            lineHeight = (fontSizeSp * 1.55f).sp,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        color = primaryColor,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    val playingHere = audioPlayer.currentSurahNumber == slice.surah.number &&
                        audioPlayer.status != AudioPlaybackStatus.IDLE
                    val playingAyahNum = if (playingHere) audioPlayer.currentAyahNumber else null

                    val annotatedText = remember(
                        slice.ayahs,
                        fontSizeSp,
                        selectedAyahId,
                        highlightedAyahKey,
                        playingAyahNum,
                        bookmarkedKeys,
                        isHifz,
                        revealedHifzKeys,
                        primaryColor,
                        onSurfaceColor,
                        highlightColor,
                        playingHighlightColor,
                        bookmarkHighlightColor,
                        hifzMaskBgColor
                    ) {
                        buildAnnotatedString {
                            slice.ayahs.forEach { ayah ->
                                val ayahKey = "${ayah.surahNumber}:${ayah.ayahNumber}"
                                val isSelected = selectedAyahId == ayah.id
                                val isSearchHighlighted = highlightedAyahKey == ayahKey
                                val isPlaying = playingAyahNum == ayah.ayahNumber
                                val isBookmarked = ayahKey in bookmarkedKeys
                                val isHiddenInHifz = isHifz &&
                                    ayahKey !in revealedHifzKeys &&
                                    !isPlaying &&
                                    !isSelected &&
                                    !isSearchHighlighted
                                val fgColor = if (isHiddenInHifz) {
                                    Color.Transparent
                                } else {
                                    onSurfaceColor
                                }
                                val bgColor = when {
                                    isPlaying -> playingHighlightColor
                                    isSelected || isSearchHighlighted -> highlightColor
                                    isHiddenInHifz -> hifzMaskBgColor
                                    isBookmarked -> bookmarkHighlightColor
                                    else -> Color.Transparent
                                }
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = "pager_ayah_${ayah.surahNumber}_${ayah.ayahNumber}",
                                        styles = TextLinkStyles(
                                            style = SpanStyle(
                                                color = fgColor,
                                                background = bgColor
                                            )
                                        ),
                                        linkInteractionListener = {
                                            onSelectAyah(
                                                slice.surah,
                                                ayah,
                                                isHifz && ayahKey !in revealedHifzKeys
                                            )
                                        }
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

                    SelectionContainer(
                        modifier = Modifier.onPlaced { coords ->
                            sliceTextTopOffsets[sliceIdx] = coords.positionInParent().y.roundToInt()
                        }
                    ) {
                        Text(
                            text = annotatedText,
                            onTextLayout = { layoutResult ->
                                sliceTextLayouts[sliceIdx] = layoutResult
                            },
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 2.0f).sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = if (slice.surah.versesCount <= 7) TextAlign.Center else TextAlign.Justify,
                                color = onSurfaceColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
