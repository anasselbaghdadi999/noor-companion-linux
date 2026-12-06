package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.notifications.PrayerNotificationScheduler
import com.example.notifications.ScheduledPrayerAlarm
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit

private val PRE_PRAYER_PRESET_MINUTES = listOf(5, 6, 10, 15, 20, 30)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PrePrayerReminderSection(
    appState: AppState,
    nextAlarm: ScheduledPrayerAlarm?,
    onOpenCustomDialog: () -> Unit,
    onSyncPrayersAndWidgets: (String) -> Unit
) {
    val lang = appState.language
    val animationsEnabled = LocalAnimationsEnabled.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pre_prayer_reminder_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        tint = if (appState.prePrayerReminderEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.PRE_PRAYER_REMINDER_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = StringKey.PRE_PRAYER_REMINDER_DESC.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = appState.prePrayerReminderEnabled,
                    onCheckedChange = { enabled ->
                        appState.setPrePrayerReminderEnabled(enabled)
                        onSyncPrayersAndWidgets("pre_prayer_reminder_toggle")
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("switch_pre_prayer_reminder")
                )
            }

            AnimatedVisibility(
                visible = appState.prePrayerReminderEnabled,
                enter = noorEnter(animationsEnabled),
                exit = noorExit(animationsEnabled)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val samplePrayerName = nextAlarm?.nameKey?.resolve(lang)
                        ?: StringKey.PRAYER_ISHA.resolve(lang)
                    val previewText = PrayerNotificationScheduler.formatPrePrayerMessage(
                        lang = lang,
                        prayerName = samplePrayerName,
                        leadMinutes = appState.prePrayerReminderMinutes
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("pre_prayer_preview_text")
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PRE_PRAYER_PRESET_MINUTES.forEach { preset ->
                            val isSelected = appState.prePrayerReminderMinutes == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    appState.setPrePrayerReminderMinutes(preset)
                                    onSyncPrayersAndWidgets("pre_prayer_preset_$preset")
                                },
                                label = {
                                    Text(
                                        text = "$preset ${StringKey.PRE_PRAYER_MINUTES_UNIT.resolve(lang)}",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("chip_pre_prayer_$preset")
                            )
                        }

                        val isCustomValue = appState.prePrayerReminderMinutes !in PRE_PRAYER_PRESET_MINUTES
                        FilterChip(
                            selected = isCustomValue,
                            onClick = onOpenCustomDialog,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = {
                                val customLabel = if (isCustomValue) {
                                    "${appState.prePrayerReminderMinutes} ${StringKey.PRE_PRAYER_MINUTES_UNIT.resolve(lang)}"
                                } else {
                                    StringKey.PRE_PRAYER_CUSTOM_BTN.resolve(lang)
                                }
                                Text(
                                    text = customLabel,
                                    fontWeight = if (isCustomValue) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_pre_prayer_custom")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                val nextVal = (appState.prePrayerReminderMinutes - 1).coerceAtLeast(1)
                                appState.setPrePrayerReminderMinutes(nextVal)
                                onSyncPrayersAndWidgets("pre_prayer_minus")
                            },
                            enabled = appState.prePrayerReminderMinutes > 1,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pre_prayer_minus")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = StringKey.FONT_SIZE_DECREASE.resolve(lang)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "${appState.prePrayerReminderMinutes} ${StringKey.PRE_PRAYER_MINUTES_UNIT.resolve(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("pre_prayer_minutes_value")
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        FilledTonalIconButton(
                            onClick = {
                                val nextVal = (appState.prePrayerReminderMinutes + 1).coerceAtMost(60)
                                appState.setPrePrayerReminderMinutes(nextVal)
                                onSyncPrayersAndWidgets("pre_prayer_plus")
                            },
                            enabled = appState.prePrayerReminderMinutes < 60,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pre_prayer_plus")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = StringKey.FONT_SIZE_INCREASE.resolve(lang)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PrePrayerCustomMinutesDialog(
    appState: AppState,
    onConfirmValidMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = appState.language
    var minutesInput by remember { mutableStateOf(appState.prePrayerReminderMinutes.toString()) }
    val parsedMinutes = minutesInput.trim().toIntOrNull()
    val isValid = parsedMinutes != null && parsedMinutes in 1..60

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = StringKey.PRE_PRAYER_CUSTOM_TITLE.resolve(lang),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = StringKey.PRE_PRAYER_REMINDER_DESC.resolve(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = minutesInput,
                    onValueChange = { raw ->
                        minutesInput = raw.filter { it.isDigit() }.take(2)
                    },
                    singleLine = true,
                    label = { Text(StringKey.PRE_PRAYER_CUSTOM_HINT.resolve(lang)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = minutesInput.isNotEmpty() && !isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pre_prayer_custom_minutes")
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = {
                    parsedMinutes?.let(onConfirmValidMinutes)
                    onDismiss()
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_confirm_pre_prayer_custom")
            ) {
                Text(StringKey.OK_ACTION.resolve(lang))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(StringKey.CANCEL_ACTION.resolve(lang))
            }
        }
    )
}
