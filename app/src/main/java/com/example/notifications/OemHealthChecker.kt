package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.state.AppState
import java.util.Locale

enum class OemType {
    XIAOMI,
    OPPO_REALME_ONEPLUS,
    HUAWEI_HONOR,
    SAMSUNG,
    VIVO,
    OTHER
}

data class OemHealthStatus(
    val postNotificationsGranted: Boolean,
    val exactAlarmsAllowed: Boolean,
    val batteryOptimizationExempted: Boolean,
    val fullScreenIntentAllowed: Boolean,
    val backgroundDataUnrestricted: Boolean,
    val oemType: OemType,
    val manufacturerLabel: String
) {
    val passedCount: Int
        get() = listOf(
            postNotificationsGranted,
            exactAlarmsAllowed,
            batteryOptimizationExempted,
            fullScreenIntentAllowed,
            backgroundDataUnrestricted
        ).count { it }

    val totalChecksCount: Int = 5

    val allCoreChecksPassed: Boolean
        get() = passedCount == totalChecksCount

    val hasDedicatedAutoStartScreen: Boolean
        get() = oemType != OemType.OTHER
}

object OemHealthChecker {

    fun detectOemType(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty()
    ): OemType {
        val combined = "$manufacturer $brand".lowercase(Locale.ROOT)
        return when {
            "xiaomi" in combined || "redmi" in combined || "poco" in combined -> OemType.XIAOMI
            "oppo" in combined || "realme" in combined || "oneplus" in combined -> OemType.OPPO_REALME_ONEPLUS
            "huawei" in combined || "honor" in combined -> OemType.HUAWEI_HONOR
            "samsung" in combined -> OemType.SAMSUNG
            "vivo" in combined || "iqoo" in combined -> OemType.VIVO
            else -> OemType.OTHER
        }
    }

    fun inspect(context: Context): OemHealthStatus {
        val postNotifications = PrayerNotificationScheduler.hasNotificationPermission(context)
        val exactAlarms = PrayerNotificationScheduler.canScheduleExactAlarms(context)
        val batteryExempted = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)

        val fullScreenAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            try {
                nm?.canUseFullScreenIntent() ?: true
            } catch (_: Exception) {
                true
            }
        } else {
            true
        }

        val backgroundDataUnrestricted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            try {
                cm?.restrictBackgroundStatus != ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED
            } catch (_: Exception) {
                true
            }
        } else {
            true
        }

        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        val label = listOf(manufacturer, model)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
            .ifBlank { "Android" }

        return OemHealthStatus(
            postNotificationsGranted = postNotifications,
            exactAlarmsAllowed = exactAlarms,
            batteryOptimizationExempted = batteryExempted,
            fullScreenIntentAllowed = fullScreenAllowed,
            backgroundDataUnrestricted = backgroundDataUnrestricted,
            oemType = detectOemType(),
            manufacturerLabel = label
        )
    }

    fun openNotificationSettings(context: Context): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            buildAppDetailsIntent(context)
        }
        return launchWithFallback(context, intent)
    }

    fun openExactAlarmSettings(context: Context): Boolean {
        return PrayerNotificationScheduler.openExactAlarmSettings(context)
    }

    fun openBatteryOptimizationSettings(context: Context): Boolean {
        return BatteryOptimizationHelper.openBatteryOptimizationSettings(context)
    }

    fun openFullScreenIntentSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            if (launchSafely(context, intent)) return true
        }
        return openNotificationSettings(context)
    }

    fun openBackgroundDataSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val intent = Intent(Settings.ACTION_IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            if (launchSafely(context, intent)) return true
        }
        return launchSafely(context, buildAppDetailsIntent(context))
    }

    fun openOemAutoStartSettings(context: Context): Boolean {
        val candidates = when (detectOemType()) {
            OemType.XIAOMI -> listOf(
                ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
            )
            OemType.OPPO_REALME_ONEPLUS -> listOf(
                ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
                ComponentName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity"),
                ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
                ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")
            )
            OemType.HUAWEI_HONOR -> listOf(
                ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
                ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
                ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity")
            )
            OemType.VIVO -> listOf(
                ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
                ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")
            )
            OemType.SAMSUNG -> listOf(
                ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity"),
                ComponentName("com.samsung.android.sm", "com.samsung.android.sm.battery.ui.BatteryActivity")
            )
            OemType.OTHER -> emptyList()
        }

        for (component in candidates) {
            val intent = Intent().apply {
                this.component = component
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            if (intent.resolveActivity(context.packageManager) != null && launchSafely(context, intent)) {
                return true
            }
        }
        return launchSafely(context, buildAppDetailsIntent(context))
    }

    fun scheduleFiveSecondTestAdhan(context: Context): Long {
        val appContext = context.applicationContext
        PrayerAlertNotifier.ensureChannel(appContext)
        val triggerAtMillis = System.currentTimeMillis() + 5_000L
        val intent = Intent(appContext, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 3)
            putExtra(
                PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND,
                PrayerNotificationScheduler.KIND_TEST_ADHAN
            )
        }
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            PrayerNotificationScheduler.TEST_ADHAN_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager != null) {
            try {
                if (PrayerNotificationScheduler.canScheduleExactAlarms(appContext)) {
                    val showIntent = PendingIntent.getActivity(
                        appContext,
                        PrayerNotificationScheduler.TEST_ADHAN_REQUEST_CODE + 1,
                        AdhanLockScreenActivity.createIntent(appContext, 3, ""),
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
        return triggerAtMillis
    }

    fun stopTestAdhanPlayback(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            appContext.sendBroadcast(AdhanAudioService.stopBroadcastIntent(appContext, 3))
        }
        runCatching {
            appContext.stopService(Intent(appContext, AdhanAudioService::class.java))
        }
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(AdhanAudioService.ADHAN_SERVICE_NOTIFICATION_ID)
        nm?.cancel(PrayerNotificationScheduler.REQUEST_CODE_BASE + 3)
    }

    private fun buildAppDetailsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    private fun launchWithFallback(context: Context, primary: Intent): Boolean {
        return if (launchSafely(context, primary)) {
            true
        } else {
            launchSafely(context, buildAppDetailsIntent(context))
        }
    }

    private fun launchSafely(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
