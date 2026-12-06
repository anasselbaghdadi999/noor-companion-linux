package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.notifications.PrayerNotificationScheduler
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit

@Composable
internal fun PrayerSecondaryTimingSections(
    appState: AppState,
    hasNotificationPermission: Boolean,
    canExactAlarm: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onSyncPrayersAndWidgets: (String) -> Unit
) {
    val lang = appState.language
    val context = LocalContext.current
    val animationsEnabled = LocalAnimationsEnabled.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Pre-Fajr (Qiyam) Wake-up Reminder
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pre_fajr_reminder_section")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.PRE_FAJR_REMINDER_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = StringKey.PRE_FAJR_REMINDER_DESC.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = appState.preFajrReminderEnabled,
                        onCheckedChange = { enabled ->
                            appState.setPreFajrReminderEnabled(enabled)
                            onSyncPrayersAndWidgets("pre_fajr_toggle")
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("switch_pre_fajr_reminder")
                    )
                }

                AnimatedVisibility(
                    visible = appState.preFajrReminderEnabled,
                    enter = noorEnter(animationsEnabled),
                    exit = noorExit(animationsEnabled)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                val nextVal = (appState.preFajrReminderMinutes - 5).coerceAtLeast(5)
                                appState.setPreFajrReminderMinutes(nextVal)
                                onSyncPrayersAndWidgets("pre_fajr_minus")
                            },
                            enabled = appState.preFajrReminderMinutes > 5,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_pre_fajr_minus")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = StringKey.FONT_SIZE_DECREASE.resolve(lang)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "${appState.preFajrReminderMinutes} ${StringKey.PRE_PRAYER_MINUTES_UNIT.resolve(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("pre_fajr_minutes_value")
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        FilledTonalIconButton(
                            onClick = {
                                val nextVal = (appState.preFajrReminderMinutes + 5).coerceAtMost(60)
                                appState.setPreFajrReminderMinutes(nextVal)
                                onSyncPrayersAndWidgets("pre_fajr_plus")
                            },
                            enabled = appState.preFajrReminderMinutes < 60,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_pre_fajr_plus")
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

        // 2. Friday Early Jumu'ah Reminder
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("jumuah_early_reminder_section")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.JUMUAH_EARLY_REMINDER_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = StringKey.JUMUAH_EARLY_REMINDER_DESC.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = appState.jumuahEarlyReminderEnabled,
                        onCheckedChange = { enabled ->
                            appState.setJumuahEarlyReminderEnabled(enabled)
                            onSyncPrayersAndWidgets("jumuah_early_toggle")
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("switch_jumuah_early_reminder")
                    )
                }

                AnimatedVisibility(
                    visible = appState.jumuahEarlyReminderEnabled,
                    enter = noorEnter(animationsEnabled),
                    exit = noorExit(animationsEnabled)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                val nextVal = (appState.jumuahEarlyMinutes - 5).coerceAtLeast(10)
                                appState.setJumuahEarlyMinutes(nextVal)
                                onSyncPrayersAndWidgets("jumuah_early_minus")
                            },
                            enabled = appState.jumuahEarlyMinutes > 10,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_jumuah_early_minus")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = StringKey.FONT_SIZE_DECREASE.resolve(lang)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "${appState.jumuahEarlyMinutes} ${StringKey.PRE_PRAYER_MINUTES_UNIT.resolve(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("jumuah_early_minutes_value")
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        FilledTonalIconButton(
                            onClick = {
                                val nextVal = (appState.jumuahEarlyMinutes + 5).coerceAtMost(90)
                                appState.setJumuahEarlyMinutes(nextVal)
                                onSyncPrayersAndWidgets("jumuah_early_plus")
                            },
                            enabled = appState.jumuahEarlyMinutes < 90,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_jumuah_early_plus")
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

        // 3. Iqamah Post-Adhan Reminder
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("iqamah_reminder_section")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.IQAMAH_REMINDER_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = StringKey.IQAMAH_REMINDER_DESC.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = appState.iqamahNotificationEnabled,
                        onCheckedChange = { enabled ->
                            appState.setIqamahNotificationEnabled(enabled)
                            onSyncPrayersAndWidgets("iqamah_toggle")
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("switch_iqamah_reminder")
                    )
                }

                AnimatedVisibility(
                    visible = appState.iqamahNotificationEnabled,
                    enter = noorEnter(animationsEnabled),
                    exit = noorExit(animationsEnabled)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = StringKey.IQAMAH_OFFSET_LABEL.resolve(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    val nextVal = (appState.iqamahDelayMinutes - 5).coerceAtLeast(5)
                                    appState.setIqamahDelayMinutes(nextVal)
                                    onSyncPrayersAndWidgets("iqamah_minus")
                                },
                                enabled = appState.iqamahDelayMinutes > 5,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_iqamah_minus")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = StringKey.FONT_SIZE_DECREASE.resolve(lang)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "${appState.iqamahDelayMinutes} ${StringKey.PRE_PRAYER_MINUTES_UNIT.resolve(lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("iqamah_minutes_value")
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            FilledTonalIconButton(
                                onClick = {
                                    val nextVal = (appState.iqamahDelayMinutes + 5).coerceAtMost(30)
                                    appState.setIqamahDelayMinutes(nextVal)
                                    onSyncPrayersAndWidgets("iqamah_plus")
                                },
                                enabled = appState.iqamahDelayMinutes < 30,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_iqamah_plus")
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

        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = StringKey.PRAYER_ALERTS_PERMISSION_NEEDED.resolve(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    FilledTonalButton(
                        onClick = onRequestNotificationPermission,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_allow_prayer_notifications")
                    ) {
                        Text(text = StringKey.FRIDAY_REMINDERS_ALLOW_BTN.resolve(lang))
                    }
                }
            }
        } else if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = StringKey.PRAYER_ALERTS_EXACT_ALARM_HINT.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = {
                            PrayerNotificationScheduler.openExactAlarmSettings(context)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_allow_exact_alarm")
                    ) {
                        Text(text = StringKey.PRAYER_ALERTS_EXACT_ALARM_BTN.resolve(lang))
                    }
                }
            }
        }
    }
}
