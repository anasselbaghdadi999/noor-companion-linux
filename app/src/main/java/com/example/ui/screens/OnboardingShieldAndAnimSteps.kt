package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.notifications.BatteryOptimizationHelper
import com.example.state.AppState

@Composable
internal fun OnboardingShieldStep(
    appState: AppState,
    notifGranted: Boolean,
    exactAlarmGranted: Boolean,
    batteryExempted: Boolean,
    hasOemAutoStart: Boolean,
    onRequestNotif: () -> Unit,
    onRequestExactAlarm: () -> Unit,
    onRequestBattery: () -> Unit,
    onRequestAutoStart: () -> Unit
) {
    val lang = appState.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }

        Text(
            text = StringKey.ONBOARDING_SHIELD_TITLE.resolve(lang),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = StringKey.ONBOARDING_SHIELD_DESC.resolve(lang),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        ShieldActionRow(
            title = StringKey.OEM_CHECK_NOTIF.resolve(lang),
            granted = notifGranted,
            grantedLabel = StringKey.OEM_STATUS_GRANTED.resolve(lang),
            actionLabel = StringKey.OEM_FIX_NOW.resolve(lang),
            icon = Icons.Default.NotificationsActive,
            buttonTag = "onboarding_notif_btn",
            onClick = onRequestNotif
        )

        ShieldActionRow(
            title = StringKey.OEM_CHECK_EXACT_ALARM.resolve(lang),
            granted = exactAlarmGranted,
            grantedLabel = StringKey.OEM_STATUS_GRANTED.resolve(lang),
            actionLabel = StringKey.OEM_FIX_NOW.resolve(lang),
            icon = Icons.Default.Alarm,
            buttonTag = "onboarding_exact_alarm_btn",
            onClick = onRequestExactAlarm
        )

        ShieldActionRow(
            title = StringKey.OEM_CHECK_BATTERY.resolve(lang),
            granted = batteryExempted,
            grantedLabel = StringKey.OEM_STATUS_UNRESTRICTED.resolve(lang),
            actionLabel = StringKey.OEM_FIX_NOW.resolve(lang),
            icon = Icons.Default.BatteryChargingFull,
            buttonTag = "onboarding_battery_btn",
            onClick = onRequestBattery
        )

        if (hasOemAutoStart) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = BatteryOptimizationHelper.getOemAutoStartTip(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onRequestAutoStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_autostart_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = StringKey.OEM_OPEN_AUTOSTART.resolve(lang))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShieldActionRow(
    title: String,
    granted: Boolean,
    grantedLabel: String,
    actionLabel: String,
    icon: ImageVector,
    buttonTag: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (granted) {
                    Text(
                        text = grantedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (granted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = grantedLabel,
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                FilledTonalButton(
                    onClick = onClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag(buttonTag),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = actionLabel)
                }
            }
        }
    }
}

@Composable
internal fun OnboardingAnimationsStep(appState: AppState) {
    val lang = appState.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SlowMotionVideo,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }

        Text(
            text = StringKey.ONBOARDING_PERF_TITLE.resolve(lang),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = StringKey.ONBOARDING_PERF_DESC.resolve(lang),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        val options = listOf(
            Triple(
                true,
                Pair(
                    StringKey.ANIMATIONS_ENABLE_RECOMMENDED.resolve(lang),
                    StringKey.ANIMATIONS_ENABLE_RECOMMENDED_DESC.resolve(lang)
                ),
                Pair(Icons.Default.SlowMotionVideo, "onboarding_anim_enable_card")
            ),
            Triple(
                false,
                Pair(
                    StringKey.ANIMATIONS_DISABLE_LITE.resolve(lang),
                    StringKey.ANIMATIONS_DISABLE_LITE_DESC.resolve(lang)
                ),
                Pair(Icons.Default.Bolt, "onboarding_anim_disable_card")
            )
        )

        options.forEach { (enableValue, texts, iconAndTag) ->
            val selected = appState.animationsEnabled == enableValue
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        appState.setAnimationsEnabled(enableValue)
                        appState.setAnimationsPromptShown(true)
                    }
                    .testTag(iconAndTag.second),
                shape = RoundedCornerShape(18.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = iconAndTag.first,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = texts.first,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = texts.second,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
