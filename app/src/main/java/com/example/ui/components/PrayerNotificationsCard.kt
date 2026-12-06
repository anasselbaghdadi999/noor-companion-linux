package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.notifications.PrayerNotificationScheduler
import com.example.notifications.ScheduledPrayerAlarm
import com.example.state.AppState
import com.example.state.PrayerAlertMode
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit
import com.example.widgets.WidgetRefreshCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerNotificationsCard(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lifecycleOwner = LocalLifecycleOwner.current
    val animationsEnabled = LocalAnimationsEnabled.current

    var hasNotificationPermission by remember {
        mutableStateOf(PrayerNotificationScheduler.hasNotificationPermission(context))
    }
    var canExactAlarm by remember {
        mutableStateOf(PrayerNotificationScheduler.canScheduleExactAlarms(context))
    }
    var showCustomMinutesDialog by remember { mutableStateOf(false) }

    val syncPrayersAndWidgets: (Boolean, String) -> Unit = { reschedule, reason ->
        WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
            context = appContext,
            reschedulePrayers = reschedule,
            reason = reason
        )
    }

    DisposableEffect(lifecycleOwner, context, appState.prayerNotificationsEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = PrayerNotificationScheduler.hasNotificationPermission(context)
                canExactAlarm = PrayerNotificationScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || PrayerNotificationScheduler.hasNotificationPermission(context)
        if (hasNotificationPermission && appState.prayerNotificationsEnabled) {
            syncPrayersAndWidgets(appState.enabledPrayerIds.isNotEmpty(), "notif_permission_granted")
        }
    }

    val nextAlarm by produceState<ScheduledPrayerAlarm?>(
        null,
        appState.prayerNotificationsEnabled,
        appState.enabledPrayerIds,
        appState.userLatitude,
        appState.userLongitude,
        appState.calculationMethodId,
        appState.asrHanafi,
        appState.userTimeZoneId,
        appState.hijriDayOffset,
        appState.highLatitudeRule,
        appState.manualPrayerOffsets,
        lang
    ) {
        value = withContext(Dispatchers.Default) {
            PrayerNotificationScheduler.getNextScheduledAlarm(appContext)
        }
    }

    if (showCustomMinutesDialog) {
        PrePrayerCustomMinutesDialog(
            appState = appState,
            onConfirmValidMinutes = { valid ->
                appState.setPrePrayerReminderMinutes(valid)
                syncPrayersAndWidgets(
                    appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
                    "pre_prayer_custom_minutes"
                )
            },
            onDismiss = { showCustomMinutesDialog = false }
        )
    }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_notifications_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (appState.prayerNotificationsEnabled) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (appState.prayerNotificationsEnabled) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.NotificationsOff
                            },
                            contentDescription = null,
                            tint = if (appState.prayerNotificationsEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.PRAYER_ALERTS_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val alarm = nextAlarm
                        val statusSubtitle = when {
                            !appState.prayerNotificationsEnabled -> StringKey.PRAYER_ALERTS_PAUSED.resolve(lang)
                            alarm != null -> {
                                val nextLabel = alarm.nameKey.resolve(lang)
                                val tomorrowSuffix = if (alarm.isTomorrow) {
                                    " (${StringKey.TOMORROW_PREFIX.resolve(lang)})"
                                } else {
                                    ""
                                }
                                "${StringKey.PRAYER_ALERTS_ACTIVE_NEXT.resolve(lang)}: $nextLabel • ${alarm.formattedTime24}$tomorrowSuffix"
                            }
                            else -> StringKey.PRAYER_ALERTS_NO_PRAYERS_SELECTED.resolve(lang)
                        }
                        Text(
                            text = statusSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (appState.prayerNotificationsEnabled && nextAlarm != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            lineHeight = 17.sp,
                            modifier = Modifier.testTag("prayer_alerts_status_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Switch(
                    checked = appState.prayerNotificationsEnabled,
                    onCheckedChange = { enabled ->
                        appState.setPrayerNotificationsEnabled(enabled)
                        if (enabled) {
                            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                syncPrayersAndWidgets(appState.enabledPrayerIds.isNotEmpty(), "master_prayer_notif_on")
                            }
                        } else {
                            syncPrayersAndWidgets(false, "master_prayer_notif_off")
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("switch_prayer_notifications")
                )
            }

            AnimatedVisibility(
                visible = appState.prayerNotificationsEnabled,
                enter = noorEnter(animationsEnabled),
                exit = noorExit(animationsEnabled)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = StringKey.PRAYER_ALERTS_DESC.resolve(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrayerNotificationScheduler.OBLIGATORY_PRAYER_IDS.forEach { prayerId ->
                            val selected = prayerId in appState.enabledPrayerIds
                            val label = PrayerNotificationScheduler.prayerNameKeyForId(prayerId).resolve(lang)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val nextSelected = !selected
                                    appState.togglePrayerNotification(prayerId, nextSelected)
                                    val hasAnyAfterToggle = if (nextSelected) {
                                        true
                                    } else {
                                        (appState.enabledPrayerIds - prayerId).isNotEmpty()
                                    }
                                    syncPrayersAndWidgets(hasAnyAfterToggle, "chip_prayer_notif_$prayerId")
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("chip_prayer_notif_$prayerId")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = StringKey.PRAYER_ALERT_MODE_TITLE.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrayerAlertMode.entries.forEach { mode ->
                                val isSelected = appState.prayerAlertMode == mode
                                val modeLabelKey = when (mode) {
                                    PrayerAlertMode.FULL_ADHAN -> StringKey.ALERT_MODE_FULL_ADHAN
                                    PrayerAlertMode.SHORT_TAKBEER -> StringKey.ALERT_MODE_SHORT_TAKBEER
                                    PrayerAlertMode.VIBRATION_ONLY -> StringKey.ALERT_MODE_VIBRATION
                                    PrayerAlertMode.SILENT -> StringKey.ALERT_MODE_SILENT
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { appState.setPrayerAlertMode(mode) },
                                    label = {
                                        Text(
                                            text = modeLabelKey.resolve(lang),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("alert_mode_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    PrePrayerReminderSection(
                        appState = appState,
                        nextAlarm = nextAlarm,
                        onOpenCustomDialog = { showCustomMinutesDialog = true },
                        onSyncPrayersAndWidgets = { reason ->
                            syncPrayersAndWidgets(
                                appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
                                reason
                            )
                        }
                    )

                    PrayerSecondaryTimingSections(
                        appState = appState,
                        hasNotificationPermission = hasNotificationPermission,
                        canExactAlarm = canExactAlarm,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onSyncPrayersAndWidgets = { reason ->
                            syncPrayersAndWidgets(
                                appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
                                reason
                            )
                        }
                    )
                }
            }
        }
    }
}
