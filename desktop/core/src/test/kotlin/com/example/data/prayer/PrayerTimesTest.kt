package com.example.data.prayer

import com.example.localization.AppLanguage
import java.util.Calendar
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PrayerTimesTest {

    private fun schedule(
        latitude: Double = 21.4225,
        longitude: Double = 39.8262,
        methodId: Int = 4,
        year: Int = 2026,
        month: Int = 6,
        day: Int = 15
    ): DailyPrayerSchedule {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Riyadh")).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
        return PrayerTimesCalculator.calculateSchedule(
            latitude = latitude,
            longitude = longitude,
            cityName = "Makkah",
            methodId = methodId,
            asrHanafi = false,
            language = AppLanguage.ENGLISH,
            calendar = calendar,
            timeZone = TimeZone.getTimeZone("Asia/Riyadh")
        )
    }

    @Test
    fun `schedule returns the six daily prayers in order`() {
        val result = schedule()
        assertEquals(6, result.prayers.size)

        val times = result.prayers.map { it.totalSecondsOfDay }
        assertEquals(times.sorted(), times, "prayer times should be ascending")

        val ids = result.prayers.map { it.id }
        assertEquals(ids.distinct(), ids, "prayer ids should be unique")
    }

    @Test
    fun `makkah summer dhuhr is near solar noon`() {
        val result = schedule()
        val dhuhr = result.prayers.first { it.id == 3 }
        // Solar noon in Makkah in mid-June is around 12:20 local time.
        assertTrue(dhuhr.hour24 in 12..13, "unexpected dhuhr hour ${dhuhr.time24}")
        assertTrue(dhuhr.minute in 0..59)
    }

    @Test
    fun `fajr is before sunrise and maghrib after sunset`() {
        val result = schedule()
        val fajr = result.prayers.first { it.id == 1 }
        val sunrise = result.prayers.first { it.id == 2 }
        val maghrib = result.prayers.first { it.id == 5 }
        val isha = result.prayers.first { it.id == 6 }

        assertTrue(fajr.totalSecondsOfDay < sunrise.totalSecondsOfDay)
        assertTrue(sunrise.totalSecondsOfDay < maghrib.totalSecondsOfDay)
        assertTrue(maghrib.totalSecondsOfDay < isha.totalSecondsOfDay)
    }

    @Test
    fun `next prayer is the first prayer after the given time`() {
        val result = schedule()
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Riyadh")).apply {
            clear()
            set(2026, Calendar.JUNE, 15, 0, 29, 0)
        }
        val next = PrayerTimesCalculator.calculateNextPrayer(result.prayers, calendar)
        assertEquals(1, next.prayer.id)
    }

    @Test
    fun `methods with different angles produce different fajr times`() {
        val isna = schedule(methodId = 2)
        val egypt = schedule(methodId = 5)
        val isnaFajr = isna.prayers.first { it.id == 1 }.totalSecondsOfDay
        val egyptFajr = egypt.prayers.first { it.id == 1 }.totalSecondsOfDay
        assertTrue(isnaFajr != egyptFajr, "different fajr angles should change the fajr time")
    }
}
