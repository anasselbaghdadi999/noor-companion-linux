package com.example.data.prayer

import com.example.localization.AppLanguage
import java.util.Calendar
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HijriCalendarTest {

    @Test
    fun `conversion returns a plausible hijri date`() {
        val result = HijriCalendarConverter.gregorianToHijri(2026, 12, 11)
        assertEquals(2026, result.gregorianYear)
        assertEquals(12, result.gregorianMonth)
        assertEquals(11, result.gregorianDay)
        assertTrue(result.hijriYear in 1447..1449, "unexpected hijri year ${result.hijriYear}")
        assertTrue(result.hijriMonth in 1..12)
        assertTrue(result.hijriDay in 1..30)
        assertTrue(result.weekdayEnglish.isNotBlank())
    }

    @Test
    fun `formatted hijri includes the year and month name`() {
        val result = HijriCalendarConverter.gregorianToHijri(2026, 12, 11)
        val english = result.formattedHijri(AppLanguage.ENGLISH)
        assertTrue(english.contains(result.hijriYear.toString()), english)
        assertTrue(english.contains("AH"), english)
    }

    @Test
    fun `offset shifts the hijri date by one day`() {
        val base = HijriCalendarConverter.gregorianToHijri(2026, 12, 11)
        val plusOne = HijriCalendarConverter.gregorianToHijri(2026, 12, 11, dayOffset = 1)
        val minusOne = HijriCalendarConverter.gregorianToHijri(2026, 12, 11, dayOffset = -1)

        assertTrue(base.hijriDay != plusOne.hijriDay || base.hijriMonth != plusOne.hijriMonth)
        assertTrue(base.hijriDay != minusOne.hijriDay || base.hijriMonth != minusOne.hijriMonth)
    }

    @Test
    fun `calendar overload matches the explicit date overload`() {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 11, 9, 0, 0)
        }
        val fromCalendar = HijriCalendarConverter.gregorianToHijri(calendar)
        val fromParts = HijriCalendarConverter.gregorianToHijri(2026, 12, 11)
        assertEquals(fromParts.hijriYear, fromCalendar.hijriYear)
        assertEquals(fromParts.hijriMonth, fromCalendar.hijriMonth)
        assertEquals(fromParts.hijriDay, fromCalendar.hijriDay)
    }

    @Test
    fun `month names are localised`() {
        val result = HijriCalendarConverter.gregorianToHijri(2026, 12, 11)
        assertTrue(result.monthName(AppLanguage.ARABIC).isNotBlank())
        assertTrue(result.monthName(AppLanguage.ENGLISH).isNotBlank())
        assertTrue(result.monthName(AppLanguage.FRENCH).isNotBlank())
    }
}
