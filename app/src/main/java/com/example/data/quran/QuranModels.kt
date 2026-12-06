package com.example.data.quran

import androidx.compose.runtime.Immutable

enum class RevelationType {
    MECCAN,
    MEDINAN
}

@Immutable
data class Ayah(
    val id: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahArabicName: String,
    val surahEnglishName: String,
    val surahFrenchName: String,
    val arabicText: String,
    val themeTag: String = "",
    val tafsirText: String = ""
)

@Immutable
data class CuratedSurah(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val frenchName: String,
    val englishMeaning: String,
    val frenchMeaning: String,
    val versesCount: Int,
    val revelationType: RevelationType,
    val ayahs: List<Ayah> = emptyList(),
    val juz: Int = 1
)

@Immutable
sealed class SurahLoadState {
    data object Loading : SurahLoadState()
    @Immutable
    data class Success(val ayahs: List<Ayah>, val isOfflineCached: Boolean = false) : SurahLoadState()
    @Immutable
    data class Error(val message: String) : SurahLoadState()
}

@Immutable
sealed class TafsirLoadState {
    data object Idle : TafsirLoadState()
    data object Loading : TafsirLoadState()
    @Immutable
    data class Success(val text: String) : TafsirLoadState()
    @Immutable
    data class Error(val message: String) : TafsirLoadState()
}

// AlQuran Cloud API DTOs
data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionData>
)

data class SurahEditionData(
    val number: Int,
    val name: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val ayahs: List<ApiSurahAyah>
)

data class ApiSurahAyah(
    val number: Int,
    val text: String,
    val numberInSurah: Int
)

data class AyahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<AyahEditionData>
)

data class AyahEditionData(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: AyahSurahMeta
)

data class AyahSurahMeta(
    val number: Int,
    val name: String,
    val englishName: String
)

data class SingleAyahTafsirResponse(
    val code: Int,
    val status: String,
    val data: ApiSurahAyah
)

// Disk cache wrapper
data class CachedSurahPayload(
    val surahNumber: Int,
    val ayahs: List<Ayah>
)

@Immutable
data class QuranBookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val timestampMillis: Long = System.currentTimeMillis(),
    val id: String = "${surahNumber}:${ayahNumber}",
    val label: String = ""
)

@Immutable
data class AyahSearchResult(
    val ayah: Ayah,
    val surah: CuratedSurah
)

@Immutable
data class JuzInfo(
    val juzNumber: Int,
    val arabicName: String,
    val englishName: String,
    val frenchName: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)
