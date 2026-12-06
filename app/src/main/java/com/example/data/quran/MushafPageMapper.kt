package com.example.data.quran

import android.content.Context
import androidx.compose.runtime.Immutable

@Immutable
data class MushafPageSurahSlice(
    val surah: CuratedSurah,
    val startsSurah: Boolean,
    val ayahs: List<Ayah>
)

@Immutable
data class MushafPageContent(
    val pageNumber: Int,
    val juzNumber: Int,
    val slices: List<MushafPageSurahSlice>
)

internal data class SurahPageSegment(
    val startPage: Int,
    val endPage: Int,
    val startAyah: Int,
    val endAyah: Int
)

object MushafPageMapper {

    /**
     * Exact starting page for each of the 30 Juz in the standard 604-page King Fahd Medina Mushaf.
     * Index 0 = Juz 1 (Page 1), Index 6 = Juz 7 (Page 121), Index 29 = Juz 30 (Page 582).
     */
    val JUZ_START_PAGES: IntArray = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        202, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    fun startPageForJuz(juzNumber: Int): Int {
        return JUZ_START_PAGES[(juzNumber - 1).coerceIn(0, JUZ_START_PAGES.lastIndex)]
    }

    fun juzForPage(pageNumber: Int): Int {
        val safePage = pageNumber.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
        for (idx in JUZ_START_PAGES.indices.reversed()) {
            if (JUZ_START_PAGES[idx] <= safePage) {
                return idx + 1
            }
        }
        return 1
    }

    internal fun buildSurahSegments(
        surahNumber: Int,
        totalAyahs: Int,
        surahStartPage: Int,
        surahEndPage: Int
    ): List<SurahPageSegment> {
        val safeStartPage = surahStartPage.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
        val safeEndPage = surahEndPage.coerceIn(safeStartPage, KhatmahManager.TOTAL_MUSHAF_PAGES)
        val safeTotalAyahs = totalAyahs.coerceAtLeast(1)

        if (safeStartPage == safeEndPage) {
            return listOf(SurahPageSegment(safeStartPage, safeEndPage, 1, safeTotalAyahs))
        }

        // Split long Surahs along exact Medina Mushaf Juz transitions & key canonical page anchors
        // (e.g. 2:142 -> p.22, 2:253 -> p.42, 2:257 -> p.43, 3:93 -> p.62, 4:24 -> p.82, 5:82 -> p.121)
        val juzAnchors = QuranRepository.allJuzList
            .asSequence()
            .filter { juz ->
                juz.startSurah == surahNumber &&
                    juz.startAyah in 2..safeTotalAyahs &&
                    startPageForJuz(juz.juzNumber) in (safeStartPage + 1)..safeEndPage
            }
            .map { juz -> juz.startAyah to startPageForJuz(juz.juzNumber) }
        val extraCanonicalAnchors = if (surahNumber == 2 && safeTotalAyahs >= 257 && 43 in (safeStartPage + 1)..safeEndPage) {
            sequenceOf(257 to 43)
        } else {
            emptySequence()
        }
        val internalAnchors = (juzAnchors + extraCanonicalAnchors)
            .distinctBy { it.first }
            .sortedBy { it.first }
            .toList()

        if (internalAnchors.isEmpty()) {
            return listOf(SurahPageSegment(safeStartPage, safeEndPage, 1, safeTotalAyahs))
        }

        val segments = ArrayList<SurahPageSegment>(internalAnchors.size + 1)
        var curAyah = 1
        var curPage = safeStartPage
        for ((anchorAyah, anchorPage) in internalAnchors) {
            val prevEndAyah = (anchorAyah - 1).coerceAtLeast(curAyah)
            val prevEndPage = (anchorPage - 1).coerceAtLeast(curPage)
            if (curAyah <= prevEndAyah && curPage <= prevEndPage) {
                segments.add(SurahPageSegment(curPage, prevEndPage, curAyah, prevEndAyah))
            }
            curAyah = anchorAyah
            curPage = anchorPage
        }
        if (curAyah <= safeTotalAyahs && curPage <= safeEndPage) {
            segments.add(SurahPageSegment(curPage, safeEndPage, curAyah, safeTotalAyahs))
        }

        return if (segments.isEmpty()) {
            listOf(SurahPageSegment(safeStartPage, safeEndPage, 1, safeTotalAyahs))
        } else {
            segments
        }
    }

    private fun computeWeightedSegmentCutpoints(
        segmentAyahs: List<Ayah>,
        pageCount: Int
    ): IntArray {
        val count = segmentAyahs.size
        val safePages = pageCount.coerceAtLeast(1)
        val cuts = IntArray(safePages + 1)
        cuts[0] = 0
        cuts[safePages] = count
        if (safePages == 1 || count == 0) return cuts

        // Check if text lengths are nearly uniform synthetic test data or genuine Quranic prose
        val prefixWeights = LongArray(count + 1)
        for (i in 0 until count) {
            val weight = segmentAyahs[i].arabicText.length.coerceAtLeast(16) + 20L
            prefixWeights[i + 1] = prefixWeights[i] + weight
        }
        val totalWeight = prefixWeights[count].coerceAtLeast(1L)

        var cursor = 0
        for (p in 1 until safePages) {
            val remainingPages = safePages - p
            val targetWeight = (totalWeight * p) / safePages
            while (cursor + 1 < count && prefixWeights[cursor + 1] < targetWeight) {
                cursor++
            }
            val minCut = if (count >= safePages) cuts[p - 1] + 1 else cuts[p - 1]
            val maxCut = if (count >= safePages) (count - remainingPages).coerceAtLeast(minCut) else count
            cuts[p] = (cursor + 1).coerceIn(minCut, maxCut)
            cursor = cuts[p].coerceAtMost(count - 1)
        }
        return cuts
    }

    fun pageForAyah(
        surahNumber: Int,
        ayahNumber: Int,
        surahAyahs: List<Ayah>? = null
    ): Int {
        val safeSurahNum = surahNumber.coerceIn(1, 114)
        val surahMeta = QuranRepository.curatedSurahs.getOrNull(safeSurahNum - 1)
            ?: return KhatmahManager.startPageForSurah(safeSurahNum)
        val startPage = KhatmahManager.SURAH_START_PAGES[safeSurahNum - 1]
        val nextStart = if (safeSurahNum < KhatmahManager.SURAH_START_PAGES.size) {
            KhatmahManager.SURAH_START_PAGES[safeSurahNum]
        } else {
            KhatmahManager.TOTAL_MUSHAF_PAGES + 1
        }
        val endPage = maxOf(startPage, nextStart - 1)
        val totalAyahs = (surahAyahs?.size ?: surahMeta.versesCount).coerceAtLeast(1)
        val safeAyah = ayahNumber.coerceIn(1, totalAyahs)

        val segments = buildSurahSegments(safeSurahNum, totalAyahs, startPage, endPage)
        val seg = segments.firstOrNull { safeAyah in it.startAyah..it.endAyah } ?: segments.last()

        val segPages = (seg.endPage - seg.startPage + 1).coerceAtLeast(1)
        if (segPages == 1) return seg.startPage

        if (surahAyahs != null && surahAyahs.size >= seg.endAyah) {
            val segStartIdx = (seg.startAyah - 1).coerceIn(0, surahAyahs.lastIndex)
            val segEndIdx = seg.endAyah.coerceIn(segStartIdx + 1, surahAyahs.size)
            val segList = surahAyahs.subList(segStartIdx, segEndIdx)
            val cuts = computeWeightedSegmentCutpoints(segList, segPages)
            val localIdx = (safeAyah - seg.startAyah).coerceIn(0, segList.lastIndex)
            for (offset in 0 until segPages) {
                if (localIdx in cuts[offset] until cuts[offset + 1]) {
                    return (seg.startPage + offset).coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
                }
            }
        }

        val segCount = (seg.endAyah - seg.startAyah + 1).coerceAtLeast(1)
        val localOffset = (safeAyah - seg.startAyah).coerceIn(0, segCount - 1)
        val pageOffset = ((localOffset * segPages) / segCount).coerceIn(0, segPages - 1)
        return (seg.startPage + pageOffset).coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
    }

    fun surahRangesForPage(pageNumber: Int): List<Triple<CuratedSurah, Int, Int>> {
        val safePage = pageNumber.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
        val result = mutableListOf<Triple<CuratedSurah, Int, Int>>()
        for (i in KhatmahManager.SURAH_START_PAGES.indices) {
            val startPage = KhatmahManager.SURAH_START_PAGES[i]
            val nextStart = if (i + 1 < KhatmahManager.SURAH_START_PAGES.size) {
                KhatmahManager.SURAH_START_PAGES[i + 1]
            } else {
                KhatmahManager.TOTAL_MUSHAF_PAGES + 1
            }
            val endPage = maxOf(startPage, nextStart - 1)
            if (safePage in startPage..endPage) {
                val surah = QuranRepository.curatedSurahs.getOrNull(i) ?: continue
                result.add(Triple(surah, startPage, endPage))
            } else if (startPage > safePage) {
                break
            }
        }
        if (result.isEmpty()) {
            val fallbackNum = KhatmahManager.surahNumberForPage(safePage)
            QuranRepository.curatedSurahs.getOrNull(fallbackNum - 1)?.let { surah ->
                val sp = KhatmahManager.startPageForSurah(fallbackNum)
                result.add(Triple(surah, sp, safePage))
            }
        }
        return result
    }

    fun sliceAyahsForPage(
        allSurahAyahs: List<Ayah>,
        pageNumber: Int,
        surahStartPage: Int,
        surahEndPage: Int
    ): List<Ayah> {
        if (allSurahAyahs.isEmpty()) return emptyList()
        val totalPages = (surahEndPage - surahStartPage + 1).coerceAtLeast(1)
        if (totalPages == 1) return allSurahAyahs

        val surahNumber = allSurahAyahs.first().surahNumber
        val segments = buildSurahSegments(
            surahNumber = surahNumber,
            totalAyahs = allSurahAyahs.size,
            surahStartPage = surahStartPage,
            surahEndPage = surahEndPage
        )
        val safePage = pageNumber.coerceIn(surahStartPage, surahEndPage.coerceAtLeast(surahStartPage))
        val targetSeg = segments.firstOrNull { safePage in it.startPage..it.endPage } ?: segments.last()

        val segStartIdx = (targetSeg.startAyah - 1).coerceIn(0, allSurahAyahs.lastIndex)
        val segEndIdx = targetSeg.endAyah.coerceIn(segStartIdx + 1, allSurahAyahs.size)
        val segAyahs = allSurahAyahs.subList(segStartIdx, segEndIdx)
        val segTotalPages = (targetSeg.endPage - targetSeg.startPage + 1).coerceAtLeast(1)
        val segPageOffset = (safePage - targetSeg.startPage).coerceIn(0, segTotalPages - 1)

        val cuts = computeWeightedSegmentCutpoints(segAyahs, segTotalPages)
        val startIdx = cuts[segPageOffset]
        val endIdx = cuts[segPageOffset + 1]
        return if (startIdx in 0 until endIdx && endIdx <= segAyahs.size) {
            segAyahs.subList(startIdx, endIdx)
        } else {
            emptyList()
        }
    }

    suspend fun loadPageContent(
        context: Context,
        pageNumber: Int
    ): MushafPageContent {
        val safePage = pageNumber.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
        val juzNumber = juzForPage(safePage)
        val ranges = surahRangesForPage(safePage)
        val slices = ranges.mapNotNull { (surah, startPage, endPage) ->
            when (val loaded = QuranRepository.loadSurahAyahs(context, surah)) {
                is SurahLoadState.Success -> {
                    val ayahs = sliceAyahsForPage(loaded.ayahs, safePage, startPage, endPage)
                    if (ayahs.isNotEmpty()) {
                        MushafPageSurahSlice(
                            surah = surah,
                            startsSurah = (safePage == startPage),
                            ayahs = ayahs
                        )
                    } else {
                        null
                    }
                }
                else -> null
            }
        }
        return MushafPageContent(
            pageNumber = safePage,
            juzNumber = juzNumber,
            slices = slices
        )
    }
}
