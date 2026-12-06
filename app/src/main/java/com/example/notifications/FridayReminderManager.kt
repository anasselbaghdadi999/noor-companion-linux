package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.di.AppIntentExtras
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import java.util.Calendar
import java.util.Locale

enum class FridaySunnahEvent(
    val notificationId: Int,
    val requestCode: Int,
    val titleKey: StringKey,
    val bodyKey: StringKey,
    val targetScreen: AppScreen,
    val surahToOpen: Int? = null
) {
    MORNING_KAHF(
        notificationId = 1801,
        requestCode = 9181,
        titleKey = StringKey.FRIDAY_EVENT_KAHF_TITLE,
        bodyKey = StringKey.FRIDAY_EVENT_KAHF_BODY,
        targetScreen = AppScreen.QURAN,
        surahToOpen = 18
    ),
    PRE_JUMUAH_PREP(
        notificationId = 1802,
        requestCode = 9182,
        titleKey = StringKey.FRIDAY_EVENT_PREP_TITLE,
        bodyKey = StringKey.FRIDAY_EVENT_PREP_BODY,
        targetScreen = AppScreen.DASHBOARD
    ),
    FRIDAY_SALAWAT(
        notificationId = 1803,
        requestCode = 9183,
        titleKey = StringKey.FRIDAY_EVENT_SALAWAT_TITLE,
        bodyKey = StringKey.FRIDAY_EVENT_SALAWAT_BODY,
        targetScreen = AppScreen.SEBHA
    ),
    LAST_HOUR_DUA(
        notificationId = 1804,
        requestCode = 9184,
        titleKey = StringKey.FRIDAY_EVENT_DUA_TITLE,
        bodyKey = StringKey.FRIDAY_EVENT_DUA_BODY,
        targetScreen = AppScreen.AZKAR
    )
}

data class FridayScheduledEvent(
    val event: FridaySunnahEvent,
    val triggerAtMillis: Long,
    val formattedTime24: String,
    val dateKey: String
)

object FridayReminderScheduler {
    const val CHANNEL_ID = "friday_sunnah_reminders"
    const val EXTRA_EVENT_NAME = "extra_friday_event_name"
    const val EXTRA_DATE_KEY = "extra_friday_date_key"
    const val EXTRA_TARGET_SCREEN = AppIntentExtras.EXTRA_TARGET_SCREEN
    const val EXTRA_OPEN_SURAH_NUMBER = AppIntentExtras.EXTRA_OPEN_SURAH_NUMBER
    const val SURAH_KAHF_NUMBER = 18

    private const val PREFS_NAME = "noor_friday_reminders_prefs"
    private const val KEY_FIRED_PREFIX = "friday_sunnah_fired_"

    fun isFriday(calendar: Calendar = Calendar.getInstance()): Boolean {
        return calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    }

    fun todayDateKey(calendar: Calendar = Calendar.getInstance()): String {
        return AlarmSchedulingCompat.formatDateKey(calendar)
    }

    fun hasPermission(context: Context): Boolean =
        AlarmSchedulingCompat.hasNotificationPermission(context)

    fun isEnabled(context: Context): Boolean {
        return AppState.isFridayRemindersEnabled(context)
    }

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun firedKey(dateKey: String, event: FridaySunnahEvent): String {
        return "${KEY_FIRED_PREFIX}${dateKey}_${event.name}"
    }

    internal fun wasEventFired(context: Context, dateKey: String, event: FridaySunnahEvent): Boolean {
        return prefs(context).getBoolean(firedKey(dateKey, event), false)
    }

    private fun markEventFired(context: Context, dateKey: String, event: FridaySunnahEvent) {
        val p = prefs(context)
        val editor = p.edit()
        p.all.keys
            .filter { it.startsWith(KEY_FIRED_PREFIX) && !it.startsWith("${KEY_FIRED_PREFIX}$dateKey") }
            .forEach { editor.remove(it) }
        editor.putBoolean(firedKey(dateKey, event), true).apply()
    }

    internal fun targetFridayCalendar(fromCalendar: Calendar): Calendar {
        val target = (fromCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val currentDay = fromCalendar.get(Calendar.DAY_OF_WEEK)
        val daysUntilFriday = (Calendar.FRIDAY - currentDay + 7) % 7
        target.add(Calendar.DAY_OF_YEAR, daysUntilFriday)
        return target
    }

    private fun nextWeekFridayCalendar(currentFriday: Calendar): Calendar {
        return (currentFriday.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 7)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun formatHHmm(millis: Long, timeZone: java.util.TimeZone): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }

    /**
     * Computes the 4 authentic Friday Sunnah events derived from the user's Friday prayer schedule:
     * 1. Morning Kahf (~30 min after Sunrise)
     * 2. Pre-Jumu'ah Preparation (~75 min before Dhuhr)
     * 3. Friday Salawat (~45 min after Dhuhr)
     * 4. Last Hour Dua (~60 min before Maghrib)
     */
    fun computeFridaySunnahSchedule(
        context: Context,
        calendar: Calendar = Calendar.getInstance()
    ): List<FridayScheduledEvent> {
        val config = AppState.getSavedPrayerConfig(context)
        val effectiveCity = AlarmSchedulingCompat.effectiveCityName(config)
        val baseCal = AlarmSchedulingCompat.alignedCalendar(config, calendar)
        val fridayCal = targetFridayCalendar(baseCal)
        val schedule = AlarmSchedulingCompat.loadScheduleForDay(context, config, fridayCal, effectiveCity)

        val sunrise = schedule.prayers.firstOrNull { it.id == 2 } ?: schedule.prayers[1]
        val dhuhr = schedule.prayers.firstOrNull { it.id == 3 } ?: schedule.prayers[2]
        val maghrib = schedule.prayers.firstOrNull { it.id == 5 } ?: schedule.prayers[4]

        val kahfMs = AlarmSchedulingCompat.prayerItemTriggerMillis(fridayCal, sunrise, zeroSeconds = true) + 30L * 60_000L
        val prepMs = AlarmSchedulingCompat.prayerItemTriggerMillis(fridayCal, dhuhr, zeroSeconds = true) - 75L * 60_000L
        val salawatMs = AlarmSchedulingCompat.prayerItemTriggerMillis(fridayCal, dhuhr, zeroSeconds = true) + 45L * 60_000L
        val duaMs = AlarmSchedulingCompat.prayerItemTriggerMillis(fridayCal, maghrib, zeroSeconds = true) - 60L * 60_000L

        val tz = fridayCal.timeZone
        val dateKey = todayDateKey(fridayCal)
        return listOf(
            FridayScheduledEvent(FridaySunnahEvent.MORNING_KAHF, kahfMs, formatHHmm(kahfMs, tz), dateKey),
            FridayScheduledEvent(FridaySunnahEvent.PRE_JUMUAH_PREP, prepMs, formatHHmm(prepMs, tz), dateKey),
            FridayScheduledEvent(FridaySunnahEvent.FRIDAY_SALAWAT, salawatMs, formatHHmm(salawatMs, tz), dateKey),
            FridayScheduledEvent(FridaySunnahEvent.LAST_HOUR_DUA, duaMs, formatHHmm(duaMs, tz), dateKey)
        ).sortedBy { it.triggerAtMillis }
    }

    @Synchronized
    fun getNextTriggerMillis(context: Context, calendar: Calendar = Calendar.getInstance()): Long? {
        if (!isEnabled(context)) return null
        val config = AppState.getSavedPrayerConfig(context)
        val aligned = AlarmSchedulingCompat.alignedCalendar(config, calendar)
        if (!isFriday(aligned)) return null
        val events = computeFridaySunnahSchedule(context, aligned)
        val nowMs = aligned.timeInMillis
        return events.firstOrNull {
            it.triggerAtMillis > nowMs && !wasEventFired(context, it.dateKey, it.event)
        }?.triggerAtMillis
    }

    /**
     * Schedules upcoming authentic Friday Sunnah events via AlarmManager.
     * If all events for this Friday have passed or fired, automatically schedules next Friday's 4 events.
     */
    @Synchronized
    fun scheduleFridayReminders(
        context: Context,
        calendar: Calendar = Calendar.getInstance()
    ) {
        cancelFridayReminders(context)
        if (!isEnabled(context)) return

        val config = AppState.getSavedPrayerConfig(context)
        val aligned = AlarmSchedulingCompat.alignedCalendar(config, calendar)
        FridayReminderNotifier.ensureChannel(context)
        val nowMs = aligned.timeInMillis

        val thisFridayEvents = computeFridaySunnahSchedule(context, aligned)
        val upcomingThisWeek = thisFridayEvents.filter {
            it.triggerAtMillis > nowMs && !wasEventFired(context, it.dateKey, it.event)
        }

        val toSchedule = if (upcomingThisWeek.isNotEmpty()) {
            upcomingThisWeek
        } else {
            val nextFriday = nextWeekFridayCalendar(targetFridayCalendar(aligned))
            computeFridaySunnahSchedule(context, nextFriday)
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (scheduled in toSchedule) {
            AlarmSchedulingCompat.scheduleExactOrInexact(
                context = context,
                alarmManager = alarmManager,
                triggerAtMillis = scheduled.triggerAtMillis,
                pendingIntent = createReceiverPendingIntent(context, scheduled.event, scheduled.dateKey)
            )
        }
    }

    @Synchronized
    fun handleFridayEventFired(
        context: Context,
        event: FridaySunnahEvent,
        dateKey: String? = null,
        calendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val config = AppState.getSavedPrayerConfig(context)
        val aligned = AlarmSchedulingCompat.alignedCalendar(config, calendar)
        if (!isEnabled(context) || !isFriday(aligned) || !hasPermission(context)) {
            return false
        }
        val resolvedDateKey = dateKey?.takeIf { it.isNotBlank() } ?: todayDateKey(aligned)
        if (wasEventFired(context, resolvedDateKey, event)) {
            return false
        }

        markEventFired(context, resolvedDateKey, event)
        FridayReminderNotifier.showSunnahNotification(context, event)

        val nextCal = (aligned.clone() as Calendar).apply { add(Calendar.MILLISECOND, 1000) }
        scheduleFridayReminders(context, nextCal)
        return true
    }

    fun cancelFridayReminders(context: Context) {
        val appCtx = context.applicationContext
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            for (event in FridaySunnahEvent.entries) {
                AlarmSchedulingCompat.cancelBroadcastIfExists(
                    appCtx, alarmManager, event.requestCode, FridayReminderReceiver::class.java
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun createReceiverPendingIntent(
        context: Context,
        event: FridaySunnahEvent,
        dateKey: String
    ): PendingIntent {
        val intent = Intent(context.applicationContext, FridayReminderReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_NAME, event.name)
            putExtra(EXTRA_DATE_KEY, dateKey)
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            event.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

object FridayReminderNotifier {
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val lang = AppState.getSavedLanguage(context)
            val channel = NotificationChannel(
                FridayReminderScheduler.CHANNEL_ID,
                StringKey.FRIDAY_CHANNEL_NAME.resolve(lang),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = StringKey.FRIDAY_REMINDERS_DESC.resolve(lang)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showSunnahNotification(context: Context, event: FridaySunnahEvent) {
        if (!FridayReminderScheduler.hasPermission(context)) return
        ensureChannel(context)
        val lang = AppState.getSavedLanguage(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val title = event.titleKey.resolve(lang)
        val body = event.bodyKey.resolve(lang)
        val tapPendingIntent = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = context,
            requestCode = event.notificationId,
            targetScreen = event.targetScreen,
            surahToOpen = event.surahToOpen
        )

        val notification = NotificationCompat.Builder(context.applicationContext, FridayReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        try {
            manager.notify(event.notificationId, notification)
        } catch (_: SecurityException) {
        }
    }
}

class FridayReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val eventName = intent.getStringExtra(FridayReminderScheduler.EXTRA_EVENT_NAME) ?: return
        val event = FridaySunnahEvent.entries.find { it.name == eventName } ?: return
        val dateKey = intent.getStringExtra(FridayReminderScheduler.EXTRA_DATE_KEY)
        FridayReminderScheduler.handleFridayEventFired(
            context = appContext,
            event = event,
            dateKey = dateKey
        )
    }
}
