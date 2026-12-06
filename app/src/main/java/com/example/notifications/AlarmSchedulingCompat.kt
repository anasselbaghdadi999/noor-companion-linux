package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerItem
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.prayer.PrayerTimesRepository
import com.example.di.AppIntentExtras
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.SavedPrayerConfig
import java.util.Calendar
import java.util.Locale

data class ScheduledPrayerAlarm(
    val prayerId: Int,
    val nameKey: StringKey,
    val triggerAtMillis: Long,
    val formattedTime24: String,
    val dateKey: String,
    val cityName: String,
    val isTomorrow: Boolean
)

data class ScheduledPrePrayerAlarm(
    val prayerId: Int,
    val nameKey: StringKey,
    val leadMinutes: Int,
    val triggerAtMillis: Long,
    val prayerTriggerAtMillis: Long,
    val formattedTime24: String,
    val dateKey: String,
    val isTomorrow: Boolean
)

/**
 * Shared alarm-scheduling, permission-checking, PendingIntent construction,
 * and offline-verified prayer schedule lookup helpers across all reminder schedulers.
 */
internal object AlarmSchedulingCompat {

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun buildExactAlarmSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    fun openExactAlarmSettings(context: Context): Boolean {
        val exactIntent = buildExactAlarmSettingsIntent(context)
        if (exactIntent != null) {
            try {
                context.startActivity(exactIntent)
                return true
            } catch (_: Exception) {
            }
        }
        return try {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun scheduleAlarmClockOrExact(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        showRequestCode: Int
    ) {
        try {
            if (canScheduleExactAlarms(context)) {
                val showIntent = PendingIntent.getActivity(
                    context.applicationContext,
                    showRequestCode,
                    Intent(context.applicationContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(AppIntentExtras.EXTRA_TARGET_SCREEN, AppScreen.PRAYER_TIMES.name)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun scheduleExactOrInexact(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun <T : BroadcastReceiver> cancelBroadcastIfExists(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        receiverClass: Class<T>
    ) {
        val appCtx = context.applicationContext
        val existing = PendingIntent.getBroadcast(
            appCtx,
            requestCode,
            Intent(appCtx, receiverClass),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(existing)
        existing.cancel()
    }

    fun buildScreenTapPendingIntent(
        context: Context,
        requestCode: Int,
        targetScreen: AppScreen,
        surahToOpen: Int? = null
    ): PendingIntent {
        val appCtx = context.applicationContext
        val tapIntent = Intent(appCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AppIntentExtras.EXTRA_TARGET_SCREEN, targetScreen.name)
            if (surahToOpen != null) {
                putExtra(AppIntentExtras.EXTRA_OPEN_SURAH_NUMBER, surahToOpen)
            }
        }
        return PendingIntent.getActivity(
            appCtx,
            requestCode,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun alignedCalendar(config: SavedPrayerConfig, baseCalendar: Calendar): Calendar {
        val cleanTz = config.timeZoneId.trim()
        if (cleanTz.isEmpty()) return baseCalendar
        return (baseCalendar.clone() as Calendar).apply {
            timeZone = PrayerTimesRepository.resolveTimeZone(cleanTz)
        }
    }

    fun formatDateKey(calendar: Calendar): String {
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun effectiveCityName(config: SavedPrayerConfig): String {
        return config.cityName.ifBlank {
            StringKey.DEFAULT_CITY_CASABLANCA.resolve(config.language)
        }
    }

    fun loadScheduleForDay(
        context: Context,
        config: SavedPrayerConfig,
        dayCalendar: Calendar,
        effectiveCity: String = effectiveCityName(config)
    ): DailyPrayerSchedule {
        return PrayerTimesRepository.getCachedVerifiedScheduleForDate(
            context = context,
            latitude = config.latitude,
            longitude = config.longitude,
            cityName = effectiveCity,
            methodId = config.methodId,
            asrHanafi = config.asrHanafi,
            language = config.language,
            calendar = dayCalendar,
            hijriDayOffset = config.hijriDayOffset,
            timeZoneId = config.timeZoneId,
            highLatitudeRule = config.highLatitudeRule,
            manualOffsets = config.manualOffsets
        ) ?: PrayerTimesCalculator.calculateSchedule(
            latitude = config.latitude,
            longitude = config.longitude,
            cityName = effectiveCity,
            methodId = config.methodId,
            asrHanafi = config.asrHanafi,
            language = config.language,
            calendar = dayCalendar,
            timeZone = dayCalendar.timeZone,
            hijriDayOffset = config.hijriDayOffset,
            highLatitudeRule = config.highLatitudeRule,
            manualOffsets = config.manualOffsets
        )
    }

    fun prayerItemTriggerMillis(
        baseDay: Calendar,
        item: PrayerItem,
        zeroSeconds: Boolean = false
    ): Long {
        return (baseDay.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, item.hour24)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, if (zeroSeconds) 0 else item.second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
