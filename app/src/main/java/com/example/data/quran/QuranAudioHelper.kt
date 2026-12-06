package com.example.data.quran

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.data.prayer.PrayerTimesRepository
import com.example.di.AppContainer
import com.example.localization.StringKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class AudioPlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR
}

enum class QuranReciter(
    val id: String,
    val surahBaseUrl: String,
    val ayahBaseUrl: String?,
    val nameKey: StringKey
) {
    ALAFASY(
        id = "alafasy",
        surahBaseUrl = "https://server8.mp3quran.net/afs",
        ayahBaseUrl = "https://everyayah.com/data/Alafasy_128kbps",
        nameKey = StringKey.RECITER_ALAFASY
    ),
    MUAIQLY(
        id = "muaiqly",
        surahBaseUrl = "https://server12.mp3quran.net/maher",
        ayahBaseUrl = "https://everyayah.com/data/MaherAlMuaiqly128kbps",
        nameKey = StringKey.RECITER_MUAIQLY
    ),
    DOSARI(
        id = "dosari",
        surahBaseUrl = "https://server11.mp3quran.net/yasser",
        ayahBaseUrl = "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps",
        nameKey = StringKey.RECITER_DOSARI
    ),
    HUSARY(
        id = "husary",
        surahBaseUrl = "https://server13.mp3quran.net/husr",
        ayahBaseUrl = "https://everyayah.com/data/Husary_128kbps",
        nameKey = StringKey.RECITER_HUSARY
    ),
    ABDUL_BASIT(
        id = "abdul_basit",
        surahBaseUrl = "https://server7.mp3quran.net/basit",
        ayahBaseUrl = "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps",
        nameKey = StringKey.RECITER_ABDUL_BASIT
    ),
    ISLAM_SOBHI(
        id = "islam_sobhi",
        surahBaseUrl = "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem",
        ayahBaseUrl = null,
        nameKey = StringKey.RECITER_ISLAM_SOBHI
    ),
    LUHAIDAN(
        id = "luhaidan",
        surahBaseUrl = "https://server8.mp3quran.net/lhdan",
        ayahBaseUrl = null,
        nameKey = StringKey.RECITER_LUHAIDAN
    );

    val supportsPerAyah: Boolean
        get() = ayahBaseUrl != null

    companion object {
        val perAyahReciters: List<QuranReciter>
            get() = entries.filter { it.supportsPerAyah }

        fun fromId(id: String?): QuranReciter {
            return entries.firstOrNull { it.id == id } ?: ISLAM_SOBHI
        }
    }
}

@OptIn(UnstableApi::class)
object QuranAudioHelper {
    private const val CACHE_MAX_BYTES = 250L * 1024L * 1024L // 250 MB

    @Volatile
    private var simpleCacheInstance: SimpleCache? = null

    private val downloadHttpClient: OkHttpClient by lazy {
        AppContainer.sharedOkHttpClient.newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @OptIn(UnstableApi::class)
    fun buildConfiguredExoPlayer(context: Context): ExoPlayer {
        val ctx = context.applicationContext
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Nour/2.5.0")
            .setConnectTimeoutMs(10_000)
            .setReadTimeoutMs(15_000)
            .setAllowCrossProtocolRedirects(true)
        val upstreamFactory = DefaultDataSource.Factory(ctx, httpFactory)
        val cache = getSimpleCache(ctx)
        val mediaSourceFactory = if (cache != null) {
            val cacheFactory = CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(upstreamFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
            DefaultMediaSourceFactory(cacheFactory)
        } else {
            DefaultMediaSourceFactory(upstreamFactory)
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        return ExoPlayer.Builder(ctx)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttributes, true)
            .build()
    }

    fun buildSurahAudioUrl(
        surahNumber: Int,
        reciter: QuranReciter = QuranReciter.ISLAM_SOBHI,
        context: Context? = null
    ): String {
        val s = surahNumber.coerceIn(1, 114)
        val baseUrl = ReciterDownloadManager.getResolvedSurahBaseUrl(context, reciter)
        return String.format(Locale.US, "%s/%03d.mp3", baseUrl, s)
    }

    fun buildAyahAudioUrl(
        surahNumber: Int,
        ayahNumber: Int,
        reciter: QuranReciter = QuranReciter.ISLAM_SOBHI
    ): String {
        val s = surahNumber.coerceIn(1, 114)
        val a = ayahNumber.coerceAtLeast(1)
        val ayahBase = reciter.ayahBaseUrl?.let { ReciterDownloadManager.enforceHttps(it).trimEnd('/') }
        return if (ayahBase != null) {
            String.format(Locale.US, "%s/%03d%03d.mp3", ayahBase, s, a)
        } else {
            buildSurahAudioUrl(s, reciter)
        }
    }

    fun getLocalSurahAudioDir(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int
    ): File {
        return File(context.filesDir, "audio_surahs/${reciter.id}/$surahNumber")
    }

    fun getLocalFullSurahFile(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int
    ): File {
        val dir = getLocalSurahAudioDir(context, reciter, surahNumber)
        val fileName = String.format(Locale.US, "%03d.mp3", surahNumber.coerceIn(1, 114))
        return File(dir, fileName)
    }

    fun getLocalAyahAudioFile(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int,
        ayahNumber: Int
    ): File {
        val dir = getLocalSurahAudioDir(context, reciter, surahNumber)
        val fileName = String.format(Locale.US, "%03d%03d.mp3", surahNumber.coerceIn(1, 114), ayahNumber.coerceAtLeast(1))
        return File(dir, fileName)
    }

    fun isSurahDownloaded(
        context: Context?,
        reciter: QuranReciter,
        surahNumber: Int,
        totalAyahs: Int
    ): Boolean {
        if (context == null || totalAyahs <= 0) return false
        val fullSurahFile = getLocalFullSurahFile(context, reciter, surahNumber)
        if (fullSurahFile.exists() && fullSurahFile.length() > 100L) {
            return true
        }
        val dir = getLocalSurahAudioDir(context, reciter, surahNumber)
        if (!dir.exists() || !dir.isDirectory) return false
        val first = getLocalAyahAudioFile(context, reciter, surahNumber, 1)
        val last = getLocalAyahAudioFile(context, reciter, surahNumber, totalAyahs)
        return first.exists() && first.length() > 0L && last.exists() && last.length() > 0L
    }

    fun deleteDownloadedSurah(
        context: Context?,
        reciter: QuranReciter,
        surahNumber: Int
    ): Boolean {
        if (context == null) return false
        val dir = getLocalSurahAudioDir(context, reciter, surahNumber)
        return if (dir.exists()) dir.deleteRecursively() else true
    }

    suspend fun downloadSurahAudio(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int,
        totalAyahs: Int,
        onProgress: (Float) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val dir = getLocalSurahAudioDir(context, reciter, surahNumber)
        if (!dir.exists()) dir.mkdirs()

        val target = getLocalFullSurahFile(context, reciter, surahNumber)
        if (target.exists() && target.length() > 100L) {
            onProgress(1f)
            return@withContext true
        }
        if (!PrayerTimesRepository.isNetworkAvailable(context)) {
            return@withContext false
        }
        val url = buildSurahAudioUrl(surahNumber, reciter, context)
        val tmpFile = File(dir, "${target.name}.part")
        val success = try {
            val request = Request.Builder().url(url).build()
            downloadHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use false
                val body = response.body ?: return@use false
                val totalBytes = body.contentLength()
                var copied = 0L
                body.byteStream().use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            copied += read
                            if (totalBytes > 0L) {
                                onProgress((copied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.99f))
                            }
                        }
                    }
                }
                tmpFile.length() > 100L
            }
        } catch (ce: CancellationException) {
            tmpFile.delete()
            throw ce
        } catch (_: Exception) {
            false
        }
        if (!success) {
            tmpFile.delete()
            return@withContext false
        }
        if (target.exists()) target.delete()
        tmpFile.renameTo(target)
        onProgress(1f)
        true
    }

    @OptIn(UnstableApi::class)
    @Synchronized
    fun getSimpleCache(context: Context): SimpleCache? {
        simpleCacheInstance?.let { return it }
        return try {
            val cacheDir = File(context.cacheDir, "quran_audio_cache").apply {
                if (!exists()) mkdirs()
            }
            val evictor = LeastRecentlyUsedCacheEvictor(CACHE_MAX_BYTES)
            val dbProvider = StandaloneDatabaseProvider(context.applicationContext)
            SimpleCache(cacheDir, evictor, dbProvider).also {
                simpleCacheInstance = it
            }
        } catch (_: Exception) {
            null
        }
    }
}
