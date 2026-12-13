package com.example.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.content.NawawiHadithData
import com.example.data.prayer.CitySearchResult
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerScheduleService
import com.example.data.quran.AyahSearchResult
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahPlan
import com.example.data.quran.QuranBookmark
import com.example.data.quran.QuranReadingStyle
import com.example.data.quran.QuranReciter
import com.example.data.quran.QuranRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.platform.SettingsStore
import com.example.platform.XdgPaths
import com.example.state.AppColorTheme
import com.example.state.AppThemeMode
import com.example.state.NoorSettingsSnapshot
import com.example.state.NumeralStyle
import com.example.state.PrayerStreakTracker
import java.util.Calendar

/**
 * Single source of truth for the desktop window. Settings are persisted through
 * SettingsStore on every user mutation; transient UI state stays in memory.
 */
class DesktopState(
    val paths: XdgPaths,
    val store: SettingsStore,
    initialScreen: DesktopScreen = DesktopScreen.DASHBOARD,
    initialSurah: Int? = null
) {
    var snapshot: NoorSettingsSnapshot by mutableStateOf(store.load())
        private set

    var screen: DesktopScreen by mutableStateOf(initialScreen)
    var selectedSurah: Int? by mutableStateOf(initialSurah?.coerceIn(1, 114))
    var quranSearchQuery: String by mutableStateOf("")
    var quranSearchResults: List<AyahSearchResult>? by mutableStateOf(null)
    var quranSearchBusy: Boolean by mutableStateOf(false)
    var searchFocusRequest: Int by mutableStateOf(0)
    var tafsirAyahId: Int? by mutableStateOf(null)
    var focusedAyah: Int? by mutableStateOf(null)
    var cityQuery: String by mutableStateOf("")
    var cityResults: List<CitySearchResult> by mutableStateOf(PrayerScheduleService.localCities("", snapshot.language))
    var citySearchBusy: Boolean by mutableStateOf(false)
    var message: String? by mutableStateOf(null)
    var downloadingSurah: Int? by mutableStateOf(null)
    var downloadProgress: Float by mutableStateOf(0f)
    var downloadedSurahs: Set<Int> by mutableStateOf(emptySet())
    var selectedAzkarCategory: String? by mutableStateOf(null)
    var pendingPage: Int? by mutableStateOf(null)
    var lastWindowSave: Long = 0L
    /** Incremented by Settings -> Nova Island -> "Show one now". */
    var novaIslandPreviewRequest: Int by mutableStateOf(0)

    val language: AppLanguage get() = snapshot.language
    val isRtl: Boolean get() = language.isRtl
    val quranReaderActive: Boolean get() = selectedSurah != null && screen == DesktopScreen.QURAN

    init {
        com.example.desktop.ui.setNumeralStyle(snapshot.numeralStyle)
        ensureDailyAzkarReset()
        refreshDownloads()
    }

    /** Resolved numeral style: explicit user choice, otherwise the UI language default. */
    val numeralStyle: NumeralStyle
        get() = snapshot.numeralStyle ?: if (language == AppLanguage.ARABIC) NumeralStyle.ARABIC else NumeralStyle.WESTERN

    fun t(key: StringKey): String = com.example.desktop.ui.localizeDigits(key.resolve(snapshot.language), snapshot.language)

    fun update(transform: (NoorSettingsSnapshot) -> NoorSettingsSnapshot) {
        val next = transform(snapshot)
        if (next != snapshot) {
            snapshot = next
            com.example.desktop.ui.setNumeralStyle(next.numeralStyle)
            store.save(next)
        }
    }

    fun navigate(target: DesktopScreen) {
        if (target != DesktopScreen.QURAN) selectedSurah = null
        screen = target
        message = null
    }

    fun openSurah(number: Int) {
        val surah = number.coerceIn(1, 114)
        selectedSurah = surah
        screen = DesktopScreen.QURAN
        focusedAyah = null
        markLastRead(surah, 1)
    }

    fun closeSurah() {
        selectedSurah = null
        focusedAyah = null
        pendingPage = null
    }

    fun openPage(page: Int) {
        val safe = page.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES)
        pendingPage = safe
        selectedSurah = KhatmahManager.surahNumberForPage(safe)
        focusedAyah = null
        screen = DesktopScreen.QURAN
        update {
            it.copy(
                quranReadingStyle = QuranReadingStyle.PAGES_604,
                isMushafMode = true
            )
        }
    }

    fun setReadingStyle(style: QuranReadingStyle) = update {
        it.copy(
            quranReadingStyle = style,
            isMushafMode = style != QuranReadingStyle.VERSE_BY_VERSE
        )
    }

    fun exportSettings(file: java.io.File): Boolean = store.exportTo(file.toPath())

    fun importSettings(file: java.io.File): Boolean {
        val loaded = store.importFrom(file.toPath()) ?: return false
        snapshot = loaded
        com.example.desktop.ui.setNumeralStyle(loaded.numeralStyle)
        return true
    }

    fun clearDownloads() {
        runCatching { paths.audioDir.toFile().deleteRecursively() }
        refreshDownloads()
    }

    fun schedule(calendar: Calendar = Calendar.getInstance()): DailyPrayerSchedule =
        PrayerScheduleService.schedule(snapshot, calendar)

    fun setLanguage(language: AppLanguage) = update {
        it.copy(language = language, onboardingCompleted = true)
    }

    fun setTheme(mode: AppThemeMode) = update { it.copy(themeMode = mode) }
    fun setColorTheme(theme: AppColorTheme) = update { it.copy(colorTheme = theme) }

    fun setNumeralStyle(style: NumeralStyle) = update { it.copy(numeralStyle = style) }

    fun setNovaIslandEnabled(enabled: Boolean) = update { it.copy(novaIslandEnabled = enabled) }

    fun setNovaIslandDhikrEnabled(enabled: Boolean) = update { it.copy(novaIslandDhikrEnabled = enabled) }

    fun setNovaIslandDhikrInterval(minutes: Int) =
        update { it.copy(novaIslandDhikrIntervalMinutes = minutes.coerceIn(5, 240)) }

    fun setNovaIslandPrayerAlertsEnabled(enabled: Boolean) =
        update { it.copy(novaIslandPrayerAlertsEnabled = enabled) }

    fun setNovaIslandRadioStation(id: String) =
        update { it.copy(novaIslandRadioStationId = id.takeIf(String::isNotBlank) ?: "cairo") }

    fun setNovaIslandRadioVolume(volume: Int) =
        update { it.copy(novaIslandRadioVolume = volume.coerceIn(0, 100)) }

    fun setNovaIslandRadioPauseAtPrayer(enabled: Boolean) =
        update { it.copy(novaIslandRadioPauseAtPrayer = enabled) }

    fun setNovaIslandTimerDurations(focus: Int, shortBreak: Int, longBreak: Int) = update {
        it.copy(
            novaIslandTimerFocusMinutes = focus.coerceIn(1, 180),
            novaIslandTimerBreakMinutes = shortBreak.coerceIn(1, 60),
            novaIslandTimerLongBreakMinutes = longBreak.coerceIn(1, 120)
        )
    }

    fun setCustomAdhanPath(path: String) = update { it.copy(customAdhanPath = path.trim()) }

    fun setCustomFajrAdhanPath(path: String) = update { it.copy(customFajrAdhanPath = path.trim()) }

    fun previewNovaIslandDhikr() {
        if (snapshot.novaIslandEnabled) novaIslandPreviewRequest++
    }

    fun setAnimations(enabled: Boolean) = update { it.copy(animationsEnabled = enabled) }

    fun bumpQuranFont(delta: Int) = update {
        it.copy(quranFontSizeSp = (it.quranFontSizeSp + delta).coerceIn(18, 52))
    }

    fun setQuranFont(size: Int) = update { it.copy(quranFontSizeSp = size.coerceIn(18, 52)) }

    fun setReciter(reciter: QuranReciter) = update { it.copy(selectedReciter = reciter, hasChosenReciter = true) }

    fun setAlertMode(mode: com.example.state.PrayerAlertMode) = update { it.copy(prayerAlertMode = mode) }

    fun setCalculationMethod(id: Int) = update { it.copy(calculationMethodId = id) }

    fun setAsrHanafi(enabled: Boolean) = update { it.copy(asrHanafi = enabled) }

    fun setHighLatitudeRule(rule: com.example.state.HighLatitudeRule) = update { it.copy(highLatitudeRule = rule) }

    fun togglePrayerNotifications() = update { it.copy(prayerNotificationsEnabled = !it.prayerNotificationsEnabled) }

    fun togglePrayerEnabled(id: Int) = update {
        val next = it.enabledPrayerIds.toMutableSet().apply { if (!add(id)) remove(id) }
        it.copy(enabledPrayerIds = next)
    }

    fun togglePreReminder() = update { it.copy(prePrayerReminderEnabled = !it.prePrayerReminderEnabled) }
    fun setPreReminderMinutes(minutes: Int) = update { it.copy(prePrayerReminderMinutes = minutes.coerceIn(0, 60)) }
    fun togglePreFajrReminder() = update { it.copy(preFajrReminderEnabled = !it.preFajrReminderEnabled) }
    fun toggleJumuahReminder() = update { it.copy(jumuahEarlyReminderEnabled = !it.jumuahEarlyReminderEnabled) }
    fun toggleIqamahReminder() = update { it.copy(iqamahNotificationEnabled = !it.iqamahNotificationEnabled) }
    fun setHijriOffset(days: Int) = update { it.copy(hijriDayOffset = days.coerceIn(-2, 2)) }

    fun applyCity(city: CitySearchResult) {
        update {
            it.copy(
                userLatitude = city.latitude,
                userLongitude = city.longitude,
                userCityName = city.name,
                userTimeZoneId = city.timeZoneId,
                calculationMethodId = city.recommendedMethodId,
                isManualLocationMode = true,
                isGpsLocation = false,
                hasUserSetLocation = true
            )
        }
        message = t(StringKey.LOCATION_MANUAL_ACTIVE)
    }

    fun applyManualLocation(latitude: Double, longitude: Double, city: String, timeZone: String) {
        update {
            it.copy(
                userLatitude = latitude.coerceIn(-90.0, 90.0),
                userLongitude = longitude.coerceIn(-180.0, 180.0),
                userCityName = city.ifBlank { "Custom" },
                userTimeZoneId = timeZone.trim(),
                isManualLocationMode = true,
                isGpsLocation = false,
                hasUserSetLocation = true
            )
        }
        message = t(StringKey.LOCATION_MANUAL_ACTIVE)
    }

    fun isBookmarked(surah: Int, ayah: Int): Boolean =
        snapshot.quranBookmarks.any { it.surahNumber == surah && it.ayahNumber == ayah }

    fun toggleBookmark(surah: Int, ayah: Int) {
        update {
            val existing = it.quranBookmarks.firstOrNull { b -> b.surahNumber == surah && b.ayahNumber == ayah }
            val list = if (existing != null) {
                it.quranBookmarks.filterNot { b -> b.surahNumber == surah && b.ayahNumber == ayah }
            } else {
                it.quranBookmarks + QuranBookmark(surahNumber = surah, ayahNumber = ayah)
            }
            it.copy(
                quranBookmarks = list,
                quranBookmark = if (existing != null) null else QuranBookmark(surahNumber = surah, ayahNumber = ayah)
            )
        }
    }

    fun markLastRead(surah: Int, ayah: Int) {
        update {
            it.copy(
                lastReadPosition = QuranBookmark(surahNumber = surah, ayahNumber = ayah),
                quranBookmark = QuranBookmark(surahNumber = surah, ayahNumber = ayah)
            )
        }
    }

    fun setMushafMode(enabled: Boolean) = update {
        it.copy(
            isMushafMode = enabled,
            quranReadingStyle = if (enabled) QuranReadingStyle.CONTINUOUS_MUSHAF else QuranReadingStyle.VERSE_BY_VERSE
        )
    }

    fun setSepia(enabled: Boolean) = update { it.copy(isMushafSepiaMode = enabled) }

    fun setInlineTafsir(enabled: Boolean) = update { it.copy(isInlineTafsirMode = enabled) }

    /** Move an existing bookmark to a new ayah, keeping its label, or add if missing. */
    fun updateQuranBookmark(existingId: String, surah: Int, ayah: Int) {
        update {
            val existing = it.quranBookmarks.firstOrNull { b -> b.id == existingId }
            val updated = QuranBookmark(
                surahNumber = surah,
                ayahNumber = ayah,
                timestampMillis = System.currentTimeMillis(),
                id = "$surah:$ayah",
                label = existing?.label.orEmpty()
            )
            it.copy(
                quranBookmarks = (it.quranBookmarks.filterNot { b -> b.id == existingId || b.id == updated.id } + updated)
                    .sortedByDescending { b -> b.timestampMillis },
                quranBookmark = updated
            )
        }
        message = t(StringKey.QURAN_BOOKMARK_UPDATED_TOAST)
    }

    fun setHifzHide(enabled: Boolean) = update { it.copy(isHifzHideMode = enabled) }

    fun toggleHadithFavorite(id: Int) = update {
        val set = it.bookmarkedHadithIds.toMutableSet().apply { if (!add(id)) remove(id) }
        it.copy(bookmarkedHadithIds = set)
    }

    fun toggleNameFavorite(id: Int) = update {
        val set = it.favoriteNameIds.toMutableSet().apply { if (!add(id)) remove(id) }
        it.copy(favoriteNameIds = set)
    }

    fun togglePrayerCompleted(id: Int) {
        val current = snapshot
        val result = PrayerStreakTracker.computeToggle(
            prayerId = id,
            currentCompleted = current.completedDailyPrayers,
            storedDate = current.completedPrayersDate,
            currentStreak = current.prayerStreakDays,
            lastStreakDate = current.lastStreakDate
        ) ?: return
        update {
            it.copy(
                completedDailyPrayers = result.completedDailyPrayers,
                completedPrayersDate = result.completedPrayersDate,
                prayerStreakDays = result.prayerStreakDays,
                lastStreakDate = result.lastStreakDate
            )
        }
    }

    fun ensureDailyAzkarReset() {
        val today = PrayerStreakTracker.todayDateSignature()
        if (snapshot.azkarDateSignature != today) {
            update { it.copy(azkarProgress = emptyMap(), azkarDateSignature = today) }
        }
    }

    fun azkarCount(id: Int): Int = snapshot.azkarProgress[id] ?: 0

    fun incrementAzkar(id: Int, target: Int) {
        ensureDailyAzkarReset()
        val current = snapshot.azkarProgress[id] ?: 0
        val next = if (current >= target) 0 else current + 1
        update { it.copy(azkarProgress = it.azkarProgress + (id to next)) }
    }

    fun resetAzkar() = update { it.copy(azkarProgress = emptyMap()) }

    fun incrementTasbih() = update {
        val next = it.tasbihCount + 1
        it.copy(tasbihCount = next, sessionTasbihTotal = it.sessionTasbihTotal + 1)
    }

    fun resetTasbih() = update { it.copy(tasbihCount = 0, sessionTasbihTotal = 0) }

    fun setTasbihPhrase(index: Int) = update { it.copy(activeTasbihPhraseIndex = index) }
    fun setTasbihTarget(target: Int) = update { it.copy(activeTasbihTarget = target.coerceIn(1, 999)) }

    fun startKhatmah(days: Int, startPage: Int, reminder: Boolean) = update {
        it.copy(
            khatmahPlan = KhatmahManager.buildNewPlan(
                targetDays = days,
                startPage = startPage,
                reminderEnabled = reminder,
                reminderHour = it.khatmahPlan.reminderHour,
                reminderMinute = it.khatmahPlan.reminderMinute
            )
        )
    }

    fun advanceKhatmah() = update {
        it.copy(khatmahPlan = KhatmahManager.advancePortion(it.khatmahPlan))
    }

    fun jumpKhatmah(page: Int) = update {
        it.copy(khatmahPlan = KhatmahManager.jumpToPage(it.khatmahPlan, page))
    }

    fun setKhatmahReminder(enabled: Boolean) = update {
        it.copy(khatmahPlan = it.khatmahPlan.copy(reminderEnabled = enabled))
    }

    fun setKhatmahReminderTime(hour: Int, minute: Int) = update {
        it.copy(khatmahPlan = it.khatmahPlan.copy(reminderHour = hour.coerceIn(0, 23), reminderMinute = minute.coerceIn(0, 59)))
    }

    fun setKhatmahTargetDays(days: Int) = update {
        it.copy(khatmahPlan = it.khatmahPlan.copy(targetDays = days.coerceIn(1, 365)))
    }

    fun currentKhatmahPage(): Int = snapshot.khatmahPlan.safeCurrentPage

    fun syncKhatmahFromPage(page: Int) {
        if (!snapshot.khatmahAutoSyncEnabled) return
        val current = snapshot.khatmahPlan
        if (page > current.safeCurrentPage) {
            update { it.copy(khatmahPlan = it.khatmahPlan.copy(currentPage = page)) }
        }
    }

    fun toggleQuranAutoSync() = update { it.copy(khatmahAutoSyncEnabled = !it.khatmahAutoSyncEnabled) }
    fun toggleFridayReminders() = update { it.copy(fridayRemindersEnabled = !it.fridayRemindersEnabled) }
    fun toggleAzkarReminders() = update { it.copy(azkarRemindersEnabled = !it.azkarRemindersEnabled) }

    fun resetSettings() {
        val language = snapshot.language
        val theme = snapshot.themeMode
        val colorTheme = snapshot.colorTheme
        update {
            NoorSettingsSnapshot(
                language = language,
                themeMode = theme,
                colorTheme = colorTheme,
                onboardingCompleted = true,
                userLatitude = it.userLatitude,
                userLongitude = it.userLongitude,
                userCityName = it.userCityName,
                userTimeZoneId = it.userTimeZoneId,
                hasUserSetLocation = it.hasUserSetLocation,
                calculationMethodId = it.calculationMethodId
            )
        }
    }

    fun refreshDownloads() {
        val dir = paths.audioDir.resolve(snapshot.selectedReciter.id).toFile()
        downloadedSurahs = if (dir.isDirectory) {
            dir.listFiles().orEmpty().mapNotNull { it.nameWithoutExtension.toIntOrNull() }.toSet()
        } else emptySet()
    }

    fun localAudioFile(surah: Int): java.io.File =
        paths.audioDir.resolve(snapshot.selectedReciter.id).resolve("%03d.mp3".format(surah)).toFile()

    fun localAudioExists(surah: Int): Boolean = localAudioFile(surah).isFile

    fun hadithSearch(query: String) = NawawiHadithData.search(query)

    fun formattedNumber(value: Int): String = value.toString()
}
