package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.azkar.AzkarRepository
import com.example.data.hadith.HadithRepository
import com.example.data.prayer.HijriCalendarConverter
import com.example.data.prayer.PrayerTimesRepository
import com.example.data.quran.AyahShareImageGenerator
import com.example.data.quran.QuranRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.ui.components.GregorianToHijriCard
import com.example.ui.theme.LocalAnimationsEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.round

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val animationsEnabled = LocalAnimationsEnabled.current

    val khatmahPlan = appState.khatmahPlan

    val azkarProgressMap = appState.azkarProgress
    val morningAzkarList = AzkarRepository.morningAzkar
    val eveningAzkarList = AzkarRepository.eveningAzkar
    val morningDone = remember(azkarProgressMap) {
        morningAzkarList.count { (azkarProgressMap[it.id] ?: 0) >= it.targetCount }
    }
    val eveningDone = remember(azkarProgressMap) {
        eveningAzkarList.count { (azkarProgressMap[it.id] ?: 0) >= it.targetCount }
    }
    val morningTotal = morningAzkarList.size
    val eveningTotal = eveningAzkarList.size
    val totalAzkarDone = morningDone + eveningDone
    val totalAzkarCount = (morningTotal + eveningTotal).coerceAtLeast(1)

    var currentDaySignature by remember {
        mutableStateOf(daySignatureFor(Calendar.getInstance()))
    }
    var currentFeaturedAyah by remember {
        mutableStateOf(QuranRepository.getDailyAyah(Calendar.getInstance()))
    }
    LaunchedEffect(currentDaySignature, context) {
        currentFeaturedAyah = withContext(Dispatchers.IO) {
            QuranRepository.getDailyAyah(Calendar.getInstance(), context)
        }
    }
    val dailyHadith = remember(currentDaySignature) {
        HadithRepository.getHadithOfTheDay(Calendar.getInstance())
    }
    val formattedHadithDate = remember(currentDaySignature, lang) {
        formatDailyDate(Calendar.getInstance(), lang)
    }
    val todayHijriText = remember(currentDaySignature, appState.hijriDayOffset, lang) {
        HijriCalendarConverter.gregorianToHijri(
            Calendar.getInstance(),
            dayOffset = appState.hijriDayOffset
        ).formattedHijri(lang)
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
        lang
    ) {
        dailySchedule = PrayerTimesRepository.fetchVerifiedSchedule(
            context = context,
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
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            val newSig = daySignatureFor(Calendar.getInstance())
            if (newSig != currentDaySignature) {
                currentDaySignature = newSig
            }
        }
    }

    val activeBookmark = appState.lastReadPosition ?: appState.quranBookmark
    val activeBookmarkedSurah = remember(activeBookmark?.surahNumber) {
        activeBookmark?.let { bm -> QuranRepository.curatedSurahs.find { it.number == bm.surahNumber } }
    }

    var selectedIbadahTab by remember { mutableStateOf(DailyIbadahTab.PRAYERS) }
    var selectedReflectionTab by remember { mutableStateOf(DailyReflectionTab.AYAH) }
    var showHijriConverterSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header", contentType = "header") {
                DashboardWelcomingHeaderCard(
                    lang = lang,
                    todayHijriText = todayHijriText,
                    effectiveCityName = effectiveCityName,
                    onOpenHijriConverter = { showHijriConverterSheet = true },
                    onOpenPrayerTimes = { appState.navigateTo(AppScreen.PRAYER_TIMES) }
                )
            }

            if (activeBookmark != null && activeBookmarkedSurah != null) {
                item(key = "bookmark_card", contentType = "bookmark_card") {
                    val surahName = when (lang) {
                        AppLanguage.ARABIC -> "سورة ${activeBookmarkedSurah.arabicName}"
                        AppLanguage.ENGLISH -> "Surah ${activeBookmarkedSurah.englishName}"
                        AppLanguage.FRENCH -> "Sourate ${activeBookmarkedSurah.frenchName}"
                    }
                    DashboardContinueReadingCard(
                        surahName = surahName,
                        ayahNumber = activeBookmark.ayahNumber,
                        lang = lang,
                        onResume = { appState.resumeLastReadOrBookmark() }
                    )
                }
            }

            item(key = "unified_daily_ibadah_card", contentType = "daily_ibadah") {
                UnifiedDailyIbadahCard(
                    selectedTab = selectedIbadahTab,
                    onSelectTab = { selectedIbadahTab = it },
                    appState = appState,
                    khatmahPlan = khatmahPlan,
                    obligatoryPrayers = dailySchedule.prayers.filter { it.isObligatory },
                    morningDone = morningDone,
                    morningTotal = morningTotal,
                    eveningDone = eveningDone,
                    eveningTotal = eveningTotal,
                    totalAzkarDone = totalAzkarDone,
                    totalAzkarCount = totalAzkarCount,
                    lang = lang,
                    animationsEnabled = animationsEnabled
                )
            }

            item(key = "islamic_treasures_title", contentType = "section_title") {
                Text(
                    text = StringKey.ISLAMIC_TREASURES_TITLE.resolve(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            item(key = "islamic_treasures_row_1", contentType = "feature_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureCard(
                        title = StringKey.NAV_NAWAWI_HADITH.resolve(lang),
                        subtitle = StringKey.SUBTITLE_NAWAWI_HADITH.resolve(lang),
                        icon = Icons.Default.FormatListNumbered,
                        badgeText = "42",
                        containerColor = MaterialTheme.colorScheme.surface,
                        iconTint = MaterialTheme.colorScheme.primary,
                        testTag = "dashboard_treasure_hadith",
                        modifier = Modifier.weight(1f),
                        onClick = { appState.navigateTo(AppScreen.NAWAWI_HADITH) }
                    )
                    DashboardFeatureCard(
                        title = StringKey.NAV_RUQYAH.resolve(lang),
                        subtitle = StringKey.SUBTITLE_RUQYAH.resolve(lang),
                        icon = Icons.Default.Shield,
                        badgeIcon = Icons.Default.VerifiedUser,
                        containerColor = MaterialTheme.colorScheme.surface,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        testTag = "dashboard_treasure_ruqyah",
                        modifier = Modifier.weight(1f),
                        onClick = { appState.navigateTo(AppScreen.RUQYAH) }
                    )
                }
            }

            item(key = "islamic_treasures_row_2", contentType = "feature_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureCard(
                        title = StringKey.NAV_ASMA_UL_HUSNA.resolve(lang),
                        subtitle = StringKey.SUBTITLE_ASMA_UL_HUSNA.resolve(lang),
                        icon = Icons.Default.Star,
                        badgeText = "99",
                        containerColor = MaterialTheme.colorScheme.surface,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        testTag = "dashboard_treasure_asma",
                        modifier = Modifier.weight(1f),
                        onClick = { appState.navigateTo(AppScreen.ASMA_UL_HUSNA) }
                    )
                    DashboardFeatureCard(
                        title = StringKey.TITLE_QIBLA.resolve(lang),
                        subtitle = "${round(dailySchedule.qiblaBearingDegrees).toInt()}° • ${dailySchedule.distanceToMeccaKm.toInt()} ${StringKey.KM_UNIT.resolve(lang)}",
                        icon = Icons.Default.Explore,
                        badgeText = "${round(dailySchedule.qiblaBearingDegrees).toInt()}°",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        testTag = "dashboard_qibla_card",
                        modifier = Modifier.weight(1f),
                        onClick = { appState.navigateTo(AppScreen.QIBLA) }
                    )
                }
            }

            item(key = "daily_reflection_section", contentType = "daily_reflection") {
                DailyReflectionSection(
                    selectedTab = selectedReflectionTab,
                    onSelectTab = { selectedReflectionTab = it },
                    currentFeaturedAyah = currentFeaturedAyah,
                    dailyHadith = dailyHadith,
                    formattedHadithDate = formattedHadithDate,
                    lang = lang,
                    animationsEnabled = animationsEnabled,
                    onCopyAyah = {
                        val textToCopy = when (lang) {
                            AppLanguage.ARABIC ->
                                "${currentFeaturedAyah.arabicText}\n(${currentFeaturedAyah.surahArabicName} ${currentFeaturedAyah.surahNumber}:${currentFeaturedAyah.ayahNumber})"
                            AppLanguage.ENGLISH ->
                                "${currentFeaturedAyah.arabicText}\n(${currentFeaturedAyah.surahEnglishName} ${currentFeaturedAyah.surahNumber}:${currentFeaturedAyah.ayahNumber})"
                            AppLanguage.FRENCH ->
                                "${currentFeaturedAyah.arabicText}\n(${currentFeaturedAyah.surahFrenchName} ${currentFeaturedAyah.surahNumber}:${currentFeaturedAyah.ayahNumber})"
                        }
                        clipboardManager.setText(AnnotatedString(textToCopy))
                        Toast.makeText(
                            context,
                            StringKey.COPIED_TOAST.resolve(lang),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onShareAyahImage = {
                        coroutineScope.launch {
                            val ok = AyahShareImageGenerator.shareAyahAsImageAsync(
                                context,
                                currentFeaturedAyah,
                                lang
                            )
                            if (!ok) {
                                Toast.makeText(
                                    context,
                                    StringKey.AYAH_IMAGE_SHARED_ERROR.resolve(lang),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    onAnotherAyah = {
                        coroutineScope.launch {
                            currentFeaturedAyah = withContext(Dispatchers.IO) {
                                QuranRepository.fetchRandomAyahFromQuran(
                                    context = context,
                                    excludingId = currentFeaturedAyah.id
                                )
                            }
                        }
                    }
                )
            }

            item(key = "bottom_spacer", contentType = "spacer") {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }

    if (showHijriConverterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHijriConverterSheet = false },
            sheetState = sheetState,
            modifier = Modifier.testTag("hijri_converter_bottom_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                GregorianToHijriCard(
                    language = lang,
                    hijriDayOffset = appState.hijriDayOffset
                )
            }
        }
    }
}

private fun daySignatureFor(calendar: Calendar): String {
    return "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.DAY_OF_YEAR)}"
}

private fun formatDailyDate(calendar: Calendar, language: AppLanguage): String {
    val locale = Locale.forLanguageTag(language.code)
    val raw = SimpleDateFormat("d MMM", locale).format(calendar.time)
    return buildString(raw.length) {
        for (ch in raw) {
            append(if (ch in '\u0660'..'\u0669') ('0' + (ch - '\u0660')) else ch)
        }
    }
}
