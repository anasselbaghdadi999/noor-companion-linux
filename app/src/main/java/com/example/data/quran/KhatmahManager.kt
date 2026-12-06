package com.example.data.quran

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.di.AppContainer
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.notifications.AlarmSchedulingCompat
import com.example.notifications.PrayerNotificationScheduler
import com.example.state.AppState
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

enum class KhatmahStatus {
    ACTIVE,
    COMPLETED
}

@Immutable
data class KhatmahPlan(
    val targetDays: Int = 30,
    val startDateMillis: Long = System.currentTimeMillis(),
    val currentPage: Int = 1,
    val completedPortionsCount: Int = 0,
    val status: KhatmahStatus = KhatmahStatus.ACTIVE,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0
) {
    val safeCurrentPage: Int
        get() = currentPage.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)

    val progressFraction: Float
        get() = if (status == KhatmahStatus.COMPLETED) {
            1f
        } else {
            ((safeCurrentPage - 1).toFloat() / KhatmahManager.TOTAL_MUSHAF_PAGES.toFloat()).coerceIn(0f, 1f)
        }

    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int {
        val elapsedDays = TimeUnit.MILLISECONDS.toDays((nowMillis - startDateMillis).coerceAtLeast(0L)).toInt()
        return (targetDays - elapsedDays).coerceAtLeast(1)
    }

    fun dailyRequiredPages(nowMillis: Long = System.currentTimeMillis()): Int {
        if (status == KhatmahStatus.COMPLETED) return 0
        val remainingPages = (KhatmahManager.TOTAL_MUSHAF_PAGES - safeCurrentPage + 1).coerceAtLeast(1)
        val remDays = remainingDays(nowMillis)
        return ceil(remainingPages.toDouble() / remDays.toDouble()).toInt().coerceAtLeast(1)
    }

    fun targetEndPageToday(nowMillis: Long = System.currentTimeMillis()): Int {
        val portion = dailyRequiredPages(nowMillis)
        return (safeCurrentPage + portion - 1).coerceAtMost(KhatmahManager.TOTAL_MUSHAF_PAGES)
    }
}

object KhatmahManager {
    const val TOTAL_MUSHAF_PAGES = 604
    const val KHATMAH_CHANNEL_ID = "khatmah_daily_reminders"
    const val KHATMAH_REMINDER_REQUEST_CODE = 7801

    private const val KEY_EXISTS = "khatmah_plan_exists"
    private const val KEY_TARGET_DAYS = "khatmah_target_days"
    private const val KEY_START_MILLIS = "khatmah_start_millis"
    private const val KEY_CURRENT_PAGE = "khatmah_current_page"
    private const val KEY_COMPLETED_PORTIONS = "khatmah_completed_portions"
    private const val KEY_STATUS = "khatmah_status"
    private const val KEY_REMINDER_ENABLED = "khatmah_reminder_enabled"
    private const val KEY_REMINDER_HOUR = "khatmah_reminder_hour"
    private const val KEY_REMINDER_MINUTE = "khatmah_reminder_minute"

    // Standard Madinah Mushaf 604-page start page per Surah (index 0 = Surah 1)
    val SURAH_START_PAGES: List<Int> = listOf(
        1, 2, 50, 77, 106, 128, 151, 177, 187, 208,
        221, 235, 249, 255, 262, 267, 282, 293, 305, 312,
        322, 332, 342, 350, 359, 367, 377, 385, 396, 404,
        411, 415, 418, 428, 434, 440, 446, 453, 458, 467,
        477, 483, 489, 496, 499, 502, 507, 511, 515, 518,
        520, 523, 526, 528, 531, 534, 537, 542, 545, 549,
        551, 553, 554, 556, 558, 560, 562, 564, 566, 568,
        570, 572, 574, 575, 577, 578, 580, 582, 583, 585,
        586, 587, 587, 589, 590, 591, 591, 592, 593, 594,
        595, 595, 596, 596, 597, 597, 598, 598, 599, 599,
        600, 600, 601, 601, 601, 602, 602, 602, 603, 603,
        603, 604, 604, 604
    )

    fun startPageForSurah(surahNumber: Int): Int {
        return SURAH_START_PAGES.getOrElse((surahNumber - 1).coerceIn(0, 113)) { 1 }
    }

    fun surahNumberForPage(page: Int): Int {
        val safePage = page.coerceIn(1, TOTAL_MUSHAF_PAGES)
        var result = 1
        for (i in SURAH_START_PAGES.indices) {
            if (SURAH_START_PAGES[i] <= safePage) {
                result = i + 1
            } else {
                break
            }
        }
        return result
    }

    fun loadPlan(context: Context): KhatmahPlan {
        return AppContainer.getInstance(context).settingsRepository.loadKhatmahPlan()
    }

    fun savePlan(context: Context, plan: KhatmahPlan) {
        AppContainer.getInstance(context).settingsRepository.saveKhatmahPlan(plan)
    }

    fun startNewPlan(
        context: Context,
        targetDays: Int,
        startPage: Int = 1,
        reminderEnabled: Boolean = false,
        reminderHour: Int = 20,
        reminderMinute: Int = 0
    ): KhatmahPlan {
        val plan = buildNewPlan(targetDays, startPage, reminderEnabled, reminderHour, reminderMinute)
        savePlan(context, plan)
        return plan
    }

    fun markTodayPortionComplete(
        context: Context,
        plan: KhatmahPlan,
        nowMillis: Long = System.currentTimeMillis()
    ): KhatmahPlan {
        val updated = advancePortion(plan, nowMillis)
        if (updated !== plan) savePlan(context, updated)
        return updated
    }

    fun syncPageFromReader(
        context: Context,
        page: Int,
        autoSyncEnabled: Boolean
    ): KhatmahPlan? {
        if (!autoSyncEnabled) return null
        val safePage = page.coerceIn(1, TOTAL_MUSHAF_PAGES)
        val current = loadPlan(context)
        if (current.status == KhatmahStatus.COMPLETED || current.safeCurrentPage == safePage) {
            return current
        }
        val updated = current.copy(currentPage = safePage, status = KhatmahStatus.ACTIVE)
        savePlan(context, updated)
        return updated
    }

    fun jumpToPage(context: Context, plan: KhatmahPlan, page: Int): KhatmahPlan {
        val updated = applyJumpToPage(plan, page)
        savePlan(context, updated)
        return updated
    }

    fun loadPlan(prefs: SharedPreferences): KhatmahPlan {
        if (!prefs.getBoolean(KEY_EXISTS, false)) {
            return KhatmahPlan()
        }
        val statusName = prefs.getString(KEY_STATUS, KhatmahStatus.ACTIVE.name)
        val status = KhatmahStatus.entries.find { it.name == statusName } ?: KhatmahStatus.ACTIVE
        return KhatmahPlan(
            targetDays = prefs.getInt(KEY_TARGET_DAYS, 30).coerceIn(1, 365),
            startDateMillis = prefs.getLong(KEY_START_MILLIS, System.currentTimeMillis()),
            currentPage = prefs.getInt(KEY_CURRENT_PAGE, 1).coerceIn(1, TOTAL_MUSHAF_PAGES),
            completedPortionsCount = prefs.getInt(KEY_COMPLETED_PORTIONS, 0).coerceAtLeast(0),
            status = status,
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false),
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 20).coerceIn(0, 23),
            reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59)
        )
    }

    fun savePlan(prefs: SharedPreferences, plan: KhatmahPlan) {
        prefs.edit()
            .putBoolean(KEY_EXISTS, true)
            .putInt(KEY_TARGET_DAYS, plan.targetDays.coerceIn(1, 365))
            .putLong(KEY_START_MILLIS, plan.startDateMillis)
            .putInt(KEY_CURRENT_PAGE, plan.currentPage.coerceIn(1, TOTAL_MUSHAF_PAGES))
            .putInt(KEY_COMPLETED_PORTIONS, plan.completedPortionsCount.coerceAtLeast(0))
            .putString(KEY_STATUS, plan.status.name)
            .putBoolean(KEY_REMINDER_ENABLED, plan.reminderEnabled)
            .putInt(KEY_REMINDER_HOUR, plan.reminderHour.coerceIn(0, 23))
            .putInt(KEY_REMINDER_MINUTE, plan.reminderMinute.coerceIn(0, 59))
            .apply()
    }

    fun startNewPlan(
        prefs: SharedPreferences,
        targetDays: Int,
        startPage: Int = 1,
        reminderEnabled: Boolean = false,
        reminderHour: Int = 20,
        reminderMinute: Int = 0
    ): KhatmahPlan {
        val plan = buildNewPlan(targetDays, startPage, reminderEnabled, reminderHour, reminderMinute)
        savePlan(prefs, plan)
        return plan
    }

    fun markTodayPortionComplete(
        prefs: SharedPreferences,
        plan: KhatmahPlan,
        nowMillis: Long = System.currentTimeMillis()
    ): KhatmahPlan {
        val updated = advancePortion(plan, nowMillis)
        if (updated !== plan) savePlan(prefs, updated)
        return updated
    }

    fun juzForPage(page: Int): Int = MushafPageMapper.juzForPage(page)

    fun startPageForJuz(juzNumber: Int): Int = MushafPageMapper.startPageForJuz(juzNumber)

    fun syncPageFromReader(
        prefs: SharedPreferences,
        page: Int,
        autoSyncEnabled: Boolean
    ): KhatmahPlan? {
        if (!autoSyncEnabled) return null
        val safePage = page.coerceIn(1, TOTAL_MUSHAF_PAGES)
        val current = loadPlan(prefs)
        if (current.status == KhatmahStatus.COMPLETED || current.safeCurrentPage == safePage) {
            return current
        }
        val updated = current.copy(currentPage = safePage, status = KhatmahStatus.ACTIVE)
        savePlan(prefs, updated)
        return updated
    }

    fun jumpToPage(prefs: SharedPreferences, plan: KhatmahPlan, page: Int): KhatmahPlan {
        val updated = applyJumpToPage(plan, page)
        savePlan(prefs, updated)
        return updated
    }

    private fun buildNewPlan(
        targetDays: Int,
        startPage: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): KhatmahPlan = KhatmahPlan(
        targetDays = targetDays.coerceIn(1, 365),
        startDateMillis = System.currentTimeMillis(),
        currentPage = startPage.coerceIn(1, TOTAL_MUSHAF_PAGES),
        completedPortionsCount = 0,
        status = KhatmahStatus.ACTIVE,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour.coerceIn(0, 23),
        reminderMinute = reminderMinute.coerceIn(0, 59)
    )

    private fun advancePortion(plan: KhatmahPlan, nowMillis: Long): KhatmahPlan {
        if (plan.status == KhatmahStatus.COMPLETED) return plan
        val portion = plan.dailyRequiredPages(nowMillis)
        val rawNextPage = plan.safeCurrentPage + portion
        return if (rawNextPage > TOTAL_MUSHAF_PAGES) {
            plan.copy(
                currentPage = TOTAL_MUSHAF_PAGES,
                completedPortionsCount = plan.completedPortionsCount + 1,
                status = KhatmahStatus.COMPLETED
            )
        } else {
            plan.copy(
                currentPage = rawNextPage,
                completedPortionsCount = plan.completedPortionsCount + 1,
                status = KhatmahStatus.ACTIVE
            )
        }
    }

    private fun applyJumpToPage(plan: KhatmahPlan, page: Int): KhatmahPlan {
        val safePage = page.coerceIn(1, TOTAL_MUSHAF_PAGES)
        return plan.copy(
            currentPage = safePage,
            status = if (safePage >= TOTAL_MUSHAF_PAGES && plan.status == KhatmahStatus.COMPLETED) {
                KhatmahStatus.COMPLETED
            } else {
                KhatmahStatus.ACTIVE
            }
        )
    }

    fun scheduleDailyReminder(context: Context, plan: KhatmahPlan) {
        val appCtx = context.applicationContext
        cancelDailyReminder(appCtx)
        if (!plan.reminderEnabled || plan.status == KhatmahStatus.COMPLETED) return

        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, plan.reminderHour.coerceIn(0, 23))
            set(Calendar.MINUTE, plan.reminderMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        AlarmSchedulingCompat.scheduleExactOrInexact(
            context = appCtx,
            alarmManager = alarmManager,
            triggerAtMillis = triggerCal.timeInMillis,
            pendingIntent = createPendingIntent(appCtx)
        )
    }

    fun cancelDailyReminder(context: Context) {
        val appCtx = context.applicationContext
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            AlarmSchedulingCompat.cancelBroadcastIfExists(
                appCtx, alarmManager, KHATMAH_REMINDER_REQUEST_CODE, KhatmahReminderReceiver::class.java
            )
        } catch (_: Exception) {
        }
    }

    private fun createPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context.applicationContext, KhatmahReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context.applicationContext,
            KHATMAH_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun ensureChannel(context: Context) {
        val appCtx = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val lang = AppState.getSavedLanguage(appCtx)
            val channel = NotificationChannel(
                KHATMAH_CHANNEL_ID,
                StringKey.TITLE_KHATMAH.resolve(lang),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
    }
}

class KhatmahReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appCtx = context.applicationContext
        val plan = KhatmahManager.loadPlan(appCtx)
        if (!plan.reminderEnabled || plan.status == KhatmahStatus.COMPLETED) return
        if (!PrayerNotificationScheduler.hasNotificationPermission(appCtx)) return

        KhatmahManager.ensureChannel(appCtx)
        val lang = AppState.getSavedLanguage(appCtx)
        val manager = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val tapPi = AlarmSchedulingCompat.buildScreenTapPendingIntent(
            context = appCtx,
            requestCode = KhatmahManager.KHATMAH_REMINDER_REQUEST_CODE,
            targetScreen = AppScreen.KHATMAH
        )

        val notification = NotificationCompat.Builder(appCtx, KhatmahManager.KHATMAH_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle(StringKey.KHATMAH_REMINDER_TITLE.resolve(lang))
            .setContentText(
                "${StringKey.KHATMAH_REMINDER_BODY.resolve(lang)} (${plan.dailyRequiredPages()} ${StringKey.KHATMAH_PAGES_UNIT.resolve(lang)})"
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(tapPi)
            .build()

        try {
            manager.notify(KhatmahManager.KHATMAH_REMINDER_REQUEST_CODE, notification)
        } catch (_: SecurityException) {
        }
        KhatmahManager.scheduleDailyReminder(appCtx, plan)
    }
}
