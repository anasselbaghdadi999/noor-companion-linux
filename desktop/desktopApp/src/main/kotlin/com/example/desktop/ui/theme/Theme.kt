package com.example.desktop.ui.theme

import androidx.compose.material3.ColorScheme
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
import com.example.state.AppColorTheme
import com.example.state.AppThemeMode
import com.example.ui.theme.AmberSecondaryContainerDark
import com.example.ui.theme.AmberSecondaryContainerLight
import com.example.ui.theme.AmberSecondaryDark
import com.example.ui.theme.AmberSecondaryLight
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BronzeSecondaryContainerDark
import com.example.ui.theme.BronzeSecondaryContainerLight
import com.example.ui.theme.BronzeSecondaryDark
import com.example.ui.theme.BronzeSecondaryLight
import com.example.ui.theme.BurgundyBackgroundDark
import com.example.ui.theme.BurgundyBackgroundLight
import com.example.ui.theme.BurgundyOnBackgroundDark
import com.example.ui.theme.BurgundyOnBackgroundLight
import com.example.ui.theme.BurgundyOnSurfaceDark
import com.example.ui.theme.BurgundyOnSurfaceLight
import com.example.ui.theme.BurgundyOnSurfaceVariantDark
import com.example.ui.theme.BurgundyOnSurfaceVariantLight
import com.example.ui.theme.BurgundyOutlineDark
import com.example.ui.theme.BurgundyOutlineLight
import com.example.ui.theme.BurgundyOutlineVariantDark
import com.example.ui.theme.BurgundyOutlineVariantLight
import com.example.ui.theme.BurgundyPrimaryContainerDark
import com.example.ui.theme.BurgundyPrimaryContainerLight
import com.example.ui.theme.BurgundyPrimaryDark
import com.example.ui.theme.BurgundyPrimaryLight
import com.example.ui.theme.BurgundySurfaceContainerDark
import com.example.ui.theme.BurgundySurfaceContainerHighDark
import com.example.ui.theme.BurgundySurfaceContainerHighLight
import com.example.ui.theme.BurgundySurfaceContainerLight
import com.example.ui.theme.BurgundySurfaceContainerLowDark
import com.example.ui.theme.BurgundySurfaceContainerLowLight
import com.example.ui.theme.BurgundySurfaceContainerLowestDark
import com.example.ui.theme.BurgundySurfaceContainerLowestLight
import com.example.ui.theme.BurgundySurfaceDark
import com.example.ui.theme.BurgundySurfaceLight
import com.example.ui.theme.BurgundySurfaceVariantDark
import com.example.ui.theme.BurgundySurfaceVariantLight
import com.example.ui.theme.BurgundyTertiaryContainerDark
import com.example.ui.theme.BurgundyTertiaryContainerLight
import com.example.ui.theme.BurgundyTertiaryDark
import com.example.ui.theme.BurgundyTertiaryLight
import com.example.ui.theme.DeepMosqueGreen
import com.example.ui.theme.DeepTealBackgroundDark
import com.example.ui.theme.DeepTealBackgroundLight
import com.example.ui.theme.DeepTealOnBackgroundDark
import com.example.ui.theme.DeepTealOnBackgroundLight
import com.example.ui.theme.DeepTealOnSurfaceDark
import com.example.ui.theme.DeepTealOnSurfaceLight
import com.example.ui.theme.DeepTealOnSurfaceVariantDark
import com.example.ui.theme.DeepTealOnSurfaceVariantLight
import com.example.ui.theme.DeepTealOutlineDark
import com.example.ui.theme.DeepTealOutlineLight
import com.example.ui.theme.DeepTealOutlineVariantDark
import com.example.ui.theme.DeepTealOutlineVariantLight
import com.example.ui.theme.DeepTealPrimaryContainerDark
import com.example.ui.theme.DeepTealPrimaryContainerLight
import com.example.ui.theme.DeepTealPrimaryDark
import com.example.ui.theme.DeepTealPrimaryLight
import com.example.ui.theme.DeepTealSurfaceContainerDark
import com.example.ui.theme.DeepTealSurfaceContainerHighDark
import com.example.ui.theme.DeepTealSurfaceContainerHighLight
import com.example.ui.theme.DeepTealSurfaceContainerLight
import com.example.ui.theme.DeepTealSurfaceContainerLowDark
import com.example.ui.theme.DeepTealSurfaceContainerLowLight
import com.example.ui.theme.DeepTealSurfaceContainerLowestDark
import com.example.ui.theme.DeepTealSurfaceContainerLowestLight
import com.example.ui.theme.DeepTealSurfaceDark
import com.example.ui.theme.DeepTealSurfaceLight
import com.example.ui.theme.DeepTealSurfaceVariantDark
import com.example.ui.theme.DeepTealSurfaceVariantLight
import com.example.ui.theme.DeepTealTertiaryContainerDark
import com.example.ui.theme.DeepTealTertiaryContainerLight
import com.example.ui.theme.DeepTealTertiaryDark
import com.example.ui.theme.DeepTealTertiaryLight
import com.example.ui.theme.EmeraldPrimaryContainerDark
import com.example.ui.theme.EmeraldPrimaryContainerLight
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.GoldSecondaryContainerDark
import com.example.ui.theme.GoldSecondaryContainerLight
import com.example.ui.theme.GoldSecondaryDark
import com.example.ui.theme.GoldSecondaryLight
import com.example.ui.theme.NavyBackgroundDark
import com.example.ui.theme.NavyBackgroundLight
import com.example.ui.theme.NavyOnBackgroundDark
import com.example.ui.theme.NavyOnBackgroundLight
import com.example.ui.theme.NavyOnSurfaceDark
import com.example.ui.theme.NavyOnSurfaceLight
import com.example.ui.theme.NavyOnSurfaceVariantDark
import com.example.ui.theme.NavyOnSurfaceVariantLight
import com.example.ui.theme.NavyOutlineDark
import com.example.ui.theme.NavyOutlineLight
import com.example.ui.theme.NavyOutlineVariantDark
import com.example.ui.theme.NavyOutlineVariantLight
import com.example.ui.theme.NavyPrimaryContainerDark
import com.example.ui.theme.NavyPrimaryContainerLight
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.NavyPrimaryLight
import com.example.ui.theme.NavySurfaceContainerDark
import com.example.ui.theme.NavySurfaceContainerHighDark
import com.example.ui.theme.NavySurfaceContainerHighLight
import com.example.ui.theme.NavySurfaceContainerLight
import com.example.ui.theme.NavySurfaceContainerLowDark
import com.example.ui.theme.NavySurfaceContainerLowLight
import com.example.ui.theme.NavySurfaceContainerLowestDark
import com.example.ui.theme.NavySurfaceContainerLowestLight
import com.example.ui.theme.NavySurfaceDark
import com.example.ui.theme.NavySurfaceLight
import com.example.ui.theme.NavySurfaceVariantDark
import com.example.ui.theme.NavySurfaceVariantLight
import com.example.ui.theme.NavyTertiaryContainerDark
import com.example.ui.theme.NavyTertiaryContainerLight
import com.example.ui.theme.NavyTertiaryDark
import com.example.ui.theme.NavyTertiaryLight
import com.example.ui.theme.OliveBackgroundDark
import com.example.ui.theme.OliveBackgroundLight
import com.example.ui.theme.OliveOnBackgroundDark
import com.example.ui.theme.OliveOnBackgroundLight
import com.example.ui.theme.OliveOnSurfaceDark
import com.example.ui.theme.OliveOnSurfaceLight
import com.example.ui.theme.OliveOnSurfaceVariantDark
import com.example.ui.theme.OliveOnSurfaceVariantLight
import com.example.ui.theme.OliveOutlineDark
import com.example.ui.theme.OliveOutlineLight
import com.example.ui.theme.OliveOutlineVariantDark
import com.example.ui.theme.OliveOutlineVariantLight
import com.example.ui.theme.OlivePrimaryContainerDark
import com.example.ui.theme.OlivePrimaryContainerLight
import com.example.ui.theme.OlivePrimaryDark
import com.example.ui.theme.OlivePrimaryLight
import com.example.ui.theme.OliveSurfaceContainerDark
import com.example.ui.theme.OliveSurfaceContainerHighDark
import com.example.ui.theme.OliveSurfaceContainerHighLight
import com.example.ui.theme.OliveSurfaceContainerLight
import com.example.ui.theme.OliveSurfaceContainerLowDark
import com.example.ui.theme.OliveSurfaceContainerLowLight
import com.example.ui.theme.OliveSurfaceContainerLowestDark
import com.example.ui.theme.OliveSurfaceContainerLowestLight
import com.example.ui.theme.OliveSurfaceDark
import com.example.ui.theme.OliveSurfaceLight
import com.example.ui.theme.OliveSurfaceVariantDark
import com.example.ui.theme.OliveSurfaceVariantLight
import com.example.ui.theme.OliveTertiaryContainerDark
import com.example.ui.theme.OliveTertiaryContainerLight
import com.example.ui.theme.OliveTertiaryDark
import com.example.ui.theme.OliveTertiaryLight
import com.example.ui.theme.OnAmberSecondaryContainerDark
import com.example.ui.theme.OnAmberSecondaryContainerLight
import com.example.ui.theme.OnAmberSecondaryDark
import com.example.ui.theme.OnAmberSecondaryLight
import com.example.ui.theme.OnBackgroundDark
import com.example.ui.theme.OnBackgroundLight
import com.example.ui.theme.OnBronzeSecondaryContainerDark
import com.example.ui.theme.OnBronzeSecondaryContainerLight
import com.example.ui.theme.OnBronzeSecondaryDark
import com.example.ui.theme.OnBronzeSecondaryLight
import com.example.ui.theme.OnBurgundyPrimaryContainerDark
import com.example.ui.theme.OnBurgundyPrimaryContainerLight
import com.example.ui.theme.OnBurgundyPrimaryDark
import com.example.ui.theme.OnBurgundyPrimaryLight
import com.example.ui.theme.OnDeepTealPrimaryContainerDark
import com.example.ui.theme.OnDeepTealPrimaryContainerLight
import com.example.ui.theme.OnDeepTealPrimaryDark
import com.example.ui.theme.OnDeepTealPrimaryLight
import com.example.ui.theme.OnEmeraldPrimaryContainerDark
import com.example.ui.theme.OnEmeraldPrimaryContainerLight
import com.example.ui.theme.OnEmeraldPrimaryDark
import com.example.ui.theme.OnEmeraldPrimaryLight
import com.example.ui.theme.OnGoldSecondaryContainerDark
import com.example.ui.theme.OnGoldSecondaryContainerLight
import com.example.ui.theme.OnGoldSecondaryDark
import com.example.ui.theme.OnGoldSecondaryLight
import com.example.ui.theme.OnNavyPrimaryContainerDark
import com.example.ui.theme.OnNavyPrimaryContainerLight
import com.example.ui.theme.OnNavyPrimaryDark
import com.example.ui.theme.OnNavyPrimaryLight
import com.example.ui.theme.OnNavyTertiaryContainerDark
import com.example.ui.theme.OnNavyTertiaryContainerLight
import com.example.ui.theme.OnNavyTertiaryDark
import com.example.ui.theme.OnNavyTertiaryLight
import com.example.ui.theme.OnBurgundyTertiaryContainerDark
import com.example.ui.theme.OnBurgundyTertiaryContainerLight
import com.example.ui.theme.OnBurgundyTertiaryDark
import com.example.ui.theme.OnBurgundyTertiaryLight
import com.example.ui.theme.OnDeepTealTertiaryContainerDark
import com.example.ui.theme.OnDeepTealTertiaryContainerLight
import com.example.ui.theme.OnDeepTealTertiaryDark
import com.example.ui.theme.OnDeepTealTertiaryLight
import com.example.ui.theme.OnOliveTertiaryContainerDark
import com.example.ui.theme.OnOliveTertiaryContainerLight
import com.example.ui.theme.OnOliveTertiaryDark
import com.example.ui.theme.OnOliveTertiaryLight
import com.example.ui.theme.OnOlivePrimaryContainerDark
import com.example.ui.theme.OnOlivePrimaryContainerLight
import com.example.ui.theme.OnOlivePrimaryDark
import com.example.ui.theme.OnOlivePrimaryLight
import com.example.ui.theme.OnSandSecondaryContainerDark
import com.example.ui.theme.OnSandSecondaryContainerLight
import com.example.ui.theme.OnSandSecondaryDark
import com.example.ui.theme.OnSandSecondaryLight
import com.example.ui.theme.OnSurfaceDark
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.OnSurfaceVariantDark
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.OnTealTertiaryContainerDark
import com.example.ui.theme.OnTealTertiaryContainerLight
import com.example.ui.theme.OnTealTertiaryDark
import com.example.ui.theme.OnTealTertiaryLight
import com.example.ui.theme.OnTerracottaSecondaryContainerDark
import com.example.ui.theme.OnTerracottaSecondaryContainerLight
import com.example.ui.theme.OnTerracottaSecondaryDark
import com.example.ui.theme.OnTerracottaSecondaryLight
import com.example.ui.theme.OutlineDark
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.OutlineVariantDark
import com.example.ui.theme.OutlineVariantLight
import com.example.ui.theme.SandSecondaryContainerDark
import com.example.ui.theme.SandSecondaryContainerLight
import com.example.ui.theme.SandSecondaryDark
import com.example.ui.theme.SandSecondaryLight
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
import com.example.ui.theme.TerracottaSecondaryContainerDark
import com.example.ui.theme.TerracottaSecondaryContainerLight
import com.example.ui.theme.TerracottaSecondaryDark
import com.example.ui.theme.TerracottaSecondaryLight

private val EmeraldLightColorScheme = lightColorScheme(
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

private val EmeraldDarkColorScheme = darkColorScheme(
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

private val NavyLightColorScheme = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = OnNavyPrimaryLight,
    primaryContainer = NavyPrimaryContainerLight,
    onPrimaryContainer = OnNavyPrimaryContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = OnAmberSecondaryLight,
    secondaryContainer = AmberSecondaryContainerLight,
    onSecondaryContainer = OnAmberSecondaryContainerLight,
    tertiary = NavyTertiaryLight,
    onTertiary = OnNavyTertiaryLight,
    tertiaryContainer = NavyTertiaryContainerLight,
    onTertiaryContainer = OnNavyTertiaryContainerLight,
    background = NavyBackgroundLight,
    onBackground = NavyOnBackgroundLight,
    surface = NavySurfaceLight,
    onSurface = NavyOnSurfaceLight,
    surfaceVariant = NavySurfaceVariantLight,
    onSurfaceVariant = NavyOnSurfaceVariantLight,
    outline = NavyOutlineLight,
    outlineVariant = NavyOutlineVariantLight,
    surfaceContainerLowest = NavySurfaceContainerLowestLight,
    surfaceContainerLow = NavySurfaceContainerLowLight,
    surfaceContainer = NavySurfaceContainerLight,
    surfaceContainerHigh = NavySurfaceContainerHighLight,
    surfaceContainerHighest = NavySurfaceContainerHighLight
)

private val NavyDarkColorScheme = darkColorScheme(
    primary = NavyPrimaryDark,
    onPrimary = OnNavyPrimaryDark,
    primaryContainer = NavyPrimaryContainerDark,
    onPrimaryContainer = OnNavyPrimaryContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = OnAmberSecondaryDark,
    secondaryContainer = AmberSecondaryContainerDark,
    onSecondaryContainer = OnAmberSecondaryContainerDark,
    tertiary = NavyTertiaryDark,
    onTertiary = OnNavyTertiaryDark,
    tertiaryContainer = NavyTertiaryContainerDark,
    onTertiaryContainer = OnNavyTertiaryContainerDark,
    background = NavyBackgroundDark,
    onBackground = NavyOnBackgroundDark,
    surface = NavySurfaceDark,
    onSurface = NavyOnSurfaceDark,
    surfaceVariant = NavySurfaceVariantDark,
    onSurfaceVariant = NavyOnSurfaceVariantDark,
    outline = NavyOutlineDark,
    outlineVariant = NavyOutlineVariantDark,
    surfaceContainerLowest = NavySurfaceContainerLowestDark,
    surfaceContainerLow = NavySurfaceContainerLowDark,
    surfaceContainer = NavySurfaceContainerDark,
    surfaceContainerHigh = NavySurfaceContainerHighDark,
    surfaceContainerHighest = NavySurfaceContainerHighDark
)

private val BurgundyLightColorScheme = lightColorScheme(
    primary = BurgundyPrimaryLight,
    onPrimary = OnBurgundyPrimaryLight,
    primaryContainer = BurgundyPrimaryContainerLight,
    onPrimaryContainer = OnBurgundyPrimaryContainerLight,
    secondary = BronzeSecondaryLight,
    onSecondary = OnBronzeSecondaryLight,
    secondaryContainer = BronzeSecondaryContainerLight,
    onSecondaryContainer = OnBronzeSecondaryContainerLight,
    tertiary = BurgundyTertiaryLight,
    onTertiary = OnBurgundyTertiaryLight,
    tertiaryContainer = BurgundyTertiaryContainerLight,
    onTertiaryContainer = OnBurgundyTertiaryContainerLight,
    background = BurgundyBackgroundLight,
    onBackground = BurgundyOnBackgroundLight,
    surface = BurgundySurfaceLight,
    onSurface = BurgundyOnSurfaceLight,
    surfaceVariant = BurgundySurfaceVariantLight,
    onSurfaceVariant = BurgundyOnSurfaceVariantLight,
    outline = BurgundyOutlineLight,
    outlineVariant = BurgundyOutlineVariantLight,
    surfaceContainerLowest = BurgundySurfaceContainerLowestLight,
    surfaceContainerLow = BurgundySurfaceContainerLowLight,
    surfaceContainer = BurgundySurfaceContainerLight,
    surfaceContainerHigh = BurgundySurfaceContainerHighLight,
    surfaceContainerHighest = BurgundySurfaceContainerHighLight
)

private val BurgundyDarkColorScheme = darkColorScheme(
    primary = BurgundyPrimaryDark,
    onPrimary = OnBurgundyPrimaryDark,
    primaryContainer = BurgundyPrimaryContainerDark,
    onPrimaryContainer = OnBurgundyPrimaryContainerDark,
    secondary = BronzeSecondaryDark,
    onSecondary = OnBronzeSecondaryDark,
    secondaryContainer = BronzeSecondaryContainerDark,
    onSecondaryContainer = OnBronzeSecondaryContainerDark,
    tertiary = BurgundyTertiaryDark,
    onTertiary = OnBurgundyTertiaryDark,
    tertiaryContainer = BurgundyTertiaryContainerDark,
    onTertiaryContainer = OnBurgundyTertiaryContainerDark,
    background = BurgundyBackgroundDark,
    onBackground = BurgundyOnBackgroundDark,
    surface = BurgundySurfaceDark,
    onSurface = BurgundyOnSurfaceDark,
    surfaceVariant = BurgundySurfaceVariantDark,
    onSurfaceVariant = BurgundyOnSurfaceVariantDark,
    outline = BurgundyOutlineDark,
    outlineVariant = BurgundyOutlineVariantDark,
    surfaceContainerLowest = BurgundySurfaceContainerLowestDark,
    surfaceContainerLow = BurgundySurfaceContainerLowDark,
    surfaceContainer = BurgundySurfaceContainerDark,
    surfaceContainerHigh = BurgundySurfaceContainerHighDark,
    surfaceContainerHighest = BurgundySurfaceContainerHighDark
)

private val DeepTealLightColorScheme = lightColorScheme(
    primary = DeepTealPrimaryLight,
    onPrimary = OnDeepTealPrimaryLight,
    primaryContainer = DeepTealPrimaryContainerLight,
    onPrimaryContainer = OnDeepTealPrimaryContainerLight,
    secondary = TerracottaSecondaryLight,
    onSecondary = OnTerracottaSecondaryLight,
    secondaryContainer = TerracottaSecondaryContainerLight,
    onSecondaryContainer = OnTerracottaSecondaryContainerLight,
    tertiary = DeepTealTertiaryLight,
    onTertiary = OnDeepTealTertiaryLight,
    tertiaryContainer = DeepTealTertiaryContainerLight,
    onTertiaryContainer = OnDeepTealTertiaryContainerLight,
    background = DeepTealBackgroundLight,
    onBackground = DeepTealOnBackgroundLight,
    surface = DeepTealSurfaceLight,
    onSurface = DeepTealOnSurfaceLight,
    surfaceVariant = DeepTealSurfaceVariantLight,
    onSurfaceVariant = DeepTealOnSurfaceVariantLight,
    outline = DeepTealOutlineLight,
    outlineVariant = DeepTealOutlineVariantLight,
    surfaceContainerLowest = DeepTealSurfaceContainerLowestLight,
    surfaceContainerLow = DeepTealSurfaceContainerLowLight,
    surfaceContainer = DeepTealSurfaceContainerLight,
    surfaceContainerHigh = DeepTealSurfaceContainerHighLight,
    surfaceContainerHighest = DeepTealSurfaceContainerHighLight
)

private val DeepTealDarkColorScheme = darkColorScheme(
    primary = DeepTealPrimaryDark,
    onPrimary = OnDeepTealPrimaryDark,
    primaryContainer = DeepTealPrimaryContainerDark,
    onPrimaryContainer = OnDeepTealPrimaryContainerDark,
    secondary = TerracottaSecondaryDark,
    onSecondary = OnTerracottaSecondaryDark,
    secondaryContainer = TerracottaSecondaryContainerDark,
    onSecondaryContainer = OnTerracottaSecondaryContainerDark,
    tertiary = DeepTealTertiaryDark,
    onTertiary = OnDeepTealTertiaryDark,
    tertiaryContainer = DeepTealTertiaryContainerDark,
    onTertiaryContainer = OnDeepTealTertiaryContainerDark,
    background = DeepTealBackgroundDark,
    onBackground = DeepTealOnBackgroundDark,
    surface = DeepTealSurfaceDark,
    onSurface = DeepTealOnSurfaceDark,
    surfaceVariant = DeepTealSurfaceVariantDark,
    onSurfaceVariant = DeepTealOnSurfaceVariantDark,
    outline = DeepTealOutlineDark,
    outlineVariant = DeepTealOutlineVariantDark,
    surfaceContainerLowest = DeepTealSurfaceContainerLowestDark,
    surfaceContainerLow = DeepTealSurfaceContainerLowDark,
    surfaceContainer = DeepTealSurfaceContainerDark,
    surfaceContainerHigh = DeepTealSurfaceContainerHighDark,
    surfaceContainerHighest = DeepTealSurfaceContainerHighDark
)

private val OliveLightColorScheme = lightColorScheme(
    primary = OlivePrimaryLight,
    onPrimary = OnOlivePrimaryLight,
    primaryContainer = OlivePrimaryContainerLight,
    onPrimaryContainer = OnOlivePrimaryContainerLight,
    secondary = SandSecondaryLight,
    onSecondary = OnSandSecondaryLight,
    secondaryContainer = SandSecondaryContainerLight,
    onSecondaryContainer = OnSandSecondaryContainerLight,
    tertiary = OliveTertiaryLight,
    onTertiary = OnOliveTertiaryLight,
    tertiaryContainer = OliveTertiaryContainerLight,
    onTertiaryContainer = OnOliveTertiaryContainerLight,
    background = OliveBackgroundLight,
    onBackground = OliveOnBackgroundLight,
    surface = OliveSurfaceLight,
    onSurface = OliveOnSurfaceLight,
    surfaceVariant = OliveSurfaceVariantLight,
    onSurfaceVariant = OliveOnSurfaceVariantLight,
    outline = OliveOutlineLight,
    outlineVariant = OliveOutlineVariantLight,
    surfaceContainerLowest = OliveSurfaceContainerLowestLight,
    surfaceContainerLow = OliveSurfaceContainerLowLight,
    surfaceContainer = OliveSurfaceContainerLight,
    surfaceContainerHigh = OliveSurfaceContainerHighLight,
    surfaceContainerHighest = OliveSurfaceContainerHighLight
)

private val OliveDarkColorScheme = darkColorScheme(
    primary = OlivePrimaryDark,
    onPrimary = OnOlivePrimaryDark,
    primaryContainer = OlivePrimaryContainerDark,
    onPrimaryContainer = OnOlivePrimaryContainerDark,
    secondary = SandSecondaryDark,
    onSecondary = OnSandSecondaryDark,
    secondaryContainer = SandSecondaryContainerDark,
    onSecondaryContainer = OnSandSecondaryContainerDark,
    tertiary = OliveTertiaryDark,
    onTertiary = OnOliveTertiaryDark,
    tertiaryContainer = OliveTertiaryContainerDark,
    onTertiaryContainer = OnOliveTertiaryContainerDark,
    background = OliveBackgroundDark,
    onBackground = OliveOnBackgroundDark,
    surface = OliveSurfaceDark,
    onSurface = OliveOnSurfaceDark,
    surfaceVariant = OliveSurfaceVariantDark,
    onSurfaceVariant = OliveOnSurfaceVariantDark,
    outline = OliveOutlineDark,
    outlineVariant = OliveOutlineVariantDark,
    surfaceContainerLowest = OliveSurfaceContainerLowestDark,
    surfaceContainerLow = OliveSurfaceContainerLowDark,
    surfaceContainer = OliveSurfaceContainerDark,
    surfaceContainerHigh = OliveSurfaceContainerHighDark,
    surfaceContainerHighest = OliveSurfaceContainerHighDark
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

fun colorSchemeFor(colorTheme: AppColorTheme, isDark: Boolean): ColorScheme = when (colorTheme) {
    AppColorTheme.EMERALD_GOLD -> if (isDark) EmeraldDarkColorScheme else EmeraldLightColorScheme
    AppColorTheme.ROYAL_NAVY -> if (isDark) NavyDarkColorScheme else NavyLightColorScheme
    AppColorTheme.ROYAL_BURGUNDY -> if (isDark) BurgundyDarkColorScheme else BurgundyLightColorScheme
    AppColorTheme.DEEP_TEAL -> if (isDark) DeepTealDarkColorScheme else DeepTealLightColorScheme
    AppColorTheme.OLIVE_SAND -> if (isDark) OliveDarkColorScheme else OliveLightColorScheme
}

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
    colorTheme: AppColorTheme = AppColorTheme.EMERALD_GOLD,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> false
    }
    val scheme = when {
        themeMode == AppThemeMode.SEPIA -> SepiaScheme
        else -> colorSchemeFor(colorTheme, isDark = dark)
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
