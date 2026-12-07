package com.example.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CoreUtils
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.data.azkar.ZikrItem
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.ui.theme.IslamicGoldAccent

@Composable
fun AzkarScreen(state: DesktopState) {
    val language = state.language
    var search by remember { mutableStateOf("") }
    val selected = state.selectedAzkarCategory?.let { name ->
        AzkarCategory.entries.firstOrNull { it.name == name }
    }
    val query = search.trim()
    val searchResults = remember(query) {
        if (query.length < 2) emptyList()
        else AzkarRepository.getAllAzkar().filter { zikr ->
            CoreUtils.matchesNormalizedArabic(zikr.arabicText, query) ||
                CoreUtils.matchesNormalizedArabic(zikr.englishTranslation, query) ||
                CoreUtils.matchesNormalizedArabic(zikr.frenchTranslation, query) ||
                CoreUtils.matchesNormalizedArabic(zikr.reference, query)
        }
    }

    if (selected != null && query.length < 2) {
        AzkarCategoryView(state, selected)
        return
    }

    ScreenPage(
        title = state.t(DesktopScreen.AZKAR.titleKey),
        subtitle = tr(
            language,
            "أذكار الصباح والمساء وكل أحوال المسلم • تتبع يومي محفوظ",
            "Morning, evening and daily azkar • daily progress saved locally",
            "Azkar du matin, du soir et du quotidien • progression enregistrée"
        ),
        actions = {
            if (state.snapshot.azkarProgress.isNotEmpty()) {
                TextButton(onClick = { state.resetAzkar() }) {
                    Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr(language, "إعادة ضبط اليوم", "Reset today", "Réinitialiser"))
                }
            }
        }
    ) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(tr(language, "ابحث في الأذكار…", "Search azkar…", "Rechercher un azkar…")) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        VerticalGap(14)
        if (query.length >= 2) {
            if (searchResults.isEmpty()) {
                Text(
                    tr(language, "لا توجد أذكار مطابقة", "No matching azkar", "Aucun azkar correspondant"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                searchResults.forEach { zikr ->
                    ZikrCard(state, zikr)
                    VerticalGap(10)
                }
            }
            return@ScreenPage
        }

        val all = remember { AzkarRepository.getAllAzkar() }
        val done = all.count { state.azkarCount(it.id) >= it.targetCount }
        val total = all.size
        NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoStories, null, Modifier.size(20.dp), tint = IslamicGoldAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr(language, "وِرد اليوم", "Today's wird", "Wird du jour"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        tr(
                            language,
                            "${localizeDigits(done, language)} / ${localizeDigits(total, language)}",
                            "$done / $total",
                            "$done / $total"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            }
        }
        VerticalGap(16)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(230.dp),
            modifier = Modifier.fillMaxWidth().height(520.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(AzkarCategory.entries, key = { it.name }) { category ->
                AzkarCategoryCard(state, category) { state.selectedAzkarCategory = category.name }
            }
        }
    }
}

@Composable
private fun AzkarCategoryCard(state: DesktopState, category: AzkarCategory, onClick: () -> Unit) {
    val language = state.language
    val items = remember(category) { AzkarRepository.getAzkarByCategory(category) }
    val done = items.count { state.azkarCount(it.id) >= it.targetCount }
    NoorCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        categoryIcon(category),
                        null,
                        Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        state.t(categoryKey(category)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        tr(
                            language,
                            "${localizeDigits(items.size, language)} أذكار • ${localizeDigits(done, language)} مكتمل",
                            "${items.size} azkar • $done completed",
                            "${items.size} azkar • $done terminés"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { if (items.isEmpty()) 0f else done.toFloat() / items.size },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                color = if (done == items.size && items.isNotEmpty()) IslamicGoldAccent
                else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun AzkarCategoryView(state: DesktopState, category: AzkarCategory) {
    val language = state.language
    val items = remember(category) { AzkarRepository.getAzkarByCategory(category) }
    val done = items.count { state.azkarCount(it.id) >= it.targetCount }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 24.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { state.selectedAzkarCategory = null }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    state.t(categoryKey(category)),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    tr(
                        language,
                        "${localizeDigits(items.size, language)} أذكار • ${localizeDigits(done, language)} مكتمل اليوم",
                        "${items.size} azkar • $done completed today",
                        "${items.size} azkar • $done terminés aujourd'hui"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = { state.resetAzkar() }) {
                Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(tr(language, "إعادة ضبط", "Reset", "Réinitialiser"))
            }
        }
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 32.dp, end = 32.dp, bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { zikr ->
                ZikrCard(state, zikr)
            }
        }
    }
}

@Composable
private fun ZikrCard(state: DesktopState, zikr: ZikrItem) {
    val language = state.language
    val count = state.azkarCount(zikr.id)
    val complete = count >= zikr.targetCount
    val translation = when (language) {
        AppLanguage.ARABIC -> ""
        AppLanguage.ENGLISH -> zikr.englishTranslation
        AppLanguage.FRENCH -> zikr.frenchTranslation
    }
    NoorCard(Modifier.fillMaxWidth(), accent = if (complete) IslamicGoldAccent else MaterialTheme.colorScheme.primary) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    zikr.category.name.let { state.t(categoryKey(zikr.category)) },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (complete) {
                    Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = IslamicGoldAccent)
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    tr(
                        language,
                        "${localizeDigits(count, language)} / ${localizeDigits(zikr.targetCount, language)}",
                        "$count / ${zikr.targetCount}",
                        "$count / ${zikr.targetCount}"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (complete) IslamicGoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                zikr.arabicText,
                fontFamily = com.example.desktop.ui.theme.AmiriFontFamily,
                fontSize = 23.sp,
                lineHeight = 44.sp,
                textAlign = TextAlign.Right,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            if (translation.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 23.sp
                )
            }
            if (zikr.virtue.isNotBlank() && language == AppLanguage.ARABIC) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "الفضل: ${zikr.virtue}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    zikr.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (complete) IslamicGoldAccent.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.clickable { state.incrementAzkar(zikr.id, zikr.targetCount) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (complete) Icons.Filled.Check else Icons.Filled.AutoStories,
                            null,
                            Modifier.size(16.dp),
                            tint = if (complete) IslamicGoldAccent else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            tr(language, "سبّح", "Count", "Compter"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (complete) IslamicGoldAccent else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private fun categoryKey(category: AzkarCategory): StringKey = when (category) {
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

private fun categoryIcon(category: AzkarCategory): ImageVector = when (category) {
    AzkarCategory.MORNING -> Icons.Filled.WbSunny
    AzkarCategory.EVENING -> Icons.Filled.NightsStay
    AzkarCategory.TRAVEL -> Icons.Filled.Flight
    AzkarCategory.AFTER_PRAYER -> Icons.Filled.Schedule
    AzkarCategory.SLEEP -> Icons.Filled.Bedtime
    AzkarCategory.WAKING_UP -> Icons.Filled.Alarm
    AzkarCategory.HOME_ENTERING -> Icons.Filled.Home
    AzkarCategory.MOSQUE -> Icons.Filled.Mosque
    AzkarCategory.FOOD_DRINK -> Icons.Filled.Restaurant
    AzkarCategory.ANXIETY_RELIEF -> Icons.Filled.Psychology
    AzkarCategory.WUDU -> Icons.Filled.WaterDrop
    AzkarCategory.RAIN_WIND -> Icons.Filled.Thunderstorm
    AzkarCategory.PROTECTION_RUQYAH -> Icons.Filled.Shield
    AzkarCategory.PRAISE_GRATITUDE -> Icons.Filled.Favorite
    AzkarCategory.MAJLIS -> Icons.Filled.Groups
    AzkarCategory.QURANIC_DUAS -> Icons.Filled.AutoStories
}
