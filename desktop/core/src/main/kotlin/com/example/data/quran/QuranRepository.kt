package com.example.data.quran

import com.example.core.CoreUtils
import com.example.core.NourLog
import com.google.gson.JsonParser
import java.io.File
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * Desktop Quran repository.
 *
 * The Android version read compressed assets through Context and cached in LruCache.
 * This version reads the same untouched JSON files from `/usr/share/nour-companion/quran`
 * when installed, or from the application classpath during development.
 */
object QuranRepository {

    private const val MIN_EXPECTED_TOTAL_AYAHS = 6236

    private val surahCache = ConcurrentHashMap<Int, List<Ayah>>()
    private val allAyahsLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { loadAllAyahsBlocking() }
    private val searchIndexLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { QuranSearchIndex(allAyahs()) }

    val curatedSurahs: List<CuratedSurah>
        get() = QuranCuratedCatalog.curatedSurahs

    val inspiringAyahsPool: List<Ayah>
        get() = QuranCuratedCatalog.inspiringAyahsPool

    val allJuzList: List<JuzInfo>
        get() = QuranCuratedCatalog.allJuzList

    val totalAyahCount: Int
        get() = allAyahs().size

    fun surahByNumber(number: Int): CuratedSurah =
        curatedSurahs.firstOrNull { it.number == number } ?: curatedSurahs.first()

    fun surahs(): List<CuratedSurah> = curatedSurahs

    fun allAyahs(): List<Ayah> = allAyahsLazy.value

    fun loadSurahAyahs(surahNumber: Int): List<Ayah> {
        val safe = surahNumber.coerceIn(1, 114)
        return surahCache.getOrPut(safe) { readSurah(safe) }
    }

    private fun readSurah(surahNumber: Int): List<Ayah> {
        val surah = surahByNumber(surahNumber)
        val raw = openSurahFile(surahNumber)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            ?: return emptyList()
        val root = try {
            JsonParser.parseString(raw).asJsonArray
        } catch (_: Exception) {
            return emptyList()
        }
        val result = ArrayList<Ayah>(root.size())
        for (i in 0 until root.size()) {
            val tuple = try {
                root[i].asJsonArray
            } catch (_: Exception) {
                continue
            }
            if (tuple.size() < 3) continue
            val globalId = tuple[0].asInt
            val ayahNum = tuple[1].asInt
            val rawArabic = CoreUtils.stripBom(tuple[2].asString).trim()
            val arabic = if (surahNumber != 1 && surahNumber != 9 && i == 0) {
                stripLeadingBismillah(rawArabic)
            } else {
                rawArabic
            }
            result.add(
                Ayah(
                    id = globalId,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNum,
                    surahArabicName = surah.arabicName,
                    surahEnglishName = surah.englishName,
                    surahFrenchName = surah.frenchName,
                    arabicText = arabic,
                    tafsirText = if (tuple.size() > 5) tuple[5].asString else "",
                    englishTranslation = if (tuple.size() > 3) tuple[3].asString else "",
                    frenchTranslation = if (tuple.size() > 4) tuple[4].asString else ""
                )
            )
        }
        return result
    }

    private fun openSurahFile(surahNumber: Int): InputStream? {
        val externalDir = System.getenv("NOUR_QURAN_DIR")
            ?: System.getProperty("nour.quran.dir")
            ?: "/usr/share/nour-companion/quran"
        val file = File(externalDir, "s_$surahNumber.json")
        if (file.isFile) {
            return runCatching { file.inputStream() }
                .onFailure { NourLog.warn("QuranRepository.openSurahFile(${file.name})", it) }
                .getOrNull()
        }
        return javaClass.classLoader?.getResourceAsStream("quran/s_$surahNumber.json")
            ?: Thread.currentThread().contextClassLoader?.getResourceAsStream("quran/s_$surahNumber.json")
    }

    private fun loadAllAyahsBlocking(): List<Ayah> {
        val out = ArrayList<Ayah>(MIN_EXPECTED_TOTAL_AYAHS)
        for (n in 1..114) {
            out.addAll(loadSurahAyahs(n))
        }
        return out
    }

    fun isDatasetComplete(): Boolean = allAyahs().size >= MIN_EXPECTED_TOTAL_AYAHS

    // ---------------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------------

    fun searchAllAyahs(query: String, maxResults: Int = 60): List<AyahSearchResult> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()

        val direct = resolveDirectAyahReference(trimmed)
        val results = searchIndexLazy.value.search(trimmed, maxResults)
        return if (direct != null) {
            (listOf(direct) + results.filterNot { it.ayah.id == direct.ayah.id }).take(maxResults)
        } else {
            results
        }
    }

    fun resolveDirectAyahReference(query: String): AyahSearchResult? {
        val cleaned = CoreUtils.toWesternDigits(query).trim()
        val match = Regex("^(\\d{1,3})\\s*[:：/]\\s*(\\d{1,3})$").find(cleaned) ?: return null
        val surah = match.groupValues[1].toIntOrNull() ?: return null
        val ayah = match.groupValues[2].toIntOrNull() ?: return null
        if (surah !in 1..114) return null
        val found = loadSurahAyahs(surah).firstOrNull { it.ayahNumber == ayah } ?: return null
        return AyahSearchResult(found, surahByNumber(surah))
    }

    fun searchAyahsInSurah(ayahs: List<Ayah>, query: String): List<Ayah> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || ayahs.isEmpty()) return emptyList()
        val numeric = CoreUtils.toWesternDigits(trimmed).toIntOrNull()
        val hasArabic = trimmed.any { it in '\u0621'..'\u064A' || it == '\u0671' }
        return ayahs.filter { ayah ->
            (numeric != null && ayah.ayahNumber == numeric) ||
                (hasArabic && CoreUtils.matchesNormalizedArabic(ayah.arabicText, trimmed))
        }
    }

    fun searchCuratedSurahs(query: String): List<CuratedSurah> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return curatedSurahs
        val cleaned = trimmed
            .removePrefix("سورة")
            .removePrefix("سوره")
            .removePrefix("Surah")
            .removePrefix("surah")
            .trim()
        val number = CoreUtils.toWesternDigits(cleaned).toIntOrNull()
        val normalizedQuery = CoreUtils.normalizeArabic(cleaned)
        return curatedSurahs.filter { surah ->
            (number != null && surah.number == number) ||
                (normalizedQuery.isNotEmpty() && CoreUtils.matchesNormalizedArabic(surah.arabicName, cleaned)) ||
                surah.englishName.contains(cleaned, ignoreCase = true) ||
                surah.frenchName.contains(cleaned, ignoreCase = true) ||
                surah.englishMeaning.contains(cleaned, ignoreCase = true) ||
                surah.frenchMeaning.contains(cleaned, ignoreCase = true)
        }
    }

    // ---------------------------------------------------------------------
    // Mushaf pages
    // ---------------------------------------------------------------------

    data class PageSlice(val surah: CuratedSurah, val startsSurah: Boolean, val ayahs: List<Ayah>)
    data class PageContent(val pageNumber: Int, val juzNumber: Int, val slices: List<PageSlice>)

    fun pageContent(pageNumber: Int): PageContent {
        val safePage = pageNumber.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
        val ranges = MushafPageMapper.surahRangesForPage(safePage)
        val slices = ranges.mapNotNull { (surah, startPage, endPage) ->
            val ayahs = loadSurahAyahs(surah.number)
            val sliced = MushafPageMapper.sliceAyahsForPage(ayahs, safePage, startPage, endPage)
            if (sliced.isEmpty()) null
            else PageSlice(surah, safePage == startPage, sliced)
        }
        return PageContent(safePage, MushafPageMapper.juzForPage(safePage), slices)
    }

    fun pageForAyah(surahNumber: Int, ayahNumber: Int): Int =
        MushafPageMapper.pageForAyah(surahNumber, ayahNumber)

    internal fun stripLeadingBismillah(text: String): String {
        val normalizedStart = CoreUtils.normalizeArabic(text)
        if (!normalizedStart.startsWith("بسم الله الرحمن الرحيم")) return text
        var spacesSeen = 0
        for (i in text.indices) {
            if (text[i] == ' ') {
                spacesSeen++
                if (spacesSeen == 4) {
                    val remainder = text.substring(i + 1).trimStart()
                    return remainder.ifEmpty { text }
                }
            }
        }
        return text
    }
}
