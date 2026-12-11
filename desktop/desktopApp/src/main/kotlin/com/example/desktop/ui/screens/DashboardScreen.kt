package com.example.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.NawawiHadithData
import com.example.core.NourLog
import com.example.data.prayer.PrayerScheduleService
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.quran.QuranRepository
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.TwoPane
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.formatClock
import com.example.desktop.ui.formatTime
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.rememberNow
import com.example.desktop.ui.theme.QuranFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.RecentAdhanRed
import java.time.LocalDate
import java.util.Calendar

@Composable
fun DashboardScreen(state: DesktopState, now: Long) {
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
    val hijri = remember(language, snapshot.hijriDayOffset, now / 60_000) {
        PrayerScheduleService.hijriDate(language, snapshot.hijriDayOffset)
    }
    val dayOfYear = LocalDate.now().dayOfYear
    val dailyAyah = remember(dayOfYear) {
        val pool = QuranRepository.inspiringAyahsPool
        val base = pool[dayOfYear % pool.size]
        val loaded = runCatching {
            QuranRepository.loadSurahAyahs(base.surahNumber).firstOrNull { it.ayahNumber == base.ayahNumber }
        }.onFailure { NourLog.warn("Dashboard.dailyAyah(${base.surahNumber}:${base.ayahNumber})", it) }
            .getOrNull()
        loaded ?: base
    }
    val dailyHadith = remember(dayOfYear) {
        val all = NawawiHadithData.allHadiths
        all[dayOfYear % all.size]
    }
    val completed = snapshot.completedDailyPrayers
    val nextId = next?.prayer?.id

    ScreenPage(
        title = tr(language, "السلام عليكم", "Peace be upon you", "Que la paix soit sur vous"),
        subtitle = tr(
            language,
            "لوحة نور اليومية • ${localizeDigits(hijri.formattedHijri(language), language)}",
            "Your daily Nour dashboard • ${localizeDigits(hijri.formattedHijri(language), language)}",
            "Votre tableau de bord Nour • ${localizeDigits(hijri.formattedHijri(language), language)}"
        )
    ) {
        BoxWithConstraints {
            val wide = maxWidth >= 1000.dp
            TwoPane(
                expanded = wide,
                leftWeight = 1.8f,
                left = {
                    NextPrayerHero(state, next, schedule, language)
                    VerticalGap(18)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TrackerCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.CheckCircle,
                            title = tr(language, "صلوات اليوم", "Today's prayers", "Prières du jour"),
                            value = "${localizeDigits(completed.size, language)} / ${localizeDigits(5, language)}",
                            progress = completed.size / 5f,
                            accent = MaterialTheme.colorScheme.primary
                        )
                        TrackerCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.Star,
                            title = tr(language, "سلسلة الصلوات", "Prayer streak", "Série de prières"),
                            value = tr(
                                language,
                                "${localizeDigits(snapshot.prayerStreakDays, language)} يوم",
                                "${localizeDigits(snapshot.prayerStreakDays, language)} days",
                                "${localizeDigits(snapshot.prayerStreakDays, language)} jours"
                            ),
                            progress = (snapshot.prayerStreakDays / 30f).coerceIn(0f, 1f),
                            accent = IslamicGoldAccent
                        )
                        TrackerCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.MenuBook,
                            title = tr(language, "الختمة", "Khatmah", "Khatmah"),
                            value = "${localizeDigits(snapshot.khatmahPlan.safeCurrentPage, language)} / ${localizeDigits(604, language)}",
                            progress = snapshot.khatmahPlan.progressFraction,
                            accent = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    VerticalGap(18)
                    DailyVerseCard(state, dailyAyah)
                    VerticalGap(18)
                    DailyHadithCard(state, dailyHadith)
                },
                right = {
                    PrayerTimesCard(state, schedule, nextId, completed, language)
                    VerticalGap(18)
                    ContinueReadingCard(state)
                    VerticalGap(18)
                    QuickAccessCard(state)
                }
            )
        }
    }
}

@Composable
private fun NextPrayerHero(
    state: DesktopState,
    next: com.example.data.prayer.NextPrayerInfo?,
    schedule: com.example.data.prayer.DailyPrayerSchedule,
    language: AppLanguage
) {
    val primary = MaterialTheme.colorScheme.primary
    val deep = androidx.compose.ui.graphics.lerp(primary, Color.Black, 0.32f)
    val recentAdhan = next?.isPostAdhanGrace == true
    val accent = if (recentAdhan) RecentAdhanRed else IslamicGoldAccent
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(primary, deep)))
                .padding(26.dp)
        ) {
            Text(
                "﷽",
                fontFamily = QuranFontFamily,
                fontSize = 120.sp,
                color = Color.White.copy(alpha = 0.06f),
                modifier = Modifier.align(Alignment.CenterEnd)
            )
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (recentAdhan) {
                                tr(language, "أُذّن قبل قليل", "Adhan called", "Adhan récent")
                            } else {
                                tr(language, "الصلاة القادمة", "Next prayer", "Prochaine prière")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (recentAdhan) FontWeight.Bold else FontWeight.Normal,
                            color = if (recentAdhan) RecentAdhanRed else Color.White.copy(alpha = 0.72f)
                        )
                        Text(
                            state.t(next?.prayer?.nameKey ?: schedule.prayers.first().nameKey),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    if (next != null) {
                        Text(
                            formatTime(next.prayer.hour24, next.prayer.minute, language),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Spacer(Modifier.height(26.dp))
                if (next != null) {
                    Text(
                        if (next.isPostAdhanGrace) {
                            PrayerTimesCalculator.formatPostAdhanElapsedLabel(
                                language,
                                next.postAdhanElapsedSeconds
                            )
                        } else {
                            tr(language, "متبقي", "Remaining", "Restant")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (recentAdhan) FontWeight.Bold else FontWeight.Normal,
                        color = if (recentAdhan) RecentAdhanRed else Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        if (next.isPostAdhanGrace) {
                            localizeDigits(next.postAdhanMmSs, language)
                        } else {
                            formatClock(
                                next.remainingHours * 3600 + next.remainingMinutes * 60 + next.remainingSeconds,
                                language
                            )
                        },
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (recentAdhan) RecentAdhanRed else Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (recentAdhan) 1f - next.progressFraction else next.progressFraction
                        },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            state.t(next.previousPrayer.nameKey),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            if (next.isTomorrow) {
                                tr(language, "غداً", "Tomorrow", "Demain")
                            } else {
                                tr(language, "اليوم", "Today", "Aujourd'hui")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    schedule.prayers.filter { it.isObligatory }.forEach { prayer ->
                        Box(
                            Modifier.weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.09f))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    state.t(prayer.nameKey),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    formatTime(prayer.hour24, prayer.minute, language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesCard(
    state: DesktopState,
    schedule: com.example.data.prayer.DailyPrayerSchedule,
    nextId: Int?,
    completed: Set<Int>,
    language: AppLanguage
) {
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    tr(language, "مواقيت الصلاة", "Prayer times", "Horaires des prières"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    state.snapshot.userCityName.ifBlank { schedule.cityName },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VerticalGap(10)
            schedule.prayers.forEach { prayer ->
                val isNext = prayer.id == nextId
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else Color.Transparent
                        )
                        .clickable {
                            if (prayer.isObligatory) state.togglePrayerCompleted(prayer.id)
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (prayer.isObligatory) {
                        Icon(
                            if (prayer.id in completed) Icons.Filled.CheckCircle
                            else Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                            tint = if (prayer.id in completed) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Spacer(Modifier.width(25.dp))
                    }
                    Text(
                        state.t(prayer.nameKey),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        color = if (isNext) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatTime(prayer.hour24, prayer.minute, language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                        color = if (isNext) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            VerticalGap(8)
            OutlinedButton(
                onClick = { state.navigate(DesktopScreen.PRAYER_TIMES) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr(language, "كل المواقيت والإعدادات", "All times & settings", "Tous les horaires et réglages"))
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.ArrowForward, null, Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(state: DesktopState) {
    val language = state.language
    val bookmark = state.snapshot.lastReadPosition ?: state.snapshot.quranBookmark
    NoorCard(Modifier.fillMaxWidth(), accent = MaterialTheme.colorScheme.tertiary) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    tr(language, "متابعة القراءة", "Continue reading", "Continuer la lecture"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            VerticalGap(10)
            if (bookmark != null) {
                val surah = QuranRepository.surahByNumber(bookmark.surahNumber)
                Text(
                    tr(
                        language,
                        "سورة ${surah.arabicName} • الآية ${localizeDigits(bookmark.ayahNumber, language)}",
                        "Surah ${surah.englishName} • Ayah ${localizeDigits(bookmark.ayahNumber, language)}",
                        "Sourate ${surah.frenchName} • Verset ${localizeDigits(bookmark.ayahNumber, language)}"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VerticalGap(12)
                Button(
                    onClick = { state.openSurah(bookmark.surahNumber) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr(language, "افتح المصحف", "Open the Quran", "Ouvrir le Coran"))
                }
            } else {
                Text(
                    tr(
                        language,
                        "لم تبدأ القراءة بعد. ابدأ من سورة الفاتحة أو اختر أي سورة من الفهرس.",
                        "You have not started reading yet. Begin with Al-Fatihah or pick any surah.",
                        "Vous n'avez pas encore commencé. Commencez par Al-Fatiha ou choisissez une sourate."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VerticalGap(12)
                Button(
                    onClick = { state.openSurah(1) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr(language, "ابدأ بسورة الفاتحة", "Start with Al-Fatihah", "Commencer par Al-Fatiha"))
                }
            }
        }
    }
}

@Composable
private fun DailyVerseCard(state: DesktopState, ayah: com.example.data.quran.Ayah) {
    val language = state.language
    val translation = when (language) {
        AppLanguage.ARABIC -> ayah.tafsirText.takeIf { it.isNotBlank() }
        AppLanguage.ENGLISH -> ayah.englishTranslation.takeIf { it.isNotBlank() }
        AppLanguage.FRENCH -> ayah.frenchTranslation.takeIf { it.isNotBlank() }
    }
    NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoStories, null, Modifier.size(18.dp), tint = IslamicGoldAccent)
                Spacer(Modifier.width(8.dp))
                Text(
                    tr(language, "آية اليوم", "Ayah of the day", "Verset du jour"),
                    style = MaterialTheme.typography.labelLarge,
                    color = IslamicGoldAccent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "سورة ${ayah.surahArabicName} • ${localizeDigits(ayah.ayahNumber, language)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VerticalGap(14)
            Text(
                ayah.arabicText,
                fontFamily = QuranFontFamily,
                fontSize = 26.sp,
                lineHeight = 52.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            if (!translation.isNullOrBlank()) {
                VerticalGap(10)
                Text(
                    translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            VerticalGap(10)
            OutlinedButton(onClick = { state.openSurah(ayah.surahNumber) }) {
                Text(tr(language, "اقرأ السورة", "Read the surah", "Lire la sourate"))
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.ArrowForward, null, Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun DailyHadithCard(state: DesktopState, hadith: com.example.data.content.NawawiHadith) {
    val language = state.language
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(30.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        localizeDigits(hadith.id, language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        hadith.title(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        hadith.narrator(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            VerticalGap(12)
            Text(
                hadith.translation(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 24.sp
            )
            VerticalGap(12)
            Row {
                OutlinedButton(onClick = { state.navigate(DesktopScreen.HADITH) }) {
                    Text(tr(language, "الحديث كاملاً", "Read full hadith", "Lire le hadith complet"))
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { state.navigate(DesktopScreen.ASMA) }) {
                    Text(tr(language, "أسماء الله الحسنى", "99 Names", "99 Noms"))
                }
            }
        }
    }
}

@Composable
private fun TrackerCard(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    progress: Float,
    accent: Color
) {
    NoorCard(modifier, accent = accent) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(18.dp), tint = accent)
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = accent.copy(alpha = 0.14f)
            )
        }
    }
}

@Composable
private fun QuickAccessCard(state: DesktopState) {
    val language = state.language
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text(
                tr(language, "وصول سريع", "Quick access", "Accès rapide"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            VerticalGap(10)
            val items = listOf(
                Triple(Icons.Filled.Star, DesktopScreen.ASMA, tr(language, "أسماء الله الحسنى", "99 Names", "99 Noms")),
                Triple(Icons.Filled.TouchApp, DesktopScreen.SEBHA, tr(language, "المسبحة", "Tasbih", "Chapelet")),
                Triple(Icons.Filled.AutoStories, DesktopScreen.AZKAR, tr(language, "الأذكار", "Azkar", "Azkar")),
                Triple(Icons.Filled.MenuBook, DesktopScreen.KHATMAH, tr(language, "الختمة", "Khatmah", "Khatmah"))
            )
            items.forEach { (icon, screen, label) ->
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { state.navigate(screen) }
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Filled.ArrowForward,
                        null,
                        Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
