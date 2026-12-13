package com.example.desktop.ui

import androidx.compose.foundation.DefaultContextMenuRepresentation
import androidx.compose.foundation.LocalContextMenuRepresentation
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.prayer.PrayerScheduleService
import com.example.data.prayer.PrayerTimesCalculator
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorLogo
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.screens.AzkarScreen
import com.example.desktop.ui.screens.AsmaScreen
import com.example.desktop.ui.screens.DashboardScreen
import com.example.desktop.ui.screens.HadithScreen
import com.example.desktop.ui.screens.KhatmahScreen
import com.example.desktop.ui.screens.PrayerScreen
import com.example.desktop.ui.screens.QuranScreen
import com.example.desktop.ui.screens.RuqyahScreen
import com.example.desktop.ui.screens.SebhaScreen
import com.example.desktop.ui.screens.SettingsScreen
import com.example.desktop.ui.theme.NoorDesktopTheme
import com.example.localization.AppLanguage
import com.example.state.AppThemeMode
import com.example.ui.theme.IslamicGoldAccent
import java.util.Calendar
import java.util.TimeZone

@Composable
fun NoorApp(state: DesktopState) {
    NoorDesktopTheme(
        themeMode = state.snapshot.themeMode,
        isRtl = state.isRtl,
        animationsEnabled = state.snapshot.animationsEnabled,
        colorTheme = state.snapshot.colorTheme
    ) {
        CompositionLocalProvider(
            LocalContextMenuRepresentation provides DefaultContextMenuRepresentation(
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                textColor = MaterialTheme.colorScheme.onSurface,
                itemHoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            )
        ) {
        val now = rememberNow()
        val snackbar = remember { SnackbarHostState() }
        LaunchedEffect(state.message) {
            val message = state.message
            if (message != null) {
                snackbar.showSnackbar(message)
                state.message = null
            }
        }

        BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            val wide = maxWidth >= 900.dp
            Column(Modifier.fillMaxSize()) {
                TopBar(state, now)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    if (wide) SideRail(state)
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        ScreenHost(state, now)
                    }
                }
                if (!wide) BottomBar(state)
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter).padding(20.dp)
            )
        }
        }
    }
}

@Composable
private fun ScreenHost(state: DesktopState, now: Long) {
    when (state.screen) {
        DesktopScreen.DASHBOARD -> DashboardScreen(state, now)
        DesktopScreen.QURAN -> QuranScreen(state)
        DesktopScreen.PRAYER_TIMES -> PrayerScreen(state, now)
        DesktopScreen.AZKAR -> AzkarScreen(state)
        DesktopScreen.HADITH -> HadithScreen(state)
        DesktopScreen.ASMA -> AsmaScreen(state)
        DesktopScreen.RUQYAH -> RuqyahScreen(state)
        DesktopScreen.SEBHA -> SebhaScreen(state)
        DesktopScreen.KHATMAH -> KhatmahScreen(state)
        DesktopScreen.SETTINGS -> SettingsScreen(state)
    }
}

@Composable
private fun TopBar(state: DesktopState, now: Long) {
    val language = state.language
    val timeZone = PrayerScheduleService.resolveTimeZone(state.snapshot.userTimeZoneId)
    val hijri = remember(language, state.snapshot.hijriDayOffset, now / 60_000) {
        PrayerScheduleService.hijriDate(language, state.snapshot.hijriDayOffset)
    }
    val next = remember(state.snapshot, now / 1_000) {
        runCatching {
            val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = now }
            val schedule = PrayerScheduleService.schedule(state.snapshot, calendar)
            PrayerTimesCalculator.calculateNextPrayer(schedule.prayers, calendar)
        }.getOrNull()
    }
    var langMenu by remember { mutableStateOf(false) }

    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        Row(
            Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoorLogo(42)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.widthIn(max = 240.dp)) {
                Text(
                    tr(language, "نور", "Nour", "Nour"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    state.t(state.screen.titleKey),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.weight(1f))

            if (next != null) {
                NoorCard(
                    accent = IslamicGoldAccent,
                    modifier = Modifier.height(58.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                state.t(next.prayer.nameKey),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatClock(
                                    next.remainingHours * 3600 + next.remainingMinutes * 60 + next.remainingSeconds,
                                    language
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Box(
                            Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                .background(IslamicGoldAccent)
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End, modifier = Modifier.widthIn(max = 210.dp)) {
                Text(
                    localizeDigits(hijri.formattedHijri(language), language),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    localizeDigits(hijri.formattedGregorian(language), language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))

            IconButton(onClick = {
                state.setTheme(nextTheme(state.snapshot.themeMode))
            }) {
                Icon(
                    themeIcon(state.snapshot.themeMode),
                    contentDescription = tr(language, "تغيير السمة", "Change theme", "Changer le thème"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { langMenu = true }) {
                    Icon(
                        Icons.Filled.Language,
                        contentDescription = tr(language, "اللغة", "Language", "Langue"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = langMenu, onDismissRequest = { langMenu = false }) {
                    AppLanguage.entries.forEach { entry ->
                        DropdownMenuItem(
                            text = { Text(entry.nativeName) },
                            leadingIcon = {
                                if (entry == language) Icon(Icons.Filled.Check, null, Modifier.size(18.dp))
                            },
                            onClick = {
                                state.setLanguage(entry)
                                langMenu = false
                            }
                        )
                    }
                }
            }
            IconButton(onClick = {
                state.navigate(DesktopScreen.QURAN)
                state.searchFocusRequest++
            }) {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = tr(language, "بحث في القرآن", "Quran search", "Recherche Coran"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { state.navigate(DesktopScreen.SETTINGS) }) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = tr(language, "الإعدادات", "Settings", "Paramètres"),
                    tint = if (state.screen == DesktopScreen.SETTINGS) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SideRail(state: DesktopState) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight().width(92.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(4.dp))
        DesktopScreen.entries.forEach { screen ->
            NavigationRailItem(
                modifier = Modifier.height(54.dp),
                selected = state.screen == screen,
                onClick = { state.navigate(screen) },
                icon = {
                    Icon(
                        if (state.screen == screen) screen.selectedIcon else screen.unselectedIcon,
                        contentDescription = state.t(screen.labelKey),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        state.t(screen.labelKey),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                alwaysShowLabel = true
            )
        }
    }
}

@Composable
private fun BottomBar(state: DesktopState) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Row(
            Modifier.fillMaxWidth().height(64.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DesktopScreen.entries.forEach { screen ->
                val selected = state.screen == screen
                TextButton(onClick = { state.navigate(screen) }) {
                    Icon(
                        if (selected) screen.selectedIcon else screen.unselectedIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        state.t(screen.labelKey),
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

private fun nextTheme(mode: AppThemeMode): AppThemeMode = when (mode) {
    AppThemeMode.SYSTEM -> AppThemeMode.LIGHT
    AppThemeMode.LIGHT -> AppThemeMode.DARK
    AppThemeMode.DARK -> AppThemeMode.SEPIA
    AppThemeMode.SEPIA -> AppThemeMode.SYSTEM
}

private fun themeIcon(mode: AppThemeMode) = when (mode) {
    AppThemeMode.SYSTEM -> Icons.Filled.Brightness4
    AppThemeMode.LIGHT -> Icons.Filled.LightMode
    AppThemeMode.DARK -> Icons.Filled.DarkMode
    AppThemeMode.SEPIA -> Icons.Filled.Brightness7
}
