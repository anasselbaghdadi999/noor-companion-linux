package com.example.data.quran

import com.example.core.CoreUtils

/**
 * In-memory search index for the 6,236 ayahs. It mirrors the Android FTS4 behaviour:
 * diacritic-insensitive Arabic, Uthmani/Imla'i variants, prefix word matching.
 *
 * Building it parses all bundled surahs once (lazily) and keeps normalized text
 * plus word lists, which makes desktop search instant after the first query.
 */
class QuranSearchIndex(ayahs: List<Ayah>) {

    private data class Entry(
        val ayah: Ayah,
        val normalized: String,
        val variantNormalized: String,
        val words: List<String>,
        val variantWords: List<String>
    )

    private val entries: List<Entry> = ayahs.map { ayah ->
        val normalized = CoreUtils.normalizeArabic(ayah.arabicText)
        val variant = CoreUtils.normalizeArabic(ayah.arabicText, preserveDaggerAlifVariant = true)
        Entry(
            ayah = ayah,
            normalized = normalized,
            variantNormalized = variant,
            words = normalized.split(' ').filter { it.isNotBlank() },
            variantWords = variant.split(' ').filter { it.isNotBlank() }
        )
    }

    val size: Int get() = entries.size

    fun search(query: String, maxResults: Int = 60): List<AyahSearchResult> {
        val q = CoreUtils.normalizeArabic(query)
        val qVariant = CoreUtils.normalizeArabic(query, preserveDaggerAlifVariant = true)
        if (q.isBlank() && qVariant.isBlank()) return emptyList()

        val tokens = q.split(' ').filter { it.length >= 2 }
        val tokenSet = tokens.toSet()
        val qCompact = q.replace(" ", "")
        data class Scored(val entry: Entry, val score: Int)

        val scored = ArrayList<Scored>(maxResults * 3)
        for (entry in entries) {
            val exact = entry.normalized.contains(q) ||
                entry.variantNormalized.contains(q) ||
                entry.normalized.contains(qVariant) ||
                entry.normalized.replace(" ", "").contains(qCompact)
            if (exact) {
                scored.add(Scored(entry, 0))
                continue
            }
            if (tokens.isEmpty()) continue
            var matched = 0
            for (token in tokenSet) {
                if (entry.words.any { it.startsWith(token) } ||
                    entry.variantWords.any { it.startsWith(token) }
                ) {
                    matched++
                }
            }
            if (matched > 0) {
                val score = if (matched == tokenSet.size) 1 else 3
                scored.add(Scored(entry, score))
            }
        }

        return scored
            .sortedWith(compareBy<Scored> { it.score }.thenBy { it.entry.ayah.id })
            .take(maxResults.coerceIn(1, 300))
            .mapNotNull { s ->
                val surah = QuranRepository.curatedSurahs.firstOrNull { it.number == s.entry.ayah.surahNumber }
                    ?: return@mapNotNull null
                AyahSearchResult(s.entry.ayah, surah)
            }
    }
}
