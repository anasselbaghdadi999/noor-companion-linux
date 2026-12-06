package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.core.CoreUtils
import com.example.data.prayer.rememberLocationCoordinator
import com.example.data.quran.QuranReciter
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.notifications.BatteryOptimizationDialog
import com.example.notifications.BatteryOptimizationHelper
import com.example.notifications.FridayReminderScheduler
import com.example.notifications.PrayerNotificationScheduler
import com.example.state.AppState
import com.example.state.AppThemeMode
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorPressFeedback
import com.example.ui.theme.noorPushPopTransform
import com.example.widgets.WidgetRefreshCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SettingsCategory {
    GENERAL,
    APPEARANCE,
    PRAYER,
    QURAN,
    CALENDAR_ABOUT
}

private sealed interface SettingsDestination {
    val depth: Int

    data object Hub : SettingsDestination {
        override val depth: Int = 0
    }

    data class Category(val category: SettingsCategory) : SettingsDestination {
        override val depth: Int = 1
    }

    data class ReciterDownloads(val reciter: QuranReciter) : SettingsDestination {
        override val depth: Int = 2
    }
}

@Composable
fun SettingsScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val animationsEnabled = LocalAnimationsEnabled.current

    var activeCategory by rememberSaveable { mutableStateOf<SettingsCategory?>(null) }
    var activeReciterIdForDownloads by rememberSaveable { mutableStateOf<String?>(null) }
    val activeReciterForDownloads = remember(activeReciterIdForDownloads) {
        activeReciterIdForDownloads?.let { id -> QuranReciter.entries.firstOrNull { it.id == id } }
    }
    var showCityPicker by remember { mutableStateOf(false) }
    var showBatteryOptDialog by remember { mutableStateOf(false) }

    val locationCoordinator = rememberLocationCoordinator(
        appState = appState,
        onNoSignalFallback = { showCityPicker = true }
    )

    var hasNotificationPermission by remember { mutableStateOf(true) }
    var isBatteryExempted by remember { mutableStateOf(true) }
    var canExactAlarm by remember { mutableStateOf(true) }

    LaunchedEffect(appContext) {
        val (notifOk, batteryOk, exactOk) = withContext(Dispatchers.Default) {
            Triple(
                FridayReminderScheduler.hasPermission(appContext),
                BatteryOptimizationHelper.isIgnoringBatteryOptimizations(appContext),
                PrayerNotificationScheduler.canScheduleExactAlarms(appContext)
            )
        }
        hasNotificationPermission = notifOk
        isBatteryExempted = batteryOk
        canExactAlarm = exactOk
    }

    DisposableEffect(lifecycleOwner, appContext) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                coroutineScope.launch(Dispatchers.Default) {
                    val notifOk = FridayReminderScheduler.hasPermission(appContext)
                    val batteryOk = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(appContext)
                    val exactOk = PrayerNotificationScheduler.canScheduleExactAlarms(appContext)
                    withContext(Dispatchers.Main) {
                        hasNotificationPermission = notifOk
                        isBatteryExempted = batteryOk
                        canExactAlarm = exactOk
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || FridayReminderScheduler.hasPermission(appContext)
        if (hasNotificationPermission && appState.fridayRemindersEnabled) {
            coroutineScope.launch(Dispatchers.Default) {
                FridayReminderScheduler.scheduleFridayReminders(appContext)
            }
        }
    }

    val selectedCategory = activeCategory
    val activeDestination: SettingsDestination = when {
        activeReciterForDownloads != null -> SettingsDestination.ReciterDownloads(activeReciterForDownloads)
        selectedCategory != null -> SettingsDestination.Category(selectedCategory)
        else -> SettingsDestination.Hub
    }

    DisposableEffect(activeDestination, lang) {
        when (activeDestination) {
            SettingsDestination.Hub -> appState.clearTopBarOverride()
            is SettingsDestination.Category -> {
                val categoryTitle = when (activeDestination.category) {
                    SettingsCategory.GENERAL -> StringKey.SETTINGS_CAT_GENERAL.resolve(lang)
                    SettingsCategory.APPEARANCE -> StringKey.SETTINGS_CAT_APPEARANCE.resolve(lang)
                    SettingsCategory.PRAYER -> StringKey.SETTINGS_CAT_PRAYER.resolve(lang)
                    SettingsCategory.QURAN -> StringKey.SETTINGS_CAT_QURAN.resolve(lang)
                    SettingsCategory.CALENDAR_ABOUT -> StringKey.SETTINGS_CAT_CALENDAR_ABOUT.resolve(lang)
                }
                appState.setTopBarOverride(
                    title = categoryTitle,
                    backContentDescription = StringKey.SETTINGS_BACK_TO_CATEGORIES.resolve(lang),
                    onBack = { activeCategory = null }
                )
            }
            is SettingsDestination.ReciterDownloads -> {
                appState.setTopBarOverride(
                    title = activeDestination.reciter.nameKey.resolve(lang),
                    backContentDescription = StringKey.SETTINGS_CAT_QURAN.resolve(lang),
                    onBack = { activeReciterIdForDownloads = null }
                )
            }
        }
        onDispose { appState.clearTopBarOverride() }
    }

    BackHandler(enabled = activeReciterForDownloads != null || activeCategory != null) {
        if (activeReciterForDownloads != null) {
            activeReciterIdForDownloads = null
        } else {
            activeCategory = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = activeDestination,
            transitionSpec = {
                noorPushPopTransform(
                    isForward = targetState.depth >= initialState.depth,
                    enabled = animationsEnabled
                )
            },
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            label = "settings_category_nav"
        ) { destination ->
            when (destination) {
                is SettingsDestination.ReciterDownloads -> {
                    ReciterDownloadsScreen(
                        reciter = destination.reciter,
                        language = lang,
                        onBack = { activeReciterIdForDownloads = null },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                SettingsDestination.Hub -> {
                    val scrollState = rememberScrollState()
                    SettingsCategoryHub(
                        appState = appState,
                        onSelectCategory = { activeCategory = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(16.dp)
                    )
                }

                is SettingsDestination.Category -> {
                    val category = destination.category
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (category) {
                            SettingsCategory.GENERAL -> GeneralSettingsPage(
                                appState = appState,
                                onRequestAutoLocation = { locationCoordinator.requestDetectLocation() },
                                onOpenCityPicker = { showCityPicker = true }
                            )
                            SettingsCategory.APPEARANCE -> AppearanceSettingsPage(appState = appState)
                            SettingsCategory.PRAYER -> PrayerAndAlertsSettingsPage(
                                appState = appState,
                                hasNotificationPermission = hasNotificationPermission,
                                isBatteryExempted = isBatteryExempted,
                                canExactAlarm = canExactAlarm,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onOpenBatteryDialog = { showBatteryOptDialog = true }
                            )
                            SettingsCategory.QURAN -> QuranSettingsPage(
                                appState = appState,
                                onOpenReciterDownloads = { reciter ->
                                    activeReciterIdForDownloads = reciter.id
                                }
                            )
                            SettingsCategory.CALENDAR_ABOUT -> CalendarAndAboutSettingsPage(appState = appState)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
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
                    chosen.latitude,
                    chosen.longitude,
                    fullLabel,
                    isGps = false,
                    recommendedMethodId = chosen.recommendedMethodId
                )
                appState.setUserTimeZoneId(chosen.timeZoneId)
                WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
                    context = context,
                    reschedulePrayers = appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
                    reason = "settings_city_selected"
                )
            },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showBatteryOptDialog) {
        BatteryOptimizationDialog(
            language = lang,
            manufacturerTip = BatteryOptimizationHelper.getOemAutoStartTip(lang),
            onDismiss = { showBatteryOptDialog = false },
            onConfirmOpenSettings = {
                showBatteryOptDialog = false
                BatteryOptimizationHelper.openBatteryOptimizationSettings(context)
            }
        )
    }
}

@Composable
private fun SettingsCategoryHub(
    appState: AppState,
    onSelectCategory: (SettingsCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val citySummary = appState.userCityName.ifBlank { StringKey.DEFAULT_CITY_CASABLANCA.resolve(lang) }
    val themeSummary = when (appState.themeMode) {
        AppThemeMode.SYSTEM -> StringKey.THEME_SYSTEM.resolve(lang)
        AppThemeMode.LIGHT -> StringKey.THEME_LIGHT.resolve(lang)
        AppThemeMode.DARK -> StringKey.THEME_DARK.resolve(lang)
    }
    val animSummary = if (appState.animationsEnabled) {
        StringKey.SETTINGS_ANIMATIONS_ON_BADGE.resolve(lang)
    } else {
        StringKey.SETTINGS_ANIMATIONS_OFF_BADGE.resolve(lang)
    }
    val prayerSummary = if (appState.prayerNotificationsEnabled) {
        StringKey.SETTINGS_CAT_PRAYER_DESC.resolve(lang)
    } else {
        StringKey.ALERT_MODE_SILENT.resolve(lang)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsCategoryTile(
            title = StringKey.SETTINGS_CAT_GENERAL.resolve(lang),
            subtitle = "${appState.language.nativeName} • $citySummary",
            icon = Icons.Default.Language,
            badgeTint = MaterialTheme.colorScheme.primary,
            badgeBg = MaterialTheme.colorScheme.primaryContainer,
            testTag = "settings_cat_general",
            onClick = { onSelectCategory(SettingsCategory.GENERAL) }
        )

        SettingsCategoryTile(
            title = StringKey.SETTINGS_CAT_APPEARANCE.resolve(lang),
            subtitle = "$themeSummary • $animSummary",
            icon = Icons.Default.Palette,
            badgeTint = MaterialTheme.colorScheme.secondary,
            badgeBg = MaterialTheme.colorScheme.secondaryContainer,
            testTag = "settings_cat_appearance",
            onClick = { onSelectCategory(SettingsCategory.APPEARANCE) }
        )

        SettingsCategoryTile(
            title = StringKey.SETTINGS_CAT_PRAYER.resolve(lang),
            subtitle = prayerSummary,
            icon = Icons.Default.NotificationsActive,
            badgeTint = MaterialTheme.colorScheme.primary,
            badgeBg = MaterialTheme.colorScheme.primaryContainer,
            testTag = "settings_cat_prayer",
            onClick = { onSelectCategory(SettingsCategory.PRAYER) }
        )

        SettingsCategoryTile(
            title = StringKey.SETTINGS_CAT_QURAN.resolve(lang),
            subtitle = appState.selectedReciter.nameKey.resolve(lang),
            icon = Icons.Default.RecordVoiceOver,
            badgeTint = MaterialTheme.colorScheme.tertiary,
            badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
            testTag = "settings_cat_quran",
            onClick = { onSelectCategory(SettingsCategory.QURAN) }
        )

        val hijriSign = if (appState.hijriDayOffset > 0) "+${appState.hijriDayOffset}" else "${appState.hijriDayOffset}"
        SettingsCategoryTile(
            title = StringKey.SETTINGS_CAT_CALENDAR_ABOUT.resolve(lang),
            subtitle = "${StringKey.SETTINGS_HIJRI_TITLE.resolve(lang)}: $hijriSign • v${BuildConfig.VERSION_NAME}",
            icon = Icons.Default.CalendarMonth,
            badgeTint = MaterialTheme.colorScheme.secondary,
            badgeBg = MaterialTheme.colorScheme.secondaryContainer,
            testTag = "settings_cat_calendar_about",
            onClick = { onSelectCategory(SettingsCategory.CALENDAR_ABOUT) }
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsCategoryTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeTint: Color,
    badgeBg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .noorPressFeedback(animationsEnabled, pressedScale = 0.975f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
