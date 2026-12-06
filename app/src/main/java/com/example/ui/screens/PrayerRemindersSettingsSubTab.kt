package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.notifications.BatteryOptimizationHelper
import com.example.notifications.DailySunnahReminderManager
import com.example.notifications.FridayReminderScheduler
import com.example.notifications.FridayScheduledEvent
import com.example.notifications.PrayerNotificationScheduler
import com.example.state.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun PrayerRemindersAndBatterySubTab(
    appState: AppState,
    hasNotificationPermission: Boolean,
    isBatteryExempted: Boolean,
    canExactAlarm: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatteryDialog: () -> Unit
) {
    val lang = appState.language
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val coroutineScope = rememberCoroutineScope()

    val fridayEvents by produceState<List<FridayScheduledEvent>>(
        emptyList(),
        appState.fridayRemindersEnabled,
        appState.userLatitude,
        appState.userLongitude,
        appState.calculationMethodId,
        appState.asrHanafi,
        appState.hijriDayOffset,
        appState.userTimeZoneId,
        appState.highLatitudeRule,
        appState.manualPrayerOffsets
    ) {
        value = if (!appState.fridayRemindersEnabled) {
            emptyList()
        } else {
            withContext(Dispatchers.Default) {
                FridayReminderScheduler.computeFridaySunnahSchedule(appContext)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_friday_reminders_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.FRIDAY_REMINDERS_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = StringKey.FRIDAY_REMINDERS_DESC.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = appState.fridayRemindersEnabled,
                        onCheckedChange = { enabled ->
                            appState.setFridayRemindersEnabled(enabled)
                            if (enabled) {
                                if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    onRequestNotificationPermission()
                                } else {
                                    coroutineScope.launch(Dispatchers.Default) {
                                        FridayReminderScheduler.scheduleFridayReminders(appContext)
                                    }
                                }
                            } else {
                                coroutineScope.launch(Dispatchers.Default) {
                                    FridayReminderScheduler.cancelFridayReminders(appContext)
                                }
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("switch_friday_reminders")
                    )
                }

                if (appState.fridayRemindersEnabled && fridayEvents.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = StringKey.FRIDAY_SCHEDULE_INFO.resolve(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            fridayEvents.forEach { scheduled ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("friday_event_row_${scheduled.event.name.lowercase()}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = scheduled.event.titleKey.resolve(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = scheduled.formattedTime24,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                if (appState.fridayRemindersEnabled && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    FilledTonalButton(
                        onClick = onRequestNotificationPermission,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_allow_friday_notifications")
                    ) {
                        Text(text = StringKey.FRIDAY_REMINDERS_ALLOW_BTN.resolve(lang))
                    }
                } else if (appState.fridayRemindersEnabled && !canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    FilledTonalButton(
                        onClick = { PrayerNotificationScheduler.openExactAlarmSettings(context) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_friday_allow_exact_alarm")
                    ) {
                        Text(text = StringKey.PRAYER_ALERTS_EXACT_ALARM_BTN.resolve(lang))
                    }
                }
            }
        }

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_sunnah_azkar_fasting_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsSwitchRow(
                    title = StringKey.AZKAR_REMINDERS_SETTING_TITLE.resolve(lang),
                    subtitle = StringKey.AZKAR_REMINDERS_SETTING_DESC.resolve(lang),
                    checked = appState.azkarRemindersEnabled,
                    testTag = "switch_azkar_reminders",
                    onCheckedChange = { enabled ->
                        appState.setAzkarRemindersEnabled(enabled)
                        if (enabled && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            onRequestNotificationPermission()
                        }
                        coroutineScope.launch(Dispatchers.Default) {
                            DailySunnahReminderManager.rescheduleAll(appContext)
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SettingsSwitchRow(
                    title = StringKey.FASTING_REMINDERS_SETTING_TITLE.resolve(lang),
                    subtitle = StringKey.FASTING_REMINDERS_SETTING_DESC.resolve(lang),
                    checked = appState.fastingRemindersEnabled,
                    testTag = "switch_fasting_reminders",
                    onCheckedChange = { enabled ->
                        appState.setFastingRemindersEnabled(enabled)
                        if (enabled && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            onRequestNotificationPermission()
                        }
                        coroutineScope.launch(Dispatchers.Default) {
                            DailySunnahReminderManager.rescheduleAll(appContext)
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SettingsSwitchRow(
                    title = StringKey.AZKAR_SLEEP_REMINDER_TITLE.resolve(lang),
                    subtitle = StringKey.AZKAR_SLEEP_REMINDER_DESC.resolve(lang),
                    checked = appState.sleepAzkarReminderEnabled,
                    testTag = "switch_sleep_azkar_reminder",
                    onCheckedChange = { enabled ->
                        appState.setSleepAzkarReminderEnabled(enabled)
                        if (enabled && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            onRequestNotificationPermission()
                        }
                        coroutineScope.launch(Dispatchers.Default) {
                            DailySunnahReminderManager.rescheduleAll(appContext)
                        }
                    }
                )
            }
        }

        val oemTip = remember(lang) { BatteryOptimizationHelper.getOemAutoStartTip(lang) }
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_battery_opt_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isBatteryExempted) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isBatteryExempted) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.WarningAmber
                            },
                            contentDescription = null,
                            tint = if (isBatteryExempted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBatteryExempted) {
                                StringKey.BATTERY_OPT_EXEMPTED.resolve(lang)
                            } else {
                                StringKey.BATTERY_OPT_RESTRICTED.resolve(lang)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isBatteryExempted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier.testTag("battery_opt_status_badge")
                        )
                    }
                }

                Text(
                    text = StringKey.BATTERY_OPT_DESC.resolve(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = oemTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                FilledTonalButton(
                    onClick = onOpenBatteryDialog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("btn_open_battery_opt_dialog"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = StringKey.BATTERY_OPT_ACTION.resolve(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { appState.navigateTo(AppScreen.OEM_DIAGNOSTICS) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("btn_open_oem_diagnostics"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = StringKey.TITLE_OEM_DIAGNOSTICS.resolve(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        )
    }
}
