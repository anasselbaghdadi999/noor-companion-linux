package com.example.data.quran

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuranRepositoryTest {

    companion object {
        private fun findQuranDir(): File {
            var dir: File? = File(System.getProperty("user.dir")).absoluteFile
            while (dir != null) {
                val candidate = File(dir, "desktopApp/src/main/resources/quran")
                if (candidate.isDirectory) return candidate
                dir = dir.parentFile
            }
            error("Could not locate desktopApp/src/main/resources/quran from ${System.getProperty("user.dir")}")
        }

        init {
            val quranDir = findQuranDir()
            System.setProperty("nour.quran.dir", quranDir.absolutePath)
            require(File(quranDir, "s_1.json").isFile) { "s_1.json missing in $quranDir" }
        }
    }

    @Test
    fun `loads the opening surah with seven ayahs`() {
        val ayahs = QuranRepository.loadSurahAyahs(1)
        assertEquals(7, ayahs.size)
        assertEquals(1, ayahs.first().surahNumber)
        assertEquals(1, ayahs.first().ayahNumber)
        assertTrue(ayahs.first().arabicText.contains("بِسْمِ"), "unexpected first ayah: ${ayahs.first().arabicText}")
        assertTrue(ayahs.first().englishTranslation.isNotBlank())
        assertTrue(ayahs.first().frenchTranslation.isNotBlank())
        assertTrue(ayahs.first().tafsirText.isNotBlank())
    }

    @Test
    fun `loads a long surah without dropping ayahs`() {
        val ayahs = QuranRepository.loadSurahAyahs(2)
        assertEquals(286, ayahs.size)
        assertEquals((1..286).toList(), ayahs.map { it.ayahNumber })
    }

    @Test
    fun `all surahs together contain the full mushaf`() {
        assertEquals(6236, QuranRepository.totalAyahCount)
    }

    @Test
    fun `arabic search finds matching ayahs`() {
        val results = QuranRepository.searchAllAyahs("الرحمن", maxResults = 20)
        assertTrue(results.isNotEmpty(), "expected results for الرحمن")
        assertTrue(results.size <= 20)
    }

    @Test
    fun `surah catalog is complete`() {
        val surahs = QuranRepository.surahs()
        assertEquals(114, surahs.size)
        assertEquals((1..114).toList(), surahs.map { it.number })
    }
}
