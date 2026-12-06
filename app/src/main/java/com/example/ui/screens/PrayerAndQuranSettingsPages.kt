package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.components.PrayerNotificationsCard
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorContentTransform

@Composable
fun PrayerAndAlertsSettingsPage(
    appState: AppState,
    hasNotificationPermission: Boolean,
    isBatteryExempted: Boolean,
    canExactAlarm: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatteryDialog: () -> Unit
) {
    val lang = appState.language
    val animationsEnabled = LocalAnimationsEnabled.current
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }

    val tabs = remember(lang) {
        listOf(
            0 to StringKey.SETTINGS_SUBTAB_ALERTS.resolve(lang),
            1 to StringKey.SETTINGS_SUBTAB_CALC.resolve(lang),
            2 to StringKey.SETTINGS_SUBTAB_REMINDERS.resolve(lang)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { (idx, label) ->
                    val selected = selectedSubTab == idx
                    Surface(
                        onClick = { selectedSubTab = idx },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_prayer_subtab_$idx"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                        tonalElevation = if (selected) 2.dp else 0.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = selectedSubTab,
            transitionSpec = { noorContentTransform(animationsEnabled, 0.06f) },
            label = "prayer_settings_subtab"
        ) { tab ->
            when (tab) {
                0 -> PrayerNotificationsCard(appState = appState)
                1 -> ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_precision_prayer_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    AdvancedPrayerPrecisionControls(
                        appState = appState,
                        language = lang,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                else -> PrayerRemindersAndBatterySubTab(
                    appState = appState,
                    hasNotificationPermission = hasNotificationPermission,
                    isBatteryExempted = isBatteryExempted,
                    canExactAlarm = canExactAlarm,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenBatteryDialog = onOpenBatteryDialog
                )
            }
        }
    }
}
