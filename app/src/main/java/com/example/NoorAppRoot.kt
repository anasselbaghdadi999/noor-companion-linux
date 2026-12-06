package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahStatus
import com.example.data.quran.rememberQuranAudioPlayer
import com.example.navigation.AppScreen
import com.example.navigation.NoorBottomNavigation
import com.example.navigation.NoorNavigationRail
import com.example.notifications.DailySunnahReminderManager
import com.example.notifications.FridayReminderNotifier
import com.example.notifications.FridayReminderScheduler
import com.example.notifications.PrayerAlertNotifier
import com.example.notifications.PrayerNotificationScheduler
import com.example.notifications.PrayerWorkScheduler
import com.example.state.AppState
import com.example.ui.components.DashboardSebhaFab
import com.example.ui.components.MiniQuranPlayerBar
import com.example.ui.components.NoorTopBar
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.KhatmahScreen
import com.example.ui.screens.NawawiHadithScreen
import com.example.ui.screens.OemDiagnosticsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaFinderScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RuqyahScreen
import com.example.ui.screens.SebhaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NoorCompanionTheme
import com.example.ui.theme.noorChromeBottomEnter
import com.example.ui.theme.noorChromeBottomExit
import com.example.ui.theme.noorChromeTopEnter
import com.example.ui.theme.noorChromeTopExit
import com.example.ui.theme.noorFabEnter
import com.example.ui.theme.noorFabExit
import com.example.ui.theme.noorPopEnter
import com.example.ui.theme.noorPopExit
import com.example.ui.theme.noorPushEnter
import com.example.ui.theme.noorPushExit
import com.example.ui.theme.noorTabEnter
import com.example.ui.theme.noorTabExit
import com.example.widgets.WidgetRefreshCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun NoorAppRoot(
    appState: AppState,
    pendingIntent: Intent? = null,
    onIntentConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    var savedRoute by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(appState) {
        val restoredRoute = savedRoute
        if (restoredRoute != null && pendingIntent == null && appState.onboardingCompleted) {
            val restoredScreen = AppScreen.fromRoute(restoredRoute)
            if (restoredScreen != AppScreen.ONBOARDING && appState.currentScreen != restoredScreen) {
                appState.navigateTo(restoredScreen)
            }
        }
    }

    val startDestination = remember(appState) {
        if (appState.onboardingCompleted) AppScreen.DASHBOARD.route else AppScreen.ONBOARDING.route
    }

    var previousNavRoute by remember { mutableStateOf<String?>(null) }
    var pendingProgrammaticRoute by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(appState.onboardingCompleted) {
        if (appState.onboardingCompleted && appState.currentScreen == AppScreen.ONBOARDING) {
            appState.navigateTo(AppScreen.DASHBOARD)
        }
    }

    LaunchedEffect(navBackStackEntry) {
        val route = navBackStackEntry?.destination?.route ?: return@LaunchedEffect
        savedRoute = route
        if (route == pendingProgrammaticRoute) {
            pendingProgrammaticRoute = null
            previousNavRoute = route
            return@LaunchedEffect
        }
        val prev = previousNavRoute
        previousNavRoute = route
        if (prev != null && prev != route && pendingProgrammaticRoute == null) {
            val screen = AppScreen.fromRoute(route)
            if (appState.currentScreen != screen) {
                appState.navigateTo(screen)
            }
        }
    }

    LaunchedEffect(appState.currentScreen) {
        val target = appState.currentScreen
        savedRoute = target.route
        val currentRoute = navController.currentDestination?.route
        if (currentRoute != target.route) {
            pendingProgrammaticRoute = target.route
            navController.navigate(target.route) {
                if (currentRoute == AppScreen.ONBOARDING.route && target != AppScreen.ONBOARDING) {
                    popUpTo(AppScreen.ONBOARDING.route) { inclusive = true }
                } else if (target.showInBottomBar) {
                    popUpTo(AppScreen.DASHBOARD.route) { saveState = true }
                    restoreState = true
                }
                launchSingleTop = true
            }
        }
    }

    var hasNotificationPermission by remember { mutableStateOf(true) }
    var canExactAlarm by remember { mutableStateOf(true) }
    var permissionRequestedOnce by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(appContext) {
        val (notifOk, exactOk) = withContext(Dispatchers.Default) {
            FridayReminderScheduler.hasPermission(appContext) to
                PrayerNotificationScheduler.canScheduleExactAlarms(appContext)
        }
        hasNotificationPermission = notifOk
        canExactAlarm = exactOk
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || FridayReminderScheduler.hasPermission(appContext)
    }

    val resumeScope = rememberCoroutineScope()

    DisposableEffect(lifecycleOwner, appContext) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                appState.checkAndResetDailyAzkarIfNewDay()
                appState.checkAndRefreshDailyPrayersIfNewDay()
                resumeScope.launch(Dispatchers.Default) {
                    val notifOk = FridayReminderScheduler.hasPermission(appContext)
                    val exactOk = PrayerNotificationScheduler.canScheduleExactAlarms(appContext)
                    withContext(Dispatchers.Main) {
                        hasNotificationPermission = notifOk
                        canExactAlarm = exactOk
                    }
                    PrayerNotificationScheduler.checkAndTriggerDuePrayersInForeground(appContext)
                }
                WidgetRefreshCoordinator.requestRefresh(appContext, "on_resume")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(pendingIntent) {
        if (pendingIntent != null) {
            applyNavigationIntent(pendingIntent, appState)
            onIntentConsumed()
        }
    }

    LaunchedEffect(
        appState.onboardingCompleted,
        appState.fridayRemindersEnabled,
        appState.prayerNotificationsEnabled,
        hasNotificationPermission
    ) {
        withContext(Dispatchers.Default) {
            FridayReminderNotifier.ensureChannel(appContext)
            PrayerAlertNotifier.ensureChannel(appContext)
        }
        if (appState.onboardingCompleted &&
            (appState.fridayRemindersEnabled || appState.prayerNotificationsEnabled) &&
            !hasNotificationPermission &&
            !permissionRequestedOnce &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            permissionRequestedOnce = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(appState.fridayRemindersEnabled, hasNotificationPermission, canExactAlarm) {
        if (!appState.fridayRemindersEnabled) {
            withContext(Dispatchers.Default) {
                FridayReminderScheduler.cancelFridayReminders(appContext)
            }
            return@LaunchedEffect
        }

        withContext(Dispatchers.Default) {
            FridayReminderScheduler.scheduleFridayReminders(appContext)
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            PrayerWorkScheduler.schedulePeriodicWatchdog(appContext)
        }
    }

    LaunchedEffect(
        appState.prayerNotificationsEnabled,
        appState.enabledPrayerIds,
        appState.prePrayerReminderEnabled,
        appState.prePrayerReminderMinutes,
        appState.preFajrReminderEnabled,
        appState.preFajrReminderMinutes,
        appState.jumuahEarlyReminderEnabled,
        appState.jumuahEarlyMinutes,
        appState.iqamahNotificationEnabled,
        appState.iqamahDelayMinutes,
        appState.prayerAlertMode,
        appState.hijriDayOffset,
        appState.userLatitude,
        appState.userLongitude,
        appState.userCityName,
        appState.calculationMethodId,
        appState.asrHanafi,
        appState.userTimeZoneId,
        appState.highLatitudeRule,
        appState.manualPrayerOffsets,
        appState.language,
        hasNotificationPermission,
        canExactAlarm
    ) {
        withContext(Dispatchers.Default) {
            PrayerAlertNotifier.ensurePrePrayerChannel(appContext)
        }
        val shouldSchedulePrayers = appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty()
        WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
            context = appContext,
            reschedulePrayers = shouldSchedulePrayers,
            reason = "prayer_config_changed"
        )
    }

    LaunchedEffect(
        appState.azkarRemindersEnabled,
        appState.sleepAzkarReminderEnabled,
        appState.fastingRemindersEnabled,
        appState.userLatitude,
        appState.userLongitude,
        appState.userTimeZoneId,
        appState.calculationMethodId,
        appState.hijriDayOffset,
        hasNotificationPermission,
        canExactAlarm
    ) {
        withContext(Dispatchers.Default) {
            DailySunnahReminderManager.rescheduleAll(appContext)
        }
    }

    LaunchedEffect(canExactAlarm, hasNotificationPermission) {
        withContext(Dispatchers.Default) {
            KhatmahManager.ensureChannel(appContext)
            val plan = KhatmahManager.loadPlan(appContext)
            if (plan.reminderEnabled && plan.status == KhatmahStatus.ACTIVE) {
                KhatmahManager.scheduleDailyReminder(appContext, plan)
            }
        }
    }

    val layoutDirection = if (appState.language.isRtl) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    val isOnboardingActive = appState.currentScreen == AppScreen.ONBOARDING
    val isImmersiveQuranReader = appState.currentScreen == AppScreen.QURAN && appState.isQuranReaderActive
    val sharedAudioPlayer = rememberQuranAudioPlayer(initialReciter = appState.selectedReciter)
    LaunchedEffect(appState.selectedReciter) {
        sharedAudioPlayer.setReciter(appState.selectedReciter)
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        NoorCompanionTheme(
            themeMode = appState.themeMode,
            animationsEnabled = appState.animationsEnabled
        ) {
            val animEnabled = appState.animationsEnabled
            val bottomBarTabOrder = remember {
                AppScreen.entries
                    .filter { it.showInBottomBar }
                    .withIndex()
                    .associate { (idx, screen) -> screen to idx }
            }
            val showAppChrome = !isOnboardingActive && !isImmersiveQuranReader

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visible = showAppChrome && useNavigationRail,
                        enter = noorChromeTopEnter(animEnabled),
                        exit = noorChromeTopExit(animEnabled)
                    ) {
                        NoorNavigationRail(appState = appState)
                    }

                    Scaffold(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        topBar = {
                            AnimatedVisibility(
                                visible = showAppChrome,
                                enter = noorChromeTopEnter(animEnabled),
                                exit = noorChromeTopExit(animEnabled)
                            ) {
                                NoorTopBar(
                                    appState = appState,
                                    onBackClick = {
                                        if (!navController.popBackStack()) {
                                            appState.navigateTo(AppScreen.DASHBOARD)
                                        }
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            AnimatedVisibility(
                                visible = showAppChrome,
                                enter = noorChromeBottomEnter(animEnabled),
                                exit = noorChromeBottomExit(animEnabled)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    MiniQuranPlayerBar(
                                        audioPlayer = sharedAudioPlayer,
                                        language = appState.language,
                                        onOpenReader = { surahNum, ayahNum ->
                                            appState.requestOpenSurah(surahNum, ayahNum)
                                            appState.navigateTo(AppScreen.QURAN)
                                        }
                                    )
                                    if (!useNavigationRail) {
                                        NoorBottomNavigation(appState = appState)
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            AnimatedVisibility(
                                visible = appState.currentScreen == AppScreen.DASHBOARD,
                                enter = noorFabEnter(animEnabled),
                                exit = noorFabExit(animEnabled)
                            ) {
                                DashboardSebhaFab(appState = appState)
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            enterTransition = {
                                val initial = AppScreen.fromRoute(initialState.destination.route)
                                val target = AppScreen.fromRoute(targetState.destination.route)
                                when {
                                    initial == target -> EnterTransition.None
                                    initial.showInBottomBar && target.showInBottomBar -> {
                                        val isForward = (bottomBarTabOrder[target] ?: 0) >= (bottomBarTabOrder[initial] ?: 0)
                                        noorTabEnter(animEnabled, isForward)
                                    }
                                    !initial.showInBottomBar && target.showInBottomBar -> {
                                        noorPopEnter(animEnabled)
                                    }
                                    else -> noorPushEnter(animEnabled)
                                }
                            },
                            exitTransition = {
                                val initial = AppScreen.fromRoute(initialState.destination.route)
                                val target = AppScreen.fromRoute(targetState.destination.route)
                                when {
                                    initial == target -> ExitTransition.None
                                    initial.showInBottomBar && target.showInBottomBar -> {
                                        val isForward = (bottomBarTabOrder[target] ?: 0) >= (bottomBarTabOrder[initial] ?: 0)
                                        noorTabExit(animEnabled, isForward)
                                    }
                                    !initial.showInBottomBar && target.showInBottomBar -> {
                                        noorPopExit(animEnabled)
                                    }
                                    else -> noorPushExit(animEnabled)
                                }
                            },
                            popEnterTransition = {
                                val initial = AppScreen.fromRoute(initialState.destination.route)
                                val target = AppScreen.fromRoute(targetState.destination.route)
                                if (initial.showInBottomBar && target.showInBottomBar) {
                                    val isForward = (bottomBarTabOrder[target] ?: 0) >= (bottomBarTabOrder[initial] ?: 0)
                                    noorTabEnter(animEnabled, isForward)
                                } else {
                                    noorPopEnter(animEnabled)
                                }
                            },
                            popExitTransition = {
                                val initial = AppScreen.fromRoute(initialState.destination.route)
                                val target = AppScreen.fromRoute(targetState.destination.route)
                                if (initial.showInBottomBar && target.showInBottomBar) {
                                    val isForward = (bottomBarTabOrder[target] ?: 0) >= (bottomBarTabOrder[initial] ?: 0)
                                    noorTabExit(animEnabled, isForward)
                                } else {
                                    noorPopExit(animEnabled)
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding)
                        ) {
                            composable(AppScreen.ONBOARDING.route) { OnboardingScreen(appState = appState) }
                            composable(AppScreen.DASHBOARD.route) { DashboardScreen(appState = appState) }
                            composable(AppScreen.QURAN.route) {
                                QuranScreen(appState = appState, sharedAudioPlayer = sharedAudioPlayer)
                            }
                            composable(AppScreen.AZKAR.route) { AzkarScreen(appState = appState) }
                            composable(AppScreen.SEBHA.route) { SebhaScreen(appState = appState) }
                            composable(AppScreen.PRAYER_TIMES.route) { PrayerTimesScreen(appState = appState) }
                            composable(AppScreen.QIBLA.route) { QiblaFinderScreen(appState = appState) }
                            composable(AppScreen.SETTINGS.route) { SettingsScreen(appState = appState) }
                            composable(AppScreen.KHATMAH.route) { KhatmahScreen(appState = appState) }
                            composable(AppScreen.NAWAWI_HADITH.route) { NawawiHadithScreen(appState = appState) }
                            composable(AppScreen.RUQYAH.route) {
                                RuqyahScreen(appState = appState, sharedAudioPlayer = sharedAudioPlayer)
                            }
                            composable(AppScreen.ASMA_UL_HUSNA.route) { AsmaUlHusnaScreen(appState = appState) }
                            composable(AppScreen.OEM_DIAGNOSTICS.route) { OemDiagnosticsScreen(appState = appState) }
                        }
                    }
                }

                if (appState.onboardingCompleted && !appState.animationsPromptShown) {
                    AnimationsPreferenceDialog(appState = appState)
                }
            }
        }
    }
}
