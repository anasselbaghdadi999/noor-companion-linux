package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahStatus
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.widgets.WidgetRefreshCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val wakeLock = acquireBoundedWakeLock(appContext)
        var asyncDelegated = false
        try {
            if (intent.action == AdhanAudioService.ACTION_STOP_ADHAN) {
                val activeId = AdhanAudioService.currentPrayerId
                val stopPrayerId = intent.getIntExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, activeId)
                runCatching { appContext.stopService(Intent(appContext, AdhanAudioService::class.java)) }
                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.cancel(AdhanAudioService.ADHAN_SERVICE_NOTIFICATION_ID)
                if (stopPrayerId > 0) {
                    nm?.cancel(PrayerNotificationScheduler.REQUEST_CODE_BASE + stopPrayerId)
                }
                return
            }

            val prayerId = intent.getIntExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, -1)
            val kind = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND)
            val isPreReminderLegacy = intent.getBooleanExtra(PrayerNotificationScheduler.EXTRA_IS_PRE_REMINDER, false)
            val dateKeyExtra = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_DATE_KEY)
            val timeStrExtra = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_TIME_STR)

            when (kind) {
                PrayerNotificationScheduler.KIND_PRE_FAJR -> {
                    handlePreFajrReminder(appContext, dateKeyExtra)
                    return
                }
                PrayerNotificationScheduler.KIND_JUMUAH_EARLY -> {
                    handleJumuahEarlyReminder(appContext, dateKeyExtra)
                    return
                }
                PrayerNotificationScheduler.KIND_IQAMAH -> {
                    handleIqamahReminder(appContext, prayerId, dateKeyExtra, timeStrExtra)
                    return
                }
                PrayerNotificationScheduler.KIND_TEST_ADHAN,
                PrayerNotificationScheduler.KIND_SNOOZE_ADHAN -> {
                    val safePrayerId = if (prayerId in PrayerNotificationScheduler.OBLIGATORY_PRAYER_IDS) prayerId else 3
                    PrayerAlertNotifier.showPrayerNotification(appContext, safePrayerId)
                    return
                }
                DailySunnahReminderManager.KIND_AZKAR_MORNING,
                DailySunnahReminderManager.KIND_AZKAR_EVENING,
                DailySunnahReminderManager.KIND_AZKAR_SLEEP,
                DailySunnahReminderManager.KIND_FASTING_SUNNAH -> {
                    val isWhite = intent.getBooleanExtra(DailySunnahReminderManager.EXTRA_IS_WHITE_DAYS, false)
                    DailySunnahReminderManager.tryDeliverSunnahReminder(
                        context = appContext,
                        kind = kind,
                        isWhiteDays = isWhite
                    )
                    DailySunnahReminderManager.rescheduleAll(appContext)
                    return
                }
            }

            if (prayerId !in PrayerNotificationScheduler.OBLIGATORY_PRAYER_IDS) return

            if (kind == PrayerNotificationScheduler.KIND_PRE_PRAYER || isPreReminderLegacy) {
                val leadMinutes = intent.getIntExtra(
                    PrayerNotificationScheduler.EXTRA_PRE_MINUTES,
                    AppState.DEFAULT_PRE_PRAYER_MINUTES
                )
                PrayerNotificationScheduler.handlePrePrayerAlarmFired(
                    context = appContext,
                    prayerId = prayerId,
                    dateKey = dateKeyExtra,
                    prayerTimeStr = timeStrExtra,
                    leadMinutes = leadMinutes
                )
            } else {
                val cityName = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_CITY_NAME)
                PrayerNotificationScheduler.handleAlarmFired(
                    context = appContext,
                    prayerId = prayerId,
                    dateKey = dateKeyExtra,
                    prayerTimeStr = timeStrExtra,
                    cityName = cityName
                )
                val pendingResult = goAsync()
                if (pendingResult == null) {
                    WidgetRefreshCoordinator.requestImmediate(appContext)
                } else {
                    asyncDelegated = true
                    alarmScope.launch {
                        try {
                            WidgetRefreshCoordinator.requestImmediate(appContext)
                        } catch (_: Exception) {
                        } finally {
                            releaseWakeLock(wakeLock)
                            pendingResult.finish()
                        }
                    }
                }
            }
        } finally {
            if (!asyncDelegated) {
                releaseWakeLock(wakeLock)
            }
        }
    }

    private fun handlePreFajrReminder(appContext: Context, dateKeyExtra: String?) {
        val config = AppState.getSavedPrayerConfig(appContext)
        val resolvedDateKey = dateKeyExtra?.takeIf { it.isNotBlank() }
            ?: PrayerNotificationScheduler.formatAlignedDateKey(config)
        if (config.notificationsEnabled &&
            config.preFajrReminderEnabled &&
            !PrayerNotificationScheduler.wasPreFajrFired(appContext, resolvedDateKey)
        ) {
            PrayerNotificationScheduler.markPreFajrFired(appContext, resolvedDateKey)
            PrayerAlertNotifier.showSpecialReminderNotification(
                context = appContext,
                requestCode = PrayerNotificationScheduler.PRE_FAJR_REQUEST_CODE,
                titleKey = StringKey.PRE_FAJR_NOTIF_TITLE,
                bodyText = PrayerNotificationScheduler.formatPrePrayerMessage(
                    lang = config.language,
                    prayerName = StringKey.PRAYER_FAJR.resolve(config.language),
                    leadMinutes = config.preFajrReminderMinutes
                )
            )
        }
        PrayerNotificationScheduler.rescheduleAllPrayers(appContext)
    }

    private fun handleJumuahEarlyReminder(appContext: Context, dateKeyExtra: String?) {
        val config = AppState.getSavedPrayerConfig(appContext)
        val resolvedDateKey = dateKeyExtra?.takeIf { it.isNotBlank() }
            ?: PrayerNotificationScheduler.formatAlignedDateKey(config)
        if (config.notificationsEnabled &&
            config.jumuahEarlyReminderEnabled &&
            !PrayerNotificationScheduler.wasJumuahEarlyFired(appContext, resolvedDateKey)
        ) {
            PrayerNotificationScheduler.markJumuahEarlyFired(appContext, resolvedDateKey)
            PrayerAlertNotifier.showSpecialReminderNotification(
                context = appContext,
                requestCode = PrayerNotificationScheduler.JUMUAH_EARLY_REQUEST_CODE,
                titleKey = StringKey.JUMUAH_EARLY_NOTIF_TITLE,
                bodyText = StringKey.JUMUAH_EARLY_REMINDER_DESC.resolve(config.language)
            )
        }
        PrayerNotificationScheduler.rescheduleAllPrayers(appContext)
    }

    private fun handleIqamahReminder(
        appContext: Context,
        prayerId: Int,
        dateKeyExtra: String?,
        timeStrExtra: String?
    ) {
        if (prayerId !in PrayerNotificationScheduler.OBLIGATORY_PRAYER_IDS) return
        val config = AppState.getSavedPrayerConfig(appContext)
        val resolvedDateKey = dateKeyExtra?.takeIf { it.isNotBlank() }
            ?: PrayerNotificationScheduler.formatAlignedDateKey(config)
        val resolvedTime = timeStrExtra?.takeIf { it.isNotBlank() } ?: "iqamah"
        if (config.notificationsEnabled &&
            config.iqamahNotificationEnabled &&
            prayerId in config.enabledPrayerIds &&
            !PrayerNotificationScheduler.wasIqamahFired(appContext, resolvedDateKey, prayerId, resolvedTime)
        ) {
            PrayerNotificationScheduler.markIqamahFired(appContext, resolvedDateKey, prayerId, resolvedTime)
            PrayerAlertNotifier.showIqamahNotification(appContext, prayerId)
        }
        PrayerNotificationScheduler.rescheduleAllPrayers(appContext)
    }

    private fun acquireBoundedWakeLock(context: Context): PowerManager.WakeLock? {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return null
            pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKELOCK_TAG).apply {
                setReferenceCounted(false)
                acquire(WAKELOCK_TIMEOUT_MS)
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun releaseWakeLock(wakeLock: PowerManager.WakeLock?) {
        if (wakeLock == null) return
        try {
            if (wakeLock.isHeld) wakeLock.release()
        } catch (_: Throwable) {
        }
    }

    companion object {
        private const val WAKELOCK_TAG = "NoorCompanion:PrayerAlarmWakeLock"
        private const val WAKELOCK_TIMEOUT_MS = 15_000L
        private val alarmScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}

class PrayerBootAndTimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in ALLOWED_ACTIONS) return

        val appContext = context.applicationContext
        // Keep exact alarm re-arming synchronous so Boot/Permission broadcasts never lose alarms
        PrayerNotificationScheduler.rescheduleAllPrayers(appContext)
        if (AppState.isFridayRemindersEnabled(appContext)) {
            FridayReminderScheduler.scheduleFridayReminders(appContext)
        } else {
            FridayReminderScheduler.cancelFridayReminders(appContext)
        }
        val khatmahPlan = KhatmahManager.loadPlan(appContext)
        if (khatmahPlan.reminderEnabled && khatmahPlan.status == KhatmahStatus.ACTIVE) {
            KhatmahManager.scheduleDailyReminder(appContext, khatmahPlan)
        } else {
            KhatmahManager.cancelDailyReminder(appContext)
        }
        DailySunnahReminderManager.rescheduleAll(appContext)
        PrayerWorkScheduler.schedulePeriodicWatchdog(appContext)

        val pendingResult = goAsync()
        if (pendingResult == null) {
            WidgetRefreshCoordinator.requestImmediate(appContext)
        } else {
            receiverScope.launch {
                try {
                    WidgetRefreshCoordinator.requestImmediate(appContext)
                } catch (_: Exception) {
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val ALLOWED_ACTIONS = buildSet {
            add(Intent.ACTION_BOOT_COMPLETED)
            add(Intent.ACTION_LOCKED_BOOT_COMPLETED)
            add("android.intent.action.QUICKBOOT_POWERON")
            add("com.htc.intent.action.QUICKBOOT_POWERON")
            add(Intent.ACTION_TIME_CHANGED)
            add(Intent.ACTION_TIMEZONE_CHANGED)
            add(Intent.ACTION_DATE_CHANGED)
            add(Intent.ACTION_LOCALE_CHANGED)
            add(Intent.ACTION_MY_PACKAGE_REPLACED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
            }
        }
    }
}
