package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.prayer.DailyPrayerSchedule
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.state.AppState
import com.example.state.SavedPrayerConfig
import java.util.Calendar
import java.util.Locale

object PrayerNotificationScheduler {
    const val CHANNEL_ID = "daily_prayer_alerts"
    const val PRE_CHANNEL_ID = "pre_prayer_reminders"
    const val IQAMAH_CHANNEL_ID = "iqamah_reminders"
    const val REQUEST_CODE_BASE = 7200
    const val PRE_REQUEST_CODE_BASE = 7300
    const val PRE_FAJR_REQUEST_CODE = 7401
    const val JUMUAH_EARLY_REQUEST_CODE = 7402
    const val IQAMAH_REQUEST_CODE_BASE = 7500
    const val TEST_ADHAN_REQUEST_CODE = 7601
    const val SNOOZE_ADHAN_REQUEST_CODE = 7602

    const val KIND_ADHAN = "adhan"
    const val KIND_PRE_PRAYER = "pre_prayer"
    const val KIND_PRE_FAJR = "pre_fajr"
    const val KIND_JUMUAH_EARLY = "jumuah_early"
    const val KIND_IQAMAH = "iqamah"
    const val KIND_TEST_ADHAN = "test_adhan"
    const val KIND_SNOOZE_ADHAN = "snooze_adhan"

    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_PRAYER_DATE_KEY = "extra_prayer_date_key"
    const val EXTRA_PRAYER_TIME_STR = "extra_prayer_time_str"
    const val EXTRA_CITY_NAME = "extra_prayer_city_name"
    const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
    const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
    const val EXTRA_NOTIFICATION_KIND = "extra_notification_kind"

    val OBLIGATORY_PRAYER_IDS: List<Int> = listOf(1, 3, 4, 5, 6)

    fun prayerNameKeyForId(prayerId: Int): StringKey = when (prayerId) {
        1 -> StringKey.PRAYER_FAJR
        3 -> StringKey.PRAYER_DHUHR
        4 -> StringKey.PRAYER_ASR
        5 -> StringKey.PRAYER_MAGHRIB
        6 -> StringKey.PRAYER_ISHA
        else -> StringKey.PRAYER_DHUHR
    }

    fun formatPrePrayerMessage(
        lang: AppLanguage,
        prayerName: String,
        leadMinutes: Int
    ): String {
        val safeMinutes = leadMinutes.coerceIn(1, 60)
        return when (lang) {
            AppLanguage.ARABIC -> {
                val duration = when (safeMinutes) {
                    1 -> "دقيقة واحدة"
                    2 -> "دقيقتين"
                    in 3..10 -> "$safeMinutes دقائق"
                    else -> "$safeMinutes دقيقة"
                }
                "تبقت أقل من $duration عن صلاة $prayerName"
            }
            AppLanguage.ENGLISH -> {
                val unit = if (safeMinutes == 1) "minute" else "minutes"
                "Less than $safeMinutes $unit left until $prayerName prayer"
            }
            AppLanguage.FRENCH -> {
                val unit = if (safeMinutes == 1) "minute" else "minutes"
                "Moins de $safeMinutes $unit avant la prière de $prayerName"
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean =
        AlarmSchedulingCompat.hasNotificationPermission(context)

    fun canScheduleExactAlarms(context: Context): Boolean =
        AlarmSchedulingCompat.canScheduleExactAlarms(context)

    fun buildExactAlarmSettingsIntent(context: Context): Intent? =
        AlarmSchedulingCompat.buildExactAlarmSettingsIntent(context)

    fun openExactAlarmSettings(context: Context): Boolean =
        AlarmSchedulingCompat.openExactAlarmSettings(context)

    internal fun wasPrayerFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ): Boolean = PrayerFireHistoryStore.wasPrayerFired(context, dateKey, prayerId, formattedTime24)

    internal fun wasPrePrayerFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String,
        leadMinutes: Int
    ): Boolean = PrayerFireHistoryStore.wasPrePrayerFired(context, dateKey, prayerId, formattedTime24, leadMinutes)

    internal fun wasIqamahFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ): Boolean = PrayerFireHistoryStore.wasIqamahFired(context, dateKey, prayerId, formattedTime24)

    internal fun markIqamahFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ) = PrayerFireHistoryStore.markIqamahFired(context, dateKey, prayerId, formattedTime24)

    internal fun wasPreFajrFired(context: Context, dateKey: String): Boolean =
        PrayerFireHistoryStore.wasPreFajrFired(context, dateKey)

    internal fun markPreFajrFired(context: Context, dateKey: String) =
        PrayerFireHistoryStore.markPreFajrFired(context, dateKey)

    internal fun wasJumuahEarlyFired(context: Context, dateKey: String): Boolean =
        PrayerFireHistoryStore.wasJumuahEarlyFired(context, dateKey)

    internal fun markJumuahEarlyFired(context: Context, dateKey: String) =
        PrayerFireHistoryStore.markJumuahEarlyFired(context, dateKey)

    internal fun formatAlignedDateKey(
        config: SavedPrayerConfig,
        nowCalendar: Calendar = Calendar.getInstance()
    ): String {
        val aligned = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        return AlarmSchedulingCompat.formatDateKey(aligned)
    }

    private data class DaySchedulePair(
        val effectiveCity: String,
        val tomorrowCalendar: Calendar,
        val todaySchedule: DailyPrayerSchedule,
        val tomorrowSchedule: DailyPrayerSchedule
    )

    private fun loadDaySchedulePair(
        context: Context,
        config: SavedPrayerConfig,
        alignedNow: Calendar,
        preloadedToday: DailyPrayerSchedule?,
        preloadedTomorrow: DailyPrayerSchedule?
    ): DaySchedulePair {
        val effectiveCity = AlarmSchedulingCompat.effectiveCityName(config)
        val tomorrowCalendar = (alignedNow.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val today = preloadedToday ?: AlarmSchedulingCompat.loadScheduleForDay(
            context, config, alignedNow, effectiveCity
        )
        val tomorrow = preloadedTomorrow ?: AlarmSchedulingCompat.loadScheduleForDay(
            context, config, tomorrowCalendar, effectiveCity
        )
        return DaySchedulePair(effectiveCity, tomorrowCalendar, today, tomorrow)
    }

    /**
     * Computes the exact upcoming trigger for each enabled obligatory prayer (Fajr, Dhuhr, Asr, Maghrib, Isha)
     * using the user's current coordinates, city, calculation method, and Asr school.
     * Any prayer already passed (or already notified) today rolls over automatically to tomorrow.
     */
    fun computeUpcomingPrayerAlarms(
        context: Context,
        config: SavedPrayerConfig = AppState.getSavedPrayerConfig(context),
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<ScheduledPrayerAlarm> {
        return computeUpcomingPrayerAlarmsInternal(
            context = context,
            config = config,
            nowCalendar = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar),
            preloadedToday = null,
            preloadedTomorrow = null
        )
    }

    private fun computeUpcomingPrayerAlarmsInternal(
        context: Context,
        config: SavedPrayerConfig,
        nowCalendar: Calendar,
        preloadedToday: DailyPrayerSchedule?,
        preloadedTomorrow: DailyPrayerSchedule?
    ): List<ScheduledPrayerAlarm> {
        if (!config.notificationsEnabled || config.enabledPrayerIds.isEmpty()) return emptyList()

        val pair = loadDaySchedulePair(context, config, nowCalendar, preloadedToday, preloadedTomorrow)
        val todayById = pair.todaySchedule.prayers.associateBy { it.id }
        val tomorrowById = pair.tomorrowSchedule.prayers.associateBy { it.id }
        val nowMs = nowCalendar.timeInMillis

        val result = mutableListOf<ScheduledPrayerAlarm>()
        for (prayerId in OBLIGATORY_PRAYER_IDS) {
            if (prayerId !in config.enabledPrayerIds) continue
            val todayItem = todayById[prayerId]
            val tomorrowItem = tomorrowById[prayerId]

            if (todayItem != null && todayItem.isObligatory) {
                val todayTrigger = AlarmSchedulingCompat.prayerItemTriggerMillis(nowCalendar, todayItem)
                if (todayTrigger > nowMs &&
                    !wasPrayerFired(context, pair.todaySchedule.dateKey, prayerId, todayItem.time24)
                ) {
                    result.add(
                        ScheduledPrayerAlarm(
                            prayerId = prayerId,
                            nameKey = todayItem.nameKey,
                            triggerAtMillis = todayTrigger,
                            formattedTime24 = todayItem.time24,
                            dateKey = pair.todaySchedule.dateKey,
                            cityName = pair.effectiveCity,
                            isTomorrow = false
                        )
                    )
                    continue
                }
            }

            if (tomorrowItem != null && tomorrowItem.isObligatory) {
                val tomorrowTrigger = AlarmSchedulingCompat.prayerItemTriggerMillis(pair.tomorrowCalendar, tomorrowItem)
                result.add(
                    ScheduledPrayerAlarm(
                        prayerId = prayerId,
                        nameKey = tomorrowItem.nameKey,
                        triggerAtMillis = tomorrowTrigger,
                        formattedTime24 = tomorrowItem.time24,
                        dateKey = pair.tomorrowSchedule.dateKey,
                        cityName = pair.effectiveCity,
                        isTomorrow = true
                    )
                )
            }
        }
        return result.sortedBy { it.triggerAtMillis }
    }

    /**
     * Computes upcoming pre-prayer alerts firing strictly inside the "< N minutes" window
     * (at prayerTrigger - N*60_000 + 1_000 ms, e.g. 4m 59s remaining for N = 5).
     */
    fun computeUpcomingPrePrayerAlarms(
        context: Context,
        config: SavedPrayerConfig = AppState.getSavedPrayerConfig(context),
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<ScheduledPrePrayerAlarm> {
        return computeUpcomingPrePrayerAlarmsInternal(
            context = context,
            config = config,
            nowCalendar = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar),
            preloadedToday = null,
            preloadedTomorrow = null
        )
    }

    private fun computeUpcomingPrePrayerAlarmsInternal(
        context: Context,
        config: SavedPrayerConfig,
        nowCalendar: Calendar,
        preloadedToday: DailyPrayerSchedule?,
        preloadedTomorrow: DailyPrayerSchedule?
    ): List<ScheduledPrePrayerAlarm> {
        if (!config.notificationsEnabled || !config.prePrayerReminderEnabled || config.enabledPrayerIds.isEmpty()) {
            return emptyList()
        }

        val leadMinutes = config.prePrayerReminderMinutes.coerceIn(1, 60)
        val leadMs = leadMinutes * 60_000L
        val pair = loadDaySchedulePair(context, config, nowCalendar, preloadedToday, preloadedTomorrow)
        val todayById = pair.todaySchedule.prayers.associateBy { it.id }
        val tomorrowById = pair.tomorrowSchedule.prayers.associateBy { it.id }
        val nowMs = nowCalendar.timeInMillis

        val result = mutableListOf<ScheduledPrePrayerAlarm>()
        for (prayerId in OBLIGATORY_PRAYER_IDS) {
            if (prayerId !in config.enabledPrayerIds) continue
            val todayItem = todayById[prayerId]
            val tomorrowItem = tomorrowById[prayerId]

            if (todayItem != null && todayItem.isObligatory) {
                val todayPrayerTrigger = AlarmSchedulingCompat.prayerItemTriggerMillis(nowCalendar, todayItem)
                val todayPreTrigger = (todayPrayerTrigger - leadMs) + 1_000L
                if (todayPreTrigger > nowMs &&
                    !wasPrePrayerFired(context, pair.todaySchedule.dateKey, prayerId, todayItem.time24, leadMinutes)
                ) {
                    result.add(
                        ScheduledPrePrayerAlarm(
                            prayerId = prayerId,
                            nameKey = todayItem.nameKey,
                            leadMinutes = leadMinutes,
                            triggerAtMillis = todayPreTrigger,
                            prayerTriggerAtMillis = todayPrayerTrigger,
                            formattedTime24 = todayItem.time24,
                            dateKey = pair.todaySchedule.dateKey,
                            isTomorrow = false
                        )
                    )
                    continue
                }
            }

            if (tomorrowItem != null && tomorrowItem.isObligatory) {
                val tomorrowPrayerTrigger = AlarmSchedulingCompat.prayerItemTriggerMillis(pair.tomorrowCalendar, tomorrowItem)
                result.add(
                    ScheduledPrePrayerAlarm(
                        prayerId = prayerId,
                        nameKey = tomorrowItem.nameKey,
                        leadMinutes = leadMinutes,
                        triggerAtMillis = (tomorrowPrayerTrigger - leadMs) + 1_000L,
                        prayerTriggerAtMillis = tomorrowPrayerTrigger,
                        formattedTime24 = tomorrowItem.time24,
                        dateKey = pair.tomorrowSchedule.dateKey,
                        isTomorrow = true
                    )
                )
            }
        }
        return result.sortedBy { it.triggerAtMillis }
    }

    fun computeUpcomingPreFajrTrigger(
        context: Context,
        config: SavedPrayerConfig = AppState.getSavedPrayerConfig(context),
        nowCalendar: Calendar = Calendar.getInstance()
    ): Long? {
        return computeUpcomingPreFajrTriggerInternal(
            context = context,
            config = config,
            nowCalendar = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar),
            preloadedToday = null,
            preloadedTomorrow = null
        )
    }

    private fun computeUpcomingPreFajrTriggerInternal(
        context: Context,
        config: SavedPrayerConfig,
        nowCalendar: Calendar,
        preloadedToday: DailyPrayerSchedule?,
        preloadedTomorrow: DailyPrayerSchedule?
    ): Long? {
        if (!config.notificationsEnabled || !config.preFajrReminderEnabled) return null
        val leadMs = config.preFajrReminderMinutes.coerceIn(5, 60) * 60_000L
        val nowMs = nowCalendar.timeInMillis
        val pair = loadDaySchedulePair(context, config, nowCalendar, preloadedToday, preloadedTomorrow)

        val todayFajr = pair.todaySchedule.prayers.firstOrNull { it.id == 1 }
        if (todayFajr != null && !wasPreFajrFired(context, pair.todaySchedule.dateKey)) {
            val todayTrigger = AlarmSchedulingCompat.prayerItemTriggerMillis(nowCalendar, todayFajr) - leadMs
            if (todayTrigger > nowMs) return todayTrigger
        }

        if (wasPreFajrFired(context, pair.tomorrowSchedule.dateKey)) return null
        val tomorrowFajr = pair.tomorrowSchedule.prayers.firstOrNull { it.id == 1 } ?: return null
        return AlarmSchedulingCompat.prayerItemTriggerMillis(pair.tomorrowCalendar, tomorrowFajr) - leadMs
    }

    fun computeUpcomingJumuahEarlyTrigger(
        context: Context,
        config: SavedPrayerConfig = AppState.getSavedPrayerConfig(context),
        nowCalendar: Calendar = Calendar.getInstance()
    ): Long? {
        if (!config.notificationsEnabled || !config.jumuahEarlyReminderEnabled) return null
        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        val effectiveCity = AlarmSchedulingCompat.effectiveCityName(config)
        val leadMs = config.jumuahEarlyMinutes.coerceIn(10, 90) * 60_000L
        val nowMs = alignedNow.timeInMillis

        val probe = alignedNow.clone() as Calendar
        for (offset in 0..7) {
            if (probe.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
                val fridaySchedule = AlarmSchedulingCompat.loadScheduleForDay(context, config, probe, effectiveCity)
                val dhuhr = fridaySchedule.prayers.firstOrNull { it.id == 3 }
                if (dhuhr != null && !wasJumuahEarlyFired(context, fridaySchedule.dateKey)) {
                    val trigger = AlarmSchedulingCompat.prayerItemTriggerMillis(probe, dhuhr) - leadMs
                    if (trigger > nowMs) return trigger
                }
            }
            probe.add(Calendar.DAY_OF_YEAR, 1)
        }
        return null
    }

    fun computeUpcomingIqamahAlarms(
        context: Context,
        config: SavedPrayerConfig = AppState.getSavedPrayerConfig(context),
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<ScheduledPrePrayerAlarm> {
        return computeUpcomingIqamahAlarmsInternal(
            context = context,
            config = config,
            nowCalendar = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar),
            preloadedToday = null,
            preloadedTomorrow = null
        )
    }

    private fun computeUpcomingIqamahAlarmsInternal(
        context: Context,
        config: SavedPrayerConfig,
        nowCalendar: Calendar,
        preloadedToday: DailyPrayerSchedule?,
        preloadedTomorrow: DailyPrayerSchedule?
    ): List<ScheduledPrePrayerAlarm> {
        if (!config.notificationsEnabled || !config.iqamahNotificationEnabled || config.enabledPrayerIds.isEmpty()) {
            return emptyList()
        }
        val offsetMinutes = config.iqamahDelayMinutes.coerceIn(5, 30)
        val offsetMs = offsetMinutes * 60_000L
        val pair = loadDaySchedulePair(context, config, nowCalendar, preloadedToday, preloadedTomorrow)
        val todayById = pair.todaySchedule.prayers.associateBy { it.id }
        val tomorrowById = pair.tomorrowSchedule.prayers.associateBy { it.id }
        val nowMs = nowCalendar.timeInMillis

        val result = mutableListOf<ScheduledPrePrayerAlarm>()
        for (prayerId in OBLIGATORY_PRAYER_IDS) {
            if (prayerId !in config.enabledPrayerIds) continue
            val todayItem = todayById[prayerId]
            val tomorrowItem = tomorrowById[prayerId]

            if (todayItem != null && todayItem.isObligatory) {
                val prayerMs = AlarmSchedulingCompat.prayerItemTriggerMillis(nowCalendar, todayItem)
                val iqamahMs = prayerMs + offsetMs
                if (iqamahMs > nowMs &&
                    !wasIqamahFired(context, pair.todaySchedule.dateKey, prayerId, todayItem.time24)
                ) {
                    result.add(
                        ScheduledPrePrayerAlarm(
                            prayerId = prayerId,
                            nameKey = todayItem.nameKey,
                            leadMinutes = offsetMinutes,
                            triggerAtMillis = iqamahMs,
                            prayerTriggerAtMillis = prayerMs,
                            formattedTime24 = todayItem.time24,
                            dateKey = pair.todaySchedule.dateKey,
                            isTomorrow = false
                        )
                    )
                    continue
                }
            }

            if (tomorrowItem != null && tomorrowItem.isObligatory) {
                val prayerMs = AlarmSchedulingCompat.prayerItemTriggerMillis(pair.tomorrowCalendar, tomorrowItem)
                result.add(
                    ScheduledPrePrayerAlarm(
                        prayerId = prayerId,
                        nameKey = tomorrowItem.nameKey,
                        leadMinutes = offsetMinutes,
                        triggerAtMillis = prayerMs + offsetMs,
                        prayerTriggerAtMillis = prayerMs,
                        formattedTime24 = tomorrowItem.time24,
                        dateKey = pair.tomorrowSchedule.dateKey,
                        isTomorrow = true
                    )
                )
            }
        }
        return result.sortedBy { it.triggerAtMillis }
    }

    @Synchronized
    fun rescheduleAllPrayers(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<ScheduledPrayerAlarm> {
        cancelAllPrayers(context)
        val config = AppState.getSavedPrayerConfig(context)
        if (!config.notificationsEnabled || config.enabledPrayerIds.isEmpty()) return emptyList()

        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        PrayerAlertNotifier.ensureChannel(context)
        val pair = loadDaySchedulePair(context, config, alignedNow, null, null)

        val upcoming = computeUpcomingPrayerAlarmsInternal(
            context, config, alignedNow, pair.todaySchedule, pair.tomorrowSchedule
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return upcoming

        for (alarm in upcoming) {
            AlarmSchedulingCompat.scheduleAlarmClockOrExact(
                context = context,
                alarmManager = alarmManager,
                triggerAtMillis = alarm.triggerAtMillis,
                pendingIntent = createReceiverPendingIntent(
                    context = context,
                    prayerId = alarm.prayerId,
                    dateKey = alarm.dateKey,
                    formattedTime24 = alarm.formattedTime24,
                    cityName = alarm.cityName
                ),
                showRequestCode = REQUEST_CODE_BASE + 99
            )
        }

        if (config.prePrayerReminderEnabled) {
            PrayerAlertNotifier.ensurePrePrayerChannel(context)
            computeUpcomingPrePrayerAlarmsInternal(
                context, config, alignedNow, pair.todaySchedule, pair.tomorrowSchedule
            ).forEach { preAlarm ->
                AlarmSchedulingCompat.scheduleExactOrInexact(
                    context = context,
                    alarmManager = alarmManager,
                    triggerAtMillis = preAlarm.triggerAtMillis,
                    pendingIntent = createPrePrayerReceiverPendingIntent(
                        context = context,
                        prayerId = preAlarm.prayerId,
                        dateKey = preAlarm.dateKey,
                        formattedTime24 = preAlarm.formattedTime24,
                        leadMinutes = preAlarm.leadMinutes
                    )
                )
            }
        }

        if (config.preFajrReminderEnabled) {
            PrayerAlertNotifier.ensurePrePrayerChannel(context)
            computeUpcomingPreFajrTriggerInternal(
                context, config, alignedNow, pair.todaySchedule, pair.tomorrowSchedule
            )?.let { triggerMs ->
                val triggerCal = (alignedNow.clone() as Calendar).apply { timeInMillis = triggerMs }
                AlarmSchedulingCompat.scheduleExactOrInexact(
                    context = context,
                    alarmManager = alarmManager,
                    triggerAtMillis = triggerMs,
                    pendingIntent = createSpecialReminderPendingIntent(
                        context = context,
                        requestCode = PRE_FAJR_REQUEST_CODE,
                        prayerId = 1,
                        kind = KIND_PRE_FAJR,
                        dateKey = AlarmSchedulingCompat.formatDateKey(triggerCal)
                    )
                )
            }
        }

        if (config.jumuahEarlyReminderEnabled) {
            PrayerAlertNotifier.ensurePrePrayerChannel(context)
            computeUpcomingJumuahEarlyTrigger(context, config, alignedNow)?.let { triggerMs ->
                val triggerCal = (alignedNow.clone() as Calendar).apply { timeInMillis = triggerMs }
                AlarmSchedulingCompat.scheduleExactOrInexact(
                    context = context,
                    alarmManager = alarmManager,
                    triggerAtMillis = triggerMs,
                    pendingIntent = createSpecialReminderPendingIntent(
                        context = context,
                        requestCode = JUMUAH_EARLY_REQUEST_CODE,
                        prayerId = 3,
                        kind = KIND_JUMUAH_EARLY,
                        dateKey = AlarmSchedulingCompat.formatDateKey(triggerCal)
                    )
                )
            }
        }

        if (config.iqamahNotificationEnabled) {
            PrayerAlertNotifier.ensureIqamahChannel(context)
            computeUpcomingIqamahAlarmsInternal(
                context, config, alignedNow, pair.todaySchedule, pair.tomorrowSchedule
            ).forEach { iqamah ->
                AlarmSchedulingCompat.scheduleExactOrInexact(
                    context = context,
                    alarmManager = alarmManager,
                    triggerAtMillis = iqamah.triggerAtMillis,
                    pendingIntent = createIqamahPendingIntent(
                        context = context,
                        prayerId = iqamah.prayerId,
                        dateKey = iqamah.dateKey,
                        formattedTime24 = iqamah.formattedTime24
                    )
                )
            }
        }

        return upcoming
    }

    fun getNextScheduledAlarm(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ): ScheduledPrayerAlarm? {
        return computeUpcomingPrayerAlarms(context, AppState.getSavedPrayerConfig(context), nowCalendar)
            .firstOrNull()
    }

    fun getNextPrePrayerAlarm(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ): ScheduledPrePrayerAlarm? {
        return computeUpcomingPrePrayerAlarms(context, AppState.getSavedPrayerConfig(context), nowCalendar)
            .firstOrNull()
    }

    fun cancelAllPrayers(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val appCtx = context.applicationContext
        try {
            for (prayerId in OBLIGATORY_PRAYER_IDS) {
                AlarmSchedulingCompat.cancelBroadcastIfExists(
                    appCtx, alarmManager, REQUEST_CODE_BASE + prayerId, PrayerAlarmReceiver::class.java
                )
                AlarmSchedulingCompat.cancelBroadcastIfExists(
                    appCtx, alarmManager, PRE_REQUEST_CODE_BASE + prayerId, PrayerAlarmReceiver::class.java
                )
                AlarmSchedulingCompat.cancelBroadcastIfExists(
                    appCtx, alarmManager, IQAMAH_REQUEST_CODE_BASE + prayerId, PrayerAlarmReceiver::class.java
                )
            }
            AlarmSchedulingCompat.cancelBroadcastIfExists(
                appCtx, alarmManager, PRE_FAJR_REQUEST_CODE, PrayerAlarmReceiver::class.java
            )
            AlarmSchedulingCompat.cancelBroadcastIfExists(
                appCtx, alarmManager, JUMUAH_EARLY_REQUEST_CODE, PrayerAlarmReceiver::class.java
            )
            AlarmSchedulingCompat.cancelBroadcastIfExists(
                appCtx, alarmManager, SNOOZE_ADHAN_REQUEST_CODE, PrayerAlarmReceiver::class.java
            )
        } catch (_: Exception) {
        }
    }

    fun scheduleSnoozeAdhan(
        context: Context,
        prayerId: Int,
        delayMinutes: Int = 5
    ): Long {
        val appCtx = context.applicationContext
        val safePrayerId = if (prayerId in OBLIGATORY_PRAYER_IDS) prayerId else 3
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes.coerceIn(1, 30) * 60_000L
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return triggerAtMillis
        val pendingIntent = createSpecialReminderPendingIntent(
            context = appCtx,
            requestCode = SNOOZE_ADHAN_REQUEST_CODE,
            prayerId = safePrayerId,
            kind = KIND_SNOOZE_ADHAN
        )
        AlarmSchedulingCompat.scheduleAlarmClockOrExact(
            context = appCtx,
            alarmManager = alarmManager,
            triggerAtMillis = triggerAtMillis,
            pendingIntent = pendingIntent,
            showRequestCode = REQUEST_CODE_BASE + 99
        )
        return triggerAtMillis
    }

    @Synchronized
    fun handleAlarmFired(
        context: Context,
        prayerId: Int,
        dateKey: String? = null,
        prayerTimeStr: String? = null,
        cityName: String? = null,
        nowCalendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val config = AppState.getSavedPrayerConfig(context)
        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        if (!config.notificationsEnabled || prayerId !in OBLIGATORY_PRAYER_IDS || prayerId !in config.enabledPrayerIds) {
            rescheduleAllPrayers(context, alignedNow)
            return false
        }

        val effectiveCity = cityName?.takeIf { it.isNotBlank() } ?: AlarmSchedulingCompat.effectiveCityName(config)
        val resolvedDateKey = dateKey?.takeIf { it.isNotBlank() } ?: AlarmSchedulingCompat.formatDateKey(alignedNow)
        val resolvedTimeStr = resolvePrayerTimeStr(context, config, effectiveCity, alignedNow, prayerId, prayerTimeStr)

        if (wasPrayerFired(context, resolvedDateKey, prayerId, resolvedTimeStr) || !hasNotificationPermission(context)) {
            rescheduleAllPrayers(context, alignedNow)
            return false
        }

        PrayerFireHistoryStore.markPrayerFired(context, resolvedDateKey, prayerId, resolvedTimeStr)
        PrayerAlertNotifier.showPrayerNotification(context = context, prayerId = prayerId)

        val nextInstant = (alignedNow.clone() as Calendar).apply { add(Calendar.MILLISECOND, 1000) }
        rescheduleAllPrayers(context, nextInstant)
        return true
    }

    @Synchronized
    fun handlePrePrayerAlarmFired(
        context: Context,
        prayerId: Int,
        dateKey: String? = null,
        prayerTimeStr: String? = null,
        leadMinutes: Int? = null,
        nowCalendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val config = AppState.getSavedPrayerConfig(context)
        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        if (!config.notificationsEnabled ||
            !config.prePrayerReminderEnabled ||
            prayerId !in OBLIGATORY_PRAYER_IDS ||
            prayerId !in config.enabledPrayerIds
        ) {
            rescheduleAllPrayers(context, alignedNow)
            return false
        }

        val resolvedLead = (leadMinutes ?: config.prePrayerReminderMinutes).coerceIn(1, 60)
        val effectiveCity = AlarmSchedulingCompat.effectiveCityName(config)
        val resolvedDateKey = dateKey?.takeIf { it.isNotBlank() } ?: AlarmSchedulingCompat.formatDateKey(alignedNow)
        val resolvedTimeStr = resolvePrayerTimeStr(context, config, effectiveCity, alignedNow, prayerId, prayerTimeStr)

        if (wasPrePrayerFired(context, resolvedDateKey, prayerId, resolvedTimeStr, resolvedLead) ||
            !hasNotificationPermission(context)
        ) {
            rescheduleAllPrayers(context, alignedNow)
            return false
        }

        PrayerFireHistoryStore.markPrePrayerFired(context, resolvedDateKey, prayerId, resolvedTimeStr, resolvedLead)
        PrayerAlertNotifier.showPrePrayerNotification(context = context, prayerId = prayerId, leadMinutes = resolvedLead)

        val nextInstant = (alignedNow.clone() as Calendar).apply { add(Calendar.MILLISECOND, 1000) }
        rescheduleAllPrayers(context, nextInstant)
        return true
    }

    @Synchronized
    fun checkAndTriggerDuePrayersInForeground(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val config = AppState.getSavedPrayerConfig(context)
        if (!config.notificationsEnabled || !hasNotificationPermission(context)) return false

        val alignedNow = AlarmSchedulingCompat.alignedCalendar(config, nowCalendar)
        val effectiveCity = AlarmSchedulingCompat.effectiveCityName(config)
        val todaySchedule = AlarmSchedulingCompat.loadScheduleForDay(context, config, alignedNow, effectiveCity)
        val nowMs = alignedNow.timeInMillis
        var triggeredAny = false

        for (item in todaySchedule.prayers) {
            if (!item.isObligatory || item.id !in config.enabledPrayerIds) continue
            val triggerMs = AlarmSchedulingCompat.prayerItemTriggerMillis(alignedNow, item)
            val delta = nowMs - triggerMs
            if (delta in 0L..90_000L && !wasPrayerFired(context, todaySchedule.dateKey, item.id, item.time24)) {
                if (handleAlarmFired(context, item.id, todaySchedule.dateKey, item.time24, effectiveCity, alignedNow)) {
                    triggeredAny = true
                }
            }

            if (config.prePrayerReminderEnabled) {
                val leadMinutes = config.prePrayerReminderMinutes.coerceIn(1, 60)
                val preTriggerMs = (triggerMs - leadMinutes * 60_000L) + 1_000L
                val preDelta = nowMs - preTriggerMs
                if (preDelta in 0L..90_000L &&
                    nowMs < triggerMs &&
                    !wasPrePrayerFired(context, todaySchedule.dateKey, item.id, item.time24, leadMinutes)
                ) {
                    if (handlePrePrayerAlarmFired(
                            context, item.id, todaySchedule.dateKey, item.time24, leadMinutes, alignedNow
                        )
                    ) {
                        triggeredAny = true
                    }
                }
            }
        }
        return triggeredAny
    }

    private fun resolvePrayerTimeStr(
        context: Context,
        config: SavedPrayerConfig,
        effectiveCity: String,
        alignedNow: Calendar,
        prayerId: Int,
        providedTimeStr: String?
    ): String {
        if (!providedTimeStr.isNullOrBlank()) return providedTimeStr
        val todaySchedule = AlarmSchedulingCompat.loadScheduleForDay(context, config, alignedNow, effectiveCity)
        return todaySchedule.prayers.find { it.id == prayerId }?.time24 ?: String.format(
            Locale.US,
            "%02d:%02d",
            alignedNow.get(Calendar.HOUR_OF_DAY),
            alignedNow.get(Calendar.MINUTE)
        )
    }

    private fun createReceiverPendingIntent(
        context: Context,
        prayerId: Int,
        dateKey: String,
        formattedTime24: String,
        cityName: String
    ): PendingIntent {
        val intent = Intent(context.applicationContext, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayerId)
            putExtra(EXTRA_PRAYER_DATE_KEY, dateKey)
            putExtra(EXTRA_PRAYER_TIME_STR, formattedTime24)
            putExtra(EXTRA_CITY_NAME, cityName)
            putExtra(EXTRA_IS_PRE_REMINDER, false)
            putExtra(EXTRA_NOTIFICATION_KIND, KIND_ADHAN)
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            REQUEST_CODE_BASE + prayerId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createPrePrayerReceiverPendingIntent(
        context: Context,
        prayerId: Int,
        dateKey: String,
        formattedTime24: String,
        leadMinutes: Int
    ): PendingIntent {
        val intent = Intent(context.applicationContext, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayerId)
            putExtra(EXTRA_PRAYER_DATE_KEY, dateKey)
            putExtra(EXTRA_PRAYER_TIME_STR, formattedTime24)
            putExtra(EXTRA_IS_PRE_REMINDER, true)
            putExtra(EXTRA_PRE_MINUTES, leadMinutes)
            putExtra(EXTRA_NOTIFICATION_KIND, KIND_PRE_PRAYER)
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            PRE_REQUEST_CODE_BASE + prayerId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createSpecialReminderPendingIntent(
        context: Context,
        requestCode: Int,
        prayerId: Int,
        kind: String,
        dateKey: String = ""
    ): PendingIntent {
        val intent = Intent(context.applicationContext, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayerId)
            putExtra(EXTRA_NOTIFICATION_KIND, kind)
            if (dateKey.isNotEmpty()) {
                putExtra(EXTRA_PRAYER_DATE_KEY, dateKey)
            }
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createIqamahPendingIntent(
        context: Context,
        prayerId: Int,
        dateKey: String,
        formattedTime24: String
    ): PendingIntent {
        val intent = Intent(context.applicationContext, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayerId)
            putExtra(EXTRA_PRAYER_DATE_KEY, dateKey)
            putExtra(EXTRA_PRAYER_TIME_STR, formattedTime24)
            putExtra(EXTRA_NOTIFICATION_KIND, KIND_IQAMAH)
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            IQAMAH_REQUEST_CODE_BASE + prayerId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
