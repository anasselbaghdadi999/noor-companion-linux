package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.CoreUtils
import com.example.data.prayer.CityPreset
import com.example.data.prayer.OfflineCitiesData
import com.example.data.prayer.rememberLocationCoordinator
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.notifications.OemHealthChecker
import com.example.notifications.OemHealthStatus
import com.example.state.AppState
import com.example.ui.theme.OneUiSpatialEasing
import com.example.ui.theme.noorColorSpec
import com.example.ui.theme.noorDpSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val lang = appState.language

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    var showCitySheet by remember { mutableStateOf(false) }
    var citySearchQuery by remember { mutableStateOf("") }
    var healthStatus by remember {
        mutableStateOf(
            OemHealthStatus(
                postNotificationsGranted = true,
                exactAlarmsAllowed = true,
                batteryOptimizationExempted = true,
                fullScreenIntentAllowed = true,
                backgroundDataUnrestricted = true,
                oemType = OemHealthChecker.detectOemType(),
                manufacturerLabel = Build.MANUFACTURER.orEmpty().trim().ifBlank { "Android" }
            )
        )
    }

    val locationCoordinator = rememberLocationCoordinator(
        appState = appState,
        onNoSignalFallback = { showCitySheet = true }
    )

    val refreshHealthStatus = {
        scope.launch {
            healthStatus = withContext(Dispatchers.Default) {
                OemHealthChecker.inspect(appContext)
            }
        }
    }

    LaunchedEffect(appContext) {
        healthStatus = withContext(Dispatchers.Default) {
            OemHealthChecker.inspect(appContext)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshHealthStatus()
    }

    DisposableEffect(lifecycleOwner, appContext) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshHealthStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            if (appState.animationsEnabled) {
                pagerState.animateScrollToPage(
                    page = (pagerState.currentPage - 1).coerceAtLeast(0),
                    animationSpec = tween(420, easing = OneUiSpatialEasing)
                )
            } else {
                pagerState.scrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
            }
        }
    }

    fun finishOnboarding(markAnimationsPrompted: Boolean) {
        if (markAnimationsPrompted) {
            appState.setAnimationsPromptShown(true)
        }
        appState.setOnboardingCompleted(true)
        appState.navigateTo(AppScreen.DASHBOARD)
    }

    val filteredCities = remember(citySearchQuery, lang) {
        if (citySearchQuery.isBlank()) {
            OfflineCitiesData.cities
        } else {
            OfflineCitiesData.cities.filter { city ->
                CoreUtils.matchesNormalizedArabic(city.arabicName, citySearchQuery) ||
                    city.englishName.contains(citySearchQuery, ignoreCase = true) ||
                    city.frenchName.contains(citySearchQuery, ignoreCase = true) ||
                    city.countryEnglish.contains(citySearchQuery, ignoreCase = true) ||
                    CoreUtils.matchesNormalizedArabic(city.countryArabic, citySearchQuery)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / 4",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(4) { idx ->
                        val active = idx == pagerState.currentPage
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 24.dp else 8.dp,
                            animationSpec = noorDpSpec(appState.animationsEnabled, durationMs = 280),
                            label = "onboarding_dot_width_$idx"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            animationSpec = noorColorSpec(appState.animationsEnabled, durationMs = 240),
                            label = "onboarding_dot_color_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                TextButton(
                    onClick = { finishOnboarding(markAnimationsPrompted = pagerState.currentPage == 3) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_skip_btn")
                ) {
                    Text(text = StringKey.ONBOARDING_SKIP.resolve(lang))
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageOffset = if (appState.animationsEnabled) {
                    ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        .let { abs(it).coerceIn(0f, 1f) }
                } else {
                    0f
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f - (pageOffset * 0.04f)
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - (pageOffset * 0.35f)
                        }
                ) {
                    when (page) {
                        0 -> OnboardingWelcomeLanguageStep(appState = appState)
                        1 -> OnboardingLocationStep(
                            appState = appState,
                            isDetecting = locationCoordinator.isDetecting,
                            onDetectGps = { locationCoordinator.requestDetectLocation() },
                            onOpenCityPicker = { showCitySheet = true }
                        )
                        2 -> OnboardingShieldStep(
                            appState = appState,
                            notifGranted = healthStatus.postNotificationsGranted,
                            exactAlarmGranted = healthStatus.exactAlarmsAllowed,
                            batteryExempted = healthStatus.batteryOptimizationExempted,
                            hasOemAutoStart = healthStatus.hasDedicatedAutoStartScreen,
                            onRequestNotif = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !healthStatus.postNotificationsGranted
                                ) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    OemHealthChecker.openNotificationSettings(context)
                                }
                            },
                            onRequestExactAlarm = { OemHealthChecker.openExactAlarmSettings(context) },
                            onRequestBattery = { OemHealthChecker.openBatteryOptimizationSettings(context) },
                            onRequestAutoStart = { OemHealthChecker.openOemAutoStartSettings(context) }
                        )
                        else -> OnboardingAnimationsStep(appState = appState)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage > 0) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                if (appState.animationsEnabled) {
                                    pagerState.animateScrollToPage(
                                        page = pagerState.currentPage - 1,
                                        animationSpec = tween(420, easing = OneUiSpatialEasing)
                                    )
                                } else {
                                    pagerState.scrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_prev_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }

                if (pagerState.currentPage < 3) {
                    Button(
                        onClick = {
                            scope.launch {
                                if (appState.animationsEnabled) {
                                    pagerState.animateScrollToPage(
                                        page = pagerState.currentPage + 1,
                                        animationSpec = tween(420, easing = OneUiSpatialEasing)
                                    )
                                } else {
                                    pagerState.scrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_next_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = StringKey.ONBOARDING_NEXT.resolve(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                } else {
                    Button(
                        onClick = { finishOnboarding(markAnimationsPrompted = true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_finish_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = StringKey.ONBOARDING_FINISH.resolve(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = StringKey.SELECT_CITY_TITLE.resolve(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = citySearchQuery,
                    onValueChange = { citySearchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_city_search_input"),
                    placeholder = { Text(StringKey.SEARCH_CITY_HINT.resolve(lang)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredCities, key = { it.id }) { city: CityPreset ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    appState.setUserLocation(
                                        latitude = city.latitude,
                                        longitude = city.longitude,
                                        cityName = city.displayName(lang),
                                        isGps = false,
                                        recommendedMethodId = city.recommendedMethodId
                                    )
                                    appState.setUserTimeZoneId(OfflineCitiesData.timeZoneIdFor(city.id))
                                    showCitySheet = false
                                },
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
                                Text(
                                    text = city.displayName(lang),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Default.LocationCity,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
