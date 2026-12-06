package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah
import com.example.data.quran.KhatmahManager
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.QuranRepository
import com.example.data.quran.SurahLoadState
import com.example.data.quran.rememberQuranAudioPlayer
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.components.QuranReadingStyle
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBackground
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun QuranReaderView(
    surah: CuratedSurah,
    surahLoadState: SurahLoadState,
    initialTargetAyahNumber: Int?,
    appState: AppState,
    onRetry: () -> Unit,
    onOpenBookmarksSheet: () -> Unit,
    onClose: () -> Unit,
    sharedAudioPlayer: QuranAudioPlayerController? = null,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        appState.setQuranReaderActive(true)
        onDispose {
            appState.setQuranReaderActive(false)
        }
    }

    var selectedAyahForSheet by remember(surah.number) { mutableStateOf<Ayah?>(null) }
    var pendingTargetAyahNumber by remember(surah.number, initialTargetAyahNumber) {
        mutableStateOf(initialTargetAyahNumber)
    }
    var latestVisibleAyahNumber by remember(surah.number) {
        mutableIntStateOf(initialTargetAyahNumber ?: 1)
    }
    var ayahPendingLabelDialog by remember(surah.number) { mutableStateOf<Pair<CuratedSurah, Ayah>?>(null) }
    val activeReadingStyle = appState.quranReadingStyle
    val isMushafPagerMode = activeReadingStyle == QuranReadingStyle.PAGES_604
    var pendingPagerTargetPage by remember(surah.number) { mutableStateOf<Int?>(null) }
    var showDisplaySettingsSheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }

    var isInSurahSearchOpen by remember(surah.number) { mutableStateOf(false) }
    var inSurahSearchQuery by remember(surah.number) { mutableStateOf("") }
    var showInSurahResultsDropdown by remember(surah.number) { mutableStateOf(true) }
    var activeInSurahMatchIndex by remember(surah.number) { mutableIntStateOf(0) }
    var highlightedSearchAyahNumber by remember(surah.number) { mutableStateOf<Int?>(null) }
    var targetScrollTrigger by remember(surah.number) { mutableIntStateOf(0) }

    var currentMushafPageNumber by remember(surah.number) {
        mutableIntStateOf(
            MushafPageMapper.pageForAyah(
                surah.number,
                initialTargetAyahNumber ?: 1,
                (surahLoadState as? SurahLoadState.Success)?.ayahs
            )
        )
    }
    var currentMushafPageAnchor by remember(surah.number, initialTargetAyahNumber) {
        mutableStateOf(surah.number to (initialTargetAyahNumber ?: 1))
    }
    var revealedHifzKeys by remember(surah.number) { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(appState.isHifzHideMode) {
        if (!appState.isHifzHideMode) revealedHifzKeys = emptySet()
    }

    val loadedSurahAyahs = (surahLoadState as? SurahLoadState.Success)?.ayahs.orEmpty()
    val inSurahMatches = remember(inSurahSearchQuery, loadedSurahAyahs) {
        QuranRepository.searchAyahsInSurah(loadedSurahAyahs, inSurahSearchQuery)
    }

    fun jumpToSurahSearchMatch(index: Int, ayah: Ayah, collapseDropdown: Boolean) {
        activeInSurahMatchIndex = index
        highlightedSearchAyahNumber = ayah.ayahNumber
        latestVisibleAyahNumber = ayah.ayahNumber
        pendingTargetAyahNumber = ayah.ayahNumber
        targetScrollTrigger++
        if (collapseDropdown) {
            showInSurahResultsDropdown = false
        }
        if (isMushafPagerMode) {
            val targetPage = MushafPageMapper.pageForAyah(surah.number, ayah.ayahNumber, loadedSurahAyahs)
            currentMushafPageNumber = targetPage
            pendingPagerTargetPage = targetPage
        }
    }

    val fallbackAudioPlayer = rememberQuranAudioPlayer(
        initialReciter = appState.selectedReciter
    ) { activeAyah ->
        latestVisibleAyahNumber = activeAyah
        pendingTargetAyahNumber = activeAyah
    }
    val audioPlayer = sharedAudioPlayer ?: fallbackAudioPlayer

    LaunchedEffect(appState.selectedReciter) {
        audioPlayer.setReciter(appState.selectedReciter)
    }

    LaunchedEffect(audioPlayer.currentSurahNumber, audioPlayer.currentAyahNumber) {
        if (audioPlayer.currentSurahNumber == surah.number && sharedAudioPlayer != null) {
            audioPlayer.currentAyahNumber?.let { activeAyah ->
                latestVisibleAyahNumber = activeAyah
                pendingTargetAyahNumber = activeAyah
            }
        }
    }

    LaunchedEffect(isMushafPagerMode, pendingTargetAyahNumber, surah.number, surahLoadState) {
        if (!isMushafPagerMode) return@LaunchedEffect
        val targetAyah = pendingTargetAyahNumber ?: return@LaunchedEffect
        val loadedAyahs = (surahLoadState as? SurahLoadState.Success)?.ayahs
        val targetPage = withContext(Dispatchers.Default) {
            MushafPageMapper.pageForAyah(surah.number, targetAyah, loadedAyahs)
        }
        currentMushafPageNumber = targetPage
        pendingPagerTargetPage = targetPage
        currentMushafPageAnchor = surah.number to targetAyah
        if (surahLoadState is SurahLoadState.Success) {
            pendingTargetAyahNumber = null
        }
    }

    LaunchedEffect(isMushafPagerMode, latestVisibleAyahNumber, surahLoadState) {
        if (!isMushafPagerMode) {
            val loadedAyahs = (surahLoadState as? SurahLoadState.Success)?.ayahs
            currentMushafPageNumber = withContext(Dispatchers.Default) {
                MushafPageMapper.pageForAyah(
                    surah.number,
                    latestVisibleAyahNumber,
                    loadedAyahs
                )
            }
        }
    }

    val saveLastReadIfNeeded = {
        if (surahLoadState is SurahLoadState.Success || isMushafPagerMode) {
            if (isMushafPagerMode) {
                appState.saveLastReadPosition(
                    surahNumber = currentMushafPageAnchor.first,
                    ayahNumber = currentMushafPageAnchor.second.coerceAtLeast(1)
                )
            } else {
                appState.saveLastReadPosition(
                    surahNumber = surah.number,
                    ayahNumber = latestVisibleAyahNumber.coerceIn(1, surah.versesCount)
                )
            }
        }
    }

    LaunchedEffect(latestVisibleAyahNumber, currentMushafPageAnchor, isMushafPagerMode, surah.number, surahLoadState) {
        delay(300L)
        saveLastReadIfNeeded()
    }

    LaunchedEffect(
        latestVisibleAyahNumber,
        isMushafPagerMode,
        currentMushafPageNumber,
        appState.khatmahAutoSyncEnabled,
        surahLoadState
    ) {
        if (!appState.khatmahAutoSyncEnabled) return@LaunchedEffect
        val loadedAyahs = (surahLoadState as? SurahLoadState.Success)?.ayahs
        if (!isMushafPagerMode && loadedAyahs == null) return@LaunchedEffect
        delay(350L)
        withContext(Dispatchers.IO) {
            val resolvedPage = if (isMushafPagerMode) {
                currentMushafPageNumber
            } else {
                MushafPageMapper.pageForAyah(surah.number, latestVisibleAyahNumber, loadedAyahs)
            }
            KhatmahManager.syncPageFromReader(context, resolvedPage, true)
        }
    }

    var pendingAyahPlayRequest by remember { mutableStateOf<Pair<Ayah, Boolean>?>(null) }

    fun requestPlayAyah(ayah: Ayah, singleAyah: Boolean) {
        val loaded = (surahLoadState as? SurahLoadState.Success)?.ayahs.orEmpty()
        val total = loaded.size.coerceAtLeast(surah.versesCount)
        val isAlreadyActiveSameAyah = audioPlayer.currentSurahNumber == surah.number &&
            audioPlayer.currentAyahNumber == ayah.ayahNumber &&
            !audioPlayer.isFullSurahPlayback &&
            (audioPlayer.status == AudioPlaybackStatus.PLAYING ||
                audioPlayer.status == AudioPlaybackStatus.BUFFERING ||
                audioPlayer.status == AudioPlaybackStatus.PAUSED)
        if (singleAyah && isAlreadyActiveSameAyah && appState.hasChosenReciter && appState.selectedReciter.supportsPerAyah) {
            audioPlayer.toggleSingleAyah(surah.number, ayah.ayahNumber, total)
            return
        }
        if (!appState.hasChosenReciter || !appState.selectedReciter.supportsPerAyah) {
            pendingAyahPlayRequest = ayah to singleAyah
            return
        }
        if (singleAyah) {
            audioPlayer.toggleSingleAyah(surah.number, ayah.ayahNumber, total)
        } else {
            audioPlayer.playAyah(surah.number, ayah.ayahNumber, total)
        }
    }

    val closeInSurahSearch = {
        isInSurahSearchOpen = false
        inSurahSearchQuery = ""
        showInSurahResultsDropdown = true
        activeInSurahMatchIndex = 0
        highlightedSearchAyahNumber = null
    }

    val closeReader = {
        saveLastReadIfNeeded()
        appState.setQuranReaderActive(false)
        onClose()
    }

    BackHandler(enabled = true) {
        if (isInSurahSearchOpen) {
            closeInSurahSearch()
        } else {
            closeReader()
        }
    }

    LaunchedEffect(surahLoadState, initialTargetAyahNumber) {
        val targetAyahNum = initialTargetAyahNumber ?: return@LaunchedEffect
        if (surahLoadState is SurahLoadState.Success) {
            latestVisibleAyahNumber = targetAyahNum
        }
    }

    val surahTitle = when (lang) {
        AppLanguage.ARABIC -> "سورة ${surah.arabicName}"
        AppLanguage.ENGLISH -> "Surah ${surah.englishName}"
        AppLanguage.FRENCH -> "Sourate ${surah.frenchName}"
    }

    val isSepia = appState.isMushafSepiaMode
    val isHifz = appState.isHifzHideMode
    val canvasBackground = if (isSepia) SepiaPaperBackground else MaterialTheme.colorScheme.background
    val chromeTint = if (isSepia) SepiaPaperAccent else MaterialTheme.colorScheme.primary
    val subtleTextColor = if (isSepia) SepiaPaperInk.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant
    val hairlineColor = if (isSepia) SepiaPaperBorder.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val animationsEnabled = LocalAnimationsEnabled.current

    val isThisSurahPlaying = audioPlayer.currentSurahNumber == surah.number &&
        audioPlayer.status != AudioPlaybackStatus.IDLE

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_reader_screen"),
        color = canvasBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            QuranReaderTopBar(
                surah = surah,
                surahTitle = surahTitle,
                currentMushafPageNumber = currentMushafPageNumber,
                language = lang,
                isSepia = isSepia,
                chromeTint = chromeTint,
                subtleTextColor = subtleTextColor,
                isThisSurahPlaying = isThisSurahPlaying,
                audioStatus = audioPlayer.status,
                isSearchOpen = isInSurahSearchOpen,
                onToggleSearch = {
                    if (isInSurahSearchOpen) {
                        closeInSurahSearch()
                    } else {
                        isInSurahSearchOpen = true
                        showInSurahResultsDropdown = true
                    }
                },
                onClose = closeReader,
                onOpenAudioSheet = { showAudioSheet = true },
                onOpenDisplaySettings = { showDisplaySettingsSheet = true },
                onOpenBookmarksSheet = onOpenBookmarksSheet
            )

            AnimatedVisibility(
                visible = isInSurahSearchOpen,
                enter = noorEnter(animationsEnabled),
                exit = noorExit(animationsEnabled)
            ) {
                QuranSurahSearchPanel(
                    query = inSurahSearchQuery,
                    onQueryChange = { nextQuery ->
                        inSurahSearchQuery = nextQuery
                        activeInSurahMatchIndex = 0
                        showInSurahResultsDropdown = true
                        if (nextQuery.isBlank()) {
                            highlightedSearchAyahNumber = null
                        }
                    },
                    matches = inSurahMatches,
                    activeMatchIndex = activeInSurahMatchIndex,
                    showResultsDropdown = showInSurahResultsDropdown,
                    language = lang,
                    isSepia = isSepia,
                    chromeTint = chromeTint,
                    subtleTextColor = subtleTextColor,
                    onSelectMatch = { index, ayah ->
                        jumpToSurahSearchMatch(index, ayah, collapseDropdown = true)
                    },
                    onPrevMatch = {
                        if (inSurahMatches.isNotEmpty()) {
                            val prevIdx = if (activeInSurahMatchIndex <= 0) {
                                inSurahMatches.lastIndex
                            } else {
                                activeInSurahMatchIndex - 1
                            }
                            jumpToSurahSearchMatch(prevIdx, inSurahMatches[prevIdx], collapseDropdown = false)
                        }
                    },
                    onNextMatch = {
                        if (inSurahMatches.isNotEmpty()) {
                            val nextIdx = (activeInSurahMatchIndex + 1) % inSurahMatches.size
                            jumpToSurahSearchMatch(nextIdx, inSurahMatches[nextIdx], collapseDropdown = false)
                        }
                    },
                    onCloseSearch = closeInSurahSearch
                )
            }

            HorizontalDivider(thickness = 0.5.dp, color = hairlineColor)

            if (isMushafPagerMode) {
                MushafPagerView(
                    initialPageNumber = currentMushafPageNumber,
                    fontSizeSp = appState.quranFontSizeSp,
                    language = lang,
                    audioPlayer = audioPlayer,
                    appState = appState,
                    onBookmarkAyah = { bookmarkSurah, ayah ->
                        ayahPendingLabelDialog = bookmarkSurah to ayah
                    },
                    onCurrentPageChanged = { pageNum ->
                        currentMushafPageNumber = pageNum
                    },
                    onPageAnchorChanged = { pageNum, anchorSurah, anchorAyah ->
                        val sameSurahInitialPage = anchorSurah == surah.number &&
                            pageNum == MushafPageMapper.pageForAyah(
                                surah.number,
                                initialTargetAyahNumber ?: 1,
                                loadedSurahAyahs.takeIf { it.isNotEmpty() }
                            )
                        if (!sameSurahInitialPage || initialTargetAyahNumber == null) {
                            currentMushafPageAnchor = anchorSurah to anchorAyah
                        }
                    },
                    targetPageNumber = pendingPagerTargetPage,
                    onTargetPageConsumed = { pendingPagerTargetPage = null },
                    highlightedAyahKey = highlightedSearchAyahNumber?.let { "${surah.number}:$it" },
                    targetScrollTrigger = targetScrollTrigger,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else when (surahLoadState) {
                is SurahLoadState.Loading -> QuranReaderLoadingView(
                    language = lang,
                    chromeTint = chromeTint,
                    subtleTextColor = subtleTextColor,
                    modifier = Modifier.weight(1f)
                )

                is SurahLoadState.Error -> QuranReaderErrorView(
                    language = lang,
                    subtleTextColor = subtleTextColor,
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )

                is SurahLoadState.Success -> {
                    val bookmarkedAyahNumbers = remember(appState.quranBookmarks, appState.quranBookmark, surah.number) {
                        buildSet {
                            appState.quranBookmark?.takeIf { it.surahNumber == surah.number }?.let { add(it.ayahNumber) }
                            appState.quranBookmarks.filter { it.surahNumber == surah.number }.forEach { add(it.ayahNumber) }
                        }
                    }

                    var visibleAyahCount by remember(surah.number, surahLoadState.ayahs.size) {
                        mutableIntStateOf(
                            computeInitialVisibleAyahCount(
                                totalAyahs = surahLoadState.ayahs.size,
                                targetAyahNumber = pendingTargetAyahNumber
                            )
                        )
                    }

                    LaunchedEffect(pendingTargetAyahNumber, surahLoadState.ayahs.size) {
                        val target = pendingTargetAyahNumber ?: return@LaunchedEffect
                        val needed = computeInitialVisibleAyahCount(surahLoadState.ayahs.size, target)
                        if (needed > visibleAyahCount) {
                            visibleAyahCount = needed
                        }
                    }

                    LaunchedEffect(audioPlayer.currentSurahNumber, audioPlayer.currentAyahNumber, surahLoadState.ayahs.size) {
                        if (audioPlayer.currentSurahNumber == surah.number) {
                            val activeAyah = audioPlayer.currentAyahNumber ?: return@LaunchedEffect
                            val needed = computeInitialVisibleAyahCount(surahLoadState.ayahs.size, activeAyah)
                            if (needed > visibleAyahCount) {
                                visibleAyahCount = needed
                            }
                        }
                    }

                    val safeVisibleCount = visibleAyahCount.coerceIn(0, surahLoadState.ayahs.size)
                    val visibleAyahs = remember(surahLoadState.ayahs, safeVisibleCount) {
                        surahLoadState.ayahs.take(safeVisibleCount)
                    }
                    val hasMoreAyahs = safeVisibleCount < surahLoadState.ayahs.size
                    val loadNextChunk: () -> Unit = {
                        if (visibleAyahCount < surahLoadState.ayahs.size) {
                            visibleAyahCount = (visibleAyahCount + QURAN_PAGE_SIZE)
                                .coerceAtMost(surahLoadState.ayahs.size)
                        }
                    }

                    val playingAyahNumber = if (
                        audioPlayer.currentSurahNumber == surah.number &&
                        audioPlayer.status != AudioPlaybackStatus.IDLE
                    ) {
                        audioPlayer.currentAyahNumber
                    } else {
                        null
                    }

                    if (appState.isMushafMode) {
                        MushafContinuousPage(
                            surah = surah,
                            visibleAyahs = visibleAyahs,
                            totalAyahCount = surahLoadState.ayahs.size,
                            hasMoreAyahs = hasMoreAyahs,
                            onLoadMoreAyahs = loadNextChunk,
                            fontSizeSp = appState.quranFontSizeSp,
                            language = lang,
                            isSepiaMode = isSepia,
                            isHifzMode = isHifz,
                            revealedHifzKeys = revealedHifzKeys,
                            selectedAyah = selectedAyahForSheet,
                            playingAyahNumber = playingAyahNumber,
                            highlightedAyahNumber = highlightedSearchAyahNumber,
                            bookmarkedAyahNumbers = bookmarkedAyahNumbers,
                            targetScrollAyahNumber = pendingTargetAyahNumber,
                            targetScrollTrigger = targetScrollTrigger,
                            onTargetScrollConsumed = { pendingTargetAyahNumber = null },
                            onVisibleAyahChanged = { visibleAyahNum ->
                                latestVisibleAyahNumber = visibleAyahNum
                            },
                            onAyahClick = { ayah ->
                                val ayahKey = "${ayah.surahNumber}:${ayah.ayahNumber}"
                                if (isHifz && ayahKey !in revealedHifzKeys) {
                                    revealedHifzKeys = revealedHifzKeys + ayahKey
                                }
                                latestVisibleAyahNumber = ayah.ayahNumber
                                selectedAyahForSheet = ayah
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    } else {
                        VerseByVerseReaderList(
                            surah = surah,
                            visibleAyahs = visibleAyahs,
                            totalAyahCount = surahLoadState.ayahs.size,
                            hasMoreAyahs = hasMoreAyahs,
                            onLoadMoreAyahs = loadNextChunk,
                            fontSizeSp = appState.quranFontSizeSp,
                            language = lang,
                            isSepiaMode = isSepia,
                            isHifzMode = isHifz,
                            revealedHifzKeys = revealedHifzKeys,
                            playingAyahNumber = playingAyahNumber,
                            highlightedAyahNumber = highlightedSearchAyahNumber,
                            audioStatus = audioPlayer.status,
                            bookmarkedAyahNumbers = bookmarkedAyahNumbers,
                            targetScrollAyahNumber = pendingTargetAyahNumber,
                            targetScrollTrigger = targetScrollTrigger,
                            onTargetScrollConsumed = { pendingTargetAyahNumber = null },
                            onVisibleAyahChanged = { latestVisibleAyahNumber = it },
                            onRevealHifz = { key ->
                                revealedHifzKeys = if (key in revealedHifzKeys) {
                                    revealedHifzKeys - key
                                } else {
                                    revealedHifzKeys + key
                                }
                            },
                            onPlayPauseAyah = { ayah ->
                                requestPlayAyah(ayah, singleAyah = true)
                            },
                            onBookmarkAyah = { ayah -> ayahPendingLabelDialog = surah to ayah },
                            onOpenAyahSheet = { ayah ->
                                selectedAyahForSheet = ayah
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isThisSurahPlaying,
                enter = noorEnter(animationsEnabled),
                exit = noorExit(animationsEnabled)
            ) {
                ReaderDockedAudioBar(
                    surah = surah,
                    audioPlayer = audioPlayer,
                    language = lang,
                    isSepiaMode = isSepia,
                    onOpenAudioSheet = { showAudioSheet = true }
                )
            }
        }
    }

    QuranReaderDialogsAndSheets(
        surah = surah,
        surahLoadState = surahLoadState,
        language = lang,
        appState = appState,
        audioPlayer = audioPlayer,
        activeReadingStyle = activeReadingStyle,
        latestVisibleAyahNumber = latestVisibleAyahNumber,
        ayahPendingLabelDialog = ayahPendingLabelDialog,
        selectedAyahForSheet = selectedAyahForSheet,
        showDisplaySettingsSheet = showDisplaySettingsSheet,
        showAudioSheet = showAudioSheet,
        pendingAyahPlayRequest = pendingAyahPlayRequest,
        clipboardManager = clipboardManager,
        coroutineScope = coroutineScope,
        onSaveNamedBookmark = { targetSurah, ayahNum, label ->
            latestVisibleAyahNumber = ayahNum
            appState.addQuranBookmark(targetSurah.number, ayahNum, label = label)
            Toast.makeText(
                context,
                StringKey.QURAN_BOOKMARK_SAVED_TOAST.resolve(lang),
                Toast.LENGTH_SHORT
            ).show()
        },
        onDismissBookmarkDialog = { ayahPendingLabelDialog = null },
        onUpdateSelectedAyah = { selectedAyahForSheet = it },
        onNavigateToAyahFromSheet = { ayahNum ->
            latestVisibleAyahNumber = ayahNum
            pendingTargetAyahNumber = ayahNum
            targetScrollTrigger++
        },
        onRequestPlayAyah = { ayah, single -> requestPlayAyah(ayah, single) },
        onOpenBookmarkForAyah = { targetSurah, ayah -> ayahPendingLabelDialog = targetSurah to ayah },
        onSelectReadingStyle = { style, resolvedPage ->
            appState.setQuranReadingStyle(style)
            when (style) {
                QuranReadingStyle.CONTINUOUS_MUSHAF, QuranReadingStyle.VERSE_BY_VERSE -> {
                    (highlightedSearchAyahNumber ?: pendingTargetAyahNumber)?.let {
                        pendingTargetAyahNumber = it
                        targetScrollTrigger++
                    }
                }
                QuranReadingStyle.PAGES_604 -> {
                    currentMushafPageNumber = resolvedPage
                    pendingPagerTargetPage = resolvedPage
                    targetScrollTrigger++
                }
            }
        },
        onDismissDisplaySettingsSheet = { showDisplaySettingsSheet = false },
        onDismissAudioSheet = { showAudioSheet = false },
        onDismissPendingPlayRequest = { pendingAyahPlayRequest = null }
    )
}
