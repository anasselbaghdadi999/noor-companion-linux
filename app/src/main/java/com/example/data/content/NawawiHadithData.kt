package com.example.data.content

import com.example.core.CoreUtils

object NawawiHadithData {
    val allHadiths: List<NawawiHadith> by lazy {
        nawawiPart1 + nawawiPart2
    }

    fun getById(id: Int): NawawiHadith? = allHadiths.firstOrNull { it.id == id }

    fun search(query: String): List<NawawiHadith> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allHadiths
        return allHadiths.filter { h ->
            h.id.toString() == trimmed ||
                CoreUtils.matchesNormalizedArabic(h.titleAr, trimmed) ||
                h.titleEn.contains(trimmed, ignoreCase = true) ||
                h.titleFr.contains(trimmed, ignoreCase = true) ||
                CoreUtils.matchesNormalizedArabic(h.arabicText, trimmed) ||
                h.englishTranslation.contains(trimmed, ignoreCase = true) ||
                h.frenchTranslation.contains(trimmed, ignoreCase = true) ||
                CoreUtils.matchesNormalizedArabic(h.narratorAr, trimmed) ||
                h.narratorEn.contains(trimmed, ignoreCase = true) ||
                h.narratorFr.contains(trimmed, ignoreCase = true)
        }
    }
}
