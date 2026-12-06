package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.data.hadith.HadithRepository
import com.example.data.prayer.CasablancaPrayerSchedule
import com.example.data.prayer.HijriCalendarConverter
import com.example.data.prayer.LocationCoordinator
import com.example.data.prayer.LocationPermissionState
import com.example.data.prayer.PlayServicesLocationHelper
import com.example.data.prayer.PrayerCalculationMethods
import com.example.data.prayer.PrayerStatus
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.quran.QuranRepository
import com.example.data.quran.SurahLoadState
import com.example.data.quran.TafsirLoadState
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.data.quran.QuranAudioHelper
import com.example.notifications.FridayReminderScheduler
import com.example.notifications.FridaySunnahEvent
import com.example.notifications.PrayerAlarmReceiver
import com.example.notifications.PrayerBootAndTimeReceiver
import com.example.notifications.PrayerNotificationScheduler
import com.example.data.qibla.QiblaCompassReading
import com.example.data.qibla.QiblaMath
import com.example.data.sebha.SebhaPhrases
import com.example.data.sebha.SebhaVibrationHelper
import com.example.state.AppState
import com.example.state.AppThemeMode
import com.example.state.NoorPrefKeys
import com.example.state.NoorSettingsRepository
import com.example.state.PrayerAlertMode
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import java.util.TimeZone
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Nour", appName)
        assertEquals("2.5.0", BuildConfig.VERSION_NAME)
        assertEquals(10, BuildConfig.VERSION_CODE)
    }

    @Test
    fun `verify multilingual translations resolution`() {
        // Arabic checks
        assertEquals("نور", StringKey.APP_NAME.resolve(AppLanguage.ARABIC))
        assertEquals("الرئيسية", StringKey.NAV_DASHBOARD.resolve(AppLanguage.ARABIC))
        assertEquals("السلام عليكم ورحمة الله وبركاته", StringKey.GREETING_PEACE.resolve(AppLanguage.ARABIC))
        assertTrue(AppLanguage.ARABIC.isRtl)

        // English checks
        assertEquals("Nour", StringKey.APP_NAME.resolve(AppLanguage.ENGLISH))
        assertEquals("Dashboard", StringKey.NAV_DASHBOARD.resolve(AppLanguage.ENGLISH))
        assertEquals("Peace and blessings of Allah be upon you", StringKey.GREETING_PEACE.resolve(AppLanguage.ENGLISH))
        assertFalse(AppLanguage.ENGLISH.isRtl)

        // French checks
        assertEquals("Nour", StringKey.APP_NAME.resolve(AppLanguage.FRENCH))
        assertEquals("Accueil", StringKey.NAV_DASHBOARD.resolve(AppLanguage.FRENCH))
        assertEquals("Que la paix et les bénédictions d'Allah soient sur vous", StringKey.GREETING_PEACE.resolve(AppLanguage.FRENCH))
        assertFalse(AppLanguage.FRENCH.isRtl)
    }

    @Test
    fun `verify full 114 quran surahs and verses repository`() {
        val surahs = QuranRepository.curatedSurahs
        assertEquals(114, surahs.size)
        assertEquals((1..114).toList(), surahs.map { it.number })
        assertEquals(6236, surahs.sumOf { it.versesCount })

        val fatiha = surahs.first()
        assertEquals(1, fatiha.number)
        assertEquals("الفاتحة", fatiha.arabicName)
        assertEquals(7, fatiha.versesCount)
        assertEquals(7, fatiha.ayahs.size)

        val nas = surahs.last()
        assertEquals(114, nas.number)
        assertEquals("الناس", nas.arabicName)
        assertEquals(6, nas.versesCount)
        assertEquals(6, nas.ayahs.size)

        val ikhlas = surahs.find { it.number == 112 }
        assertNotNull(ikhlas)
        assertEquals(4, ikhlas?.versesCount)

        val randomAyah = QuranRepository.getRandomAyah()
        assertNotNull(randomAyah)
        assertTrue(randomAyah.arabicText.isNotEmpty())

        val searchResult = QuranRepository.searchCuratedSurahs("Falaq")
        assertEquals(1, searchResult.size)
        assertEquals(113, searchResult[0].number)

        // Normalized Arabic search (without hamza / with ha instead of taa marbuta)
        val baqarahSearch = QuranRepository.searchCuratedSurahs("البقره")
        assertTrue(baqarahSearch.any { it.number == 2 })

        val israSearch = QuranRepository.searchCuratedSurahs("الاسراء")
        assertTrue(israSearch.any { it.number == 17 })

        val anamSearch = QuranRepository.searchCuratedSurahs("الانعام")
        assertTrue(anamSearch.any { it.number == 6 })
    }

    @Test
    fun `verify new localization keys in all 3 languages`() {
        val keysToVerify = listOf(
            StringKey.SURAHS_COUNT,
            StringKey.JUZ_AMMA,
            StringKey.LOADING_SURAH,
            StringKey.SURAH_LOAD_ERROR,
            StringKey.RETRY,
            StringKey.OFFLINE_READY,
            StringKey.SEBHA_COMPLETED_ROUNDS,
            StringKey.STATS_SURAHS_BADGE,
            StringKey.STATS_AZKAR_BADGE,
            StringKey.LANGUAGE_LABEL,
            StringKey.THEME_TOGGLE_LABEL,
            StringKey.CLEAR_SEARCH,
            StringKey.READER_MODE_MUSHAF,
            StringKey.READER_MODE_VERSES,
            StringKey.COPY_SURAH,
            StringKey.FONT_SIZE_DECREASE,
            StringKey.FONT_SIZE_INCREASE,
            StringKey.AYAH_ACTION_COPY,
            StringKey.AYAH_ACTION_TAFSIR,
            StringKey.TAFSIR_TITLE,
            StringKey.TAFSIR_LOADING,
            StringKey.TAFSIR_LOAD_ERROR,
            StringKey.QURAN_SEARCH_HINT,
            StringKey.QURAN_SEARCH_IN_SURAH,
            StringKey.QURAN_SURAH_SEARCH_HINT,
            StringKey.QURAN_SURAH_SEARCH_MATCHES
        )
        for (lang in AppLanguage.entries) {
            for (key in keysToVerify) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
        assertEquals("114 سورة", StringKey.STATS_SURAHS_BADGE.resolve(AppLanguage.ARABIC))
        assertEquals("114 Surahs", StringKey.STATS_SURAHS_BADGE.resolve(AppLanguage.ENGLISH))
        assertEquals("114 Sourates", StringKey.STATS_SURAHS_BADGE.resolve(AppLanguage.FRENCH))
    }

    @Test
    fun `verify mushaf continuous formatting with standard digits and tafsir loading`() = runBlocking {
        assertEquals("\u00A0\uFD3F1\uFD3E ", com.example.ui.screens.formatAyahEndOrnament(1))
        assertEquals("\u00A0\uFD3F114\uFD3E ", com.example.ui.screens.formatAyahEndOrnament(114))
        assertEquals("\u00A0\uFD3F255\uFD3E ", com.example.ui.screens.formatAyahEndOrnament(255))

        val ikhlas = QuranRepository.curatedSurahs.first { it.number == 112 }
        val formatted = com.example.ui.screens.formatFullSurahForCopy(ikhlas, ikhlas.ayahs)
        assertTrue(formatted.contains("سورة الإخلاص"))
        assertTrue(formatted.contains("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"))
        assertTrue(formatted.contains("قُلْ هُوَ اللَّهُ أَحَدٌ\u00A0﴿1﴾"))
        assertTrue(formatted.contains("وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ\u00A0﴿4﴾"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val tafsirState = QuranRepository.loadAyahTafsir(context, ikhlas.ayahs.first())
        assertTrue(tafsirState is TafsirLoadState.Success)
        assertTrue((tafsirState as TafsirLoadState.Success).text.isNotBlank())
    }

    @Test
    fun `verify authentic azkar repository`() {
        val categories = AzkarRepository.allCategories
        assertEquals(16, categories.size)
        assertEquals(AzkarCategory.entries.toList(), categories)

        // First two categories appear side-by-side (Morning, Evening), followed by Travel, etc.
        assertEquals(AzkarCategory.MORNING, categories[0])
        assertEquals(AzkarCategory.EVENING, categories[1])
        assertEquals(AzkarCategory.TRAVEL, categories[2])

        val morning = AzkarRepository.getAzkarByCategory(AzkarCategory.MORNING)
        val evening = AzkarRepository.getAzkarByCategory(AzkarCategory.EVENING)
        assertEquals(10, morning.size)
        assertEquals(10, evening.size)

        // First item in Morning Azkar is Ayat Al-Kursi for 1 repetition ("مرة واحدة")
        val firstMorning = morning.first()
        assertEquals(101, firstMorning.id)
        assertEquals(1, firstMorning.targetCount)
        assertTrue(firstMorning.arabicText.startsWith("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ"))
        assertEquals("مرة واحدة", com.example.ui.screens.formatRepeatLabel(1, AppLanguage.ARABIC))
        assertEquals("3 مرات", com.example.ui.screens.formatRepeatLabel(3, AppLanguage.ARABIC))
        assertEquals("33 مرة", com.example.ui.screens.formatRepeatLabel(33, AppLanguage.ARABIC))

        val sayyidIstighfar = morning.find { it.id == 103 }
        assertNotNull(sayyidIstighfar)
        assertEquals(1, sayyidIstighfar?.targetCount)
        assertTrue(sayyidIstighfar?.arabicText?.contains("أَنْتَ رَبِّي") == true)

        // Verify all 16 categories have items, unique IDs, and full multilingual fields
        val allAzkar = AzkarRepository.getAllAzkar()
        assertEquals(allAzkar.size, allAzkar.map { it.id }.distinct().size)
        for (cat in categories) {
            val items = AzkarRepository.getAzkarByCategory(cat)
            assertTrue("Category $cat must not be empty", items.isNotEmpty())
            for (item in items) {
                assertTrue(item.arabicText.isNotBlank())
                assertTrue(item.englishTranslation.isNotBlank())
                assertTrue(item.frenchTranslation.isNotBlank())
                assertTrue(item.virtue.isNotBlank())
                assertTrue(item.reference.isNotBlank())
                assertTrue(item.targetCount >= 1)
            }
            assertEquals(16, com.example.ui.screens.filterAzkarCategories("", AppLanguage.ARABIC).size)
        }

        // Category search works in Arabic, English, and French
        val travelSearch = com.example.ui.screens.filterAzkarCategories("السفر", AppLanguage.ARABIC)
        assertEquals(listOf(AzkarCategory.TRAVEL), travelSearch)
        val mosqueSearch = com.example.ui.screens.filterAzkarCategories("Mosque", AppLanguage.ENGLISH)
        assertEquals(listOf(AzkarCategory.MOSQUE), mosqueSearch)

        // Verify new Azkar UI and category keys in AR/EN/FR
        val azkarKeys = listOf(
            StringKey.AZKAR_GRID_SUBTITLE,
            StringKey.AZKAR_SEARCH_HINT,
            StringKey.AZKAR_BACK_TO_CATEGORIES,
            StringKey.AZKAR_ITEMS_UNIT,
            StringKey.AZKAR_ONCE,
            StringKey.AZKAR_TIMES_UNIT,
            StringKey.AZKAR_MORNING,
            StringKey.AZKAR_EVENING,
            StringKey.AZKAR_TRAVEL,
            StringKey.AZKAR_AFTER_PRAYER,
            StringKey.AZKAR_SLEEP,
            StringKey.AZKAR_WAKING,
            StringKey.AZKAR_HOME,
            StringKey.AZKAR_MOSQUE,
            StringKey.AZKAR_FOOD,
            StringKey.AZKAR_ANXIETY,
            StringKey.AZKAR_WUDU,
            StringKey.AZKAR_RAIN_WIND,
            StringKey.AZKAR_PROTECTION,
            StringKey.AZKAR_GRATITUDE,
            StringKey.AZKAR_MAJLIS,
            StringKey.AZKAR_QURANIC_DUAS
        )
        for (lang in AppLanguage.entries) {
            for (key in azkarKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify sebha and azkar state management`() {
        val state = AppState()
        assertEquals(0, state.tasbihCount)
        assertEquals(0, state.sessionTasbihTotal)

        state.incrementTasbih()
        state.incrementTasbih()
        assertEquals(2, state.tasbihCount)
        assertEquals(2, state.sessionTasbihTotal)

        state.resetTasbih()
        assertEquals(0, state.tasbihCount)
        assertEquals(2, state.sessionTasbihTotal) // session total is preserved!

        state.resetSessionTasbih()
        assertEquals(0, state.sessionTasbihTotal)

        // Azkar progress
        assertEquals(0, state.getZikrCount(101))
        val completed = state.incrementZikr(101, 1)
        assertTrue(completed)
        assertEquals(1, state.getZikrCount(101))

        state.resetZikr(101)
        assertEquals(0, state.getZikrCount(101))
    }

    @Test
    fun `verify app state persistence via DataStore repository`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorSettingsRepository.getInstance(context)
        repo.clearAllBlocking()

        val initialState = AppState.fromContext(context)
        assertTrue(initialState.isMushafMode)
        assertEquals(24, initialState.quranFontSizeSp)

        initialState.setLanguage(AppLanguage.FRENCH)
        initialState.setThemeMode(AppThemeMode.DARK)
        initialState.incrementTasbih()
        initialState.incrementTasbih()
        initialState.incrementZikr(104, 3)
        initialState.increaseQuranFontSize()
        initialState.setMushafMode(false)

        runBlocking { repo.awaitPendingWrites() }
        val diskSnapshot = NoorSettingsRepository.snapshotFromPreferences(
            runBlocking { repo.readPreferencesSafe() }
        )
        assertEquals(AppLanguage.FRENCH, diskSnapshot.language)
        assertEquals(AppThemeMode.DARK, diskSnapshot.themeMode)

        val restoredState = AppState.fromContext(context)
        assertEquals(AppLanguage.FRENCH, restoredState.language)
        assertEquals(AppThemeMode.DARK, restoredState.themeMode)
        assertEquals(2, restoredState.tasbihCount)
        assertEquals(3, restoredState.sessionTasbihTotal)
        assertEquals(1, restoredState.getZikrCount(104))
        assertEquals(26, restoredState.quranFontSizeSp)
        assertFalse(restoredState.isMushafMode)
    }

    @Test
    fun `verify casablanca prayer times schedule and countdown calculation`() {
        val prayers = CasablancaPrayerSchedule.prayers
        assertEquals(6, prayers.size)

        val fajr = prayers[0]
        assertEquals("05:48", fajr.time24)
        val asr = prayers[3]
        assertEquals("16:42", asr.time24)

        // Mock morning time: 10:00 AM -> next prayer must be Dhuhr at 13:28
        val mockCalendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        val nextPrayerInfo = CasablancaPrayerSchedule.calculateNextPrayer(mockCalendar)
        assertEquals("13:28", nextPrayerInfo.prayer.time24)
        assertEquals(3L, nextPrayerInfo.remainingHours)
        assertEquals(28L, nextPrayerInfo.remainingMinutes)
        assertFalse(nextPrayerInfo.isTomorrow)
        assertFalse(nextPrayerInfo.isPostAdhanGrace)

        // 5 minutes after Asr (16:42 -> 16:47): stays on Asr with post-Adhan red grace and "قبل 5 دقائق"
        val fiveMinAfterAsr = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 16)
            set(Calendar.MINUTE, 47)
            set(Calendar.SECOND, 12)
        }
        val grace5m = CasablancaPrayerSchedule.calculateNextPrayer(fiveMinAfterAsr)
        assertTrue(grace5m.isPostAdhanGrace)
        assertEquals(4, grace5m.prayer.id)
        assertEquals("16:42", grace5m.prayer.time24)
        assertEquals(5L, grace5m.postAdhanElapsedMinutes)
        assertEquals("05:12", grace5m.postAdhanMmSs)
        assertEquals("قبل 5 دقائق", PrayerTimesCalculator.formatPostAdhanElapsedLabel(AppLanguage.ARABIC, grace5m.postAdhanElapsedSeconds))
        assertTrue(grace5m.progressFraction in 0.16f..0.19f)
        assertEquals(PrayerStatus.RECENT_ADHAN, PrayerTimesCalculator.getPrayerStatus(asr, grace5m.prayer, false, fiveMinAfterAsr, grace5m.isPostAdhanGrace))

        // 25 minutes after Asr (16:42 -> 17:07): still shows Asr "قبل 25 دقيقة" and reaches ~83% of the 30-min red bar
        val twentyFiveMinAfterAsr = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 17)
            set(Calendar.MINUTE, 7)
            set(Calendar.SECOND, 0)
        }
        val grace25m = CasablancaPrayerSchedule.calculateNextPrayer(twentyFiveMinAfterAsr)
        assertTrue(grace25m.isPostAdhanGrace)
        assertEquals(4, grace25m.prayer.id)
        assertEquals("قبل 25 دقيقة", PrayerTimesCalculator.formatPostAdhanElapsedLabel(AppLanguage.ARABIC, grace25m.postAdhanElapsedSeconds))
        assertTrue(grace25m.progressFraction in 0.82f..0.85f)

        // At 30 minutes after Asr (17:12): transitions cleanly to Maghrib (19:15)
        val thirtyMinAfterAsr = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 17)
            set(Calendar.MINUTE, 12)
            set(Calendar.SECOND, 0)
        }
        val afterGrace = CasablancaPrayerSchedule.calculateNextPrayer(thirtyMinAfterAsr)
        assertFalse(afterGrace.isPostAdhanGrace)
        assertEquals(5, afterGrace.prayer.id)
        assertEquals("19:15", afterGrace.prayer.time24)
        assertEquals(PrayerStatus.PASSED, PrayerTimesCalculator.getPrayerStatus(asr, afterGrace.prayer, false, thirtyMinAfterAsr, afterGrace.isPostAdhanGrace))

        // Sunrise (07:12 -> 07:20) is non-obligatory and must NOT hold a 30-min red state
        val afterSunrise = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 20)
            set(Calendar.SECOND, 0)
        }
        val nextAfterSunrise = CasablancaPrayerSchedule.calculateNextPrayer(afterSunrise)
        assertFalse(nextAfterSunrise.isPostAdhanGrace)
        assertEquals(3, nextAfterSunrise.prayer.id)
    }

    @Test
    fun `verify global theme and language state switching`() {
        val state = AppState()
        assertEquals(AppLanguage.ARABIC, state.language)
        assertEquals(AppThemeMode.SYSTEM, state.themeMode)

        state.setLanguage(AppLanguage.FRENCH)
        assertEquals(AppLanguage.FRENCH, state.language)
        assertFalse(state.language.isRtl)

        state.setThemeMode(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, state.themeMode)
    }

    @Test
    fun `verify friday reminder translations and preference persistence`() {
        val fridayKeys = listOf(
            StringKey.FRIDAY_REMINDERS_TITLE,
            StringKey.FRIDAY_REMINDERS_DESC,
            StringKey.FRIDAY_REMINDERS_PERMISSION_NEEDED,
            StringKey.FRIDAY_REMINDERS_ALLOW_BTN,
            StringKey.FRIDAY_TODAY_BADGE,
            StringKey.FRIDAY_NOTIF_KAHF_TITLE,
            StringKey.FRIDAY_NOTIF_KAHF_BODY,
            StringKey.FRIDAY_NOTIF_SALAWAT_TITLE,
            StringKey.FRIDAY_NOTIF_SALAWAT_BODY,
            StringKey.FRIDAY_CHANNEL_NAME
        )
        for (lang in AppLanguage.entries) {
            for (key in fridayKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val initialState = AppState.fromContext(context)
        assertTrue(initialState.fridayRemindersEnabled)

        initialState.setFridayRemindersEnabled(false)
        assertFalse(AppState.fromContext(context).fridayRemindersEnabled)
    }

    @Test
    fun `verify authentic 4-event friday sunnah schedule, thursday suppression, deduplication, and alarm arming`() {
        val fridayMorning = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 13, 6, 0, 0) // Friday 06:00
            set(Calendar.MILLISECOND, 0)
        }
        val thursdayCal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 12, 10, 0, 0) // Thursday
            set(Calendar.MILLISECOND, 0)
        }
        assertTrue(FridayReminderScheduler.isFriday(fridayMorning))
        assertFalse(FridayReminderScheduler.isFriday(thursdayCal))

        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        app.getSharedPreferences("noor_friday_reminders_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        val events = FridayReminderScheduler.computeFridaySunnahSchedule(app, fridayMorning)
        assertEquals(4, events.size)
        assertEquals(
            listOf(
                FridaySunnahEvent.MORNING_KAHF,
                FridaySunnahEvent.PRE_JUMUAH_PREP,
                FridaySunnahEvent.FRIDAY_SALAWAT,
                FridaySunnahEvent.LAST_HOUR_DUA
            ),
            events.map { it.event }
        )
        for (i in 0 until events.size - 1) {
            assertTrue(events[i].triggerAtMillis < events[i + 1].triggerAtMillis)
        }
        assertEquals(18, FridaySunnahEvent.MORNING_KAHF.surahToOpen)

        // Should NOT fire on Thursday
        assertFalse(
            FridayReminderScheduler.handleFridayEventFired(
                context = app,
                event = FridaySunnahEvent.MORNING_KAHF,
                calendar = thursdayCal
            )
        )

        // Schedule arms all 4 Friday alarms via AlarmManager
        FridayReminderScheduler.scheduleFridayReminders(app, fridayMorning)
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        assertEquals(4, shadowAlarmManager.scheduledAlarms.size)

        val nextTrigger = FridayReminderScheduler.getNextTriggerMillis(app, fridayMorning)
        assertEquals(events.first().triggerAtMillis, nextTrigger)

        // Fire MORNING_KAHF on Friday
        val kahfCal = (fridayMorning.clone() as Calendar).apply {
            timeInMillis = events[0].triggerAtMillis
        }
        assertTrue(
            FridayReminderScheduler.handleFridayEventFired(
                context = app,
                event = FridaySunnahEvent.MORNING_KAHF,
                dateKey = events[0].dateKey,
                calendar = kahfCal
            )
        )
        // Duplicate fire for the same Friday dateKey must be suppressed
        assertFalse(
            FridayReminderScheduler.handleFridayEventFired(
                context = app,
                event = FridaySunnahEvent.MORNING_KAHF,
                dateKey = events[0].dateKey,
                calendar = kahfCal
            )
        )

        // Next distinct Sunnah event fires cleanly
        val prepCal = (fridayMorning.clone() as Calendar).apply {
            timeInMillis = events[1].triggerAtMillis
        }
        assertTrue(
            FridayReminderScheduler.handleFridayEventFired(
                context = app,
                event = FridaySunnahEvent.PRE_JUMUAH_PREP,
                dateKey = events[1].dateKey,
                calendar = prepCal
            )
        )

        val notificationManager =
            app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNotifications = Shadows.shadowOf(notificationManager).allNotifications
        assertEquals(2, shadowNotifications.size)
        val kahfContentIntent = shadowNotifications.first().contentIntent
        val kahfLaunchIntent = Shadows.shadowOf(kahfContentIntent).savedIntent
        assertEquals(18, kahfLaunchIntent.getIntExtra(FridayReminderScheduler.EXTRA_OPEN_SURAH_NUMBER, -1))
    }

    @Test
    fun `verify astronomical prayer calculation, qibla bearing, and location state`() {
        val dateCal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 13, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val casablanca = PrayerTimesCalculator.calculateSchedule(
            latitude = 33.5731,
            longitude = -7.5898,
            cityName = "الدار البيضاء، المغرب",
            methodId = 21,
            asrHanafi = false,
            language = AppLanguage.ARABIC,
            calendar = dateCal,
            timeZone = TimeZone.getTimeZone("Africa/Casablanca")
        )

        assertEquals(6, casablanca.prayers.size)
        for (i in 0 until casablanca.prayers.size - 1) {
            assertTrue(casablanca.prayers[i].totalSecondsOfDay < casablanca.prayers[i + 1].totalSecondsOfDay)
        }
        // Casablanca Qibla bearing is ~94 degrees (East-Southeast), distance ~4800 km
        assertTrue(casablanca.qiblaBearingDegrees in 90.0..98.0)
        assertTrue(casablanca.distanceToMeccaKm in 4500.0..5100.0)
        assertTrue(casablanca.hijriDateText.isNotBlank())

        // Paris calculation & method recommendation
        assertEquals(12, PrayerCalculationMethods.recommendMethodForCoordinates(48.8566, 2.3522, "France"))
        assertEquals(21, PrayerCalculationMethods.recommendMethodForCoordinates(33.5731, -7.5898, "Morocco"))
        assertEquals(4, PrayerCalculationMethods.recommendMethodForCoordinates(21.4225, 39.8262, "Saudi Arabia"))

        // Location & method persistence
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        assertFalse(state.hasUserSetLocation)
        state.setUserLocation(48.8566, 2.3522, "Paris, France", isGps = true, recommendedMethodId = 12)
        state.setAsrHanafi(true)

        val restored = AppState.fromContext(context)
        assertTrue(restored.hasUserSetLocation)
        assertTrue(restored.isGpsLocation)
        assertEquals("Paris, France", restored.userCityName)
        assertEquals(12, restored.calculationMethodId)
        assertTrue(restored.asrHanafi)
        assertEquals(48.8566, restored.userLatitude, 0.0001)
    }

    @Test
    fun `verify notification deep link intent navigation`() {
        val state = AppState()

        val kahfIntent = Intent().apply {
            putExtra(FridayReminderScheduler.EXTRA_TARGET_SCREEN, AppScreen.QURAN.name)
            putExtra(FridayReminderScheduler.EXTRA_OPEN_SURAH_NUMBER, 18)
        }
        applyNavigationIntent(kahfIntent, state)
        assertEquals(AppScreen.QURAN, state.currentScreen)
        assertEquals(18, state.requestedSurahToOpen)

        val salawatIntent = Intent().apply {
            putExtra(FridayReminderScheduler.EXTRA_TARGET_SCREEN, AppScreen.SEBHA.name)
        }
        applyNavigationIntent(salawatIntent, state)
        assertEquals(AppScreen.SEBHA, state.currentScreen)
    }

    @Test
    fun `verify qibla math, circular smoothing, declination, and translations`() {
        assertEquals(0f, QiblaMath.normalizeDegrees(360f), 0.001f)
        assertEquals(350f, QiblaMath.normalizeDegrees(-10f), 0.001f)

        // Shortest turn across 0/360 boundary
        assertEquals(20f, QiblaMath.shortestSignedAngleDelta(350f, 10f), 0.001f)
        assertEquals(-20f, QiblaMath.shortestSignedAngleDelta(10f, 350f), 0.001f)

        // Circular smoothing crosses 359 -> 1 without jumping backwards via 180
        val smoothed = QiblaMath.smoothCircularAngle(currentDeg = 358f, targetDeg = 2f, alpha = 0.5f)
        assertEquals(0f, smoothed, 0.01f)

        assertEquals("E", QiblaMath.cardinalDirectionLabel(90.0))
        assertEquals("ESE", QiblaMath.cardinalDirectionLabel(110.0))
        assertEquals("N", QiblaMath.cardinalDirectionLabel(359.0))

        // Alignment window check
        val alignedReading = QiblaCompassReading(
            hasSensor = true,
            trueHeadingDeg = 93.0f,
            qiblaBearingDeg = 94.5,
            distanceToMeccaKm = 4800.0,
            declinationDeg = -0.5f,
            sensorAccuracy = 3
        )
        assertTrue(alignedReading.isAligned)
        assertEquals(1.5f, alignedReading.signedTurnDeltaDeg, 0.01f)

        val unalignedReading = alignedReading.copy(trueHeadingDeg = 70.0f)
        assertFalse(unalignedReading.isAligned)
        assertEquals(24.5f, unalignedReading.signedTurnDeltaDeg, 0.01f)

        // Verify Qibla screen metadata & translations
        assertFalse(AppScreen.QIBLA.showInBottomBar)
        val qiblaKeys = listOf(
            StringKey.NAV_QIBLA,
            StringKey.TITLE_QIBLA,
            StringKey.SUBTITLE_QIBLA,
            StringKey.OPEN_QIBLA_FINDER,
            StringKey.QIBLA_ALIGNED_STATUS,
            StringKey.QIBLA_TURN_RIGHT,
            StringKey.QIBLA_TURN_LEFT,
            StringKey.QIBLA_DEVICE_HEADING,
            StringKey.QIBLA_MAGNETIC_DECLINATION,
            StringKey.QIBLA_CALIBRATION_HIGH,
            StringKey.QIBLA_CALIBRATION_LOW_TIP,
            StringKey.QIBLA_NO_SENSOR_TITLE
        )
        for (lang in AppLanguage.entries) {
            for (key in qiblaKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify location permission handling and Play Services coordinator states`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
        assertFalse(PlayServicesLocationHelper.hasLocationPermission(app))

        var launchCount = 0
        val state = AppState()
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        val coordinator = LocationCoordinator(
            context = app,
            appState = state,
            scope = scope,
            onLaunchPermissionRequest = { launchCount++ },
            onNoSignalFallback = {}
        )
        assertEquals(LocationPermissionState.NOT_REQUESTED, coordinator.permissionState)

        // Requesting while denied launches system permission prompt
        coordinator.requestDetectLocation()
        assertEquals(1, launchCount)

        // Simulating permission grant transitions cleanly to GRANTED
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        assertTrue(PlayServicesLocationHelper.hasLocationPermission(app))
        coordinator.onPermissionResult(granted = true, language = AppLanguage.ENGLISH)
        assertEquals(LocationPermissionState.GRANTED, coordinator.permissionState)

        // Simulating permanent denial transitions to DENIED_PERMANENTLY
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        coordinator.onPermissionResult(granted = false, language = AppLanguage.ENGLISH)
        assertEquals(LocationPermissionState.DENIED_PERMANENTLY, coordinator.permissionState)

        for (lang in AppLanguage.entries) {
            assertTrue(StringKey.LOCATION_RATIONALE_MSG.resolve(lang).isNotBlank())
            assertTrue(StringKey.LOCATION_OPEN_SETTINGS.resolve(lang).isNotBlank())
        }
    }

    @Test
    fun `verify authentic hadith of the day repository, daily rotation, and multilingual resolution`() {
        val all = HadithRepository.authenticHadiths
        assertTrue(all.size >= 30)
        assertEquals(all.size, all.map { it.id }.distinct().size)

        for (hadith in all) {
            for (lang in AppLanguage.entries) {
                assertTrue(hadith.text(lang).isNotBlank())
                assertTrue(hadith.narrator(lang).isNotBlank())
                assertTrue(hadith.source(lang).isNotBlank())
                assertTrue(hadith.grade(lang).isNotBlank())
                assertTrue(hadith.topic(lang).isNotBlank())
                assertTrue(hadith.formatForSharing(lang).contains(hadith.text(lang)))
            }
        }

        // Same day at different hours must return the same Hadith
        val morning = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 13, 6, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val night = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 13, 23, 45, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayHadith = HadithRepository.getHadithOfTheDay(morning)
        assertEquals(todayHadith.id, HadithRepository.getHadithOfTheDay(night).id)

        // Consecutive days must rotate to different Hadiths cleanly (including across year boundary)
        val seenIds = mutableSetOf<Int>()
        for (offset in 0 until all.size) {
            val day = (morning.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }
            seenIds.add(HadithRepository.getHadithOfTheDay(day).id)
        }
        assertEquals(all.size, seenIds.size)

        // Year boundary test: Dec 31 -> Jan 1 produces distinct consecutive Hadiths
        val dec31 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 31, 12, 0, 0) }
        val jan1 = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 1, 12, 0, 0) }
        assertTrue(
            HadithRepository.getHadithOfTheDay(dec31).id != HadithRepository.getHadithOfTheDay(jan1).id
        )

        // Verify all new Hadith of the Day UI keys resolve across AR/EN/FR
        val hadithKeys = listOf(
            StringKey.HADITH_OF_THE_DAY,
            StringKey.HADITH_DAILY_BADGE,
            StringKey.HADITH_SHOW_ARABIC,
            StringKey.HADITH_HIDE_ARABIC,
            StringKey.HADITH_NARRATOR_LABEL,
            StringKey.HADITH_SOURCE_LABEL,
            StringKey.SHARE_TEXT
        )
        for (lang in AppLanguage.entries) {
            for (key in hadithKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify digital sebha 33-count milestone vibration feedback and phrases`() {
        assertFalse(SebhaVibrationHelper.isThirtyThreeMilestone(0))
        assertFalse(SebhaVibrationHelper.isThirtyThreeMilestone(1))
        assertFalse(SebhaVibrationHelper.isThirtyThreeMilestone(32))
        assertTrue(SebhaVibrationHelper.isThirtyThreeMilestone(33))
        assertFalse(SebhaVibrationHelper.isThirtyThreeMilestone(34))
        assertTrue(SebhaVibrationHelper.isThirtyThreeMilestone(66))
        assertTrue(SebhaVibrationHelper.isThirtyThreeMilestone(99))

        assertTrue(SebhaPhrases.list.size >= 7)
        for (phrase in SebhaPhrases.list) {
            assertTrue(phrase.arabic.isNotBlank())
            for (lang in AppLanguage.entries) {
                assertTrue(phrase.subtitle(lang).isNotBlank())
            }
        }

        val app = ApplicationProvider.getApplicationContext<Application>()
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val shadowVibrator = Shadows.shadowOf(vibrator)
        shadowVibrator.setHasVibrator(true)

        val state = AppState()
        for (step in 1..32) {
            state.incrementTasbih()
            assertFalse(SebhaVibrationHelper.vibrateEvery33Counts(app, state.tasbihCount))
            assertFalse(shadowVibrator.isVibrating)
        }

        // 33rd count triggers hardware vibration
        state.incrementTasbih()
        assertEquals(33, state.tasbihCount)
        assertTrue(SebhaVibrationHelper.vibrateEvery33Counts(app, state.tasbihCount))
        assertTrue(shadowVibrator.isVibrating)

        // Verify FAB strings exist in all 3 languages
        val fabKeys = listOf(
            StringKey.SEBHA_FAB_MILESTONE_33,
            StringKey.SEBHA_QUICK_COUNTER,
            StringKey.SEBHA_OPEN_FULL
        )
        for (lang in AppLanguage.entries) {
            for (key in fabKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify quran bookmarking persistence, validation, resume navigation, and translations`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        assertEquals(null, state.quranBookmark)

        // Invalid surah/ayah values must be ignored
        state.saveQuranBookmark(0, 1)
        state.saveQuranBookmark(115, 1)
        state.saveQuranBookmark(2, 0)
        assertEquals(null, state.quranBookmark)

        // Save valid Surah & Ayah bookmark (Al-Baqarah 2:255 - Ayat Al-Kursi)
        state.saveQuranBookmark(2, 255, timestampMillis = 123456789L)
        val saved = state.quranBookmark
        assertNotNull(saved)
        assertEquals(2, saved?.surahNumber)
        assertEquals(255, saved?.ayahNumber)
        assertEquals(123456789L, saved?.timestampMillis)

        // Restores across new AppState instance (process restart)
        val restored = AppState.fromContext(context)
        assertNotNull(restored.quranBookmark)
        assertEquals(2, restored.quranBookmark?.surahNumber)
        assertEquals(255, restored.quranBookmark?.ayahNumber)

        // Resume triggers navigation to Quran screen & targets both Surah and Ayah
        assertTrue(restored.resumeQuranBookmark())
        assertEquals(AppScreen.QURAN, restored.currentScreen)
        assertEquals(2, restored.requestedSurahToOpen)
        assertEquals(255, restored.requestedAyahToScroll)

        // Clear removes persisted bookmark
        restored.clearQuranBookmark()
        assertEquals(null, restored.quranBookmark)
        assertEquals(null, AppState.fromContext(context).quranBookmark)

        // Verify all new bookmarking localization keys across AR/EN/FR
        val bookmarkKeys = listOf(
            StringKey.QURAN_RESUME_TITLE,
            StringKey.QURAN_RESUME_BTN,
            StringKey.QURAN_BOOKMARK_AYAH,
            StringKey.QURAN_BOOKMARKED_AYAH,
            StringKey.QURAN_BOOKMARK_SAVED_TOAST,
            StringKey.QURAN_BOOKMARK_CLEARED_TOAST,
            StringKey.QURAN_BOOKMARK_CLEAR,
            StringKey.AYAH_LABEL
        )
        for (lang in AppLanguage.entries) {
            for (key in bookmarkKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify gregorian to hijri converter accuracy, occasions, and translations`() {
        // 2026-11-13 (Friday) -> Jumada al-Akhirah 1448 AH (Tabular civil calculation: 2 Jumada al-Akhirah 1448)
        val nov13 = HijriCalendarConverter.gregorianToHijri(2026, 11, 13)
        assertEquals(1448, nov13.hijriYear)
        assertEquals(6, nov13.hijriMonth)
        assertEquals(2, nov13.hijriDay)
        assertEquals("الجمعة", nov13.weekday(AppLanguage.ARABIC))
        assertEquals("Friday", nov13.weekday(AppLanguage.ENGLISH))
        assertEquals("Vendredi", nov13.weekday(AppLanguage.FRENCH))
        assertTrue(nov13.formattedHijri(AppLanguage.ARABIC).contains("1448"))
        assertTrue(nov13.formattedGregorian(AppLanguage.ENGLISH).contains("13 Nov 2026"))

        // Stepping +1 day advances Hijri day cleanly
        val nov14 = HijriCalendarConverter.gregorianToHijri(2026, 11, 14)
        assertEquals(3, nov14.hijriDay)
        assertEquals(6, nov14.hijriMonth)

        // Leap day handling & month clamping
        val leap = HijriCalendarConverter.gregorianToHijri(2024, 2, 29)
        assertEquals(29, leap.gregorianDay)
        assertTrue(leap.hijriYear == 1445 && leap.hijriMonth == 8)

        // White Days occasion detection (13th, 14th, 15th of Hijri month: 2026-11-24 is 13 Jumada al-Akhirah 1448)
        val whiteDay = HijriCalendarConverter.gregorianToHijri(2026, 11, 24)
        assertEquals(13, whiteDay.hijriDay)
        assertNotNull(whiteDay.occasion(AppLanguage.ARABIC))
        assertNotNull(whiteDay.occasion(AppLanguage.ENGLISH))
        assertNotNull(whiteDay.occasion(AppLanguage.FRENCH))

        // Verify all new Hijri converter localization keys across AR/EN/FR
        val hijriKeys = listOf(
            StringKey.HIJRI_CONVERTER_TITLE,
            StringKey.HIJRI_GREGORIAN_LABEL,
            StringKey.HIJRI_ISLAMIC_LABEL,
            StringKey.HIJRI_PICK_DATE,
            StringKey.HIJRI_TODAY,
            StringKey.HIJRI_PREV_DAY,
            StringKey.HIJRI_NEXT_DAY,
            StringKey.OK_ACTION,
            StringKey.CANCEL_ACTION
        )
        for (lang in AppLanguage.entries) {
            for (key in hijriKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify daily prayer notification scheduling, location updates, alarm firing, deduplication, and boot receiver`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        app.getSharedPreferences("noor_prayer_notif_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("noor_prayer_cache_v1", Context.MODE_PRIVATE).edit().clear().commit()

        val state = AppState.fromContext(app)
        state.setLanguage(AppLanguage.ENGLISH)
        state.setUserLocation(
            latitude = 33.5731,
            longitude = -7.5898,
            cityName = "Casablanca, Morocco",
            isGps = true,
            recommendedMethodId = 21
        )
        assertTrue(state.prayerNotificationsEnabled)
        assertEquals(setOf(1, 3, 4, 5, 6), state.enabledPrayerIds)

        // Mid-day at 14:30 in Casablanca -> Fajr(1) & Dhuhr(3) roll to tomorrow; Asr(4), Maghrib(5), Isha(6) are today
        val casaTimeZone = TimeZone.getTimeZone("Africa/Casablanca")
        val afternoon = Calendar.getInstance(casaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 13, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val casablancaAlarms = PrayerNotificationScheduler.rescheduleAllPrayers(app, afternoon)
        assertEquals(5, casablancaAlarms.size)
        assertFalse(casablancaAlarms.any { it.prayerId == 2 }) // Sunrise excluded
        assertTrue(casablancaAlarms.all { it.triggerAtMillis > afternoon.timeInMillis })
        assertEquals(listOf(4, 5, 6), casablancaAlarms.filter { !it.isTomorrow }.map { it.prayerId })
        assertEquals(listOf(1, 3), casablancaAlarms.filter { it.isTomorrow }.map { it.prayerId })

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        // 5 Adhan alarms + 5 Pre-prayer reminder alarms (enabled by default at 5 min) = 10 scheduled alarms
        assertEquals(10, shadowAlarmManager.scheduledAlarms.size)

        // Changing location to Paris updates city name, method, and scheduled trigger times
        state.setUserLocation(
            latitude = 48.8566,
            longitude = 2.3522,
            cityName = "Paris, France",
            isGps = false,
            recommendedMethodId = 12
        )
        val parisAlarms = PrayerNotificationScheduler.rescheduleAllPrayers(app, afternoon)
        assertEquals(5, parisAlarms.size)
        assertTrue(parisAlarms.all { it.cityName == "Paris, France" })
        val casaMaghrib = casablancaAlarms.first { it.prayerId == 5 }
        val parisMaghrib = parisAlarms.first { it.prayerId == 5 }
        assertTrue(casaMaghrib.formattedTime24 != parisMaghrib.formattedTime24)

        // Verify Pre-Prayer reminder timing (< 5 minutes -> triggers 4m59s before Adhan)
        val preAlarms5m = PrayerNotificationScheduler.computeUpcomingPrePrayerAlarms(app, nowCalendar = afternoon)
        assertEquals(5, preAlarms5m.size)
        val asrAlarm = parisAlarms.first { it.prayerId == 4 }
        val asrPre5m = preAlarms5m.first { it.prayerId == 4 }
        assertEquals(5, asrPre5m.leadMinutes)
        assertEquals(asrAlarm.triggerAtMillis - 5 * 60_000L + 1_000L, asrPre5m.triggerAtMillis)

        // Firing pre-prayer reminder for Asr in Arabic verifies natural grammar and NO city name
        state.setLanguage(AppLanguage.ARABIC)
        val receiver = PrayerAlarmReceiver()
        val preIntent = Intent(app, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 4)
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_DATE_KEY, asrPre5m.dateKey)
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_TIME_STR, asrPre5m.formattedTime24)
            putExtra(PrayerNotificationScheduler.EXTRA_IS_PRE_REMINDER, true)
            putExtra(PrayerNotificationScheduler.EXTRA_PRE_MINUTES, 5)
        }
        receiver.onReceive(app, preIntent)
        val notificationManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val prePosted = Shadows.shadowOf(notificationManager).allNotifications
        assertEquals(1, prePosted.size)
        val preTitle = prePosted.first().extras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString().orEmpty()
        assertTrue(preTitle.contains("تبقت أقل من 5 دقائق"))
        assertTrue(preTitle.contains("العصر"))
        assertFalse(preTitle.contains("Paris"))

        // Duplicate pre-prayer fire for same date & leadMinutes is suppressed
        assertFalse(
            PrayerNotificationScheduler.handlePrePrayerAlarmFired(
                context = app,
                prayerId = 4,
                dateKey = asrPre5m.dateKey,
                prayerTimeStr = asrPre5m.formattedTime24,
                leadMinutes = 5,
                nowCalendar = afternoon
            )
        )

        // Verify Arabic 1, 2, 6, 10 minute formatting
        assertEquals("تبقت أقل من دقيقة واحدة عن صلاة العشاء", PrayerNotificationScheduler.formatPrePrayerMessage(AppLanguage.ARABIC, "العشاء", 1))
        assertEquals("تبقت أقل من دقيقتين عن صلاة العشاء", PrayerNotificationScheduler.formatPrePrayerMessage(AppLanguage.ARABIC, "العشاء", 2))
        assertEquals("تبقت أقل من 6 دقائق عن صلاة المغرب", PrayerNotificationScheduler.formatPrePrayerMessage(AppLanguage.ARABIC, "المغرب", 6))
        assertEquals("تبقت أقل من 10 دقائق عن صلاة الفجر", PrayerNotificationScheduler.formatPrePrayerMessage(AppLanguage.ARABIC, "الفجر", 10))

        // Custom pre-prayer minutes (e.g. 10 min) persists and shifts alarm trigger
        state.setPrePrayerReminderMinutes(10)
        assertEquals(10, AppState.fromContext(app).prePrayerReminderMinutes)
        val preAlarms10m = PrayerNotificationScheduler.computeUpcomingPrePrayerAlarms(app, nowCalendar = afternoon)
        val maghribAdhan = parisAlarms.first { it.prayerId == 5 }
        val maghribPre10m = preAlarms10m.first { it.prayerId == 5 }
        assertEquals(maghribAdhan.triggerAtMillis - 10 * 60_000L + 1_000L, maghribPre10m.triggerAtMillis)

        // Turning off pre-prayer reminder removes pre-prayer alarms while keeping the 5 Adhan alarms
        state.setPrePrayerReminderEnabled(false)
        assertFalse(AppState.fromContext(app).prePrayerReminderEnabled)
        PrayerNotificationScheduler.rescheduleAllPrayers(app, afternoon)
        assertEquals(5, shadowAlarmManager.scheduledAlarms.size)
        assertTrue(PrayerNotificationScheduler.computeUpcomingPrePrayerAlarms(app, nowCalendar = afternoon).isEmpty())

        // Re-enable pre-prayer reminder in English and fire Adhan alarm for Asr (4):
        // verifies clean city-free Adhan notification ("It is time for Adhan: Asr"),
        // dismisses pre-prayer notification, and deduplicates repeat fire.
        state.setLanguage(AppLanguage.ENGLISH)
        val asrNow = (afternoon.clone() as Calendar).apply { timeInMillis = asrAlarm.triggerAtMillis }
        val fireIntent = Intent(app, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 4)
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_DATE_KEY, asrAlarm.dateKey)
            putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_TIME_STR, asrAlarm.formattedTime24)
            putExtra(PrayerNotificationScheduler.EXTRA_CITY_NAME, asrAlarm.cityName)
        }
        receiver.onReceive(app, fireIntent)

        val postedAfterAdhan = Shadows.shadowOf(notificationManager).allNotifications
        val adhanNotif = Shadows.shadowOf(notificationManager).getNotification(PrayerNotificationScheduler.REQUEST_CODE_BASE + 4)
        assertNotNull(adhanNotif)
        // Pre-prayer notification for Asr was dismissed on Adhan arrival
        assertTrue(Shadows.shadowOf(notificationManager).getNotification(PrayerNotificationScheduler.PRE_REQUEST_CODE_BASE + 4) == null)
        val notifExtras = adhanNotif.extras
        val title = notifExtras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = notifExtras.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString().orEmpty()
        assertTrue(title.contains("Asr"))
        assertFalse(title.contains("Paris"))
        assertFalse(text.contains("Paris"))
        assertEquals("", text)
        val activeCountBeforeDup = postedAfterAdhan.size

        // Second duplicate fire on same day & minute is suppressed
        assertFalse(
            PrayerNotificationScheduler.handleAlarmFired(
                context = app,
                prayerId = 4,
                dateKey = asrAlarm.dateKey,
                prayerTimeStr = asrAlarm.formattedTime24,
                cityName = asrAlarm.cityName,
                nowCalendar = asrNow
            )
        )
        assertEquals(activeCountBeforeDup, Shadows.shadowOf(notificationManager).allNotifications.size)

        // Selective per-prayer toggle persists and removes prayer from scheduled list
        state.togglePrayerNotification(3, false) // disable Dhuhr
        val restored = AppState.fromContext(app)
        assertFalse(3 in restored.enabledPrayerIds)
        val filteredAlarms = PrayerNotificationScheduler.computeUpcomingPrayerAlarms(app, nowCalendar = afternoon)
        assertEquals(4, filteredAlarms.size)
        assertFalse(filteredAlarms.any { it.prayerId == 3 })

        // Master switch off cancels all alarms (both Adhan & pre-prayer)
        state.setPrayerNotificationsEnabled(false)
        assertEquals(0, PrayerNotificationScheduler.rescheduleAllPrayers(app, afternoon).size)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)

        // Re-enable and verify Boot / Timezone receiver re-arms the 4 enabled prayer alarms + 4 pre-prayer alarms
        state.setPrayerNotificationsEnabled(true)
        state.setPrePrayerReminderEnabled(true)
        PrayerBootAndTimeReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
        @Suppress("DEPRECATION")
        val prayerAlarmIntents = shadowAlarmManager.scheduledAlarms
            .mapNotNull { alarm -> Shadows.shadowOf(alarm.operation).savedIntent }
            .filter { it.getIntExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, -1) > 0 }
        val armedAdhanIds = prayerAlarmIntents
            .filter { !it.getBooleanExtra(PrayerNotificationScheduler.EXTRA_IS_PRE_REMINDER, false) }
            .map { it.getIntExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, -1) }
            .toSet()
        val armedPreIds = prayerAlarmIntents
            .filter { it.getBooleanExtra(PrayerNotificationScheduler.EXTRA_IS_PRE_REMINDER, false) }
            .map { it.getIntExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, -1) }
            .toSet()
        assertEquals(setOf(1, 4, 5, 6), armedAdhanIds)
        assertEquals(setOf(1, 4, 5, 6), armedPreIds)
        assertEquals(8, prayerAlarmIntents.size)

        // Verify all prayer alert localization keys across AR/EN/FR
        val alertKeys = listOf(
            StringKey.PRAYER_ALERTS_TITLE,
            StringKey.PRAYER_ALERTS_DESC,
            StringKey.PRAYER_ALERTS_CHANNEL_NAME,
            StringKey.PRAYER_ALERTS_ACTIVE_NEXT,
            StringKey.PRAYER_ALERTS_PAUSED,
            StringKey.PRAYER_ALERTS_NO_PRAYERS_SELECTED,
            StringKey.PRAYER_ALERTS_PERMISSION_NEEDED,
            StringKey.PRAYER_ALERTS_EXACT_ALARM_HINT,
            StringKey.PRAYER_ALERTS_EXACT_ALARM_BTN,
            StringKey.PRAYER_ALERTS_ENABLE_FOR,
            StringKey.PRAYER_ALERTS_DISABLE_FOR,
            StringKey.PRAYER_NOTIF_TIME_PREFIX,
            StringKey.PRAYER_NOTIF_CALL_TO_PRAYER,
            StringKey.PRAYER_NOTIF_ADHAN_ONLY_PREFIX,
            StringKey.PRE_PRAYER_REMINDER_TITLE,
            StringKey.PRE_PRAYER_REMINDER_DESC,
            StringKey.PRE_PRAYER_MINUTES_UNIT,
            StringKey.PRE_PRAYER_CUSTOM_TITLE,
            StringKey.PRE_PRAYER_CUSTOM_HINT,
            StringKey.PRE_PRAYER_CUSTOM_BTN,
            StringKey.PRE_PRAYER_CHANNEL_NAME
        )
        for (lang in AppLanguage.entries) {
            for (key in alertKeys) {
                val resolvedStr = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolvedStr.isNotBlank() && resolvedStr != key.name)
            }
        }
    }

    @Test
    fun `verify all 114 surahs load offline with tafsir, single surah search, and 20-ayah pagination`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Every one of all 114 Surahs is bundled offline in assets/quran
        for (surahNum in 1..114) {
            assertTrue(
                "Surah $surahNum must be offline-ready",
                QuranRepository.isSurahCachedOffline(context, surahNum)
            )
        }

        // Load Surah Al-Baqarah (286 ayahs) completely offline
        val baqarahMeta = QuranRepository.curatedSurahs.first { it.number == 2 }
        val baqarahState = QuranRepository.loadSurahAyahs(context, baqarahMeta)
        assertTrue(baqarahState is SurahLoadState.Success)
        val baqarahSuccess = baqarahState as SurahLoadState.Success
        assertTrue(baqarahSuccess.isOfflineCached)
        assertEquals(286, baqarahSuccess.ayahs.size)

        val baqarahAyah1 = baqarahSuccess.ayahs.first()
        assertEquals(1, baqarahAyah1.ayahNumber)
        // Leading Bismillah was cleanly stripped from Al-Baqarah 2:1
        assertFalse(baqarahAyah1.arabicText.startsWith("بِسْمِ"))
        assertTrue(baqarahAyah1.tafsirText.isNotBlank())

        // Single-Surah word search finds words within the opened Surah only
        val kursiInBaqarah = QuranRepository.searchAyahsInSurah(baqarahSuccess.ayahs, "القيوم")
        assertTrue(kursiInBaqarah.any { it.surahNumber == 2 && it.ayahNumber == 255 })
        assertTrue(kursiInBaqarah.all { it.surahNumber == 2 })

        // Single-Surah numeric search jumps directly to the matching verse number
        val ayah255Match = QuranRepository.searchAyahsInSurah(baqarahSuccess.ayahs, "255")
        assertEquals(listOf(255), ayah255Match.map { it.ayahNumber })

        // Offline Tafsir resolution even when ayah passed without inline tafsirText
        val tafsirNoInline = QuranRepository.loadAyahTafsir(
            context,
            baqarahSuccess.ayahs[254].copy(tafsirText = "")
        )
        assertTrue(tafsirNoInline is TafsirLoadState.Success)
        assertTrue((tafsirNoInline as TafsirLoadState.Success).text.isNotBlank())

        // Load Al-Kahf (18) & At-Tawbah (9, no Bismillah) & Al-Mulk (67) offline
        val kahfMeta = QuranRepository.curatedSurahs.first { it.number == 18 }
        val kahfState = QuranRepository.loadSurahAyahs(context, kahfMeta) as SurahLoadState.Success
        assertEquals(110, kahfState.ayahs.size)
        assertTrue(kahfState.ayahs.all { it.tafsirText.isNotBlank() })

        val tawbahMeta = QuranRepository.curatedSurahs.first { it.number == 9 }
        val tawbahState = QuranRepository.loadSurahAyahs(context, tawbahMeta) as SurahLoadState.Success
        assertEquals(129, tawbahState.ayahs.size)

        // Offline random Ayah picks from the full bundled Quran
        val offlineRandom = QuranRepository.fetchRandomAyahFromQuran(context = context)
        assertTrue(offlineRandom.surahNumber in 1..114)
        assertTrue(offlineRandom.arabicText.isNotBlank())

        // Verify 20-ayah progressive reader pagination calculation
        assertEquals(20, com.example.ui.screens.QURAN_PAGE_SIZE)
        assertEquals(20, com.example.ui.screens.computeInitialVisibleAyahCount(286, null))
        assertEquals(20, com.example.ui.screens.computeInitialVisibleAyahCount(286, 1))
        assertEquals(20, com.example.ui.screens.computeInitialVisibleAyahCount(286, 20))
        assertEquals(40, com.example.ui.screens.computeInitialVisibleAyahCount(286, 21))
        assertEquals(260, com.example.ui.screens.computeInitialVisibleAyahCount(286, 255))
        assertEquals(286, com.example.ui.screens.computeInitialVisibleAyahCount(286, 286))
        assertEquals(7, com.example.ui.screens.computeInitialVisibleAyahCount(7, null))

        // Verify pagination localization keys in AR/EN/FR
        val paginationKeys = listOf(
            StringKey.QURAN_SHOWING_PROGRESS,
            StringKey.QURAN_LOAD_NEXT_CHUNK,
            StringKey.QURAN_ALL_AYAHS_LOADED
        )
        for (lang in AppLanguage.entries) {
            for (key in paginationKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify all 4 prayer home screen widgets providers, snapshot calculation, bitmap, and updates`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        val state = AppState.fromContext(app)
        state.setLanguage(AppLanguage.ARABIC)
        state.setUserLocation(
            latitude = 33.5731,
            longitude = -7.5898,
            cityName = "الدار البيضاء، المغرب",
            isGps = false,
            recommendedMethodId = 21
        )

        // 1. All 4 AppWidgetProviders are registered with exported=true and valid provider metadata in AndroidManifest
        val appWidgetManager = AppWidgetManager.getInstance(app)
        val widgetIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setPackage(app.packageName)
        val resolveInfos = app.packageManager.queryBroadcastReceivers(widgetIntent, PackageManager.GET_META_DATA)
        val registeredWidgetReceivers = resolveInfos.associate { it.activityInfo.name to it.activityInfo }
        val expectedWidgets = mapOf(
            com.example.widgets.NoorCircularWidgetProvider::class.java.name to R.xml.widget_info_circular,
            com.example.widgets.NoorCountdownPillWidgetProvider::class.java.name to R.xml.widget_info_countdown_pill,
            com.example.widgets.NoorPrayersStripWidgetProvider::class.java.name to R.xml.widget_info_strip,
            com.example.widgets.NoorFullPrayerWidgetProvider::class.java.name to R.xml.widget_info_full
        )
        expectedWidgets.forEach { (className, xmlResId) ->
            val info = registeredWidgetReceivers[className]
            assertNotNull("Missing AppWidgetProvider receiver $className in AndroidManifest", info)
            assertTrue("Widget receiver $className must be exported=true", info!!.exported)
            assertEquals(xmlResId, info.metaData.getInt("android.appwidget.provider"))
        }

        // 2. Snapshot calculation before Asr (14:30) in Casablanca (normal pre-Adhan state)
        val casaTz = TimeZone.getTimeZone("Africa/Casablanca")
        val afternoon = Calendar.getInstance(casaTz).apply {
            set(2026, Calendar.NOVEMBER, 13, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val snapshot = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, afternoon)
        assertEquals("الدار البيضاء", snapshot.cityDisplay)
        assertEquals(5, snapshot.orderedFivePrayers.size)
        // Chronological order [1, 3, 4, 5, 6] — Android native RTL layoutDirection places slot_0 on the right in Arabic
        assertEquals(listOf(1, 3, 4, 5, 6), snapshot.orderedFivePrayers.map { it.id })
        assertEquals(1, snapshot.orderedFivePrayers.count { it.isNext })
        assertTrue(snapshot.nextPrayerId in setOf(4, 5))
        assertFalse(snapshot.isPostAdhanGrace)
        assertTrue(snapshot.progressFraction in 0f..1f)
        assertTrue(snapshot.progressPercent in 0..100)
        assertTrue(snapshot.hijriShortDate.contains("1448"))
        assertTrue(snapshot.hijriFullDate.contains("الجمعة"))
        assertEquals("بعد", snapshot.countdownPrefix)

        // 3. Post-Isha (23:30) rolls over to tomorrow's Fajr(1) cleanly
        val lateNight = Calendar.getInstance(casaTz).apply {
            set(2026, Calendar.NOVEMBER, 13, 23, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nightSnapshot = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, lateNight)
        assertEquals(1, nightSnapshot.nextPrayerId)
        assertTrue(nightSnapshot.orderedFivePrayers.first { it.id == 1 }.isNext)
        assertTrue(nightSnapshot.remainingMillis > 0L)

        // 4. English/French LTR visual order
        state.setLanguage(AppLanguage.ENGLISH)
        val ltrSnapshot = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, afternoon)
        assertEquals(listOf(1, 3, 4, 5, 6), ltrSnapshot.orderedFivePrayers.map { it.id })
        assertEquals("In", ltrSnapshot.countdownPrefix)

        // 5. Circular progress ring bitmap bounds, config & RemoteViews memory safety
        val bitmap = com.example.widgets.PrayerWidgetUpdater.createCircularWidgetBitmap(0.65f, 320)
        assertEquals(320, bitmap.width)
        assertEquals(320, bitmap.height)
        assertEquals(Bitmap.Config.ARGB_8888, bitmap.config)
        assertTrue(bitmap.allocationByteCount <= 512 * 1024) // ~400 KB, well within RemoteViews limit

        // 6. All 4 RemoteViews build, inflate cleanly, and update via ShadowAppWidgetManager
        val shadowWidgetManager = Shadows.shadowOf(appWidgetManager)
        shadowWidgetManager.createWidget(com.example.widgets.NoorCircularWidgetProvider::class.java, R.layout.widget_prayer_circular)
        shadowWidgetManager.createWidget(com.example.widgets.NoorCountdownPillWidgetProvider::class.java, R.layout.widget_prayer_countdown_pill)
        shadowWidgetManager.createWidget(com.example.widgets.NoorPrayersStripWidgetProvider::class.java, R.layout.widget_prayer_strip)
        shadowWidgetManager.createWidget(com.example.widgets.NoorFullPrayerWidgetProvider::class.java, R.layout.widget_prayer_full)

        assertTrue(com.example.widgets.PrayerWidgetUpdater.hasAnyActiveWidgets(app))
        com.example.widgets.PrayerWidgetUpdater.updateAllWidgets(app, afternoon)

        val container = android.widget.FrameLayout(app)
        val vCircular = com.example.widgets.PrayerWidgetUpdater.buildCircularRemoteViews(app, snapshot, bitmap).apply(app, container)
        assertEquals(snapshot.hijriShortDate, vCircular.findViewById<android.widget.TextView>(R.id.widget_hijri_date).text.toString())
        assertEquals(snapshot.nextPrayerName, vCircular.findViewById<android.widget.TextView>(R.id.widget_next_prayer_name).text.toString())
        assertEquals(snapshot.nextPrayerTime24, vCircular.findViewById<android.widget.TextView>(R.id.widget_next_prayer_time).text.toString())

        val vPill = com.example.widgets.PrayerWidgetUpdater.buildCountdownPillRemoteViews(app, snapshot).apply(app, container)
        assertEquals(snapshot.hijriDay, vPill.findViewById<android.widget.TextView>(R.id.widget_hijri_day).text.toString())
        assertEquals(snapshot.hijriMonth, vPill.findViewById<android.widget.TextView>(R.id.widget_hijri_month).text.toString())
        assertEquals(snapshot.hijriYear, vPill.findViewById<android.widget.TextView>(R.id.widget_hijri_year).text.toString())
        assertEquals(snapshot.progressPercent, vPill.findViewById<android.widget.ProgressBar>(R.id.widget_progress).progress)

        val vStrip = com.example.widgets.PrayerWidgetUpdater.buildStripRemoteViews(app, snapshot).apply(app, container)
        assertEquals(snapshot.hijriShortDate, vStrip.findViewById<android.widget.TextView>(R.id.widget_hijri_date).text.toString())
        assertEquals(snapshot.orderedFivePrayers[0].label, vStrip.findViewById<android.widget.TextView>(R.id.slot_label_0).text.toString())
        assertEquals(snapshot.orderedFivePrayers[4].time24, vStrip.findViewById<android.widget.TextView>(R.id.slot_time_4).text.toString())

        val vFull = com.example.widgets.PrayerWidgetUpdater.buildFullRemoteViews(app, snapshot).apply(app, container)
        assertEquals(snapshot.cityDisplay, vFull.findViewById<android.widget.TextView>(R.id.widget_city_name).text.toString())
        assertEquals(snapshot.hijriFullDate, vFull.findViewById<android.widget.TextView>(R.id.widget_hijri_full_date).text.toString())
        assertEquals(snapshot.nextPrayerName, vFull.findViewById<android.widget.TextView>(R.id.widget_next_prayer_name).text.toString())
        val progressBar = vFull.findViewById<android.widget.ProgressBar>(R.id.widget_progress)
        assertEquals(snapshot.progressPercent, progressBar.progress)

        // Verify LTR left-to-right progress clipping in default config AND RTL right-to-left clipping in Arabic config
        val layerDrawable = progressBar.progressDrawable as android.graphics.drawable.LayerDrawable
        val clipProgress = layerDrawable.findDrawableByLayerId(android.R.id.progress) as android.graphics.drawable.ClipDrawable
        clipProgress.setBounds(0, 0, 200, 20)
        clipProgress.level = 5000 // 50% elapsed
        val clippedRects = mutableListOf<android.graphics.Rect>()
        val spyCanvas = object : android.graphics.Canvas(Bitmap.createBitmap(200, 20, Bitmap.Config.ARGB_8888)) {
            override fun clipRect(rect: android.graphics.Rect): Boolean {
                clippedRects.add(android.graphics.Rect(rect))
                return super.clipRect(rect)
            }
        }
        clipProgress.draw(spyCanvas)
        assertTrue(clippedRects.any { it.left == 0 && it.right == 100 })

        val rtlConfig = android.content.res.Configuration(app.resources.configuration).apply {
            val arLocale = java.util.Locale.forLanguageTag("ar")
            setLocale(arLocale)
            setLayoutDirection(arLocale)
        }
        val rtlContext = app.createConfigurationContext(rtlConfig)
        val rtlLayerDrawable = rtlContext.getDrawable(R.drawable.widget_progress_bar) as android.graphics.drawable.LayerDrawable
        val rtlClipProgress = rtlLayerDrawable.findDrawableByLayerId(android.R.id.progress) as android.graphics.drawable.ClipDrawable
        rtlClipProgress.setBounds(0, 0, 200, 20)
        rtlClipProgress.level = 5000
        val rtlClippedRects = mutableListOf<android.graphics.Rect>()
        val rtlSpyCanvas = object : android.graphics.Canvas(Bitmap.createBitmap(200, 20, Bitmap.Config.ARGB_8888)) {
            override fun clipRect(rect: android.graphics.Rect): Boolean {
                rtlClippedRects.add(android.graphics.Rect(rect))
                return super.clipRect(rect)
            }
        }
        rtlClipProgress.draw(rtlSpyCanvas)
        assertTrue(rtlClippedRects.any { it.left == 100 && it.right == 200 })

        // Verify Arabic snapshot shows explicit RTL progress bar even on LTR phone OS
        val arFullRtlBar = vFull.findViewById<android.widget.ProgressBar>(R.id.widget_progress_rtl)
        assertEquals(android.view.View.VISIBLE, arFullRtlBar.visibility)
        assertEquals(android.view.View.GONE, progressBar.visibility)
        val explicitRtlClip = (arFullRtlBar.progressDrawable as android.graphics.drawable.LayerDrawable)
            .findDrawableByLayerId(android.R.id.progress) as android.graphics.drawable.ClipDrawable
        explicitRtlClip.setBounds(0, 0, 200, 20)
        explicitRtlClip.level = 5000
        val explicitRtlRects = mutableListOf<android.graphics.Rect>()
        val explicitRtlCanvas = object : android.graphics.Canvas(Bitmap.createBitmap(200, 20, Bitmap.Config.ARGB_8888)) {
            override fun clipRect(rect: android.graphics.Rect): Boolean {
                explicitRtlRects.add(android.graphics.Rect(rect))
                return super.clipRect(rect)
            }
        }
        explicitRtlClip.draw(explicitRtlCanvas)
        assertTrue(explicitRtlRects.any { it.left == 100 && it.right == 200 })

        // 7. Cross-device widget scaling across compact phones, Galaxy phones, and tablets
        val compactOpts = android.os.Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 130)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 130)
        }
        val tabletOpts = android.os.Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 420)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 240)
        }
        val compactCircular = com.example.widgets.PrayerWidgetUpdater
            .buildCircularRemoteViews(app, snapshot, bitmap, compactOpts).apply(app, container)
        val tabletCircular = com.example.widgets.PrayerWidgetUpdater
            .buildCircularRemoteViews(app, snapshot, bitmap, tabletOpts).apply(app, container)
        assertTrue(
            tabletCircular.findViewById<android.widget.TextView>(R.id.widget_next_prayer_time).textSize >
                compactCircular.findViewById<android.widget.TextView>(R.id.widget_next_prayer_time).textSize
        )
        val tabletFull = com.example.widgets.PrayerWidgetUpdater
            .buildFullRemoteViews(app, snapshot, options = tabletOpts).apply(app, container)
        val compactPill = com.example.widgets.PrayerWidgetUpdater
            .buildCountdownPillRemoteViews(app, snapshot, options = compactOpts).apply(app, container)
        assertTrue(
            tabletFull.findViewById<android.widget.TextView>(R.id.widget_next_prayer_name).textSize >
                compactPill.findViewById<android.widget.TextView>(R.id.widget_next_prayer_name).textSize
        )

        // 8. Progress advances toward 100% yellow-orange right before Adhan, then switches to
        // 30-minute RED post-Adhan state with count-up timer before moving to next prayer
        state.setLanguage(AppLanguage.ARABIC)
        val twoSecBeforeAdhan = (afternoon.clone() as Calendar).apply {
            timeInMillis = snapshot.nextPrayerTriggerAtMillis - 2_000L
        }
        val almostAdhanSnapshot = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, twoSecBeforeAdhan)
        assertEquals(100, almostAdhanSnapshot.progressPercent)
        assertTrue(almostAdhanSnapshot.progressFraction >= 0.99f)
        assertFalse(almostAdhanSnapshot.isPostAdhanGrace)

        // 5 minutes after Adhan -> stays on same prayer in RED state ("قبل 5 دقائق")
        val fiveMinAfterAdhan = (afternoon.clone() as Calendar).apply {
            timeInMillis = snapshot.nextPrayerTriggerAtMillis + 5 * 60_000L
        }
        val postAdhan5m = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, fiveMinAfterAdhan)
        assertTrue(postAdhan5m.isPostAdhanGrace)
        assertEquals(snapshot.nextPrayerId, postAdhan5m.nextPrayerId)
        assertEquals("قبل", postAdhan5m.countdownPrefix)
        assertEquals("قبل 5 دقائق", postAdhan5m.postAdhanShortLabel)
        assertEquals(5 * 60_000L, postAdhan5m.elapsedSinceAdhanMillis)
        assertEquals(17, postAdhan5m.progressPercent)

        val redBitmap = com.example.widgets.PrayerWidgetUpdater.createCircularWidgetBitmap(
            progressFraction = postAdhan5m.progressFraction,
            sizePx = 240,
            isPostAdhanGrace = true
        )
        val redCircular = com.example.widgets.PrayerWidgetUpdater
            .buildCircularRemoteViews(app, postAdhan5m, redBitmap).apply(app, container)
        assertTrue(
            redCircular.findViewById<android.widget.TextView>(R.id.widget_next_prayer_name)
                .text.toString().contains("قبل 5 دقائق")
        )

        val redPill = com.example.widgets.PrayerWidgetUpdater
            .buildCountdownPillRemoteViews(app, postAdhan5m).apply(app, container)
        assertEquals(
            android.view.View.GONE,
            redPill.findViewById<android.widget.ProgressBar>(R.id.widget_progress).visibility
        )
        assertEquals(
            android.view.View.GONE,
            redPill.findViewById<android.widget.ProgressBar>(R.id.widget_progress_rtl).visibility
        )
        val redPillBar = redPill.findViewById<android.widget.ProgressBar>(R.id.widget_progress_red_rtl)
        assertEquals(android.view.View.VISIBLE, redPillBar.visibility)
        assertEquals(17, redPillBar.progress)
        assertFalse(redPill.findViewById<android.widget.Chronometer>(R.id.widget_countdown).isCountDown)

        val redFull = com.example.widgets.PrayerWidgetUpdater
            .buildFullRemoteViews(app, postAdhan5m).apply(app, container)
        assertEquals(
            android.view.View.GONE,
            redFull.findViewById<android.widget.ProgressBar>(R.id.widget_progress).visibility
        )
        assertEquals(
            android.view.View.GONE,
            redFull.findViewById<android.widget.ProgressBar>(R.id.widget_progress_rtl).visibility
        )
        val redFullBar = redFull.findViewById<android.widget.ProgressBar>(R.id.widget_progress_red_rtl)
        assertEquals(android.view.View.VISIBLE, redFullBar.visibility)
        assertEquals(17, redFullBar.progress)
        assertFalse(redFull.findViewById<android.widget.Chronometer>(R.id.widget_countdown).isCountDown)

        // 25 minutes after Adhan -> still RED on same prayer ("قبل 25 دقيقة") and reaches 83% of 30m bar
        val twentyFiveMinAfterAdhan = (afternoon.clone() as Calendar).apply {
            timeInMillis = snapshot.nextPrayerTriggerAtMillis + 25 * 60_000L
        }
        val postAdhan25m = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, twentyFiveMinAfterAdhan)
        assertTrue(postAdhan25m.isPostAdhanGrace)
        assertEquals(snapshot.nextPrayerId, postAdhan25m.nextPrayerId)
        assertEquals("قبل 25 دقيقة", postAdhan25m.postAdhanShortLabel)
        assertEquals(83, postAdhan25m.progressPercent)

        // Exactly 30 minutes + 500ms after Adhan -> exits RED state and moves to next upcoming prayer
        val after30MinGrace = (afternoon.clone() as Calendar).apply {
            timeInMillis = snapshot.nextPrayerTriggerAtMillis + 30 * 60_000L + 500L
        }
        val rolledSnapshot = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, after30MinGrace)
        assertFalse(rolledSnapshot.isPostAdhanGrace)
        assertTrue(rolledSnapshot.nextPrayerId != snapshot.nextPrayerId)
        assertEquals("بعد", rolledSnapshot.countdownPrefix)

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        assertTrue(shadowAlarmManager.scheduledAlarms.isNotEmpty())
        com.example.widgets.PrayerWidgetUpdater.cancelRolloverAlarm(app)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)

        assertEquals("بعد", StringKey.WIDGET_COUNTDOWN_AFTER.resolve(AppLanguage.ARABIC))
        assertEquals("قبل", StringKey.WIDGET_COUNTDOWN_AGO.resolve(AppLanguage.ARABIC))
        assertEquals("In", StringKey.WIDGET_COUNTDOWN_AFTER.resolve(AppLanguage.ENGLISH))
        assertEquals("ago", StringKey.WIDGET_COUNTDOWN_AGO.resolve(AppLanguage.ENGLISH))
        assertEquals("Dans", StringKey.WIDGET_COUNTDOWN_AFTER.resolve(AppLanguage.FRENCH))
        assertEquals("Il y a", StringKey.WIDGET_COUNTDOWN_AGO.resolve(AppLanguage.FRENCH))
    }

    @Test
    fun `verify offline network short-circuit returns instant astronomical schedule`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(com.example.data.prayer.PrayerTimesRepository.isNetworkAvailable(app))
        val schedule = com.example.data.prayer.PrayerTimesRepository.fetchVerifiedSchedule(
            context = app,
            latitude = 33.5731,
            longitude = -7.5898,
            cityName = "Casablanca",
            methodId = 21,
            asrHanafi = false,
            language = AppLanguage.ENGLISH
        )
        assertEquals(6, schedule.prayers.size)
        assertEquals(com.example.data.prayer.PrayerDataSource.ASTRONOMICAL_PRECISION, schedule.source)
    }

    @Test
    fun `verify qibla tilt check and fine location permission check`() {
        val flatReading = QiblaCompassReading(
            hasSensor = true,
            trueHeadingDeg = 94f,
            qiblaBearingDeg = 94.0,
            distanceToMeccaKm = 4800.0,
            declinationDeg = 0f,
            sensorAccuracy = 3,
            pitchDeg = 10f,
            rollDeg = -12f
        )
        assertTrue(flatReading.isDeviceFlat)
        assertTrue(flatReading.isAligned)

        val tiltedPitch = flatReading.copy(pitchDeg = 35f, rollDeg = 5f)
        assertFalse(tiltedPitch.isDeviceFlat)

        val tiltedRoll = flatReading.copy(pitchDeg = 5f, rollDeg = -30f)
        assertFalse(tiltedRoll.isDeviceFlat)

        val app = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(PlayServicesLocationHelper.hasFineLocationPermission(app))
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        assertTrue(PlayServicesLocationHelper.hasFineLocationPermission(app))
        assertTrue(PlayServicesLocationHelper.hasLocationPermission(app))
    }

    @Test
    fun `verify dynamic sebha milestone vibration respects custom target`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(SebhaVibrationHelper.isMilestone(33, target = 100))
        assertTrue(SebhaVibrationHelper.isMilestone(100, target = 100))
        assertFalse(SebhaVibrationHelper.vibrateOnMilestone(app, 33, target = 100))
        assertTrue(SebhaVibrationHelper.vibrateOnMilestone(app, 100, target = 100))
        assertTrue(SebhaVibrationHelper.vibrateOnMilestone(app, 33, target = 33))
    }

    @Test
    fun `verify daily ayah rotation, audio url builder, 30 juz index, and offline full quran search`() = runBlocking {
        val day1 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 13) }
        val day2 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 14) }
        val ayah1 = QuranRepository.getDailyAyah(day1)
        val ayah2 = QuranRepository.getDailyAyah(day2)
        assertNotNull(ayah1)
        assertNotNull(ayah2)
        assertTrue(ayah1.id != ayah2.id)

        assertEquals(
            "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem/002.mp3",
            QuranAudioHelper.buildAyahAudioUrl(2, 255)
        )
        assertEquals(
            "https://everyayah.com/data/MaherAlMuaiqly128kbps/002255.mp3",
            QuranAudioHelper.buildAyahAudioUrl(2, 255, com.example.data.quran.QuranReciter.MUAIQLY)
        )

        val juzList = QuranRepository.allJuzList
        assertEquals(30, juzList.size)
        assertEquals(1, juzList.first().startSurah)
        assertEquals(1, juzList.first().startAyah)
        assertEquals(114, juzList.last().endSurah)
        assertEquals(6, juzList.last().endAyah)

        val app = ApplicationProvider.getApplicationContext<Application>()
        val results = QuranRepository.searchAllAyahs(app, "الحي القيوم")
        assertTrue(results.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 255 })
    }

    @Test
    fun `verify multiple labeled quran bookmarks persist and delete individually`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        NoorSettingsRepository.getInstance(app).clearAllBlocking()

        val state = AppState.fromContext(app)
        state.addQuranBookmark(2, 255, label = "Ayat Al-Kursi", timestampMillis = 1000L)
        state.addQuranBookmark(18, 10, label = "Kahf", timestampMillis = 2000L)

        assertTrue(state.isAyahBookmarked(2, 255))
        assertTrue(state.isAyahBookmarked(18, 10))
        assertEquals(2, state.quranBookmarks.size)

        val reloaded = AppState.fromContext(app)
        assertEquals(2, reloaded.quranBookmarks.size)
        assertEquals("Kahf", reloaded.quranBookmarks.first().label)
        assertEquals("Ayat Al-Kursi", reloaded.quranBookmarks.last().label)

        reloaded.removeQuranBookmark("2:255")
        assertFalse(reloaded.isAyahBookmarked(2, 255))
        assertTrue(reloaded.isAyahBookmarked(18, 10))
        assertEquals(1, AppState.fromContext(app).quranBookmarks.size)
    }

    @Test
    fun `verify hijri offset, standardized arabic gregorian months, and widget hijri shift`() {
        val base = HijriCalendarConverter.gregorianToHijri(2026, 5, 15, dayOffset = 0)
        val plusOne = HijriCalendarConverter.gregorianToHijri(2026, 5, 15, dayOffset = 1)
        assertEquals((base.hijriDay % 30) + 1, plusOne.hijriDay.let { if (base.hijriDay < 29) it else it })
        assertTrue(base.hijriDay != plusOne.hijriDay)

        assertTrue(base.formattedGregorian(AppLanguage.ARABIC).contains("مايو"))
        assertTrue(HijriCalendarConverter.gregorianToHijri(2026, 7, 15).formattedGregorian(AppLanguage.ARABIC).contains("يوليو"))
        assertTrue(HijriCalendarConverter.gregorianToHijri(2026, 8, 15).formattedGregorian(AppLanguage.ARABIC).contains("أغسطس"))
        assertTrue(HijriCalendarConverter.gregorianToHijri(2026, 12, 15).formattedGregorian(AppLanguage.ARABIC).contains("ديسمبر"))

        val app = ApplicationProvider.getApplicationContext<Application>()
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        val state = AppState.fromContext(app)
        val afternoon = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 13, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val snapBase = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, afternoon)
        state.setHijriDayOffset(1)
        assertEquals(1, AppState.fromContext(app).hijriDayOffset)
        val snapPlus1 = com.example.widgets.PrayerWidgetUpdater.computeSnapshot(app, afternoon)
        assertTrue(snapBase.hijriShortDate != snapPlus1.hijriShortDate)
    }

    @Test
    fun `verify prayer alert mode persistence, silent notification priority, and 5 bottom tabs`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        app.getSharedPreferences("noor_prayer_alarms_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        val state = AppState.fromContext(app)
        assertEquals(PrayerAlertMode.FULL_ADHAN, state.prayerAlertMode)

        state.setPrayerAlertMode(PrayerAlertMode.SILENT)
        assertEquals(PrayerAlertMode.SILENT, AppState.fromContext(app).prayerAlertMode)

        val dateCal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 13, 13, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        assertTrue(
            PrayerNotificationScheduler.handleAlarmFired(
                context = app,
                prayerId = 3,
                dateKey = "2026-11-13",
                prayerTimeStr = "12:25",
                nowCalendar = dateCal
            )
        )

        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val postedSilent = Shadows.shadowOf(nm).allNotifications.last()
        @Suppress("DEPRECATION")
        assertEquals(androidx.core.app.NotificationCompat.PRIORITY_LOW, postedSilent.priority)

        // Verify FULL_ADHAN includes Stop Adhan action
        state.setPrayerAlertMode(PrayerAlertMode.FULL_ADHAN)
        assertTrue(
            PrayerNotificationScheduler.handleAlarmFired(
                context = app,
                prayerId = 4,
                dateKey = "2026-11-13",
                prayerTimeStr = "15:12",
                nowCalendar = dateCal
            )
        )
        val postedAdhan = Shadows.shadowOf(nm).allNotifications.last()
        assertEquals(1, postedAdhan.actions?.size ?: 0)

        // Verify 5 bottom tabs and Settings moved to TopBar
        val bottomTabs = AppScreen.entries.filter { it.showInBottomBar }
        assertEquals(5, bottomTabs.size)
        assertFalse(AppScreen.SETTINGS.showInBottomBar)
    }

    @Test
    fun `verify synchronous persistence across restarts and coordinate sanitization`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = NoorSettingsRepository.getInstance(app)
        repo.clearAllBlocking()

        val initial = AppState.fromContext(app)
        initial.setLanguage(AppLanguage.FRENCH)
        initial.setThemeMode(AppThemeMode.DARK)
        initial.setCalculationMethodId(3) // MWL
        initial.setAsrHanafi(true)
        initial.setUserLocation(48.8566, 2.3522, "Paris, France", isGps = false, recommendedMethodId = 12)
        initial.addQuranBookmark(18, 10, label = "Kahf", timestampMillis = 5000L)

        // Attempt invalid NaN/out-of-range coordinates (must be ignored safely)
        initial.setUserLocation(Double.NaN, 200.0, "Invalid", isGps = false)
        assertEquals(48.8566, initial.userLatitude, 0.0001)
        assertEquals(2.3522, initial.userLongitude, 0.0001)

        // Save Khatmah plan and advance 1 portion
        val plan = com.example.data.quran.KhatmahManager.startNewPlan(
            context = app,
            targetDays = 30,
            startPage = 1,
            reminderEnabled = true,
            reminderHour = 19,
            reminderMinute = 30
        )
        val advanced = com.example.data.quran.KhatmahManager.markTodayPortionComplete(app, plan, plan.startDateMillis)
        runBlocking { repo.awaitPendingWrites() }

        // Recreate fresh state simulating cold process restart
        val reloaded = AppState.fromContext(app)
        assertEquals(AppLanguage.FRENCH, reloaded.language)
        assertEquals(AppThemeMode.DARK, reloaded.themeMode)
        assertEquals(12, reloaded.calculationMethodId)
        assertTrue(reloaded.asrHanafi)
        assertEquals("Paris, France", reloaded.userCityName)
        assertEquals(48.8566, reloaded.userLatitude, 0.0001)
        assertEquals(2.3522, reloaded.userLongitude, 0.0001)
        assertEquals(1, reloaded.quranBookmarks.size)
        assertEquals("Kahf", reloaded.quranBookmarks.first().label)

        val reloadedKhatmah = com.example.data.quran.KhatmahManager.loadPlan(app)
        assertEquals(advanced.currentPage, reloadedKhatmah.currentPage)
        assertEquals(1, reloadedKhatmah.completedPortionsCount)
        assertTrue(reloadedKhatmah.reminderEnabled)
        assertEquals(19, reloadedKhatmah.reminderHour)
        assertEquals(30, reloadedKhatmah.reminderMinute)

        // Corrupt raw bits directly in DataStore -> verify loader sanitizes safely
        runBlocking {
            repo.editBlocking { mutablePrefs ->
                mutablePrefs[NoorPrefKeys.USER_LAT_BITS] =
                    java.lang.Double.doubleToRawLongBits(Double.POSITIVE_INFINITY)
                mutablePrefs[NoorPrefKeys.USER_LON_BITS] =
                    java.lang.Double.doubleToRawLongBits(-999.0)
            }
        }
        val sanitizedConfig = AppState.getSavedPrayerConfig(app)
        assertEquals(AppState.DEFAULT_LAT, sanitizedConfig.latitude, 0.0001)
        assertEquals(AppState.DEFAULT_LON, sanitizedConfig.longitude, 0.0001)
    }

    @Test
    fun `verify offline-first network fallbacks and battery optimization helper`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        Shadows.shadowOf(cm).setDefaultNetworkActive(false)
        @Suppress("DEPRECATION")
        Shadows.shadowOf(cm).setActiveNetworkInfo(null)

        assertFalse(com.example.data.prayer.PrayerTimesRepository.isNetworkAvailable(app))

        // City search still returns offline curated matches cleanly when offline
        val offlineCities = com.example.data.prayer.PrayerTimesRepository.searchCities(
            query = "Casablanca",
            language = AppLanguage.ENGLISH,
            context = app
        )
        assertTrue(offlineCities.isNotEmpty())
        assertTrue(offlineCities.any { it.name.contains("Casablanca", ignoreCase = true) })

        // Uncached tafsir returns Error("Offline") immediately instead of blocking
        val syntheticAyah = com.example.data.quran.Ayah(
            id = 999999,
            surahNumber = 999,
            ayahNumber = 1,
            surahArabicName = "",
            surahEnglishName = "",
            surahFrenchName = "",
            arabicText = "",
            tafsirText = ""
        )
        val offlineTafsir = QuranRepository.loadAyahTafsir(app, syntheticAyah)
        assertTrue(offlineTafsir is TafsirLoadState.Error)

        // Bundled Surah asset & Tafsir still load 100% offline
        val fatiha = QuranRepository.curatedSurahs.first()
        val surahState = QuranRepository.loadSurahAyahs(app, fatiha)
        assertTrue(surahState is SurahLoadState.Success)

        // Battery optimization intent & OEM guidance validation
        val batteryIntent = com.example.notifications.BatteryOptimizationHelper.buildBatteryOptimizationIntent(app)
        assertNotNull(batteryIntent.action)
        for (lang in AppLanguage.entries) {
            assertTrue(com.example.notifications.BatteryOptimizationHelper.getOemAutoStartTip(lang, "Xiaomi").isNotBlank())
            assertTrue(com.example.notifications.BatteryOptimizationHelper.getOemAutoStartTip(lang, "Samsung").isNotBlank())
            assertTrue(com.example.notifications.BatteryOptimizationHelper.getOemAutoStartTip(lang, "Huawei").isNotBlank())
            assertTrue(com.example.notifications.BatteryOptimizationHelper.getOemAutoStartTip(lang, "Generic").isNotBlank())
        }
    }

    @Test
    fun `verify exact alarm permission change reschedules prayers, friday, and khatmah safely`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        NoorSettingsRepository.getInstance(app).clearAllBlocking()

        val state = AppState.fromContext(app)
        state.setPrayerNotificationsEnabled(true)
        state.setFridayRemindersEnabled(true)
        com.example.data.quran.KhatmahManager.startNewPlan(
            context = app,
            targetDays = 30,
            startPage = 1,
            reminderEnabled = true,
            reminderHour = 21,
            reminderMinute = 0
        )

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        PrayerBootAndTimeReceiver().onReceive(
            app,
            Intent(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
        )
        assertTrue(shadowAlarmManager.scheduledAlarms.isNotEmpty())

        // Revoke POST_NOTIFICATIONS and verify direct notifier calls remain crash-free
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        com.example.notifications.PrayerAlertNotifier.showPrayerNotification(app, 3)
        com.example.notifications.PrayerAlertNotifier.showPrePrayerNotification(app, 3, 5)
        com.example.notifications.FridayReminderNotifier.showSunnahNotification(app, FridaySunnahEvent.MORNING_KAHF)
    }
}
