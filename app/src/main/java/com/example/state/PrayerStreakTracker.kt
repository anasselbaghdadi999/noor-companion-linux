package com.example.state

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Pure domain logic for daily obligatory prayer completion tracking and streak calculation.
 */
object PrayerStreakTracker {

    data class RolloverResult(
        val changed: Boolean,
        val completedDailyPrayers: Set<Int>,
        val completedPrayersDate: String,
        val prayerStreakDays: Int
    )

    data class ToggleResult(
        val completedDailyPrayers: Set<Int>,
        val completedPrayersDate: String,
        val prayerStreakDays: Int,
        val lastStreakDate: String?
    )

    fun todayDateSignature(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun previousDateSignature(dateSig: String): String {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = fmt.parse(dateSig) ?: return ""
            val cal = Calendar.getInstance().apply {
                time = parsed
                add(Calendar.DAY_OF_YEAR, -1)
            }
            fmt.format(cal.time)
        } catch (_: Exception) {
            ""
        }
    }

    fun computeDayRollover(
        storedDate: String?,
        currentCompleted: Set<Int>,
        currentStreak: Int,
        lastStreakDate: String?,
        todaySig: String = todayDateSignature()
    ): RolloverResult {
        if (storedDate == todaySig) {
            return RolloverResult(
                changed = false,
                completedDailyPrayers = currentCompleted,
                completedPrayersDate = storedDate,
                prayerStreakDays = currentStreak
            )
        }
        val yesterdaySig = previousDateSignature(todaySig)
        val missedStreakGap = lastStreakDate != null &&
            lastStreakDate != todaySig &&
            lastStreakDate != yesterdaySig

        if (storedDate == null && currentCompleted.isEmpty()) {
            val nextStreak = if (missedStreakGap) 0 else currentStreak
            return RolloverResult(
                changed = false,
                completedDailyPrayers = emptySet(),
                completedPrayersDate = todaySig,
                prayerStreakDays = nextStreak
            )
        }

        val nextStreak = if (missedStreakGap) 0 else currentStreak
        return RolloverResult(
            changed = true,
            completedDailyPrayers = emptySet(),
            completedPrayersDate = todaySig,
            prayerStreakDays = nextStreak
        )
    }

    fun computeToggle(
        prayerId: Int,
        currentCompleted: Set<Int>,
        storedDate: String?,
        currentStreak: Int,
        lastStreakDate: String?,
        todaySig: String = todayDateSignature()
    ): ToggleResult? {
        if (prayerId !in NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS) return null
        val rollover = computeDayRollover(
            storedDate = storedDate,
            currentCompleted = currentCompleted,
            currentStreak = currentStreak,
            lastStreakDate = lastStreakDate,
            todaySig = todaySig
        )
        val baseCompleted = rollover.completedDailyPrayers
        val next = baseCompleted.toMutableSet().apply {
            if (contains(prayerId)) remove(prayerId) else add(prayerId)
        }
        val prevComplete = baseCompleted.containsAll(NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS)
        val nowComplete = next.containsAll(NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS)
        var streak = rollover.prayerStreakDays
        var updatedStreakDate = lastStreakDate
        val yesterdaySig = previousDateSignature(todaySig)

        if (!prevComplete && nowComplete) {
            streak = if (updatedStreakDate == null || updatedStreakDate == todaySig || updatedStreakDate == yesterdaySig) {
                streak + 1
            } else {
                1
            }
            updatedStreakDate = todaySig
        } else if (prevComplete && !nowComplete && streak > 0) {
            streak -= 1
            updatedStreakDate = if (streak == 0) null else yesterdaySig
        }

        return ToggleResult(
            completedDailyPrayers = next,
            completedPrayersDate = todaySig,
            prayerStreakDays = streak,
            lastStreakDate = updatedStreakDate
        )
    }
}
