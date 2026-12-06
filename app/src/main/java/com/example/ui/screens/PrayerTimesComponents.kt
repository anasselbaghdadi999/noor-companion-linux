package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerItem
import com.example.data.prayer.PrayerStatus
import com.example.data.qibla.QiblaMath
import com.example.data.qibla.rememberQiblaCompassState
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorColorSpec
import com.example.ui.theme.noorFloatSpec
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val CARDINAL_TICK_DEGREES = intArrayOf(0, 90, 180, 270)

@Composable
fun QiblaAndNightMarksCard(
    schedule: DailyPrayerSchedule,
    language: AppLanguage,
    onOpenFullQibla: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val compass by rememberQiblaCompassState(
        latitude = schedule.latitude,
        longitude = schedule.longitude
    )
    val hasCompassSensor = compass.hasSensor

    val targetAngle = if (hasCompassSensor) {
        QiblaMath.normalizeDegrees(compass.qiblaBearingDeg.toFloat() - compass.trueHeadingDeg)
    } else {
        compass.qiblaBearingDeg.toFloat()
    }
    var continuousAngle by remember { mutableFloatStateOf(targetAngle) }
    LaunchedEffect(targetAngle) {
        continuousAngle += QiblaMath.shortestSignedAngleDelta(continuousAngle, targetAngle)
    }
    val animatedNeedleAngle by animateFloatAsState(
        targetValue = continuousAngle,
        animationSpec = noorFloatSpec(animationsEnabled, dampingRatio = 0.85f, stiffness = 220f),
        label = "qibla_needle_angle"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qibla_morocco_card"),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenFullQibla)
                    .minimumInteractiveComponentSize()
                    .testTag("btn_open_full_qibla"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = StringKey.QIBLA_COMPASS_TITLE.resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f°", schedule.qiblaBearingDegrees)} • ${schedule.distanceToMeccaKm.roundToInt()} ${StringKey.KM_UNIT.resolve(language)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${
                            if (hasCompassSensor) StringKey.COMPASS_LIVE_SENSOR.resolve(language)
                            else StringKey.COMPASS_STATIC_BEARING.resolve(language)
                        } • ${StringKey.OPEN_QIBLA_FINDER.resolve(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(72.dp)
                            .drawWithCache {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val strokePx = 2.dp.toPx()
                                val radius = size.minDimension / 2f - 5.dp.toPx()
                                val ringStroke = Stroke(width = strokePx)
                                val ticks = CARDINAL_TICK_DEGREES.map { deg ->
                                    val rad = Math.toRadians(deg.toDouble() - 90.0)
                                    val c = cos(rad).toFloat()
                                    val s = sin(rad).toFloat()
                                    Triple(
                                        Offset(center.x + (radius - 5.dp.toPx()) * c, center.y + (radius - 5.dp.toPx()) * s),
                                        Offset(center.x + radius * c, center.y + radius * s),
                                        deg == 0
                                    )
                                }
                                val arrowPath = Path().apply {
                                    moveTo(center.x, center.y - radius + 6.dp.toPx())
                                    lineTo(center.x - 5.dp.toPx(), center.y + 4.dp.toPx())
                                    lineTo(center.x, center.y - 2.dp.toPx())
                                    lineTo(center.x + 5.dp.toPx(), center.y + 4.dp.toPx())
                                    close()
                                }
                                val tipCenter = Offset(center.x, center.y - radius + 4.dp.toPx())
                                val tipRadius = 3.5.dp.toPx()

                                onDrawBehind {
                                    drawCircle(
                                        color = surfaceVariantColor,
                                        radius = radius,
                                        center = center,
                                        style = ringStroke
                                    )
                                    for ((start, end, isNorth) in ticks) {
                                        drawLine(
                                            color = if (isNorth) secondaryColor else surfaceVariantColor,
                                            start = start,
                                            end = end,
                                            strokeWidth = strokePx,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    rotate(degrees = animatedNeedleAngle, pivot = center) {
                                        drawPath(path = arrowPath, color = primaryColor)
                                        drawCircle(
                                            color = secondaryColor,
                                            radius = tipRadius,
                                            center = tipCenter
                                        )
                                    }
                                }
                            }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NightMarkPill(
                    label = StringKey.MIDNIGHT_SUNNAH.resolve(language),
                    time24 = schedule.nightMarks.midnightTime24,
                    icon = Icons.Default.DarkMode,
                    modifier = Modifier.weight(1f)
                )
                NightMarkPill(
                    label = StringKey.LAST_THIRD_NIGHT.resolve(language),
                    time24 = schedule.nightMarks.lastThirdTime24,
                    icon = Icons.Default.NightsStay,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NightMarkPill(
    label: String,
    time24: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = time24,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun PrayerScheduleRow(
    prayer: PrayerItem,
    status: PrayerStatus,
    isNext: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    isNotificationEnabled: Boolean? = null,
    onToggleNotification: (() -> Unit)? = null
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val isRecentAdhan = status == PrayerStatus.RECENT_ADHAN
    val containerColor by animateColorAsState(
        targetValue = when {
            isRecentAdhan -> MaterialTheme.colorScheme.errorContainer
            isNext -> MaterialTheme.colorScheme.primaryContainer
            status == PrayerStatus.PASSED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = noorColorSpec(animationsEnabled),
        label = "prayer_row_bg"
    )
    val accentColor = when {
        isRecentAdhan -> MaterialTheme.colorScheme.error
        isNext -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val onAccentColor = when {
        isRecentAdhan -> MaterialTheme.colorScheme.onError
        isNext -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val rowTextColor = when {
        isRecentAdhan -> MaterialTheme.colorScheme.onErrorContainer
        isNext -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val rowAccentTextColor = when {
        isRecentAdhan -> MaterialTheme.colorScheme.error
        isNext -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isNext) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = prayer.icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = onAccentColor
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prayer.nameKey.resolve(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isNext || isRecentAdhan) FontWeight.Bold else FontWeight.SemiBold,
                        color = rowTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val statusText = when (status) {
                        PrayerStatus.PASSED -> StringKey.STATUS_PASSED.resolve(language)
                        PrayerStatus.RECENT_ADHAN -> StringKey.STATUS_RECENT_ADHAN.resolve(language)
                        PrayerStatus.NEXT -> StringKey.STATUS_NEXT.resolve(language)
                        PrayerStatus.UPCOMING -> StringKey.STATUS_UPCOMING.resolve(language)
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isNext || isRecentAdhan) FontWeight.Bold else FontWeight.Normal,
                        color = rowAccentTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = prayer.time24WithSeconds,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isNext || isRecentAdhan) rowAccentTextColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = prayer.time12,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (prayer.isObligatory && isNotificationEnabled != null && onToggleNotification != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    val prayerLabel = prayer.nameKey.resolve(language)
                    IconButton(
                        onClick = onToggleNotification,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_toggle_prayer_notif_${prayer.id}")
                    ) {
                        Icon(
                            imageVector = if (isNotificationEnabled) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.NotificationsOff
                            },
                            contentDescription = if (isNotificationEnabled) {
                                "${StringKey.PRAYER_ALERTS_DISABLE_FOR.resolve(language)} $prayerLabel"
                            } else {
                                "${StringKey.PRAYER_ALERTS_ENABLE_FOR.resolve(language)} $prayerLabel"
                            },
                            tint = if (isNotificationEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
