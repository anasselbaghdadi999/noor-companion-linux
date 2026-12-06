package com.example.state

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.MutablePreferences
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.data.quran.KhatmahPlan
import com.example.data.quran.QuranBookmark
import com.example.data.quran.QuranReciter
import com.example.di.AppContainer
import com.example.localization.AppLanguage
import com.example.navigation.AppScreen
import com.example.ui.components.QuranReadingStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class TopBarOverride(
    val title: String,
    val backContentDescription: String? = null,
    val onBack: () -> Unit
)

@Stable
class AppState(
    initialLanguage: AppLanguage = AppLanguage.ARABIC,
    initialThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    initialScreen: AppScreen = AppScreen.DASHBOARD,
    private val repository: NoorSettingsRepository? = null,
    initialOnboardingCompleted: Boolean? = null
) {
    private val _snapshot = mutableStateOf(
        if (repository != null) {
            val base = repository.getSnapshotBlocking()
            if (initialOnboardingCompleted != null) {
                base.copy(onboardingCompleted = initialOnboardingCompleted)
            } else {
                base
            }
        } else {
            NoorSettingsSnapshot(
                language = initialLanguage,
                themeMode = initialThemeMode,
                onboardingCompleted = initialOnboardingCompleted ?: true
            )
        }
    )

    private val _currentScreen = mutableStateOf(initialScreen)
    val currentScreen: AppScreen get() = _currentScreen.value

    private val _topBarOverride = mutableStateOf<TopBarOverride?>(null)
    val topBarOverride: TopBarOverride? get() = _topBarOverride.value

    private val _requestedSurahToOpen = mutableStateOf<Int?>(null)
    val requestedSurahToOpen: Int? get() = _requestedSurahToOpen.value

    private val _requestedAyahToScroll = mutableStateOf<Int?>(null)
    val requestedAyahToScroll: Int? get() = _requestedAyahToScroll.value

    private val _isQuranReaderActive = mutableStateOf(false)
    val isQuranReaderActive: Boolean get() = _isQuranReaderActive.value

    val language: AppLanguage get() = _snapshot.value.language
    val themeMode: AppThemeMode get() = _snapshot.value.themeMode
    val tasbihCount: Int get() = _snapshot.value.tasbihCount
    val sessionTasbihTotal: Int get() = _snapshot.value.sessionTasbihTotal
    val activeTasbihPhraseIndex: Int get() = _snapshot.value.activeTasbihPhraseIndex
    val activeTasbihTarget: Int get() = _snapshot.value.activeTasbihTarget
    val quranFontSizeSp: Int get() = _snapshot.value.quranFontSizeSp
    val isMushafMode: Boolean get() = _snapshot.value.isMushafMode
    val quranReadingStyle: QuranReadingStyle get() = _snapshot.value.quranReadingStyle
    val isMushafSepiaMode: Boolean get() = _snapshot.value.isMushafSepiaMode
    val isHifzHideMode: Boolean get() = _snapshot.value.isHifzHideMode
    val khatmahAutoSyncEnabled: Boolean get() = _snapshot.value.khatmahAutoSyncEnabled
    val fridayRemindersEnabled: Boolean get() = _snapshot.value.fridayRemindersEnabled
    val prayerNotificationsEnabled: Boolean get() = _snapshot.value.prayerNotificationsEnabled
    val enabledPrayerIds: Set<Int> get() = _snapshot.value.enabledPrayerIds
    val prePrayerReminderEnabled: Boolean get() = _snapshot.value.prePrayerReminderEnabled
    val prePrayerReminderMinutes: Int get() = _snapshot.value.prePrayerReminderMinutes
    val prayerAlertMode: PrayerAlertMode get() = _snapshot.value.prayerAlertMode
    val hijriDayOffset: Int get() = _snapshot.value.hijriDayOffset
    val selectedReciter: QuranReciter get() = _snapshot.value.selectedReciter
    val hasChosenReciter: Boolean get() = _snapshot.value.hasChosenReciter
    val isManualLocationMode: Boolean get() = _snapshot.value.isManualLocationMode
    val preFajrReminderEnabled: Boolean get() = _snapshot.value.preFajrReminderEnabled
    val preFajrReminderMinutes: Int get() = _snapshot.value.preFajrReminderMinutes
    val jumuahEarlyReminderEnabled: Boolean get() = _snapshot.value.jumuahEarlyReminderEnabled
    val jumuahEarlyMinutes: Int get() = _snapshot.value.jumuahEarlyMinutes
    val iqamahNotificationEnabled: Boolean get() = _snapshot.value.iqamahNotificationEnabled
    val iqamahDelayMinutes: Int get() = _snapshot.value.iqamahDelayMinutes
    val bookmarkedHadithIds: Set<Int> get() = _snapshot.value.bookmarkedHadithIds
    val favoriteNameIds: Set<Int> get() = _snapshot.value.favoriteNameIds
    val quranBookmark: QuranBookmark? get() = _snapshot.value.quranBookmark
    val lastReadPosition: QuranBookmark? get() = _snapshot.value.lastReadPosition
    val quranBookmarks: List<QuranBookmark> get() = _snapshot.value.quranBookmarks
    val userLatitude: Double get() = _snapshot.value.userLatitude
    val userLongitude: Double get() = _snapshot.value.userLongitude
    val userCityName: String get() = _snapshot.value.userCityName
    val hasUserSetLocation: Boolean get() = _snapshot.value.hasUserSetLocation
    val isGpsLocation: Boolean get() = _snapshot.value.isGpsLocation
    val calculationMethodId: Int get() = _snapshot.value.calculationMethodId
    val asrHanafi: Boolean get() = _snapshot.value.asrHanafi
    val onboardingCompleted: Boolean get() = _snapshot.value.onboardingCompleted
    val userTimeZoneId: String get() = _snapshot.value.userTimeZoneId
    val highLatitudeRule: HighLatitudeRule get() = _snapshot.value.highLatitudeRule
    val manualPrayerOffsets: Map<Int, Int> get() = _snapshot.value.manualPrayerOffsets
    val azkarRemindersEnabled: Boolean get() = _snapshot.value.azkarRemindersEnabled
    val sleepAzkarReminderEnabled: Boolean get() = _snapshot.value.sleepAzkarReminderEnabled
    val fastingRemindersEnabled: Boolean get() = _snapshot.value.fastingRemindersEnabled
    val completedDailyPrayers: Set<Int> get() = _snapshot.value.completedDailyPrayers
    val prayerStreakDays: Int get() = _snapshot.value.prayerStreakDays
    val animationsEnabled: Boolean get() = _snapshot.value.animationsEnabled
    val animationsPromptShown: Boolean get() = _snapshot.value.animationsPromptShown
    val azkarProgress: Map<Int, Int> get() = _snapshot.value.azkarProgress
    val khatmahPlan: KhatmahPlan get() = _snapshot.value.khatmahPlan

    internal fun syncSnapshot(snapshot: NoorSettingsSnapshot) {
        if (_snapshot.value != snapshot) {
            _snapshot.value = snapshot
        }
    }

    private fun updatePersistedState(
        optimisticTransform: (NoorSettingsSnapshot) -> NoorSettingsSnapshot,
        storeMutation: (MutablePreferences) -> Unit
    ) {
        val repo = repository
        if (repo != null) {
            repo.update(optimisticTransform, storeMutation)
            _snapshot.value = repo.currentSnapshot()
        } else {
            _snapshot.value = optimisticTransform(_snapshot.value)
        }
    }

    fun setLanguage(newLanguage: AppLanguage) {
        updatePersistedState(
            optimisticTransform = { it.copy(language = newLanguage) },
            storeMutation = { it[NoorPrefKeys.LANGUAGE] = newLanguage.code }
        )
    }

    fun setThemeMode(newMode: AppThemeMode) {
        updatePersistedState(
            optimisticTransform = { it.copy(themeMode = newMode) },
            storeMutation = { it[NoorPrefKeys.THEME_MODE] = newMode.name }
        )
    }

    fun navigateTo(screen: AppScreen) {
        if (screen != AppScreen.QURAN) {
            _isQuranReaderActive.value = false
        }
        _topBarOverride.value = null
        _currentScreen.value = screen
    }

    fun setTopBarOverride(
        title: String,
        backContentDescription: String? = null,
        onBack: () -> Unit
    ) {
        _topBarOverride.value = TopBarOverride(
            title = title,
            backContentDescription = backContentDescription,
            onBack = onBack
        )
    }

    fun clearTopBarOverride() {
        _topBarOverride.value = null
    }

    fun setQuranReaderActive(active: Boolean) {
        _isQuranReaderActive.value = active
    }

    fun setOnboardingCompleted(completed: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(onboardingCompleted = completed) },
            storeMutation = { it[NoorPrefKeys.ONBOARDING_COMPLETED] = completed }
        )
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(animationsEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.ANIMATIONS_ENABLED] = enabled }
        )
    }

    fun setAnimationsPromptShown(shown: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(animationsPromptShown = shown) },
            storeMutation = { it[NoorPrefKeys.ANIMATIONS_PROMPT_SHOWN] = shown }
        )
    }

    fun setUserTimeZoneId(timeZoneId: String) {
        val sanitized = timeZoneId.trim()
        updatePersistedState(
            optimisticTransform = { it.copy(userTimeZoneId = sanitized) },
            storeMutation = { it[NoorPrefKeys.USER_TIMEZONE_ID] = sanitized }
        )
    }

    fun setHighLatitudeRule(rule: HighLatitudeRule) {
        updatePersistedState(
            optimisticTransform = { it.copy(highLatitudeRule = rule) },
            storeMutation = { it[NoorPrefKeys.HIGH_LATITUDE_RULE] = rule.name }
        )
    }

    fun setManualPrayerOffset(prayerId: Int, offsetMinutes: Int) {
        if (prayerId !in DEFAULT_OBLIGATORY_PRAYER_IDS) return
        val clamped = offsetMinutes.coerceIn(-30, 30)
        val next = _snapshot.value.manualPrayerOffsets.toMutableMap()
        if (clamped == 0) next.remove(prayerId) else next[prayerId] = clamped
        val immutableNext = next.toMap()
        val serialized = PreferencesCodecs.encodeManualOffsets(immutableNext)
        updatePersistedState(
            optimisticTransform = { it.copy(manualPrayerOffsets = immutableNext) },
            storeMutation = { it[NoorPrefKeys.MANUAL_PRAYER_OFFSETS] = serialized }
        )
    }

    fun resetManualPrayerOffsets() {
        updatePersistedState(
            optimisticTransform = { it.copy(manualPrayerOffsets = emptyMap()) },
            storeMutation = { it.remove(NoorPrefKeys.MANUAL_PRAYER_OFFSETS) }
        )
    }

    fun setKhatmahAutoSyncEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(khatmahAutoSyncEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.KHATMAH_AUTO_SYNC] = enabled }
        )
    }

    fun setMushafSepiaMode(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(isMushafSepiaMode = enabled) },
            storeMutation = { it[NoorPrefKeys.QURAN_SEPIA_MODE] = enabled }
        )
    }

    fun setHifzHideMode(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(isHifzHideMode = enabled) },
            storeMutation = { it[NoorPrefKeys.QURAN_HIFZ_MODE] = enabled }
        )
    }

    fun setAzkarRemindersEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(azkarRemindersEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.AZKAR_REMINDERS_ENABLED] = enabled }
        )
    }

    fun setSleepAzkarReminderEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(sleepAzkarReminderEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.SLEEP_AZKAR_REMINDER_ENABLED] = enabled }
        )
    }

    fun setFastingRemindersEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(fastingRemindersEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.FASTING_REMINDERS_ENABLED] = enabled }
        )
    }

    fun checkAndRefreshDailyPrayersIfNewDay(
        todaySig: String = PrayerStreakTracker.todayDateSignature()
    ): Boolean {
        val current = _snapshot.value
        val result = PrayerStreakTracker.computeDayRollover(
            storedDate = current.completedPrayersDate,
            currentCompleted = current.completedDailyPrayers,
            currentStreak = current.prayerStreakDays,
            lastStreakDate = current.lastStreakDate,
            todaySig = todaySig
        )
        if (!result.changed &&
            current.completedPrayersDate == result.completedPrayersDate &&
            current.prayerStreakDays == result.prayerStreakDays
        ) {
            return false
        }
        updatePersistedState(
            optimisticTransform = {
                it.copy(
                    completedDailyPrayers = result.completedDailyPrayers,
                    completedPrayersDate = result.completedPrayersDate,
                    prayerStreakDays = result.prayerStreakDays
                )
            },
            storeMutation = { prefs ->
                if (result.changed) {
                    prefs[NoorPrefKeys.COMPLETED_PRAYERS_TODAY] = ""
                }
                prefs[NoorPrefKeys.COMPLETED_PRAYERS_DATE] = result.completedPrayersDate
                prefs[NoorPrefKeys.PRAYER_STREAK_DAYS] = result.prayerStreakDays
            }
        )
        return result.changed
    }

    fun toggleDailyPrayerCompleted(
        prayerId: Int,
        todaySig: String = PrayerStreakTracker.todayDateSignature()
    ) {
        val current = _snapshot.value
        val toggle = PrayerStreakTracker.computeToggle(
            prayerId = prayerId,
            currentCompleted = current.completedDailyPrayers,
            storedDate = current.completedPrayersDate,
            currentStreak = current.prayerStreakDays,
            lastStreakDate = current.lastStreakDate,
            todaySig = todaySig
        ) ?: return
        val serialized = PreferencesCodecs.encodeIntSet(toggle.completedDailyPrayers)
        updatePersistedState(
            optimisticTransform = {
                it.copy(
                    completedDailyPrayers = toggle.completedDailyPrayers,
                    completedPrayersDate = toggle.completedPrayersDate,
                    prayerStreakDays = toggle.prayerStreakDays,
                    lastStreakDate = toggle.lastStreakDate
                )
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.COMPLETED_PRAYERS_TODAY] = serialized
                prefs[NoorPrefKeys.COMPLETED_PRAYERS_DATE] = toggle.completedPrayersDate
                prefs[NoorPrefKeys.PRAYER_STREAK_DAYS] = toggle.prayerStreakDays
                val updatedDate = toggle.lastStreakDate
                if (updatedDate != null) {
                    prefs[NoorPrefKeys.LAST_STREAK_DATE] = updatedDate
                } else {
                    prefs.remove(NoorPrefKeys.LAST_STREAK_DATE)
                }
            }
        )
    }

    fun incrementTasbih() {
        val current = _snapshot.value
        val nextCount = current.tasbihCount + 1
        val nextSession = current.sessionTasbihTotal + 1
        updatePersistedState(
            optimisticTransform = {
                it.copy(tasbihCount = nextCount, sessionTasbihTotal = nextSession)
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.TASBIH_COUNT] = nextCount
                prefs[NoorPrefKeys.SESSION_TASBIH_TOTAL] = nextSession
            }
        )
    }

    fun resetTasbih() {
        val currentSession = _snapshot.value.sessionTasbihTotal
        updatePersistedState(
            optimisticTransform = { it.copy(tasbihCount = 0) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.TASBIH_COUNT] = 0
                prefs[NoorPrefKeys.SESSION_TASBIH_TOTAL] = currentSession
            }
        )
    }

    fun resetSessionTasbih() {
        updatePersistedState(
            optimisticTransform = { it.copy(tasbihCount = 0, sessionTasbihTotal = 0) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.TASBIH_COUNT] = 0
                prefs[NoorPrefKeys.SESSION_TASBIH_TOTAL] = 0
            }
        )
    }

    fun setActiveTasbihPhraseIndex(index: Int) {
        updatePersistedState(
            optimisticTransform = {
                it.copy(activeTasbihPhraseIndex = index, tasbihCount = 0)
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.TASBIH_PHRASE_INDEX] = index
                prefs[NoorPrefKeys.TASBIH_COUNT] = 0
            }
        )
    }

    fun setActiveTasbihTarget(target: Int) {
        updatePersistedState(
            optimisticTransform = { it.copy(activeTasbihTarget = target) },
            storeMutation = { it[NoorPrefKeys.TASBIH_TARGET] = target }
        )
    }

    fun increaseQuranFontSize() {
        val next = (_snapshot.value.quranFontSizeSp + 2).coerceAtMost(36)
        updatePersistedState(
            optimisticTransform = { it.copy(quranFontSizeSp = next) },
            storeMutation = { it[NoorPrefKeys.QURAN_FONT_SIZE] = next }
        )
    }

    fun decreaseQuranFontSize() {
        val next = (_snapshot.value.quranFontSizeSp - 2).coerceAtLeast(18)
        updatePersistedState(
            optimisticTransform = { it.copy(quranFontSizeSp = next) },
            storeMutation = { it[NoorPrefKeys.QURAN_FONT_SIZE] = next }
        )
    }

    fun setMushafMode(enabled: Boolean) {
        val style = if (enabled) QuranReadingStyle.CONTINUOUS_MUSHAF else QuranReadingStyle.VERSE_BY_VERSE
        updatePersistedState(
            optimisticTransform = {
                it.copy(isMushafMode = enabled, quranReadingStyle = style)
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.MUSHAF_MODE] = enabled
                prefs[NoorPrefKeys.QURAN_READING_STYLE] = style.name
            }
        )
    }

    fun setQuranReadingStyle(style: QuranReadingStyle) {
        val mushafEnabled = style != QuranReadingStyle.VERSE_BY_VERSE
        updatePersistedState(
            optimisticTransform = {
                it.copy(quranReadingStyle = style, isMushafMode = mushafEnabled)
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.QURAN_READING_STYLE] = style.name
                prefs[NoorPrefKeys.MUSHAF_MODE] = mushafEnabled
            }
        )
    }

    fun setFridayRemindersEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(fridayRemindersEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.FRIDAY_REMINDERS] = enabled }
        )
    }

    fun setPrayerNotificationsEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(prayerNotificationsEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.PRAYER_NOTIF_ENABLED] = enabled }
        )
    }

    fun togglePrayerNotification(prayerId: Int, enabled: Boolean) {
        if (prayerId !in DEFAULT_OBLIGATORY_PRAYER_IDS) return
        val next = _snapshot.value.enabledPrayerIds.toMutableSet().apply {
            if (enabled) add(prayerId) else remove(prayerId)
        }.toSet()
        val serialized = PreferencesCodecs.encodeIntSet(next)
        updatePersistedState(
            optimisticTransform = { it.copy(enabledPrayerIds = next) },
            storeMutation = { it[NoorPrefKeys.PRAYER_NOTIF_IDS] = serialized }
        )
    }

    fun isPrayerNotificationEnabled(prayerId: Int): Boolean {
        return prayerNotificationsEnabled && (prayerId in enabledPrayerIds)
    }

    fun setPrePrayerReminderEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(prePrayerReminderEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.PRE_PRAYER_ENABLED] = enabled }
        )
    }

    fun setPrePrayerReminderMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 60)
        updatePersistedState(
            optimisticTransform = { it.copy(prePrayerReminderMinutes = clamped) },
            storeMutation = { it[NoorPrefKeys.PRE_PRAYER_MINUTES] = clamped }
        )
    }

    fun setPrayerAlertMode(mode: PrayerAlertMode) {
        updatePersistedState(
            optimisticTransform = { it.copy(prayerAlertMode = mode) },
            storeMutation = { it[NoorPrefKeys.PRAYER_ALERT_MODE] = mode.name }
        )
    }

    fun setHijriDayOffset(offset: Int) {
        val clamped = offset.coerceIn(-2, 2)
        updatePersistedState(
            optimisticTransform = { it.copy(hijriDayOffset = clamped) },
            storeMutation = { it[NoorPrefKeys.HIJRI_DAY_OFFSET] = clamped }
        )
    }

    fun setSelectedReciter(reciter: QuranReciter, markAsChosen: Boolean = true) {
        updatePersistedState(
            optimisticTransform = { snap ->
                snap.copy(
                    selectedReciter = reciter,
                    hasChosenReciter = if (markAsChosen) true else snap.hasChosenReciter
                )
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.SELECTED_RECITER] = reciter.id
                if (markAsChosen) {
                    prefs[NoorPrefKeys.HAS_CHOSEN_RECITER] = true
                }
            }
        )
    }

    fun setHasChosenReciter(chosen: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(hasChosenReciter = chosen) },
            storeMutation = { it[NoorPrefKeys.HAS_CHOSEN_RECITER] = chosen }
        )
    }

    fun setManualLocationMode(manual: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(isManualLocationMode = manual) },
            storeMutation = { it[NoorPrefKeys.MANUAL_LOCATION_MODE] = manual }
        )
    }

    fun setPreFajrReminderEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(preFajrReminderEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.PRE_FAJR_ENABLED] = enabled }
        )
    }

    fun setPreFajrReminderMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 60)
        updatePersistedState(
            optimisticTransform = { it.copy(preFajrReminderMinutes = clamped) },
            storeMutation = { it[NoorPrefKeys.PRE_FAJR_MINUTES] = clamped }
        )
    }

    fun setJumuahEarlyReminderEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(jumuahEarlyReminderEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.JUMUAH_EARLY_ENABLED] = enabled }
        )
    }

    fun setJumuahEarlyMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(10, 90)
        updatePersistedState(
            optimisticTransform = { it.copy(jumuahEarlyMinutes = clamped) },
            storeMutation = { it[NoorPrefKeys.JUMUAH_EARLY_MINUTES] = clamped }
        )
    }

    fun setIqamahNotificationEnabled(enabled: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(iqamahNotificationEnabled = enabled) },
            storeMutation = { it[NoorPrefKeys.IQAMAH_ENABLED] = enabled }
        )
    }

    fun setIqamahDelayMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 30)
        updatePersistedState(
            optimisticTransform = { it.copy(iqamahDelayMinutes = clamped) },
            storeMutation = { it[NoorPrefKeys.IQAMAH_DELAY_MINUTES] = clamped }
        )
    }

    fun toggleHadithBookmark(hadithId: Int) {
        val next = _snapshot.value.bookmarkedHadithIds.toMutableSet().apply {
            if (contains(hadithId)) remove(hadithId) else add(hadithId)
        }.toSet()
        val serialized = PreferencesCodecs.encodeIntSet(next)
        updatePersistedState(
            optimisticTransform = { it.copy(bookmarkedHadithIds = next) },
            storeMutation = { it[NoorPrefKeys.BOOKMARKED_HADITH_IDS] = serialized }
        )
    }

    fun toggleFavoriteName(nameId: Int) {
        val next = _snapshot.value.favoriteNameIds.toMutableSet().apply {
            if (contains(nameId)) remove(nameId) else add(nameId)
        }.toSet()
        val serialized = PreferencesCodecs.encodeIntSet(next)
        updatePersistedState(
            optimisticTransform = { it.copy(favoriteNameIds = next) },
            storeMutation = { it[NoorPrefKeys.FAVORITE_NAME_IDS] = serialized }
        )
    }

    fun requestOpenSurah(surahNumber: Int?, ayahNumber: Int? = null) {
        _requestedSurahToOpen.value = surahNumber
        _requestedAyahToScroll.value = ayahNumber
    }

    fun consumeRequestedAyahToScroll() {
        _requestedAyahToScroll.value = null
    }

    fun saveLastReadPosition(
        surahNumber: Int,
        ayahNumber: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        if (surahNumber !in 1..114 || ayahNumber < 1) return
        val position = QuranBookmark(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            timestampMillis = timestampMillis,
            id = "${surahNumber}:${ayahNumber}"
        )
        updatePersistedState(
            optimisticTransform = { it.copy(lastReadPosition = position) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.LAST_READ_SURAH] = surahNumber
                prefs[NoorPrefKeys.LAST_READ_AYAH] = ayahNumber
                prefs[NoorPrefKeys.LAST_READ_TIMESTAMP] = timestampMillis
            }
        )
    }

    fun resumeLastReadOrBookmark(): Boolean {
        val target = lastReadPosition ?: quranBookmark ?: return false
        requestOpenSurah(target.surahNumber, target.ayahNumber)
        navigateTo(AppScreen.QURAN)
        return true
    }

    fun saveQuranBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        if (surahNumber !in 1..114 || ayahNumber < 1) return
        val existingLabel = _snapshot.value.quranBookmarks.firstOrNull {
            it.surahNumber == surahNumber && it.ayahNumber == ayahNumber
        }?.label.orEmpty()
        val bookmark = QuranBookmark(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            timestampMillis = timestampMillis,
            id = "${surahNumber}:${ayahNumber}",
            label = existingLabel
        )
        updatePersistedState(
            optimisticTransform = { it.copy(quranBookmark = bookmark) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.BOOKMARK_SURAH] = surahNumber
                prefs[NoorPrefKeys.BOOKMARK_AYAH] = ayahNumber
                prefs[NoorPrefKeys.BOOKMARK_TIMESTAMP] = timestampMillis
            }
        )
    }

    fun addQuranBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        label: String = "",
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        if (surahNumber !in 1..114 || ayahNumber < 1) return
        val id = "${surahNumber}:${ayahNumber}"
        val bookmark = QuranBookmark(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            timestampMillis = timestampMillis,
            id = id,
            label = label.trim()
        )
        val updated = (_snapshot.value.quranBookmarks.filterNot { it.id == id } + bookmark)
            .sortedByDescending { it.timestampMillis }
        val encoded = PreferencesCodecs.encodeBookmarks(updated)
        updatePersistedState(
            optimisticTransform = { it.copy(quranBookmarks = updated, quranBookmark = bookmark) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.BOOKMARKS_LIST] = encoded
                prefs[NoorPrefKeys.BOOKMARK_SURAH] = surahNumber
                prefs[NoorPrefKeys.BOOKMARK_AYAH] = ayahNumber
                prefs[NoorPrefKeys.BOOKMARK_TIMESTAMP] = timestampMillis
            }
        )
    }

    fun removeQuranBookmark(id: String) {
        val current = _snapshot.value
        val updated = current.quranBookmarks.filterNot { it.id == id }
        val encoded = PreferencesCodecs.encodeBookmarks(updated)
        val primaryRemoved = current.quranBookmark?.id == id
        val fallback = if (primaryRemoved) updated.firstOrNull() else current.quranBookmark
        updatePersistedState(
            optimisticTransform = { it.copy(quranBookmarks = updated, quranBookmark = fallback) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.BOOKMARKS_LIST] = encoded
                if (primaryRemoved) {
                    if (fallback == null) {
                        prefs.remove(NoorPrefKeys.BOOKMARK_SURAH)
                        prefs.remove(NoorPrefKeys.BOOKMARK_AYAH)
                        prefs.remove(NoorPrefKeys.BOOKMARK_TIMESTAMP)
                    } else {
                        prefs[NoorPrefKeys.BOOKMARK_SURAH] = fallback.surahNumber
                        prefs[NoorPrefKeys.BOOKMARK_AYAH] = fallback.ayahNumber
                        prefs[NoorPrefKeys.BOOKMARK_TIMESTAMP] = fallback.timestampMillis
                    }
                }
            }
        )
    }

    fun isAyahBookmarked(surahNumber: Int, ayahNumber: Int): Boolean {
        val id = "${surahNumber}:${ayahNumber}"
        return _snapshot.value.quranBookmarks.any { it.id == id }
    }

    fun clearQuranBookmark() {
        val current = _snapshot.value
        val currentId = current.quranBookmark?.id
        val updated = if (currentId != null) {
            current.quranBookmarks.filterNot { it.id == currentId }
        } else {
            current.quranBookmarks
        }
        val encoded = if (currentId != null) PreferencesCodecs.encodeBookmarks(updated) else null
        updatePersistedState(
            optimisticTransform = { it.copy(quranBookmark = null, quranBookmarks = updated) },
            storeMutation = { prefs ->
                prefs.remove(NoorPrefKeys.BOOKMARK_SURAH)
                prefs.remove(NoorPrefKeys.BOOKMARK_AYAH)
                prefs.remove(NoorPrefKeys.BOOKMARK_TIMESTAMP)
                if (encoded != null) {
                    prefs[NoorPrefKeys.BOOKMARKS_LIST] = encoded
                }
            }
        )
    }

    fun resumeQuranBookmark(): Boolean {
        val bookmark = quranBookmark ?: return false
        requestOpenSurah(bookmark.surahNumber, bookmark.ayahNumber)
        navigateTo(AppScreen.QURAN)
        return true
    }

    fun setUserLocation(
        latitude: Double,
        longitude: Double,
        cityName: String,
        isGps: Boolean,
        recommendedMethodId: Int? = null
    ) {
        if (!latitude.isFinite() || !longitude.isFinite() ||
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0
        ) {
            return
        }
        val latBits = java.lang.Double.doubleToRawLongBits(latitude)
        val lonBits = java.lang.Double.doubleToRawLongBits(longitude)
        updatePersistedState(
            optimisticTransform = { snap ->
                snap.copy(
                    userLatitude = latitude,
                    userLongitude = longitude,
                    userCityName = cityName,
                    hasUserSetLocation = true,
                    isGpsLocation = isGps,
                    isManualLocationMode = !isGps,
                    calculationMethodId = recommendedMethodId ?: snap.calculationMethodId
                )
            },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.USER_LAT_BITS] = latBits
                prefs[NoorPrefKeys.USER_LON_BITS] = lonBits
                prefs[NoorPrefKeys.USER_CITY] = cityName
                prefs[NoorPrefKeys.HAS_SET_LOCATION] = true
                prefs[NoorPrefKeys.IS_GPS_LOCATION] = isGps
                prefs[NoorPrefKeys.MANUAL_LOCATION_MODE] = !isGps
                if (recommendedMethodId != null) {
                    prefs[NoorPrefKeys.CALC_METHOD_ID] = recommendedMethodId
                }
            }
        )
    }

    fun setCalculationMethodId(methodId: Int) {
        updatePersistedState(
            optimisticTransform = { it.copy(calculationMethodId = methodId) },
            storeMutation = { it[NoorPrefKeys.CALC_METHOD_ID] = methodId }
        )
    }

    fun setAsrHanafi(hanafi: Boolean) {
        updatePersistedState(
            optimisticTransform = { it.copy(asrHanafi = hanafi) },
            storeMutation = { it[NoorPrefKeys.ASR_HANAFI] = hanafi }
        )
    }

    fun getZikrCount(id: Int): Int {
        return _snapshot.value.azkarProgress[id] ?: 0
    }

    fun incrementZikr(id: Int, target: Int): Boolean {
        val currentMap = _snapshot.value.azkarProgress
        val current = currentMap[id] ?: 0
        if (current < target) {
            val next = current + 1
            val updatedMap = currentMap.toMutableMap().apply { put(id, next) }.toMap()
            val serialized = PreferencesCodecs.encodeAzkarProgress(updatedMap)
            val nextSession = _snapshot.value.sessionTasbihTotal + 1
            updatePersistedState(
                optimisticTransform = {
                    it.copy(azkarProgress = updatedMap, sessionTasbihTotal = nextSession)
                },
                storeMutation = { prefs ->
                    prefs[NoorPrefKeys.AZKAR_PROGRESS] = serialized
                    prefs[NoorPrefKeys.SESSION_TASBIH_TOTAL] = nextSession
                }
            )
            return next >= target
        }
        return true
    }

    fun resetZikr(id: Int) {
        val updatedMap = _snapshot.value.azkarProgress.toMutableMap().apply { put(id, 0) }.toMap()
        val serialized = PreferencesCodecs.encodeAzkarProgress(updatedMap)
        updatePersistedState(
            optimisticTransform = { it.copy(azkarProgress = updatedMap) },
            storeMutation = { it[NoorPrefKeys.AZKAR_PROGRESS] = serialized }
        )
    }

    fun resetZikrList(ids: List<Int>) {
        val updatedMap = _snapshot.value.azkarProgress.toMutableMap()
        ids.forEach { id -> updatedMap[id] = 0 }
        val immutableMap = updatedMap.toMap()
        val serialized = PreferencesCodecs.encodeAzkarProgress(immutableMap)
        updatePersistedState(
            optimisticTransform = { it.copy(azkarProgress = immutableMap) },
            storeMutation = { it[NoorPrefKeys.AZKAR_PROGRESS] = serialized }
        )
    }

    fun checkAndResetDailyAzkarIfNewDay(
        todayDateSignature: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    ): Boolean {
        val storedSignature = _snapshot.value.azkarDateSignature
        if (storedSignature != null && storedSignature != todayDateSignature) {
            val dailyIds = (AzkarRepository.getAzkarByCategory(AzkarCategory.MORNING) +
                AzkarRepository.getAzkarByCategory(AzkarCategory.EVENING)).map { it.id }
            val updatedMap = _snapshot.value.azkarProgress.toMutableMap()
            dailyIds.forEach { id -> updatedMap[id] = 0 }
            val immutableMap = updatedMap.toMap()
            val serialized = PreferencesCodecs.encodeAzkarProgress(immutableMap)
            updatePersistedState(
                optimisticTransform = {
                    it.copy(
                        azkarProgress = immutableMap,
                        azkarDateSignature = todayDateSignature
                    )
                },
                storeMutation = { prefs ->
                    prefs[NoorPrefKeys.AZKAR_PROGRESS] = serialized
                    prefs[NoorPrefKeys.AZKAR_DATE_SIGNATURE] = todayDateSignature
                }
            )
            return true
        }
        if (storedSignature == null) {
            updatePersistedState(
                optimisticTransform = { it.copy(azkarDateSignature = todayDateSignature) },
                storeMutation = { it[NoorPrefKeys.AZKAR_DATE_SIGNATURE] = todayDateSignature }
            )
        }
        return false
    }

    companion object {
        const val DEFAULT_LAT = NoorSettingsDefaults.DEFAULT_LAT
        const val DEFAULT_LON = NoorSettingsDefaults.DEFAULT_LON
        const val DEFAULT_PRE_PRAYER_MINUTES = NoorSettingsDefaults.DEFAULT_PRE_PRAYER_MINUTES
        const val DEFAULT_PRE_FAJR_MINUTES = NoorSettingsDefaults.DEFAULT_PRE_FAJR_MINUTES
        const val DEFAULT_JUMUAH_EARLY_MINUTES = NoorSettingsDefaults.DEFAULT_JUMUAH_EARLY_MINUTES
        const val DEFAULT_IQAMAH_DELAY_MINUTES = NoorSettingsDefaults.DEFAULT_IQAMAH_DELAY_MINUTES

        val DEFAULT_OBLIGATORY_PRAYER_IDS: Set<Int> =
            NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS

        fun fromContext(
            context: Context,
            initialScreen: AppScreen = AppScreen.DASHBOARD
        ): AppState {
            val repo = AppContainer.getInstance(context).settingsRepository
            return AppState(
                initialScreen = initialScreen,
                repository = repo
            )
        }

        fun getSavedLanguage(context: Context): AppLanguage {
            return AppContainer.getInstance(context).settingsRepository.getSavedLanguage()
        }

        fun isFridayRemindersEnabled(context: Context): Boolean {
            return AppContainer.getInstance(context).settingsRepository.isFridayRemindersEnabled()
        }

        fun getHijriDayOffset(context: Context): Int {
            return AppContainer.getInstance(context).settingsRepository.getHijriDayOffset()
        }

        fun getPrayerAlertMode(context: Context): PrayerAlertMode {
            return AppContainer.getInstance(context).settingsRepository.getPrayerAlertMode()
        }

        fun getSavedPrayerConfig(context: Context): SavedPrayerConfig {
            return AppContainer.getInstance(context).settingsRepository.getSavedPrayerConfig()
        }

        internal fun previousDateSignature(dateSig: String): String {
            return PrayerStreakTracker.previousDateSignature(dateSig)
        }
    }
}

@Composable
fun rememberAppState(
    initialLanguage: AppLanguage = AppLanguage.ARABIC,
    initialThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    initialScreen: AppScreen = AppScreen.DASHBOARD
): AppState {
    val context = LocalContext.current
    return remember(context) {
        val repo = AppContainer.getInstance(context).settingsRepository
        AppState(
            initialLanguage = initialLanguage,
            initialThemeMode = initialThemeMode,
            initialScreen = initialScreen,
            repository = repo
        )
    }
}
