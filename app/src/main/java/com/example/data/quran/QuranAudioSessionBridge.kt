package com.example.data.quran

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState

internal fun buildRichQuranMediaItem(
    appContext: Context?,
    uri: Uri,
    surahNumber: Int,
    ayahNumber: Int,
    totalAyahs: Int,
    isFullSurah: Boolean,
    isSingleAyah: Boolean,
    activeReciter: QuranReciter,
    effectiveReciter: QuranReciter
): MediaItem {
    val lang = appContext?.let { AppState.getSavedLanguage(it) } ?: AppLanguage.ARABIC
    val surahMeta = QuranRepository.curatedSurahs.getOrNull(surahNumber - 1)
    val surahName = when (lang) {
        AppLanguage.ARABIC -> surahMeta?.let { "سورة ${it.arabicName}" } ?: "سورة $surahNumber"
        AppLanguage.ENGLISH -> surahMeta?.let { "Surah ${it.englishName}" } ?: "Surah $surahNumber"
        AppLanguage.FRENCH -> surahMeta?.let { "Sourate ${it.frenchName}" } ?: "Sourate $surahNumber"
    }
    val title = if (isFullSurah) {
        surahName
    } else {
        "$surahName • ${StringKey.AYAH_LABEL.resolve(lang)} $ayahNumber"
    }
    val artist = effectiveReciter.nameKey.resolve(lang)
    val extras = Bundle().apply {
        putInt(QuranMediaService.EXTRA_SURAH_NUMBER, surahNumber)
        putInt(QuranMediaService.EXTRA_AYAH_NUMBER, ayahNumber)
        putInt(QuranMediaService.EXTRA_TOTAL_AYAHS, totalAyahs)
        putBoolean(QuranMediaService.EXTRA_IS_FULL_SURAH, isFullSurah)
        putBoolean(QuranAudioPlayerController.EXTRA_SINGLE_AYAH_MODE, isSingleAyah)
        putString(QuranMediaService.EXTRA_RECITER_ID, activeReciter.id)
        putString(QuranAudioPlayerController.EXTRA_PLAYBACK_RECITER_ID, effectiveReciter.id)
    }
    return MediaItem.Builder()
        .setUri(uri)
        .setMediaId("${effectiveReciter.id}_${surahNumber}_${ayahNumber}_${if (isSingleAyah) "single" else "cont"}")
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(StringKey.APP_NAME.resolve(lang))
                .setExtras(extras)
                .build()
        )
        .build()
}

object SharedQuranAudioHolder {
    @Volatile
    private var sharedController: QuranAudioPlayerController? = null
    private val listeners = LinkedHashMap<Any, (Int) -> Unit>()

    private val dispatchAyahChange: (Int) -> Unit = { ayah ->
        val snapshot = synchronized(listeners) { listeners.values.toList() }
        snapshot.forEach { cb -> cb(ayah) }
    }

    fun getOrCreate(
        context: Context,
        initialReciter: QuranReciter = QuranReciter.ISLAM_SOBHI
    ): QuranAudioPlayerController {
        sharedController?.let { return it }
        return synchronized(this) {
            sharedController ?: QuranAudioPlayerController(
                appContext = context.applicationContext
            ) { dispatchAyahChange }.apply {
                activeReciter = initialReciter
            }.also { sharedController = it }
        }
    }

    internal fun registerCallback(token: Any, callback: (Int) -> Unit) {
        synchronized(listeners) {
            listeners[token] = callback
        }
    }

    internal fun unregisterCallback(token: Any) {
        synchronized(listeners) {
            listeners.remove(token)
        }
    }

    internal fun releaseAll() {
        synchronized(this) {
            sharedController?.release()
            sharedController = null
            synchronized(listeners) { listeners.clear() }
        }
    }
}

@Composable
fun rememberQuranAudioPlayer(
    initialReciter: QuranReciter = QuranReciter.ISLAM_SOBHI,
    onActiveAyahChanged: (Int) -> Unit = {}
): QuranAudioPlayerController {
    val context = LocalContext.current.applicationContext
    val latestCallback by rememberUpdatedState(onActiveAyahChanged)
    val controller = remember(context) {
        SharedQuranAudioHolder.getOrCreate(context, initialReciter)
    }
    val callbackToken = remember { Any() }
    DisposableEffect(controller) {
        SharedQuranAudioHolder.registerCallback(callbackToken) { ayah ->
            latestCallback(ayah)
        }
        onDispose {
            SharedQuranAudioHolder.unregisterCallback(callbackToken)
        }
    }
    return controller
}
