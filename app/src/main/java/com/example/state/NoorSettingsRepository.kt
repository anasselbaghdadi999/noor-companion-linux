package com.example.state

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahPlan
import com.example.data.quran.KhatmahStatus
import com.example.data.quran.QuranBookmark
import com.example.data.quran.QuranReciter
import com.example.localization.AppLanguage
import com.example.ui.components.QuranReadingStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

object NoorPrefKeys {
    val LANGUAGE = stringPreferencesKey("language_code")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val TASBIH_COUNT = intPreferencesKey("tasbih_count")
    val SESSION_TASBIH_TOTAL = intPreferencesKey("session_tasbih_total")
    val TASBIH_PHRASE_INDEX = intPreferencesKey("tasbih_phrase_index")
    val TASBIH_TARGET = intPreferencesKey("tasbih_target")
    val AZKAR_PROGRESS = stringPreferencesKey("azkar_progress")
    val AZKAR_DATE_SIGNATURE = stringPreferencesKey("azkar_last_date_signature")
    val QURAN_FONT_SIZE = intPreferencesKey("quran_font_size_sp")
    val MUSHAF_MODE = booleanPreferencesKey("quran_mushaf_mode")
    val QURAN_READING_STYLE = stringPreferencesKey("quran_reading_style")
    val QURAN_SEPIA_MODE = booleanPreferencesKey("quran_sepia_mode")
    val QURAN_HIFZ_MODE = booleanPreferencesKey("quran_hifz_mode")
    val KHATMAH_AUTO_SYNC = booleanPreferencesKey("khatmah_auto_sync")
    val FRIDAY_REMINDERS = booleanPreferencesKey("friday_reminders_enabled")
    val AZKAR_REMINDERS_ENABLED = booleanPreferencesKey("azkar_reminders_enabled")
    val SLEEP_AZKAR_REMINDER_ENABLED = booleanPreferencesKey("sleep_azkar_reminder_enabled")
    val FASTING_REMINDERS_ENABLED = booleanPreferencesKey("fasting_reminders_enabled")
    val USER_LAT_BITS = longPreferencesKey("prayer_user_lat_bits")
    val USER_LON_BITS = longPreferencesKey("prayer_user_lon_bits")
    val USER_CITY = stringPreferencesKey("prayer_user_city")
    val HAS_SET_LOCATION = booleanPreferencesKey("prayer_has_set_location")
    val IS_GPS_LOCATION = booleanPreferencesKey("prayer_is_gps_location")
    val MANUAL_LOCATION_MODE = booleanPreferencesKey("prayer_manual_location_mode")
    val CALC_METHOD_ID = intPreferencesKey("prayer_calc_method_id")
    val ASR_HANAFI = booleanPreferencesKey("prayer_asr_hanafi")
    val USER_TIMEZONE_ID = stringPreferencesKey("prayer_user_timezone_id")
    val HIGH_LATITUDE_RULE = stringPreferencesKey("prayer_high_latitude_rule")
    val MANUAL_PRAYER_OFFSETS = stringPreferencesKey("prayer_manual_offsets")
    val BOOKMARK_SURAH = intPreferencesKey("quran_bookmark_surah")
    val BOOKMARK_AYAH = intPreferencesKey("quran_bookmark_ayah")
    val BOOKMARK_TIMESTAMP = longPreferencesKey("quran_bookmark_timestamp")
    val LAST_READ_SURAH = intPreferencesKey("quran_last_read_surah")
    val LAST_READ_AYAH = intPreferencesKey("quran_last_read_ayah")
    val LAST_READ_TIMESTAMP = longPreferencesKey("quran_last_read_timestamp")
    val BOOKMARKS_LIST = stringPreferencesKey("quran_bookmarks_list_v1")
    val SELECTED_RECITER = stringPreferencesKey("quran_selected_reciter_id")
    val HAS_CHOSEN_RECITER = booleanPreferencesKey("quran_has_chosen_reciter")
    val PRAYER_NOTIF_ENABLED = booleanPreferencesKey("prayer_notif_enabled")
    val PRAYER_NOTIF_IDS = stringPreferencesKey("prayer_notif_enabled_ids")
    val PRE_PRAYER_ENABLED = booleanPreferencesKey("pre_prayer_reminder_enabled")
    val PRE_PRAYER_MINUTES = intPreferencesKey("pre_prayer_reminder_minutes")
    val HIJRI_DAY_OFFSET = intPreferencesKey("hijri_day_offset")
    val PRAYER_ALERT_MODE = stringPreferencesKey("prayer_alert_mode")
    val PRE_FAJR_ENABLED = booleanPreferencesKey("pre_fajr_reminder_enabled")
    val PRE_FAJR_MINUTES = intPreferencesKey("pre_fajr_reminder_minutes")
    val JUMUAH_EARLY_ENABLED = booleanPreferencesKey("jumuah_early_reminder_enabled")
    val JUMUAH_EARLY_MINUTES = intPreferencesKey("jumuah_early_minutes")
    val IQAMAH_ENABLED = booleanPreferencesKey("iqamah_notification_enabled")
    val IQAMAH_DELAY_MINUTES = intPreferencesKey("iqamah_delay_minutes")
    val BOOKMARKED_HADITH_IDS = stringPreferencesKey("bookmarked_hadith_ids")
    val FAVORITE_NAME_IDS = stringPreferencesKey("favorite_asma_name_ids")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val COMPLETED_PRAYERS_TODAY = stringPreferencesKey("completed_prayers_today")
    val COMPLETED_PRAYERS_DATE = stringPreferencesKey("completed_prayers_date")
    val PRAYER_STREAK_DAYS = intPreferencesKey("prayer_streak_days")
    val LAST_STREAK_DATE = stringPreferencesKey("prayer_last_streak_date")
    val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
    val ANIMATIONS_PROMPT_SHOWN = booleanPreferencesKey("animations_prompt_shown")

    // Khatmah keys migrated into the same DataStore SSOT
    val KHATMAH_EXISTS = booleanPreferencesKey("khatmah_plan_exists")
    val KHATMAH_TARGET_DAYS = intPreferencesKey("khatmah_target_days")
    val KHATMAH_START_MILLIS = longPreferencesKey("khatmah_start_millis")
    val KHATMAH_CURRENT_PAGE = intPreferencesKey("khatmah_current_page")
    val KHATMAH_COMPLETED_PORTIONS = intPreferencesKey("khatmah_completed_portions")
    val KHATMAH_STATUS = stringPreferencesKey("khatmah_status")
    val KHATMAH_REMINDER_ENABLED = booleanPreferencesKey("khatmah_reminder_enabled")
    val KHATMAH_REMINDER_HOUR = intPreferencesKey("khatmah_reminder_hour")
    val KHATMAH_REMINDER_MINUTE = intPreferencesKey("khatmah_reminder_minute")
}

/**
 * Single Source of Truth (SSOT) for all Noor Companion preferences and Khatmah progress.
 * Backed solely by Jetpack DataStore with one-time SharedPreferencesMigration from legacy XML.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NoorSettingsRepository private constructor(
    private val appContext: Context
) {
    private val writerDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val repoScope = CoroutineScope(SupervisorJob() + writerDispatcher)
    private val hydrationMutex = Mutex()
    private val stateLock = Any()
    private val pendingWrites = AtomicInteger(0)
    private val writeVersion = AtomicLong(0L)

    @Volatile
    private var hydrated = false

    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        migrations = listOf(
            SharedPreferencesMigration(
                context = appContext,
                sharedPreferencesName = NoorSettingsDefaults.LEGACY_PREFS_NAME
            )
        ),
        scope = repoScope,
        produceFile = {
            appContext.preferencesDataStoreFile(NoorSettingsDefaults.DATASTORE_NAME)
        }
    )

    private val _settingsFlow = MutableStateFlow(NoorSettingsSnapshot())
    val settingsFlow: StateFlow<NoorSettingsSnapshot> = _settingsFlow.asStateFlow()

    val isHydrated: Boolean
        get() = hydrated

    fun currentSnapshot(): NoorSettingsSnapshot = _settingsFlow.value

    suspend fun readPreferencesSafe(): Preferences {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException || exception is CorruptionException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .first()
    }

    suspend fun ensureHydrated(): NoorSettingsSnapshot {
        if (hydrated) return _settingsFlow.value
        return hydrationMutex.withLock {
            if (hydrated) return _settingsFlow.value
            val prefs = readPreferencesSafe()
            val snapshot = snapshotFromPreferences(prefs)
            synchronized(stateLock) {
                if (writeVersion.get() == 0L && pendingWrites.get() == 0) {
                    _settingsFlow.value = snapshot
                }
                hydrated = true
                _settingsFlow.value
            }
        }
    }

    fun getSnapshotBlocking(): NoorSettingsSnapshot {
        if (hydrated) return _settingsFlow.value
        return runBlocking(Dispatchers.IO) {
            ensureHydrated()
        }
    }

    fun update(
        optimisticTransform: (NoorSettingsSnapshot) -> NoorSettingsSnapshot,
        storeMutation: (MutablePreferences) -> Unit
    ) {
        synchronized(stateLock) {
            pendingWrites.incrementAndGet()
            writeVersion.incrementAndGet()
            _settingsFlow.value = optimisticTransform(_settingsFlow.value)
            hydrated = true
        }
        repoScope.launch {
            try {
                dataStore.edit { prefs ->
                    storeMutation(prefs)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
            } finally {
                synchronized(stateLock) {
                    pendingWrites.decrementAndGet().coerceAtLeast(0)
                }
            }
        }
    }

    suspend fun editBlocking(block: (MutablePreferences) -> Unit) {
        val targetVersion = synchronized(stateLock) {
            pendingWrites.incrementAndGet()
            writeVersion.incrementAndGet()
        }
        try {
            val committed = withContext(writerDispatcher) {
                dataStore.edit { prefs ->
                    block(prefs)
                }
            }
            val parsed = snapshotFromPreferences(committed)
            synchronized(stateLock) {
                if (writeVersion.get() == targetVersion) {
                    _settingsFlow.value = parsed
                }
                hydrated = true
            }
        } finally {
            synchronized(stateLock) {
                pendingWrites.decrementAndGet().coerceAtLeast(0)
            }
        }
    }

    suspend fun awaitPendingWrites() {
        withContext(writerDispatcher) { Unit }
    }

    suspend fun clearAll() {
        editBlocking { prefs ->
            prefs.clear()
        }
    }

    fun clearAllBlocking() {
        runBlocking(Dispatchers.IO) {
            clearAll()
        }
    }

    fun getSavedPrayerConfig(): SavedPrayerConfig =
        getSnapshotBlocking().toSavedPrayerConfig()

    fun getSavedLanguage(): AppLanguage =
        getSnapshotBlocking().language

    fun isFridayRemindersEnabled(): Boolean =
        getSnapshotBlocking().fridayRemindersEnabled

    fun getHijriDayOffset(): Int =
        getSnapshotBlocking().hijriDayOffset

    fun getPrayerAlertMode(): PrayerAlertMode =
        getSnapshotBlocking().prayerAlertMode

    fun loadKhatmahPlan(): KhatmahPlan =
        getSnapshotBlocking().khatmahPlan

    fun saveKhatmahPlan(plan: KhatmahPlan) {
        val sanitized = plan.copy(
            targetDays = plan.targetDays.coerceIn(1, 365),
            currentPage = plan.currentPage.coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES),
            completedPortionsCount = plan.completedPortionsCount.coerceAtLeast(0),
            reminderHour = plan.reminderHour.coerceIn(0, 23),
            reminderMinute = plan.reminderMinute.coerceIn(0, 59)
        )
        update(
            optimisticTransform = { it.copy(khatmahPlan = sanitized) },
            storeMutation = { prefs ->
                prefs[NoorPrefKeys.KHATMAH_EXISTS] = true
                prefs[NoorPrefKeys.KHATMAH_TARGET_DAYS] = sanitized.targetDays
                prefs[NoorPrefKeys.KHATMAH_START_MILLIS] = sanitized.startDateMillis
                prefs[NoorPrefKeys.KHATMAH_CURRENT_PAGE] = sanitized.currentPage
                prefs[NoorPrefKeys.KHATMAH_COMPLETED_PORTIONS] = sanitized.completedPortionsCount
                prefs[NoorPrefKeys.KHATMAH_STATUS] = sanitized.status.name
                prefs[NoorPrefKeys.KHATMAH_REMINDER_ENABLED] = sanitized.reminderEnabled
                prefs[NoorPrefKeys.KHATMAH_REMINDER_HOUR] = sanitized.reminderHour
                prefs[NoorPrefKeys.KHATMAH_REMINDER_MINUTE] = sanitized.reminderMinute
            }
        )
    }

    private fun close() {
        repoScope.cancel()
    }

    companion object {
        @Volatile
        private var cachedContext: Context? = null

        @Volatile
        private var instance: NoorSettingsRepository? = null

        private val instanceLock = Any()

        fun getInstance(context: Context): NoorSettingsRepository {
            val appCtx = context.applicationContext
            val current = instance
            if (current != null && cachedContext === appCtx) {
                return current
            }
            return synchronized(instanceLock) {
                val existing = instance
                if (existing != null && cachedContext === appCtx) {
                    existing
                } else {
                    existing?.close()
                    NoorSettingsRepository(appCtx).also {
                        cachedContext = appCtx
                        instance = it
                    }
                }
            }
        }

        internal fun snapshotFromPreferences(prefs: Preferences): NoorSettingsSnapshot {
            val languageCode = prefs[NoorPrefKeys.LANGUAGE]
            val language = AppLanguage.entries.find { it.code == languageCode } ?: AppLanguage.ARABIC
            val themeName = prefs[NoorPrefKeys.THEME_MODE]
            val themeMode = AppThemeMode.entries.find { it.name == themeName } ?: AppThemeMode.SYSTEM

            val alertModeName = prefs[NoorPrefKeys.PRAYER_ALERT_MODE]
            val alertMode = PrayerAlertMode.entries.find { it.name == alertModeName } ?: PrayerAlertMode.FULL_ADHAN

            val highLatName = prefs[NoorPrefKeys.HIGH_LATITUDE_RULE]
            val highLatRule = HighLatitudeRule.entries.find { it.name == highLatName } ?: HighLatitudeRule.NONE

            val bookmarkSurah = prefs[NoorPrefKeys.BOOKMARK_SURAH] ?: -1
            val bookmarkAyah = prefs[NoorPrefKeys.BOOKMARK_AYAH] ?: -1
            val primaryBookmark = if (bookmarkSurah in 1..114 && bookmarkAyah >= 1) {
                QuranBookmark(
                    surahNumber = bookmarkSurah,
                    ayahNumber = bookmarkAyah,
                    timestampMillis = prefs[NoorPrefKeys.BOOKMARK_TIMESTAMP] ?: System.currentTimeMillis()
                )
            } else {
                null
            }

            val lastReadSurah = prefs[NoorPrefKeys.LAST_READ_SURAH] ?: -1
            val lastReadAyah = prefs[NoorPrefKeys.LAST_READ_AYAH] ?: -1
            val lastRead = if (lastReadSurah in 1..114 && lastReadAyah >= 1) {
                QuranBookmark(
                    surahNumber = lastReadSurah,
                    ayahNumber = lastReadAyah,
                    timestampMillis = prefs[NoorPrefKeys.LAST_READ_TIMESTAMP] ?: System.currentTimeMillis()
                )
            } else {
                null
            }

            val bookmarks = PreferencesCodecs.parseBookmarksList(
                raw = prefs[NoorPrefKeys.BOOKMARKS_LIST],
                fallbackPrimary = primaryBookmark
            )

            val defaultLatBits = java.lang.Double.doubleToRawLongBits(NoorSettingsDefaults.DEFAULT_LAT)
            val defaultLonBits = java.lang.Double.doubleToRawLongBits(NoorSettingsDefaults.DEFAULT_LON)
            val lat = PreferencesCodecs.sanitizeLatitude(
                java.lang.Double.longBitsToDouble(prefs[NoorPrefKeys.USER_LAT_BITS] ?: defaultLatBits)
            )
            val lon = PreferencesCodecs.sanitizeLongitude(
                java.lang.Double.longBitsToDouble(prefs[NoorPrefKeys.USER_LON_BITS] ?: defaultLonBits)
            )

            val hasSetLocation = prefs[NoorPrefKeys.HAS_SET_LOCATION] ?: false
            val onboardingCompleted = prefs[NoorPrefKeys.ONBOARDING_COMPLETED] ?: hasSetLocation

            val todaySig = PrayerStreakTracker.todayDateSignature()
            val storedPrayersDate = prefs[NoorPrefKeys.COMPLETED_PRAYERS_DATE]
            val completedToday = if (storedPrayersDate == todaySig) {
                PreferencesCodecs.parseIntSet(prefs[NoorPrefKeys.COMPLETED_PRAYERS_TODAY])
                    .filter { it in NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS }
                    .toSet()
            } else {
                emptySet()
            }

            val khatmahExists = prefs[NoorPrefKeys.KHATMAH_EXISTS] ?: false
            val khatmahPlan = if (khatmahExists) {
                val statusName = prefs[NoorPrefKeys.KHATMAH_STATUS]
                val status = KhatmahStatus.entries.find { it.name == statusName } ?: KhatmahStatus.ACTIVE
                KhatmahPlan(
                    targetDays = (prefs[NoorPrefKeys.KHATMAH_TARGET_DAYS] ?: 30).coerceIn(1, 365),
                    startDateMillis = prefs[NoorPrefKeys.KHATMAH_START_MILLIS] ?: System.currentTimeMillis(),
                    currentPage = (prefs[NoorPrefKeys.KHATMAH_CURRENT_PAGE] ?: 1)
                        .coerceIn(1, KhatmahManager.TOTAL_MUSHAF_PAGES),
                    completedPortionsCount = (prefs[NoorPrefKeys.KHATMAH_COMPLETED_PORTIONS] ?: 0)
                        .coerceAtLeast(0),
                    status = status,
                    reminderEnabled = prefs[NoorPrefKeys.KHATMAH_REMINDER_ENABLED] ?: false,
                    reminderHour = (prefs[NoorPrefKeys.KHATMAH_REMINDER_HOUR] ?: 20).coerceIn(0, 23),
                    reminderMinute = (prefs[NoorPrefKeys.KHATMAH_REMINDER_MINUTE] ?: 0).coerceIn(0, 59)
                )
            } else {
                KhatmahPlan()
            }

            return NoorSettingsSnapshot(
                language = language,
                themeMode = themeMode,
                tasbihCount = prefs[NoorPrefKeys.TASBIH_COUNT] ?: 0,
                sessionTasbihTotal = prefs[NoorPrefKeys.SESSION_TASBIH_TOTAL] ?: 0,
                activeTasbihPhraseIndex = prefs[NoorPrefKeys.TASBIH_PHRASE_INDEX] ?: 0,
                activeTasbihTarget = prefs[NoorPrefKeys.TASBIH_TARGET] ?: 33,
                quranFontSizeSp = prefs[NoorPrefKeys.QURAN_FONT_SIZE] ?: 24,
                isMushafMode = prefs[NoorPrefKeys.MUSHAF_MODE] ?: true,
                quranReadingStyle = QuranReadingStyle.entries.find {
                    it.name == prefs[NoorPrefKeys.QURAN_READING_STYLE]
                } ?: if (prefs[NoorPrefKeys.MUSHAF_MODE] != false) {
                    QuranReadingStyle.CONTINUOUS_MUSHAF
                } else {
                    QuranReadingStyle.VERSE_BY_VERSE
                },
                isMushafSepiaMode = prefs[NoorPrefKeys.QURAN_SEPIA_MODE] ?: false,
                isHifzHideMode = prefs[NoorPrefKeys.QURAN_HIFZ_MODE] ?: false,
                khatmahAutoSyncEnabled = prefs[NoorPrefKeys.KHATMAH_AUTO_SYNC] ?: true,
                fridayRemindersEnabled = prefs[NoorPrefKeys.FRIDAY_REMINDERS] ?: true,
                prayerNotificationsEnabled = prefs[NoorPrefKeys.PRAYER_NOTIF_ENABLED] ?: true,
                enabledPrayerIds = PreferencesCodecs.parseEnabledPrayerIds(prefs[NoorPrefKeys.PRAYER_NOTIF_IDS]),
                prePrayerReminderEnabled = prefs[NoorPrefKeys.PRE_PRAYER_ENABLED] ?: true,
                prePrayerReminderMinutes = (prefs[NoorPrefKeys.PRE_PRAYER_MINUTES]
                    ?: NoorSettingsDefaults.DEFAULT_PRE_PRAYER_MINUTES).coerceIn(1, 60),
                prayerAlertMode = alertMode,
                hijriDayOffset = (prefs[NoorPrefKeys.HIJRI_DAY_OFFSET] ?: 0).coerceIn(-2, 2),
                selectedReciter = QuranReciter.fromId(prefs[NoorPrefKeys.SELECTED_RECITER]),
                hasChosenReciter = prefs[NoorPrefKeys.HAS_CHOSEN_RECITER] ?: false,
                isManualLocationMode = prefs[NoorPrefKeys.MANUAL_LOCATION_MODE] ?: false,
                preFajrReminderEnabled = prefs[NoorPrefKeys.PRE_FAJR_ENABLED] ?: false,
                preFajrReminderMinutes = (prefs[NoorPrefKeys.PRE_FAJR_MINUTES]
                    ?: NoorSettingsDefaults.DEFAULT_PRE_FAJR_MINUTES).coerceIn(5, 60),
                jumuahEarlyReminderEnabled = prefs[NoorPrefKeys.JUMUAH_EARLY_ENABLED] ?: false,
                jumuahEarlyMinutes = (prefs[NoorPrefKeys.JUMUAH_EARLY_MINUTES]
                    ?: NoorSettingsDefaults.DEFAULT_JUMUAH_EARLY_MINUTES).coerceIn(10, 90),
                iqamahNotificationEnabled = prefs[NoorPrefKeys.IQAMAH_ENABLED] ?: false,
                iqamahDelayMinutes = (prefs[NoorPrefKeys.IQAMAH_DELAY_MINUTES]
                    ?: NoorSettingsDefaults.DEFAULT_IQAMAH_DELAY_MINUTES).coerceIn(5, 30),
                bookmarkedHadithIds = PreferencesCodecs.parseIntSet(prefs[NoorPrefKeys.BOOKMARKED_HADITH_IDS]),
                favoriteNameIds = PreferencesCodecs.parseIntSet(prefs[NoorPrefKeys.FAVORITE_NAME_IDS]),
                quranBookmark = primaryBookmark,
                lastReadPosition = lastRead,
                quranBookmarks = bookmarks,
                userLatitude = lat,
                userLongitude = lon,
                userCityName = prefs[NoorPrefKeys.USER_CITY] ?: "",
                hasUserSetLocation = hasSetLocation,
                isGpsLocation = prefs[NoorPrefKeys.IS_GPS_LOCATION] ?: false,
                calculationMethodId = prefs[NoorPrefKeys.CALC_METHOD_ID]
                    ?: NoorSettingsDefaults.DEFAULT_CALC_METHOD_ID,
                asrHanafi = prefs[NoorPrefKeys.ASR_HANAFI] ?: false,
                onboardingCompleted = onboardingCompleted,
                userTimeZoneId = prefs[NoorPrefKeys.USER_TIMEZONE_ID] ?: "",
                highLatitudeRule = highLatRule,
                manualPrayerOffsets = PreferencesCodecs.parseManualOffsets(prefs[NoorPrefKeys.MANUAL_PRAYER_OFFSETS]),
                azkarRemindersEnabled = prefs[NoorPrefKeys.AZKAR_REMINDERS_ENABLED] ?: false,
                sleepAzkarReminderEnabled = prefs[NoorPrefKeys.SLEEP_AZKAR_REMINDER_ENABLED] ?: false,
                fastingRemindersEnabled = prefs[NoorPrefKeys.FASTING_REMINDERS_ENABLED] ?: false,
                completedDailyPrayers = completedToday,
                completedPrayersDate = storedPrayersDate,
                prayerStreakDays = prefs[NoorPrefKeys.PRAYER_STREAK_DAYS] ?: 0,
                lastStreakDate = prefs[NoorPrefKeys.LAST_STREAK_DATE],
                animationsEnabled = prefs[NoorPrefKeys.ANIMATIONS_ENABLED] ?: true,
                animationsPromptShown = prefs[NoorPrefKeys.ANIMATIONS_PROMPT_SHOWN] ?: false,
                azkarProgress = PreferencesCodecs.parseAzkarProgress(prefs[NoorPrefKeys.AZKAR_PROGRESS]),
                azkarDateSignature = prefs[NoorPrefKeys.AZKAR_DATE_SIGNATURE],
                khatmahPlan = khatmahPlan
            )
        }
    }
}
