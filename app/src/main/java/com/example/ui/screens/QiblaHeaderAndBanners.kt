package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.qibla.QiblaCompassReading
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorColorSpec
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun QiblaLocationStripCard(
    cityName: String,
    latitude: Double,
    longitude: Double,
    isGpsLocation: Boolean,
    isDetecting: Boolean,
    language: AppLanguage,
    onDetectGps: () -> Unit,
    onOpenCityPicker: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_location_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGpsLocation) Icons.Default.MyLocation else Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = String.format(Locale.US, "%.3f°, %.3f°", latitude, longitude),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onDetectGps,
                    enabled = !isDetecting,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("qibla_detect_gps_btn")
                ) {
                    if (isDetecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = StringKey.DETECT_MY_LOCATION.resolve(language),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onOpenCityPicker,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("qibla_choose_city_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditLocationAlt,
                        contentDescription = StringKey.CHOOSE_CITY.resolve(language)
                    )
                }
            }
        }
    }
}

@Composable
internal fun QiblaAlignmentBanner(
    compass: QiblaCompassReading,
    language: AppLanguage
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val bannerBg by animateColorAsState(
        targetValue = when {
            !compass.hasSensor -> MaterialTheme.colorScheme.secondaryContainer
            compass.isAligned -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = noorColorSpec(animationsEnabled),
        label = "qibla_status_bg"
    )
    val bannerTextColor = when {
        !compass.hasSensor -> MaterialTheme.colorScheme.onSecondaryContainer
        compass.isAligned -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_alignment_banner"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = bannerBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val delta = compass.signedTurnDeltaDeg
            val statusIcon = when {
                !compass.hasSensor -> Icons.Default.Explore
                compass.isAligned -> Icons.Default.CheckCircle
                delta > 0f -> Icons.AutoMirrored.Filled.RotateRight
                else -> Icons.AutoMirrored.Filled.RotateLeft
            }
            val statusMessage = when {
                !compass.hasSensor ->
                    "${StringKey.QIBLA_DEGREES_LABEL.resolve(language)}: ${compass.qiblaBearingDeg.roundToInt()}° ${compass.cardinalLabel}"
                compass.isAligned ->
                    StringKey.QIBLA_ALIGNED_STATUS.resolve(language)
                delta > 0f ->
                    "${StringKey.QIBLA_TURN_RIGHT.resolve(language)} ${abs(delta).roundToInt()}°"
                else ->
                    "${StringKey.QIBLA_TURN_LEFT.resolve(language)} ${abs(delta).roundToInt()}°"
            }

            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                tint = bannerTextColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = bannerTextColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun QiblaTiltWarningCard(language: AppLanguage) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_tilt_warning"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                text = StringKey.QIBLA_TILT_WARNING.resolve(language),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
internal fun QiblaFigure8CalibrationBanner(language: AppLanguage) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val phase: Float = if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "figure8_wave")
        val animatedPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "figure8_phase"
        )
        animatedPhase
    } else {
        0.7f
    }
    val secondaryAccent = MaterialTheme.colorScheme.secondary
    val primaryAccent = MaterialTheme.colorScheme.primary
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_figure8_calibration_banner"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val rx = size.width * 0.38f
                        val ry = size.height * 0.24f
                        val figurePath = Path().apply {
                            for (step in 0..48) {
                                val t = (step / 48f) * (2.0 * Math.PI)
                                val px = cx + rx * sin(t).toFloat()
                                val py = cy + ry * sin(2.0 * t).toFloat()
                                if (step == 0) moveTo(px, py) else lineTo(px, py)
                            }
                        }
                        val pathColor = primaryAccent.copy(alpha = 0.38f)
                        val pathStroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        val dotRadius = 5.dp.toPx()
                        onDrawBehind {
                            drawPath(path = figurePath, color = pathColor, style = pathStroke)
                            val dotX = cx + rx * sin(phase.toDouble()).toFloat()
                            val dotY = cy + ry * sin(2.0 * phase.toDouble()).toFloat()
                            drawCircle(
                                color = secondaryAccent,
                                radius = dotRadius,
                                center = Offset(dotX, dotY)
                            )
                        }
                    }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = StringKey.QIBLA_CALIBRATION_WAVE_TITLE.resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = StringKey.QIBLA_CALIBRATION_WAVE_DESC.resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                )
            }
        }
    }
}
