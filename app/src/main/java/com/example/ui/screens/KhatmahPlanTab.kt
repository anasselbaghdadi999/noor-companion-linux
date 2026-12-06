package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.quran.KhatmahPlan
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import java.util.Locale

private val KHATMAH_PRESET_DAYS = listOf(15, 30, 60, 90)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KhatmahPlanSetupCard(
    language: AppLanguage,
    selectedPresetDays: Int,
    customDaysInput: String,
    onSelectPresetDays: (Int) -> Unit,
    onCustomDaysChanged: (String) -> Unit,
    onApplyPlan: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("khatmah_plan_setup_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = StringKey.KHATMAH_TARGET_DAYS.resolve(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KHATMAH_PRESET_DAYS.forEach { days ->
                    val dayLabel = when (language) {
                        AppLanguage.ARABIC -> "$days يوماً"
                        AppLanguage.ENGLISH -> "$days Days"
                        AppLanguage.FRENCH -> "$days Jours"
                    }
                    FilterChip(
                        selected = selectedPresetDays == days,
                        onClick = { onSelectPresetDays(days) },
                        label = { Text(dayLabel) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chip_khatmah_days_$days")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customDaysInput,
                    onValueChange = onCustomDaysChanged,
                    label = { Text(StringKey.KHATMAH_CUSTOM_DAYS.resolve(language)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_khatmah_custom_days")
                )

                Button(
                    onClick = onApplyPlan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_khatmah_apply_plan")
                ) {
                    Text(StringKey.KHATMAH_START_PLAN.resolve(language))
                }
            }
        }
    }
}

@Composable
internal fun KhatmahReminderCard(
    appState: AppState,
    plan: KhatmahPlan,
    language: AppLanguage,
    onToggleReminder: (Boolean) -> Unit,
    onOpenTimePicker: () -> Unit,
    onAdjustHour: (Int) -> Unit,
    onResetPlan: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("khatmah_reminder_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = StringKey.KHATMAH_AUTO_SYNC_TITLE.resolve(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = StringKey.KHATMAH_AUTO_SYNC_DESC.resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = appState.khatmahAutoSyncEnabled,
                    onCheckedChange = { appState.setKhatmahAutoSyncEnabled(it) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("switch_khatmah_auto_sync")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = StringKey.KHATMAH_REMINDER_TITLE.resolve(language),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = StringKey.KHATMAH_REMINDER_TITLE.resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = StringKey.KHATMAH_REMINDER_BODY.resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Switch(
                    checked = plan.reminderEnabled,
                    onCheckedChange = onToggleReminder,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("switch_khatmah_reminder")
                )
            }

            if (plan.reminderEnabled) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = StringKey.KHATMAH_REMINDER_TIME_LABEL.resolve(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onOpenTimePicker,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_khatmah_pick_time")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = StringKey.KHATMAH_REMINDER_TIME_LABEL.resolve(language),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", plan.reminderHour, plan.reminderMinute),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onAdjustHour(-1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_khatmah_hour_dec")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease hour")
                            }
                            IconButton(
                                onClick = { onAdjustHour(+1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_khatmah_hour_inc")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase hour")
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onResetPlan()
                    Toast.makeText(
                        context,
                        StringKey.KHATMAH_RESET_PLAN.resolve(language),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("btn_khatmah_reset")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(StringKey.KHATMAH_RESET_PLAN.resolve(language))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KhatmahReminderTimeDialog(
    plan: KhatmahPlan,
    language: AppLanguage,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = plan.reminderHour,
        initialMinute = plan.reminderMinute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = StringKey.KHATMAH_REMINDER_TIME_LABEL.resolve(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = timePickerState)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_khatmah_time_confirm")
            ) {
                Text(StringKey.OK_ACTION.resolve(language))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_khatmah_time_cancel")
            ) {
                Text(StringKey.CANCEL_ACTION.resolve(language))
            }
        }
    )
}
