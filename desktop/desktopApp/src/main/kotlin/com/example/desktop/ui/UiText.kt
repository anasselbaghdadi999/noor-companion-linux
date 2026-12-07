package com.example.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.localization.AppLanguage
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Small trilingual helper for desktop-only copy (menus, tooltips, helper text). */
fun tr(language: AppLanguage, ar: String, en: String, fr: String): String = when (language) {
    AppLanguage.ARABIC -> ar
    AppLanguage.ENGLISH -> en
    AppLanguage.FRENCH -> fr
}

fun AppLanguage.shortCode(): String = when (this) {
    AppLanguage.ARABIC -> "AR"
    AppLanguage.ENGLISH -> "EN"
    AppLanguage.FRENCH -> "FR"
}

/** Arabic-Indic digits for Arabic UI, Western digits otherwise. */
fun localizeDigits(value: String, language: AppLanguage): String {
    if (language != AppLanguage.ARABIC) return value
    val builder = StringBuilder(value.length)
    for (ch in value) {
        builder.append(if (ch in '0'..'9') ('\u0660' + (ch - '0')) else ch)
    }
    return builder.toString()
}

fun localizeDigits(value: Int, language: AppLanguage): String =
    localizeDigits(value.toString(), language)

fun localizeDigits(value: Long, language: AppLanguage): String =
    localizeDigits(value.toString(), language)

fun formatClock(totalSeconds: Long, language: AppLanguage): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    val text = if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    return localizeDigits(text, language)
}

fun formatTime(hour: Int, minute: Int, language: AppLanguage): String =
    localizeDigits("%02d:%02d".format(hour, minute), language)

fun formatGregorianLong(language: AppLanguage, date: LocalDate = LocalDate.now()): String {
    val pattern = when (language) {
        AppLanguage.ARABIC -> "EEEE، d MMMM yyyy"
        AppLanguage.ENGLISH -> "EEEE, d MMMM yyyy"
        AppLanguage.FRENCH -> "EEEE d MMMM yyyy"
    }
    val locale = when (language) {
        AppLanguage.ARABIC -> java.util.Locale.forLanguageTag("ar")
        AppLanguage.ENGLISH -> java.util.Locale.ENGLISH
        AppLanguage.FRENCH -> java.util.Locale.FRENCH
    }
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

fun todaySignature(): String = LocalDate.now().toString()

/** One shared 1-second ticker per screen; cheap and keeps countdowns live. */
@Composable
fun rememberNow(intervalMs: Long = 1000L): Long {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(intervalMs) {
        while (true) {
            now = System.currentTimeMillis()
            delay(intervalMs)
        }
    }
    return now
}

fun percent(value: Float): Int = (value * 100f).toInt().coerceIn(0, 100)

fun qiblaDirectionLabel(bearing: Double, language: AppLanguage): String {
    val normalized = ((bearing % 360.0) + 360.0) % 360.0
    val names = when (language) {
        AppLanguage.ARABIC -> listOf("الشمال", "الشمال الشرقي", "الشرق", "الجنوب الشرقي", "الجنوب", "الجنوب الغربي", "الغرب", "الشمال الغربي")
        AppLanguage.ENGLISH -> listOf("North", "North-East", "East", "South-East", "South", "South-West", "West", "North-West")
        AppLanguage.FRENCH -> listOf("Nord", "Nord-Est", "Est", "Sud-Est", "Sud", "Sud-Ouest", "Ouest", "Nord-Ouest")
    }
    val index = (((normalized + 22.5) / 45.0).toInt()) % 8
    return names[index]
}
