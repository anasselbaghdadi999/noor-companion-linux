package com.example.data.quran

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.core.CoreUtils
import com.example.data.prayer.PrayerTimesRepository
import com.example.di.AppContainer
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

object ReciterDownloadManager {
    private const val TAG = "ReciterDownloadManager"
    private const val PREFS_API_CACHE = "noor_reciter_api_cache"
    private const val KEY_CACHE_TIMESTAMP = "cache_timestamp_ms"
    private const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L
    private const val MP3QURAN_API_URL = "https://www.mp3quran.net/api/v3/reciters?language=ar"
    const val DOWNLOAD_CHANNEL_ID = "reciter_audio_downloads"
    internal const val DOWNLOAD_NOTIFICATION_BASE_ID = 4200
    private const val TAG_ALL_DOWNLOADS = "noor_reciter_downloads"

    private val mainHandler = Handler(Looper.getMainLooper())
    private val fallbackScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val httpClient: OkHttpClient by lazy {
        AppContainer.sharedOkHttpClient.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    var stateRevision by mutableIntStateOf(0)
        private set

    private val _reciterDownloadedCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val reciterDownloadedCounts: StateFlow<Map<String, Int>> = _reciterDownloadedCounts.asStateFlow()

    private val progressMap = ConcurrentHashMap<DownloadTaskKey, Float>()
    private val activeStatusMap = ConcurrentHashMap<DownloadTaskKey, SurahDownloadStatus>()
    private val activeCalls = ConcurrentHashMap<DownloadTaskKey, Call>()
    private val fallbackJobs = ConcurrentHashMap<DownloadTaskKey, Job>()
    private val batchFallbackJobs = ConcurrentHashMap<String, Job>()
    private val completionCallbacks = ConcurrentHashMap<DownloadTaskKey, (Boolean) -> Unit>()
    private val metadataRefreshInFlight = AtomicBoolean(false)

    private fun notifyRevision() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            stateRevision++
        } else {
            mainHandler.post { stateRevision++ }
        }
    }

    suspend fun refreshReciterDownloadedCount(context: Context, reciter: QuranReciter): Int {
        val appCtx = context.applicationContext
        val count = withContext(Dispatchers.IO) {
            downloadedCountForReciter(appCtx, reciter)
        }
        _reciterDownloadedCounts.value = _reciterDownloadedCounts.value.toMutableMap().apply {
            put(reciter.id, count)
        }
        return count
    }

    suspend fun refreshAllReciterDownloadedCounts(context: Context): Map<String, Int> {
        val appCtx = context.applicationContext
        val counts = withContext(Dispatchers.IO) {
            QuranReciter.entries.associate { reciter ->
                reciter.id to downloadedCountForReciter(appCtx, reciter)
            }
        }
        _reciterDownloadedCounts.value = counts
        return counts
    }

    internal fun ensureDownloadNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(DOWNLOAD_CHANNEL_ID) == null) {
                val lang = AppState.getSavedLanguage(context)
                val channel = NotificationChannel(
                    DOWNLOAD_CHANNEL_ID,
                    StringKey.RECITER_DOWNLOADS_SUBTITLE.resolve(lang),
                    NotificationManager.IMPORTANCE_LOW
                )
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun uniqueWorkName(reciterId: String, surahNumber: Int): String =
        "noor_reciter_dl_${reciterId}_$surahNumber"

    private fun uniqueBatchWorkName(reciterId: String): String =
        "noor_reciter_batch_$reciterId"

    private fun reciterTag(reciterId: String): String = "reciter_$reciterId"

    private fun normalizeArabicForMatch(text: String): String {
        return CoreUtils.normalizeArabic(text, preserveDaggerAlifVariant = false)
    }

    internal fun enforceHttps(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.startsWith("http://", ignoreCase = true)) {
            "https://" + trimmed.substring(7)
        } else {
            trimmed
        }
    }

    fun getResolvedSurahBaseUrl(context: Context?, reciter: QuranReciter): String {
        val raw = if (context != null) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_API_CACHE, Context.MODE_PRIVATE)
            val cached = prefs.getString("server_${reciter.id}", null)
            if (!cached.isNullOrBlank()) cached else reciter.surahBaseUrl
        } else {
            reciter.surahBaseUrl
        }
        return enforceHttps(raw).trimEnd('/')
    }

    suspend fun refreshReciterMetadataIfNeeded(context: Context, force: Boolean = false) {
        if (metadataRefreshInFlight.get()) return
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_API_CACHE, Context.MODE_PRIVATE)
        val lastFetch = prefs.getLong(KEY_CACHE_TIMESTAMP, 0L)
        if (!force && (System.currentTimeMillis() - lastFetch) < CACHE_TTL_MS &&
            prefs.contains("server_${QuranReciter.ISLAM_SOBHI.id}")
        ) {
            return
        }
        if (!PrayerTimesRepository.isNetworkAvailable(appCtx)) {
            return
        }

        if (!metadataRefreshInFlight.compareAndSet(false, true)) return
        try {
            withContext(Dispatchers.IO) {
                val request = Request.Builder().url(MP3QURAN_API_URL).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use
                    val bodyStr = response.body?.string() ?: return@use
                    val root = JSONObject(bodyStr)
                    val recitersArray = root.optJSONArray("reciters") ?: return@use
                    val editor = prefs.edit()
                    for (i in 0 until recitersArray.length()) {
                        val reciterObj = recitersArray.optJSONObject(i) ?: continue
                        val normName = normalizeArabicForMatch(reciterObj.optString("name", ""))
                        val targetReciter = when {
                            normName.contains("العفاسي") || normName.contains("مشاري راشد") -> QuranReciter.ALAFASY
                            normName.contains("ماهر المعيقلي") -> QuranReciter.MUAIQLY
                            normName.contains("ياسر الدوسري") -> QuranReciter.DOSARI
                            normName.contains("الحصري") -> QuranReciter.HUSARY
                            normName.contains("عبد الباسط") -> QuranReciter.ABDUL_BASIT
                            normName.contains("اسلام صبحي") -> QuranReciter.ISLAM_SOBHI
                            normName.contains("محمد اللحيدان") -> QuranReciter.LUHAIDAN
                            else -> null
                        } ?: continue

                        val moshafArr = reciterObj.optJSONArray("moshaf") ?: continue
                        var bestServer: String? = null
                        var bestCount = -1
                        for (j in 0 until moshafArr.length()) {
                            val m = moshafArr.optJSONObject(j) ?: continue
                            val server = enforceHttps(m.optString("server", "")).trimEnd('/')
                            val count = m.optInt("surah_total", 0)
                            if (server.startsWith("https://", ignoreCase = true) && count >= bestCount) {
                                bestCount = count
                                bestServer = server
                            }
                        }
                        if (!bestServer.isNullOrBlank()) {
                            editor.putString("server_${targetReciter.id}", bestServer)
                        }
                    }
                    editor.putLong(KEY_CACHE_TIMESTAMP, System.currentTimeMillis())
                    editor.apply()
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Reciter metadata refresh failed; keeping bundled mirrors: ${e.message}")
        } finally {
            metadataRefreshInFlight.set(false)
        }
    }

    fun getSurahState(
        context: Context?,
        reciter: QuranReciter,
        surahNumber: Int,
        totalAyahs: Int
    ): SurahDownloadState {
        stateRevision
        val key = DownloadTaskKey(reciter.id, surahNumber)
        val activeStatus = activeStatusMap[key]
        if (activeStatus == SurahDownloadStatus.DOWNLOADING || activeStatus == SurahDownloadStatus.QUEUED) {
            return SurahDownloadState(
                status = activeStatus,
                progress = progressMap[key] ?: 0f
            )
        }
        if (QuranAudioHelper.isSurahDownloaded(context, reciter, surahNumber, totalAyahs)) {
            return SurahDownloadState(status = SurahDownloadStatus.DOWNLOADED, progress = 1f)
        }
        if (activeStatus == SurahDownloadStatus.FAILED) {
            return SurahDownloadState(status = SurahDownloadStatus.FAILED, progress = 0f)
        }
        return SurahDownloadState(status = SurahDownloadStatus.NOT_DOWNLOADED, progress = 0f)
    }

    fun downloadedCountForReciter(context: Context?, reciter: QuranReciter): Int {
        stateRevision
        if (context == null) return 0
        return QuranRepository.curatedSurahs.count { surah ->
            QuranAudioHelper.isSurahDownloaded(context, reciter, surah.number, surah.versesCount)
        }
    }

    fun isAnyDownloadActive(reciter: QuranReciter): Boolean {
        stateRevision
        return activeStatusMap.any { (key, status) ->
            key.reciterId == reciter.id &&
                (status == SurahDownloadStatus.DOWNLOADING || status == SurahDownloadStatus.QUEUED)
        }
    }

    internal fun isTaskStillQueuedOrActive(key: DownloadTaskKey): Boolean {
        val status = activeStatusMap[key]
        return status == SurahDownloadStatus.QUEUED || status == SurahDownloadStatus.DOWNLOADING
    }

    fun enqueueSurahDownload(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int,
        totalAyahs: Int,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val appCtx = context.applicationContext
        val key = DownloadTaskKey(reciter.id, safeSurah)

        if (QuranAudioHelper.isSurahDownloaded(appCtx, reciter, safeSurah, totalAyahs)) {
            onComplete?.invoke(true)
            return
        }

        val currentStatus = activeStatusMap[key]
        if (currentStatus == SurahDownloadStatus.DOWNLOADING || currentStatus == SurahDownloadStatus.QUEUED) {
            if (onComplete != null) {
                completionCallbacks[key] = onComplete
            }
            return
        }

        activeStatusMap[key] = SurahDownloadStatus.QUEUED
        progressMap[key] = 0f
        if (onComplete != null) {
            completionCallbacks[key] = onComplete
        }
        notifyRevision()

        val enqueuedWithWorkManager = enqueueViaWorkManager(appCtx, reciter, safeSurah, totalAyahs)
        if (!enqueuedWithWorkManager) {
            fallbackJobs[key] = fallbackScope.launch {
                onWorkerStarted(key)
                refreshReciterMetadataIfNeeded(appCtx)
                val ok = executeSurahDownloadWork(appCtx, reciter, key)
                if (ok) onWorkerSucceeded(key) else onWorkerFailed(key)
                fallbackJobs.remove(key)
            }
        }
    }

    fun enqueueAllMissingSurahs(context: Context, reciter: QuranReciter) {
        val appCtx = context.applicationContext
        fallbackScope.launch {
            val missing = QuranRepository.curatedSurahs.filter { surah ->
                !QuranAudioHelper.isSurahDownloaded(appCtx, reciter, surah.number, surah.versesCount)
            }
            if (missing.isEmpty()) {
                refreshReciterDownloadedCount(appCtx, reciter)
                return@launch
            }
            missing.forEach { surah ->
                val key = DownloadTaskKey(reciter.id, surah.number)
                val currentStatus = activeStatusMap[key]
                if (currentStatus != SurahDownloadStatus.DOWNLOADING && currentStatus != SurahDownloadStatus.QUEUED) {
                    activeStatusMap[key] = SurahDownloadStatus.QUEUED
                    progressMap[key] = 0f
                }
            }
            notifyRevision()

            val enqueuedBatch = enqueueBatchViaWorkManager(appCtx, reciter)
            if (!enqueuedBatch && batchFallbackJobs[reciter.id]?.isActive != true) {
                batchFallbackJobs[reciter.id] = fallbackScope.launch {
                    try {
                        refreshReciterMetadataIfNeeded(appCtx)
                        for (surah in missing) {
                            val key = DownloadTaskKey(reciter.id, surah.number)
                            if (!isTaskStillQueuedOrActive(key)) continue
                            onWorkerStarted(key)
                            val ok = executeSurahDownloadWork(appCtx, reciter, key)
                            if (ok) onWorkerSucceeded(key) else onWorkerFailed(key)
                        }
                        refreshReciterDownloadedCount(appCtx, reciter)
                    } finally {
                        batchFallbackJobs.remove(reciter.id)
                    }
                }
            }
        }
    }

    private fun enqueueViaWorkManager(
        appContext: Context,
        reciter: QuranReciter,
        surahNumber: Int,
        totalAyahs: Int
    ): Boolean {
        val wm = try {
            WorkManager.getInstance(appContext)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "WorkManager unavailable for single download: ${e.message}")
            return false
        }

        val input = Data.Builder()
            .putString(ReciterDownloadWorker.KEY_RECITER_ID, reciter.id)
            .putInt(ReciterDownloadWorker.KEY_SURAH_NUMBER, surahNumber)
            .putInt(ReciterDownloadWorker.KEY_TOTAL_AYAHS, totalAyahs)
            .build()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<ReciterDownloadWorker>()
            .setInputData(input)
            .setConstraints(constraints)
            .addTag(TAG_ALL_DOWNLOADS)
            .addTag(reciterTag(reciter.id))
            .build()

        return try {
            wm.enqueueUniqueWork(
                uniqueWorkName(reciter.id, surahNumber),
                ExistingWorkPolicy.KEEP,
                request
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to enqueue single download work: ${e.message}")
            false
        }
    }

    private fun enqueueBatchViaWorkManager(
        appContext: Context,
        reciter: QuranReciter
    ): Boolean {
        val wm = try {
            WorkManager.getInstance(appContext)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "WorkManager unavailable for batch download: ${e.message}")
            return false
        }

        val input = Data.Builder()
            .putString(ReciterDownloadWorker.KEY_RECITER_ID, reciter.id)
            .build()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<ReciterBatchDownloadWorker>()
            .setInputData(input)
            .setConstraints(constraints)
            .addTag(TAG_ALL_DOWNLOADS)
            .addTag(reciterTag(reciter.id))
            .build()

        return try {
            wm.enqueueUniqueWork(
                uniqueBatchWorkName(reciter.id),
                ExistingWorkPolicy.KEEP,
                request
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to enqueue batch download work: ${e.message}")
            false
        }
    }

    fun cancelSurahDownload(context: Context?, reciter: QuranReciter, surahNumber: Int) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val key = DownloadTaskKey(reciter.id, safeSurah)
        activeStatusMap.remove(key)
        progressMap.remove(key)
        completionCallbacks.remove(key)
        activeCalls.remove(key)?.cancel()
        fallbackJobs.remove(key)?.cancel()
        if (context != null) {
            try {
                WorkManager.getInstance(context.applicationContext)
                    .cancelUniqueWork(uniqueWorkName(reciter.id, safeSurah))
            } catch (e: Exception) {
                Log.w(TAG, "Cancel unique work skipped: ${e.message}")
            }
        }
        cleanupPartialFiles(context, reciter, safeSurah)
        notifyRevision()
    }

    fun cancelAllForReciter(context: Context?, reciter: QuranReciter) {
        batchFallbackJobs.remove(reciter.id)?.cancel()
        val keysToCancel = activeStatusMap.keys.filter { it.reciterId == reciter.id }
        keysToCancel.forEach { key ->
            activeStatusMap.remove(key)
            progressMap.remove(key)
            completionCallbacks.remove(key)
            activeCalls.remove(key)?.cancel()
            fallbackJobs.remove(key)?.cancel()
            cleanupPartialFiles(context, reciter, key.surahNumber)
        }
        if (context != null) {
            try {
                val wm = WorkManager.getInstance(context.applicationContext)
                wm.cancelUniqueWork(uniqueBatchWorkName(reciter.id))
                wm.cancelAllWorkByTag(reciterTag(reciter.id))
            } catch (e: Exception) {
                Log.w(TAG, "Cancel reciter work skipped: ${e.message}")
            }
        }
        notifyRevision()
    }

    fun deleteSurahDownload(context: Context?, reciter: QuranReciter, surahNumber: Int): Boolean {
        cancelSurahDownload(context, reciter, surahNumber)
        val deleted = QuranAudioHelper.deleteDownloadedSurah(context, reciter, surahNumber)
        if (context != null && deleted) {
            val appCtx = context.applicationContext
            fallbackScope.launch { refreshReciterDownloadedCount(appCtx, reciter) }
        }
        notifyRevision()
        return deleted
    }

    internal fun onWorkerStarted(key: DownloadTaskKey) {
        activeStatusMap[key] = SurahDownloadStatus.DOWNLOADING
        progressMap[key] = 0f
        notifyRevision()
    }

    internal fun onWorkerSucceeded(key: DownloadTaskKey) {
        activeStatusMap.remove(key)
        progressMap[key] = 1f
        val reciter = QuranReciter.entries.firstOrNull { it.id == key.reciterId }
        if (reciter != null) {
            val existing = _reciterDownloadedCounts.value[reciter.id]
            if (existing != null) {
                _reciterDownloadedCounts.value = _reciterDownloadedCounts.value.toMutableMap().apply {
                    put(reciter.id, (existing + 1).coerceAtMost(114))
                }
            }
        }
        notifyRevision()
        val cb = completionCallbacks.remove(key)
        if (cb != null) {
            mainHandler.post { cb(true) }
        }
    }

    internal fun onWorkerFailed(key: DownloadTaskKey) {
        activeStatusMap[key] = SurahDownloadStatus.FAILED
        progressMap.remove(key)
        notifyRevision()
        val cb = completionCallbacks.remove(key)
        if (cb != null) {
            mainHandler.post { cb(false) }
        }
    }

    internal fun onWorkerCancelled(context: Context, reciter: QuranReciter, key: DownloadTaskKey) {
        activeStatusMap.remove(key)
        progressMap.remove(key)
        completionCallbacks.remove(key)
        cleanupPartialFiles(context, reciter, key.surahNumber)
        notifyRevision()
    }

    private fun cleanupPartialFiles(context: Context?, reciter: QuranReciter, surahNumber: Int) {
        val ctx = context ?: return
        val dir = QuranAudioHelper.getLocalSurahAudioDir(ctx, reciter, surahNumber)
        if (dir.exists() && dir.isDirectory) {
            dir.listFiles()?.forEach { file ->
                if (file.name.endsWith(".part")) {
                    file.delete()
                }
            }
        }
    }

    internal fun executeSurahDownloadWork(
        context: Context,
        reciter: QuranReciter,
        key: DownloadTaskKey,
        isCancelledCheck: () -> Boolean = { false },
        onPercentUpdate: (Int) -> Unit = {}
    ): Boolean {
        val dir = QuranAudioHelper.getLocalSurahAudioDir(context, reciter, key.surahNumber)
        if (!dir.exists()) dir.mkdirs()

        val target = QuranAudioHelper.getLocalFullSurahFile(context, reciter, key.surahNumber)
        if (target.exists() && target.length() > 100L) {
            return true
        }
        if (!PrayerTimesRepository.isNetworkAvailable(context)) {
            return false
        }

        val resolvedBase = getResolvedSurahBaseUrl(context, reciter)
        val url = String.format(Locale.US, "%s/%03d.mp3", resolvedBase, key.surahNumber.coerceIn(1, 114))
        val tmpFile = File(dir, "${target.name}.part")

        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Nour/2.5.0")
                .build()
            val call = httpClient.newCall(request)
            activeCalls[key] = call

            call.execute().use { response ->
                if (!response.isSuccessful) {
                    tmpFile.delete()
                    return false
                }
                val body = response.body ?: run {
                    tmpFile.delete()
                    return false
                }
                val totalBytes = body.contentLength()
                var bytesCopied = 0L
                var lastReportedPercent = -3
                var lastNotifyMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            if (isCancelledCheck() || activeStatusMap[key] != SurahDownloadStatus.DOWNLOADING) {
                                throw CancellationException("Download cancelled")
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesCopied += read
                            if (totalBytes > 0L) {
                                val fraction = (bytesCopied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.99f)
                                val pct = (fraction * 100).toInt()
                                val nowMs = SystemClock.elapsedRealtime()
                                if (pct - lastReportedPercent >= 3 && nowMs - lastNotifyMs >= 100L) {
                                    lastReportedPercent = pct
                                    lastNotifyMs = nowMs
                                    progressMap[key] = fraction
                                    notifyRevision()
                                    onPercentUpdate(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
                if (tmpFile.length() <= 100L) {
                    tmpFile.delete()
                    return false
                }
                if (target.exists()) target.delete()
                val renamed = tmpFile.renameTo(target)
                if (!renamed) {
                    tmpFile.delete()
                }
                renamed
            }
        } catch (_: CancellationException) {
            tmpFile.delete()
            false
        } catch (e: Exception) {
            Log.w(TAG, "Download error for ${reciter.id} surah ${key.surahNumber}: ${e.message}")
            tmpFile.delete()
            false
        } finally {
            activeCalls.remove(key)
        }
    }
}
