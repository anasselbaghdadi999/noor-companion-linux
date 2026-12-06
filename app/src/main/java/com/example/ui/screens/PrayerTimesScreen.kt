package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.CoreUtils
import com.example.data.prayer.PrayerCalculationMethods
import com.example.data.prayer.PrayerStatus
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.prayer.PrayerTimesRepository
import com.example.data.prayer.rememberLocationCoordinator
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.notifications.PrayerNotificationScheduler
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.widgets.WidgetRefreshCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar

@Composable
fun PrayerTimesScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val animationsEnabled = LocalAnimationsEnabled.current
    var boundaryTick by remember { mutableIntStateOf(0) }
    var resumeCheckTick by remember { mutableIntStateOf(0) }

    var canExactAlarm by remember { mutableStateOf(true) }

    LaunchedEffect(resumeCheckTick, context) {
        val appCtx = context.applicationContext
        canExactAlarm = withContext(Dispatchers.Default) {
            PrayerNotificationScheduler.canScheduleExactAlarms(appCtx)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeCheckTick++
                boundaryTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val effectiveCityName = appState.userCityName.ifBlank {
        StringKey.DEFAULT_CITY_CASABLANCA.resolve(lang)
    }

    var dailySchedule by remember(
        appState.userLatitude,
        appState.userLongitude,
        effectiveCityName,
        appState.calculationMethodId,
        appState.asrHanafi,
        appState.hijriDayOffset,
        appState.userTimeZoneId,
        appState.highLatitudeRule,
        appState.manualPrayerOffsets,
        lang
    ) {
        mutableStateOf(
            PrayerTimesRepository.getInstantAstronomicalSchedule(
                latitude = appState.userLatitude,
                longitude = appState.userLongitude,
                cityName = effectiveCityName,
                methodId = appState.calculationMethodId,
                asrHanafi = appState.asrHanafi,
                language = lang,
                hijriDayOffset = appState.hijriDayOffset,
                timeZoneId = appState.userTimeZoneId,
                highLatitudeRule = appState.highLatitudeRule,
                manualOffsets = appState.manualPrayerOffsets
            )
        )
    }

    var showCityPicker by remember { mutableStateOf(false) }
    var showCalcSettings by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    val locationCoordinator = rememberLocationCoordinator(
        appState = appState,
        onNoSignalFallback = { showCityPicker = true }
    )

    LaunchedEffect(Unit) {
        locationCoordinator.autoDetectIfPermitted()
    }

    LaunchedEffect(
        appState.userLatitude,
        appState.userLongitude,
        effectiveCityName,
        appState.calculationMethodId,
        appState.asrHanafi,
        appState.hijriDayOffset,
        appState.userTimeZoneId,
        appState.highLatitudeRule,
        appState.manualPrayerOffsets,
        lang,
        refreshTrigger
    ) {
        dailySchedule = PrayerTimesRepository.fetchVerifiedSchedule(
            context = context,
            latitude = appState.userLatitude,
            longitude = appState.userLongitude,
            cityName = effectiveCityName,
            methodId = appState.calculationMethodId,
            asrHanafi = appState.asrHanafi,
            language = lang,
            forceRefresh = refreshTrigger > 0,
            hijriDayOffset = appState.hijriDayOffset,
            timeZoneId = appState.userTimeZoneId,
            highLatitudeRule = appState.highLatitudeRule,
            manualOffsets = appState.manualPrayerOffsets
        )
        if (appState.prayerNotificationsEnabled) {
            WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
                context = context,
                reschedulePrayers = appState.enabledPrayerIds.isNotEmpty(),
                reason = "verified_schedule_sync"
            )
        }
    }

    val resolvedTimeZone = remember(appState.userTimeZoneId) {
        PrayerTimesRepository.resolveTimeZone(appState.userTimeZoneId)
    }

    LaunchedEffect(dailySchedule, resolvedTimeZone) {
        while (true) {
            val now = Calendar.getInstance(resolvedTimeZone)
            val info = PrayerTimesCalculator.calculateNextPrayer(dailySchedule.prayers, now)
            val waitSeconds = if (info.isPostAdhanGrace) {
                (PrayerTimesCalculator.POST_ADHAN_GRACE_SECONDS - info.postAdhanElapsedSeconds).coerceAtLeast(1L)
            } else {
                (info.remainingHours * 3600L + info.remainingMinutes * 60L + info.remainingSeconds).coerceAtLeast(1L)
            }
            val remainingMs = (waitSeconds * 1000L + 350L).coerceIn(1_000L, 1_800_350L)
            delay(remainingMs)
            boundaryTick++
        }
    }

    val boundaryCalendar = remember(dailySchedule, boundaryTick, resolvedTimeZone) {
        Calendar.getInstance(resolvedTimeZone)
    }
    val nextPrayerForList = remember(dailySchedule, boundaryCalendar) {
        PrayerTimesCalculator.calculateNextPrayer(dailySchedule.prayers, boundaryCalendar)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("prayer_times_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(6.dp)) }

            item {
                PrayerLocationTopBarCard(
                    appState = appState,
                    effectiveCityName = effectiveCityName,
                    lang = lang,
                    animationsEnabled = animationsEnabled,
                    locationCoordinator = locationCoordinator,
                    onOpenCityPicker = { showCityPicker = true },
                    onOpenCalcSettings = { showCalcSettings = true }
                )
            }

            item {
                LivePrayerHeroCard(
                    dailySchedule = dailySchedule,
                    timeZoneId = appState.userTimeZoneId,
                    language = lang,
                    onRefresh = { refreshTrigger++ }
                )
            }

            if (appState.prayerNotificationsEnabled && !canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                item {
                    ExactAlarmWarningBanner(
                        lang = lang,
                        onOpenSettings = { PrayerNotificationScheduler.openExactAlarmSettings(context) }
                    )
                }
            }

            item {
                QiblaAndNightMarksCard(
                    schedule = dailySchedule,
                    language = lang,
                    onOpenFullQibla = { appState.navigateTo(AppScreen.QIBLA) }
                )
            }

            item(key = "section_header", contentType = "header") {
                val activeMethod = remember(appState.calculationMethodId) {
                    PrayerCalculationMethods.byId(appState.calculationMethodId)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${StringKey.TITLE_PRAYER_TIMES.resolve(lang)} • $effectiveCityName",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeMethod.nameKey.resolve(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            items(
                items = dailySchedule.prayers,
                key = { it.id },
                contentType = { "prayer_row" }
            ) { prayer ->
                val status = PrayerTimesCalculator.getPrayerStatus(
                    prayer = prayer,
                    nextPrayer = nextPrayerForList.prayer,
                    isTomorrowNext = nextPrayerForList.isTomorrow,
                    calendar = boundaryCalendar,
                    isPostAdhanGrace = nextPrayerForList.isPostAdhanGrace
                )
                val isNext = status == PrayerStatus.NEXT || status == PrayerStatus.RECENT_ADHAN
                val notifEnabled = if (prayer.isObligatory) {
                    appState.isPrayerNotificationEnabled(prayer.id)
                } else {
                    null
                }

                PrayerScheduleRow(
                    prayer = prayer,
                    status = status,
                    isNext = isNext,
                    language = lang,
                    modifier = Modifier.testTag("prayer_row_${prayer.id}"),
                    isNotificationEnabled = notifEnabled,
                    onToggleNotification = if (prayer.isObligatory) {
                        {
                            if (!appState.prayerNotificationsEnabled) {
                                appState.setPrayerNotificationsEnabled(true)
                                appState.togglePrayerNotification(prayer.id, true)
                            } else {
                                val currentlyEnabled = prayer.id in appState.enabledPrayerIds
                                appState.togglePrayerNotification(prayer.id, !currentlyEnabled)
                            }
                            WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
                                context = context,
                                reschedulePrayers = appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
                                reason = "prayer_row_toggle"
                            )
                        }
                    } else {
                        null
                    }
                )
            }

            item(key = "daily_prayer_tracker_card", contentType = "prayer_tracker") {
                DailyPrayerTrackerCard(
                    obligatoryPrayers = dailySchedule.prayers.filter { it.isObligatory },
                    completedIds = appState.completedDailyPrayers,
                    streakDays = appState.prayerStreakDays,
                    language = lang,
                    onTogglePrayer = { prayerId -> appState.toggleDailyPrayerCompleted(prayerId) }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showCityPicker) {
        CityPickerBottomSheet(
            language = lang,
            isDetectingGps = locationCoordinator.isDetecting,
            onRequestGps = { locationCoordinator.requestDetectLocation() },
            onCitySelected = { chosen ->
                val fullLabel = CoreUtils.joinLocalized(lang, listOf(chosen.name, chosen.subtitle))
                appState.setUserLocation(
                    latitude = chosen.latitude,
                    longitude = chosen.longitude,
                    cityName = fullLabel,
                    isGps = false,
                    recommendedMethodId = chosen.recommendedMethodId
                )
                appState.setUserTimeZoneId(chosen.timeZoneId)
            },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showCalcSettings) {
        CalculationSettingsBottomSheet(
            appState = appState,
            language = lang,
            onDismiss = { showCalcSettings = false }
        )
    }
}
