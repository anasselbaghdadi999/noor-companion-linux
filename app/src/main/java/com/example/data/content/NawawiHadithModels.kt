package com.example.data.content

import androidx.compose.runtime.Immutable
import com.example.localization.AppLanguage

@Immutable
data class NawawiHadith(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val narratorAr: String,
    val narratorEn: String,
    val narratorFr: String,
    val arabicText: String,
    val englishTranslation: String,
    val frenchTranslation: String,
    val benefitsAr: String,
    val benefitsEn: String,
    val benefitsFr: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.FRENCH -> titleFr
    }

    fun narrator(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> narratorAr
        AppLanguage.ENGLISH -> narratorEn
        AppLanguage.FRENCH -> narratorFr
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> arabicText
        AppLanguage.ENGLISH -> englishTranslation
        AppLanguage.FRENCH -> frenchTranslation
    }

    fun benefits(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> benefitsAr
        AppLanguage.ENGLISH -> benefitsEn
        AppLanguage.FRENCH -> benefitsFr
    }
}
