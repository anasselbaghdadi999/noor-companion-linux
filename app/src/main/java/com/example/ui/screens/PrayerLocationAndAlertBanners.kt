package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.prayer.LocationCoordinator
import com.example.data.prayer.LocationPermissionState
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit
import java.util.Locale

@Composable
internal fun PrayerLocationTopBarCard(
    appState: AppState,
    effectiveCityName: String,
    lang: AppLanguage,
    animationsEnabled: Boolean,
    locationCoordinator: LocationCoordinator,
    onOpenCityPicker: () -> Unit,
    onOpenCalcSettings: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_location_top_bar"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (appState.isGpsLocation) Icons.Default.MyLocation else Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = effectiveCityName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "%.2f°, %.2f° • %s",
                                appState.userLatitude,
                                appState.userLongitude,
                                if (appState.isGpsLocation) {
                                    StringKey.LOCATION_GPS_ACTIVE.resolve(lang)
                                } else {
                                    StringKey.LOCATION_MANUAL_ACTIVE.resolve(lang)
                                }
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalIconButton(
                        onClick = { locationCoordinator.requestDetectLocation() },
                        enabled = !locationCoordinator.isDetecting,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_detect_my_location")
                    ) {
                        if (locationCoordinator.isDetecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = StringKey.DETECT_MY_LOCATION.resolve(lang),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    FilledTonalIconButton(
                        onClick = onOpenCityPicker,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_open_city_picker")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditLocationAlt,
                            contentDescription = StringKey.CHOOSE_CITY.resolve(lang),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onOpenCalcSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_open_calc_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = StringKey.CALCULATION_SETTINGS_TITLE.resolve(lang),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            val showDeniedBanner =
                locationCoordinator.permissionState == LocationPermissionState.RATIONALE_REQUIRED ||
                    locationCoordinator.permissionState == LocationPermissionState.DENIED_PERMANENTLY

            AnimatedVisibility(
                visible = showDeniedBanner,
                enter = noorEnter(animationsEnabled),
                exit = noorExit(animationsEnabled)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.testTag("location_denied_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (locationCoordinator.permissionState == LocationPermissionState.RATIONALE_REQUIRED) {
                                StringKey.LOCATION_RATIONALE_MSG.resolve(lang)
                            } else {
                                StringKey.LOCATION_PERMISSION_DENIED.resolve(lang)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (locationCoordinator.permissionState == LocationPermissionState.DENIED_PERMANENTLY) {
                                FilledTonalButton(
                                    onClick = { locationCoordinator.openAppSettings() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_open_location_settings")
                                ) {
                                    Text(text = StringKey.LOCATION_OPEN_SETTINGS.resolve(lang))
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = { locationCoordinator.requestDetectLocation() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_retry_location_permission")
                                ) {
                                    Text(text = StringKey.RETRY.resolve(lang))
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenCityPicker,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(text = StringKey.CHOOSE_CITY.resolve(lang))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ExactAlarmWarningBanner(
    lang: AppLanguage,
    onOpenSettings: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_times_exact_alarm_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = StringKey.PRAYER_ALERTS_EXACT_ALARM_HINT.resolve(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_prayer_times_allow_exact_alarm")
            ) {
                Text(
                    text = StringKey.PRAYER_ALERTS_EXACT_ALARM_BTN.resolve(lang),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
