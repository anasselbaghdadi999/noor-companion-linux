package com.example.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.CitySearchResult
import com.example.data.prayer.PrayerCalculationMethods
import com.example.data.prayer.PrayerScheduleService
import com.example.data.prayer.PrayerTimesCalculator
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.platform.AutostartManager
import com.example.desktop.platform.Notifier
import com.example.desktop.platform.NourAudio
import com.example.desktop.platform.PrayerEvent
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.PageSectionTitle
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.TwoPane
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.formatClock
import com.example.desktop.ui.formatTime
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.rememberNow
import com.example.desktop.ui.tr
import com.example.state.HighLatitudeRule
import com.example.state.NoorSettingsDefaults
import com.example.state.PrayerAlertMode
import com.example.ui.theme.IslamicGoldAccent
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun PrayerScreen(state: DesktopState, now: Long) {
    val language = state.language
    val snapshot = state.snapshot
    val timeZone = PrayerScheduleService.resolveTimeZone(snapshot.userTimeZoneId)
    val calendar = remember(now / 1000) {
        Calendar.getInstance(timeZone).apply { timeInMillis = now }
    }
    val schedule = remember(snapshot, now / 60_000) {
        PrayerScheduleService.schedule(snapshot, calendar)
    }
    val next = remember(schedule, now / 1000) {
        runCatching { PrayerTimesCalculator.calculateNextPrayer(schedule.prayers, calendar) }.getOrNull()
    }
    var showManual by remember { mutableStateOf(false) }
    var notificationsRuntime by remember { mutableStateOf(Notifier.available()) }
    var daemonRunning by remember { mutableStateOf(AutostartManager.isDaemonRunning(state.paths)) }
    var autostart by remember { mutableStateOf(AutostartManager.isEnabled(state.paths)) }
    val cityResults = state.cityResults

    LaunchedEffect(state.cityQuery, language) {
        val query = state.cityQuery.trim()
        if (query.length < 2) {
            state.cityResults = PrayerScheduleService.localCities(query, language)
            state.citySearchBusy = false
        } else {
            state.citySearchBusy = true
            delay(250)
            state.cityResults = PrayerScheduleService.searchCities(query, language)
            state.citySearchBusy = false
        }
    }

    ScreenPage(
        title = state.t(DesktopScreen.PRAYER_TIMES.titleKey),
        subtitle = tr(
            language,
            "${snapshot.userCityName.ifBlank { schedule.cityName }} • ${schedule.hijriDateText} • ${schedule.source.label(language)}",
            "${snapshot.userCityName.ifBlank { schedule.cityName }} • ${schedule.hijriDateText} • ${schedule.source.label(language)}",
            "${snapshot.userCityName.ifBlank { schedule.cityName }} • ${schedule.hijriDateText} • ${schedule.source.label(language)}"
        ),
        actions = {
            OutlinedButton(onClick = { notificationsRuntime = Notifier.sendTest(state.paths, language) }) {
                Icon(Icons.Filled.NotificationsActive, null, Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "إشعار تجريبي", "Test notification", "Notification test"))
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = {
                NourAudio.playBundled(state.paths, "adhan_full.mp3", tr(language, "الأذان", "Adhan", "Adhan"))
            }) {
                Icon(Icons.Filled.VolumeUp, null, Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "تجربة الأذان", "Test adhan", "Tester l'adhan"))
            }
        }
    ) {
        TwoPane(
            expanded = true,
            leftWeight = 1.55f,
            left = {
                NextPrayerBanner(state, next, language)
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        PageSectionTitle(
                            tr(language, "مواقيت اليوم", "Today's schedule", "Horaires du jour"),
                            tr(
                                language,
                                "اضغط على الصلاة لتسجيلها ضمن وِردك اليومي",
                                "Click a prayer to mark it in today's tracker",
                                "Cliquez sur une prière pour la cocher"
                            )
                        )
                        VerticalGap(8)
                        schedule.prayers.forEach { prayer ->
                            val done = prayer.id in snapshot.completedDailyPrayers
                            val isNext = prayer.id == next?.prayer?.id
                            Row(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                        else Color.Transparent
                                    )
                                    .clickable { if (prayer.isObligatory) state.togglePrayerCompleted(prayer.id) }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(34.dp)
                                        .background(
                                            if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) {
                                        Icon(
                                            Icons.Filled.Check,
                                            null,
                                            Modifier.size(17.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Text(
                                            localizeDigits(prayer.id, language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        state.t(prayer.nameKey),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isNext) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        when {
                                            prayer.isObligatory -> tr(language, "فرض • تُحتسب في السلسلة", "Obligatory • counts to streak", "Obligatoire • compte pour la série")
                                            prayer.id == 2 -> tr(language, "شروق الشمس • ليس صلاة", "Sunrise • not a prayer", "Lever du soleil • pas une prière")
                                            else -> tr(language, "سنة • لا تُحتسب", "Sunnah • not counted", "Sunnah • non comptée")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    formatTime(prayer.hour24, prayer.minute, language),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                tr(language, "منتصف الليل وآخر الثلث", "Midnight & last third", "Minuit et dernier tiers"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            VerticalGap(6)
                            Text(
                                tr(
                                    language,
                                    "منتصف الليل: ${localizeDigits(schedule.nightMarks.midnightTime24, language)} • آخر الثلث: ${localizeDigits(schedule.nightMarks.lastThirdTime24, language)}",
                                    "Midnight: ${schedule.nightMarks.midnightTime24} • Last third: ${schedule.nightMarks.lastThirdTime24}",
                                    "Minuit : ${schedule.nightMarks.midnightTime24} • Dernier tiers : ${schedule.nightMarks.lastThirdTime24}"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.Filled.Schedule,
                            null,
                            Modifier.size(28.dp),
                            tint = IslamicGoldAccent
                        )
                    }
                }
            },
            right = {
                LocationCard(state, showManual = { showManual = true })
                VerticalGap(16)
                CalculationCard(state)
                VerticalGap(16)
                RemindersCard(
                    state = state,
                    notificationsRuntime = notificationsRuntime,
                    daemonRunning = daemonRunning,
                    autostart = autostart,
                    onDaemon = { daemonRunning = it },
                    onAutostart = { autostart = it }
                )
                VerticalGap(16)
                QiblaSummaryCard(state)
            }
        )
    }

    if (showManual) {
        ManualLocationDialog(state, onDismiss = { showManual = false })
    }
}

@Composable
private fun NextPrayerBanner(
    state: DesktopState,
    next: com.example.data.prayer.NextPrayerInfo?,
    language: com.example.localization.AppLanguage
) {
    val primary = MaterialTheme.colorScheme.primary
    val deep = androidx.compose.ui.graphics.lerp(primary, Color.Black, 0.35f)
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(primary, deep)))
            .padding(22.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, null, Modifier.size(20.dp), tint = IslamicGoldAccent)
                Spacer(Modifier.width(8.dp))
                Text(
                    tr(language, "الصلاة القادمة", "Next prayer", "Prochaine prière"),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (next != null) formatTime(next.prayer.hour24, next.prayer.minute, language) else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(10.dp))
            if (next != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            state.t(next.prayer.nameKey),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            if (next.isPostAdhanGrace) {
                                tr(language, "أُذّن منذ ${next.postAdhanMmSs}", "Adhan was ${next.postAdhanMmSs} ago", "Adhan il y a ${next.postAdhanMmSs}")
                            } else if (next.isTomorrow) {
                                tr(language, "غداً", "Tomorrow", "Demain")
                            } else {
                                tr(language, "اليوم", "Today", "Aujourd'hui")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.68f)
                        )
                    }
                    Text(
                        formatClock(
                            next.remainingHours * 3600 + next.remainingMinutes * 60 + next.remainingSeconds,
                            language
                        ),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { next.progressFraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = IslamicGoldAccent,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
            }
        }
    }
}

@Composable
private fun LocationCard(state: DesktopState, showManual: () -> Unit) {
    val language = state.language
    val snapshot = state.snapshot
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                PageSectionTitle(
                    tr(language, "الموقع", "Location", "Localisation"),
                    tr(
                        language,
                        "مدينتك الحالية: ${snapshot.userCityName.ifBlank { "الدار البيضاء" }}",
                        "Current city: ${snapshot.userCityName.ifBlank { "Casablanca" }}",
                        "Ville actuelle : ${snapshot.userCityName.ifBlank { "Casablanca" }}"
                    )
                )
            }
            VerticalGap(10)
            OutlinedTextField(
                value = state.cityQuery,
                onValueChange = { state.cityQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(tr(language, "ابحث عن أي مدينة أو دولة…", "Search any city or country…", "Rechercher une ville ou pays…")) },
                leadingIcon = { Icon(Icons.Filled.Search, null, Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            if (state.citySearchBusy) {
                LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 4.dp))
            }
            VerticalGap(8)
            val shown = state.cityResults.take(6)
            if (shown.isEmpty()) {
                Text(
                    tr(language, "لا توجد مدن مطابقة — جرّب الإحداثيات اليدوية.", "No matching cities — try manual coordinates.", "Aucune ville — essayez les coordonnées manuelles."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            shown.forEach { city ->
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            state.applyCity(city)
                            state.cityQuery = ""
                        }
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.MyLocation, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(city.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${city.subtitle} • ${"%.3f".format(city.latitude)}, ${"%.3f".format(city.longitude)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        tr(language, "اختيار", "Use", "Choisir"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            VerticalGap(8)
            OutlinedButton(onClick = showManual, modifier = Modifier.fillMaxWidth()) {
                Text(tr(language, "إدخال الإحداثيات يدوياً", "Enter coordinates manually", "Saisir les coordonnées"))
            }
            Text(
                tr(
                    language,
                    "الموقع الحالي: ${"%.4f".format(snapshot.userLatitude)}° ، ${"%.4f".format(snapshot.userLongitude)}° • المنطقة الزمنية: ${snapshot.userTimeZoneId.ifBlank { "تلقائي" }}",
                    "Current: ${"%.4f".format(snapshot.userLatitude)}°, ${"%.4f".format(snapshot.userLongitude)}° • Time zone: ${snapshot.userTimeZoneId.ifBlank { "automatic" }}",
                    "Actuel : ${"%.4f".format(snapshot.userLatitude)}°, ${"%.4f".format(snapshot.userLongitude)}° • Fuseau : ${snapshot.userTimeZoneId.ifBlank { "auto" }}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun CalculationCard(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    var methodMenu by remember { mutableStateOf(false) }
    var highLatMenu by remember { mutableStateOf(false) }
    val method = PrayerCalculationMethods.byId(snapshot.calculationMethodId)
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            PageSectionTitle(
                tr(language, "الحساب الشرعي", "Calculation", "Calcul"),
                tr(language, "الطريقة والضوابط الفقهية", "Method and juristic settings", "Méthode et réglages")
            )
            VerticalGap(10)
            Box {
                OutlinedButton(onClick = { methodMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(state.t(method.nameKey), modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                    Text("▾")
                }
                DropdownMenu(expanded = methodMenu, onDismissRequest = { methodMenu = false }) {
                    PrayerCalculationMethods.methods.forEach { spec ->
                        DropdownMenuItem(
                            text = { Text(state.t(spec.nameKey)) },
                            leadingIcon = {
                                if (spec.id == method.id) Icon(Icons.Filled.Check, null, Modifier.size(16.dp))
                            },
                            onClick = {
                                state.setCalculationMethod(spec.id)
                                methodMenu = false
                            }
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr(language, "مذهب العصر: الحنفي", "Asr: Hanafi", "Asr : Hanafite"), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        tr(language, "الجمهور يقدّم العصر ساعة تقريباً", "Hanafi gives a later Asr", "Le Hanafite décale l'Asr"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = snapshot.asrHanafi, onCheckedChange = { state.setAsrHanafi(it) })
            }
            Box {
                OutlinedButton(onClick = { highLatMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        tr(language, "خطوط العرض العالية: ${snapshot.highLatitudeRule.label(language)}", "High latitude: ${snapshot.highLatitudeRule.label(language)}", "Hautes latitudes : ${snapshot.highLatitudeRule.label(language)}"),
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Start
                    )
                    Text("▾")
                }
                DropdownMenu(expanded = highLatMenu, onDismissRequest = { highLatMenu = false }) {
                    HighLatitudeRule.entries.forEach { rule ->
                        DropdownMenuItem(
                            text = { Text(rule.label(language)) },
                            onClick = {
                                state.setHighLatitudeRule(rule)
                                highLatMenu = false
                            }
                        )
                    }
                }
            }
            VerticalGap(10)
            Text(
                tr(language, "تعديل التاريخ الهجري", "Hijri date adjustment", "Ajustement hégirien"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { state.setHijriOffset(snapshot.hijriDayOffset - 1) }) {
                    Icon(Icons.Filled.Remove, null, Modifier.size(17.dp))
                }
                Text(
                    tr(
                        language,
                        "${localizeDigits(String.format("%+d", snapshot.hijriDayOffset), language)} يوم",
                        "${String.format("%+d", snapshot.hijriDayOffset)} days",
                        "${String.format("%+d", snapshot.hijriDayOffset)} jours"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                IconButton(onClick = { state.setHijriOffset(snapshot.hijriDayOffset + 1) }) {
                    Icon(Icons.Filled.Add, null, Modifier.size(17.dp))
                }
            }
            VerticalGap(4)
            Text(
                tr(language, "دقائق التعديل اليدوي لكل صلاة", "Manual minute offsets", "Décalages manuels"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            scheduleOffsets(state)
        }
    }
}

@Composable
private fun scheduleOffsets(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    val prayerIds = listOf(1 to "الفجر", 3 to "الظهر", 4 to "العصر", 5 to "المغرب", 6 to "العشاء")
    prayerIds.forEach { (id, ar) ->
        val current = snapshot.manualPrayerOffsets[id] ?: 0
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                when (id) {
                    1 -> tr(language, "الفجر", "Fajr", "Fajr")
                    3 -> tr(language, "الظهر", "Dhuhr", "Dhuhr")
                    4 -> tr(language, "العصر", "Asr", "Asr")
                    5 -> tr(language, "المغرب", "Maghrib", "Maghrib")
                    else -> tr(language, "العشاء", "Isha", "Isha")
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                state.update {
                    val next = it.manualPrayerOffsets.toMutableMap()
                    val value = ((next[id] ?: 0) - 1).coerceIn(-30, 30)
                    if (value == 0) next.remove(id) else next[id] = value
                    it.copy(manualPrayerOffsets = next)
                }
            }) { Icon(Icons.Filled.Remove, null, Modifier.size(15.dp)) }
            Text(
                tr(
                    language,
                    "${localizeDigits(String.format("%+d", current), language)} د",
                    "${String.format("%+d", current)} min",
                    "${String.format("%+d", current)} min"
                ),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.width(64.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            IconButton(onClick = {
                state.update {
                    val next = it.manualPrayerOffsets.toMutableMap()
                    val value = ((next[id] ?: 0) + 1).coerceIn(-30, 30)
                    if (value == 0) next.remove(id) else next[id] = value
                    it.copy(manualPrayerOffsets = next)
                }
            }) { Icon(Icons.Filled.Add, null, Modifier.size(15.dp)) }
        }
    }
}

@Composable
private fun RemindersCard(
    state: DesktopState,
    notificationsRuntime: Boolean,
    daemonRunning: Boolean,
    autostart: Boolean,
    onDaemon: (Boolean) -> Unit,
    onAutostart: (Boolean) -> Unit
) {
    val language = state.language
    val snapshot = state.snapshot
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            PageSectionTitle(
                tr(language, "التنبيهات والأذان", "Alerts & adhan", "Alertes et adhan"),
                tr(language, "تعمل عبر notify-send وسطح المكتب", "Delivered through notify-send", "Via notify-send")
            )
            VerticalGap(8)
            SettingSwitch(
                title = tr(language, "تنبيهات الصلاة", "Prayer notifications", "Notifications de prière"),
                subtitle = tr(language, "أذان وإشعار في وقت كل صلاة", "Adhan and notification at prayer time", "Adhan et notification à l'heure"),
                checked = snapshot.prayerNotificationsEnabled,
                onCheckedChange = { state.togglePrayerNotifications() }
            )
            Text(
                tr(language, "وضع التنبيه", "Alert mode", "Mode d'alerte"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = snapshot.prayerAlertMode == PrayerAlertMode.FULL_ADHAN,
                    onClick = { state.setAlertMode(PrayerAlertMode.FULL_ADHAN) },
                    label = { Text(tr(language, "أذان كامل", "Full adhan", "Adhan complet")) }
                )
                FilterChip(
                    selected = snapshot.prayerAlertMode == PrayerAlertMode.SHORT_TAKBEER,
                    onClick = { state.setAlertMode(PrayerAlertMode.SHORT_TAKBEER) },
                    label = { Text(tr(language, "تكبير قصير", "Short takbeer", "Takbir court")) }
                )
                FilterChip(
                    selected = snapshot.prayerAlertMode == PrayerAlertMode.SILENT ||
                        snapshot.prayerAlertMode == PrayerAlertMode.VIBRATION_ONLY,
                    onClick = { state.setAlertMode(PrayerAlertMode.SILENT) },
                    label = { Text(tr(language, "صامت", "Silent", "Silencieux")) }
                )
            }
            if (!notificationsRuntime) {
                Text(
                    tr(language, "⚠ notify-send غير مثبت — ثبّت libnotify-bin لتفعيل الإشعارات.", "⚠ notify-send is missing — install libnotify-bin.", "⚠ notify-send absent — installez libnotify-bin."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            SettingSwitch(
                title = tr(language, "تذكير قبل الصلاة", "Pre-prayer reminder", "Rappel avant la prière"),
                subtitle = tr(language, "قبل ${snapshot.prePrayerReminderMinutes} دقيقة", "${snapshot.prePrayerReminderMinutes} minutes before", "${snapshot.prePrayerReminderMinutes} minutes avant"),
                checked = snapshot.prePrayerReminderEnabled,
                onCheckedChange = { state.togglePreReminder() }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 10, 15, 30).forEach { minutes ->
                    FilterChip(
                        selected = snapshot.prePrayerReminderMinutes == minutes,
                        onClick = { state.setPreReminderMinutes(minutes) },
                        label = { Text("$minutes") }
                    )
                }
            }
            SettingSwitch(
                title = tr(language, "تذكير الفجر", "Fajr reminder", "Rappel du Fajr"),
                subtitle = tr(language, "قبل ${snapshot.preFajrReminderMinutes} دقيقة", "${snapshot.preFajrReminderMinutes} min before", "${snapshot.preFajrReminderMinutes} min avant"),
                checked = snapshot.preFajrReminderEnabled,
                onCheckedChange = { state.togglePreFajrReminder() }
            )
            SettingSwitch(
                title = tr(language, "تذكير الجمعة", "Jumu'ah reminder", "Rappel du vendredi"),
                subtitle = tr(language, "قبل ${snapshot.jumuahEarlyMinutes} دقيقة", "${snapshot.jumuahEarlyMinutes} min before", "${snapshot.jumuahEarlyMinutes} min avant"),
                checked = snapshot.jumuahEarlyReminderEnabled,
                onCheckedChange = { state.toggleJumuahReminder() }
            )
            SettingSwitch(
                title = tr(language, "تذكير الإقامة", "Iqamah reminder", "Rappel de l'iqama"),
                subtitle = tr(language, "بعد ${snapshot.iqamahDelayMinutes} دقيقة", "${snapshot.iqamahDelayMinutes} min after", "${snapshot.iqamahDelayMinutes} min après"),
                checked = snapshot.iqamahNotificationEnabled,
                onCheckedChange = { state.toggleIqamahReminder() }
            )
            VerticalGap(10)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val started = AutostartManager.startDaemon(state.paths)
                        onDaemon(AutostartManager.isDaemonRunning(state.paths))
                        state.message = if (started) {
                            tr(language, "تم تشغيل خادم التنبيهات", "Reminder daemon started", "Démon démarré")
                        } else {
                            tr(language, "يتوفر الخادم بعد تثبيت الحزمة", "Daemon is available after installing the package", "Le démon sera disponible après installation")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (daemonRunning) tr(language, "الخادم يعمل", "Daemon running", "Démon actif")
                        else tr(language, "تشغيل الخادم", "Start daemon", "Démarrer")
                    )
                }
                OutlinedButton(
                    onClick = {
                        val enabled = if (autostart) AutostartManager.disable(state.paths)
                        else AutostartManager.enable(state.paths)
                        onAutostart(AutostartManager.isEnabled(state.paths))
                        onDaemon(AutostartManager.isDaemonRunning(state.paths))
                        state.message = if (enabled) {
                            tr(language, "سيبدأ نور مع الجلسة", "Nour will start with your session", "Nour démarrera avec la session")
                        } else {
                            tr(language, "تم تعطيل التشغيل التلقائي", "Autostart disabled", "Démarrage auto désactivé")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (autostart) tr(language, "إيقاف البدء التلقائي", "Disable autostart", "Désactiver")
                        else tr(language, "بدء تلقائي", "Autostart", "Démarrage auto")
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaSummaryCard(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    val bearing = remember(snapshot.userLatitude, snapshot.userLongitude) {
        com.example.data.qibla.QiblaMath.bearingFromNorth(snapshot.userLatitude, snapshot.userLongitude)
    }
    val distance = remember(snapshot.userLatitude, snapshot.userLongitude) {
        com.example.data.qibla.QiblaMath.distanceToMakkahKm(snapshot.userLatitude, snapshot.userLongitude)
    }
    NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(IslamicGoldAccent.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Explore, null, Modifier.size(24.dp), tint = IslamicGoldAccent)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    tr(language, "اتجاه القبلة", "Qibla direction", "Direction de la qibla"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    tr(
                        language,
                        "${localizeDigits("%.1f".format(bearing), language)}° من الشمال • ${localizeDigits("%.0f".format(distance), language)} كم",
                        "${"%.1f".format(bearing)}° from north • ${"%.0f".format(distance)} km",
                        "${"%.1f".format(bearing)}° du nord • ${"%.0f".format(distance)} km"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = { state.navigate(DesktopScreen.QIBLA) }) {
                Text(tr(language, "البوصلة", "Compass", "Boussole"))
            }
        }
    }
}

@Composable
private fun ManualLocationDialog(state: DesktopState, onDismiss: () -> Unit) {
    val language = state.language
    val snapshot = state.snapshot
    var latitude by remember { mutableStateOf("%.4f".format(snapshot.userLatitude)) }
    var longitude by remember { mutableStateOf("%.4f".format(snapshot.userLongitude)) }
    var city by remember { mutableStateOf(snapshot.userCityName) }
    var timeZone by remember { mutableStateOf(snapshot.userTimeZoneId) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "إحداثيات مخصصة", "Custom coordinates", "Coordonnées personnalisées")) },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                Text(
                    tr(language, "أدخل خط العرض وخط الطول والمنطقة الزمنية IANA (مثل Africa/Casablanca).", "Enter latitude, longitude and an IANA time zone (e.g. Africa/Casablanca).", "Saisissez latitude, longitude et fuseau IANA (ex. Africa/Casablanca)."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VerticalGap(10)
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text(tr(language, "اسم المدينة", "City name", "Nom de la ville")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                VerticalGap(8)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latitude,
                        onValueChange = { latitude = it },
                        label = { Text(tr(language, "خط العرض", "Latitude", "Latitude")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = longitude,
                        onValueChange = { longitude = it },
                        label = { Text(tr(language, "خط الطول", "Longitude", "Longitude")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                VerticalGap(8)
                OutlinedTextField(
                    value = timeZone,
                    onValueChange = { timeZone = it },
                    label = { Text(tr(language, "المنطقة الزمنية", "Time zone", "Fuseau horaire")) },
                    placeholder = { Text("Africa/Casablanca") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Language, null, Modifier.size(16.dp)) }
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val lat = latitude.trim().replace(',', '.').toDoubleOrNull()
                val lon = longitude.trim().replace(',', '.').toDoubleOrNull()
                if (lat == null || lon == null || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
                    error = tr(language, "قيم غير صحيحة. خط العرض -90..90 وخط الطول -180..180.", "Invalid values. Latitude -90..90, longitude -180..180.", "Valeurs invalides. Latitude -90..90, longitude -180..180.")
                    return@Button
                }
                val zone = timeZone.trim().ifBlank {
                    java.time.ZoneId.systemDefault().id
                }
                state.applyManualLocation(lat, lon, city.ifBlank { tr(language, "موقع مخصص", "Custom location", "Lieu personnalisé") }, zone)
                onDismiss()
            }) {
                Text(tr(language, "حفظ الموقع", "Save location", "Enregistrer"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(language, "إلغاء", "Cancel", "Annuler")) }
        }
    )
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun HighLatitudeRule.label(language: com.example.localization.AppLanguage): String = when (this) {
    HighLatitudeRule.NONE -> tr(language, "بدون", "None", "Aucune")
    HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> tr(language, "منتصف الليل", "Middle of the night", "Milieu de nuit")
    HighLatitudeRule.ONE_SEVENTH -> tr(language, "سُبع الليل", "One seventh", "Un septième")
    HighLatitudeRule.ANGLE_BASED -> tr(language, "زاوية", "Angle based", "Par angle")
}

private fun com.example.data.prayer.PrayerDataSource.label(language: com.example.localization.AppLanguage): String = when (this) {
    com.example.data.prayer.PrayerDataSource.ONLINE_VERIFIED -> tr(language, "مُتحقق", "Verified", "Vérifié")
    com.example.data.prayer.PrayerDataSource.ASTRONOMICAL_PRECISION -> tr(language, "حساب فلكي دقيق", "Astronomical precision", "Précision astronomique")
}
