package com.example.data.prayer

import com.example.localization.AppLanguage
import java.util.Calendar
import java.util.GregorianCalendar
import kotlin.math.floor

data class HijriDateResult(
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val weekdayArabic: String,
    val weekdayEnglish: String,
    val weekdayFrench: String,
    val monthNameArabic: String,
    val monthNameEnglish: String,
    val monthNameFrench: String,
    val occasionArabic: String? = null,
    val occasionEnglish: String? = null,
    val occasionFrench: String? = null
) {
    fun weekday(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> weekdayArabic
        AppLanguage.ENGLISH -> weekdayEnglish
        AppLanguage.FRENCH -> weekdayFrench
    }

    fun monthName(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> monthNameArabic
        AppLanguage.ENGLISH -> monthNameEnglish
        AppLanguage.FRENCH -> monthNameFrench
    }

    fun occasion(language: AppLanguage): String? = when (language) {
        AppLanguage.ARABIC -> occasionArabic
        AppLanguage.ENGLISH -> occasionEnglish
        AppLanguage.FRENCH -> occasionFrench
    }

    fun formattedHijri(language: AppLanguage): String {
        val suffix = if (language == AppLanguage.ARABIC) "هـ" else "AH"
        return "$hijriDay ${monthName(language)} $hijriYear $suffix"
    }

    fun formattedGregorian(language: AppLanguage): String {
        val monthLabel = HijriCalendarConverter.gregorianMonthName(gregorianMonth, language)
        return "$gregorianDay $monthLabel $gregorianYear"
    }
}

object HijriCalendarConverter {

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val hijriMonthsFr = listOf(
        "Mouharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Joumada al-Oula", "Joumada al-Akhira", "Rajab", "Cha'bane",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )

    private val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val gregorianMonthsEn = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val gregorianMonthsFr = listOf(
        "janv.", "févr.", "mars", "avr.", "mai", "juin",
        "juil.", "août", "sept.", "oct.", "nov.", "déc."
    )

    fun gregorianMonthName(month1Based: Int, language: AppLanguage): String {
        val idx = (month1Based - 1).coerceIn(0, 11)
        return when (language) {
            AppLanguage.ARABIC -> gregorianMonthsAr[idx]
            AppLanguage.ENGLISH -> gregorianMonthsEn[idx]
            AppLanguage.FRENCH -> gregorianMonthsFr[idx]
        }
    }

    fun hijriMonthName(month1Based: Int, language: AppLanguage): String {
        val idx = (month1Based - 1).coerceIn(0, 11)
        return when (language) {
            AppLanguage.ARABIC -> hijriMonthsAr[idx]
            AppLanguage.ENGLISH -> hijriMonthsEn[idx]
            AppLanguage.FRENCH -> hijriMonthsFr[idx]
        }
    }

    fun gregorianToHijri(calendar: Calendar, dayOffset: Int = 0): HijriDateResult {
        return gregorianToHijri(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
            dayOffset = dayOffset
        )
    }

    fun gregorianToHijri(
        year: Int,
        month: Int,
        day: Int,
        dayOffset: Int = 0
    ): HijriDateResult {
        val clampedMonth = month.coerceIn(1, 12)
        val cal = GregorianCalendar(year, clampedMonth - 1, 1).apply {
            isLenient = false
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val clampedDay = day.coerceIn(1, maxDay)
        cal.set(Calendar.DAY_OF_MONTH, clampedDay)

        val clampedOffset = dayOffset.coerceIn(-2, 2)
        val hijriCal = GregorianCalendar(year, clampedMonth - 1, clampedDay).apply {
            if (clampedOffset != 0) add(Calendar.DAY_OF_MONTH, clampedOffset)
        }

        val jd = floor(
            gregorianJulianDay(
                hijriCal.get(Calendar.YEAR),
                hijriCal.get(Calendar.MONTH) + 1,
                hijriCal.get(Calendar.DAY_OF_MONTH)
            ) + 0.5
        ).toLong()
        var l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) + (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l - (709L * hMonth) / 24L).toInt().coerceIn(1, 30)
        val hYear = (30L * n + j - 30L).toInt()

        val (wdAr, wdEn, wdFr) = weekdayNames(cal.get(Calendar.DAY_OF_WEEK))
        val (occAr, occEn, occFr) = detectIslamicOccasion(hMonth, hDay)

        return HijriDateResult(
            gregorianYear = year,
            gregorianMonth = clampedMonth,
            gregorianDay = clampedDay,
            hijriDay = hDay,
            hijriMonth = hMonth,
            hijriYear = hYear,
            weekdayArabic = wdAr,
            weekdayEnglish = wdEn,
            weekdayFrench = wdFr,
            monthNameArabic = hijriMonthsAr[hMonth - 1],
            monthNameEnglish = hijriMonthsEn[hMonth - 1],
            monthNameFrench = hijriMonthsFr[hMonth - 1],
            occasionArabic = occAr,
            occasionEnglish = occEn,
            occasionFrench = occFr
        )
    }

    private fun gregorianJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun weekdayNames(dayOfWeek: Int): Triple<String, String, String> = when (dayOfWeek) {
        Calendar.SUNDAY -> Triple("الأحد", "Sunday", "Dimanche")
        Calendar.MONDAY -> Triple("الاثنين", "Monday", "Lundi")
        Calendar.TUESDAY -> Triple("الثلاثاء", "Tuesday", "Mardi")
        Calendar.WEDNESDAY -> Triple("الأربعاء", "Wednesday", "Mercredi")
        Calendar.THURSDAY -> Triple("الخميس", "Thursday", "Jeudi")
        Calendar.FRIDAY -> Triple("الجمعة", "Friday", "Vendredi")
        Calendar.SATURDAY -> Triple("السبت", "Saturday", "Samedi")
        else -> Triple("", "", "")
    }

    private fun detectIslamicOccasion(
        hijriMonth: Int,
        hijriDay: Int
    ): Triple<String?, String?, String?> {
        return when {
            hijriMonth == 1 && hijriDay == 1 ->
                Triple("رأس السنة الهجرية", "Islamic New Year", "Nouvel An Hégirien")
            hijriMonth == 1 && hijriDay == 10 ->
                Triple("يوم عاشوراء", "Day of Ashura", "Jour d'Achoura")
            hijriMonth == 9 ->
                Triple("شهر رمضان المبارك", "Blessed Ramadan", "Mois béni de Ramadan")
            hijriMonth == 10 && hijriDay == 1 ->
                Triple("عيد الفطر المبارك", "Eid al-Fitr", "Aïd al-Fitr")
            hijriMonth == 12 && hijriDay == 9 ->
                Triple("يوم عرفة", "Day of Arafah", "Jour d'Arafat")
            hijriMonth == 12 && hijriDay == 10 ->
                Triple("عيد الأضحى المبارك", "Eid al-Adha", "Aïd al-Adha")
            hijriMonth == 12 && hijriDay in 1..8 ->
                Triple("عشر ذي الحجة", "Ten Days of Dhul-Hijjah", "Dix jours de Dhou al-Hijja")
            hijriDay in 13..15 ->
                Triple("الأيام البيض (سنة الصيام)", "The White Days (Sunnah Fast)", "Les Jours Blancs (Jeûne)")
            else -> Triple(null, null, null)
        }
    }

    fun isSameGregorianDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.MONTH) == b.get(Calendar.MONTH) &&
            a.get(Calendar.DAY_OF_MONTH) == b.get(Calendar.DAY_OF_MONTH)
    }
}
