package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DataSaverOff
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.notifications.BatteryOptimizationHelper
import com.example.notifications.OemHealthChecker
import com.example.notifications.OemHealthStatus
import com.example.state.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OemDiagnosticsScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val lang = appState.language

    var refreshTrigger by remember { mutableIntStateOf(0) }
    var healthStatus by remember {
        mutableStateOf(
            OemHealthStatus(
                postNotificationsGranted = false,
                exactAlarmsAllowed = false,
                batteryOptimizationExempted = false,
                fullScreenIntentAllowed = false,
                backgroundDataUnrestricted = false,
                oemType = OemHealthChecker.detectOemType(),
                manufacturerLabel = Build.MANUFACTURER.orEmpty().trim().ifBlank { "Android" }
            )
        )
    }
    var testAdhanCountdown by remember { mutableIntStateOf(0) }
    var testAdhanScheduledOnce by remember { mutableStateOf(false) }

    LaunchedEffect(refreshTrigger, context) {
        val appCtx = context.applicationContext
        healthStatus = withContext(Dispatchers.Default) {
            OemHealthChecker.inspect(appCtx)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshTrigger++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTrigger++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(testAdhanCountdown) {
        if (testAdhanCountdown > 0) {
            delay(1_000L)
            testAdhanCountdown -= 1
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("oem_diagnostics_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "oem_header_card") {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("oem_diagnostics_header_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HealthAndSafety,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = StringKey.TITLE_OEM_DIAGNOSTICS.resolve(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${StringKey.OEM_DEVICE_DETECTED.resolve(lang)}: ${healthStatus.manufacturerLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (healthStatus.allCoreChecksPassed) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                }
                            ) {
                                Text(
                                    text = "${healthStatus.passedCount}/${healthStatus.totalChecksCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (healthStatus.allCoreChecksPassed) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { healthStatus.passedCount.toFloat() / healthStatus.totalChecksCount.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Text(
                            text = StringKey.OEM_DIAG_SUBTITLE.resolve(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "check_notif") {
                DiagnosticCheckCard(
                    title = StringKey.OEM_CHECK_NOTIF.resolve(lang),
                    statusText = if (healthStatus.postNotificationsGranted) {
                        StringKey.OEM_STATUS_GRANTED.resolve(lang)
                    } else {
                        StringKey.OEM_STATUS_ACTION_REQUIRED.resolve(lang)
                    },
                    isHealthy = healthStatus.postNotificationsGranted,
                    icon = Icons.Default.NotificationsActive,
                    fixLabel = StringKey.OEM_FIX_NOW.resolve(lang),
                    buttonTag = "diag_fix_notif",
                    onFixClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !healthStatus.postNotificationsGranted
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            OemHealthChecker.openNotificationSettings(context)
                        }
                    }
                )
            }

            item(key = "check_exact_alarm") {
                DiagnosticCheckCard(
                    title = StringKey.OEM_CHECK_EXACT_ALARM.resolve(lang),
                    statusText = if (healthStatus.exactAlarmsAllowed) {
                        StringKey.OEM_STATUS_GRANTED.resolve(lang)
                    } else {
                        StringKey.OEM_STATUS_ACTION_REQUIRED.resolve(lang)
                    },
                    isHealthy = healthStatus.exactAlarmsAllowed,
                    icon = Icons.Default.Alarm,
                    fixLabel = StringKey.OEM_FIX_NOW.resolve(lang),
                    buttonTag = "diag_fix_exact_alarm",
                    onFixClick = { OemHealthChecker.openExactAlarmSettings(context) }
                )
            }

            item(key = "check_battery") {
                DiagnosticCheckCard(
                    title = StringKey.OEM_CHECK_BATTERY.resolve(lang),
                    statusText = if (healthStatus.batteryOptimizationExempted) {
                        StringKey.OEM_STATUS_UNRESTRICTED.resolve(lang)
                    } else {
                        StringKey.OEM_STATUS_ACTION_REQUIRED.resolve(lang)
                    },
                    isHealthy = healthStatus.batteryOptimizationExempted,
                    icon = Icons.Default.BatteryChargingFull,
                    fixLabel = StringKey.OEM_FIX_NOW.resolve(lang),
                    buttonTag = "diag_fix_battery",
                    onFixClick = { OemHealthChecker.openBatteryOptimizationSettings(context) }
                )
            }

            item(key = "check_full_screen") {
                DiagnosticCheckCard(
                    title = StringKey.OEM_CHECK_FULL_SCREEN.resolve(lang),
                    statusText = if (healthStatus.fullScreenIntentAllowed) {
                        StringKey.OEM_STATUS_GRANTED.resolve(lang)
                    } else {
                        StringKey.OEM_STATUS_ACTION_REQUIRED.resolve(lang)
                    },
                    isHealthy = healthStatus.fullScreenIntentAllowed,
                    icon = Icons.Default.Fullscreen,
                    fixLabel = StringKey.OEM_FIX_NOW.resolve(lang),
                    buttonTag = "diag_fix_full_screen",
                    onFixClick = { OemHealthChecker.openFullScreenIntentSettings(context) }
                )
            }

            item(key = "check_bg_data") {
                DiagnosticCheckCard(
                    title = StringKey.OEM_CHECK_BACKGROUND_DATA.resolve(lang),
                    statusText = if (healthStatus.backgroundDataUnrestricted) {
                        StringKey.OEM_STATUS_UNRESTRICTED.resolve(lang)
                    } else {
                        StringKey.OEM_STATUS_ACTION_REQUIRED.resolve(lang)
                    },
                    isHealthy = healthStatus.backgroundDataUnrestricted,
                    icon = Icons.Default.DataSaverOff,
                    fixLabel = StringKey.OEM_FIX_NOW.resolve(lang),
                    buttonTag = "diag_fix_bg_data",
                    onFixClick = { OemHealthChecker.openBackgroundDataSettings(context) }
                )
            }

            item(key = "oem_autostart_tip") {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = healthStatus.manufacturerLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = BatteryOptimizationHelper.getOemAutoStartTip(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (healthStatus.hasDedicatedAutoStartScreen) {
                            FilledTonalButton(
                                onClick = { OemHealthChecker.openOemAutoStartSettings(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("diag_btn_autostart"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RocketLaunch,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = StringKey.OEM_OPEN_AUTOSTART.resolve(lang))
                            }
                        }
                    }
                }
            }

            item(key = "live_test_adhan") {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = StringKey.OEM_TEST_ADHAN_BTN.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (testAdhanCountdown > 0) {
                            Text(
                                text = "${StringKey.OEM_TEST_ADHAN_COUNTDOWN.resolve(lang)} (${testAdhanCountdown}s)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("diag_test_countdown_label")
                            )
                        } else if (testAdhanScheduledOnce) {
                            Text(
                                text = StringKey.OEM_TEST_ADHAN_SCHEDULED.resolve(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    testAdhanCountdown = 5
                                    testAdhanScheduledOnce = true
                                    val appCtx = context.applicationContext
                                    coroutineScope.launch(Dispatchers.Default) {
                                        OemHealthChecker.scheduleFiveSecondTestAdhan(appCtx)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("diag_btn_test_adhan"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = StringKey.OEM_TEST_ADHAN_BTN.resolve(lang))
                            }
                            OutlinedButton(
                                onClick = {
                                    testAdhanCountdown = 0
                                    val appCtx = context.applicationContext
                                    coroutineScope.launch(Dispatchers.Default) {
                                        OemHealthChecker.stopTestAdhanPlayback(appCtx)
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("diag_btn_stop_test_adhan"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = StringKey.ADHAN_STOP_ACTION.resolve(lang),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
