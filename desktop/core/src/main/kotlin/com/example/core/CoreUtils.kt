package com.example.core

import com.example.localization.AppLanguage
import java.util.Locale

object CoreUtils {

    private fun isArabicDiacriticOrMark(ch: Char): Boolean {
        val code = ch.code
        return ch == '\u0640' ||
            ch == '\uFEFF' ||
            code in 0x064B..0x065F ||
            code in 0x06D6..0x06ED ||
            code in 0x0610..0x061A
    }

    private fun nextBaseArabicChar(input: String, startIdx: Int): Char {
        var idx = startIdx
        while (idx < input.length) {
            val ch = input[idx]
            if (ch != '\u0670' && !isArabicDiacriticOrMark(ch)) {
                return ch
            }
            idx++
        }
        return '\u0000'
    }

    private fun hasMoreBaseCharsInWord(input: String, startIdx: Int): Boolean {
        var idx = startIdx
        while (idx < input.length) {
            val ch = input[idx]
            if (ch.isWhitespace()) return false
            if (ch != '\u0670' && !isArabicDiacriticOrMark(ch)) {
                return true
            }
            idx++
        }
        return false
    }

    /**
     * Single source-of-truth Arabic normalizer for Quran, Azkar, Hadith, Ruqyah, and Asma ul Husna search.
     * - Removes UTF-8 BOM (\uFEFF), Tatweel (\u0640), standard harakat (\u064B..\u065F), and Quranic stop marks (\u06D6..\u06ED).
     * - Handles dagger alif (\u0670) accurately:
     *   - After waw before taa marbuta (e.g. "ٱلصَّلَوٰة" -> "الصلاه"): replaces waw with regular alif.
     *   - After waw before non-taa-marbuta (e.g. "ٱلسَّمَٰوَٰت"): preserves waw and appends alif when [preserveDaggerAlifVariant] is true ("السماوات").
     *   - After yaa ('ي', e.g. "يَٰٓأَيُّهَا", "يَٰمُوسَىٰ"): NEVER replaces 'ي' with 'ا'; keeps 'ي' and appends 'ا' when [preserveDaggerAlifVariant] is true.
     *   - After alif maqsura ('ى', e.g. "مُوسَىٰ"): keeps normalized 'ي' so "موسى" ("موسي") always matches "مُوسَىٰ".
     *   - After any other letter (e.g. "ٱلْكِتَٰب", "ٱلرَّحْمَٰن"): omits \u0670 by default, or appends 'ا' when [preserveDaggerAlifVariant] is true.
     * - Unifies alif forms (أ إ آ ٱ -> ا), taa marbuta (ة -> ه), and alif maqsura (ى -> ي).
     */
    fun normalizeArabic(
        input: String,
        preserveDaggerAlifVariant: Boolean = false
    ): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length)
        var prevBaseChar = '\u0000'
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                isArabicDiacriticOrMark(ch) -> Unit
                ch == '\u0670' -> {
                    when (prevBaseChar) {
                        'و' -> {
                            val nextBase = nextBaseArabicChar(input, i + 1)
                            if (nextBase == 'ة' || nextBase == 'ه') {
                                if (sb.isNotEmpty() && sb[sb.length - 1] == 'و') {
                                    sb.setCharAt(sb.length - 1, 'ا')
                                }
                            } else if (preserveDaggerAlifVariant) {
                                sb.append('ا')
                            }
                        }
                        'ى' -> Unit
                        'ي' -> {
                            if (preserveDaggerAlifVariant) {
                                sb.append('ا')
                            }
                        }
                        else -> {
                            if (preserveDaggerAlifVariant) {
                                sb.append('ا')
                            }
                        }
                    }
                }
                ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' -> {
                    sb.append('ا')
                    prevBaseChar = ch
                }
                ch == 'ى' -> {
                    sb.append('ي')
                    prevBaseChar = 'ى'
                }
                ch == 'ة' -> {
                    sb.append('ه')
                    prevBaseChar = 'ة'
                }
                else -> {
                    sb.append(ch)
                    prevBaseChar = ch
                }
            }
            i++
        }
        return sb.toString().trim()
    }

    /**
     * Converts Uthmani Quranic orthography to modern standard Arabic spelling for search matching:
     * - Uthmani hamza-on-tatweel (`ـٔ`) -> `ئ` (or skipped before `ا`, e.g. `شَيْـًٔا` -> `شيئا`, `ٱلسَّيِّـَٔاتِ` -> `السيئات`)
     * - Standalone hamza before alif (`ءا` -> `ا`, e.g. `ءَامَنُوا۟` -> `امنوا`, `ٱلْءَاخِرَةِ` -> `الاخره`)
     * - Standalone hamza before yaa (`ءي` -> `ئي`, e.g. `إِسْرَٰٓءِيلَ` -> `اسرائيل`)
     * - Medial small high yeh (`ۦ`) -> `ي` (e.g. `إِبْرَٰهِۦمَ` -> `ابرهيم` / `ابراهيم`)
     * - Medial small high waw (`ۥ`) -> `و` (e.g. `دَاوُۥدُ` -> `داوود`)
     */
    fun normalizeArabicUthmaniModern(
        input: String,
        expandDaggerAlif: Boolean = true,
        tatweelHamzaReplacement: Char = 'ئ'
    ): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length + 4)
        var prevBaseChar = '\u0000'
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch == '\u0640' && i + 1 < input.length && input[i + 1] == '\u0654' -> {
                    sb.append(tatweelHamzaReplacement)
                    prevBaseChar = tatweelHamzaReplacement
                    i += 2
                    continue
                }
                ch == '\u06E6' -> {
                    if (hasMoreBaseCharsInWord(input, i + 1)) {
                        sb.append('ي')
                        prevBaseChar = 'ي'
                    }
                }
                ch == '\u06E5' -> {
                    if (hasMoreBaseCharsInWord(input, i + 1)) {
                        sb.append('و')
                        prevBaseChar = 'و'
                    }
                }
                isArabicDiacriticOrMark(ch) -> Unit
                ch == '\u0670' -> {
                    when (prevBaseChar) {
                        'و' -> {
                            val nextBase = nextBaseArabicChar(input, i + 1)
                            if (nextBase == 'ة' || nextBase == 'ه') {
                                if (sb.isNotEmpty() && sb[sb.length - 1] == 'و') {
                                    sb.setCharAt(sb.length - 1, 'ا')
                                }
                            } else if (expandDaggerAlif) {
                                sb.append('ا')
                            }
                        }
                        'ى' -> Unit
                        'ي' -> {
                            if (expandDaggerAlif) {
                                sb.append('ا')
                            }
                        }
                        else -> {
                            if (expandDaggerAlif) {
                                sb.append('ا')
                            }
                        }
                    }
                }
                ch == 'ء' -> {
                    val nextBase = nextBaseArabicChar(input, i + 1)
                    when (nextBase) {
                        'ا', 'أ', 'إ', 'آ', 'ٱ' -> Unit
                        'ي', 'ى' -> {
                            sb.append('ئ')
                            prevBaseChar = 'ئ'
                        }
                        else -> {
                            sb.append('ء')
                            prevBaseChar = 'ء'
                        }
                    }
                }
                ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' -> {
                    sb.append('ا')
                    prevBaseChar = ch
                }
                ch == 'ى' -> {
                    sb.append('ي')
                    prevBaseChar = 'ى'
                }
                ch == 'ة' -> {
                    sb.append('ه')
                    prevBaseChar = 'ة'
                }
                else -> {
                    sb.append(ch)
                    prevBaseChar = ch
                }
            }
            i++
        }
        return sb.toString().trim()
    }

    /**
     * Detects Uthmani vocative `يَٰ...` prefix (e.g. `يَٰٓأَيُّهَا`, `يَٰبَنِىٓ`, `يَٰمُوسَىٰ`, `يَٰٓـَٔادَمُ`)
     * and returns the substring after `يَٰ` so it can be indexed/matched as `"يا"` + remainder.
     */
    private fun extractUthmaniYaPrefixRemainder(rawWord: String): String? {
        if (rawWord.isEmpty() || rawWord[0] != 'ي') return null
        var idx = 1
        var sawDaggerAlif = false
        while (idx < rawWord.length) {
            val ch = rawWord[idx]
            if (ch == '\u0670') {
                sawDaggerAlif = true
                idx++
                break
            }
            if (isArabicDiacriticOrMark(ch)) {
                idx++
            } else {
                break
            }
        }
        if (!sawDaggerAlif) return null
        while (idx < rawWord.length && (rawWord[idx] == '\u0653' || rawWord[idx] == '\u0654' || rawWord[idx] == '\u0640')) {
            idx++
        }
        val remainder = rawWord.substring(idx)
        return if (remainder.any { !isArabicDiacriticOrMark(it) && it != '\u0670' }) remainder else null
    }

    private fun buildWordSearchVariants(rawWord: String): Set<String> {
        val variants = LinkedHashSet<String>(6)
        normalizeArabic(rawWord, preserveDaggerAlifVariant = false).takeIf { it.isNotEmpty() }?.let { variants.add(it) }
        normalizeArabic(rawWord, preserveDaggerAlifVariant = true).takeIf { it.isNotEmpty() }?.let { variants.add(it) }
        normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = false).takeIf { it.isNotEmpty() }?.let { variants.add(it) }
        normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = true).takeIf { it.isNotEmpty() }?.let { variants.add(it) }
        if (rawWord.contains('\u0654')) {
            normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = false, tatweelHamzaReplacement = 'ا')
                .takeIf { it.isNotEmpty() }?.let { variants.add(it) }
            normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = true, tatweelHamzaReplacement = 'ا')
                .takeIf { it.isNotEmpty() }?.let { variants.add(it) }
        }
        return variants
    }

    private fun tokenizeForWordStream(
        text: String,
        splitUthmaniYa: Boolean
    ): List<Set<String>> {
        val rawWords = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val result = ArrayList<Set<String>>(rawWords.size + 2)
        for (rawWord in rawWords) {
            val splitRemainder = if (splitUthmaniYa) extractUthmaniYaPrefixRemainder(rawWord) else null
            if (splitRemainder != null) {
                result.add(setOf("يا"))
                val remVariants = buildWordSearchVariants(splitRemainder)
                if (remVariants.isNotEmpty()) {
                    result.add(remVariants)
                }
            } else {
                val wordVariants = buildWordSearchVariants(rawWord)
                if (wordVariants.isNotEmpty()) {
                    result.add(wordVariants)
                }
            }
        }
        return result
    }

    private fun matchesWordSequences(
        haystackTokens: List<Set<String>>,
        queryTokens: List<Set<String>>
    ): Boolean {
        if (queryTokens.isEmpty()) return true
        if (queryTokens.size > haystackTokens.size) return false

        if (queryTokens.size == 1) {
            val qVariants = queryTokens[0]
            return haystackTokens.any { hVariants ->
                hVariants.any { hv ->
                    qVariants.any { qv -> hv.contains(qv) }
                }
            }
        }

        val k = queryTokens.size
        val lastIdx = haystackTokens.size - k
        for (start in 0..lastIdx) {
            var allMatched = true
            for (offset in 0 until k) {
                val hVariants = haystackTokens[start + offset]
                val qVariants = queryTokens[offset]
                val matched = when (offset) {
                    0 -> hVariants.any { hv ->
                        qVariants.any { qv ->
                            hv == qv || hv.endsWith(qv) || (qv.length >= 3 && hv.contains(qv))
                        }
                    }
                    k - 1 -> hVariants.any { hv ->
                        qVariants.any { qv ->
                            hv == qv || hv.startsWith(qv) || (qv.length >= 2 && hv.contains(qv))
                        }
                    }
                    else -> hVariants.any { hv ->
                        qVariants.any { qv -> hv == qv }
                    }
                }
                if (!matched) {
                    allMatched = false
                    break
                }
            }
            if (allMatched) return true
        }
        return false
    }

    /**
     * Builds the combined normalized Arabic index string stored in SQLite FTS4 for an Ayah,
     * preserving default Uthmani spelling, dagger-alif expanded spelling, modern hamza/yeh/waw
     * orthography, and split vocative `يا ...` tokens so FTS4 matches every standard Arabic query.
     */
    fun buildIndexedArabicTextForFts(rawArabic: String): String {
        val rawWords = rawArabic.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val defaultWords = ArrayList<String>(rawWords.size)
        val daggerVariantWords = ArrayList<String>(rawWords.size)
        val modernWords = ArrayList<String>(rawWords.size + 2)

        for (rawWord in rawWords) {
            defaultWords.add(normalizeArabic(rawWord, preserveDaggerAlifVariant = false))
            daggerVariantWords.add(normalizeArabic(rawWord, preserveDaggerAlifVariant = true))

            val yaRemainder = extractUthmaniYaPrefixRemainder(rawWord)
            if (yaRemainder != null) {
                modernWords.add("يا")
                val remMod = normalizeArabicUthmaniModern(yaRemainder, expandDaggerAlif = true)
                if (remMod.isNotEmpty()) modernWords.add(remMod)
                val remModNoAlif = normalizeArabicUthmaniModern(yaRemainder, expandDaggerAlif = false)
                if (remModNoAlif.isNotEmpty() && remModNoAlif != remMod) modernWords.add(remModNoAlif)
            } else {
                val modExpanded = normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = true)
                if (modExpanded.isNotEmpty()) modernWords.add(modExpanded)
                val modDefault = normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = false)
                if (modDefault.isNotEmpty() && modDefault != modExpanded) modernWords.add(modDefault)
                if (rawWord.contains('\u0654')) {
                    val alt = normalizeArabicUthmaniModern(rawWord, expandDaggerAlif = false, tatweelHamzaReplacement = 'ا')
                    if (alt.isNotEmpty()) modernWords.add(alt)
                }
            }
        }

        val combined = LinkedHashSet<String>(3)
        defaultWords.filter { it.isNotEmpty() }.joinToString(" ").takeIf { it.isNotEmpty() }?.let { combined.add(it) }
        daggerVariantWords.filter { it.isNotEmpty() }.joinToString(" ").takeIf { it.isNotEmpty() }?.let { combined.add(it) }
        modernWords.filter { it.isNotEmpty() }.joinToString(" ").takeIf { it.isNotEmpty() }?.let { combined.add(it) }
        return combined.joinToString(" ")
    }

    fun matchesNormalizedArabic(
        haystack: String,
        rawQuery: String
    ): Boolean {
        val qDefault = normalizeArabic(rawQuery, preserveDaggerAlifVariant = false)
        if (qDefault.isEmpty()) return true
        val hDefault = normalizeArabic(haystack, preserveDaggerAlifVariant = false)
        if (hDefault.contains(qDefault)) return true

        val hVariant = normalizeArabic(haystack, preserveDaggerAlifVariant = true)
        val qVariant = normalizeArabic(rawQuery, preserveDaggerAlifVariant = true)
        if (hVariant.contains(qDefault) || hDefault.contains(qVariant) || hVariant.contains(qVariant)) {
            return true
        }

        val qJoined = if (qDefault.contains("يا ")) qDefault.replace("يا ", "يا") else qDefault
        if (qJoined != qDefault && (hVariant.contains(qJoined) || hDefault.contains(qJoined))) {
            return true
        }

        val queryTokens = tokenizeForWordStream(rawQuery, splitUthmaniYa = false)
        if (queryTokens.isEmpty()) return false

        val joinedHaystack = tokenizeForWordStream(haystack, splitUthmaniYa = false)
        if (matchesWordSequences(joinedHaystack, queryTokens)) {
            return true
        }

        val splitHaystack = tokenizeForWordStream(haystack, splitUthmaniYa = true)
        if (matchesWordSequences(splitHaystack, queryTokens)) {
            return true
        }

        // Also match if user wrote "يا أيها" in query and haystack kept joined or vice-versa
        val splitQuery = tokenizeForWordStream(rawQuery, splitUthmaniYa = true)
        if (splitQuery != queryTokens && matchesWordSequences(splitHaystack, splitQuery)) {
            return true
        }

        return false
    }

    /**
     * Computes whole-word character ranges inside [originalText] matching [rawQuery]
     * so Arabic ligatures and diacritics remain completely intact when highlighted in UI.
     */
    fun findArabicHighlightRanges(
        originalText: String,
        rawQuery: String
    ): List<IntRange> {
        if (originalText.isBlank() || rawQuery.isBlank()) return emptyList()
        val queryTokens = tokenizeForWordStream(rawQuery, splitUthmaniYa = false)
            .filter { variants -> variants.any { it.length >= 2 } }
        if (queryTokens.isEmpty()) return emptyList()

        val wordSpans = ArrayList<IntRange>()
        var idx = 0
        while (idx < originalText.length) {
            while (idx < originalText.length && originalText[idx].isWhitespace()) idx++
            if (idx >= originalText.length) break
            val start = idx
            while (idx < originalText.length && !originalText[idx].isWhitespace()) idx++
            wordSpans.add(start until idx)
        }
        if (wordSpans.isEmpty()) return emptyList()

        val matchedIndices = HashSet<Int>()
        // Try contiguous phrase match first (joined then split vocative Ya)
        if (queryTokens.size >= 2) {
            for (i in 0..(wordSpans.size - queryTokens.size)) {
                var ok = true
                for (off in queryTokens.indices) {
                    val wordText = originalText.substring(wordSpans[i + off].first, wordSpans[i + off].last + 1)
                    val hVariants = buildWordSearchVariants(wordText)
                    val qVariants = queryTokens[off]
                    val hit = when (off) {
                        0 -> hVariants.any { hv -> qVariants.any { qv -> hv == qv || hv.endsWith(qv) || (qv.length >= 3 && hv.contains(qv)) } }
                        queryTokens.lastIndex -> hVariants.any { hv -> qVariants.any { qv -> hv == qv || hv.startsWith(qv) || (qv.length >= 2 && hv.contains(qv)) } }
                        else -> hVariants.any { hv -> qVariants.any { qv -> hv == qv } }
                    }
                    if (!hit) {
                        ok = false
                        break
                    }
                }
                if (ok) {
                    for (off in queryTokens.indices) matchedIndices.add(i + off)
                }
            }
        }

        // Fallback: highlight individual matching words (handles vocative `يا أيها`, single-word, and keyword co-occurrence)
        if (matchedIndices.isEmpty()) {
            for ((wordIdx, span) in wordSpans.withIndex()) {
                val wordText = originalText.substring(span.first, span.last + 1)
                val hVariants = buildWordSearchVariants(wordText).toMutableSet()
                extractUthmaniYaPrefixRemainder(wordText)?.let { rem ->
                    hVariants.addAll(buildWordSearchVariants(rem))
                }
                val hitsAnyQueryWord = queryTokens.any { qVariants ->
                    qVariants.any { qv ->
                        qv.length >= 2 && hVariants.any { hv -> hv.contains(qv) }
                    }
                }
                if (hitsAnyQueryWord) {
                    matchedIndices.add(wordIdx)
                }
            }
        }

        if (matchedIndices.isEmpty()) return emptyList()
        return matchedIndices.sorted().map { wordSpans[it] }
    }

    fun stripBom(input: String): String {
        return if (input.startsWith('\uFEFF')) input.substring(1) else input
    }

    fun toWesternDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTime24(hour24: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour24.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun formatTime12(hour24: Int, minute: Int, language: AppLanguage): String {
        val h24 = hour24.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val period = when (language) {
            AppLanguage.ARABIC -> if (h24 >= 12) "م" else "ص"
            AppLanguage.ENGLISH, AppLanguage.FRENCH -> if (h24 >= 12) "PM" else "AM"
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, m, period)
    }

    fun listSeparator(language: AppLanguage): String {
        return if (language == AppLanguage.ARABIC) "، " else ", "
    }

    fun joinLocalized(language: AppLanguage, parts: List<String>): String {
        return parts.filter { it.isNotBlank() }.joinToString(listSeparator(language))
    }

    fun formatPercent(value: Int): String {
        return String.format(Locale.US, "%d%%", value.coerceIn(0, 100))
    }
}
