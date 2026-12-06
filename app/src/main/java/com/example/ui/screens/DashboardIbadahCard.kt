package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.prayer.PrayerItem
import com.example.data.quran.KhatmahPlan
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.noorColorSpec
import com.example.ui.theme.noorDirectionalContentTransform
import com.example.ui.theme.noorFloatSpec

internal enum class DailyIbadahTab {
    PRAYERS, KHATMAH, AZKAR
}

@Composable
internal fun UnifiedDailyIbadahCard(
    selectedTab: DailyIbadahTab,
    onSelectTab: (DailyIbadahTab) -> Unit,
    appState: AppState,
    khatmahPlan: KhatmahPlan,
    obligatoryPrayers: List<PrayerItem>,
    morningDone: Int,
    morningTotal: Int,
    eveningDone: Int,
    eveningTotal: Int,
    totalAzkarDone: Int,
    totalAzkarCount: Int,
    lang: AppLanguage,
    animationsEnabled: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_daily_ibadah_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = StringKey.DASHBOARD_DAILY_TRACKERS_TITLE.resolve(lang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple(DailyIbadahTab.PRAYERS, StringKey.NAV_PRAYER_TIMES, "tab_ibadah_prayers"),
                        Triple(DailyIbadahTab.KHATMAH, StringKey.NAV_KHATMAH, "tab_ibadah_khatmah"),
                        Triple(DailyIbadahTab.AZKAR, StringKey.NAV_AZKAR, "tab_ibadah_azkar")
                    ).forEach { (tab, labelKey, tag) ->
                        val isSelected = selectedTab == tab
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                            animationSpec = noorColorSpec(animationsEnabled),
                            label = "ibadah_pill_$tag"
                        )
                        val pillFg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = noorColorSpec(animationsEnabled),
                            label = "ibadah_fg_$tag"
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = pillBg,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectTab(tab) }
                                .minimumInteractiveComponentSize()
                                .testTag(tag)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = labelKey.resolve(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    noorDirectionalContentTransform(
                        enabled = animationsEnabled,
                        isForward = targetState.ordinal >= initialState.ordinal,
                        slideDistanceRatio = 0.14f
                    )
                },
                label = "daily_ibadah_content"
            ) { tab ->
                when (tab) {
                    DailyIbadahTab.PRAYERS -> DailyIbadahPrayersContent(
                        appState = appState,
                        obligatoryPrayers = obligatoryPrayers,
                        lang = lang,
                        animationsEnabled = animationsEnabled
                    )
                    DailyIbadahTab.KHATMAH -> DailyIbadahKhatmahContent(
                        appState = appState,
                        khatmahPlan = khatmahPlan,
                        lang = lang,
                        animationsEnabled = animationsEnabled
                    )
                    DailyIbadahTab.AZKAR -> DailyIbadahAzkarContent(
                        appState = appState,
                        morningDone = morningDone,
                        morningTotal = morningTotal,
                        eveningDone = eveningDone,
                        eveningTotal = eveningTotal,
                        totalAzkarDone = totalAzkarDone,
                        totalAzkarCount = totalAzkarCount,
                        lang = lang,
                        animationsEnabled = animationsEnabled
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyIbadahPrayersContent(
    appState: AppState,
    obligatoryPrayers: List<PrayerItem>,
    lang: AppLanguage,
    animationsEnabled: Boolean
) {
    val totalObligatory = obligatoryPrayers.size.coerceAtLeast(5)
    val completedIds = appState.completedDailyPrayers
    val completedPrayersCount = obligatoryPrayers.count { it.id in completedIds }
    val allPrayersDone = completedPrayersCount >= totalObligatory
    val rawProgress = (completedPrayersCount.toFloat() / totalObligatory.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "dash_prayers_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_prayer_tracker_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (allPrayersDone) Icons.Default.CheckCircle else Icons.Default.AccessTimeFilled,
                    contentDescription = null,
                    tint = if (allPrayersDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${StringKey.PRAYER_TRACKER_TODAY_SUMMARY.resolve(lang)}: $completedPrayersCount / $totalObligatory",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${appState.prayerStreakDays} • ${StringKey.PRAYER_TRACKER_STREAK.resolve(lang)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            obligatoryPrayers.forEach { prayer ->
                val isDone = prayer.id in completedIds
                FilterChip(
                    selected = isDone,
                    onClick = { appState.toggleDailyPrayerCompleted(prayer.id) },
                    label = {
                        Text(
                            text = prayer.nameKey.resolve(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = if (isDone) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        null
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dashboard_track_prayer_${prayer.id}")
                )
            }
        }
    }
}
