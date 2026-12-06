package com.example.data.content

import androidx.compose.runtime.Immutable
import com.example.localization.AppLanguage

@Immutable
data class AllahName(
    val id: Int,
    val arabicName: String,
    val transliteration: String,
    val meaningAr: String,
    val meaningEn: String,
    val meaningFr: String,
    val reflectionAr: String,
    val reflectionEn: String,
    val reflectionFr: String,
    val quranRef: String
) {
    fun meaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> meaningAr
        AppLanguage.ENGLISH -> meaningEn
        AppLanguage.FRENCH -> meaningFr
    }

    fun reflection(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> reflectionAr
        AppLanguage.ENGLISH -> reflectionEn
        AppLanguage.FRENCH -> reflectionFr
    }
}
