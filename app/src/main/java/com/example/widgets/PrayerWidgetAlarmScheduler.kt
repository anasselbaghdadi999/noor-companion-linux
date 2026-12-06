package com.example.widgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.prayer.PrayerTimesCalculator
import com.example.notifications.PrayerNotificationScheduler

internal object PrayerWidgetAlarmScheduler {

    fun scheduleWidgetRefreshAlarms(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val appContext = context.applicationContext
        val rolloverAtMillis = snapshot.nextPrayerTriggerAtMillis + 500L
        scheduleRolloverAlarm(appContext, rolloverAtMillis)

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nextTickAtMillis: Long
        val tickAlarmType: Int
        if (snapshot.isPostAdhanGrace) {
            val nextBoundaryElapsed =
                ((snapshot.elapsedSinceAdhanMillis / PrayerWidgetUpdater.POST_ADHAN_TICK_INTERVAL_MS) + 1L) *
                    PrayerWidgetUpdater.POST_ADHAN_TICK_INTERVAL_MS
            val candidateTick = if (
                nextBoundaryElapsed >= PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS &&
                rolloverAtMillis - nowMillis > 35_000L
            ) {
                rolloverAtMillis - 30_000L
            } else {
                val delayMs = (nextBoundaryElapsed - snapshot.elapsedSinceAdhanMillis)
                    .coerceIn(10_000L, PrayerWidgetUpdater.POST_ADHAN_TICK_INTERVAL_MS)
                nowMillis + delayMs
            }
            nextTickAtMillis = candidateTick
            tickAlarmType = AlarmManager.RTC_WAKEUP
        } else {
            val stepMs = (snapshot.prayerWindowMillis / 50L).coerceIn(
                PrayerWidgetUpdater.MIN_NORMAL_PROGRESS_TICK_INTERVAL_MS,
                PrayerWidgetUpdater.MAX_NORMAL_PROGRESS_TICK_INTERVAL_MS
            )
            nextTickAtMillis = nowMillis + stepMs
            tickAlarmType = AlarmManager.RTC
        }

        if (nextTickAtMillis < rolloverAtMillis - 15_000L) {
            scheduleWidgetAlarm(
                appContext = appContext,
                alarmManager = alarmManager,
                requestCode = PrayerWidgetUpdater.PROGRESS_TICK_REQUEST_CODE,
                alarmType = tickAlarmType,
                triggerAtMillis = nextTickAtMillis,
                preferExact = true,
                allowWhileIdleFallback = snapshot.isPostAdhanGrace
            )
        } else {
            cancelPendingIntentByRequestCode(
                appContext,
                alarmManager,
                PrayerWidgetUpdater.PROGRESS_TICK_REQUEST_CODE
            )
        }
    }

    fun scheduleRolloverAlarm(context: Context, triggerAtMillis: Long) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        scheduleWidgetAlarm(
            appContext = appContext,
            alarmManager = alarmManager,
            requestCode = PrayerWidgetUpdater.ROLLOVER_REQUEST_CODE,
            alarmType = AlarmManager.RTC_WAKEUP,
            triggerAtMillis = triggerAtMillis,
            preferExact = true,
            allowWhileIdleFallback = true
        )
    }

    fun cancelRolloverAlarm(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        cancelPendingIntentByRequestCode(appContext, alarmManager, PrayerWidgetUpdater.ROLLOVER_REQUEST_CODE)
        cancelPendingIntentByRequestCode(appContext, alarmManager, PrayerWidgetUpdater.PROGRESS_TICK_REQUEST_CODE)
    }

    private fun scheduleWidgetAlarm(
        appContext: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        alarmType: Int,
        triggerAtMillis: Long,
        preferExact: Boolean,
        allowWhileIdleFallback: Boolean
    ) {
        val pi = createWidgetAlarmPendingIntent(appContext, requestCode)
        val canExact = preferExact && PrayerNotificationScheduler.canScheduleExactAlarms(appContext)
        try {
            if (canExact) {
                if (alarmType == AlarmManager.RTC_WAKEUP) {
                    alarmManager.setExactAndAllowWhileIdle(alarmType, triggerAtMillis, pi)
                } else {
                    alarmManager.setExact(alarmType, triggerAtMillis, pi)
                }
            } else if (allowWhileIdleFallback) {
                alarmManager.setAndAllowWhileIdle(alarmType, triggerAtMillis, pi)
            } else {
                alarmManager.setWindow(alarmType, triggerAtMillis, 30_000L, pi)
            }
        } catch (_: SecurityException) {
            if (allowWhileIdleFallback) {
                alarmManager.setAndAllowWhileIdle(alarmType, triggerAtMillis, pi)
            } else {
                alarmManager.setWindow(alarmType, triggerAtMillis, 30_000L, pi)
            }
        }
    }

    private fun cancelPendingIntentByRequestCode(
        appContext: Context,
        alarmManager: AlarmManager,
        requestCode: Int
    ) {
        val existing = PendingIntent.getBroadcast(
            appContext,
            requestCode,
            Intent(appContext, PrayerWidgetRolloverReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    private fun createWidgetAlarmPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context.applicationContext, PrayerWidgetRolloverReceiver::class.java)
        return PendingIntent.getBroadcast(
            context.applicationContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
