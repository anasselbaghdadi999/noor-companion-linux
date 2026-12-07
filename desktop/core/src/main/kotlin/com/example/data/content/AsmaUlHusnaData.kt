package com.example.data.content

import com.example.core.CoreUtils

object AsmaUlHusnaData {
    val allNames: List<AllahName> by lazy {
        asmaPart1 + asmaPart2
    }

    fun search(query: String): List<AllahName> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allNames
        return allNames.filter { name ->
            name.id.toString() == trimmed ||
                CoreUtils.matchesNormalizedArabic(name.arabicName, trimmed) ||
                name.transliteration.contains(trimmed, ignoreCase = true) ||
                CoreUtils.matchesNormalizedArabic(name.meaningAr, trimmed) ||
                name.meaningEn.contains(trimmed, ignoreCase = true) ||
                name.meaningFr.contains(trimmed, ignoreCase = true)
        }
    }
}
