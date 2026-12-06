package com.example.data.quran

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.core.CoreUtils
import org.json.JSONArray

/**
 * Offline SQLite FTS4 search index covering all 6,236 Quranic ayahs (normalized Arabic + Uthmani forms).
 * Populated lazily once from bundled assets/quran/s_{1..114}.json inside a single batch transaction,
 * eliminating per-keystroke JSON parsing across 114 files.
 */
internal class QuranSearchIndex private constructor(
    context: Context
) : SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS index_meta (
                meta_key TEXT PRIMARY KEY,
                meta_val TEXT NOT NULL
            )
            """.trimIndent()
        )
        createFtsTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS quran_fts")
        db.execSQL("DROP TABLE IF EXISTS index_meta")
        onCreate(db)
    }

    private fun createFtsTable(db: SQLiteDatabase) {
        try {
            db.execSQL(
                """
                CREATE VIRTUAL TABLE IF NOT EXISTS quran_fts USING fts4(
                    ayah_id UNINDEXED,
                    surah_num UNINDEXED,
                    ayah_num UNINDEXED,
                    ar_norm,
                    ar_text UNINDEXED,
                    tafsir_text UNINDEXED,
                    tokenize=unicode61
                )
                """.trimIndent()
            )
        } catch (_: Exception) {
            db.execSQL(
                """
                CREATE VIRTUAL TABLE IF NOT EXISTS quran_fts USING fts4(
                    ayah_id UNINDEXED,
                    surah_num UNINDEXED,
                    ayah_num UNINDEXED,
                    ar_norm,
                    ar_text UNINDEXED,
                    tafsir_text UNINDEXED
                )
                """.trimIndent()
            )
        }
    }

    private fun isMetaVersionValid(db: SQLiteDatabase): Boolean {
        return try {
            db.rawQuery(
                "SELECT meta_val FROM index_meta WHERE meta_key = ? LIMIT 1",
                arrayOf(META_KEY_VERSION)
            ).use { cursor ->
                cursor.moveToFirst() && cursor.getString(0) == INDEX_DATA_VERSION
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun isPopulated(db: SQLiteDatabase): Boolean {
        if (!isMetaVersionValid(db)) return false
        return try {
            db.rawQuery("SELECT COUNT(*) FROM quran_fts", null).use { countCursor ->
                countCursor.moveToFirst() && countCursor.getInt(0) >= MIN_EXPECTED_AYAHS
            }
        } catch (_: Exception) {
            false
        }
    }

    fun ensureIndexed(context: Context): Boolean {
        if (readyFlag) {
            val fastValid = try {
                readableDatabase.let { isMetaVersionValid(it) }
            } catch (_: Exception) {
                false
            }
            if (fastValid) return true
            readyFlag = false
        }
        synchronized(buildLock) {
            val db = try {
                writableDatabase
            } catch (_: Exception) {
                return false
            }
            if (isPopulated(db)) {
                readyFlag = true
                return true
            }

            var inserted = 0
            db.beginTransaction()
            try {
                db.execSQL("DELETE FROM quran_fts")
                val insertStmt = db.compileStatement(
                    """
                    INSERT INTO quran_fts(
                        ayah_id, surah_num, ayah_num, ar_norm, ar_text, tafsir_text
                    ) VALUES (?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                )
                try {
                    for (surahNum in 1..114) {
                        val rawJson = try {
                            context.assets.open("quran/s_${surahNum}.json")
                                .bufferedReader(Charsets.UTF_8)
                                .use { it.readText() }
                        } catch (_: Exception) {
                            continue
                        }
                        val jsonArray = JSONArray(rawJson)
                        for (i in 0 until jsonArray.length()) {
                            val tuple = jsonArray.getJSONArray(i)
                            val globalId = tuple.getInt(0)
                            val ayahNum = tuple.getInt(1)
                            val rawArabic = CoreUtils.stripBom(tuple.getString(2)).trim()
                            val cleanArabic = if (surahNum != 1 && surahNum != 9 && i == 0) {
                                QuranRepository.stripLeadingBismillah(rawArabic)
                            } else {
                                rawArabic
                            }
                            val arNorm = CoreUtils.buildIndexedArabicTextForFts(cleanArabic)
                            val tafsirText = tuple.optString(5, "")

                            insertStmt.clearBindings()
                            insertStmt.bindLong(1, globalId.toLong())
                            insertStmt.bindLong(2, surahNum.toLong())
                            insertStmt.bindLong(3, ayahNum.toLong())
                            insertStmt.bindString(4, arNorm)
                            insertStmt.bindString(5, cleanArabic)
                            insertStmt.bindString(6, tafsirText)
                            insertStmt.executeInsert()
                            inserted++
                        }
                    }
                    if (inserted >= MIN_EXPECTED_AYAHS) {
                        db.execSQL(
                            "INSERT OR REPLACE INTO index_meta(meta_key, meta_val) VALUES (?, ?)",
                            arrayOf(META_KEY_VERSION, INDEX_DATA_VERSION)
                        )
                        db.setTransactionSuccessful()
                        readyFlag = true
                    }
                } finally {
                    insertStmt.close()
                }
            } catch (_: Exception) {
                inserted = 0
            } finally {
                try {
                    db.endTransaction()
                } catch (_: Exception) {
                }
            }
            return inserted >= MIN_EXPECTED_AYAHS
        }
    }

    fun search(
        context: Context,
        rawQuery: String,
        normalizedArabicQuery: String,
        maxResults: Int
    ): List<AyahSearchResult>? {
        if (!ensureIndexed(context)) return null
        if (normalizedArabicQuery.isBlank()) return emptyList()

        val db = try {
            readableDatabase
        } catch (_: Exception) {
            return null
        }

        val candidateLimit = (maxResults * 5).coerceAtLeast(150)
        val exactPhraseMatches = ArrayList<AyahSearchResult>(minOf(maxResults, 32))
        val keywordMatches = ArrayList<AyahSearchResult>(minOf(maxResults, 32))
        val seenIds = HashSet<Int>()

        fun addCandidate(mapped: AyahSearchResult?) {
            if (mapped == null || !seenIds.add(mapped.ayah.id)) return
            if (CoreUtils.matchesNormalizedArabic(mapped.ayah.arabicText, rawQuery)) {
                exactPhraseMatches.add(mapped)
            } else {
                keywordMatches.add(mapped)
            }
        }

        // 1. Fast FTS4 prefix query across normalized Arabic & Uthmani variants
        val ftsQuery = buildFtsPrefixQuery(rawQuery)
        if (ftsQuery != null) {
            try {
                db.rawQuery(
                    """
                    SELECT ayah_id, surah_num, ayah_num, ar_text, tafsir_text
                    FROM quran_fts
                    WHERE quran_fts MATCH ?
                    LIMIT ?
                    """.trimIndent(),
                    arrayOf(ftsQuery, candidateLimit.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        addCandidate(rowToResult(cursor))
                    }
                }
            } catch (_: Exception) {
                // Continue gracefully to LIKE fallback below
            }
        }

        // 2. Fallback substring LIKE scan (catches infixes e.g. "قيوم" inside "القيوم", and short 2-char roots)
        if (exactPhraseMatches.size < maxResults) {
            val remaining = (maxResults - exactPhraseMatches.size).coerceAtLeast(10)
            val modernQuery = CoreUtils.normalizeArabicUthmaniModern(rawQuery, expandDaggerAlif = true)
            val patterns = linkedSetOf(
                "%${escapeLikePattern(normalizedArabicQuery)}%"
            ).apply {
                if (modernQuery.isNotBlank() && modernQuery != normalizedArabicQuery) {
                    add("%${escapeLikePattern(modernQuery)}%")
                }
            }
            for (arPattern in patterns) {
                try {
                    db.rawQuery(
                        """
                        SELECT ayah_id, surah_num, ayah_num, ar_text, tafsir_text
                        FROM quran_fts
                        WHERE ar_norm LIKE ? ESCAPE '\'
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(arPattern, (remaining * 3).toString())
                    ).use { cursor ->
                        while (cursor.moveToNext()) {
                            addCandidate(rowToResult(cursor))
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }

        val comparator = compareBy<AyahSearchResult>({ it.ayah.surahNumber }, { it.ayah.ayahNumber })
        val sortedExact = exactPhraseMatches.sortedWith(comparator)
        if (sortedExact.size >= maxResults) {
            return sortedExact.take(maxResults)
        }
        val sortedKeyword = keywordMatches.sortedWith(comparator)
        return (sortedExact + sortedKeyword).take(maxResults)
    }

    private fun rowToResult(cursor: android.database.Cursor): AyahSearchResult? {
        val ayahId = cursor.getInt(0)
        val surahNum = cursor.getInt(1)
        val ayahNum = cursor.getInt(2)
        val arText = cursor.getString(3)
        val tafsirText = cursor.getString(4)
        val surah = QuranRepository.curatedSurahs.getOrNull(surahNum - 1) ?: return null
        return AyahSearchResult(
            ayah = Ayah(
                id = ayahId,
                surahNumber = surahNum,
                ayahNumber = ayahNum,
                surahArabicName = surah.arabicName,
                surahEnglishName = surah.englishName,
                surahFrenchName = surah.frenchName,
                arabicText = arText,
                tafsirText = tafsirText
            ),
            surah = surah
        )
    }

    companion object {
        private const val DB_NAME = "noor_quran_search.db"
        private const val DB_VERSION = 3
        private const val META_KEY_VERSION = "fts_index_version"
        private const val INDEX_DATA_VERSION = "v5_uthmani_6236"
        private const val MIN_EXPECTED_AYAHS = 5000

        private val buildLock = Any()

        @Volatile
        private var instance: QuranSearchIndex? = null

        @Volatile
        private var readyFlag = false

        fun getInstance(context: Context): QuranSearchIndex {
            return instance ?: synchronized(this) {
                instance ?: QuranSearchIndex(context.applicationContext).also { instance = it }
            }
        }

        private fun escapeLikePattern(input: String): String {
            val sb = StringBuilder(input.length + 4)
            for (ch in input) {
                when (ch) {
                    '\\', '%', '_' -> {
                        sb.append('\\')
                        sb.append(ch)
                    }
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        private fun buildFtsPrefixQuery(rawQuery: String): String? {
            val modern = CoreUtils.normalizeArabicUthmaniModern(rawQuery, expandDaggerAlif = true)
            val fallback = CoreUtils.normalizeArabic(rawQuery, preserveDaggerAlifVariant = false)
            val base = when {
                modern.any { it in '\u0600'..'\u06FF' } -> modern
                fallback.any { it in '\u0600'..'\u06FF' } -> fallback
                else -> rawQuery
            }
            val tokens = base
                .split(Regex("\\s+"))
                .map { token -> token.filter { it.isLetterOrDigit() } }
                .filter { it.length >= 2 }
            if (tokens.isEmpty()) return null
            return tokens.joinToString(" ") { "$it*" }
        }
    }
}
