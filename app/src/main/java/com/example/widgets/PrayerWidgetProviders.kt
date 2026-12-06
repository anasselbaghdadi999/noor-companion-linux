package com.example.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar

private object PrayerWidgetReceiverExecutor {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun run(
        receiver: BroadcastReceiver,
        context: Context,
        block: (Context) -> Unit
    ) {
        val appContext = context.applicationContext
        val pendingResult = receiver.goAsync()
        if (pendingResult == null) {
            try {
                block(appContext)
            } catch (_: Exception) {
            }
        } else {
            scope.launch {
                try {
                    block(appContext)
                } catch (_: Exception) {
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

class NoorCircularWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateCircularWidgets(context, appWidgetManager, appWidgetIds, overrideOptions = null)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        updateCircularWidgets(context, appWidgetManager, intArrayOf(appWidgetId), overrideOptions = newOptions)
    }

    private fun updateCircularWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        overrideOptions: Bundle?
    ) {
        if (appWidgetIds.isEmpty()) return
        val idsCopy = appWidgetIds.copyOf()
        val optsCopy = overrideOptions?.let { Bundle(it) }
        PrayerWidgetReceiverExecutor.run(this, context) { appCtx ->
            val now = Calendar.getInstance()
            val snapshot = PrayerWidgetUpdater.computeSnapshot(appCtx, now)
            val bitmap = try {
                PrayerWidgetUpdater.createCircularWidgetBitmap(
                    progressFraction = snapshot.progressFraction,
                    isPostAdhanGrace = snapshot.isPostAdhanGrace
                )
            } catch (_: OutOfMemoryError) {
                PrayerWidgetUpdater.createCircularWidgetBitmap(
                    progressFraction = snapshot.progressFraction,
                    sizePx = 192,
                    isPostAdhanGrace = snapshot.isPostAdhanGrace
                )
            }
            idsCopy.forEach { id ->
                try {
                    val opts = optsCopy ?: appWidgetManager.getAppWidgetOptions(id)
                    val views = PrayerWidgetUpdater.buildCircularRemoteViews(appCtx, snapshot, bitmap, opts)
                    appWidgetManager.updateAppWidget(id, views)
                } catch (_: Exception) {
                }
            }
            PrayerWidgetUpdater.scheduleWidgetRefreshAlarms(appCtx, snapshot, now.timeInMillis)
        }
    }

    override fun onDisabled(context: Context) {
        if (!PrayerWidgetUpdater.hasAnyActiveWidgets(context)) {
            PrayerWidgetUpdater.cancelRolloverAlarm(context)
        }
    }
}

class NoorCountdownPillWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updatePillWidgets(context, appWidgetManager, appWidgetIds, overrideOptions = null)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        updatePillWidgets(context, appWidgetManager, intArrayOf(appWidgetId), overrideOptions = newOptions)
    }

    private fun updatePillWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        overrideOptions: Bundle?
    ) {
        if (appWidgetIds.isEmpty()) return
        val idsCopy = appWidgetIds.copyOf()
        val optsCopy = overrideOptions?.let { Bundle(it) }
        PrayerWidgetReceiverExecutor.run(this, context) { appCtx ->
            val now = Calendar.getInstance()
            val snapshot = PrayerWidgetUpdater.computeSnapshot(appCtx, now)
            val elapsedNow = SystemClock.elapsedRealtime()
            idsCopy.forEach { id ->
                try {
                    val opts = optsCopy ?: appWidgetManager.getAppWidgetOptions(id)
                    val views = PrayerWidgetUpdater.buildCountdownPillRemoteViews(appCtx, snapshot, elapsedNow, opts)
                    appWidgetManager.updateAppWidget(id, views)
                } catch (_: Exception) {
                }
            }
            PrayerWidgetUpdater.scheduleWidgetRefreshAlarms(appCtx, snapshot, now.timeInMillis)
        }
    }

    override fun onDisabled(context: Context) {
        if (!PrayerWidgetUpdater.hasAnyActiveWidgets(context)) {
            PrayerWidgetUpdater.cancelRolloverAlarm(context)
        }
    }
}

class NoorPrayersStripWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateStripWidgets(context, appWidgetManager, appWidgetIds, overrideOptions = null)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        updateStripWidgets(context, appWidgetManager, intArrayOf(appWidgetId), overrideOptions = newOptions)
    }

    private fun updateStripWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        overrideOptions: Bundle?
    ) {
        if (appWidgetIds.isEmpty()) return
        val idsCopy = appWidgetIds.copyOf()
        val optsCopy = overrideOptions?.let { Bundle(it) }
        PrayerWidgetReceiverExecutor.run(this, context) { appCtx ->
            val now = Calendar.getInstance()
            val snapshot = PrayerWidgetUpdater.computeSnapshot(appCtx, now)
            val elapsedNow = SystemClock.elapsedRealtime()
            idsCopy.forEach { id ->
                try {
                    val opts = optsCopy ?: appWidgetManager.getAppWidgetOptions(id)
                    val views = PrayerWidgetUpdater.buildStripRemoteViews(appCtx, snapshot, elapsedNow, opts)
                    appWidgetManager.updateAppWidget(id, views)
                } catch (_: Exception) {
                }
            }
            PrayerWidgetUpdater.scheduleWidgetRefreshAlarms(appCtx, snapshot, now.timeInMillis)
        }
    }

    override fun onDisabled(context: Context) {
        if (!PrayerWidgetUpdater.hasAnyActiveWidgets(context)) {
            PrayerWidgetUpdater.cancelRolloverAlarm(context)
        }
    }
}

class NoorFullPrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateFullWidgets(context, appWidgetManager, appWidgetIds, overrideOptions = null)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        updateFullWidgets(context, appWidgetManager, intArrayOf(appWidgetId), overrideOptions = newOptions)
    }

    private fun updateFullWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        overrideOptions: Bundle?
    ) {
        if (appWidgetIds.isEmpty()) return
        val idsCopy = appWidgetIds.copyOf()
        val optsCopy = overrideOptions?.let { Bundle(it) }
        PrayerWidgetReceiverExecutor.run(this, context) { appCtx ->
            val now = Calendar.getInstance()
            val snapshot = PrayerWidgetUpdater.computeSnapshot(appCtx, now)
            val elapsedNow = SystemClock.elapsedRealtime()
            idsCopy.forEach { id ->
                try {
                    val opts = optsCopy ?: appWidgetManager.getAppWidgetOptions(id)
                    val views = PrayerWidgetUpdater.buildFullRemoteViews(appCtx, snapshot, elapsedNow, opts)
                    appWidgetManager.updateAppWidget(id, views)
                } catch (_: Exception) {
                }
            }
            PrayerWidgetUpdater.scheduleWidgetRefreshAlarms(appCtx, snapshot, now.timeInMillis)
        }
    }

    override fun onDisabled(context: Context) {
        if (!PrayerWidgetUpdater.hasAnyActiveWidgets(context)) {
            PrayerWidgetUpdater.cancelRolloverAlarm(context)
        }
    }
}

class PrayerWidgetRolloverReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerWidgetReceiverExecutor.run(this, context) { appCtx ->
            PrayerWidgetUpdater.updateAllWidgets(appCtx)
        }
    }
}
