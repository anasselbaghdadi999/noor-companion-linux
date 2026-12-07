package com.example.data.sebha

import com.example.localization.AppLanguage

data class TasbihPhrase(
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val translationFr: String
) {
    fun subtitle(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> transliteration
        AppLanguage.ENGLISH -> translationEn
        AppLanguage.FRENCH -> translationFr
    }
}

object SebhaPhrases {
    val list: List<TasbihPhrase> = listOf(
        TasbihPhrase("سُبْحَانَ اللَّهِ", "Subhan Allah", "Glory be to Allah", "Gloire à Allah"),
        TasbihPhrase("الْحَمْدُ لِلَّهِ", "Alhamdulillah", "Praise be to Allah", "Louange à Allah"),
        TasbihPhrase("اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", "Allah est le Plus Grand"),
        TasbihPhrase("لَا إِلَهَ إِلَّا اللَّهُ", "La ilaha illallah", "None has the right to be worshipped but Allah", "Nulle divinité sauf Allah"),
        TasbihPhrase("أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", "Je demande pardon à Allah"),
        TasbihPhrase("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "Subhan Allahi wa bihamdihi", "Glory and praise be to Allah", "Gloire et louange à Allah"),
        TasbihPhrase("لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah", "There is no power nor strength except with Allah", "Il n'y a de force ni de puissance que par Allah")
    )

    fun isMilestone(count: Int, target: Int = 33): Boolean =
        count > 0 && target > 0 && count % target == 0
}
