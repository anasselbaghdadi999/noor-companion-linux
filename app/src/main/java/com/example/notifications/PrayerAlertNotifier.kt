package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.data.sebha.SebhaVibrationHelper
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.state.PrayerAlertMode

object PrayerAlertNotifier {

    fun ensureChannel(context: Context) {
        createHighImportanceChannel(
            context = context,
            channelId = PrayerNotificationScheduler.CHANNEL_ID,
            nameKey = StringKey.PRAYER_ALERTS_CHANNEL_NAME,
            descKey = StringKey.PRAYER_ALERTS_DESC,
            silentSound = true
        )
    }

    fun ensurePrePrayerChannel(context: Context) {
        createHighImportanceChannel(
            context = context,
            channelId = PrayerNotificationScheduler.PRE_CHANNEL_ID,
            nameKey = StringKey.PRE_PRAYER_CHANNEL_NAME,
            descKey = StringKey.PRE_PRAYER_REMINDER_DESC,
            silentSound = false
        )
    }

    fun ensureIqamahChannel(context: Context) {
        createHighImportanceChannel(
            context = context,
            channelId = PrayerNotificationScheduler.IQAMAH_CHANNEL_ID,
            nameKey = StringKey.IQAMAH_CHANNEL_NAME,
            descKey = StringKey.IQAMAH_REMINDER_DESC,
            silentSound = false
        )
    }

    private fun createHighImportanceChannel(
        context: Context,
        channelId: String,
        nameKey: StringKey,
        descKey: StringKey,
        silentSound: Boolean
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val lang = AppState.getSavedLanguage(context)
        val channel = NotificationChannel(
            channelId,
            nameKey.resolve(lang),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = descKey.resolve(lang)
            enableVibration(true)
            if (silentSound) {
                setSound(null, null)
            }
        }
        manager.createNotificationChannel(channel)
    }

    fun showPrayerNotification(
        context: Context,
        prayerId: Int
    ) {
        if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return
        ensureChannel(context)
        val lang = AppState.getSavedLanguage(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        // Dismiss any active pre-prayer notification once Adhan starts
        try {
            manager.cancel(PrayerNotificationScheduler.PRE_REQUEST_CODE_BASE + prayerId)
        } catch (_: Exception) {
        }

        val prayerName = PrayerNotificationScheduler.prayerNameKeyForId(prayerId).resolve(lang)
        val title = "${StringKey.PRAYER_NOTIF_ADHAN_ONLY_PREFIX.resolve(lang)} $prayerName"
        val alertMode = AppState.getPrayerAlertMode(context)

        val tapPendingIntent = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = context,
            requestCode = PrayerNotificationScheduler.REQUEST_CODE_BASE + prayerId,
            targetScreen = AppScreen.PRAYER_TIMES
        )

        val builder = NotificationCompat.Builder(
            context.applicationContext,
            PrayerNotificationScheduler.CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(title)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)

        var shouldPostStandardNotification = true
        when (alertMode) {
            PrayerAlertMode.FULL_ADHAN, PrayerAlertMode.SHORT_TAKBEER -> {
                builder.setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setSilent(true)
                val fullScreenPending = PendingIntent.getActivity(
                    context.applicationContext,
                    AdhanAudioService.ADHAN_SERVICE_NOTIFICATION_ID + prayerId,
                    AdhanLockScreenActivity.createIntent(context, prayerId, prayerName),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.setFullScreenIntent(fullScreenPending, true)
                val stopPending = PendingIntent.getBroadcast(
                    context.applicationContext,
                    AdhanAudioService.ADHAN_SERVICE_NOTIFICATION_ID + 98,
                    AdhanAudioService.stopBroadcastIntent(context, prayerId),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(0, StringKey.ADHAN_STOP_ACTION.resolve(lang), stopPending)
                shouldPostStandardNotification = AdhanAudioService.startAdhanPlayback(
                    context = context,
                    prayerId = prayerId,
                    prayerName = prayerName,
                    alertMode = alertMode
                )
            }
            PrayerAlertMode.VIBRATION_ONLY -> {
                builder.setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setSound(null)
                    .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
                SebhaVibrationHelper.triggerMilestoneVibration(context)
            }
            PrayerAlertMode.SILENT -> {
                builder.setPriority(NotificationCompat.PRIORITY_LOW)
                    .setSilent(true)
            }
        }

        if (shouldPostStandardNotification) {
            try {
                manager.notify(PrayerNotificationScheduler.REQUEST_CODE_BASE + prayerId, builder.build())
            } catch (_: SecurityException) {
            }
        }
    }

    fun showPrePrayerNotification(
        context: Context,
        prayerId: Int,
        leadMinutes: Int
    ) {
        if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return
        ensurePrePrayerChannel(context)
        val lang = AppState.getSavedLanguage(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val prayerName = PrayerNotificationScheduler.prayerNameKeyForId(prayerId).resolve(lang)
        val title = PrayerNotificationScheduler.formatPrePrayerMessage(
            lang = lang,
            prayerName = prayerName,
            leadMinutes = leadMinutes
        )
        val requestCode = PrayerNotificationScheduler.PRE_REQUEST_CODE_BASE + prayerId
        val tapPendingIntent = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = context,
            requestCode = requestCode,
            targetScreen = AppScreen.PRAYER_TIMES
        )

        val notification = NotificationCompat.Builder(
            context.applicationContext,
            PrayerNotificationScheduler.PRE_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        try {
            manager.notify(requestCode, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showSpecialReminderNotification(
        context: Context,
        requestCode: Int,
        titleKey: StringKey,
        bodyText: String
    ) {
        if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return
        ensurePrePrayerChannel(context)
        val lang = AppState.getSavedLanguage(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val tapPendingIntent = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = context,
            requestCode = requestCode,
            targetScreen = AppScreen.PRAYER_TIMES
        )

        val notification = NotificationCompat.Builder(
            context.applicationContext,
            PrayerNotificationScheduler.PRE_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(titleKey.resolve(lang))
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        try {
            manager.notify(requestCode, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showIqamahNotification(
        context: Context,
        prayerId: Int
    ) {
        if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return
        ensureIqamahChannel(context)
        val lang = AppState.getSavedLanguage(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val prayerName = PrayerNotificationScheduler.prayerNameKeyForId(prayerId).resolve(lang)
        val title = "${StringKey.IQAMAH_NOTIF_TITLE.resolve(lang)} $prayerName"
        val requestCode = PrayerNotificationScheduler.IQAMAH_REQUEST_CODE_BASE + prayerId
        val tapPendingIntent = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = context,
            requestCode = requestCode,
            targetScreen = AppScreen.PRAYER_TIMES
        )

        val notification = NotificationCompat.Builder(
            context.applicationContext,
            PrayerNotificationScheduler.IQAMAH_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(title)
            .setContentText(StringKey.IQAMAH_NOTIF_BODY.resolve(lang))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        try {
            manager.notify(requestCode, notification)
        } catch (_: SecurityException) {
        }
    }
}
