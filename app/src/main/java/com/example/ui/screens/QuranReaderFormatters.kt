package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.core.CoreUtils
import com.example.data.quran.Ayah
import com.example.data.quran.CuratedSurah

internal const val QURAN_PAGE_SIZE = 20

internal fun computeInitialVisibleAyahCount(totalAyahs: Int, targetAyahNumber: Int?): Int {
    if (totalAyahs <= 0) return 0
    val target = targetAyahNumber?.coerceIn(1, totalAyahs) ?: 1
    val pagesNeeded = ((target - 1) / QURAN_PAGE_SIZE) + 1
    return (pagesNeeded * QURAN_PAGE_SIZE).coerceAtMost(totalAyahs)
}

internal fun formatAyahEndOrnament(ayahNumber: Int): String {
    return "\u00A0\uFD3F${ayahNumber}\uFD3E "
}

internal fun formatFullSurahForCopy(surah: CuratedSurah, ayahs: List<Ayah>): String {
    val header = "سورة ${surah.arabicName}"
    val bismillah = if (surah.number != 1 && surah.number != 9) {
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n"
    } else {
        ""
    }
    val body = ayahs.joinToString(separator = "") { ayah ->
        "${ayah.arabicText}${formatAyahEndOrnament(ayah.ayahNumber)}"
    }.trim()
    return "$header\n$bismillah$body"
}

internal fun buildHighlightedArabicText(
    arabicText: String,
    query: String,
    highlightBackground: Color,
    highlightColor: Color
): AnnotatedString {
    if (query.isBlank() || arabicText.isBlank()) {
        return AnnotatedString(arabicText)
    }
    val ranges = CoreUtils.findArabicHighlightRanges(arabicText, query)
    if (ranges.isEmpty()) {
        return AnnotatedString(arabicText)
    }
    return buildAnnotatedString {
        append(arabicText)
        for (range in ranges) {
            val start = range.first.coerceIn(0, arabicText.length)
            val end = (range.last + 1).coerceIn(start, arabicText.length)
            if (end > start) {
                addStyle(
                    style = SpanStyle(
                        color = highlightColor,
                        background = highlightBackground,
                        fontWeight = FontWeight.Bold
                    ),
                    start = start,
                    end = end
                )
            }
        }
    }
}
