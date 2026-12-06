package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.os.SystemClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.di.AppIntentExtras
import com.example.localization.AppLanguage
import com.example.navigation.AppScreen
import kotlin.math.min

internal object PrayerWidgetRemoteViewsFactory {

    private val COLOR_ORANGE_PROGRESS = Color.parseColor("#FF9100")
    private val COLOR_RED_PROGRESS = Color.parseColor("#FF3B30")
    private val COLOR_TRACK_NORMAL = Color.parseColor("#B0FFFFFF")
    private val COLOR_TRACK_RED = Color.parseColor("#B0FFFFFF")
    private val COLOR_TEXT_NORMAL_SUB = Color.parseColor("#DCE2EC")
    private val COLOR_TEXT_WHITE = Color.parseColor("#FFFFFF")
    private val COLOR_TEXT_RED_ACCENT = Color.parseColor("#FF8A80")

    private val SLOT_LABEL_IDS = intArrayOf(
        R.id.slot_label_0,
        R.id.slot_label_1,
        R.id.slot_label_2,
        R.id.slot_label_3,
        R.id.slot_label_4
    )

    private val SLOT_TIME_IDS = intArrayOf(
        R.id.slot_time_0,
        R.id.slot_time_1,
        R.id.slot_time_2,
        R.id.slot_time_3,
        R.id.slot_time_4
    )

    fun createCircularWidgetBitmap(
        progressFraction: Float,
        sizePx: Int = 260,
        isPostAdhanGrace: Boolean = false
    ): Bitmap {
        val safeSize = sizePx.coerceIn(120, 480)
        val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val strokeWidth = safeSize * 0.042f
        val pad = strokeWidth * 0.85f
        val center = safeSize / 2f
        val radius = center - pad

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#262E3D")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(center, center, radius, fillPaint)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPostAdhanGrace) COLOR_TRACK_RED else COLOR_TRACK_NORMAL
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth * 0.65f
        }
        val arcRect = RectF(pad, pad, safeSize - pad, safeSize - pad)
        canvas.drawOval(arcRect, trackPaint)

        val minFrac = if (isPostAdhanGrace) 0.04f else 0.02f
        val sweepAngle = 360f * progressFraction.coerceIn(minFrac, 1f)
        val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPostAdhanGrace) COLOR_RED_PROGRESS else COLOR_ORANGE_PROGRESS
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(arcRect, -90f, sweepAngle, false, progressPaint)

        return bitmap
    }

    fun buildCircularRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        circularBitmap: Bitmap = createCircularWidgetBitmap(
            progressFraction = snapshot.progressFraction,
            sizePx = computeCircularBitmapSize(null),
            isPostAdhanGrace = snapshot.isPostAdhanGrace
        ),
        options: Bundle? = null
    ): RemoteViews {
        val scale = computeCircularScale(options)
        val views = RemoteViews(context.packageName, R.layout.widget_prayer_circular)
        views.setImageViewBitmap(R.id.widget_circular_ring_image, circularBitmap)
        views.setTextViewText(R.id.widget_hijri_date, snapshot.hijriShortDate)
        val prayerHeadline = if (snapshot.isPostAdhanGrace && snapshot.postAdhanShortLabel.isNotBlank()) {
            "${snapshot.nextPrayerName} • ${snapshot.postAdhanShortLabel}"
        } else {
            snapshot.nextPrayerName
        }
        views.setTextViewText(R.id.widget_next_prayer_name, prayerHeadline)
        views.setTextColor(
            R.id.widget_next_prayer_name,
            if (snapshot.isPostAdhanGrace) COLOR_TEXT_RED_ACCENT else COLOR_TEXT_NORMAL_SUB
        )
        views.setTextViewText(R.id.widget_next_prayer_time, snapshot.nextPrayerTime24)
        views.setTextViewTextSize(R.id.widget_hijri_date, TypedValue.COMPLEX_UNIT_SP, 12f * scale)
        views.setTextViewTextSize(R.id.widget_clock, TypedValue.COMPLEX_UNIT_SP, 34f * scale)
        views.setTextViewTextSize(
            R.id.widget_next_prayer_name,
            TypedValue.COMPLEX_UNIT_SP,
            (if (snapshot.isPostAdhanGrace) 12.5f else 14f) * scale
        )
        views.setTextViewTextSize(R.id.widget_next_prayer_time, TypedValue.COMPLEX_UNIT_SP, 21f * scale)
        val tapIntent = openPrayerTimesPendingIntent(context)
        views.setOnClickPendingIntent(R.id.widget_circular_ring_image, tapIntent)
        views.setOnClickPendingIntent(R.id.widget_root, tapIntent)
        return views
    }

    fun computeCircularBitmapSize(options: Bundle?): Int {
        val scale = computeCircularScale(options)
        return (260f * scale).roundToIntSafe().coerceIn(160, 380)
    }

    private fun Float.roundToIntSafe(): Int = kotlin.math.round(this).toInt()

    fun buildCountdownPillRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        elapsedRealtimeNow: Long = SystemClock.elapsedRealtime(),
        options: Bundle? = null
    ): RemoteViews {
        val scale = computeHorizontalScale(options, baseWidthDp = 260f)
        val views = RemoteViews(context.packageName, R.layout.widget_prayer_countdown_pill)
        applyLayoutDirection(views, snapshot.language)
        views.setTextViewText(R.id.widget_next_prayer_name, snapshot.nextPrayerName)
        views.setTextViewText(R.id.widget_hijri_day, snapshot.hijriDay)
        views.setTextViewText(R.id.widget_hijri_month, snapshot.hijriMonth)
        views.setTextViewText(R.id.widget_hijri_year, snapshot.hijriYear)

        bindProgressBar(views, snapshot)
        if (snapshot.isPostAdhanGrace) {
            views.setChronometerCountDown(R.id.widget_countdown, false)
            views.setChronometer(
                R.id.widget_countdown,
                elapsedRealtimeNow - snapshot.elapsedSinceAdhanMillis,
                formatElapsedChronometerPattern(snapshot),
                true
            )
            views.setTextColor(R.id.widget_countdown, COLOR_TEXT_RED_ACCENT)
        } else {
            views.setChronometerCountDown(R.id.widget_countdown, true)
            views.setChronometer(
                R.id.widget_countdown,
                elapsedRealtimeNow + snapshot.remainingMillis,
                "${snapshot.countdownPrefix} \u2068%s\u2069",
                true
            )
            views.setTextColor(R.id.widget_countdown, COLOR_TEXT_WHITE)
        }

        views.setTextViewTextSize(R.id.widget_countdown, TypedValue.COMPLEX_UNIT_SP, 15f * scale)
        views.setTextViewTextSize(R.id.widget_next_prayer_name, TypedValue.COMPLEX_UNIT_SP, 15f * scale)
        views.setTextViewTextSize(R.id.widget_hijri_day, TypedValue.COMPLEX_UNIT_SP, 12f * scale)
        views.setTextViewTextSize(R.id.widget_hijri_month, TypedValue.COMPLEX_UNIT_SP, 11f * scale)
        views.setTextViewTextSize(R.id.widget_hijri_year, TypedValue.COMPLEX_UNIT_SP, 11f * scale)
        views.setOnClickPendingIntent(R.id.widget_root, openPrayerTimesPendingIntent(context))
        return views
    }

    fun buildStripRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        elapsedRealtimeNow: Long = SystemClock.elapsedRealtime(),
        options: Bundle? = null
    ): RemoteViews {
        val scale = computeHorizontalScale(options, baseWidthDp = 260f)
        val views = RemoteViews(context.packageName, R.layout.widget_prayer_strip)
        applyLayoutDirection(views, snapshot.language)
        views.setTextViewText(R.id.widget_hijri_date, snapshot.hijriShortDate)
        if (snapshot.isPostAdhanGrace) {
            views.setChronometerCountDown(R.id.widget_countdown, false)
            views.setChronometer(
                R.id.widget_countdown,
                elapsedRealtimeNow - snapshot.elapsedSinceAdhanMillis,
                formatStripElapsedPattern(snapshot),
                true
            )
            views.setTextColor(R.id.widget_countdown, COLOR_TEXT_RED_ACCENT)
        } else {
            views.setChronometerCountDown(R.id.widget_countdown, true)
            views.setChronometer(
                R.id.widget_countdown,
                elapsedRealtimeNow + snapshot.remainingMillis,
                "${snapshot.nextPrayerName} ${snapshot.countdownPrefix} \u2068%s\u2069",
                true
            )
            views.setTextColor(R.id.widget_countdown, COLOR_TEXT_WHITE)
        }
        views.setTextViewTextSize(R.id.widget_hijri_date, TypedValue.COMPLEX_UNIT_SP, 11.5f * scale)
        views.setTextViewTextSize(R.id.widget_countdown, TypedValue.COMPLEX_UNIT_SP, 11.5f * scale)
        bindFivePrayerSlots(views, snapshot.orderedFivePrayers, scale, snapshot.isPostAdhanGrace)
        views.setOnClickPendingIntent(R.id.widget_root, openPrayerTimesPendingIntent(context))
        return views
    }

    fun buildFullRemoteViews(
        context: Context,
        snapshot: PrayerWidgetSnapshot,
        elapsedRealtimeNow: Long = SystemClock.elapsedRealtime(),
        options: Bundle? = null
    ): RemoteViews {
        val scale = computeHorizontalScale(options, baseWidthDp = 290f)
        val views = RemoteViews(context.packageName, R.layout.widget_prayer_full)
        applyLayoutDirection(views, snapshot.language)
        views.setTextViewText(R.id.widget_city_name, snapshot.cityDisplay)
        views.setTextViewText(R.id.widget_hijri_full_date, snapshot.hijriFullDate)
        if (snapshot.gregorianDate.isNotBlank()) {
            views.setViewVisibility(R.id.widget_gregorian_date, View.VISIBLE)
            views.setTextViewText(R.id.widget_gregorian_date, snapshot.gregorianDate)
            views.setTextViewTextSize(R.id.widget_gregorian_date, TypedValue.COMPLEX_UNIT_SP, 10f * scale)
        } else {
            views.setViewVisibility(R.id.widget_gregorian_date, View.GONE)
        }
        views.setTextViewText(R.id.widget_next_prayer_name, snapshot.nextPrayerName)

        bindProgressBar(views, snapshot)
        if (snapshot.isPostAdhanGrace) {
            views.setChronometerCountDown(R.id.widget_countdown, false)
            views.setChronometer(
                R.id.widget_countdown,
                elapsedRealtimeNow - snapshot.elapsedSinceAdhanMillis,
                formatElapsedChronometerPattern(snapshot),
                true
            )
            views.setTextColor(R.id.widget_countdown, COLOR_TEXT_RED_ACCENT)
        } else {
            views.setChronometerCountDown(R.id.widget_countdown, true)
            views.setChronometer(
                R.id.widget_countdown,
                elapsedRealtimeNow + snapshot.remainingMillis,
                "${snapshot.countdownPrefix} \u2068%s\u2069",
                true
            )
            views.setTextColor(R.id.widget_countdown, COLOR_TEXT_WHITE)
        }

        views.setTextViewTextSize(R.id.widget_city_name, TypedValue.COMPLEX_UNIT_SP, 12f * scale)
        views.setTextViewTextSize(R.id.widget_hijri_full_date, TypedValue.COMPLEX_UNIT_SP, 11.5f * scale)
        views.setTextViewTextSize(R.id.widget_next_prayer_name, TypedValue.COMPLEX_UNIT_SP, 15f * scale)
        views.setTextViewTextSize(R.id.widget_countdown, TypedValue.COMPLEX_UNIT_SP, 16f * scale)
        bindFivePrayerSlots(views, snapshot.orderedFivePrayers, scale, snapshot.isPostAdhanGrace)
        views.setOnClickPendingIntent(R.id.widget_root, openPrayerTimesPendingIntent(context))
        return views
    }

    private fun applyLayoutDirection(views: RemoteViews, language: AppLanguage) {
        val dir = if (language.isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        views.setInt(R.id.widget_root, "setLayoutDirection", dir)
    }

    private fun bindProgressBar(views: RemoteViews, snapshot: PrayerWidgetSnapshot) {
        val useRtl = snapshot.language.isRtl
        val isRed = snapshot.isPostAdhanGrace
        val activeId = when {
            isRed && useRtl -> R.id.widget_progress_red_rtl
            isRed -> R.id.widget_progress_red
            useRtl -> R.id.widget_progress_rtl
            else -> R.id.widget_progress
        }
        val allIds = intArrayOf(
            R.id.widget_progress,
            R.id.widget_progress_rtl,
            R.id.widget_progress_red,
            R.id.widget_progress_red_rtl
        )
        for (id in allIds) {
            val isActive = id == activeId
            views.setViewVisibility(id, if (isActive) View.VISIBLE else View.GONE)
            if (isActive || id == R.id.widget_progress) {
                views.setProgressBar(id, 100, snapshot.progressPercent, false)
            }
        }
    }

    private fun formatElapsedChronometerPattern(snapshot: PrayerWidgetSnapshot): String {
        return when (snapshot.language) {
            AppLanguage.ENGLISH -> "\u2068%s\u2069 ${snapshot.countdownPrefix}"
            AppLanguage.ARABIC, AppLanguage.FRENCH -> "${snapshot.countdownPrefix} \u2068%s\u2069"
        }
    }

    private fun formatStripElapsedPattern(snapshot: PrayerWidgetSnapshot): String {
        return when (snapshot.language) {
            AppLanguage.ENGLISH -> "${snapshot.nextPrayerName} \u2068%s\u2069 ${snapshot.countdownPrefix}"
            AppLanguage.FRENCH -> "${snapshot.nextPrayerName} il y a \u2068%s\u2069"
            AppLanguage.ARABIC -> "${snapshot.nextPrayerName} ${snapshot.countdownPrefix} \u2068%s\u2069"
        }
    }

    private fun computeCircularScale(options: Bundle?): Float {
        if (options == null) return 1f
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        val minDim = min(
            if (minW > 0) minW else 180,
            if (minH > 0) minH else 180
        )
        return (minDim / 180f).coerceIn(0.75f, 1.45f)
    }

    private fun computeHorizontalScale(options: Bundle?, baseWidthDp: Float): Float {
        if (options == null) return 1f
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        if (minW <= 0) return 1f
        return (minW / baseWidthDp).coerceIn(0.68f, 1.35f)
    }

    private fun bindFivePrayerSlots(
        views: RemoteViews,
        slots: List<WidgetPrayerSlot>,
        scale: Float,
        isPostAdhanGrace: Boolean
    ) {
        val activeHighlightBg = if (isPostAdhanGrace) {
            R.drawable.widget_pill_red_bg
        } else {
            R.drawable.widget_pill_orange_bg
        }
        val slotTextScale = scale.coerceAtLeast(0.84f)
        slots.take(5).forEachIndexed { index, slot ->
            val labelId = SLOT_LABEL_IDS[index]
            val timeId = SLOT_TIME_IDS[index]
            views.setTextViewText(labelId, slot.label)
            views.setTextViewText(timeId, slot.time24)
            views.setTextViewTextSize(labelId, TypedValue.COMPLEX_UNIT_SP, 11f * slotTextScale)
            views.setTextViewTextSize(timeId, TypedValue.COMPLEX_UNIT_SP, 12f * slotTextScale)
            views.setInt(
                timeId,
                "setBackgroundResource",
                if (slot.isNext) activeHighlightBg else 0
            )
        }
    }

    private fun openPrayerTimesPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context.applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AppIntentExtras.EXTRA_TARGET_SCREEN, AppScreen.PRAYER_TIMES.name)
        }
        return PendingIntent.getActivity(
            context.applicationContext,
            PrayerWidgetUpdater.ROLLOVER_REQUEST_CODE + 1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
