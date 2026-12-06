package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.data.quran.AyahSearchResult
import com.example.data.quran.CuratedSurah
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.QuranRepository
import com.example.data.quran.RevelationType
import com.example.data.quran.SurahLoadState
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.components.QuranBookmarksSheet
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorPushPopTransform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuranScreen(
    appState: AppState,
    sharedAudioPlayer: QuranAudioPlayerController? = null,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val animationsEnabled = LocalAnimationsEnabled.current
    val indexListState = rememberLazyListState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedBrowseTab by remember { mutableIntStateOf(0) }
    var selectedFilterCategory by remember { mutableIntStateOf(0) }
    var randomAyah by remember { mutableStateOf(QuranRepository.getRandomAyah()) }
    var isFetchingRandomAyah by remember { mutableStateOf(false) }
    var isReflectionExpanded by remember { mutableStateOf(false) }

    var selectedSurahForReading by remember { mutableStateOf<CuratedSurah?>(null) }
    var pendingTargetAyahNumber by remember { mutableStateOf<Int?>(null) }
    var surahLoadState by remember { mutableStateOf<SurahLoadState>(SurahLoadState.Loading) }
    var retryCounter by remember { mutableIntStateOf(0) }
    var showBookmarksSheet by remember { mutableStateOf(false) }

    var ayahSearchResults by remember { mutableStateOf<List<AyahSearchResult>>(emptyList()) }
    var isSearchingAyahs by remember { mutableStateOf(false) }

    LaunchedEffect(appState.requestedSurahToOpen, appState.requestedAyahToScroll) {
        val targetSurahNumber = appState.requestedSurahToOpen ?: return@LaunchedEffect
        val surah = QuranRepository.curatedSurahs.find { it.number == targetSurahNumber }
        if (surah != null) {
            pendingTargetAyahNumber = appState.requestedAyahToScroll
            selectedSurahForReading = surah
        }
        appState.requestOpenSurah(null, null)
    }

    LaunchedEffect(selectedSurahForReading?.number, retryCounter) {
        val surah = selectedSurahForReading ?: return@LaunchedEffect
        surahLoadState = SurahLoadState.Loading
        surahLoadState = withContext(Dispatchers.IO) {
            QuranRepository.loadSurahAyahs(context, surah)
        }
    }

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.length < 2) {
            ayahSearchResults = emptyList()
            isSearchingAyahs = false
            return@LaunchedEffect
        }
        isSearchingAyahs = true
        delay(250L)
        ayahSearchResults = withContext(Dispatchers.IO) {
            QuranRepository.searchAllAyahs(context, trimmed, maxResults = 40)
        }
        isSearchingAyahs = false
    }

    val filteredSurahs = remember(searchQuery, selectedFilterCategory) {
        val searched = QuranRepository.searchCuratedSurahs(searchQuery)
        if (searchQuery.isNotBlank()) {
            searched
        } else {
            when (selectedFilterCategory) {
                1 -> searched.filter { it.revelationType == RevelationType.MECCAN }
                2 -> searched.filter { it.revelationType == RevelationType.MEDINAN }
                3 -> searched.filter { it.number >= 78 }
                4 -> searched.filter { it.versesCount <= 15 }
                else -> searched
            }
        }
    }

    val bookmarkedAyahBySurah = remember(appState.quranBookmark, appState.quranBookmarks) {
        buildMap {
            for (bm in appState.quranBookmarks) {
                putIfAbsent(bm.surahNumber, bm.ayahNumber)
            }
            appState.quranBookmark?.let { put(it.surahNumber, it.ayahNumber) }
        }
    }

    val offlineReadySurahIds by produceState<Set<Int>>(
        initialValue = emptySet(),
        key1 = context,
        key2 = selectedSurahForReading?.number
    ) {
        val appCtx = context.applicationContext
        value = withContext(Dispatchers.IO) {
            QuranRepository.curatedSurahs
                .filter { QuranRepository.isSurahCachedOffline(appCtx, it.number) }
                .map { it.number }
                .toSet()
        }
    }

    LaunchedEffect(selectedSurahForReading) {
        appState.setQuranReaderActive(selectedSurahForReading != null)
    }

    AnimatedContent(
        targetState = selectedSurahForReading,
        contentKey = { it?.number ?: -1 },
        transitionSpec = {
            noorPushPopTransform(
                isForward = targetState != null,
                enabled = animationsEnabled
            )
        },
        modifier = modifier.fillMaxSize(),
        label = "quran_reader_navigation"
    ) { activeSurah ->
        if (activeSurah != null) {
            QuranReaderView(
                surah = activeSurah,
                surahLoadState = surahLoadState,
                initialTargetAyahNumber = pendingTargetAyahNumber,
                appState = appState,
                onRetry = { retryCounter++ },
                onOpenBookmarksSheet = { showBookmarksSheet = true },
                onClose = {
                    pendingTargetAyahNumber = null
                    selectedSurahForReading = null
                },
                sharedAudioPlayer = sharedAudioPlayer,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val resumeTarget = appState.lastReadPosition ?: appState.quranBookmark
            val isShowingManualBookmark = appState.lastReadPosition == null && appState.quranBookmark != null

            QuranIndexListContent(
                listState = indexListState,
                language = lang,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                bookmarksCount = appState.quranBookmarks.size,
                onOpenBookmarksSheet = { showBookmarksSheet = true },
                resumeTarget = resumeTarget,
                isShowingManualBookmark = isShowingManualBookmark,
                onResumeReading = { resumeSurah, ayahNum ->
                    pendingTargetAyahNumber = ayahNum
                    selectedSurahForReading = resumeSurah
                },
                onClearResumeBookmark = {
                    appState.clearQuranBookmark()
                    Toast.makeText(
                        context,
                        StringKey.QURAN_BOOKMARK_CLEARED_TOAST.resolve(lang),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                randomAyah = randomAyah,
                isReflectionExpanded = isReflectionExpanded,
                isFetchingRandomAyah = isFetchingRandomAyah,
                onToggleReflectionExpand = { isReflectionExpanded = !isReflectionExpanded },
                onRefreshRandomAyah = {
                    coroutineScope.launch {
                        isFetchingRandomAyah = true
                        randomAyah = withContext(Dispatchers.IO) {
                            QuranRepository.fetchRandomAyahFromQuran(
                                context = context,
                                excludingId = randomAyah.id
                            )
                        }
                        isFetchingRandomAyah = false
                    }
                },
                onCopyRandomAyah = {
                    val text = when (lang) {
                        AppLanguage.ARABIC ->
                            "${randomAyah.arabicText}\n(سورة ${randomAyah.surahArabicName} : ${randomAyah.ayahNumber})"
                        AppLanguage.ENGLISH ->
                            "${randomAyah.arabicText}\n(Surah ${randomAyah.surahEnglishName} ${randomAyah.surahNumber}:${randomAyah.ayahNumber})"
                        AppLanguage.FRENCH ->
                            "${randomAyah.arabicText}\n(Sourate ${randomAyah.surahFrenchName} ${randomAyah.surahNumber}:${randomAyah.ayahNumber})"
                    }
                    clipboardManager.setText(AnnotatedString(text))
                    Toast.makeText(context, StringKey.COPIED_TOAST.resolve(lang), Toast.LENGTH_SHORT).show()
                },
                onOpenRandomAyahSurah = {
                    val target = QuranRepository.curatedSurahs.find { it.number == randomAyah.surahNumber }
                    if (target != null) {
                        pendingTargetAyahNumber = randomAyah.ayahNumber
                        selectedSurahForReading = target
                    }
                },
                selectedBrowseTab = selectedBrowseTab,
                onSelectBrowseTab = { selectedBrowseTab = it },
                isSearchingAyahs = isSearchingAyahs,
                ayahSearchResults = ayahSearchResults,
                onSelectAyahSearchResult = { result ->
                    pendingTargetAyahNumber = result.ayah.ayahNumber
                    selectedSurahForReading = result.surah
                },
                selectedFilterCategory = selectedFilterCategory,
                onSelectFilterCategory = { selectedFilterCategory = it },
                filteredSurahs = filteredSurahs,
                offlineReadySurahIds = offlineReadySurahIds,
                bookmarkedAyahBySurah = bookmarkedAyahBySurah,
                onSelectSurah = { surah, bookmarkedAyah ->
                    pendingTargetAyahNumber = bookmarkedAyah
                    selectedSurahForReading = surah
                },
                onSelectJuz = { startSurah, startAyah ->
                    val targetSurah = QuranRepository.curatedSurahs.find { it.number == startSurah }
                    if (targetSurah != null) {
                        pendingTargetAyahNumber = startAyah
                        selectedSurahForReading = targetSurah
                    }
                }
            )
        }
    }

    if (showBookmarksSheet) {
        QuranBookmarksSheet(
            bookmarks = appState.quranBookmarks,
            language = lang,
            onSelectBookmark = { bm ->
                val targetSurah = QuranRepository.curatedSurahs.find { it.number == bm.surahNumber }
                showBookmarksSheet = false
                if (targetSurah != null) {
                    pendingTargetAyahNumber = bm.ayahNumber
                    selectedSurahForReading = targetSurah
                }
            },
            onDeleteBookmark = { id ->
                appState.removeQuranBookmark(id)
            },
            onDismiss = { showBookmarksSheet = false }
        )
    }
}
