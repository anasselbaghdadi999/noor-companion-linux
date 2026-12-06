package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahPlan
import com.example.data.quran.KhatmahStatus
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranRepository
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.notifications.PrayerNotificationScheduler
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorColorSpec
import com.example.ui.theme.noorDirectionalContentTransform
import com.example.ui.theme.noorFloatSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

internal enum class KhatmahSectionTab {
    TODAY, PLAN
}

@Composable
fun KhatmahScreen(appState: AppState) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val language = appState.language
    val animationsEnabled = LocalAnimationsEnabled.current

    var plan by remember { mutableStateOf(appState.khatmahPlan) }
    var selectedTab by remember { mutableStateOf(KhatmahSectionTab.TODAY) }
    var selectedPresetDays by remember(plan.targetDays) { mutableStateOf(plan.targetDays) }
    var customDaysInput by remember { mutableStateOf("") }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(PrayerNotificationScheduler.hasNotificationPermission(context))
    }

    LaunchedEffect(appState.khatmahPlan) {
        plan = appState.khatmahPlan
    }

    LaunchedEffect(appContext) {
        plan = withContext(Dispatchers.IO) {
            KhatmahManager.loadPlan(appContext)
        }
    }

    DisposableEffect(lifecycleOwner, appContext) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = PrayerNotificationScheduler.hasNotificationPermission(appContext)
                coroutineScope.launch {
                    plan = withContext(Dispatchers.IO) {
                        KhatmahManager.loadPlan(appContext)
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun updatePlan(updated: KhatmahPlan) {
        plan = updated
        coroutineScope.launch(Dispatchers.IO) {
            KhatmahManager.savePlan(appContext, updated)
            if (updated.reminderEnabled && updated.status == KhatmahStatus.ACTIVE) {
                KhatmahManager.scheduleDailyReminder(appContext, updated)
            } else {
                KhatmahManager.cancelDailyReminder(appContext)
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || PrayerNotificationScheduler.hasNotificationPermission(appContext)
        if (hasNotifPermission) {
            updatePlan(plan.copy(reminderEnabled = true))
        }
    }

    val currentSurahNum = KhatmahManager.surahNumberForPage(plan.safeCurrentPage)
    val currentSurah = QuranRepository.curatedSurahs.getOrNull(currentSurahNum - 1)
    val currentJuz = MushafPageMapper.juzForPage(plan.safeCurrentPage)
    val progressPct = (plan.progressFraction * 100f).roundToInt().coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = plan.progressFraction,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "khatmah_progress"
    )
    val dailyPages = plan.dailyRequiredPages()
    val endPageToday = plan.targetEndPageToday()
    val daysRemaining = plan.remainingDays()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("khatmah_header_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdded,
                            contentDescription = StringKey.TITLE_KHATMAH.resolve(language),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = StringKey.TITLE_KHATMAH.resolve(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = StringKey.SUBTITLE_KHATMAH.resolve(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "$progressPct%",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple(KhatmahSectionTab.TODAY, StringKey.KHATMAH_TAB_TODAY, Icons.AutoMirrored.Filled.MenuBook to "tab_khatmah_today"),
                        Triple(KhatmahSectionTab.PLAN, StringKey.KHATMAH_TAB_PLAN, Icons.Filled.Tune to "tab_khatmah_plan")
                    ).forEach { (tab, labelKey, iconAndTag) ->
                        val isSelected = selectedTab == tab
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                            animationSpec = noorColorSpec(animationsEnabled),
                            label = "khatmah_tab_bg_${iconAndTag.second}"
                        )
                        val pillFg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = noorColorSpec(animationsEnabled),
                            label = "khatmah_tab_fg_${iconAndTag.second}"
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = pillBg,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = tab }
                                .minimumInteractiveComponentSize()
                                .testTag(iconAndTag.second)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = iconAndTag.first,
                                    contentDescription = null,
                                    tint = pillFg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = labelKey.resolve(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    noorDirectionalContentTransform(
                        enabled = animationsEnabled,
                        isForward = targetState.ordinal >= initialState.ordinal,
                        slideDistanceRatio = 0.14f
                    )
                },
                label = "khatmah_tab_content"
            ) { tab ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (tab == KhatmahSectionTab.TODAY) {
                        if (plan.status == KhatmahStatus.COMPLETED) {
                            KhatmahCompletedCard(
                                language = language,
                                onStartAgain = {
                                    coroutineScope.launch {
                                        val restarted = withContext(Dispatchers.IO) {
                                            KhatmahManager.startNewPlan(
                                                context = appContext,
                                                targetDays = selectedPresetDays,
                                                reminderEnabled = plan.reminderEnabled,
                                                reminderHour = plan.reminderHour,
                                                reminderMinute = plan.reminderMinute
                                            )
                                        }
                                        updatePlan(restarted)
                                    }
                                }
                            )
                        }
                        KhatmahProgressCard(
                            plan = plan,
                            language = language,
                            animatedProgress = animatedProgress,
                            progressPct = progressPct,
                            dailyPages = dailyPages,
                            endPageToday = endPageToday,
                            daysRemaining = daysRemaining,
                            currentJuz = currentJuz,
                            currentSurah = currentSurah,
                            onMarkTodayDone = {
                                coroutineScope.launch {
                                    val nextPlan = withContext(Dispatchers.IO) {
                                        val updated = KhatmahManager.markTodayPortionComplete(appContext, plan)
                                        if (updated.status == KhatmahStatus.COMPLETED) {
                                            KhatmahManager.cancelDailyReminder(appContext)
                                        }
                                        updated
                                    }
                                    plan = nextPlan
                                }
                            },
                            onOpenQuran = {
                                appState.requestOpenSurah(currentSurahNum)
                                appState.navigateTo(AppScreen.QURAN)
                            }
                        )
                    } else {
                        KhatmahPlanSetupCard(
                            language = language,
                            selectedPresetDays = selectedPresetDays,
                            customDaysInput = customDaysInput,
                            onSelectPresetDays = { days ->
                                selectedPresetDays = days
                                customDaysInput = ""
                            },
                            onCustomDaysChanged = { raw ->
                                val filtered = raw.filter { it.isDigit() }.take(3)
                                customDaysInput = filtered
                                filtered.toIntOrNull()?.takeIf { it in 1..365 }?.let {
                                    selectedPresetDays = it
                                }
                            },
                            onApplyPlan = {
                                val target = (customDaysInput.toIntOrNull() ?: selectedPresetDays).coerceIn(1, 365)
                                selectedPresetDays = target
                                coroutineScope.launch {
                                    val started = withContext(Dispatchers.IO) {
                                        KhatmahManager.startNewPlan(
                                            context = appContext,
                                            targetDays = target,
                                            startPage = 1,
                                            reminderEnabled = plan.reminderEnabled,
                                            reminderHour = plan.reminderHour,
                                            reminderMinute = plan.reminderMinute
                                        )
                                    }
                                    updatePlan(started)
                                    selectedTab = KhatmahSectionTab.TODAY
                                }
                            }
                        )

                        KhatmahReminderCard(
                            appState = appState,
                            plan = plan,
                            language = language,
                            onToggleReminder = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !PrayerNotificationScheduler.hasNotificationPermission(appContext)
                                ) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    updatePlan(plan.copy(reminderEnabled = enable))
                                }
                            },
                            onOpenTimePicker = { showTimePickerDialog = true },
                            onAdjustHour = { delta ->
                                val nextHour = (plan.reminderHour + delta + 24) % 24
                                updatePlan(plan.copy(reminderHour = nextHour))
                            },
                            onResetPlan = {
                                coroutineScope.launch {
                                    val reset = withContext(Dispatchers.IO) {
                                        KhatmahManager.startNewPlan(
                                            context = appContext,
                                            targetDays = plan.targetDays,
                                            startPage = 1,
                                            reminderEnabled = false
                                        )
                                    }
                                    updatePlan(reset)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showTimePickerDialog) {
        KhatmahReminderTimeDialog(
            plan = plan,
            language = language,
            onConfirm = { hour, minute ->
                updatePlan(plan.copy(reminderHour = hour, reminderMinute = minute))
                showTimePickerDialog = false
            },
            onDismiss = { showTimePickerDialog = false }
        )
    }
}
