package com.example.widgets

import android.content.Context
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.HijriCalendarConverter
import com.example.data.prayer.PrayerItem
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.prayer.PrayerTimesRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.state.SavedPrayerConfig
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

internal object PrayerWidgetSnapshotCalculator {

    private val widgetDateFormatCache = ThreadLocal.withInitial {
        HashMap<String, SimpleDateFormat>(4)
    }

    fun computeSnapshot(
        context: Context,
        nowCalendar: Calendar = Calendar.getInstance()
    ): PrayerWidgetSnapshot {
        val config = AppState.getSavedPrayerConfig(context)
        val lang = config.language
        val alignedNow = if (config.timeZoneId.isNotBlank()) {
            (nowCalendar.clone() as Calendar).apply {
                timeZone = PrayerTimesRepository.resolveTimeZone(config.timeZoneId)
            }
        } else {
            nowCalendar
        }
        val rawCity = config.cityName.ifBlank {
            StringKey.DEFAULT_CITY_CASABLANCA.resolve(lang)
        }
        val compactCity = rawCity
            .substringBefore("،")
            .substringBefore(",")
            .trim()
            .ifBlank { rawCity }

        val yesterdayCal = (alignedNow.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val tomorrowCal = (alignedNow.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val todaySchedule = loadDaySchedule(context, config, rawCity, alignedNow)
        val yesterdaySchedule = loadDaySchedule(context, config, rawCity, yesterdayCal)
        val tomorrowSchedule = loadDaySchedule(context, config, rawCity, tomorrowCal)

        val todayObligatory = todaySchedule.prayers.filter { it.isObligatory }
            .ifEmpty { todaySchedule.prayers }
        val yesterdayObligatory = yesterdaySchedule.prayers.filter { it.isObligatory }
            .ifEmpty { yesterdaySchedule.prayers }
        val tomorrowObligatory = tomorrowSchedule.prayers.filter { it.isObligatory }
            .ifEmpty { tomorrowSchedule.prayers }
        val nowMs = alignedNow.timeInMillis

        var nextPrayer: PrayerItem? = null
        var nextTriggerMs = 0L
        var prevTriggerMs = 0L
        var recentAdhanPrayer: PrayerItem? = null
        var recentAdhanTriggerMs = 0L

        for (index in todayObligatory.indices) {
            val item = todayObligatory[index]
            val itemTrigger = prayerTriggerMillis(alignedNow, item)
            if (itemTrigger > nowMs) {
                nextPrayer = item
                nextTriggerMs = itemTrigger
                val previousItem = if (index == 0) {
                    yesterdayObligatory.last()
                } else {
                    todayObligatory[index - 1]
                }
                prevTriggerMs = if (index == 0) {
                    prayerTriggerMillis(yesterdayCal, previousItem)
                } else {
                    prayerTriggerMillis(alignedNow, previousItem)
                }
                if (nowMs - prevTriggerMs in 0L until PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS) {
                    recentAdhanPrayer = previousItem
                    recentAdhanTriggerMs = prevTriggerMs
                }
                break
            }
        }

        val isTomorrowFajr = nextPrayer == null
        val resolvedNextPrayer = if (nextPrayer != null) {
            nextPrayer
        } else {
            val tomorrowFajr = tomorrowObligatory.first()
            nextTriggerMs = prayerTriggerMillis(tomorrowCal, tomorrowFajr)
            val todayLast = todayObligatory.last()
            prevTriggerMs = prayerTriggerMillis(alignedNow, todayLast)
            if (nowMs - prevTriggerMs in 0L until PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS) {
                recentAdhanPrayer = todayLast
                recentAdhanTriggerMs = prevTriggerMs
            }
            tomorrowFajr
        }

        val hijri = HijriCalendarConverter.gregorianToHijri(alignedNow, dayOffset = config.hijriDayOffset)
        val monthName = hijri.monthName(lang)
        val shortHijri = "${hijri.hijriDay} $monthName ${hijri.hijriYear}"
        val fullHijri = "${hijri.weekday(lang)} $shortHijri"
        val gregorianFormatted = formatGregorianWidgetDate(alignedNow, lang)

        if (recentAdhanPrayer != null) {
            val elapsedSinceAdhan = (nowMs - recentAdhanTriggerMs).coerceIn(0L, PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS)
            val graceRemaining = (PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS - elapsedSinceAdhan).coerceAtLeast(0L)
            val graceEndTrigger = minOf(recentAdhanTriggerMs + PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS, nextTriggerMs)
            val progressFraction = (elapsedSinceAdhan.toFloat() / PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS.toFloat())
                .coerceIn(0f, 1f)
            val progressPercent = (progressFraction * 100f).roundToInt().coerceIn(4, 100)
            val shortAgoLabel = PrayerTimesCalculator.formatPostAdhanElapsedLabel(lang, elapsedSinceAdhan / 1000L)

            val baseFiveSlots = todayObligatory.map { item ->
                WidgetPrayerSlot(
                    id = item.id,
                    label = item.nameKey.resolve(lang),
                    time24 = item.time24,
                    isNext = item.id == recentAdhanPrayer.id
                )
            }
            return PrayerWidgetSnapshot(
                cityDisplay = compactCity,
                hijriDay = hijri.hijriDay.toString(),
                hijriMonth = monthName,
                hijriYear = hijri.hijriYear.toString(),
                hijriShortDate = shortHijri,
                hijriFullDate = fullHijri,
                nextPrayerId = recentAdhanPrayer.id,
                nextPrayerName = recentAdhanPrayer.nameKey.resolve(lang),
                nextPrayerTime24 = recentAdhanPrayer.time24,
                remainingMillis = graceRemaining,
                formattedRemainingHm = String.format(
                    Locale.US,
                    "00:%02d",
                    ((elapsedSinceAdhan / 60_000L)).coerceIn(0L, 29L)
                ),
                progressFraction = progressFraction,
                progressPercent = progressPercent,
                nextPrayerTriggerAtMillis = graceEndTrigger,
                prayerWindowMillis = PrayerTimesCalculator.POST_ADHAN_GRACE_MILLIS,
                countdownPrefix = StringKey.WIDGET_COUNTDOWN_AGO.resolve(lang),
                orderedFivePrayers = baseFiveSlots,
                isPostAdhanGrace = true,
                elapsedSinceAdhanMillis = elapsedSinceAdhan,
                postAdhanShortLabel = shortAgoLabel,
                language = lang,
                gregorianDate = gregorianFormatted
            )
        }

        val remainingMs = (nextTriggerMs - nowMs).coerceAtLeast(0L)
        val windowMs = (nextTriggerMs - prevTriggerMs).coerceAtLeast(1L)
        val elapsedMs = (nowMs - prevTriggerMs).coerceIn(0L, windowMs)
        val progressFraction = (elapsedMs.toFloat() / windowMs.toFloat()).coerceIn(0f, 1f)
        val progressPercent = (progressFraction * 100f).roundToInt().coerceIn(2, 100)

        val remTotalMin = ((remainingMs + 59_999L) / 60_000L).coerceAtLeast(0L)
        val remHours = remTotalMin / 60L
        val remMins = remTotalMin % 60L
        val formattedHm = String.format(Locale.US, "%02d:%02d", remHours, remMins)

        val baseFiveSlots = todayObligatory.map { item ->
            val displayItem = if (isTomorrowFajr && item.id == 1) resolvedNextPrayer else item
            WidgetPrayerSlot(
                id = displayItem.id,
                label = displayItem.nameKey.resolve(lang),
                time24 = displayItem.time24,
                isNext = displayItem.id == resolvedNextPrayer.id
            )
        }
        return PrayerWidgetSnapshot(
            cityDisplay = compactCity,
            hijriDay = hijri.hijriDay.toString(),
            hijriMonth = monthName,
            hijriYear = hijri.hijriYear.toString(),
            hijriShortDate = shortHijri,
            hijriFullDate = fullHijri,
            nextPrayerId = resolvedNextPrayer.id,
            nextPrayerName = resolvedNextPrayer.nameKey.resolve(lang),
            nextPrayerTime24 = resolvedNextPrayer.time24,
            remainingMillis = remainingMs,
            formattedRemainingHm = formattedHm,
            progressFraction = progressFraction,
            progressPercent = progressPercent,
            nextPrayerTriggerAtMillis = nextTriggerMs,
            prayerWindowMillis = windowMs,
            countdownPrefix = StringKey.WIDGET_COUNTDOWN_AFTER.resolve(lang),
            orderedFivePrayers = baseFiveSlots,
            isPostAdhanGrace = false,
            elapsedSinceAdhanMillis = 0L,
            postAdhanShortLabel = "",
            language = lang,
            gregorianDate = gregorianFormatted
        )
    }

    private fun formatGregorianWidgetDate(nowCalendar: Calendar, lang: AppLanguage): String {
        val cache = widgetDateFormatCache.get() ?: HashMap<String, SimpleDateFormat>(4).also {
            widgetDateFormatCache.set(it)
        }
        val formatter = cache.getOrPut(lang.code) {
            SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag(lang.code))
        }
        formatter.timeZone = nowCalendar.timeZone
        val raw = formatter.format(nowCalendar.time)
        return buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                    in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                    else -> append(ch)
                }
            }
        }
    }

    private fun loadDaySchedule(
        context: Context,
        config: SavedPrayerConfig,
        effectiveCity: String,
        dayCalendar: Calendar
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

    private fun prayerTriggerMillis(baseDay: Calendar, item: PrayerItem): Long {
        return (baseDay.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, item.hour24)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, item.second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
