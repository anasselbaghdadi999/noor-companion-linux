package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.state.HighLatitudeRule
import com.example.widgets.WidgetRefreshCoordinator
import java.util.TimeZone

private val HIGH_LATITUDE_RULES_LABELS: List<Pair<HighLatitudeRule, StringKey>> = listOf(
    HighLatitudeRule.NONE to StringKey.HIGH_LATITUDE_NONE,
    HighLatitudeRule.MIDDLE_OF_THE_NIGHT to StringKey.HIGH_LATITUDE_MIDDLE_NIGHT,
    HighLatitudeRule.ONE_SEVENTH to StringKey.HIGH_LATITUDE_ONE_SEVENTH,
    HighLatitudeRule.ANGLE_BASED to StringKey.HIGH_LATITUDE_ANGLE_BASED
)

private val OBLIGATORY_OFFSET_PRAYERS: List<Pair<Int, StringKey>> = listOf(
    1 to StringKey.PRAYER_FAJR,
    3 to StringKey.PRAYER_DHUHR,
    4 to StringKey.PRAYER_ASR,
    5 to StringKey.PRAYER_MAGHRIB,
    6 to StringKey.PRAYER_ISHA
)

@Composable
fun AdvancedPrayerPrecisionControls(
    appState: AppState,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showTimeZoneDialog by remember { mutableStateOf(false) }

    val activeTzLabel = if (appState.userTimeZoneId.isBlank()) {
        "${StringKey.TIMEZONE_AUTO_SYSTEM.resolve(language)} (${TimeZone.getDefault().id})"
    } else {
        appState.userTimeZoneId
    }

    val scheduleSync: (String) -> Unit = { reason ->
        WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
            context = context,
            reschedulePrayers = appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
            reason = reason
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = StringKey.TIMEZONE_SETTING_TITLE.resolve(language),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { showTimeZoneDialog = true }
                .minimumInteractiveComponentSize()
                .testTag("setting_timezone_row"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = activeTzLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = StringKey.HIJRI_OFFSET_RESET.resolve(language).takeIf { appState.userTimeZoneId.isNotBlank() }
                        ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text(
            text = StringKey.HIGH_LATITUDE_TITLE.resolve(language),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HIGH_LATITUDE_RULES_LABELS.forEach { (rule, labelKey) ->
                val selected = appState.highLatitudeRule == rule
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            appState.setHighLatitudeRule(rule)
                            scheduleSync("high_latitude_rule")
                        }
                        .testTag("setting_high_latitude_${rule.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = labelKey.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = StringKey.MANUAL_OFFSETS_TITLE.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = StringKey.MANUAL_OFFSETS_DESC.resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (appState.manualPrayerOffsets.isNotEmpty()) {
                TextButton(
                    onClick = {
                        appState.resetManualPrayerOffsets()
                        scheduleSync("reset_manual_offsets")
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_offset_reset_all")
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = StringKey.HIJRI_OFFSET_RESET.resolve(language),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = StringKey.HIJRI_OFFSET_RESET.resolve(language))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_manual_offsets_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OBLIGATORY_OFFSET_PRAYERS.forEach { (prayerId, nameKey) ->
                val currentOffset = appState.manualPrayerOffsets[prayerId] ?: 0
                val signedText = if (currentOffset > 0) {
                    "+$currentOffset ${StringKey.MINUTES_SHORT.resolve(language)}"
                } else {
                    "$currentOffset ${StringKey.MINUTES_SHORT.resolve(language)}"
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = nameKey.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    appState.setManualPrayerOffset(prayerId, currentOffset - 1)
                                    scheduleSync("manual_offset_dec")
                                },
                                enabled = currentOffset > -30,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_offset_dec_$prayerId")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "-1"
                                )
                            }
                            Text(
                                text = signedText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (currentOffset == 0) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.testTag("offset_value_$prayerId")
                            )
                            FilledTonalIconButton(
                                onClick = {
                                    appState.setManualPrayerOffset(prayerId, currentOffset + 1)
                                    scheduleSync("manual_offset_inc")
                                },
                                enabled = currentOffset < 30,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_offset_inc_$prayerId")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "+1"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimeZoneDialog) {
        TimeZonePickerDialog(
            language = language,
            currentTimeZoneId = appState.userTimeZoneId,
            onTimeZoneSelected = { selectedId ->
                appState.setUserTimeZoneId(selectedId)
                scheduleSync("timezone_changed")
                showTimeZoneDialog = false
            },
            onDismiss = { showTimeZoneDialog = false }
        )
    }
}
