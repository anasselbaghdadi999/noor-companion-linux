package com.example.localization

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isRtl: Boolean
) {
    ARABIC(
        code = "ar",
        displayName = "Arabic",
        nativeName = "العربية",
        isRtl = true
    ),
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        isRtl = false
    ),
    FRENCH(
        code = "fr",
        displayName = "French",
        nativeName = "Français",
        isRtl = false
    );

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}
