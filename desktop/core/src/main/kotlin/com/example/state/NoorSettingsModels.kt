package com.example.state

import com.example.data.quran.KhatmahPlan
import com.example.data.quran.QuranBookmark
import com.example.data.quran.QuranReciter
import com.example.localization.AppLanguage
import com.example.data.quran.QuranReadingStyle

enum class PrayerAlertMode {
    FULL_ADHAN,
    SHORT_TAKBEER,
    VIBRATION_ONLY,
    SILENT
}

enum class HighLatitudeRule {
    NONE,
    MIDDLE_OF_THE_NIGHT,
    ONE_SEVENTH,
    ANGLE_BASED
}

object NoorSettingsDefaults {
    const val LEGACY_PREFS_NAME = "noor_companion_prefs"
    const val DATASTORE_NAME = "noor_companion_datastore"

    const val DEFAULT_LAT = 33.5731
    const val DEFAULT_LON = -7.5898
    const val DEFAULT_CALC_METHOD_ID = 21
    const val DEFAULT_PRE_PRAYER_MINUTES = 5
    const val DEFAULT_PRE_FAJR_MINUTES = 15
    const val DEFAULT_JUMUAH_EARLY_MINUTES = 30
    const val DEFAULT_IQAMAH_DELAY_MINUTES = 15

    val DEFAULT_OBLIGATORY_PRAYER_IDS: Set<Int> = setOf(1, 3, 4, 5, 6)
}

data class SavedPrayerConfig(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val methodId: Int,
    val asrHanafi: Boolean,
    val language: AppLanguage,
    val notificationsEnabled: Boolean,
    val enabledPrayerIds: Set<Int>,
    val prePrayerReminderEnabled: Boolean = true,
    val prePrayerReminderMinutes: Int = NoorSettingsDefaults.DEFAULT_PRE_PRAYER_MINUTES,
    val hijriDayOffset: Int = 0,
    val alertMode: PrayerAlertMode = PrayerAlertMode.FULL_ADHAN,
    val preFajrReminderEnabled: Boolean = false,
    val preFajrReminderMinutes: Int = NoorSettingsDefaults.DEFAULT_PRE_FAJR_MINUTES,
    val jumuahEarlyReminderEnabled: Boolean = false,
    val jumuahEarlyMinutes: Int = NoorSettingsDefaults.DEFAULT_JUMUAH_EARLY_MINUTES,
    val iqamahNotificationEnabled: Boolean = false,
    val iqamahDelayMinutes: Int = NoorSettingsDefaults.DEFAULT_IQAMAH_DELAY_MINUTES,
    val timeZoneId: String = "",
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
    val manualOffsets: Map<Int, Int> = emptyMap(),
    val azkarRemindersEnabled: Boolean = false,
    val sleepAzkarReminderEnabled: Boolean = false,
    val fastingRemindersEnabled: Boolean = false
)

data class NoorSettingsSnapshot(
    val language: AppLanguage = AppLanguage.ARABIC,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val colorTheme: AppColorTheme = AppColorTheme.EMERALD_GOLD,
    /** null = follow the UI language (Arabic digits for Arabic, Western otherwise). */
    val numeralStyle: NumeralStyle? = null,
    /** Nova Island: an always-on-top capsule that stays alive while the main window is minimised. */
    val novaIslandEnabled: Boolean = false,
    val novaIslandDhikrEnabled: Boolean = true,
    val novaIslandDhikrIntervalMinutes: Int = 30,
    val novaIslandPrayerAlertsEnabled: Boolean = true,
    /** Quran radio: station id, 0-100 volume, and stop-when-the-adhan-starts. */
    val novaIslandRadioStationId: String = "cairo",
    val novaIslandRadioVolume: Int = 80,
    val novaIslandRadioPauseAtPrayer: Boolean = true,
    /** Focus rounds used by the island timer (focus / short break / long break). */
    val novaIslandTimerFocusMinutes: Int = 25,
    val novaIslandTimerBreakMinutes: Int = 5,
    val novaIslandTimerLongBreakMinutes: Int = 15,
    /** Optional user-supplied adhan files (empty = use the bundled adhan). */
    val customAdhanPath: String = "",
    val customFajrAdhanPath: String = "",
    val tasbihCount: Int = 0,
    val sessionTasbihTotal: Int = 0,
    val activeTasbihPhraseIndex: Int = 0,
    val activeTasbihTarget: Int = 33,
    val quranFontSizeSp: Int = 24,
    val isMushafMode: Boolean = true,
    val quranReadingStyle: QuranReadingStyle = if (isMushafMode) {
        QuranReadingStyle.CONTINUOUS_MUSHAF
    } else {
        QuranReadingStyle.VERSE_BY_VERSE
    },
    val isMushafSepiaMode: Boolean = false,
    val isInlineTafsirMode: Boolean = false,
    val isHifzHideMode: Boolean = false,
    val khatmahAutoSyncEnabled: Boolean = true,
    val fridayRemindersEnabled: Boolean = true,
    val prayerNotificationsEnabled: Boolean = true,
    val enabledPrayerIds: Set<Int> = NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS,
    val prePrayerReminderEnabled: Boolean = true,
    val prePrayerReminderMinutes: Int = NoorSettingsDefaults.DEFAULT_PRE_PRAYER_MINUTES,
    val prayerAlertMode: PrayerAlertMode = PrayerAlertMode.FULL_ADHAN,
    val hijriDayOffset: Int = 0,
    val selectedReciter: QuranReciter = QuranReciter.ISLAM_SOBHI,
    val hasChosenReciter: Boolean = false,
    val isManualLocationMode: Boolean = false,
    val preFajrReminderEnabled: Boolean = false,
    val preFajrReminderMinutes: Int = NoorSettingsDefaults.DEFAULT_PRE_FAJR_MINUTES,
    val jumuahEarlyReminderEnabled: Boolean = false,
    val jumuahEarlyMinutes: Int = NoorSettingsDefaults.DEFAULT_JUMUAH_EARLY_MINUTES,
    val iqamahNotificationEnabled: Boolean = false,
    val iqamahDelayMinutes: Int = NoorSettingsDefaults.DEFAULT_IQAMAH_DELAY_MINUTES,
    val bookmarkedHadithIds: Set<Int> = emptySet(),
    val favoriteNameIds: Set<Int> = emptySet(),
    val quranBookmark: QuranBookmark? = null,
    val lastReadPosition: QuranBookmark? = null,
    val quranBookmarks: List<QuranBookmark> = emptyList(),
    val userLatitude: Double = NoorSettingsDefaults.DEFAULT_LAT,
    val userLongitude: Double = NoorSettingsDefaults.DEFAULT_LON,
    val userCityName: String = "",
    val hasUserSetLocation: Boolean = false,
    val isGpsLocation: Boolean = false,
    val calculationMethodId: Int = NoorSettingsDefaults.DEFAULT_CALC_METHOD_ID,
    val asrHanafi: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val userTimeZoneId: String = "",
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
    val manualPrayerOffsets: Map<Int, Int> = emptyMap(),
    val azkarRemindersEnabled: Boolean = false,
    val sleepAzkarReminderEnabled: Boolean = false,
    val fastingRemindersEnabled: Boolean = false,
    val completedDailyPrayers: Set<Int> = emptySet(),
    val completedPrayersDate: String? = null,
    val prayerStreakDays: Int = 0,
    val lastStreakDate: String? = null,
    val animationsEnabled: Boolean = true,
    val animationsPromptShown: Boolean = false,
    val azkarProgress: Map<Int, Int> = emptyMap(),
    val azkarDateSignature: String? = null,
    val khatmahPlan: KhatmahPlan = KhatmahPlan()
) {
    fun toSavedPrayerConfig(): SavedPrayerConfig = SavedPrayerConfig(
        latitude = userLatitude,
        longitude = userLongitude,
        cityName = userCityName,
        methodId = calculationMethodId,
        asrHanafi = asrHanafi,
        language = language,
        notificationsEnabled = prayerNotificationsEnabled,
        enabledPrayerIds = enabledPrayerIds,
        prePrayerReminderEnabled = prePrayerReminderEnabled,
        prePrayerReminderMinutes = prePrayerReminderMinutes,
        hijriDayOffset = hijriDayOffset,
        alertMode = prayerAlertMode,
        preFajrReminderEnabled = preFajrReminderEnabled,
        preFajrReminderMinutes = preFajrReminderMinutes,
        jumuahEarlyReminderEnabled = jumuahEarlyReminderEnabled,
        jumuahEarlyMinutes = jumuahEarlyMinutes,
        iqamahNotificationEnabled = iqamahNotificationEnabled,
        iqamahDelayMinutes = iqamahDelayMinutes,
        timeZoneId = userTimeZoneId,
        highLatitudeRule = highLatitudeRule,
        manualOffsets = manualPrayerOffsets,
        azkarRemindersEnabled = azkarRemindersEnabled,
        sleepAzkarReminderEnabled = sleepAzkarReminderEnabled,
        fastingRemindersEnabled = fastingRemindersEnabled
    )
}
