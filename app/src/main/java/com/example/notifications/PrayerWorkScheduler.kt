package com.example.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OutOfQuotaPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.prayer.PrayerTimesRepository
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahStatus
import com.example.data.quran.ReciterDownloadManager
import com.example.state.AppState
import com.example.widgets.WidgetRefreshCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Background reconciliation worker that safeguards Prayer, Friday Sunnah, and Khatmah alarms
 * plus home-screen widgets against aggressive OEM battery killers (Samsung, Xiaomi, Huawei, etc.)
 * and midnight rollovers.
 */
class PrayerAlarmWatchdogWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val ctx = applicationContext
            val config = AppState.getSavedPrayerConfig(ctx)
            if (config.notificationsEnabled && config.enabledPrayerIds.isNotEmpty()) {
                PrayerAlertNotifier.ensureChannel(ctx)
                PrayerAlertNotifier.ensurePrePrayerChannel(ctx)
                PrayerNotificationScheduler.checkAndTriggerDuePrayersInForeground(ctx)
                PrayerNotificationScheduler.rescheduleAllPrayers(ctx)
            } else {
                PrayerNotificationScheduler.cancelAllPrayers(ctx)
            }

            if (AppState.isFridayRemindersEnabled(ctx)) {
                FridayReminderNotifier.ensureChannel(ctx)
                FridayReminderScheduler.scheduleFridayReminders(ctx)
            } else {
                FridayReminderScheduler.cancelFridayReminders(ctx)
            }

            KhatmahManager.ensureChannel(ctx)
            val khatmahPlan = KhatmahManager.loadPlan(ctx)
            if (khatmahPlan.status == KhatmahStatus.ACTIVE && khatmahPlan.reminderEnabled) {
                KhatmahManager.scheduleDailyReminder(ctx, khatmahPlan)
            } else {
                KhatmahManager.cancelDailyReminder(ctx)
            }

            DailySunnahReminderManager.rescheduleAll(ctx)

            try {
                PrayerTimesRepository.prefetchWeekSchedule(
                    context = ctx,
                    latitude = config.latitude,
                    longitude = config.longitude,
                    methodId = config.methodId,
                    asrHanafi = config.asrHanafi,
                    timeZoneId = config.timeZoneId,
                    highLatitudeRule = config.highLatitudeRule
                )
            } catch (_: Exception) {
                // Offline-first: ignore 7-day prayer prefetch failure in watchdog
            }

            try {
                ReciterDownloadManager.refreshReciterMetadataIfNeeded(ctx)
            } catch (_: Exception) {
                // Offline-first: ignore metadata refresh failure in watchdog
            }

            try {
                WidgetRefreshCoordinator.requestImmediate(ctx)
            } catch (_: Exception) {
                // Prevent widget IPC failures from failing alarm watchdog
            }

            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    companion object {
        private const val MAX_RETRY_ATTEMPTS = 3
    }
}

object PrayerWorkScheduler {
    const val WATCHDOG_WORK_NAME = "noor_prayer_alarm_watchdog"
    const val IMMEDIATE_RECONCILE_WORK_NAME = "noor_prayer_alarm_reconcile_now"

    fun schedulePeriodicWatchdog(context: Context) {
        val appContext = context.applicationContext
        val workManager = try {
            WorkManager.getInstance(appContext)
        } catch (_: IllegalStateException) {
            return
        }

        val periodicRequest = PeriodicWorkRequestBuilder<PrayerAlarmWatchdogWorker>(
            repeatInterval = 6,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
            flexTimeInterval = 1,
            flexTimeIntervalUnit = TimeUnit.HOURS
        )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .addTag(WATCHDOG_WORK_NAME)
            .build()

        try {
            workManager.enqueueUniquePeriodicWork(
                WATCHDOG_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        } catch (_: Exception) {
        }
    }

    fun enqueueImmediateReconciliation(context: Context) {
        val appContext = context.applicationContext
        val workManager = try {
            WorkManager.getInstance(appContext)
        } catch (_: IllegalStateException) {
            return
        }

        val immediateRequest = OneTimeWorkRequestBuilder<PrayerAlarmWatchdogWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .addTag(IMMEDIATE_RECONCILE_WORK_NAME)
            .build()

        try {
            workManager.enqueueUniqueWork(
                IMMEDIATE_RECONCILE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                immediateRequest
            )
        } catch (_: Exception) {
        }
    }
}
