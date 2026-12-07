package com.example.desktop.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font as platformFont
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

private fun font(path: String, weight: FontWeight, identity: String) =
    platformFont(
        resource = path,
        weight = weight,
        style = FontStyle.Normal
    )

/**
 * Real Arabic fonts bundled with the desktop build.
 * The Android APK shipped 47 KB / 33 KB placeholder fonts with zero Arabic glyphs;
 * these files are the full OFL Cairo and Amiri families (checked with fontTools).
 */
val CairoFontFamily: FontFamily = FontFamily(
    font("fonts/Cairo-400.ttf", FontWeight.Normal, "Cairo-Regular"),
    font("fonts/Cairo-500.ttf", FontWeight.Medium, "Cairo-Medium"),
    font("fonts/Cairo-600.ttf", FontWeight.SemiBold, "Cairo-SemiBold"),
    font("fonts/Cairo-700.ttf", FontWeight.Bold, "Cairo-Bold"),
    font("fonts/Cairo-800.ttf", FontWeight.ExtraBold, "Cairo-ExtraBold")
)

val AmiriFontFamily: FontFamily = FontFamily(
    font("fonts/Amiri-Regular.ttf", FontWeight.Normal, "Amiri-Regular"),
    font("fonts/Amiri-Bold.ttf", FontWeight.Bold, "Amiri-Bold")
)

/**
 * Amiri Quran carries the Uthmani marks; Amiri is second in the family for
 * letters/fallback glyphs missing from the Quran-specific cut.
 */
val QuranFontFamily: FontFamily = FontFamily(
    font("fonts/AmiriQuran-Regular.ttf", FontWeight.Normal, "AmiriQuran-Regular"),
    font("fonts/Amiri-Regular.ttf", FontWeight.Normal, "Amiri-Quran-Fallback")
)
