package com.example.ui.screens

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.data.quran.AudioPlaybackStatus
import com.example.data.quran.Ayah
import com.example.data.quran.AyahShareImageGenerator
import com.example.data.quran.CuratedSurah
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.SurahLoadState
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.components.AddBookmarkDialog
import com.example.ui.components.AyahDetailsBottomSheet
import com.example.ui.components.FirstTimeReciterChoiceSheet
import com.example.ui.components.QuranAudioSheet
import com.example.ui.components.QuranReadingStyle
import com.example.ui.components.ReaderDisplaySettingsSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun QuranReaderDialogsAndSheets(
    surah: CuratedSurah,
    surahLoadState: SurahLoadState,
    language: AppLanguage,
    appState: AppState,
    audioPlayer: QuranAudioPlayerController,
    activeReadingStyle: QuranReadingStyle,
    latestVisibleAyahNumber: Int,
    ayahPendingLabelDialog: Pair<CuratedSurah, Ayah>?,
    selectedAyahForSheet: Ayah?,
    showDisplaySettingsSheet: Boolean,
    showAudioSheet: Boolean,
    pendingAyahPlayRequest: Pair<Ayah, Boolean>?,
    clipboardManager: ClipboardManager,
    coroutineScope: CoroutineScope,
    onSaveNamedBookmark: (CuratedSurah, Int, String) -> Unit,
    onDismissBookmarkDialog: () -> Unit,
    onUpdateSelectedAyah: (Ayah?) -> Unit,
    onNavigateToAyahFromSheet: (Int) -> Unit,
    onRequestPlayAyah: (Ayah, Boolean) -> Unit,
    onOpenBookmarkForAyah: (CuratedSurah, Ayah) -> Unit,
    onSelectReadingStyle: (QuranReadingStyle, Int) -> Unit,
    onDismissDisplaySettingsSheet: () -> Unit,
    onDismissAudioSheet: () -> Unit,
    onDismissPendingPlayRequest: () -> Unit
) {
    val context = LocalContext.current

    ayahPendingLabelDialog?.let { (bookmarkSurah, targetAyah) ->
        val bookmarkSurahName = when (language) {
            AppLanguage.ARABIC -> "${bookmarkSurah.number}. سورة ${bookmarkSurah.arabicName}"
            AppLanguage.ENGLISH -> "${bookmarkSurah.number}. Surah ${bookmarkSurah.englishName}"
            AppLanguage.FRENCH -> "${bookmarkSurah.number}. Sourate ${bookmarkSurah.frenchName}"
        }
        AddBookmarkDialog(
            surahName = bookmarkSurahName,
            ayahNumber = targetAyah.ayahNumber,
            language = language,
            onConfirm = { label ->
                onSaveNamedBookmark(bookmarkSurah, targetAyah.ayahNumber, label)
                onDismissBookmarkDialog()
            },
            onDismiss = onDismissBookmarkDialog
        )
    }

    val loadedAyahs = (surahLoadState as? SurahLoadState.Success)?.ayahs.orEmpty()
    selectedAyahForSheet?.let { ayah ->
        val currentIndex = loadedAyahs.indexOfFirst { it.ayahNumber == ayah.ayahNumber }
        val canGoPrev = currentIndex > 0
        val canGoNext = currentIndex in 0 until (loadedAyahs.size - 1)
        val isPlayingThis = audioPlayer.currentSurahNumber == surah.number &&
            audioPlayer.currentAyahNumber == ayah.ayahNumber &&
            audioPlayer.status == AudioPlaybackStatus.PLAYING
        val isBufferingThis = audioPlayer.currentSurahNumber == surah.number &&
            audioPlayer.currentAyahNumber == ayah.ayahNumber &&
            audioPlayer.status == AudioPlaybackStatus.BUFFERING
        val isBookmarked = appState.isAyahBookmarked(surah.number, ayah.ayahNumber) ||
            (appState.quranBookmark?.surahNumber == surah.number && appState.quranBookmark?.ayahNumber == ayah.ayahNumber)

        AyahDetailsBottomSheet(
            surah = surah,
            ayah = ayah,
            isBookmarked = isBookmarked,
            isPlayingThisAyah = isPlayingThis,
            isBufferingThisAyah = isBufferingThis,
            language = language,
            canGoPrevious = canGoPrev,
            canGoNext = canGoNext,
            onPreviousAyah = if (loadedAyahs.isNotEmpty()) {
                {
                    if (canGoPrev) {
                        val prev = loadedAyahs[currentIndex - 1]
                        onUpdateSelectedAyah(prev)
                        onNavigateToAyahFromSheet(prev.ayahNumber)
                    }
                }
            } else null,
            onNextAyah = if (loadedAyahs.isNotEmpty()) {
                {
                    if (canGoNext) {
                        val next = loadedAyahs[currentIndex + 1]
                        onUpdateSelectedAyah(next)
                        onNavigateToAyahFromSheet(next.ayahNumber)
                    }
                }
            } else null,
            onPlayPause = { onRequestPlayAyah(ayah, true) },
            onPlayContinuousFromHere = { onRequestPlayAyah(ayah, false) },
            onBookmark = { onOpenBookmarkForAyah(surah, ayah) },
            onCopy = {
                val copyText = when (language) {
                    AppLanguage.ARABIC ->
                        "${ayah.arabicText}\n(سورة ${surah.arabicName} : ${ayah.ayahNumber})"
                    AppLanguage.ENGLISH ->
                        "${ayah.arabicText}\n(Surah ${surah.englishName} ${surah.number}:${ayah.ayahNumber})"
                    AppLanguage.FRENCH ->
                        "${ayah.arabicText}\n(Sourate ${surah.frenchName} ${surah.number}:${ayah.ayahNumber})"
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
            onDismiss = { onUpdateSelectedAyah(null) }
        )
    }

    if (showDisplaySettingsSheet) {
        ReaderDisplaySettingsSheet(
            activeStyle = activeReadingStyle,
            onSelectStyle = { style ->
                val resolvedPage = MushafPageMapper.pageForAyah(
                    surah.number,
                    latestVisibleAyahNumber,
                    (surahLoadState as? SurahLoadState.Success)?.ayahs
                )
                onSelectReadingStyle(style, resolvedPage)
            },
            appState = appState,
            language = language,
            canCopyFullSurah = surahLoadState is SurahLoadState.Success,
            onCopyFullSurah = {
                val loaded = (surahLoadState as? SurahLoadState.Success)?.ayahs ?: return@ReaderDisplaySettingsSheet
                clipboardManager.setText(AnnotatedString(formatFullSurahForCopy(surah, loaded)))
                Toast.makeText(context, StringKey.COPIED_TOAST.resolve(language), Toast.LENGTH_SHORT).show()
            },
            onDismiss = onDismissDisplaySettingsSheet
        )
    }

    if (showAudioSheet) {
        QuranAudioSheet(
            surah = surah,
            currentAyahNumber = selectedAyahForSheet?.ayahNumber ?: latestVisibleAyahNumber,
            audioPlayer = audioPlayer,
            appState = appState,
            language = language,
            onDismiss = onDismissAudioSheet
        )
    }

    pendingAyahPlayRequest?.let { (targetAyah, isSingleAyah) ->
        val isWarning = appState.hasChosenReciter && !appState.selectedReciter.supportsPerAyah
        val total = loadedAyahs.size.coerceAtLeast(surah.versesCount)
        FirstTimeReciterChoiceSheet(
            language = language,
            isFullSurahReciterWarning = isWarning,
            currentReciter = appState.selectedReciter,
            onSelectReciter = { chosen ->
                appState.setSelectedReciter(chosen)
                audioPlayer.setReciter(chosen)
                onDismissPendingPlayRequest()
                if (isSingleAyah) {
                    audioPlayer.playSingleAyah(surah.number, targetAyah.ayahNumber, total)
                } else {
                    audioPlayer.playAyah(surah.number, targetAyah.ayahNumber, total)
                }
            },
            onPlayFullSurahInstead = if (isWarning) {
                {
                    onDismissPendingPlayRequest()
                    audioPlayer.playFullSurah(surah.number, total)
                }
            } else null,
            onDismiss = onDismissPendingPlayRequest
        )
    }
}
