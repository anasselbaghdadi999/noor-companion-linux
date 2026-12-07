package com.example.desktop

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.localization.StringKey

enum class DesktopScreen(
    val route: String,
    val titleKey: StringKey,
    val labelKey: StringKey,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val primary: Boolean = false
) {
    DASHBOARD(
        "dashboard", StringKey.TITLE_DASHBOARD, StringKey.NAV_DASHBOARD,
        Icons.Filled.Home, Icons.Outlined.Home, primary = true
    ),
    QURAN(
        "quran", StringKey.TITLE_QURAN, StringKey.NAV_QURAN,
        Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, primary = true
    ),
    PRAYER_TIMES(
        "prayer", StringKey.TITLE_PRAYER_TIMES, StringKey.NAV_PRAYER_TIMES,
        Icons.Filled.Schedule, Icons.Outlined.Schedule, primary = true
    ),
    QIBLA(
        "qibla", StringKey.TITLE_QIBLA, StringKey.NAV_QIBLA,
        Icons.Filled.Explore, Icons.Outlined.Explore
    ),
    AZKAR(
        "azkar", StringKey.TITLE_AZKAR, StringKey.NAV_AZKAR,
        Icons.Filled.AutoStories, Icons.Outlined.AutoStories, primary = true
    ),
    HADITH(
        "hadith", StringKey.TITLE_NAWAWI_HADITH, StringKey.NAV_NAWAWI_HADITH,
        Icons.Filled.FormatListNumbered, Icons.Outlined.FormatListNumbered
    ),
    ASMA(
        "asma", StringKey.TITLE_ASMA_UL_HUSNA, StringKey.NAV_ASMA_UL_HUSNA,
        Icons.Filled.Star, Icons.Outlined.StarOutline
    ),
    RUQYAH(
        "ruqyah", StringKey.TITLE_RUQYAH, StringKey.NAV_RUQYAH,
        Icons.Filled.HealthAndSafety, Icons.Outlined.HealthAndSafety
    ),
    SEBHA(
        "sebha", StringKey.TITLE_SEBHA, StringKey.NAV_SEBHA,
        Icons.Filled.TouchApp, Icons.Outlined.TouchApp
    ),
    KHATMAH(
        "khatmah", StringKey.TITLE_KHATMAH, StringKey.NAV_KHATMAH,
        Icons.Filled.BookmarkAdded, Icons.Outlined.BookmarkAdded
    ),
    SETTINGS(
        "settings", StringKey.TITLE_SETTINGS, StringKey.NAV_SETTINGS,
        Icons.Filled.Settings, Icons.Outlined.Settings, primary = true
    );

    companion object {
        fun fromRoute(route: String?): DesktopScreen? =
            entries.firstOrNull { it.route == route || it.name.equals(route, ignoreCase = true) }
    }
}
