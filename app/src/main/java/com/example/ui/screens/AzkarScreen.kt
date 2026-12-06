package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.CoreUtils
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorPushPopTransform

internal fun AzkarCategory.titleKey(): StringKey = when (this) {
    AzkarCategory.MORNING -> StringKey.AZKAR_MORNING
    AzkarCategory.EVENING -> StringKey.AZKAR_EVENING
    AzkarCategory.TRAVEL -> StringKey.AZKAR_TRAVEL
    AzkarCategory.AFTER_PRAYER -> StringKey.AZKAR_AFTER_PRAYER
    AzkarCategory.SLEEP -> StringKey.AZKAR_SLEEP
    AzkarCategory.WAKING_UP -> StringKey.AZKAR_WAKING
    AzkarCategory.HOME_ENTERING -> StringKey.AZKAR_HOME
    AzkarCategory.MOSQUE -> StringKey.AZKAR_MOSQUE
    AzkarCategory.FOOD_DRINK -> StringKey.AZKAR_FOOD
    AzkarCategory.ANXIETY_RELIEF -> StringKey.AZKAR_ANXIETY
    AzkarCategory.WUDU -> StringKey.AZKAR_WUDU
    AzkarCategory.RAIN_WIND -> StringKey.AZKAR_RAIN_WIND
    AzkarCategory.PROTECTION_RUQYAH -> StringKey.AZKAR_PROTECTION
    AzkarCategory.PRAISE_GRATITUDE -> StringKey.AZKAR_GRATITUDE
    AzkarCategory.MAJLIS -> StringKey.AZKAR_MAJLIS
    AzkarCategory.QURANIC_DUAS -> StringKey.AZKAR_QURANIC_DUAS
}

internal fun AzkarCategory.icon(): ImageVector = when (this) {
    AzkarCategory.MORNING -> Icons.Default.WbSunny
    AzkarCategory.EVENING -> Icons.Default.WbTwilight
    AzkarCategory.TRAVEL -> Icons.Default.FlightTakeoff
    AzkarCategory.AFTER_PRAYER -> Icons.Default.VolunteerActivism
    AzkarCategory.SLEEP -> Icons.Default.Bedtime
    AzkarCategory.WAKING_UP -> Icons.Default.Alarm
    AzkarCategory.HOME_ENTERING -> Icons.Default.Home
    AzkarCategory.MOSQUE -> Icons.Default.Mosque
    AzkarCategory.FOOD_DRINK -> Icons.Default.Restaurant
    AzkarCategory.ANXIETY_RELIEF -> Icons.Default.Spa
    AzkarCategory.WUDU -> Icons.Default.WaterDrop
    AzkarCategory.RAIN_WIND -> Icons.Default.Thunderstorm
    AzkarCategory.PROTECTION_RUQYAH -> Icons.Default.Shield
    AzkarCategory.PRAISE_GRATITUDE -> Icons.Default.Favorite
    AzkarCategory.MAJLIS -> Icons.Default.Groups
    AzkarCategory.QURANIC_DUAS -> Icons.AutoMirrored.Filled.MenuBook
}

internal fun formatRepeatLabel(targetCount: Int, language: AppLanguage): String {
    return when {
        targetCount == 1 -> StringKey.AZKAR_ONCE.resolve(language)
        language == AppLanguage.ARABIC && targetCount >= 11 -> "$targetCount مرة"
        else -> "$targetCount ${StringKey.AZKAR_TIMES_UNIT.resolve(language)}"
    }
}

internal fun filterAzkarCategories(query: String, language: AppLanguage): List<AzkarCategory> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return AzkarRepository.allCategories
    return AzkarRepository.allCategories.filter { category ->
        val key = category.titleKey()
        key.resolve(language).contains(trimmed, ignoreCase = true) ||
            CoreUtils.matchesNormalizedArabic(key.resolve(AppLanguage.ARABIC), trimmed) ||
            key.resolve(AppLanguage.ENGLISH).contains(trimmed, ignoreCase = true) ||
            key.resolve(AppLanguage.FRENCH).contains(trimmed, ignoreCase = true)
    }
}

@Composable
fun AzkarScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val animationsEnabled = LocalAnimationsEnabled.current
    var selectedCategory by remember { mutableStateOf<AzkarCategory?>(null) }

    LaunchedEffect(Unit) {
        appState.checkAndResetDailyAzkarIfNewDay()
    }

    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = {
            noorPushPopTransform(
                isForward = targetState != null,
                enabled = animationsEnabled
            )
        },
        label = "azkar_screen_nav"
    ) { activeCategory ->
        if (activeCategory == null) {
            AzkarCategoriesGridView(
                appState = appState,
                language = lang,
                onSelectCategory = { selectedCategory = it },
                modifier = modifier
            )
        } else {
            BackHandler {
                selectedCategory = null
            }
            AzkarCategoryDetailView(
                category = activeCategory,
                appState = appState,
                language = lang,
                onBack = { selectedCategory = null },
                modifier = modifier
            )
        }
    }
}
