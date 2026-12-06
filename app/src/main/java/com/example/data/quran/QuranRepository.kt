package com.example.data.quran

import android.content.Context
import android.util.LruCache
import com.example.core.CoreUtils
import com.example.data.prayer.PrayerTimesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

object QuranRepository {

    private const val MAX_CACHED_SURAHS = 12
    private const val MAX_CACHED_TAFSIR_ENTRIES = 96
    private val surahLruCache = LruCache<Int, List<Ayah>>(MAX_CACHED_SURAHS)
    private val tafsirLruCache = LruCache<String, String>(MAX_CACHED_TAFSIR_ENTRIES)

    private val bundledAssetsCache = ConcurrentHashMap<Int, Boolean>()
    private val assetScanLock = Any()
    @Volatile
    private var bundledAssetIndexScanned = false

    val curatedSurahs: List<CuratedSurah>
        get() = QuranCuratedCatalog.curatedSurahs

    val inspiringAyahsPool: List<Ayah>
        get() = QuranCuratedCatalog.inspiringAyahsPool

    val allJuzList: List<JuzInfo>
        get() = QuranCuratedCatalog.allJuzList

    private fun getCachedSurah(surahNumber: Int): List<Ayah>? {
        QuranCuratedCatalog.preBundledSurahAyahs[surahNumber]?.let { return it }
        return synchronized(surahLruCache) { surahLruCache.get(surahNumber) }
    }

    private fun putCachedSurah(surahNumber: Int, ayahs: List<Ayah>) {
        if (surahNumber in QuranCuratedCatalog.preBundledSurahAyahs || ayahs.isEmpty()) return
        synchronized(surahLruCache) {
            surahLruCache.put(surahNumber, ayahs)
        }
    }

    private fun getCachedTafsir(key: String): String? =
        synchronized(tafsirLruCache) { tafsirLruCache.get(key) }

    private fun putCachedTafsir(key: String, text: String) {
        if (text.isBlank()) return
        synchronized(tafsirLruCache) {
            tafsirLruCache.put(key, text)
        }
    }

    private fun ensureBundledAssetIndexScanned(context: Context) {
        if (bundledAssetIndexScanned) return
        synchronized(assetScanLock) {
            if (bundledAssetIndexScanned) return
            try {
                val files = context.assets.list("quran")?.toHashSet().orEmpty()
                for (n in 1..114) {
                    bundledAssetsCache[n] = ("s_${n}.json" in files)
                }
                bundledAssetIndexScanned = true
            } catch (_: Exception) {
                // Fall back cleanly to per-surah check
            }
        }
    }

    private fun hasBundledAsset(context: Context, surahNumber: Int): Boolean {
        ensureBundledAssetIndexScanned(context)
        bundledAssetsCache[surahNumber]?.let { return it }
        val exists = try {
            context.assets.open("quran/s_${surahNumber}.json").use { true }
        } catch (_: Exception) {
            false
        }
        bundledAssetsCache[surahNumber] = exists
        return exists
    }

    private fun readSurahFromBundledAsset(context: Context, surah: CuratedSurah): List<Ayah>? {
        return try {
            val rawJson = context.assets.open("quran/s_${surah.number}.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val jsonArray = org.json.JSONArray(rawJson)
            val result = ArrayList<Ayah>(jsonArray.length())
            for (i in 0 until jsonArray.length()) {
                val tuple = jsonArray.getJSONArray(i)
                val globalId = tuple.getInt(0)
                val ayahNum = tuple.getInt(1)
                val rawArabic = CoreUtils.stripBom(tuple.getString(2)).trim()
                val cleanArabic = if (surah.number != 1 && surah.number != 9 && i == 0) {
                    stripLeadingBismillah(rawArabic)
                } else {
                    rawArabic
                }
                result.add(
                    Ayah(
                        id = globalId,
                        surahNumber = surah.number,
                        ayahNumber = ayahNum,
                        surahArabicName = surah.arabicName,
                        surahEnglishName = surah.englishName,
                        surahFrenchName = surah.frenchName,
                        arabicText = cleanArabic,
                        tafsirText = tuple.optString(5, "")
                    )
                )
            }
            if (result.isNotEmpty()) {
                bundledAssetsCache[surah.number] = true
                result
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun isSurahCachedOffline(context: Context?, surahNumber: Int): Boolean {
        if (getCachedSurah(surahNumber) != null) return true
        if (context == null) return false
        if (hasBundledAsset(context, surahNumber)) return true
        return File(File(context.filesDir, "quran_cache"), "surah_$surahNumber.json").exists()
    }

    suspend fun loadSurahAyahs(context: Context?, surah: CuratedSurah): SurahLoadState {
        getCachedSurah(surah.number)?.let { cached ->
            if (cached.isNotEmpty()) {
                return SurahLoadState.Success(cached, isOfflineCached = true)
            }
        }

        if (context != null) {
            val bundledAyahs = withContext(Dispatchers.IO) {
                readSurahFromBundledAsset(context, surah)
            }
            if (bundledAyahs != null && bundledAyahs.isNotEmpty()) {
                putCachedSurah(surah.number, bundledAyahs)
                return SurahLoadState.Success(bundledAyahs, isOfflineCached = true)
            }

            val diskAyahs = withContext(Dispatchers.IO) {
                readSurahFromDisk(context, surah.number)
            }
            if (diskAyahs != null && diskAyahs.isNotEmpty()) {
                putCachedSurah(surah.number, diskAyahs)
                return SurahLoadState.Success(diskAyahs, isOfflineCached = true)
            }
        }

        if (context != null && !PrayerTimesRepository.isNetworkAvailable(context)) {
            return SurahLoadState.Error("Offline")
        }
        return withContext(Dispatchers.IO) {
            try {
                val response = QuranApiService.instance.getSurahWithTafsir(surah.number)
                if (response.code != 200 || response.data.isEmpty()) {
                    return@withContext SurahLoadState.Error("Invalid response code: ${response.code}")
                }

                val arabicEdition = response.data[0]
                val tafsirEdition = response.data.getOrNull(1)

                val ayahs = arabicEdition.ayahs.mapIndexed { index, apiAyah ->
                    val rawArabic = CoreUtils.stripBom(apiAyah.text).trim()
                    val cleanArabic = if (surah.number != 1 && surah.number != 9 && index == 0) {
                        stripLeadingBismillah(rawArabic)
                    } else {
                        rawArabic
                    }
                    Ayah(
                        id = apiAyah.number,
                        surahNumber = surah.number,
                        ayahNumber = apiAyah.numberInSurah,
                        surahArabicName = surah.arabicName,
                        surahEnglishName = surah.englishName,
                        surahFrenchName = surah.frenchName,
                        arabicText = cleanArabic,
                        tafsirText = tafsirEdition?.ayahs?.getOrNull(index)?.text ?: ""
                    )
                }

                putCachedSurah(surah.number, ayahs)
                if (context != null) {
                    saveSurahToDisk(context, surah.number, ayahs)
                }
                SurahLoadState.Success(ayahs, isOfflineCached = false)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                SurahLoadState.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    suspend fun loadAyahTafsir(context: Context?, ayah: Ayah): TafsirLoadState {
        if (ayah.tafsirText.isNotBlank()) {
            return TafsirLoadState.Success(ayah.tafsirText)
        }
        val key = "${ayah.surahNumber}:${ayah.ayahNumber}"
        getCachedTafsir(key)?.let { cached ->
            if (cached.isNotBlank()) return TafsirLoadState.Success(cached)
        }

        if (context != null) {
            val bundledTafsir = withContext(Dispatchers.IO) {
                val surahMeta = curatedSurahs.firstOrNull { it.number == ayah.surahNumber }
                if (surahMeta != null) {
                    val surahList = getCachedSurah(ayah.surahNumber)
                        ?: readSurahFromBundledAsset(context, surahMeta)?.also {
                            putCachedSurah(ayah.surahNumber, it)
                        }
                    surahList?.firstOrNull { it.ayahNumber == ayah.ayahNumber }?.tafsirText
                } else {
                    null
                }
            }
            if (!bundledTafsir.isNullOrBlank()) {
                putCachedTafsir(key, bundledTafsir)
                return TafsirLoadState.Success(bundledTafsir)
            }

            val diskText = withContext(Dispatchers.IO) {
                readTafsirFromDisk(context, ayah.surahNumber, ayah.ayahNumber)
            }
            if (!diskText.isNullOrBlank()) {
                putCachedTafsir(key, diskText)
                return TafsirLoadState.Success(diskText)
            }
        }

        if (context != null && !PrayerTimesRepository.isNetworkAvailable(context)) {
            return TafsirLoadState.Error("Offline")
        }

        return withContext(Dispatchers.IO) {
            try {
                val response = QuranApiService.instance.getAyahTafsir(key)
                val tafsir = response.data.text.trim()
                if (response.code == 200 && tafsir.isNotEmpty()) {
                    putCachedTafsir(key, tafsir)
                    if (context != null) {
                        saveTafsirToDisk(context, ayah.surahNumber, ayah.ayahNumber, tafsir)
                    }
                    getCachedSurah(ayah.surahNumber)?.let { list ->
                        val updated = list.map { item ->
                            if (item.ayahNumber == ayah.ayahNumber) item.copy(tafsirText = tafsir) else item
                        }
                        putCachedSurah(ayah.surahNumber, updated)
                    }
                    TafsirLoadState.Success(tafsir)
                } else {
                    TafsirLoadState.Error("Invalid response code: ${response.code}")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                TafsirLoadState.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    suspend fun fetchRandomAyahFromQuran(context: Context? = null, excludingId: Int? = null): Ayah {
        return withContext(Dispatchers.IO) {
            if (context != null) {
                val randomSurah = curatedSurahs[Random.nextInt(curatedSurahs.size)]
                val ayahs = getCachedSurah(randomSurah.number)
                    ?: readSurahFromBundledAsset(context, randomSurah)?.also {
                        putCachedSurah(randomSurah.number, it)
                    }
                if (!ayahs.isNullOrEmpty()) {
                    val candidates = if (excludingId != null && ayahs.size > 1) {
                        ayahs.filter { it.id != excludingId }
                    } else {
                        ayahs
                    }
                    val picked = candidates[Random.nextInt(candidates.size)]
                    return@withContext picked.copy(
                        themeTag = "${randomSurah.englishMeaning} (${randomSurah.number}:${picked.ayahNumber})"
                    )
                }
            }

            if (context != null && !PrayerTimesRepository.isNetworkAvailable(context)) {
                return@withContext getRandomAyah(excludingId)
            }

            try {
                val randomGlobalAyahNumber = Random.nextInt(1, 6237)
                val response = QuranApiService.instance.getAyahArabic(randomGlobalAyahNumber)
                if (response.code == 200 && response.data.isNotEmpty()) {
                    val ar = response.data[0]
                    val tafsir = response.data.getOrNull(1)?.text ?: ""
                    val surahMeta = curatedSurahs.firstOrNull { it.number == ar.surah.number }

                    Ayah(
                        id = ar.number,
                        surahNumber = ar.surah.number,
                        ayahNumber = ar.numberInSurah,
                        surahArabicName = surahMeta?.arabicName ?: ar.surah.name.removePrefix("سُورَةُ "),
                        surahEnglishName = surahMeta?.englishName ?: ar.surah.englishName,
                        surahFrenchName = surahMeta?.frenchName ?: ar.surah.englishName,
                        arabicText = ar.text,
                        themeTag = "${surahMeta?.englishMeaning ?: "Quran"} (${ar.surah.number}:${ar.numberInSurah})",
                        tafsirText = tafsir
                    )
                } else {
                    getRandomAyah(excludingId)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                getRandomAyah(excludingId)
            }
        }
    }

    fun getRandomAyah(excludingId: Int? = null): Ayah {
        val eligible = if (excludingId != null) {
            inspiringAyahsPool.filter { it.id != excludingId }
        } else {
            inspiringAyahsPool
        }
        val pool = if (eligible.isNotEmpty()) eligible else inspiringAyahsPool
        return pool[Random.nextInt(pool.size)]
    }

    fun getDailyAyah(
        calendar: Calendar = Calendar.getInstance(),
        context: Context? = null
    ): Ayah {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val year = calendar.get(Calendar.YEAR)
        val daySeed = (year * 366) + dayOfYear
        if (context != null) {
            val surahMeta = curatedSurahs[daySeed.mod(curatedSurahs.size)]
            val surahAyahs = getCachedSurah(surahMeta.number)
                ?: readSurahFromBundledAsset(context, surahMeta)?.also {
                    putCachedSurah(surahMeta.number, it)
                }
            if (!surahAyahs.isNullOrEmpty()) {
                val concise = surahAyahs.filter { it.arabicText.length in 12..160 }
                val pool = if (concise.isNotEmpty()) concise else surahAyahs
                val picked = pool[(daySeed * 31 + surahMeta.number).mod(pool.size)]
                return picked.copy(
                    themeTag = "${surahMeta.englishMeaning} (${surahMeta.number}:${picked.ayahNumber})"
                )
            }
        }
        val idx = daySeed.mod(inspiringAyahsPool.size)
        return inspiringAyahsPool[idx]
    }

    private fun stripSurahSearchPrefix(input: String): String {
        val trimmed = input.trim()
        val lower = trimmed.lowercase()
        return when {
            lower.startsWith("sourate ") -> trimmed.substring(8).trim()
            lower.startsWith("surah ") -> trimmed.substring(6).trim()
            trimmed.startsWith("سورة ") -> trimmed.substring(5).trim()
            trimmed.startsWith("سوره ") -> trimmed.substring(5).trim()
            else -> trimmed
        }
    }

    private fun stripAyahNumberPrefix(input: String): String {
        val trimmed = input.trim()
        val lower = trimmed.lowercase()
        return when {
            lower.startsWith("verset ") -> trimmed.substring(7).trim()
            lower.startsWith("ayah ") -> trimmed.substring(5).trim()
            lower.startsWith("aya ") -> trimmed.substring(4).trim()
            trimmed.startsWith("آية ") -> trimmed.substring(4).trim()
            trimmed.startsWith("اية ") -> trimmed.substring(4).trim()
            else -> trimmed
        }
    }

    private fun resolveDirectAyahReference(
        context: Context?,
        rawQuery: String
    ): AyahSearchResult? {
        val western = CoreUtils.toWesternDigits(rawQuery).trim()
        val colonMatch = Regex("^(\\d{1,3})\\s*[:\\-/]\\s*(\\d{1,3})$").matchEntire(western)
        var targetSurah: CuratedSurah? = null
        var targetAyahNum: Int? = null

        if (colonMatch != null) {
            val sNum = colonMatch.groupValues[1].toIntOrNull()
            val aNum = colonMatch.groupValues[2].toIntOrNull()
            targetSurah = curatedSurahs.firstOrNull { it.number == sNum }
            targetAyahNum = aNum
        } else {
            val trailingNumMatch = Regex("^(.+?)\\s*[:\\-/\\s]\\s*(\\d{1,3})$").matchEntire(western)
            if (trailingNumMatch != null) {
                val surahPart = trailingNumMatch.groupValues[1].trim()
                val aNum = trailingNumMatch.groupValues[2].toIntOrNull()
                if (surahPart.isNotEmpty() && aNum != null) {
                    val matchedSurahs = searchCuratedSurahs(surahPart)
                    if (matchedSurahs.size == 1) {
                        targetSurah = matchedSurahs[0]
                        targetAyahNum = aNum
                    } else {
                        val cleanedSurahPart = stripSurahSearchPrefix(surahPart)
                        val exact = matchedSurahs.firstOrNull {
                            CoreUtils.normalizeArabic(it.arabicName) == CoreUtils.normalizeArabic(cleanedSurahPart) ||
                                it.englishName.equals(cleanedSurahPart, ignoreCase = true) ||
                                it.frenchName.equals(cleanedSurahPart, ignoreCase = true)
                        }
                        if (exact != null) {
                            targetSurah = exact
                            targetAyahNum = aNum
                        }
                    }
                }
            }
        }

        val surah = targetSurah ?: return null
        val ayahNum = targetAyahNum?.takeIf { it in 1..surah.versesCount } ?: return null
        val ayahs = getCachedSurah(surah.number)
            ?: if (context != null) readSurahFromBundledAsset(context, surah)?.also {
                putCachedSurah(surah.number, it)
            } else null
        val ayah = ayahs?.firstOrNull { it.ayahNumber == ayahNum } ?: return null
        return AyahSearchResult(ayah = ayah, surah = surah)
    }

    suspend fun searchAllAyahs(
        context: Context?,
        query: String,
        maxResults: Int = 50
    ): List<AyahSearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val directRef = resolveDirectAyahReference(context, trimmed)
        val normalizedQuery = normalizeArabic(trimmed)

        if (context != null) {
            val ftsResults = try {
                QuranSearchIndex.getInstance(context).search(
                    context = context,
                    rawQuery = trimmed,
                    normalizedArabicQuery = normalizedQuery,
                    maxResults = maxResults
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                null
            }
            if (ftsResults != null) {
                return@withContext if (directRef != null) {
                    (listOf(directRef) + ftsResults.filterNot { it.ayah.id == directRef.ayah.id }).take(maxResults)
                } else {
                    ftsResults
                }
            }
        }

        val results = mutableListOf<AyahSearchResult>()
        if (directRef != null) {
            results.add(directRef)
        }
        for (surah in curatedSurahs) {
            ensureActive()
            val ayahs = getCachedSurah(surah.number)
                ?: if (context != null) readSurahFromBundledAsset(context, surah) else null
            if (ayahs.isNullOrEmpty()) continue

            for (ayah in ayahs) {
                if (directRef != null && ayah.id == directRef.ayah.id) continue
                if (CoreUtils.matchesNormalizedArabic(ayah.arabicText, trimmed)) {
                    results.add(AyahSearchResult(ayah = ayah, surah = surah))
                    if (results.size >= maxResults) {
                        return@withContext results
                    }
                }
            }
        }
        results
    }

    fun searchAyahsInSurah(ayahs: List<Ayah>, query: String): List<Ayah> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || ayahs.isEmpty()) return emptyList()
        val cleanedNumberPart = stripAyahNumberPrefix(trimmed)
        val numericQuery = CoreUtils.toWesternDigits(cleanedNumberPart).toIntOrNull()
        val hasArabicLetters = trimmed.any { it in '\u0621'..'\u064A' || it == '\u0671' }
        return ayahs.filter { ayah ->
            (numericQuery != null && ayah.ayahNumber == numericQuery) ||
                (hasArabicLetters && CoreUtils.matchesNormalizedArabic(ayah.arabicText, trimmed))
        }
    }

    fun searchCuratedSurahs(query: String): List<CuratedSurah> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return curatedSurahs

        val cleaned = stripSurahSearchPrefix(trimmed)
        val westernNum = CoreUtils.toWesternDigits(cleaned).toIntOrNull()
        val normalizedQuery = normalizeArabic(cleaned)
        return curatedSurahs.filter { surah ->
            (westernNum != null && surah.number == westernNum) ||
                (normalizedQuery.isNotEmpty() && (
                    CoreUtils.matchesNormalizedArabic(surah.arabicName, cleaned) ||
                        normalizeArabic(surah.arabicName).contains(normalizedQuery, ignoreCase = true)
                    )) ||
                surah.englishName.contains(cleaned, ignoreCase = true) ||
                surah.frenchName.contains(cleaned, ignoreCase = true) ||
                surah.englishMeaning.contains(cleaned, ignoreCase = true) ||
                surah.frenchMeaning.contains(cleaned, ignoreCase = true)
        }
    }

    internal fun normalizeArabic(input: String): String {
        return CoreUtils.normalizeArabic(input, preserveDaggerAlifVariant = false)
    }

    internal fun stripLeadingBismillah(text: String): String {
        val normalizedStart = normalizeArabic(text)
        val bismillahNormalized = "بسم الله الرحمن الرحيم"
        if (!normalizedStart.startsWith(bismillahNormalized)) {
            return text
        }
        var spacesSeen = 0
        for (i in text.indices) {
            if (text[i] == ' ') {
                spacesSeen++
                if (spacesSeen == 4) {
                    val remainder = text.substring(i + 1).trimStart()
                    return if (remainder.isNotEmpty()) remainder else text
                }
            }
        }
        return text
    }

    private fun cacheDir(context: Context): File {
        val dir = File(context.filesDir, "quran_cache")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun readSurahFromDisk(context: Context, surahNumber: Int): List<Ayah>? {
        return try {
            val file = File(cacheDir(context), "surah_$surahNumber.json")
            if (!file.exists()) return null
            val adapter = QuranApiService.moshi.adapter(CachedSurahPayload::class.java)
            adapter.fromJson(file.readText())?.ayahs
        } catch (_: Exception) {
            null
        }
    }

    private fun saveSurahToDisk(context: Context, surahNumber: Int, ayahs: List<Ayah>) {
        val file = File(cacheDir(context), "surah_$surahNumber.json")
        val adapter = QuranApiService.moshi.adapter(CachedSurahPayload::class.java)
        writeAtomically(file, adapter.toJson(CachedSurahPayload(surahNumber, ayahs)))
    }

    private fun readTafsirFromDisk(context: Context, surahNumber: Int, ayahNumber: Int): String? {
        return try {
            val file = File(cacheDir(context), "tafsir_${surahNumber}_${ayahNumber}.txt")
            if (file.exists()) file.readText() else null
        } catch (_: Exception) {
            null
        }
    }

    private fun saveTafsirToDisk(context: Context, surahNumber: Int, ayahNumber: Int, tafsir: String) {
        val file = File(cacheDir(context), "tafsir_${surahNumber}_${ayahNumber}.txt")
        writeAtomically(file, tafsir)
    }

    private fun writeAtomically(file: File, content: String) {
        var tmpFile: File? = null
        try {
            tmpFile = File(file.parentFile, "${file.name}.tmp")
            tmpFile.writeText(content)
            if (file.exists()) file.delete()
            if (!tmpFile.renameTo(file)) {
                tmpFile.delete()
            }
        } catch (_: Exception) {
            tmpFile?.delete()
        }
    }
}
