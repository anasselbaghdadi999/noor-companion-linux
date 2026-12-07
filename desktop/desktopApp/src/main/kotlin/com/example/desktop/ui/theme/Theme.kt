package com.example.desktop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.state.AppThemeMode
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.DeepMosqueGreen
import com.example.ui.theme.EmeraldPrimaryContainerDark
import com.example.ui.theme.EmeraldPrimaryContainerLight
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.GoldSecondaryContainerDark
import com.example.ui.theme.GoldSecondaryContainerLight
import com.example.ui.theme.GoldSecondaryDark
import com.example.ui.theme.GoldSecondaryLight
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.KaabaCubeDark
import com.example.ui.theme.OnBackgroundDark
import com.example.ui.theme.OnBackgroundLight
import com.example.ui.theme.OnEmeraldPrimaryContainerDark
import com.example.ui.theme.OnEmeraldPrimaryContainerLight
import com.example.ui.theme.OnEmeraldPrimaryDark
import com.example.ui.theme.OnEmeraldPrimaryLight
import com.example.ui.theme.OnGoldSecondaryContainerDark
import com.example.ui.theme.OnGoldSecondaryContainerLight
import com.example.ui.theme.OnGoldSecondaryDark
import com.example.ui.theme.OnGoldSecondaryLight
import com.example.ui.theme.OnSurfaceDark
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.OnSurfaceVariantDark
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.OnTealTertiaryContainerDark
import com.example.ui.theme.OnTealTertiaryContainerLight
import com.example.ui.theme.OnTealTertiaryDark
import com.example.ui.theme.OnTealTertiaryLight
import com.example.ui.theme.OutlineDark
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.OutlineVariantDark
import com.example.ui.theme.OutlineVariantLight
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBackground
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.SepiaPaperSurface
import com.example.ui.theme.SurfaceContainerDark
import com.example.ui.theme.SurfaceContainerHighDark
import com.example.ui.theme.SurfaceContainerHighLight
import com.example.ui.theme.SurfaceContainerLight
import com.example.ui.theme.SurfaceContainerLowDark
import com.example.ui.theme.SurfaceContainerLowLight
import com.example.ui.theme.SurfaceContainerLowestDark
import com.example.ui.theme.SurfaceContainerLowestLight
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLight
import com.example.ui.theme.SurfaceVariantDark
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.TealTertiaryContainerDark
import com.example.ui.theme.TealTertiaryContainerLight
import com.example.ui.theme.TealTertiaryDark
import com.example.ui.theme.TealTertiaryLight

private val LightScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldPrimaryLight,
    primaryContainer = EmeraldPrimaryContainerLight,
    onPrimaryContainer = OnEmeraldPrimaryContainerLight,
    secondary = GoldSecondaryLight,
    onSecondary = OnGoldSecondaryLight,
    secondaryContainer = GoldSecondaryContainerLight,
    onSecondaryContainer = OnGoldSecondaryContainerLight,
    tertiary = TealTertiaryLight,
    onTertiary = OnTealTertiaryLight,
    tertiaryContainer = TealTertiaryContainerLight,
    onTertiaryContainer = OnTealTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighLight
)

private val DarkScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldPrimaryContainerDark,
    onPrimaryContainer = OnEmeraldPrimaryContainerDark,
    secondary = GoldSecondaryDark,
    onSecondary = OnGoldSecondaryDark,
    secondaryContainer = GoldSecondaryContainerDark,
    onSecondaryContainer = OnGoldSecondaryContainerDark,
    tertiary = TealTertiaryDark,
    onTertiary = OnTealTertiaryDark,
    tertiaryContainer = TealTertiaryContainerDark,
    onTertiaryContainer = OnTealTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighDark
)

private val SepiaScheme = lightColorScheme(
    primary = DeepMosqueGreen,
    onPrimary = Color(0xFFFFFBF2),
    primaryContainer = Color(0xFFE8DCC2),
    onPrimaryContainer = SepiaPaperInk,
    secondary = SepiaPaperAccent,
    onSecondary = Color(0xFFFFFBF2),
    secondaryContainer = Color(0xFFEFE3C9),
    onSecondaryContainer = SepiaPaperInk,
    tertiary = Color(0xFF5D6B4A),
    onTertiary = Color(0xFFFFFBF2),
    tertiaryContainer = Color(0xFFE4E8D5),
    onTertiaryContainer = SepiaPaperInk,
    background = SepiaPaperBackground,
    onBackground = SepiaPaperInk,
    surface = SepiaPaperSurface,
    onSurface = SepiaPaperInk,
    surfaceVariant = Color(0xFFEADFC8),
    onSurfaceVariant = Color(0xFF5C4B36),
    outline = Color(0xFF8B7758),
    outlineVariant = SepiaPaperBorder,
    surfaceContainerLowest = Color(0xFFFFFBF2),
    surfaceContainerLow = Color(0xFFF8EFDD),
    surfaceContainer = SepiaPaperSurface,
    surfaceContainerHigh = Color(0xFFEFE4CE),
    surfaceContainerHighest = Color(0xFFE7DAC0),
    error = Color(0xFF8B2E2E)
)

val NoorTypography = Typography(
    displayLarge = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 42.sp, letterSpacing = (-0.2).sp),
    displayMedium = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 38.sp),
    displaySmall = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 34.sp),
    headlineLarge = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 25.sp, letterSpacing = 0.1.sp),
    titleSmall = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp, letterSpacing = 0.15.sp),
    bodyMedium = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.15.sp),
    bodySmall = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.25.sp),
    labelLarge = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp)
)

@Composable
fun NoorDesktopTheme(
    themeMode: AppThemeMode,
    isRtl: Boolean,
    animationsEnabled: Boolean,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> false
    }
    val scheme = when {
        themeMode == AppThemeMode.SEPIA -> SepiaScheme
        dark -> DarkScheme
        else -> LightScheme
    }
    val direction = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = scheme,
            typography = NoorTypography,
            shapes = androidx.compose.material3.Shapes(
                extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
            ),
            content = content
        )
    }
}

@Composable
private fun isSystemDark(): Boolean {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    SideEffect { }
    return isDark
}
