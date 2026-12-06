package com.example.data.hadith

import androidx.compose.runtime.Immutable
import com.example.localization.AppLanguage

@Immutable
data class DailyHadith(
    val id: Int,
    val arabicText: String,
    val englishText: String,
    val frenchText: String,
    val narratorArabic: String,
    val narratorEnglish: String,
    val narratorFrench: String,
    val sourceArabic: String,
    val sourceEnglish: String,
    val sourceFrench: String,
    val gradeArabic: String,
    val gradeEnglish: String,
    val gradeFrench: String,
    val topicArabic: String,
    val topicEnglish: String,
    val topicFrench: String
) {
    fun text(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> arabicText
        AppLanguage.ENGLISH -> englishText
        AppLanguage.FRENCH -> frenchText
    }

    fun narrator(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> narratorArabic
        AppLanguage.ENGLISH -> narratorEnglish
        AppLanguage.FRENCH -> narratorFrench
    }

    fun source(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> sourceArabic
        AppLanguage.ENGLISH -> sourceEnglish
        AppLanguage.FRENCH -> sourceFrench
    }

    fun grade(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> gradeArabic
        AppLanguage.ENGLISH -> gradeEnglish
        AppLanguage.FRENCH -> gradeFrench
    }

    fun topic(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> topicArabic
        AppLanguage.ENGLISH -> topicEnglish
        AppLanguage.FRENCH -> topicFrench
    }

    fun formatForSharing(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> "« $arabicText »\n\n${narratorArabic}\n${sourceArabic} (${gradeArabic})"
        AppLanguage.ENGLISH -> "“$englishText”\n\n$arabicText\n\n$narratorEnglish\n$sourceEnglish ($gradeEnglish)"
        AppLanguage.FRENCH -> "« $frenchText »\n\n$arabicText\n\n$narratorFrench\n$sourceFrench ($gradeFrench)"
    }
}
