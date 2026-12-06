package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.data.prayer.HijriCalendarConverter
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.state.SavedPrayerConfig
import java.util.Calendar

data class SunnahReminderTrigger(
    val kind: String,
    val requestCode: Int,
    val triggerAtMillis: Long,
    val isWhiteDays: Boolean = false
)

object DailySunnahReminderManager {
    const val CHANNEL_ID = "daily_sunnah_azkar_fasting"
    const val REQUEST_CODE_AZKAR_MORNING = 7701
    const val REQUEST_CODE_AZKAR_EVENING = 7702
    const val REQUEST_CODE_FASTING_SUNNAH = 7703
    const val REQUEST_CODE_AZKAR_SLEEP = 7704

    const val KIND_AZKAR_MORNING = "azkar_morning"
    const val KIND_AZKAR_EVENING = "azkar_evening"
    const val KIND_FASTING_SUNNAH = "fasting_sunnah"
    const val KIND_AZKAR_SLEEP = "azkar_sleep"
    const val EXTRA_IS_WHITE_DAYS = "extra_is_white_days"
    private const val FIRED_PREFS_NAME = "noor_sunnah_fired_prefs"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val lang = AppState.getSavedLanguage(context)
            val channel = NotificationChannel(
                CHANNEL_ID,
                StringKey.AZKAR_REMINDERS_SETTING_TITLE.resolve(lang),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = StringKey.AZKAR_REMINDERS_SETTING_DESC.resolve(lang)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun computeUpcomingTriggers(
        context: Context,
        config: SavedPrayerConfig = AppState.getSavedPrayerConfig(context),
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<SunnahReminderTrigger> {
        val result = mutableListOf<SunnahReminderTrigger>()
        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        val nowMs = alignedNow.timeInMillis
        val effectiveCity = AlarmSchedulingCompat.effectiveCityName(config)

        if (config.azkarRemindersEnabled) {
            val todayCal = alignedNow
            val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

            val todaySchedule = AlarmSchedulingCompat.loadScheduleForDay(context, config, todayCal, effectiveCity)
            val tomorrowSchedule = AlarmSchedulingCompat.loadScheduleForDay(context, config, tomorrowCal, effectiveCity)

            val todayDateKey = AlarmSchedulingCompat.formatDateKey(todayCal)
            val todayFajr = todaySchedule.prayers.firstOrNull { it.id == 1 }
            val tomorrowFajr = tomorrowSchedule.prayers.firstOrNull { it.id == 1 }
            val morningMs = listOfNotNull(
                todayFajr?.takeIf { !wasFiredToday(context, KIND_AZKAR_MORNING, todayDateKey) }
                    ?.let { prayerTriggerMs(todayCal, it.hour24, it.minute) + 35L * 60_000L },
                tomorrowFajr?.let { prayerTriggerMs(tomorrowCal, it.hour24, it.minute) + 35L * 60_000L }
            ).firstOrNull { it > nowMs }
            if (morningMs != null) {
                result.add(SunnahReminderTrigger(KIND_AZKAR_MORNING, REQUEST_CODE_AZKAR_MORNING, morningMs))
            }

            val todayAsr = todaySchedule.prayers.firstOrNull { it.id == 4 }
            val tomorrowAsr = tomorrowSchedule.prayers.firstOrNull { it.id == 4 }
            val eveningMs = listOfNotNull(
                todayAsr?.takeIf { !wasFiredToday(context, KIND_AZKAR_EVENING, todayDateKey) }
                    ?.let { prayerTriggerMs(todayCal, it.hour24, it.minute) + 20L * 60_000L },
                tomorrowAsr?.let { prayerTriggerMs(tomorrowCal, it.hour24, it.minute) + 20L * 60_000L }
            ).firstOrNull { it > nowMs }
            if (eveningMs != null) {
                result.add(SunnahReminderTrigger(KIND_AZKAR_EVENING, REQUEST_CODE_AZKAR_EVENING, eveningMs))
            }
        }

        if (config.sleepAzkarReminderEnabled) {
            val todayCal = alignedNow
            val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val todayKey = AlarmSchedulingCompat.formatDateKey(todayCal)
            val sleepMs = listOfNotNull(
                prayerTriggerMs(todayCal, 22, 30).takeIf { !wasFiredToday(context, KIND_AZKAR_SLEEP, todayKey) },
                prayerTriggerMs(tomorrowCal, 22, 30)
            ).firstOrNull { it > nowMs }
            if (sleepMs != null) {
                result.add(SunnahReminderTrigger(KIND_AZKAR_SLEEP, REQUEST_CODE_AZKAR_SLEEP, sleepMs))
            }
        }

        if (config.fastingRemindersEnabled) {
            val probe = (alignedNow.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 20)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            for (dayOffset in 0..32) {
                val reminderNight = (probe.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
                if (reminderNight.timeInMillis <= nowMs) continue
                if (dayOffset == 0 && wasFiredToday(
                        context, KIND_FASTING_SUNNAH, AlarmSchedulingCompat.formatDateKey(reminderNight)
                    )
                ) {
                    continue
                }

                val tomorrowFastingDay = (reminderNight.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val dayOfWeek = tomorrowFastingDay.get(Calendar.DAY_OF_WEEK)
                val hijriTomorrow = HijriCalendarConverter.gregorianToHijri(
                    calendar = tomorrowFastingDay,
                    dayOffset = config.hijriDayOffset
                )
                val isWhiteDay = hijriTomorrow.hijriDay in 13..15
                val isMonOrThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
                if (isWhiteDay || isMonOrThu) {
                    result.add(
                        SunnahReminderTrigger(
                            kind = KIND_FASTING_SUNNAH,
                            requestCode = REQUEST_CODE_FASTING_SUNNAH,
                            triggerAtMillis = reminderNight.timeInMillis,
                            isWhiteDays = isWhiteDay
                        )
                    )
                    break
                }
            }
        }

        return result
    }

    @Synchronized
    fun rescheduleAll(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ) {
        cancelAll(context)
        val config = AppState.getSavedPrayerConfig(context)
        if (!config.azkarRemindersEnabled &&
            !config.sleepAzkarReminderEnabled &&
            !config.fastingRemindersEnabled
        ) return

        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggers = computeUpcomingTriggers(context, config, nowCalendar)

        for (trigger in triggers) {
            val pendingIntent = createPendingIntent(context, trigger.kind, trigger.requestCode, trigger.isWhiteDays)
            AlarmSchedulingCompat.scheduleExactOrInexact(
                context = context,
                alarmManager = alarmManager,
                triggerAtMillis = trigger.triggerAtMillis,
                pendingIntent = pendingIntent
            )
        }
    }

    fun cancelAll(context: Context) {
        val appCtx = context.applicationContext
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            val codes = listOf(
                REQUEST_CODE_AZKAR_MORNING,
                REQUEST_CODE_AZKAR_EVENING,
                REQUEST_CODE_FASTING_SUNNAH,
                REQUEST_CODE_AZKAR_SLEEP
            )
            for (code in codes) {
                AlarmSchedulingCompat.cancelBroadcastIfExists(
                    appCtx, alarmManager, code, PrayerAlarmReceiver::class.java
                )
            }
        } catch (_: Exception) {
        }
    }

    @Synchronized
    fun tryDeliverSunnahReminder(
        context: Context,
        kind: String,
        isWhiteDays: Boolean = false,
        nowCalendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val config = AppState.getSavedPrayerConfig(context)
        val enabled = when (kind) {
            KIND_AZKAR_MORNING, KIND_AZKAR_EVENING -> config.azkarRemindersEnabled
            KIND_AZKAR_SLEEP -> config.sleepAzkarReminderEnabled
            KIND_FASTING_SUNNAH -> config.fastingRemindersEnabled
            else -> false
        }
        if (!enabled) return false
        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        val dateKey = AlarmSchedulingCompat.formatDateKey(alignedNow)
        if (wasFiredToday(context, kind, dateKey)) return false
        if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return false
        markFiredToday(context, kind, dateKey)
        showSunnahNotification(context, kind, isWhiteDays = isWhiteDays)
        return true
    }

    fun wasFiredToday(context: Context, kind: String, dateKey: String): Boolean {
        return context.applicationContext
            .getSharedPreferences(FIRED_PREFS_NAME, Context.MODE_PRIVATE)
            .getString("fired_$kind", null) == dateKey
    }

    fun markFiredToday(context: Context, kind: String, dateKey: String) {
        context.applicationContext
            .getSharedPreferences(FIRED_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("fired_$kind", dateKey)
            .apply()
    }

    fun showSunnahNotification(
        context: Context,
        kind: String,
        isWhiteDays: Boolean = false
    ) {
        if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return
        ensureChannel(context)
        val lang = AppState.getSavedLanguage(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val (notifId, title, body, targetScreen) = when (kind) {
            KIND_AZKAR_MORNING -> Quad(
                REQUEST_CODE_AZKAR_MORNING,
                StringKey.AZKAR_REMINDER_MORNING_TITLE.resolve(lang),
                StringKey.AZKAR_REMINDER_MORNING_BODY.resolve(lang),
                AppScreen.AZKAR
            )
            KIND_AZKAR_EVENING -> Quad(
                REQUEST_CODE_AZKAR_EVENING,
                StringKey.AZKAR_REMINDER_EVENING_TITLE.resolve(lang),
                StringKey.AZKAR_REMINDER_EVENING_BODY.resolve(lang),
                AppScreen.AZKAR
            )
            KIND_AZKAR_SLEEP -> Quad(
                REQUEST_CODE_AZKAR_SLEEP,
                StringKey.AZKAR_REMINDER_SLEEP_TITLE.resolve(lang),
                StringKey.AZKAR_REMINDER_SLEEP_BODY.resolve(lang),
                AppScreen.AZKAR
            )
            else -> Quad(
                REQUEST_CODE_FASTING_SUNNAH,
                if (isWhiteDays) {
                    StringKey.FASTING_REMINDER_WHITE_DAYS_TITLE.resolve(lang)
                } else {
                    StringKey.FASTING_REMINDER_MONDAY_THURSDAY_TITLE.resolve(lang)
                },
                StringKey.FASTING_REMINDER_BODY.resolve(lang),
                AppScreen.PRAYER_TIMES
            )
        }

        val tapPendingIntent = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = context,
            requestCode = notifId,
            targetScreen = targetScreen
        )

        val notification = NotificationCompat.Builder(context.applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        try {
            manager.notify(notifId, notification)
        } catch (_: SecurityException) {
        }
    }

    private fun createPendingIntent(
        context: Context,
        kind: String,
        requestCode: Int,
        isWhiteDays: Boolean
    ): PendingIntent {
        val intent = Intent(context.applicationContext, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, kind)
            putExtra(EXTRA_IS_WHITE_DAYS, isWhiteDays)
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun prayerTriggerMs(dayCal: Calendar, hour24: Int, minute: Int): Long {
        return (dayCal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
