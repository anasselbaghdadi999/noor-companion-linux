package com.example.ui.screens

import android.content.Intent
import android.hardware.SensorManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit

@Composable
internal fun QiblaModeToggleAndNotices(
    isArMode: Boolean,
    showCameraUnavailableNotice: Boolean,
    showArPermissionPrompt: Boolean,
    language: AppLanguage,
    onSelectCompassMode: () -> Unit,
    onSelectArMode: () -> Unit,
    onRetryCameraPermission: () -> Unit
) {
    val context = LocalContext.current
    val animationsEnabled = LocalAnimationsEnabled.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = !isArMode,
            onClick = onSelectCompassMode,
            label = {
                Text(
                    text = StringKey.QIBLA_COMPASS_TITLE.resolve(language),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("qibla_compass_mode_chip")
        )

        FilterChip(
            selected = isArMode,
            onClick = onSelectArMode,
            label = {
                Text(
                    text = StringKey.QIBLA_AR_MODE_TOGGLE.resolve(language),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("qibla_ar_mode_toggle")
        )
    }

    AnimatedVisibility(
        visible = showCameraUnavailableNotice,
        enter = noorEnter(animationsEnabled),
        exit = noorExit(animationsEnabled)
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qibla_ar_unavailable_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = StringKey.QIBLA_AR_UNAVAILABLE.resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }

    AnimatedVisibility(
        visible = showArPermissionPrompt,
        enter = noorEnter(animationsEnabled),
        exit = noorExit(animationsEnabled)
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qibla_ar_permission_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = StringKey.QIBLA_AR_CAMERA_PERMISSION.resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onRetryCameraPermission,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qibla_ar_retry_perm_btn")
                    ) {
                        Text(text = StringKey.RETRY.resolve(language))
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qibla_ar_open_settings_btn")
                    ) {
                        Text(text = StringKey.LOCATION_OPEN_SETTINGS.resolve(language))
                    }
                }
            }
        }
    }
}

@Composable
internal fun TelemetryMiniCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun QiblaSensorNoticeCard(
    hasSensor: Boolean,
    sensorAccuracy: Int,
    language: AppLanguage
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_calibration_card"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (!hasSensor) Icons.Default.Warning else Icons.Default.Info,
                contentDescription = null,
                tint = if (!hasSensor) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                val title = when {
                    !hasSensor -> StringKey.QIBLA_NO_SENSOR_TITLE.resolve(language)
                    sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH ->
                        StringKey.QIBLA_CALIBRATION_HIGH.resolve(language)
                    else -> StringKey.QIBLA_CALIBRATION_MEDIUM.resolve(language)
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!hasSensor) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = StringKey.QIBLA_NO_SENSOR_DESC.resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
