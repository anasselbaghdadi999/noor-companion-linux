package com.example.widgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.quran.Ayah
import com.example.data.quran.QuranRepository
import com.example.di.AppIntentExtras
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.min

object DailyVerseWidgetUpdater {
    private const val TAG = "DailyVerseWidgetUpdater"
    private const val MIDNIGHT_REQUEST_CODE = 8520

    fun buildDailyVerseRemoteViews(
        context: Context,
        ayah: Ayah = QuranRepository.getDailyAyah(),
        language: AppLanguage = AppState.getSavedLanguage(context),
        options: Bundle? = null
    ): RemoteViews {
        val scale = computeScale(options)
        val views = RemoteViews(context.packageName, R.layout.widget_daily_verse)
        views.setInt(
            R.id.widget_root,
            "setLayoutDirection",
            if (language.isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        )
        views.setTextViewText(R.id.daily_verse_widget_header, StringKey.DAILY_VERSE.resolve(language))
        views.setTextViewText(R.id.daily_verse_widget_arabic, ayah.arabicText)

        val footerText = when (language) {
            AppLanguage.ARABIC -> "${ayah.surahArabicName} • ${StringKey.AYAH_LABEL.resolve(language)} ${ayah.ayahNumber}"
            AppLanguage.ENGLISH -> "${ayah.surahEnglishName} (${ayah.surahNumber}:${ayah.ayahNumber})"
            AppLanguage.FRENCH -> "${ayah.surahFrenchName} (${ayah.surahNumber}:${ayah.ayahNumber})"
        }
        views.setTextViewText(R.id.daily_verse_widget_translation, footerText)
        views.setTextViewTextSize(R.id.daily_verse_widget_header, TypedValue.COMPLEX_UNIT_SP, 12f * scale)
        views.setTextViewTextSize(R.id.daily_verse_widget_arabic, TypedValue.COMPLEX_UNIT_SP, 16f * scale)
        views.setTextViewTextSize(R.id.daily_verse_widget_translation, TypedValue.COMPLEX_UNIT_SP, 11.5f * scale)

        val tapIntent = Intent(context.applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AppIntentExtras.EXTRA_OPEN_SURAH_NUMBER, ayah.surahNumber)
        }
        val tapPi = PendingIntent.getActivity(
            context.applicationContext,
            MIDNIGHT_REQUEST_CODE + 1,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, tapPi)
        return views
    }

    private fun computeScale(options: Bundle?): Float {
        if (options == null) return 1f
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        val widthScale = if (minW > 0) minW / 270f else 1f
        val heightScale = if (minH > 0) minH / 116f else 1f
        return min(widthScale, heightScale).coerceIn(0.72f, 1.30f)
    }

    fun updateAllWidgets(
        context: Context,
        calendar: Calendar = Calendar.getInstance()
    ) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(appContext, DailyVerseWidgetProvider::class.java))
        if (ids.isEmpty()) {
            cancelMidnightRefresh(appContext)
            return
        }
        val ayah = QuranRepository.getDailyAyah(calendar, appContext)
        val language = AppState.getSavedLanguage(appContext)
        ids.forEach { id ->
            try {
                val opts = manager.getAppWidgetOptions(id)
                val views = buildDailyVerseRemoteViews(appContext, ayah, language, opts)
                manager.updateAppWidget(id, views)
            } catch (e: Exception) {
                Log.w(TAG, "Failed updating daily verse widget $id: ${e.message}")
            }
        }
        scheduleMidnightRefresh(appContext, calendar)
    }

    internal fun scheduleMidnightRefresh(
        context: Context,
        now: Calendar = Calendar.getInstance()
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nextMidnight = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val pi = midnightPendingIntent(context)
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMidnight.timeInMillis, pi)
        } catch (e: Exception) {
            Log.w(TAG, "Failed scheduling midnight refresh for daily verse widget: ${e.message}")
        }
    }

    internal fun cancelMidnightRefresh(context: Context) {
        val appCtx = context.applicationContext
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            val existing = PendingIntent.getBroadcast(
                appCtx,
                MIDNIGHT_REQUEST_CODE,
                Intent(appCtx, DailyVerseWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                },
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existing != null) {
                alarmManager.cancel(existing)
                existing.cancel()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed cancelling midnight refresh: ${e.message}")
        }
    }

    private fun midnightPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context.applicationContext, DailyVerseWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        }
        return PendingIntent.getBroadcast(
            context.applicationContext,
            MIDNIGHT_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class DailyVerseWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgetsAsync(context, appWidgetManager, appWidgetIds, overrideOptions = null)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        updateWidgetsAsync(context, appWidgetManager, intArrayOf(appWidgetId), overrideOptions = newOptions)
    }

    private fun updateWidgetsAsync(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        overrideOptions: Bundle?
    ) {
        if (appWidgetIds.isEmpty()) return
        val appContext = context.applicationContext
        val idsCopy = appWidgetIds.copyOf()
        val optsCopy = overrideOptions?.let { Bundle(it) }
        val pendingResult = goAsync()

        fun perform() {
            val now = Calendar.getInstance()
            val ayah = QuranRepository.getDailyAyah(now, appContext)
            val language = AppState.getSavedLanguage(appContext)
            idsCopy.forEach { id ->
                try {
                    val opts = optsCopy ?: appWidgetManager.getAppWidgetOptions(id)
                    val views = DailyVerseWidgetUpdater.buildDailyVerseRemoteViews(appContext, ayah, language, opts)
                    appWidgetManager.updateAppWidget(id, views)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed async update for daily verse widget $id: ${e.message}")
                }
            }
            DailyVerseWidgetUpdater.scheduleMidnightRefresh(appContext, now)
        }

        if (pendingResult == null) {
            try {
                perform()
            } catch (e: Exception) {
                Log.w(TAG, "Sync daily verse widget update error: ${e.message}")
            }
        } else {
            workerScope.launch {
                try {
                    perform()
                } catch (e: Exception) {
                    Log.w(TAG, "Async daily verse widget update error: ${e.message}")
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    override fun onDisabled(context: Context) {
        DailyVerseWidgetUpdater.cancelMidnightRefresh(context)
    }

    companion object {
        private const val TAG = "DailyVerseWidgetProvider"
        private val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
