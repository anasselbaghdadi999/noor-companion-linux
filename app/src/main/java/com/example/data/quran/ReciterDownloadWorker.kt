package com.example.data.quran

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.data.prayer.PrayerTimesRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState

enum class SurahDownloadStatus {
    NOT_DOWNLOADED,
    QUEUED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED
}

@Immutable
data class SurahDownloadState(
    val status: SurahDownloadStatus,
    val progress: Float = 0f
)

internal data class DownloadTaskKey(
    val reciterId: String,
    val surahNumber: Int
)

/**
 * WorkManager CoroutineWorker executing resilient Surah audio downloads with ForegroundInfo (DATA_SYNC).
 */
class ReciterDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reciterId = inputData.getString(KEY_RECITER_ID) ?: QuranReciter.ISLAM_SOBHI.id
        val surahNumber = inputData.getInt(KEY_SURAH_NUMBER, 1).coerceIn(1, 114)
        val totalAyahs = inputData.getInt(KEY_TOTAL_AYAHS, 1).coerceAtLeast(1)
        val reciter = QuranReciter.fromId(reciterId)
        val key = DownloadTaskKey(reciter.id, surahNumber)

        if (QuranAudioHelper.isSurahDownloaded(applicationContext, reciter, surahNumber, totalAyahs)) {
            ReciterDownloadManager.onWorkerSucceeded(key)
            return Result.success()
        }

        ReciterDownloadManager.onWorkerStarted(key)
        try {
            setForeground(createSurahForegroundInfo(applicationContext, id, reciter, surahNumber, 0))
        } catch (e: Exception) {
            Log.w(TAG, "Immediate foreground promotion skipped for surah $surahNumber: ${e.message}")
        }

        ReciterDownloadManager.refreshReciterMetadataIfNeeded(applicationContext)

        val ok = ReciterDownloadManager.executeSurahDownloadWork(
            context = applicationContext,
            reciter = reciter,
            key = key,
            isCancelledCheck = { isStopped }
        ) { pct ->
            setProgressAsync(
                Data.Builder()
                    .putString(KEY_RECITER_ID, reciter.id)
                    .putInt(KEY_SURAH_NUMBER, surahNumber)
                    .putFloat(KEY_PROGRESS_FRACTION, pct / 100f)
                    .build()
            )
            try {
                setForegroundAsync(createSurahForegroundInfo(applicationContext, id, reciter, surahNumber, pct))
            } catch (e: Exception) {
                Log.w(TAG, "Progress foreground update skipped: ${e.message}")
            }
        }

        return if (isStopped) {
            ReciterDownloadManager.onWorkerCancelled(applicationContext, reciter, key)
            Result.failure()
        } else if (ok) {
            ReciterDownloadManager.onWorkerSucceeded(key)
            Result.success()
        } else {
            ReciterDownloadManager.onWorkerFailed(key)
            if (runAttemptCount < 2 && PrayerTimesRepository.isNetworkAvailable(applicationContext)) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    companion object {
        private const val TAG = "ReciterDownloadWorker"
        const val KEY_RECITER_ID = "key_reciter_id"
        const val KEY_SURAH_NUMBER = "key_surah_number"
        const val KEY_TOTAL_AYAHS = "key_total_ayahs"
        const val KEY_PROGRESS_FRACTION = "key_progress_fraction"
    }
}

/**
 * Sequential batch CoroutineWorker downloading all missing Surahs for a single Reciter
 * without saturating WorkManager / JobScheduler with 114 simultaneous workers.
 */
class ReciterBatchDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reciterId = inputData.getString(ReciterDownloadWorker.KEY_RECITER_ID)
            ?: QuranReciter.ISLAM_SOBHI.id
        val reciter = QuranReciter.fromId(reciterId)

        val pendingSurahs = QuranRepository.curatedSurahs.filter { surah ->
            !QuranAudioHelper.isSurahDownloaded(applicationContext, reciter, surah.number, surah.versesCount)
        }
        if (pendingSurahs.isEmpty()) {
            ReciterDownloadManager.refreshReciterDownloadedCount(applicationContext, reciter)
            return Result.success()
        }

        try {
            setForeground(
                createSurahForegroundInfo(
                    applicationContext,
                    id,
                    reciter,
                    pendingSurahs.first().number,
                    0
                )
            )
        } catch (e: Exception) {
            Log.w(TAG, "Batch foreground promotion skipped: ${e.message}")
        }

        ReciterDownloadManager.refreshReciterMetadataIfNeeded(applicationContext)

        var anyFailed = false
        for (surah in pendingSurahs) {
            val key = DownloadTaskKey(reciter.id, surah.number)
            if (isStopped || !ReciterDownloadManager.isTaskStillQueuedOrActive(key)) {
                if (isStopped) {
                    ReciterDownloadManager.onWorkerCancelled(applicationContext, reciter, key)
                }
                continue
            }

            if (QuranAudioHelper.isSurahDownloaded(applicationContext, reciter, surah.number, surah.versesCount)) {
                ReciterDownloadManager.onWorkerSucceeded(key)
                continue
            }

            ReciterDownloadManager.onWorkerStarted(key)
            val ok = ReciterDownloadManager.executeSurahDownloadWork(
                context = applicationContext,
                reciter = reciter,
                key = key,
                isCancelledCheck = { isStopped }
            ) { pct ->
                try {
                    setForegroundAsync(
                        createSurahForegroundInfo(
                            applicationContext,
                            id,
                            reciter,
                            surah.number,
                            pct
                        )
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Batch progress foreground update skipped: ${e.message}")
                }
            }

            if (isStopped) {
                ReciterDownloadManager.onWorkerCancelled(applicationContext, reciter, key)
                break
            } else if (ok) {
                ReciterDownloadManager.onWorkerSucceeded(key)
            } else {
                ReciterDownloadManager.onWorkerFailed(key)
                anyFailed = true
            }
        }

        ReciterDownloadManager.refreshReciterDownloadedCount(applicationContext, reciter)

        return when {
            isStopped -> Result.failure()
            anyFailed && runAttemptCount < 1 && PrayerTimesRepository.isNetworkAvailable(applicationContext) -> Result.retry()
            anyFailed -> Result.failure()
            else -> Result.success()
        }
    }

    companion object {
        private const val TAG = "ReciterBatchWorker"
    }
}

private fun createSurahForegroundInfo(
    context: Context,
    workId: java.util.UUID,
    reciter: QuranReciter,
    surahNumber: Int,
    progressPct: Int
): ForegroundInfo {
    ReciterDownloadManager.ensureDownloadNotificationChannel(context)
    val lang = AppState.getSavedLanguage(context)
    val surahMeta = QuranRepository.curatedSurahs.getOrNull(surahNumber - 1)
    val surahLabel = when (lang) {
        AppLanguage.ARABIC -> surahMeta?.let { "سورة ${it.arabicName}" } ?: "سورة $surahNumber"
        AppLanguage.ENGLISH -> surahMeta?.englishName ?: "Surah $surahNumber"
        AppLanguage.FRENCH -> surahMeta?.frenchName ?: "Sourate $surahNumber"
    }
    val title = "${reciter.nameKey.resolve(lang)} • $surahLabel"
    val body = if (progressPct > 0) {
        "${StringKey.QURAN_DOWNLOADING_SURAH.resolve(lang)} $progressPct%"
    } else {
        StringKey.RECITER_QUEUED_LABEL.resolve(lang)
    }

    val cancelIntent = try {
        WorkManager.getInstance(context).createCancelPendingIntent(workId)
    } catch (_: Exception) {
        null
    }

    val builder = NotificationCompat.Builder(
        context,
        ReciterDownloadManager.DOWNLOAD_CHANNEL_ID
    )
        .setSmallIcon(R.drawable.ic_stat_noor)
        .setContentTitle(title)
        .setContentText(body)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setProgress(100, progressPct.coerceIn(0, 100), progressPct <= 0)
        .setPriority(NotificationCompat.PRIORITY_LOW)

    if (cancelIntent != null) {
        builder.addAction(
            android.R.drawable.ic_delete,
            StringKey.RECITER_STOP_CANCEL_BTN.resolve(lang),
            cancelIntent
        )
    }

    val notification = builder.build()
    val notifId = ReciterDownloadManager.DOWNLOAD_NOTIFICATION_BASE_ID + surahNumber
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ForegroundInfo(notifId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    } else {
        ForegroundInfo(notifId, notification)
    }
}
