package com.example.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.localization.AppLanguage
import com.example.state.NumeralStyle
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

private val numeralPreference = mutableStateOf<NumeralStyle?>(null)

/** Called by DesktopState whenever settings load or change. */
fun setNumeralStyle(style: NumeralStyle?) {
    numeralPreference.value = style
}

fun resolvedNumeralStyle(language: AppLanguage): NumeralStyle =
    numeralPreference.value ?: if (language == AppLanguage.ARABIC) NumeralStyle.ARABIC else NumeralStyle.WESTERN

private fun convertDigits(value: String, toArabic: Boolean): String {
    val builder = StringBuilder(value.length)
    for (ch in value) {
        val ascii = when (ch) {
            in '0'..'9' -> ch
            in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')
            else -> null
        }
        builder.append(
            when {
                ascii == null -> ch
                toArabic -> '\u0660' + (ascii - '0')
                else -> ascii
            }
        )
    }
    return builder.toString()
}

/** Arabic-Indic or Western digits according to the user's choice (language default otherwise). */
fun localizeDigits(value: String, language: AppLanguage): String =
    convertDigits(value, resolvedNumeralStyle(language) == NumeralStyle.ARABIC)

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
    return localizeDigits(date.format(DateTimeFormatter.ofPattern(pattern, locale)), language)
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

