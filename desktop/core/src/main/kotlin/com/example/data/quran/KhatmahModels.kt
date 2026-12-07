package com.example.data.quran

import java.util.concurrent.TimeUnit
import kotlin.math.ceil

enum class KhatmahStatus {
    ACTIVE,
    COMPLETED
}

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
        get() = if (status == KhatmahStatus.COMPLETED) 1f
        else ((safeCurrentPage - 1).toFloat() / KhatmahManager.TOTAL_MUSHAF_PAGES.toFloat()).coerceIn(0f, 1f)

    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int {
        val elapsedDays = TimeUnit.MILLISECONDS.toDays((nowMillis - startDateMillis).coerceAtLeast(0L)).toInt()
        return (targetDays - elapsedDays).coerceAtLeast(1)
    }

    fun dailyRequiredPages(nowMillis: Long = System.currentTimeMillis()): Int {
        if (status == KhatmahStatus.COMPLETED) return 0
        val remainingPages = (KhatmahManager.TOTAL_MUSHAF_PAGES - safeCurrentPage + 1).coerceAtLeast(1)
        return ceil(remainingPages.toDouble() / remainingDays(nowMillis).toDouble()).toInt().coerceAtLeast(1)
    }

    fun targetEndPageToday(nowMillis: Long = System.currentTimeMillis()): Int =
        (safeCurrentPage + dailyRequiredPages(nowMillis) - 1).coerceAtMost(KhatmahManager.TOTAL_MUSHAF_PAGES)
}

/**
 * Pure khatmah planning rules extracted from the Android implementation.
 * All persistence and notifications live in the desktop layer.
 */
object KhatmahManager {
    const val TOTAL_MUSHAF_PAGES = 604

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

    fun startPageForSurah(surahNumber: Int): Int =
        SURAH_START_PAGES.getOrElse((surahNumber - 1).coerceIn(0, 113)) { 1 }

    fun surahNumberForPage(page: Int): Int {
        val safePage = page.coerceIn(1, TOTAL_MUSHAF_PAGES)
        var result = 1
        for (i in SURAH_START_PAGES.indices) {
            if (SURAH_START_PAGES[i] <= safePage) result = i + 1 else break
        }
        return result
    }

    fun buildNewPlan(
        targetDays: Int,
        startPage: Int = 1,
        reminderEnabled: Boolean = false,
        reminderHour: Int = 20,
        reminderMinute: Int = 0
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

    fun advancePortion(plan: KhatmahPlan, nowMillis: Long = System.currentTimeMillis()): KhatmahPlan {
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

    fun jumpToPage(plan: KhatmahPlan, page: Int): KhatmahPlan {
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
}
