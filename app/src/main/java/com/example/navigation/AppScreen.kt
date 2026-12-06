package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.localization.StringKey

enum class AppScreen(
    val route: String,
    val titleKey: StringKey,
    val labelKey: StringKey,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val showInBottomBar: Boolean = true
) {
    DASHBOARD(
        route = "dashboard",
        titleKey = StringKey.TITLE_DASHBOARD,
        labelKey = StringKey.NAV_DASHBOARD,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_item_dashboard"
    ),
    QURAN(
        route = "quran",
        titleKey = StringKey.TITLE_QURAN,
        labelKey = StringKey.NAV_QURAN,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_item_quran"
    ),
    AZKAR(
        route = "azkar",
        titleKey = StringKey.TITLE_AZKAR,
        labelKey = StringKey.NAV_AZKAR,
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_item_azkar"
    ),
    SEBHA(
        route = "sebha",
        titleKey = StringKey.TITLE_SEBHA,
        labelKey = StringKey.NAV_SEBHA,
        selectedIcon = Icons.Filled.TouchApp,
        unselectedIcon = Icons.Outlined.TouchApp,
        testTag = "nav_item_sebha"
    ),
    PRAYER_TIMES(
        route = "prayer_times",
        titleKey = StringKey.TITLE_PRAYER_TIMES,
        labelKey = StringKey.NAV_PRAYER_TIMES,
        selectedIcon = Icons.Filled.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
        testTag = "nav_item_prayer_times"
    ),
    QIBLA(
        route = "qibla",
        titleKey = StringKey.TITLE_QIBLA,
        labelKey = StringKey.NAV_QIBLA,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_item_qibla",
        showInBottomBar = false
    ),
    SETTINGS(
        route = "settings",
        titleKey = StringKey.TITLE_SETTINGS,
        labelKey = StringKey.NAV_SETTINGS,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_item_settings",
        showInBottomBar = false
    ),
    KHATMAH(
        route = "khatmah",
        titleKey = StringKey.TITLE_KHATMAH,
        labelKey = StringKey.NAV_KHATMAH,
        selectedIcon = Icons.Filled.BookmarkAdded,
        unselectedIcon = Icons.Outlined.BookmarkAdded,
        testTag = "nav_item_khatmah",
        showInBottomBar = false
    ),
    NAWAWI_HADITH(
        route = "nawawi_hadith",
        titleKey = StringKey.TITLE_NAWAWI_HADITH,
        labelKey = StringKey.NAV_NAWAWI_HADITH,
        selectedIcon = Icons.Filled.FormatListNumbered,
        unselectedIcon = Icons.Outlined.FormatListNumbered,
        testTag = "nav_item_nawawi_hadith",
        showInBottomBar = false
    ),
    RUQYAH(
        route = "ruqyah",
        titleKey = StringKey.TITLE_RUQYAH,
        labelKey = StringKey.NAV_RUQYAH,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_item_ruqyah",
        showInBottomBar = false
    ),
    ASMA_UL_HUSNA(
        route = "asma_ul_husna",
        titleKey = StringKey.TITLE_ASMA_UL_HUSNA,
        labelKey = StringKey.NAV_ASMA_UL_HUSNA,
        selectedIcon = Icons.Filled.Star,
        unselectedIcon = Icons.Outlined.StarOutline,
        testTag = "nav_item_asma_ul_husna",
        showInBottomBar = false
    ),
    ONBOARDING(
        route = "onboarding",
        titleKey = StringKey.TITLE_ONBOARDING,
        labelKey = StringKey.NAV_ONBOARDING,
        selectedIcon = Icons.Filled.RocketLaunch,
        unselectedIcon = Icons.Outlined.RocketLaunch,
        testTag = "nav_item_onboarding",
        showInBottomBar = false
    ),
    OEM_DIAGNOSTICS(
        route = "oem_diagnostics",
        titleKey = StringKey.TITLE_OEM_DIAGNOSTICS,
        labelKey = StringKey.NAV_OEM_DIAGNOSTICS,
        selectedIcon = Icons.Filled.HealthAndSafety,
        unselectedIcon = Icons.Outlined.HealthAndSafety,
        testTag = "nav_item_oem_diagnostics",
        showInBottomBar = false
    );

    companion object {
        fun fromRoute(route: String?): AppScreen {
            return entries.firstOrNull { it.route == route } ?: DASHBOARD
        }
    }
}
