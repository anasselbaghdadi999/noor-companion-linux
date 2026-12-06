package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.AyahShareImageGenerator
import com.example.data.quran.CuratedSurah
import com.example.data.quran.KhatmahManager
import com.example.data.quran.MushafPageContent
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranAudioPlayerController
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.components.AyahDetailsBottomSheet
import com.example.ui.components.FirstTimeReciterChoiceSheet
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.SepiaPaperSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MushafPagerView(
    initialPageNumber: Int,
    fontSizeSp: Int,
    language: AppLanguage,
    audioPlayer: QuranAudioPlayerController,
    appState: AppState,
    onBookmarkAyah: (CuratedSurah, Ayah) -> Unit,
    onCurrentPageChanged: (Int) -> Unit,
    onPageAnchorChanged: (Int, Int, Int) -> Unit = { _, _, _ -> },
    targetPageNumber: Int? = null,
    onTargetPageConsumed: () -> Unit = {},
    highlightedAyahKey: String? = null,
    targetScrollTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val animationsEnabled = LocalAnimationsEnabled.current

    val safeInitialIndex = (initialPageNumber - 1).coerceIn(0, KhatmahManager.TOTAL_MUSHAF_PAGES - 1)
    val pagerState = rememberPagerState(
        initialPage = safeInitialIndex,
        pageCount = { KhatmahManager.TOTAL_MUSHAF_PAGES }
    )
    var selectedSliceAndAyah by remember { mutableStateOf<Pair<CuratedSurah, Ayah>?>(null) }
    var pendingPagerPlayRequest by remember { mutableStateOf<Triple<CuratedSurah, Ayah, Boolean>?>(null) }

    fun requestPagerPlayAyah(sliceSurah: CuratedSurah, ayah: Ayah, singleAyah: Boolean) {
        val isAlreadyActiveSameAyah = audioPlayer.currentSurahNumber == sliceSurah.number &&
            audioPlayer.currentAyahNumber == ayah.ayahNumber &&
            !audioPlayer.isFullSurahPlayback &&
            (audioPlayer.status == AudioPlaybackStatus.PLAYING ||
                audioPlayer.status == AudioPlaybackStatus.BUFFERING ||
                audioPlayer.status == AudioPlaybackStatus.PAUSED)
        if (singleAyah && isAlreadyActiveSameAyah && appState.hasChosenReciter && appState.selectedReciter.supportsPerAyah) {
            audioPlayer.toggleSingleAyah(sliceSurah.number, ayah.ayahNumber, sliceSurah.versesCount)
            return
        }
        if (!appState.hasChosenReciter || !appState.selectedReciter.supportsPerAyah) {
            pendingPagerPlayRequest = Triple(sliceSurah, ayah, singleAyah)
            return
        }
        if (singleAyah) {
            audioPlayer.toggleSingleAyah(sliceSurah.number, ayah.ayahNumber, sliceSurah.versesCount)
        } else {
            audioPlayer.playAyah(sliceSurah.number, ayah.ayahNumber, sliceSurah.versesCount)
        }
    }

    val currentPageNumber = pagerState.currentPage + 1
    val currentJuz = MushafPageMapper.juzForPage(currentPageNumber)

    LaunchedEffect(currentPageNumber, context) {
        onCurrentPageChanged(currentPageNumber)
        val appCtx = context.applicationContext
        val anchor = withContext(Dispatchers.Default) {
            val content = MushafPageMapper.loadPageContent(appCtx, currentPageNumber)
            val firstSlice = content.slices.firstOrNull()
            if (firstSlice != null) {
                firstSlice.surah.number to (firstSlice.ayahs.firstOrNull()?.ayahNumber ?: 1)
            } else {
                val surahNum = MushafPageMapper.surahRangesForPage(currentPageNumber).firstOrNull()?.first?.number
                    ?: KhatmahManager.surahNumberForPage(currentPageNumber)
                surahNum to 1
            }
        }
        onPageAnchorChanged(currentPageNumber, anchor.first, anchor.second)
    }

    LaunchedEffect(targetPageNumber) {
        val targetPage = targetPageNumber ?: return@LaunchedEffect
        val targetIndex = (targetPage - 1).coerceIn(0, KhatmahManager.TOTAL_MUSHAF_PAGES - 1)
        if (pagerState.currentPage != targetIndex) {
            if (animationsEnabled) {
                pagerState.animateScrollToPage(targetIndex)
            } else {
                pagerState.scrollToPage(targetIndex)
            }
        }
        onTargetPageConsumed()
    }

    val isSepia = appState.isMushafSepiaMode
    val isHifz = appState.isHifzHideMode
    var revealedHifzKeys by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(isHifz) {
        if (!isHifz) revealedHifzKeys = emptySet()
    }

    val primaryColor = if (isSepia) SepiaPaperAccent else MaterialTheme.colorScheme.primary
    val onSurfaceColor = if (isSepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
    val cardSurfaceColor = if (isSepia) SepiaPaperSurface else MaterialTheme.colorScheme.surfaceContainerLowest
    val cardBorderColor = if (isSepia) SepiaPaperBorder else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val bannerSurfaceColor = if (isSepia) SepiaPaperBorder.copy(alpha = 0.24f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    val highlightColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    val playingHighlightColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
    val bookmarkHighlightColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    val hifzMaskBgColor = onSurfaceColor.copy(alpha = 0.14f)

    val bookmarkedKeys = remember(appState.quranBookmarks, appState.quranBookmark) {
        buildSet {
            appState.quranBookmark?.let { add("${it.surahNumber}:${it.ayahNumber}") }
            appState.quranBookmarks.forEach { add("${it.surahNumber}:${it.ayahNumber}") }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("mushaf_604_pager_container")
    ) {
        if (isHifz) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = StringKey.QURAN_HIFZ_REVEAL_HINT.resolve(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("mushaf_604_horizontal_pager")
            ) { pageIndex ->
                val pageNum = pageIndex + 1
                val pageContent by produceState<MushafPageContent?>(initialValue = null, key1 = pageNum) {
                    val appCtx = context.applicationContext
                    value = withContext(Dispatchers.Default) {
                        MushafPageMapper.loadPageContent(appCtx, pageNum)
                    }
                }

                MushafPageSurface(
                    content = pageContent,
                    fontSizeSp = fontSizeSp,
                    language = language,
                    audioPlayer = audioPlayer,
                    selectedAyahId = selectedSliceAndAyah?.second?.id,
                    highlightedAyahKey = highlightedAyahKey,
                    targetScrollTrigger = targetScrollTrigger,
                    bookmarkedKeys = bookmarkedKeys,
                    isHifz = isHifz,
                    revealedHifzKeys = revealedHifzKeys,
                    primaryColor = primaryColor,
                    onSurfaceColor = onSurfaceColor,
                    cardSurfaceColor = cardSurfaceColor,
                    cardBorderColor = cardBorderColor,
                    bannerSurfaceColor = bannerSurfaceColor,
                    highlightColor = highlightColor,
                    playingHighlightColor = playingHighlightColor,
                    bookmarkHighlightColor = bookmarkHighlightColor,
                    hifzMaskBgColor = hifzMaskBgColor,
                    onSelectAyah = { sliceSurah, ayah, shouldReveal ->
                        if (shouldReveal) {
                            revealedHifzKeys = revealedHifzKeys + "${ayah.surahNumber}:${ayah.ayahNumber}"
                        }
                        selectedSliceAndAyah = sliceSurah to ayah
                    }
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("mushaf_604_footer"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            coroutineScope.launch {
                                if (animationsEnabled) {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                } else {
                                    pagerState.scrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        }
                    },
                    enabled = pagerState.currentPage > 0,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_mushaf_prev_page")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "${StringKey.MUSHAF_PAGE_NUMBER.resolve(language)} ${(currentPageNumber - 1).coerceAtLeast(1)}",
                        tint = if (pagerState.currentPage > 0) primaryColor else onSurfaceColor.copy(alpha = 0.25f)
                    )
                }

                Text(
                    text = "${StringKey.MUSHAF_PAGE_NUMBER.resolve(language)} $currentPageNumber / ${KhatmahManager.TOTAL_MUSHAF_PAGES} • ${StringKey.JUZ_LABEL.resolve(language)} $currentJuz",
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                IconButton(
                    onClick = {
                        if (pagerState.currentPage < KhatmahManager.TOTAL_MUSHAF_PAGES - 1) {
                            coroutineScope.launch {
                                if (animationsEnabled) {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                } else {
                                    pagerState.scrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        }
                    },
                    enabled = pagerState.currentPage < KhatmahManager.TOTAL_MUSHAF_PAGES - 1,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_mushaf_next_page")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "${StringKey.MUSHAF_PAGE_NUMBER.resolve(language)} ${(currentPageNumber + 1).coerceAtMost(KhatmahManager.TOTAL_MUSHAF_PAGES)}",
                        tint = if (pagerState.currentPage < KhatmahManager.TOTAL_MUSHAF_PAGES - 1) primaryColor else onSurfaceColor.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }

    selectedSliceAndAyah?.let { (sliceSurah, ayah) ->
        val isPlayingThis = audioPlayer.currentSurahNumber == sliceSurah.number &&
            audioPlayer.currentAyahNumber == ayah.ayahNumber &&
            audioPlayer.status == AudioPlaybackStatus.PLAYING
        val isBufferingThis = audioPlayer.currentSurahNumber == sliceSurah.number &&
            audioPlayer.currentAyahNumber == ayah.ayahNumber &&
            audioPlayer.status == AudioPlaybackStatus.BUFFERING
        val isCurrentBookmarked = "${ayah.surahNumber}:${ayah.ayahNumber}" in bookmarkedKeys

        AyahDetailsBottomSheet(
            surah = sliceSurah,
            ayah = ayah,
            isBookmarked = isCurrentBookmarked,
            isPlayingThisAyah = isPlayingThis,
            isBufferingThisAyah = isBufferingThis,
            language = language,
            onPlayPause = { requestPagerPlayAyah(sliceSurah, ayah, singleAyah = true) },
            onPlayContinuousFromHere = { requestPagerPlayAyah(sliceSurah, ayah, singleAyah = false) },
            onBookmark = { onBookmarkAyah(sliceSurah, ayah) },
            onCopy = {
                val copyText = when (language) {
                    AppLanguage.ARABIC -> "${ayah.arabicText}\n(سورة ${sliceSurah.arabicName} : ${ayah.ayahNumber})"
                    AppLanguage.ENGLISH -> "${ayah.arabicText}\n(Surah ${sliceSurah.englishName} ${sliceSurah.number}:${ayah.ayahNumber})"
                    AppLanguage.FRENCH -> "${ayah.arabicText}\n(Sourate ${sliceSurah.frenchName} ${sliceSurah.number}:${ayah.ayahNumber})"
                }
                clipboardManager.setText(AnnotatedString(copyText))
                Toast.makeText(context, StringKey.COPIED_TOAST.resolve(language), Toast.LENGTH_SHORT).show()
            },
            onShareImage = {
                coroutineScope.launch {
                    val shared = AyahShareImageGenerator.shareAyahAsImageAsync(context, ayah, language)
                    if (!shared) {
                        Toast.makeText(context, StringKey.AYAH_IMAGE_SHARED_ERROR.resolve(language), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { selectedSliceAndAyah = null }
        )
    }

    pendingPagerPlayRequest?.let { (sliceSurah, targetAyah, isSingleAyah) ->
        val isWarning = appState.hasChosenReciter && !appState.selectedReciter.supportsPerAyah
        FirstTimeReciterChoiceSheet(
            language = language,
            isFullSurahReciterWarning = isWarning,
            currentReciter = appState.selectedReciter,
            onSelectReciter = { chosen ->
                appState.setSelectedReciter(chosen)
                audioPlayer.setReciter(chosen)
                pendingPagerPlayRequest = null
                if (isSingleAyah) {
                    audioPlayer.playSingleAyah(sliceSurah.number, targetAyah.ayahNumber, sliceSurah.versesCount)
                } else {
                    audioPlayer.playAyah(sliceSurah.number, targetAyah.ayahNumber, sliceSurah.versesCount)
                }
            },
            onPlayFullSurahInstead = if (isWarning) {
                {
                    pendingPagerPlayRequest = null
                    audioPlayer.playFullSurah(sliceSurah.number, sliceSurah.versesCount)
                }
            } else null,
            onDismiss = { pendingPagerPlayRequest = null }
        )
    }
}
