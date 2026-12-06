package com.example.widgets

import android.content.Context
import com.example.notifications.PrayerNotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single debounced coordinator for synchronizing prayer alarm scheduling and refreshing
 * home-screen app widgets on background threads without overlapping updates or resume IPC bursts.
 */
object WidgetRefreshCoordinator {

    private const val DEBOUNCE_MS = 1500L
    private const val SYNC_DEBOUNCE_MS = 300L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()
    private val jobLock = Any()

    private var pendingJob: Job? = null
    private var pendingSyncJob: Job? = null

    fun requestRefresh(context: Context, reason: String) {
        val appCtx = context.applicationContext
        synchronized(jobLock) {
            pendingJob?.cancel()
            pendingJob = scope.launch {
                delay(DEBOUNCE_MS)
                refreshMutex.withLock {
                    runCatching {
                        PrayerWidgetUpdater.updateAllWidgets(appCtx)
                    }
                }
            }
        }
    }

    fun requestPrayerAndWidgetSync(
        context: Context,
        reschedulePrayers: Boolean,
        reason: String
    ) {
        val appCtx = context.applicationContext
        synchronized(jobLock) {
            pendingJob?.cancel()
            pendingJob = null
            pendingSyncJob?.cancel()
            pendingSyncJob = scope.launch {
                delay(SYNC_DEBOUNCE_MS)
                refreshMutex.withLock {
                    runCatching {
                        if (reschedulePrayers) {
                            PrayerNotificationScheduler.rescheduleAllPrayers(appCtx)
                        } else {
                            PrayerNotificationScheduler.cancelAllPrayers(appCtx)
                        }
                    }
                    runCatching {
                        PrayerWidgetUpdater.updateAllWidgets(appCtx)
                    }
                }
            }
        }
    }

    fun requestImmediate(context: Context) {
        val appCtx = context.applicationContext
        synchronized(jobLock) {
            pendingJob?.cancel()
            pendingJob = null
        }
        runCatching {
            PrayerWidgetUpdater.updateAllWidgets(appCtx)
        }
    }
}
