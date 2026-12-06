package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerDataSource
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.prayer.PrayerTimesRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorFloatSpec
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
internal fun LivePrayerHeroCard(
    dailySchedule: DailyPrayerSchedule,
    timeZoneId: String,
    language: AppLanguage,
    onRefresh: () -> Unit
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val resolvedTz = remember(timeZoneId) {
        PrayerTimesRepository.resolveTimeZone(timeZoneId)
    }
    var calendar by remember(resolvedTz) { mutableStateOf(Calendar.getInstance(resolvedTz)) }
    LaunchedEffect(resolvedTz) {
        calendar = Calendar.getInstance(resolvedTz)
        while (true) {
            delay(1000L)
            calendar = Calendar.getInstance(resolvedTz)
        }
    }

    val nextPrayerInfo = remember(dailySchedule, calendar) {
        PrayerTimesCalculator.calculateNextPrayer(dailySchedule.prayers, calendar)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = nextPrayerInfo.progressFraction,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "prayer_window_progress"
    )
    val currentClockStr = remember(calendar) {
        String.format(
            Locale.US,
            "%02d:%02d:%02d",
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            calendar.get(Calendar.SECOND)
        )
    }
    val dayOfYearKey = calendar.get(Calendar.DAY_OF_YEAR)
    val yearKey = calendar.get(Calendar.YEAR)
    val gregorianDateStr = remember(dayOfYearKey, yearKey, resolvedTz, language) {
        val locale = when (language) {
            AppLanguage.ARABIC -> Locale.forLanguageTag("ar")
            AppLanguage.FRENCH -> Locale.FRENCH
            AppLanguage.ENGLISH -> Locale.ENGLISH
        }
        SimpleDateFormat("EEE, d MMM yyyy", locale).apply {
            timeZone = resolvedTz
        }.format(calendar.time)
    }

    val errorColor = MaterialTheme.colorScheme.error
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val heroGradient = remember(nextPrayerInfo.isPostAdhanGrace, errorColor, primaryColor, tertiaryColor) {
        if (nextPrayerInfo.isPostAdhanGrace) {
            Brush.linearGradient(
                colors = listOf(errorColor, errorColor.copy(alpha = 0.82f))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(primaryColor, tertiaryColor)
            )
        }
    }
    val heroContentColor = if (nextPrayerInfo.isPostAdhanGrace) {
        MaterialTheme.colorScheme.onError
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_next_hero_card"),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dailySchedule.hijriDateText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = heroContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = gregorianDateStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = heroContentColor.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = heroContentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = currentClockStr,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            color = heroContentColor,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("exact_local_clock_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val ringTrack = heroContentColor.copy(alpha = 0.24f)
                val ringActive = heroContentColor

                Box(
                    modifier = Modifier.size(188.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val ringStroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                onDrawBehind {
                                    drawArc(
                                        color = ringTrack,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = ringStroke
                                    )
                                    drawArc(
                                        color = ringActive,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = ringStroke
                                    )
                                }
                            }
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = when {
                                nextPrayerInfo.isPostAdhanGrace -> StringKey.STATUS_RECENT_ADHAN.resolve(language)
                                nextPrayerInfo.isTomorrow ->
                                    "${StringKey.STATUS_NEXT.resolve(language)} (${StringKey.TOMORROW_PREFIX.resolve(language)})"
                                else -> StringKey.STATUS_NEXT.resolve(language)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = heroContentColor.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = nextPrayerInfo.prayer.nameKey.resolve(language),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = heroContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("next_prayer_name")
                        )

                        Text(
                            text = nextPrayerInfo.prayer.time24WithSeconds,
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = heroContentColor.copy(alpha = 0.9f),
                            maxLines = 1
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (nextPrayerInfo.isPostAdhanGrace) {
                                nextPrayerInfo.postAdhanMmSs
                            } else {
                                nextPrayerInfo.formattedCountdown
                            },
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.2.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = heroContentColor,
                            maxLines = 1,
                            modifier = Modifier.testTag("live_countdown_timer")
                        )

                        Text(
                            text = if (nextPrayerInfo.isPostAdhanGrace) {
                                PrayerTimesCalculator.formatPostAdhanElapsedLabel(
                                    language = language,
                                    elapsedSeconds = nextPrayerInfo.postAdhanElapsedSeconds
                                )
                            } else {
                                "${nextPrayerInfo.remainingHours}${StringKey.HOURS.resolve(language).take(1)} " +
                                    "${nextPrayerInfo.remainingMinutes}${StringKey.MINUTES.resolve(language).take(1)} " +
                                    "${nextPrayerInfo.remainingSeconds}${StringKey.SECONDS.resolve(language).take(1)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (nextPrayerInfo.isPostAdhanGrace) FontWeight.Bold else FontWeight.Normal,
                            color = heroContentColor.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = heroContentColor.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (dailySchedule.source == PrayerDataSource.ONLINE_VERIFIED) {
                                    Icons.Default.CloudDone
                                } else {
                                    Icons.Default.Timer
                                },
                                contentDescription = null,
                                tint = heroContentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (dailySchedule.source == PrayerDataSource.ONLINE_VERIFIED) {
                                    StringKey.SOURCE_ONLINE_VERIFIED.resolve(language)
                                } else {
                                    StringKey.SOURCE_ASTRONOMICAL_OFFLINE.resolve(language)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = heroContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_refresh_prayer_times")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = StringKey.REFRESH_TIMES.resolve(language),
                                tint = heroContentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
