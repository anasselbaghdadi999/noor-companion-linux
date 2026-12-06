package com.example.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.compose.runtime.Immutable
import com.example.localization.AppLanguage
import java.util.Calendar

@Immutable
data class WidgetPrayerSlot(
    val id: Int,
    val label: String,
    val time24: String,
    val isNext: Boolean
)

@Immutable
data class PrayerWidgetSnapshot(
    val cityDisplay: String,
    val hijriDay: String,
    val hijriMonth: String,
    val hijriYear: String,
    val hijriShortDate: String,
    val hijriFullDate: String,
    val nextPrayerId: Int,
    val nextPrayerName: String,
    val nextPrayerTime24: String,
    val remainingMillis: Long,
    val formattedRemainingHm: String,
    val progressFraction: Float,
    val progressPercent: Int,
    val nextPrayerTriggerAtMillis: Long,
    val prayerWindowMillis: Long,
    val countdownPrefix: String,
    val orderedFivePrayers: List<WidgetPrayerSlot>,
    val isPostAdhanGrace: Boolean = false,
    val elapsedSinceAdhanMillis: Long = 0L,
    val postAdhanShortLabel: String = "",
    val language: AppLanguage = AppLanguage.ARABIC,
    val gregorianDate: String = ""
)

object PrayerWidgetUpdater {

    internal const val ROLLOVER_REQUEST_CODE = 8410
    internal const val PROGRESS_TICK_REQUEST_CODE = 8412
    internal const val POST_ADHAN_TICK_INTERVAL_MS = 60_000L
    internal const val MIN_NORMAL_PROGRESS_TICK_INTERVAL_MS = 2 * 60_000L
    internal const val MAX_NORMAL_PROGRESS_TICK_INTERVAL_MS = 4 * 60_000L

    fun computeSnapshot(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ): PrayerWidgetSnapshot = PrayerWidgetSnapshotCalculator.computeSnapshot(context, nowCalendar)

    fun createCircularWidgetBitmap(
        progressFraction: Float,
        sizePx: Int = 260,
        isPostAdhanGrace: Boolean = false
    ): Bitmap = PrayerWidgetRemoteViewsFactory.createCircularWidgetBitmap(
        progressFraction = progressFraction,
        sizePx = sizePx,
        isPostAdhanGrace = isPostAdhanGrace
    )

    fun buildCircularRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        circularBitmap: Bitmap = createCircularWidgetBitmap(
            progressFraction = snapshot.progressFraction,
            isPostAdhanGrace = snapshot.isPostAdhanGrace
        ),
        options: Bundle? = null
    ): RemoteViews = PrayerWidgetRemoteViewsFactory.buildCircularRemoteViews(
        context = context,
        snapshot = snapshot,
        circularBitmap = circularBitmap,
        options = options
    )

    fun buildCountdownPillRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        elapsedRealtimeNow: Long = SystemClock.elapsedRealtime(),
        options: Bundle? = null
    ): RemoteViews = PrayerWidgetRemoteViewsFactory.buildCountdownPillRemoteViews(
        context = context,
        snapshot = snapshot,
        elapsedRealtimeNow = elapsedRealtimeNow,
        options = options
    )

    fun buildStripRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        elapsedRealtimeNow: Long = SystemClock.elapsedRealtime(),
        options: Bundle? = null
    ): RemoteViews = PrayerWidgetRemoteViewsFactory.buildStripRemoteViews(
        context = context,
        snapshot = snapshot,
        elapsedRealtimeNow = elapsedRealtimeNow,
        options = options
    )

    fun buildFullRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        elapsedRealtimeNow: Long = SystemClock.elapsedRealtime(),
        options: Bundle? = null
    ): RemoteViews = PrayerWidgetRemoteViewsFactory.buildFullRemoteViews(
        context = context,
        snapshot = snapshot,
        elapsedRealtimeNow = elapsedRealtimeNow,
        options = options
    )

    fun updateAllWidgets(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ) {
        val appContext = context.applicationContext
        DailyVerseWidgetUpdater.updateAllWidgets(appContext, nowCalendar)
        val manager = AppWidgetManager.getInstance(appContext) ?: return

        val circularIds = manager.getAppWidgetIds(ComponentName(appContext, NoorCircularWidgetProvider::class.java))
        val pillIds = manager.getAppWidgetIds(ComponentName(appContext, NoorCountdownPillWidgetProvider::class.java))
        val stripIds = manager.getAppWidgetIds(ComponentName(appContext, NoorPrayersStripWidgetProvider::class.java))
        val fullIds = manager.getAppWidgetIds(ComponentName(appContext, NoorFullPrayerWidgetProvider::class.java))

        if (circularIds.isEmpty() && pillIds.isEmpty() && stripIds.isEmpty() && fullIds.isEmpty()) {
            cancelRolloverAlarm(appContext)
            return
        }

        val snapshot = computeSnapshot(appContext, nowCalendar)
        val elapsedNow = SystemClock.elapsedRealtime()

        if (circularIds.isNotEmpty()) {
            circularIds.forEach { id ->
                try {
                    val opts = manager.getAppWidgetOptions(id)
                    val bitmapSize = PrayerWidgetRemoteViewsFactory.computeCircularBitmapSize(opts)
                    val bitmap = try {
                        createCircularWidgetBitmap(
                            progressFraction = snapshot.progressFraction,
                            sizePx = bitmapSize,
                            isPostAdhanGrace = snapshot.isPostAdhanGrace
                        )
                    } catch (_: OutOfMemoryError) {
                        createCircularWidgetBitmap(
                            progressFraction = snapshot.progressFraction,
                            sizePx = 160,
                            isPostAdhanGrace = snapshot.isPostAdhanGrace
                        )
                    }
                    manager.updateAppWidget(id, buildCircularRemoteViews(appContext, snapshot, bitmap, opts))
                } catch (_: Exception) {
                }
            }
        }
        if (pillIds.isNotEmpty()) {
            pillIds.forEach { id ->
                try {
                    val opts = manager.getAppWidgetOptions(id)
                    manager.updateAppWidget(id, buildCountdownPillRemoteViews(appContext, snapshot, elapsedNow, opts))
                } catch (_: Exception) {
                }
            }
        }
        if (stripIds.isNotEmpty()) {
            stripIds.forEach { id ->
                try {
                    val opts = manager.getAppWidgetOptions(id)
                    manager.updateAppWidget(id, buildStripRemoteViews(appContext, snapshot, elapsedNow, opts))
                } catch (_: Exception) {
                }
            }
        }
        if (fullIds.isNotEmpty()) {
            fullIds.forEach { id ->
                try {
                    val opts = manager.getAppWidgetOptions(id)
                    manager.updateAppWidget(id, buildFullRemoteViews(appContext, snapshot, elapsedNow, opts))
                } catch (_: Exception) {
                }
            }
        }

        scheduleWidgetRefreshAlarms(appContext, snapshot, nowCalendar.timeInMillis)
    }

    fun hasAnyActiveWidgets(context: Context): Boolean {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return false
        return manager.getAppWidgetIds(ComponentName(appContext, NoorCircularWidgetProvider::class.java)).isNotEmpty() ||
            manager.getAppWidgetIds(ComponentName(appContext, NoorCountdownPillWidgetProvider::class.java)).isNotEmpty() ||
            manager.getAppWidgetIds(ComponentName(appContext, NoorPrayersStripWidgetProvider::class.java)).isNotEmpty() ||
            manager.getAppWidgetIds(ComponentName(appContext, NoorFullPrayerWidgetProvider::class.java)).isNotEmpty()
    }

    internal fun scheduleWidgetRefreshAlarms(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        nowMillis: Long = System.currentTimeMillis()
    ) = PrayerWidgetAlarmScheduler.scheduleWidgetRefreshAlarms(context, snapshot, nowMillis)

    internal fun scheduleRolloverAlarm(context: Context, triggerAtMillis: Long) =
        PrayerWidgetAlarmScheduler.scheduleRolloverAlarm(context, triggerAtMillis)

    internal fun cancelRolloverAlarm(context: Context) =
        PrayerWidgetAlarmScheduler.cancelRolloverAlarm(context)
}
