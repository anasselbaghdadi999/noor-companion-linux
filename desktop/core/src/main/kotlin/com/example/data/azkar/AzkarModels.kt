package com.example.data.azkar


enum class AzkarCategory {
    MORNING,
    EVENING,
    TRAVEL,
    AFTER_PRAYER,
    SLEEP,
    WAKING_UP,
    HOME_ENTERING,
    MOSQUE,
    FOOD_DRINK,
    ANXIETY_RELIEF,
    WUDU,
    RAIN_WIND,
    PROTECTION_RUQYAH,
    PRAISE_GRATITUDE,
    MAJLIS,
    QURANIC_DUAS
}

data class ZikrItem(
    val id: Int,
    val category: AzkarCategory,
    val arabicText: String,
    val englishTranslation: String,
    val frenchTranslation: String,
    val virtue: String,
    val targetCount: Int,
    val reference: String
)
