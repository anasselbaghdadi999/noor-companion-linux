package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.data.content.AsmaUlHusnaData
import com.example.data.content.NawawiHadithData
import com.example.data.content.RuqyahData
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.example.core.CoreUtils
import com.example.data.qibla.QiblaMath
import com.example.data.prayer.OfflineCitiesData
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.quran.Ayah
import com.example.data.quran.AyahShareImageGenerator
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahPlan
import com.example.data.quran.KhatmahReminderReceiver
import com.example.data.quran.KhatmahStatus
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranAudioHelper
import com.example.data.quran.QuranAudioPlayerController
import com.example.data.quran.QuranMediaService
import com.example.data.quran.QuranReciter
import com.example.data.quran.QuranRepository
import com.example.data.quran.ReciterDownloadManager
import com.example.data.quran.ReciterDownloadWorker
import com.example.data.quran.SurahDownloadStatus
import com.example.data.quran.SurahLoadState
import androidx.work.workDataOf
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.Translations
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.notifications.AdhanAudioService
import com.example.notifications.BatteryOptimizationHelper
import com.example.notifications.DailySunnahReminderManager
import com.example.notifications.FridayReminderScheduler
import com.example.notifications.PrayerAlarmReceiver
import com.example.notifications.PrayerAlarmWatchdogWorker
import com.example.notifications.PrayerAlertNotifier
import com.example.notifications.PrayerBootAndTimeReceiver
import com.example.notifications.PrayerNotificationScheduler
import com.example.notifications.PrayerWorkScheduler
import com.example.state.AppState
import com.example.state.HighLatitudeRule
import com.example.state.NoorPrefKeys
import com.example.state.NoorSettingsRepository
import com.example.state.PrayerAlertMode
import com.example.widgets.DailyVerseWidgetUpdater
import com.example.widgets.PrayerWidgetUpdater
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorEnhancementsRobolectricTest {

    @Test
    fun `verify quran reciters urls, persistence, and offline audio download manager helpers`() {
        assertEquals(7, QuranReciter.entries.size)
        assertEquals(
            listOf(
                QuranReciter.ALAFASY,
                QuranReciter.MUAIQLY,
                QuranReciter.DOSARI,
                QuranReciter.HUSARY,
                QuranReciter.ABDUL_BASIT
            ),
            QuranReciter.perAyahReciters
        )
        assertTrue(QuranReciter.perAyahReciters.all { it.supportsPerAyah })
        assertFalse(QuranReciter.ISLAM_SOBHI.supportsPerAyah)
        assertFalse(QuranReciter.LUHAIDAN.supportsPerAyah)

        // Full-Surah and Ayah URL formats across all supported reciters
        assertEquals(
            "https://server8.mp3quran.net/afs/002.mp3",
            QuranAudioHelper.buildSurahAudioUrl(2, QuranReciter.ALAFASY)
        )
        assertEquals(
            "https://everyayah.com/data/Alafasy_128kbps/002255.mp3",
            QuranAudioHelper.buildAyahAudioUrl(2, 255, QuranReciter.ALAFASY)
        )
        assertEquals(
            "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem/002.mp3",
            QuranAudioHelper.buildSurahAudioUrl(2, QuranReciter.ISLAM_SOBHI)
        )
        assertEquals(
            "https://server12.mp3quran.net/maher/018.mp3",
            QuranAudioHelper.buildSurahAudioUrl(18, QuranReciter.MUAIQLY)
        )
        assertEquals(
            "https://everyayah.com/data/MaherAlMuaiqly128kbps/114006.mp3",
            QuranAudioHelper.buildAyahAudioUrl(114, 6, QuranReciter.MUAIQLY)
        )
        assertEquals(
            "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/018010.mp3",
            QuranAudioHelper.buildAyahAudioUrl(18, 10, QuranReciter.DOSARI)
        )
        assertEquals(
            "https://everyayah.com/data/Husary_128kbps/001001.mp3",
            QuranAudioHelper.buildAyahAudioUrl(1, 1, QuranReciter.HUSARY)
        )
        assertEquals(
            "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/036001.mp3",
            QuranAudioHelper.buildAyahAudioUrl(36, 1, QuranReciter.ABDUL_BASIT)
        )
        assertEquals(
            "https://server8.mp3quran.net/lhdan/001.mp3",
            QuranAudioHelper.buildSurahAudioUrl(1, QuranReciter.LUHAIDAN)
        )

        // Known reciter IDs resolve directly; unknown IDs fall back cleanly to ISLAM_SOBHI
        assertEquals(QuranReciter.ALAFASY, QuranReciter.fromId("alafasy"))
        assertEquals(QuranReciter.DOSARI, QuranReciter.fromId("dosari"))
        assertEquals(QuranReciter.ISLAM_SOBHI, QuranReciter.fromId("unknown_legacy"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        assertEquals(QuranReciter.ISLAM_SOBHI, state.selectedReciter)
        assertFalse(state.hasChosenReciter)

        state.setSelectedReciter(QuranReciter.ALAFASY)
        val restoredAlafasy = AppState.fromContext(context)
        assertEquals(QuranReciter.ALAFASY, restoredAlafasy.selectedReciter)
        assertTrue(restoredAlafasy.hasChosenReciter)

        state.setSelectedReciter(QuranReciter.DOSARI)
        assertEquals(QuranReciter.DOSARI, AppState.fromContext(context).selectedReciter)
        state.setSelectedReciter(QuranReciter.LUHAIDAN)
        assertEquals(QuranReciter.LUHAIDAN, AppState.fromContext(context).selectedReciter)
        assertTrue(AppState.fromContext(context).hasChosenReciter)

        // Full-Surah offline downloaded detection, partial cleanup on cancel, and deletion
        ReciterDownloadManager.deleteSurahDownload(context, QuranReciter.ISLAM_SOBHI, 1)
        assertEquals(
            SurahDownloadStatus.NOT_DOWNLOADED,
            ReciterDownloadManager.getSurahState(context, QuranReciter.ISLAM_SOBHI, 1, 7).status
        )

        val surahFile = QuranAudioHelper.getLocalFullSurahFile(context, QuranReciter.ISLAM_SOBHI, 1)
        surahFile.parentFile?.mkdirs()
        val partFile = File(surahFile.parentFile, "${surahFile.name}.part")
        partFile.writeBytes(ByteArray(128))
        ReciterDownloadManager.cancelSurahDownload(context, QuranReciter.ISLAM_SOBHI, 1)
        assertFalse(partFile.exists())

        surahFile.writeBytes(ByteArray(256) { 1 })
        assertEquals(
            SurahDownloadStatus.DOWNLOADED,
            ReciterDownloadManager.getSurahState(context, QuranReciter.ISLAM_SOBHI, 1, 7).status
        )
        assertTrue(ReciterDownloadManager.downloadedCountForReciter(context, QuranReciter.ISLAM_SOBHI) >= 1)

        assertTrue(ReciterDownloadManager.deleteSurahDownload(context, QuranReciter.ISLAM_SOBHI, 1))
        assertEquals(
            SurahDownloadStatus.NOT_DOWNLOADED,
            ReciterDownloadManager.getSurahState(context, QuranReciter.ISLAM_SOBHI, 1, 7).status
        )
    }

    @Test
    fun `verify khatmah planner 604-page math, persistence, completion, and reminder receiver`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        NoorSettingsRepository.getInstance(app).clearAllBlocking()

        assertEquals(604, KhatmahManager.TOTAL_MUSHAF_PAGES)
        assertEquals(1, KhatmahManager.surahNumberForPage(1))
        assertEquals(2, KhatmahManager.surahNumberForPage(2))
        assertEquals(114, KhatmahManager.surahNumberForPage(604))
        assertEquals(293, KhatmahManager.startPageForSurah(18))

        val now = 1_700_000_000_000L
        val plan = KhatmahPlan(
            targetDays = 30,
            startDateMillis = now,
            currentPage = 1,
            completedPortionsCount = 0,
            status = KhatmahStatus.ACTIVE,
            reminderEnabled = true,
            reminderHour = 20,
            reminderMinute = 30
        )
        // ceil(604 / 30) = 21 pages/day
        assertEquals(21, plan.dailyRequiredPages(now))
        assertEquals(21, plan.targetEndPageToday(now))

        KhatmahManager.savePlan(app, plan)
        val restored = KhatmahManager.loadPlan(app)
        assertEquals(30, restored.targetDays)
        assertEquals(1, restored.currentPage)
        assertTrue(restored.reminderEnabled)
        assertEquals(20, restored.reminderHour)
        assertEquals(30, restored.reminderMinute)

        // Marking today's portion complete advances page by 21 -> page 22
        val afterDay1 = KhatmahManager.markTodayPortionComplete(app, restored, now)
        assertEquals(22, afterDay1.currentPage)
        assertEquals(1, afterDay1.completedPortionsCount)
        assertEquals(KhatmahStatus.ACTIVE, afterDay1.status)

        // Completing final portion at page 604 marks Khatmah COMPLETED
        val atLastPage = KhatmahManager.jumpToPage(app, afterDay1, 604)
        val completed = KhatmahManager.markTodayPortionComplete(app, atLastPage, now)
        assertEquals(KhatmahStatus.COMPLETED, completed.status)
        assertEquals(604, completed.currentPage)
        assertEquals(1f, completed.progressFraction, 0.001f)
        assertEquals(0, completed.dailyRequiredPages(now))

        // Reminder alarm scheduling & receiver notification
        val activeForReminder = KhatmahManager.startNewPlan(
            context = app,
            targetDays = 30,
            startPage = 1,
            reminderEnabled = true,
            reminderHour = 21,
            reminderMinute = 0
        )
        KhatmahManager.scheduleDailyReminder(app, activeForReminder)
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        assertTrue(Shadows.shadowOf(alarmManager).scheduledAlarms.isNotEmpty())

        KhatmahReminderReceiver().onReceive(app, Intent(app, KhatmahReminderReceiver::class.java))
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifications = Shadows.shadowOf(notifManager).allNotifications
        assertTrue(notifications.isNotEmpty())
    }

    @Test
    fun `verify ayah share image generator renders 1080x1350 bitmap and png file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sampleAyah = Ayah(
            id = 255,
            surahNumber = 2,
            ayahNumber = 255,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
            surahArabicName = "البقرة",
            surahEnglishName = "Al-Baqarah",
            surahFrenchName = "Al-Baqara"
        )

        for (lang in AppLanguage.entries) {
            val bitmap = AyahShareImageGenerator.renderAyahCardBitmap(context, sampleAyah, lang)
            assertNotNull(bitmap)
            assertEquals(1080, bitmap.width)
            assertEquals(1350, bitmap.height)
            assertEquals(Bitmap.Config.ARGB_8888, bitmap.config)
            bitmap.recycle()
        }

        val pngFile: File = AyahShareImageGenerator.generatePngFile(context, sampleAyah, AppLanguage.ARABIC)
        assertTrue(pngFile.exists())
        assertTrue(pngFile.length() > 1000L)
    }

    @Test
    fun `verify daily azkar reset clears morning and evening on new day while preserving others`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        val morningFirst = AzkarRepository.getAzkarByCategory(AzkarCategory.MORNING).first()
        val eveningFirst = AzkarRepository.getAzkarByCategory(AzkarCategory.EVENING).first()
        val sleepFirst = AzkarRepository.getAzkarByCategory(AzkarCategory.SLEEP).first()

        // First call on Day 1 establishes date signature without clearing
        assertFalse(state.checkAndResetDailyAzkarIfNewDay("2026-11-16"))

        state.incrementZikr(morningFirst.id, morningFirst.targetCount)
        state.incrementZikr(eveningFirst.id, eveningFirst.targetCount)
        state.incrementZikr(sleepFirst.id, sleepFirst.targetCount)

        assertEquals(1, state.getZikrCount(morningFirst.id))
        assertEquals(1, state.getZikrCount(eveningFirst.id))
        assertEquals(1, state.getZikrCount(sleepFirst.id))

        // Same day does not reset
        assertFalse(state.checkAndResetDailyAzkarIfNewDay("2026-11-16"))
        assertEquals(1, state.getZikrCount(morningFirst.id))

        // Next day resets Morning & Evening but keeps Sleep zikr untouched
        assertTrue(state.checkAndResetDailyAzkarIfNewDay("2026-11-17"))
        assertEquals(0, state.getZikrCount(morningFirst.id))
        assertEquals(0, state.getZikrCount(eveningFirst.id))
        assertEquals(1, state.getZikrCount(sleepFirst.id))
    }

    @Test
    fun `verify offline cities database size, timezones, and manual location mode state`() {
        assertEquals(38, OfflineCitiesData.cities.size)
        val validTzIds = TimeZone.getAvailableIDs().toSet()
        for (city in OfflineCitiesData.cities) {
            val tzId = OfflineCitiesData.timeZoneIdFor(city.id)
            assertTrue("Invalid timezone $tzId for ${city.id}", tzId in validTzIds)
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        assertFalse(state.isManualLocationMode)

        state.setUserLocation(21.4225, 39.8262, "مكة المكرمة", isGps = false, recommendedMethodId = 4)
        assertTrue(state.isManualLocationMode)
        assertTrue(AppState.fromContext(context).isManualLocationMode)

        state.setManualLocationMode(false)
        assertFalse(AppState.fromContext(context).isManualLocationMode)
    }

    @Test
    fun `verify pre-fajr, jumuah early, and iqamah alarm scheduling and receivers`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        app.getSharedPreferences("noor_prayer_notif_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("noor_prayer_cache_v1", Context.MODE_PRIVATE).edit().clear().commit()

        val state = AppState.fromContext(app)
        state.setLanguage(AppLanguage.ENGLISH)
        state.setPreFajrReminderEnabled(true)
        state.setPreFajrReminderMinutes(25)
        state.setJumuahEarlyReminderEnabled(true)
        state.setJumuahEarlyMinutes(45)
        state.setIqamahNotificationEnabled(true)
        state.setIqamahDelayMinutes(15)

        val restored = AppState.fromContext(app)
        assertTrue(restored.preFajrReminderEnabled)
        assertEquals(25, restored.preFajrReminderMinutes)
        assertTrue(restored.jumuahEarlyReminderEnabled)
        assertEquals(45, restored.jumuahEarlyMinutes)
        assertTrue(restored.iqamahNotificationEnabled)
        assertEquals(15, restored.iqamahDelayMinutes)

        val fridayMorning = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 13, 4, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val config = AppState.getSavedPrayerConfig(app)
        assertNotNull(PrayerNotificationScheduler.computeUpcomingPreFajrTrigger(app, config, fridayMorning))
        assertNotNull(PrayerNotificationScheduler.computeUpcomingJumuahEarlyTrigger(app, config, fridayMorning))
        val iqamahList = PrayerNotificationScheduler.computeUpcomingIqamahAlarms(app, config, fridayMorning)
        assertEquals(5, iqamahList.size)
        assertEquals(15, iqamahList.first().leadMinutes)

        PrayerNotificationScheduler.rescheduleAllPrayers(app, fridayMorning)
        val receiver = PrayerAlarmReceiver()
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        receiver.onReceive(
            app,
            Intent(app, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 1)
                putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, PrayerNotificationScheduler.KIND_PRE_FAJR)
            }
        )
        receiver.onReceive(
            app,
            Intent(app, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 3)
                putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, PrayerNotificationScheduler.KIND_JUMUAH_EARLY)
            }
        )
        receiver.onReceive(
            app,
            Intent(app, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 4)
                putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, PrayerNotificationScheduler.KIND_IQAMAH)
            }
        )

        val activeNotifications = Shadows.shadowOf(notifManager).allNotifications
        assertEquals(3, activeNotifications.size)
    }

    @Test
    fun `verify islamic treasures datasets nawawi 42, asma 99, ruqyah, and bookmark states`() {
        // 1. 40 Nawawi Hadiths (all 42 authentic hadiths)
        val hadiths = NawawiHadithData.allHadiths
        assertEquals(42, hadiths.size)
        assertEquals((1..42).toList(), hadiths.map { it.id })
        for (h in hadiths) {
            assertTrue(h.arabicText.isNotBlank())
            for (lang in AppLanguage.entries) {
                assertTrue(h.title(lang).isNotBlank())
                assertTrue(h.narrator(lang).isNotBlank())
                assertTrue(h.translation(lang).isNotBlank())
                assertTrue(h.benefits(lang).isNotBlank())
            }
        }
        assertTrue(NawawiHadithData.search("1").any { it.id == 1 })
        assertTrue(NawawiHadithData.search("intentions").isNotEmpty())

        // 2. 99 Names of Allah (Asma ul Husna)
        val names = AsmaUlHusnaData.allNames
        assertEquals(99, names.size)
        assertEquals((1..99).toList(), names.map { it.id })
        for (n in names) {
            assertTrue(n.arabicName.isNotBlank())
            assertTrue(n.transliteration.isNotBlank())
            assertTrue(n.quranRef.isNotBlank())
            for (lang in AppLanguage.entries) {
                assertTrue(n.meaning(lang).isNotBlank())
                assertTrue(n.reflection(lang).isNotBlank())
            }
        }
        assertTrue(AsmaUlHusnaData.search("Rahman").any { it.id == 1 })

        // 3. Ruqyah Shariyah (Quranic + Sunnah)
        assertTrue(RuqyahData.quranicItems.size >= 9)
        assertTrue(RuqyahData.sunnahDuas.size >= 7)
        for (q in RuqyahData.quranicItems) {
            assertTrue(q.surahNumber in 1..114)
            assertTrue(q.endAyah >= q.startAyah)
            assertTrue(q.arabicText.isNotBlank())
            for (lang in AppLanguage.entries) {
                assertTrue(q.title(lang).isNotBlank())
                assertTrue(q.reference(lang).isNotBlank())
            }
        }
        for (s in RuqyahData.sunnahDuas) {
            assertTrue(s.repeatCount >= 1)
            assertTrue(s.arabicText.isNotBlank())
            for (lang in AppLanguage.entries) {
                assertTrue(s.title(lang).isNotBlank())
                assertTrue(s.source(lang).isNotBlank())
            }
        }

        // 4. AppState bookmark & favorite persistence
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        state.toggleHadithBookmark(1)
        state.toggleHadithBookmark(42)
        state.toggleFavoriteName(1)
        state.toggleFavoriteName(99)

        val restored = AppState.fromContext(context)
        assertEquals(setOf(1, 42), restored.bookmarkedHadithIds)
        assertEquals(setOf(1, 99), restored.favoriteNameIds)
    }

    @Test
    fun `verify battery optimization helper and oem tips across manufacturers`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val brands = listOf("Samsung", "Xiaomi", "Huawei", "OPPO", "Vivo", "Google")
        for (brand in brands) {
            for (lang in AppLanguage.entries) {
                val tip = BatteryOptimizationHelper.getOemAutoStartTip(lang, brand)
                assertTrue("Tip blank for $brand in $lang", tip.isNotBlank())
            }
        }
        val intent = BatteryOptimizationHelper.buildBatteryOptimizationIntent(context)
        assertNotNull(intent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            assertTrue(
                intent.action == Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS ||
                    intent.action == Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            )
        }
    }

    @Test
    fun `verify navigation invariant, gregorian widget date, and daily verse widget builder`() {
        // Bottom bar keeps strictly 5 core tabs
        assertEquals(5, AppScreen.entries.count { it.showInBottomBar })
        assertFalse(AppScreen.KHATMAH.showInBottomBar)
        assertFalse(AppScreen.NAWAWI_HADITH.showInBottomBar)
        assertFalse(AppScreen.RUQYAH.showInBottomBar)
        assertFalse(AppScreen.ASMA_UL_HUSNA.showInBottomBar)

        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        state.setLanguage(AppLanguage.ARABIC)

        val now = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 16, 10, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val snapshot = PrayerWidgetUpdater.computeSnapshot(context, now)
        assertTrue(snapshot.gregorianDate.isNotBlank())
        // Must contain Western ASCII digits only (no Arabic-Indic ٠-٩)
        assertFalse(snapshot.gregorianDate.any { it in '\u0660'..'\u0669' })
        assertTrue(snapshot.gregorianDate.contains("2026"))

        val fullViews = PrayerWidgetUpdater.buildFullRemoteViews(context, snapshot)
        assertNotNull(fullViews)

        val dailyAyah = QuranRepository.getDailyAyah(now)
        for (lang in AppLanguage.entries) {
            val dailyViews = DailyVerseWidgetUpdater.buildDailyVerseRemoteViews(context, dailyAyah, lang)
            assertNotNull(dailyViews)
        }
    }

    @Test
    fun `verify all new enhancement localization keys resolve cleanly in AR EN FR`() {
        val newKeys = listOf(
            StringKey.RECITER_ISLAM_SOBHI,
            StringKey.RECITER_MUAIQLY,
            StringKey.RECITER_LUHAIDAN,
            StringKey.QURAN_CHOOSE_RECITER,
            StringKey.QURAN_DOWNLOAD_SURAH,
            StringKey.QURAN_DOWNLOADING_SURAH,
            StringKey.QURAN_SURAH_DOWNLOADED,
            StringKey.QURAN_DELETE_OFFLINE_AUDIO,
            StringKey.RECITER_DOWNLOADS_SUBTITLE,
            StringKey.RECITER_DOWNLOADED_COUNT,
            StringKey.RECITER_DOWNLOAD_BTN,
            StringKey.RECITER_STOP_CANCEL_BTN,
            StringKey.RECITER_DELETE_BTN,
            StringKey.RECITER_QUEUED_LABEL,
            StringKey.RECITER_DOWNLOAD_ALL_BTN,
            StringKey.RECITER_STOP_ALL_BTN,
            StringKey.RECITER_SEARCH_SURAH_HINT,
            StringKey.RECITER_AUDIO_ONLY_HINT,
            StringKey.RECITER_DOWNLOAD_FAILED_MSG,
            StringKey.QURAN_READ_NOW,
            StringKey.SHARE_AS_IMAGE,
            StringKey.AYAH_IMAGE_SHARED_ERROR,
            StringKey.NAV_KHATMAH,
            StringKey.TITLE_KHATMAH,
            StringKey.SUBTITLE_KHATMAH,
            StringKey.KHATMAH_START_PLAN,
            StringKey.KHATMAH_TARGET_DAYS,
            StringKey.KHATMAH_CURRENT_PAGE,
            StringKey.KHATMAH_TOTAL_PAGES,
            StringKey.KHATMAH_DAILY_PORTION,
            StringKey.KHATMAH_PAGES_UNIT,
            StringKey.KHATMAH_MARK_DONE,
            StringKey.KHATMAH_RESET_PLAN,
            StringKey.KHATMAH_COMPLETED_TITLE,
            StringKey.KHATMAH_COMPLETED_DESC,
            StringKey.KHATMAH_REMINDER_TITLE,
            StringKey.KHATMAH_REMINDER_BODY,
            StringKey.KHATMAH_DAYS_LEFT,
            StringKey.KHATMAH_CUSTOM_DAYS,
            StringKey.KHATMAH_PROGRESS_PERCENT,
            StringKey.AZKAR_DAILY_COMPLETED_PROGRESS,
            StringKey.AZKAR_OF_LABEL,
            StringKey.AZKAR_CATEGORY_COMPLETED_CELEBRATION,
            StringKey.PRE_FAJR_REMINDER_TITLE,
            StringKey.PRE_FAJR_REMINDER_DESC,
            StringKey.PRE_FAJR_NOTIF_TITLE,
            StringKey.JUMUAH_EARLY_REMINDER_TITLE,
            StringKey.JUMUAH_EARLY_REMINDER_DESC,
            StringKey.JUMUAH_EARLY_NOTIF_TITLE,
            StringKey.IQAMAH_REMINDER_TITLE,
            StringKey.IQAMAH_REMINDER_DESC,
            StringKey.IQAMAH_OFFSET_LABEL,
            StringKey.IQAMAH_CHANNEL_NAME,
            StringKey.IQAMAH_NOTIF_TITLE,
            StringKey.IQAMAH_NOTIF_BODY,
            StringKey.BATTERY_OPT_TITLE,
            StringKey.BATTERY_OPT_DESC,
            StringKey.BATTERY_OPT_EXEMPTED,
            StringKey.BATTERY_OPT_RESTRICTED,
            StringKey.BATTERY_OPT_ACTION,
            StringKey.BATTERY_OPT_DIALOG_TITLE,
            StringKey.BATTERY_OPT_DIALOG_BODY,
            StringKey.BATTERY_OPT_CONFIRM,
            StringKey.LOCATION_MODE_TITLE,
            StringKey.LOCATION_MODE_AUTO,
            StringKey.LOCATION_MODE_MANUAL,
            StringKey.OFFLINE_CITIES_COUNT,
            StringKey.QIBLA_CALIBRATION_WAVE_TITLE,
            StringKey.QIBLA_CALIBRATION_WAVE_DESC,
            StringKey.ISLAMIC_TREASURES_TITLE,
            StringKey.NAV_NAWAWI_HADITH,
            StringKey.TITLE_NAWAWI_HADITH,
            StringKey.SUBTITLE_NAWAWI_HADITH,
            StringKey.SEARCH_HADITH_HINT,
            StringKey.HADITH_BOOKMARK,
            StringKey.HADITH_BOOKMARKED,
            StringKey.HADITH_BENEFITS_LABEL,
            StringKey.ALL_HADITHS_TAB,
            StringKey.BOOKMARKED_HADITHS_TAB,
            StringKey.NO_BOOKMARKED_HADITHS,
            StringKey.NAV_RUQYAH,
            StringKey.TITLE_RUQYAH,
            StringKey.SUBTITLE_RUQYAH,
            StringKey.RUQYAH_QURAN_TAB,
            StringKey.RUQYAH_SUNNAH_TAB,
            StringKey.RUQYAH_PLAY_RECITATION,
            StringKey.RUQYAH_PAUSE_RECITATION,
            StringKey.RUQYAH_REPEAT_LABEL,
            StringKey.NAV_ASMA_UL_HUSNA,
            StringKey.TITLE_ASMA_UL_HUSNA,
            StringKey.SUBTITLE_ASMA_UL_HUSNA,
            StringKey.SEARCH_NAMES_HINT,
            StringKey.NAMES_FAVORITES_ONLY,
            StringKey.NAMES_ALL_TAB,
            StringKey.NAMES_MEANING_LABEL,
            StringKey.NAMES_QURAN_REF_LABEL,
            StringKey.KHATMAH_READ_PORTION_BTN,
            StringKey.DASHBOARD_AZKAR_DAILY_TITLE,
            StringKey.DASHBOARD_DAILY_TRACKERS_TITLE,
            StringKey.QURAN_PAGE_PAGER_MODE,
            StringKey.QURAN_LIST_MODE,
            StringKey.MUSHAF_PAGE_NUMBER
        )
        for (lang in AppLanguage.entries) {
            for (key in newKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify exhaustive localization completeness for every StringKey in AR EN FR`() {
        val forbiddenTokens = listOf("TODO", "FIXME", "???", "placeholder")
        for (lang in AppLanguage.entries) {
            for (key in StringKey.entries) {
                val direct = Translations.getDirect(key, lang)
                assertNotNull("Missing direct map entry for $key in $lang", direct)
                val value = direct!!.trim()
                assertTrue("Blank translation for $key in $lang", value.isNotEmpty())
                assertFalse("Key name leaked for $key in $lang", value == key.name)
                for (token in forbiddenTokens) {
                    assertFalse(
                        "Forbidden token '$token' in $key ($lang): $value",
                        value.contains(token, ignoreCase = true)
                    )
                }
            }
        }
    }

    @Test
    fun `verify exact alarm settings helper and AdhanAudioService lifecycle safety`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val exactIntent = PrayerNotificationScheduler.buildExactAlarmSettingsIntent(app)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            assertNotNull(exactIntent)
            assertEquals(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, exactIntent!!.action)
        }

        // Fajr (prayerId = 1) must select special Fajr Adhan; Dhuhr/Asr/Maghrib/Isha select standard Adhan
        assertEquals(R.raw.adhan_fajr, AdhanAudioService.resolveRawAudioRes(1, PrayerAlertMode.FULL_ADHAN))
        listOf(3, 4, 5, 6).forEach { id ->
            assertEquals(R.raw.adhan_full, AdhanAudioService.resolveRawAudioRes(id, PrayerAlertMode.FULL_ADHAN))
            assertEquals(R.raw.takbeer_short, AdhanAudioService.resolveRawAudioRes(id, PrayerAlertMode.SHORT_TAKBEER))
        }
        assertEquals(R.raw.takbeer_short, AdhanAudioService.resolveRawAudioRes(1, PrayerAlertMode.SHORT_TAKBEER))

        // Verify both full MP3 Adhan audio files are bundled cleanly (> 2 MB each)
        val fajrBytes = app.resources.openRawResource(R.raw.adhan_fajr).use { it.readBytes().size }
        val standardBytes = app.resources.openRawResource(R.raw.adhan_full).use { it.readBytes().size }
        assertTrue("Fajr Adhan MP3 should be full recording ($fajrBytes bytes)", fajrBytes > 2_000_000)
        assertTrue("Standard Adhan MP3 should be full recording ($standardBytes bytes)", standardBytes > 2_000_000)

        // Should never throw even on restricted environments for stop, Fajr start, or Asr start
        val fajrIntent = AdhanAudioService.startIntent(app, 1, "Fajr", PrayerAlertMode.FULL_ADHAN)
        assertEquals(1, fajrIntent.getIntExtra(AdhanAudioService.EXTRA_PRAYER_ID, -1))
        val asrIntent = AdhanAudioService.startIntent(app, 4, "Asr", PrayerAlertMode.FULL_ADHAN)
        assertEquals(AdhanAudioService.ACTION_START_ADHAN, asrIntent.action)
        val stopIntent = AdhanAudioService.stopIntent(app)
        assertEquals(AdhanAudioService.ACTION_STOP_ADHAN, stopIntent.action)

        val fajrController = org.robolectric.Robolectric.buildService(AdhanAudioService::class.java, fajrIntent)
        fajrController.create().startCommand(0, 1).destroy()

        val asrController = org.robolectric.Robolectric.buildService(AdhanAudioService::class.java, asrIntent)
        asrController.create().startCommand(0, 2).destroy()

        val stopController = org.robolectric.Robolectric.buildService(AdhanAudioService::class.java, stopIntent)
        stopController.create().startCommand(0, 3).destroy()
    }

    @Test
    fun `verify WorkManager watchdog schedules and executes prayer alarm reconciliation`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)

        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        state.setPrayerNotificationsEnabled(true)

        PrayerWorkScheduler.schedulePeriodicWatchdog(context)
        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(PrayerWorkScheduler.WATCHDOG_WORK_NAME)
            .get()
        assertEquals(1, workInfos.size)
        assertTrue(
            workInfos[0].state == WorkInfo.State.ENQUEUED ||
                workInfos[0].state == WorkInfo.State.RUNNING
        )

        val worker = TestListenableWorkerBuilder<PrayerAlarmWatchdogWorker>(context).build()
        val result = runBlocking { worker.doWork() }
        assertEquals(ListenableWorker.Result.success(), result)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val scheduled = Shadows.shadowOf(alarmManager).scheduledAlarms
        assertTrue("Watchdog should keep prayer alarms scheduled", scheduled.isNotEmpty())
    }

    @Test
    fun `verify QiblaMath non-finite guards and wraparound smoothing`() {
        assertEquals(0f, QiblaMath.normalizeDegrees(Float.NaN), 0.001f)
        assertEquals(0f, QiblaMath.normalizeDegrees(Float.POSITIVE_INFINITY), 0.001f)
        assertEquals(0f, QiblaMath.shortestSignedAngleDelta(Float.NaN, 120f), 0.001f)
        assertEquals(0f, QiblaMath.shortestSignedAngleDelta(90f, Float.NEGATIVE_INFINITY), 0.001f)
        assertEquals(0f, QiblaMath.computeMagneticDeclination(Double.NaN, 0.0), 0.001f)
        assertEquals("N", QiblaMath.cardinalDirectionLabel(Double.NaN))

        // Wraparound 358 -> 2 degrees should smooth forward across 0 rather than spinning backwards
        val smoothed = QiblaMath.smoothCircularAngle(currentDeg = 358f, targetDeg = 2f, alpha = 0.5f)
        assertEquals(0f, smoothed, 0.01f)
        assertEquals(-10f, QiblaMath.shortestSignedAngleDelta(5f, 355f), 0.001f)
        assertEquals("E", QiblaMath.cardinalDirectionLabel(90.0))
        assertEquals("SSE", QiblaMath.cardinalDirectionLabel(157.5))
    }

    @Test
    fun `verify QuranRepository single-pass normalizeArabic removes tashkeel and unifies letters`() {
        val raw = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        assertEquals("بسم الله الرحمن الرحيم", QuranRepository.normalizeArabic(raw))
        assertEquals("اهدي", QuranRepository.normalizeArabic("أَهْدِى"))
        assertEquals("الرحمه", QuranRepository.normalizeArabic("الرَّحْمَة"))
        assertEquals("", QuranRepository.normalizeArabic(""))
    }

    @Test
    fun `verify PrayerBootAndTimeReceiver reschedules alarms on quickboot action`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        state.setPrayerNotificationsEnabled(true)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        PrayerNotificationScheduler.cancelAllPrayers(context)

        val receiver = PrayerBootAndTimeReceiver()
        receiver.onReceive(context, Intent("android.intent.action.QUICKBOOT_POWERON"))

        val scheduled = Shadows.shadowOf(alarmManager).scheduledAlarms
        assertTrue("Quickboot receiver must reschedule upcoming prayer alarms", scheduled.isNotEmpty())
    }

    @Test
    fun `verify widget remoteViews build with widget_root and do not recycle bitmaps`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val now = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.NOVEMBER, 16, 15, 20, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val snapshot = PrayerWidgetUpdater.computeSnapshot(context, now)
        val circularBitmap = PrayerWidgetUpdater.createCircularWidgetBitmap(
            progressFraction = snapshot.progressFraction,
            isPostAdhanGrace = snapshot.isPostAdhanGrace
        )

        val circularViews = PrayerWidgetUpdater.buildCircularRemoteViews(context, snapshot, circularBitmap)
        val pillViews = PrayerWidgetUpdater.buildCountdownPillRemoteViews(context, snapshot)
        val stripViews = PrayerWidgetUpdater.buildStripRemoteViews(context, snapshot)
        val fullViews = PrayerWidgetUpdater.buildFullRemoteViews(context, snapshot)
        val dailyAyah = QuranRepository.getDailyAyah(now)
        val dailyViews = DailyVerseWidgetUpdater.buildDailyVerseRemoteViews(context, dailyAyah, AppLanguage.ARABIC)

        assertNotNull(circularViews)
        assertNotNull(pillViews)
        assertNotNull(stripViews)
        assertNotNull(fullViews)
        assertNotNull(dailyViews)
        // Bitmap MUST remain un-recycled for Binder IPC unparceling on ColorOS / MIUI launchers
        assertFalse("Widget circular bitmap must not be recycled after IPC assembly", circularBitmap.isRecycled)

        // All 5 widget layout XMLs must contain R.id.widget_root
        val inflater = android.view.LayoutInflater.from(context)
        val widgetLayouts = listOf(
            R.layout.widget_prayer_circular,
            R.layout.widget_prayer_countdown_pill,
            R.layout.widget_prayer_strip,
            R.layout.widget_prayer_full,
            R.layout.widget_daily_verse
        )
        for (layoutRes in widgetLayouts) {
            val root = inflater.inflate(layoutRes, null)
            assertNotNull("Layout $layoutRes must have @+id/widget_root", root.findViewById(R.id.widget_root))
        }

        circularBitmap.recycle()
    }

    @Test
    fun `verify MushafPageMapper covers all 604 pages and partitions surahs without loss`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Every page 1..604 must map to at least one valid Surah
        for (page in 1..KhatmahManager.TOTAL_MUSHAF_PAGES) {
            val ranges = MushafPageMapper.surahRangesForPage(page)
            assertTrue("Page $page should map to at least one surah", ranges.isNotEmpty())
        }

        // Page 1 contains Al-Fatihah; Page 604 contains 112, 113, 114
        val page1Surahs = MushafPageMapper.surahRangesForPage(1).map { it.first.number }
        assertTrue(1 in page1Surahs)
        val page604Surahs = MushafPageMapper.surahRangesForPage(604).map { it.first.number }
        assertEquals(listOf(112, 113, 114), page604Surahs)

        // Verify loading page 1 and page 604 yields real Ayahs from bundled assets
        runBlocking {
            val p1 = MushafPageMapper.loadPageContent(context, 1)
            assertEquals(1, p1.pageNumber)
            assertEquals(1, p1.juzNumber)
            assertTrue(p1.slices.isNotEmpty())
            assertEquals(7, p1.slices.first().ayahs.size)

            val p604 = MushafPageMapper.loadPageContent(context, 604)
            assertEquals(604, p604.pageNumber)
            assertEquals(30, p604.juzNumber)
            assertEquals(3, p604.slices.size)
            assertEquals(listOf(112, 113, 114), p604.slices.map { it.surah.number })
        }

        // Partition test: slicing Al-Baqarah across pages 2..49 preserves all ayahs in order
        val dummyAyahs = (1..286).map { num ->
            Ayah(
                id = num,
                surahNumber = 2,
                ayahNumber = num,
                arabicText = "آية $num",
                surahArabicName = "البقرة",
                surahEnglishName = "Al-Baqarah",
                surahFrenchName = "Al-Baqara"
            )
        }
        val combined = mutableListOf<Int>()
        for (page in 2..49) {
            combined.addAll(MushafPageMapper.sliceAyahsForPage(dummyAyahs, page, 2, 49).map { it.ayahNumber })
        }
        assertEquals((1..286).toList(), combined)
    }

    @Test
    fun `verify canonical 30-juz mapping and ayat al-kursi mushaf page`() {
        assertEquals(30, MushafPageMapper.JUZ_START_PAGES.size)
        assertEquals(1, MushafPageMapper.juzForPage(1))
        assertEquals(1, MushafPageMapper.juzForPage(21))
        assertEquals(2, MushafPageMapper.juzForPage(22))
        assertEquals(6, MushafPageMapper.juzForPage(120))
        assertEquals(7, MushafPageMapper.juzForPage(121))
        assertEquals(29, MushafPageMapper.juzForPage(581))
        assertEquals(30, MushafPageMapper.juzForPage(582))
        assertEquals(30, MushafPageMapper.juzForPage(604))

        assertEquals(42, MushafPageMapper.pageForAyah(2, 255))
    }

    @Test
    fun `verify offline quran sqlite fts4 arabic search and single surah search`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking {
            val arBasmalResults = QuranRepository.searchAllAyahs(context, "الرحمن")
            assertTrue("Arabic search for الرحمن should return ayahs", arBasmalResults.isNotEmpty())

            val arKursiResults = QuranRepository.searchAllAyahs(context, "الله لا اله الا هو")
            assertTrue(
                "Arabic search for Ayat al-Kursi phrase should match Al-Baqarah 2:255",
                arKursiResults.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 255 }
            )

            // Uthmani multi-word & modern Arabic spelling coverage across 6,236 ayahs
            val dhalikKitabResults = QuranRepository.searchAllAyahs(context, "ذلك الكتاب")
            assertTrue(
                "Modern Arabic 'ذلك الكتاب' must match Uthmani 'ذَٰلِكَ ٱلْكِتَٰبُ' (2:2)",
                dhalikKitabResults.firstOrNull()?.let { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 2 } == true
            )

            val yaAyyuhaResults = QuranRepository.searchAllAyahs(context, "يا أيها الذين آمنوا")
            assertTrue(
                "'يا أيها الذين آمنوا' must match Uthmani 'يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟'",
                yaAyyuhaResults.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 104 }
            )

            val baniIsraelResults = QuranRepository.searchAllAyahs(context, "بني إسرائيل")
            assertTrue(
                "'بني إسرائيل' must match Uthmani 'يَٰبَنِىٓ إِسْرَٰٓءِيلَ' (2:40)",
                baniIsraelResults.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 40 }
            )

            val ibrahimResults = QuranRepository.searchAllAyahs(context, "إبراهيم")
            assertTrue(
                "'إبراهيم' must match Uthmani 'إِبْرَٰهِۦمَ' (2:124)",
                ibrahimResults.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 124 }
            )

            val shayResults = QuranRepository.searchAllAyahs(context, "شيئا")
            assertTrue(
                "'شيئا' must match Uthmani 'شَيْـًٔا' (2:48)",
                shayResults.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 48 }
            )

            val akhiraPhraseResults = QuranRepository.searchAllAyahs(context, "الآخرة هم يوقنون")
            assertTrue(
                "'الآخرة هم يوقنون' must match Uthmani 'وَبِٱلْءَاخِرَةِ هُمْ يُوقِنُونَ' (2:4)",
                akhiraPhraseResults.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 4 }
            )

            // Smart Surah:Ayah reference queries
            val refColon = QuranRepository.searchAllAyahs(context, "2:255")
            assertEquals(2 to 255, refColon.firstOrNull()?.let { it.ayah.surahNumber to it.ayah.ayahNumber })

            val refArabicColon = QuranRepository.searchAllAyahs(context, "٢:٢٥٥")
            assertEquals(2 to 255, refArabicColon.firstOrNull()?.let { it.ayah.surahNumber to it.ayah.ayahNumber })

            val refNamed = QuranRepository.searchAllAyahs(context, "البقرة 255")
            assertEquals(2 to 255, refNamed.firstOrNull()?.let { it.ayah.surahNumber to it.ayah.ayahNumber })

            // Global Quran search resolves Surah names with/without prefixes & Arabic digits
            assertTrue(QuranRepository.searchCuratedSurahs("الكهف").any { it.number == 18 })
            assertTrue(QuranRepository.searchCuratedSurahs("سورة الكهف").any { it.number == 18 })
            assertTrue(QuranRepository.searchCuratedSurahs("Surah Al-Kahf").any { it.number == 18 })
            assertTrue(QuranRepository.searchCuratedSurahs("١٨").any { it.number == 18 })

            // Quran translations were removed, so foreign translation words return empty results
            val enResults = QuranRepository.searchAllAyahs(context, "mercy")
            assertTrue("Quran translation search should be removed", enResults.isEmpty())

            val frResults = QuranRepository.searchAllAyahs(context, "miséricorde")
            assertTrue("Quran translation search should be removed", frResults.isEmpty())

            // Single-Surah search inspects only the opened Surah's ayahs
            val baqarahSurah = QuranRepository.curatedSurahs.first { it.number == 2 }
            val baqarahLoad = QuranRepository.loadSurahAyahs(context, baqarahSurah) as com.example.data.quran.SurahLoadState.Success
            val inSurahPhrase = QuranRepository.searchAyahsInSurah(baqarahLoad.ayahs, "ذلك الكتاب")
            assertTrue(inSurahPhrase.any { it.ayahNumber == 2 })
            assertTrue(inSurahPhrase.all { it.surahNumber == 2 })

            val inSurahArabicDigits = QuranRepository.searchAyahsInSurah(baqarahLoad.ayahs, "آية ٢٥٥")
            assertEquals(listOf(255), inSurahArabicDigits.map { it.ayahNumber })

            val kahfSurah = QuranRepository.curatedSurahs.first { it.number == 18 }
            val kahfLoad = QuranRepository.loadSurahAyahs(context, kahfSurah) as com.example.data.quran.SurahLoadState.Success
            val caveMatches = QuranRepository.searchAyahsInSurah(kahfLoad.ayahs, "الكهف")
            assertTrue(caveMatches.isNotEmpty())
            assertTrue(caveMatches.all { it.surahNumber == 18 })

            // Highlight ranges align cleanly to matched Uthmani words
            val baqarahAyah2Text = baqarahLoad.ayahs[1].arabicText
            val highlightRanges = com.example.core.CoreUtils.findArabicHighlightRanges(baqarahAyah2Text, "ذلك الكتاب")
            assertEquals(2, highlightRanges.size)
        }
    }

    @Test
    fun `verify khatmah auto sync respects toggle and completed state`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_khatmah_autosync", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        KhatmahManager.startNewPlan(prefs, targetDays = 30, startPage = 10)

        val disabledResult = KhatmahManager.syncPageFromReader(prefs, page = 45, autoSyncEnabled = false)
        assertNull(disabledResult)
        assertEquals(10, KhatmahManager.loadPlan(prefs).safeCurrentPage)

        val syncedResult = KhatmahManager.syncPageFromReader(prefs, page = 45, autoSyncEnabled = true)
        assertNotNull(syncedResult)
        assertEquals(45, syncedResult?.safeCurrentPage)
        assertEquals(45, KhatmahManager.loadPlan(prefs).safeCurrentPage)

        // Completed Khatmah must not revert or advance page on reader sync
        val completedPlan = KhatmahManager.loadPlan(prefs).copy(
            currentPage = KhatmahManager.TOTAL_MUSHAF_PAGES,
            status = KhatmahStatus.COMPLETED
        )
        KhatmahManager.savePlan(prefs, completedPlan)
        val afterCompletedSync = KhatmahManager.syncPageFromReader(prefs, page = 12, autoSyncEnabled = true)
        assertEquals(KhatmahStatus.COMPLETED, afterCompletedSync?.status)
        assertEquals(KhatmahManager.TOTAL_MUSHAF_PAGES, KhatmahManager.loadPlan(prefs).safeCurrentPage)
    }

    @Test
    fun `verify quran media service lifecycle and player speed repeat controls`() {
        assertFalse(QuranMediaService.isServiceRunning)
        val serviceCtrl = Robolectric.buildService(QuranMediaService::class.java).create()
        assertTrue(QuranMediaService.isServiceRunning)
        val controller = serviceCtrl.destroy()
        assertFalse(QuranMediaService.isServiceRunning)
        assertNotNull(controller.get())

        val context = ApplicationProvider.getApplicationContext<Context>()
        val playerController = QuranAudioPlayerController(context) { { _ -> } }
        assertEquals(1.0f, playerController.playbackSpeed, 0.01f)
        assertFalse(playerController.repeatAyahEnabled)

        playerController.cyclePlaybackSpeed()
        assertEquals(1.25f, playerController.playbackSpeed, 0.01f)
        playerController.cyclePlaybackSpeed()
        assertEquals(1.5f, playerController.playbackSpeed, 0.01f)
        playerController.cyclePlaybackSpeed()
        assertEquals(0.75f, playerController.playbackSpeed, 0.01f)
        playerController.cyclePlaybackSpeed()
        assertEquals(1.0f, playerController.playbackSpeed, 0.01f)

        playerController.toggleRepeatAyah()
        assertTrue(playerController.repeatAyahEnabled)
        playerController.toggleRepeatAyah()
        assertFalse(playerController.repeatAyahEnabled)

        playerController.detachFromUi()
    }

    @Test
    fun `verify reciter download worker returns success for downloaded surah`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)

        val reciter = QuranReciter.ISLAM_SOBHI
        val surahNum = 1
        val dummyFile = QuranAudioHelper.getLocalFullSurahFile(context, reciter, surahNum)
        dummyFile.parentFile?.mkdirs()
        dummyFile.writeBytes(ByteArray(256) { 1 })

        try {
            val input = workDataOf(
                ReciterDownloadWorker.KEY_RECITER_ID to reciter.id,
                ReciterDownloadWorker.KEY_SURAH_NUMBER to surahNum,
                ReciterDownloadWorker.KEY_TOTAL_AYAHS to 7
            )
            val worker = TestListenableWorkerBuilder<ReciterDownloadWorker>(context)
                .setInputData(input)
                .build()
            val result = runBlocking { worker.doWork() }
            assertEquals(ListenableWorker.Result.success(), result)
        } finally {
            QuranAudioHelper.deleteDownloadedSurah(context, reciter, surahNum)
        }
    }

    @Test
    fun `verify islamic datasets contain zero ellipsis truncations`() {
        for (item in RuqyahData.quranicItems) {
            assertFalse("Ruqyah quranic item ${item.id} contains ellipsis", item.arabicText.contains("...") || item.arabicText.contains("…"))
            assertFalse("Ruqyah quranic EN ${item.id} contains ellipsis", item.englishTranslation.contains("...") || item.englishTranslation.contains("…"))
            assertFalse("Ruqyah quranic FR ${item.id} contains ellipsis", item.frenchTranslation.contains("...") || item.frenchTranslation.contains("…"))
        }
        for (dua in RuqyahData.sunnahDuas) {
            assertFalse("Ruqyah sunnah ${dua.id} contains ellipsis", dua.arabicText.contains("...") || dua.arabicText.contains("…"))
            assertFalse("Ruqyah sunnah EN ${dua.id} contains ellipsis", dua.englishTranslation.contains("...") || dua.englishTranslation.contains("…"))
            assertFalse("Ruqyah sunnah FR ${dua.id} contains ellipsis", dua.frenchTranslation.contains("...") || dua.frenchTranslation.contains("…"))
        }
        for (hadith in NawawiHadithData.allHadiths) {
            assertFalse("Hadith #${hadith.id} AR contains ellipsis", hadith.arabicText.contains("...") || hadith.arabicText.contains("…"))
            assertFalse("Hadith #${hadith.id} EN contains ellipsis", hadith.englishTranslation.contains("...") || hadith.englishTranslation.contains("…"))
            assertFalse("Hadith #${hadith.id} FR contains ellipsis", hadith.frenchTranslation.contains("...") || hadith.frenchTranslation.contains("…"))
        }
        for (zikr in AzkarRepository.getAllAzkar()) {
            assertFalse("Zikr ${zikr.id} AR contains ellipsis", zikr.arabicText.contains("...") || zikr.arabicText.contains("…"))
            assertFalse("Zikr ${zikr.id} EN contains ellipsis", zikr.englishTranslation.contains("...") || zikr.englishTranslation.contains("…"))
            assertFalse("Zikr ${zikr.id} FR contains ellipsis", zikr.frenchTranslation.contains("...") || zikr.frenchTranslation.contains("…"))
        }
    }

    @Test
    fun `verify PrayerWidgetUpdater respects custom timezone, high latitude rule, and manual offsets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        state.setUserLocation(59.3293, 18.0686, "Stockholm", isGps = false, recommendedMethodId = 3)
        state.setUserTimeZoneId("Europe/Stockholm")
        state.setHighLatitudeRule(HighLatitudeRule.ANGLE_BASED)

        val summerMorning = Calendar.getInstance(TimeZone.getTimeZone("Europe/Stockholm")).apply {
            set(2026, Calendar.JUNE, 21, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val baselineSnapshot = PrayerWidgetUpdater.computeSnapshot(context, summerMorning)
        val baselineDhuhr = baselineSnapshot.orderedFivePrayers.first { it.id == 3 }.time24

        // Shift Dhuhr by +15 minutes and verify widget slot advances by exactly 15 minutes
        state.setManualPrayerOffset(3, 15)
        val shiftedSnapshot = PrayerWidgetUpdater.computeSnapshot(context, summerMorning)
        val shiftedDhuhr = shiftedSnapshot.orderedFivePrayers.first { it.id == 3 }.time24

        fun toMinutes(hhmm: String): Int {
            val parts = hhmm.split(":")
            return parts[0].toInt() * 60 + parts[1].toInt()
        }
        assertEquals(15, toMinutes(shiftedDhuhr) - toMinutes(baselineDhuhr))
        assertTrue(shiftedSnapshot.gregorianDate.contains("2026"))
    }

    @Test
    fun `verify daily prayer tracker toggles, streak calculation, and persistence`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        assertTrue(state.completedDailyPrayers.isEmpty())
        assertEquals(0, state.prayerStreakDays)

        val obligatoryIds = listOf(1, 3, 4, 5, 6)
        obligatoryIds.dropLast(1).forEach { id ->
            state.toggleDailyPrayerCompleted(id)
        }
        assertEquals(4, state.completedDailyPrayers.size)
        assertEquals(0, state.prayerStreakDays)

        // Completing the 5th obligatory prayer increments streak
        state.toggleDailyPrayerCompleted(6)
        assertEquals(5, state.completedDailyPrayers.size)
        assertEquals(1, state.prayerStreakDays)

        // Verify persistence across AppState re-instantiation
        val restored = AppState.fromContext(context)
        assertEquals(setOf(1, 3, 4, 5, 6), restored.completedDailyPrayers)
        assertEquals(1, restored.prayerStreakDays)

        // Unchecking a prayer decrements the streak back to 0
        restored.toggleDailyPrayerCompleted(6)
        assertEquals(4, restored.completedDailyPrayers.size)
        assertEquals(0, restored.prayerStreakDays)
    }

    @Test
    fun `verify play policy app name length and widget providers declare preview metadata`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val appName = app.getString(R.string.app_name)
        assertTrue("App name '$appName' must be <= 30 chars", appName.length <= 30)
        assertFalse("App name must not be all caps", appName == appName.uppercase() && appName.any { it.isLetter() })

        val widgetIntent = Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
            `package` = app.packageName
        }
        @Suppress("DEPRECATION")
        val receivers = app.packageManager.queryBroadcastReceivers(
            widgetIntent,
            android.content.pm.PackageManager.GET_META_DATA
        )
        assertEquals(5, receivers.size)

        val androidNs = "http://schemas.android.com/apk/res/android"
        for (resolveInfo in receivers) {
            val metaXmlRes = resolveInfo.activityInfo.metaData?.getInt("android.appwidget.provider") ?: 0
            assertTrue("Missing provider XML for ${resolveInfo.activityInfo.name}", metaXmlRes != 0)
            var foundPreviewImage = false
            var foundPreviewLayout = false
            app.resources.getXml(metaXmlRes).use { parser ->
                var eventType = parser.eventType
                while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                    if (eventType == org.xmlpull.v1.XmlPullParser.START_TAG && parser.name == "appwidget-provider") {
                        foundPreviewImage = parser.getAttributeResourceValue(androidNs, "previewImage", 0) != 0
                        foundPreviewLayout = parser.getAttributeResourceValue(androidNs, "previewLayout", 0) != 0
                    }
                    eventType = parser.next()
                }
            }
            assertTrue("${resolveInfo.activityInfo.name} must declare android:previewImage", foundPreviewImage)
            assertTrue("${resolveInfo.activityInfo.name} must declare android:previewLayout", foundPreviewLayout)
        }
    }

    @Test
    fun `verify midnight rollover clears completed prayers, preserves consecutive streak, and resets missed streak`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()

        val state = AppState.fromContext(context)
        val obligatoryIds = listOf(1, 3, 4, 5, 6)

        // Day 1: complete all 5 obligatory prayers -> streak = 1
        obligatoryIds.forEach { id ->
            state.toggleDailyPrayerCompleted(id, todaySig = "2026-11-16")
        }
        assertEquals(5, state.completedDailyPrayers.size)
        assertEquals(1, state.prayerStreakDays)

        // Same day refresh must not reset anything
        assertFalse(state.checkAndRefreshDailyPrayersIfNewDay("2026-11-16"))
        assertEquals(5, state.completedDailyPrayers.size)
        assertEquals(1, state.prayerStreakDays)

        // Consecutive Day 2 rollover clears today's checkmarks while preserving streak = 1
        assertTrue(state.checkAndRefreshDailyPrayersIfNewDay("2026-11-17"))
        assertTrue(state.completedDailyPrayers.isEmpty())
        assertEquals(1, state.prayerStreakDays)

        // Completing Day 2 advances streak to 2
        obligatoryIds.forEach { id ->
            state.toggleDailyPrayerCompleted(id, todaySig = "2026-11-17")
        }
        assertEquals(2, state.prayerStreakDays)

        // Skipping Day 3 ("2026-11-18") and rolling over to Day 4 ("2026-11-19") resets streak to 0
        assertTrue(state.checkAndRefreshDailyPrayersIfNewDay("2026-11-19"))
        assertTrue(state.completedDailyPrayers.isEmpty())
        assertEquals(0, state.prayerStreakDays)
    }

    @Test
    fun `verify pre-fajr, jumuah early, and iqamah idempotency guards prevent duplicate same-day delivery`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        app.getSharedPreferences("noor_prayer_notif_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("noor_prayer_cache_v1", Context.MODE_PRIVATE).edit().clear().commit()

        val state = AppState.fromContext(app)
        state.setPreFajrReminderEnabled(true)
        state.setJumuahEarlyReminderEnabled(true)
        state.setIqamahNotificationEnabled(true)

        val receiver = PrayerAlarmReceiver()
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notifManager.cancelAll()

        val dateKey = "2026-11-13"

        // Send Pre-Fajr twice for the same date
        repeat(2) {
            receiver.onReceive(
                app,
                Intent(app, PrayerAlarmReceiver::class.java).apply {
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 1)
                    putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, PrayerNotificationScheduler.KIND_PRE_FAJR)
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_DATE_KEY, dateKey)
                }
            )
        }
        assertTrue(PrayerNotificationScheduler.wasPreFajrFired(app, dateKey))

        // Send Jumuah Early twice for the same date
        repeat(2) {
            receiver.onReceive(
                app,
                Intent(app, PrayerAlarmReceiver::class.java).apply {
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 3)
                    putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, PrayerNotificationScheduler.KIND_JUMUAH_EARLY)
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_DATE_KEY, dateKey)
                }
            )
        }
        assertTrue(PrayerNotificationScheduler.wasJumuahEarlyFired(app, dateKey))

        // Send Iqamah twice for the same prayer/date/time
        repeat(2) {
            receiver.onReceive(
                app,
                Intent(app, PrayerAlarmReceiver::class.java).apply {
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, 4)
                    putExtra(PrayerNotificationScheduler.EXTRA_NOTIFICATION_KIND, PrayerNotificationScheduler.KIND_IQAMAH)
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_DATE_KEY, dateKey)
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_TIME_STR, "15:20")
                }
            )
        }
        assertTrue(PrayerNotificationScheduler.wasIqamahFired(app, dateKey, 4, "15:20"))

        // Only 3 distinct notifications (one per kind) should have been posted
        val activeNotifications = Shadows.shadowOf(notifManager).allNotifications
        assertEquals(3, activeNotifications.size)
    }

    @Test
    fun `verify dagger-alif normalization and tashkeel-free search across quran, hadith, and asma`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("الصلاه", QuranRepository.normalizeArabic("ٱلصَّلَوٰةِ"))

        runBlocking {
            val kitabResults = QuranRepository.searchAllAyahs(context, "الكتاب")
            assertTrue("Search for الكتاب must match Quranic dagger-alif spelling", kitabResults.isNotEmpty())

            val salahResults = QuranRepository.searchAllAyahs(context, "الصلاة")
            assertTrue("Search for الصلاة must match ٱلصَّلَوٰةِ", salahResults.isNotEmpty())
        }

        // Nawawi Hadith & Asma ul Husna Arabic search without tashkeel
        val hadithMatches = NawawiHadithData.search("النيات")
        assertTrue("Nawawi search without tashkeel must match Hadith #1", hadithMatches.any { it.id == 1 })

        val namesMatches = AsmaUlHusnaData.search("الرحمن")
        assertTrue("Asma ul Husna search without tashkeel must match Ar-Rahman", namesMatches.any { it.id == 1 })
    }

    @Test
    fun `verify BootAndTimeReceiver handles DATE_CHANGED, ignores unknown actions, and cancelAllPrayers cleans alarms`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        state.setPrayerNotificationsEnabled(true)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)

        PrayerNotificationScheduler.cancelAllPrayers(context)
        assertTrue("All scheduled prayer alarms should be cleared", shadowAlarmManager.scheduledAlarms.isEmpty())

        val receiver = PrayerBootAndTimeReceiver()

        // Unrecognized or spoofed action must be dropped without scheduling alarms
        receiver.onReceive(context, Intent("com.malicious.ACTION_SPOOFED"))
        assertTrue("Unknown action must not schedule alarms", shadowAlarmManager.scheduledAlarms.isEmpty())

        // Valid DATE_CHANGED action must reschedule upcoming prayer alarms
        receiver.onReceive(context, Intent(Intent.ACTION_DATE_CHANGED))
        assertTrue("DATE_CHANGED receiver must reschedule upcoming prayer alarms", shadowAlarmManager.scheduledAlarms.isNotEmpty())
        val fajrPendingAfter = PendingIntent.getBroadcast(
            context,
            PrayerNotificationScheduler.REQUEST_CODE_BASE + 1,
            Intent(context, PrayerAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull("Fajr PendingIntent should exist after DATE_CHANGED reschedule", fajrPendingAfter)

        // Cancelling prayer, Friday, and daily Sunnah alarms must leave zero scheduled alarms
        PrayerNotificationScheduler.cancelAllPrayers(context)
        FridayReminderScheduler.cancelFridayReminders(context)
        DailySunnahReminderManager.cancelAll(context)

        val fajrPendingCancelled = PendingIntent.getBroadcast(
            context,
            PrayerNotificationScheduler.REQUEST_CODE_BASE + 1,
            Intent(context, PrayerAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNull("Fajr PendingIntent should be cancelled cleanly", fajrPendingCancelled)
        assertTrue("All prayer/sunnah alarms must be cancelled cleanly", shadowAlarmManager.scheduledAlarms.isEmpty())
    }

    @Test
    fun `verify CoreUtils joinLocalized uses locale-appropriate separator for AR EN FR`() {
        val parts = listOf("Cairo", "Egypt")
        assertEquals("Cairo, Egypt", CoreUtils.joinLocalized(AppLanguage.ENGLISH, parts))
        assertEquals("Cairo, Egypt", CoreUtils.joinLocalized(AppLanguage.FRENCH, parts))
        assertEquals("Cairo، Egypt", CoreUtils.joinLocalized(AppLanguage.ARABIC, parts))
    }

    @Test
    fun `verify dagger alif after ya normalization, musa matching, and fatiha BOM stripping`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val yaNormalized = CoreUtils.normalizeArabic("يَٰٓأَيُّهَا", preserveDaggerAlifVariant = true)
        assertTrue("Ya + dagger alif must keep initial ya: $yaNormalized", yaNormalized.startsWith("يا"))
        assertTrue(CoreUtils.matchesNormalizedArabic("يَٰٓأَيُّهَا النَّاسُ", "ياايها"))
        assertTrue(CoreUtils.matchesNormalizedArabic("يَٰمُوسَىٰ", "موسى"))

        val fatihaMeta = QuranRepository.curatedSurahs.first()
        val loaded = runBlocking { QuranRepository.loadSurahAyahs(context, fatihaMeta) }
        assertTrue(loaded is SurahLoadState.Success)
        val firstAyah = (loaded as SurahLoadState.Success).ayahs.first()
        assertFalse("First ayah must not start with UTF-8 BOM", firstAyah.arabicText.startsWith("\uFEFF"))
    }

    @Test
    fun `verify RuqyahData returns empty translation in Arabic mode`() {
        RuqyahData.quranicItems.forEach { item ->
            assertEquals("", item.translation(AppLanguage.ARABIC))
            assertTrue(item.translation(AppLanguage.ENGLISH).isNotBlank())
        }
        RuqyahData.sunnahDuas.forEach { dua ->
            assertEquals("", dua.translation(AppLanguage.ARABIC))
            assertTrue(dua.translation(AppLanguage.FRENCH).isNotBlank())
        }
    }

    @Test
    fun `verify HighLatitudeRule NONE automatically falls back to ANGLE_BASED above 48 deg`() {
        val stockholmTz = TimeZone.getTimeZone("Europe/Stockholm")
        val summer = Calendar.getInstance(stockholmTz).apply {
            set(2026, Calendar.JUNE, 21, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val autoSchedule = PrayerTimesCalculator.calculateSchedule(
            latitude = 59.3293,
            longitude = 18.0686,
            cityName = "Stockholm",
            methodId = 3,
            asrHanafi = false,
            language = AppLanguage.ENGLISH,
            calendar = summer,
            timeZone = stockholmTz,
            highLatitudeRule = HighLatitudeRule.NONE
        )
        val explicitAngle = PrayerTimesCalculator.calculateSchedule(
            latitude = 59.3293,
            longitude = 18.0686,
            cityName = "Stockholm",
            methodId = 3,
            asrHanafi = false,
            language = AppLanguage.ENGLISH,
            calendar = summer,
            timeZone = stockholmTz,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED
        )
        assertEquals(
            explicitAngle.prayers.first { it.id == 1 }.time24,
            autoSchedule.prayers.first { it.id == 1 }.time24
        )
        assertEquals(
            explicitAngle.prayers.first { it.id == 6 }.time24,
            autoSchedule.prayers.first { it.id == 6 }.time24
        )
    }

    @Test
    fun `verify lastReadPosition is independent from manual bookmark and hydrates via DataStore`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorSettingsRepository.getInstance(context)
        runBlocking {
            repo.editBlocking {
                it.clear()
                it[NoorPrefKeys.LAST_READ_SURAH] = 18
                it[NoorPrefKeys.LAST_READ_AYAH] = 10
                it[NoorPrefKeys.SLEEP_AZKAR_REMINDER_ENABLED] = true
            }
        }

        val hydratedState = AppState(repository = repo)
        assertEquals(18, hydratedState.lastReadPosition?.surahNumber)
        assertEquals(10, hydratedState.lastReadPosition?.ayahNumber)
        assertTrue(hydratedState.sleepAzkarReminderEnabled)

        val state = AppState.fromContext(context)
        state.saveQuranBookmark(surahNumber = 2, ayahNumber = 255)
        state.saveLastReadPosition(surahNumber = 36, ayahNumber = 12)
        runBlocking { repo.awaitPendingWrites() }

        assertEquals(2, state.quranBookmark?.surahNumber)
        assertEquals(255, state.quranBookmark?.ayahNumber)
        assertEquals(36, state.lastReadPosition?.surahNumber)
        assertEquals(12, state.lastReadPosition?.ayahNumber)
        assertTrue(state.resumeLastReadOrBookmark())
        assertEquals(36, state.requestedSurahToOpen)
        assertEquals(12, state.requestedAyahToScroll)
        assertEquals(AppScreen.QURAN, state.currentScreen)

        val restoredFromRepo = AppState.fromContext(context)
        assertEquals(2, restoredFromRepo.quranBookmark?.surahNumber)
        assertEquals(255, restoredFromRepo.quranBookmark?.ayahNumber)
        assertEquals(36, restoredFromRepo.lastReadPosition?.surahNumber)
        assertEquals(12, restoredFromRepo.lastReadPosition?.ayahNumber)
    }

    @Test
    fun `verify DailySunnahReminderManager sleep azkar scheduling and same-day deduplication`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        NoorSettingsRepository.getInstance(app).clearAllBlocking()
        app.getSharedPreferences("noor_sunnah_fired_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        val state = AppState.fromContext(app)
        state.setAzkarRemindersEnabled(false)
        state.setFastingRemindersEnabled(false)
        state.setSleepAzkarReminderEnabled(true)

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        DailySunnahReminderManager.cancelAll(app)
        DailySunnahReminderManager.rescheduleAll(app)

        val sleepPending = PendingIntent.getBroadcast(
            app,
            DailySunnahReminderManager.REQUEST_CODE_AZKAR_SLEEP,
            Intent(app, PrayerAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull("Sleep Azkar reminder PendingIntent should be scheduled", sleepPending)
        assertTrue(shadowAlarmManager.scheduledAlarms.isNotEmpty())

        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notifManager.cancelAll()
        val fixedNow = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 26, 22, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        assertTrue(
            DailySunnahReminderManager.tryDeliverSunnahReminder(
                context = app,
                kind = DailySunnahReminderManager.KIND_AZKAR_SLEEP,
                nowCalendar = fixedNow
            )
        )
        assertFalse(
            DailySunnahReminderManager.tryDeliverSunnahReminder(
                context = app,
                kind = DailySunnahReminderManager.KIND_AZKAR_SLEEP,
                nowCalendar = fixedNow
            )
        )
        assertEquals(1, Shadows.shadowOf(notifManager).allNotifications.size)
        DailySunnahReminderManager.cancelAll(app)
    }

    @Test
    fun `verify PrayerAlarmReceiver handles ACTION_STOP_ADHAN broadcast and clears alerts`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerAlertNotifier.ensureChannel(app)

        val receiver = PrayerAlarmReceiver()
        receiver.onReceive(
            app,
            Intent(app, PrayerAlarmReceiver::class.java).apply {
                action = AdhanAudioService.ACTION_STOP_ADHAN
            }
        )
        assertEquals(0, Shadows.shadowOf(notifManager).allNotifications.size)
    }

    @Test
    fun `verify PrayerWidgetUpdater schedules post-Adhan progress ticks and preserves chronological slots`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        state.setLanguage(AppLanguage.ARABIC)

        val casaTz = java.util.TimeZone.getTimeZone("Africa/Casablanca")
        val preAdhanCal = java.util.Calendar.getInstance(casaTz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 30, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val preAdhanSnapshot = PrayerWidgetUpdater.computeSnapshot(context, preAdhanCal)
        assertFalse(preAdhanSnapshot.isPostAdhanGrace)
        assertEquals(listOf(1, 3, 4, 5, 6), preAdhanSnapshot.orderedFivePrayers.map { it.id })

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        PrayerWidgetUpdater.cancelRolloverAlarm(context)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)

        PrayerWidgetUpdater.scheduleWidgetRefreshAlarms(context, preAdhanSnapshot, preAdhanCal.timeInMillis)
        val preAdhanAlarms = shadowAlarmManager.scheduledAlarms
        assertTrue(preAdhanAlarms.any { it.type == AlarmManager.RTC_WAKEUP })
        val normalTick = preAdhanAlarms.firstOrNull { it.type == AlarmManager.RTC }
        assertNotNull("Pre-Adhan window should use non-wakeup RTC progress refresh", normalTick)
        assertTrue(
            normalTick!!.triggerAtTime - preAdhanCal.timeInMillis >=
                PrayerWidgetUpdater.MIN_NORMAL_PROGRESS_TICK_INTERVAL_MS
        )

        // Post-Adhan 30-minute red window: 25m after Adhan must still be actively ticking (83% progress)
        val dhuhrSlot = preAdhanSnapshot.orderedFivePrayers.first { it.id == 3 }
        val parts = dhuhrSlot.time24.split(":").map { it.toInt() }
        val postAdhan25mCal = java.util.Calendar.getInstance(casaTz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 30, parts[0], parts[1], 0)
            set(java.util.Calendar.MILLISECOND, 0)
            add(java.util.Calendar.MINUTE, 25)
        }
        val postAdhanSnapshot = PrayerWidgetUpdater.computeSnapshot(context, postAdhan25mCal)
        assertTrue(postAdhanSnapshot.isPostAdhanGrace)
        assertEquals(83, postAdhanSnapshot.progressPercent)

        PrayerWidgetUpdater.cancelRolloverAlarm(context)
        PrayerWidgetUpdater.scheduleWidgetRefreshAlarms(context, postAdhanSnapshot, postAdhan25mCal.timeInMillis)
        val tickPi = PendingIntent.getBroadcast(
            context,
            PrayerWidgetUpdater.PROGRESS_TICK_REQUEST_CODE,
            Intent(context, com.example.widgets.PrayerWidgetRolloverReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull("Post-Adhan 30m red window must schedule progress tick", tickPi)
        val postAdhanTickAlarm = shadowAlarmManager.scheduledAlarms.minByOrNull { it.triggerAtTime }
        assertNotNull(postAdhanTickAlarm)
        assertTrue(
            "Next post-Adhan red tick should fire within 60s",
            postAdhanTickAlarm!!.triggerAtTime - postAdhan25mCal.timeInMillis <= 60_000L
        )

        PrayerWidgetUpdater.cancelRolloverAlarm(context)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)

        val stripViews = PrayerWidgetUpdater.buildStripRemoteViews(context, preAdhanSnapshot)
        assertNotNull(stripViews)
    }

    @Test
    fun `verify widget ProgressBar draws strictly RTL in Arabic and LTR in English for orange and 30m red states`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)
        val rtlConfig = android.content.res.Configuration(context.resources.configuration).apply {
            val arLocale = java.util.Locale.forLanguageTag("ar")
            setLocale(arLocale)
            setLayoutDirection(arLocale)
        }
        val rtlContext = context.createConfigurationContext(rtlConfig)
        val casaTz = java.util.TimeZone.getTimeZone("Africa/Casablanca")
        val baseCal = java.util.Calendar.getInstance(casaTz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 30, 14, 15, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        data class DrawTrace(val clippedRects: List<android.graphics.Rect>, val flippedHorizontally: Boolean)

        fun traceBarDraw(bar: android.widget.ProgressBar): DrawTrace {
            val widthSpec = android.view.View.MeasureSpec.makeMeasureSpec(200, android.view.View.MeasureSpec.EXACTLY)
            val heightSpec = android.view.View.MeasureSpec.makeMeasureSpec(20, android.view.View.MeasureSpec.EXACTLY)
            bar.measure(widthSpec, heightSpec)
            bar.layout(0, 0, 200, 20)
            val rects = mutableListOf<android.graphics.Rect>()
            var mirrored = false
            val spyCanvas = object : android.graphics.Canvas(
                android.graphics.Bitmap.createBitmap(200, 20, android.graphics.Bitmap.Config.ARGB_8888)
            ) {
                override fun scale(sx: Float, sy: Float) {
                    if (sx < 0f) mirrored = true
                    super.scale(sx, sy)
                }

                override fun clipRect(rect: android.graphics.Rect): Boolean {
                    rects.add(android.graphics.Rect(rect))
                    return super.clipRect(rect)
                }
            }
            bar.draw(spyCanvas)
            return DrawTrace(rects, mirrored)
        }

        // 1. Arabic normal orange bar (25% elapsed) under Arabic OS RTL context: clips [150, 200] with NO negative scale flip
        state.setLanguage(AppLanguage.ARABIC)
        val normalArSnapshot = PrayerWidgetUpdater.computeSnapshot(context, baseCal).copy(progressPercent = 25)
        val fullArRoot = PrayerWidgetUpdater.buildFullRemoteViews(rtlContext, normalArSnapshot)
            .apply(rtlContext, android.widget.FrameLayout(rtlContext))
        val orangeRtlBar = fullArRoot.findViewById<android.widget.ProgressBar>(R.id.widget_progress_rtl)
        assertEquals(android.view.View.VISIBLE, orangeRtlBar.visibility)
        assertEquals(android.view.View.LAYOUT_DIRECTION_LTR, orangeRtlBar.layoutDirection)
        val orangeRtlTrace = traceBarDraw(orangeRtlBar)
        assertFalse("ProgressBar must not mirrorForRtl double-flip widget_progress_rtl", orangeRtlTrace.flippedHorizontally)
        assertTrue(
            "Arabic orange bar at 25% must clip right-aligned [150..200], actual=${orangeRtlTrace.clippedRects}",
            orangeRtlTrace.clippedRects.any { it.left == 150 && it.right == 200 }
        )

        // 2. Arabic post-Adhan 30m RED bar immediately at +500ms (>=4%) and at +7m30s (25%)
        val adhanJustFiredCal = (baseCal.clone() as java.util.Calendar).apply {
            timeInMillis = normalArSnapshot.nextPrayerTriggerAtMillis + 500L
        }
        val immediateRedSnapshot = PrayerWidgetUpdater.computeSnapshot(context, adhanJustFiredCal)
        assertTrue(immediateRedSnapshot.isPostAdhanGrace)
        assertTrue("Immediate post-Adhan red bar must be visibly >= 4%", immediateRedSnapshot.progressPercent >= 4)

        val postAdhan25PctSnapshot = immediateRedSnapshot.copy(progressPercent = 25)
        val pillRedRoot = PrayerWidgetUpdater.buildCountdownPillRemoteViews(rtlContext, postAdhan25PctSnapshot)
            .apply(rtlContext, android.widget.FrameLayout(rtlContext))
        val redRtlBar = pillRedRoot.findViewById<android.widget.ProgressBar>(R.id.widget_progress_red_rtl)
        assertEquals(android.view.View.VISIBLE, redRtlBar.visibility)
        assertEquals(android.view.View.LAYOUT_DIRECTION_LTR, redRtlBar.layoutDirection)
        val redRtlTrace = traceBarDraw(redRtlBar)
        assertFalse("ProgressBar must not mirrorForRtl double-flip widget_progress_red_rtl", redRtlTrace.flippedHorizontally)
        assertTrue(
            "Arabic 30m red bar at 25% must clip right-aligned [150..200], actual=${redRtlTrace.clippedRects}",
            redRtlTrace.clippedRects.any { it.left == 150 && it.right == 200 }
        )

        // 3. English LTR progress bars still draw left-to-right even when host OS uses Arabic RTL config
        state.setLanguage(AppLanguage.ENGLISH)
        val normalEnSnapshot = PrayerWidgetUpdater.computeSnapshot(context, baseCal).copy(progressPercent = 25)
        val fullEnRoot = PrayerWidgetUpdater.buildFullRemoteViews(rtlContext, normalEnSnapshot)
            .apply(rtlContext, android.widget.FrameLayout(rtlContext))
        val orangeLtrBar = fullEnRoot.findViewById<android.widget.ProgressBar>(R.id.widget_progress)
        assertEquals(android.view.View.VISIBLE, orangeLtrBar.visibility)
        val orangeLtrTrace = traceBarDraw(orangeLtrBar)
        assertFalse(orangeLtrTrace.flippedHorizontally)
        assertTrue(
            "English orange bar at 25% must clip left-aligned [0..50], actual=${orangeLtrTrace.clippedRects}",
            orangeLtrTrace.clippedRects.any { it.left == 0 && it.right == 50 }
        )
    }

    @Test
    fun `verify ReciterDownloadManager upgrades http reciter server URLs to https`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("noor_reciter_api_cache", Context.MODE_PRIVATE)
        prefs.edit().putString("server_${QuranReciter.ISLAM_SOBHI.id}", "http://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem/").commit()

        val resolved = ReciterDownloadManager.getResolvedSurahBaseUrl(context, QuranReciter.ISLAM_SOBHI)
        assertEquals("https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem", resolved)
        prefs.edit().clear().commit()
    }

    @Test
    fun `verify Moshi KotlinJsonAdapterFactory serializes and deserializes Quran payload cleanly`() {
        val adapter = com.example.data.quran.QuranApiService.moshi.adapter(
            com.example.data.quran.CachedSurahPayload::class.java
        )
        val payload = com.example.data.quran.CachedSurahPayload(
            surahNumber = 112,
            ayahs = listOf(
                Ayah(
                    id = 6222,
                    surahNumber = 112,
                    ayahNumber = 1,
                    surahArabicName = "الإخلاص",
                    surahEnglishName = "Al-Ikhlas",
                    surahFrenchName = "Le Monothéisme Pur",
                    arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ"
                )
            )
        )
        val json = adapter.toJson(payload)
        val parsed = adapter.fromJson(json)
        assertEquals(payload, parsed)
    }

    @Test
    fun `verify AppState isQuranReaderActive lifecycle and navigation reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NoorSettingsRepository.getInstance(context).clearAllBlocking()
        val state = AppState.fromContext(context)

        assertFalse(state.isQuranReaderActive)
        state.navigateTo(AppScreen.QURAN)
        state.setQuranReaderActive(true)
        assertTrue(state.isQuranReaderActive)

        // Navigating within QURAN preserves reader state; navigating elsewhere auto-exits immersive reader
        state.navigateTo(AppScreen.QURAN)
        assertTrue(state.isQuranReaderActive)

        state.navigateTo(AppScreen.PRAYER_TIMES)
        assertFalse(state.isQuranReaderActive)
        assertEquals(AppScreen.PRAYER_TIMES, state.currentScreen)
    }

    @Test
    fun `verify redesigned Quran reader enums and localization keys across AR EN FR`() {
        assertEquals(
            listOf(
                com.example.ui.components.QuranReadingStyle.CONTINUOUS_MUSHAF,
                com.example.ui.components.QuranReadingStyle.PAGES_604,
                com.example.ui.components.QuranReadingStyle.VERSE_BY_VERSE
            ),
            com.example.ui.components.QuranReadingStyle.entries
        )

        val quranUiKeys = listOf(
            StringKey.QURAN_READER_SETTINGS,
            StringKey.QURAN_READING_MODE_LABEL,
            StringKey.QURAN_FONT_SIZE_LABEL,
            StringKey.QURAN_PAPER_APPEARANCE,
            StringKey.QURAN_PAPER_STANDARD,
            StringKey.QURAN_AUDIO_CONTROLS_TITLE,
            StringKey.QURAN_PLAY_FROM_START,
            StringKey.QURAN_PLAY_FROM_AYAH,
            StringKey.QURAN_TAP_AYAH_HINT,
            StringKey.QURAN_NEXT_AYAH_SHORT,
            StringKey.QURAN_PREV_AYAH_SHORT,
            StringKey.QURAN_DAILY_REFLECTION,
            StringKey.QURAN_SEARCH_HINT,
            StringKey.QURAN_SEARCH_IN_SURAH,
            StringKey.QURAN_SURAH_SEARCH_HINT,
            StringKey.QURAN_SURAH_SEARCH_MATCHES,
            StringKey.QURAN_PLAY_SINGLE_AYAH,
            StringKey.QURAN_PLAY_CONTINUOUS_FROM_AYAH,
            StringKey.QURAN_SINGLE_AYAH_RECITER_NOTE,
            StringKey.RECITER_ALAFASY,
            StringKey.RECITER_DOSARI,
            StringKey.RECITER_HUSARY,
            StringKey.RECITER_ABDUL_BASIT,
            StringKey.QURAN_FIRST_TIME_RECITER_TITLE,
            StringKey.QURAN_FIRST_TIME_RECITER_DESC,
            StringKey.QURAN_FULL_SURAH_RECITER_PROMPT_DESC,
            StringKey.QURAN_RECITER_PER_AYAH_BADGE,
            StringKey.QURAN_RECITER_FULL_SURAH_ONLY_BADGE
        )
        for (lang in AppLanguage.entries) {
            for (key in quranUiKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify single ayah playback preserves user chosen reciter without silent Muaiqly override`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = QuranAudioPlayerController(context) { { _ -> } }

        val offlineSurah2Alafasy = QuranAudioHelper.getLocalFullSurahFile(context, QuranReciter.ALAFASY, 2)
        offlineSurah2Alafasy.parentFile?.mkdirs()
        offlineSurah2Alafasy.writeBytes(ByteArray(256) { 1 })

        try {
            // User chose ALAFASY: single-ayah playback MUST stay ALAFASY (never overridden to MUAIQLY)
            // and even with offline full Surah 002.mp3 present, it MUST stream/play only Ayah 255.
            controller.activeReciter = QuranReciter.ALAFASY
            val singlePlan = controller.resolvePlaybackPlan(
                surahNumber = 2,
                ayahNumber = 255,
                totalAyahs = 286,
                endAyahLimit = 255,
                singleAyahOnly = true,
                forceFullSurahStream = false
            )
            assertTrue(singlePlan.isSingleAyah)
            assertFalse(singlePlan.isFullSurah)
            assertEquals(255, singlePlan.endAyahLimit)
            assertEquals(QuranReciter.ALAFASY, singlePlan.effectiveReciter)
            assertEquals(
                "https://everyayah.com/data/Alafasy_128kbps/002255.mp3",
                singlePlan.mediaUri.toString()
            )

            // Playing Ayah 1 specifically (even when offline 002.mp3 exists!) must STILL play only Ayah 1 (002001.mp3)
            val singleFirstAyahPlan = controller.resolvePlaybackPlan(
                surahNumber = 2,
                ayahNumber = 1,
                totalAyahs = 286,
                endAyahLimit = 1,
                singleAyahOnly = true,
                forceFullSurahStream = false
            )
            assertTrue(singleFirstAyahPlan.isSingleAyah)
            assertFalse(singleFirstAyahPlan.isFullSurah)
            assertEquals(1, singleFirstAyahPlan.endAyahLimit)
            assertEquals(QuranReciter.ALAFASY, singleFirstAyahPlan.effectiveReciter)
            assertEquals(
                "https://everyayah.com/data/Alafasy_128kbps/002001.mp3",
                singleFirstAyahPlan.mediaUri.toString()
            )

            // Switching to DOSARI preserves DOSARI cleanly for continuous playback from Ayah 10
            controller.activeReciter = QuranReciter.DOSARI
            val continuousMidPlan = controller.resolvePlaybackPlan(
                surahNumber = 2,
                ayahNumber = 10,
                totalAyahs = 286,
                endAyahLimit = null,
                singleAyahOnly = false,
                forceFullSurahStream = false
            )
            assertFalse(continuousMidPlan.isSingleAyah)
            assertFalse(continuousMidPlan.isFullSurah)
            assertNull(continuousMidPlan.endAyahLimit)
            assertEquals(QuranReciter.DOSARI, continuousMidPlan.effectiveReciter)
            assertEquals(
                "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/002010.mp3",
                continuousMidPlan.mediaUri.toString()
            )

            // Explicit full Surah playback uses the user's selected reciter & local file if downloaded
            controller.activeReciter = QuranReciter.ALAFASY
            val fullSurahPlan = controller.resolvePlaybackPlan(
                surahNumber = 2,
                ayahNumber = 1,
                totalAyahs = 286,
                endAyahLimit = null,
                singleAyahOnly = false,
                forceFullSurahStream = true
            )
            assertFalse(fullSurahPlan.isSingleAyah)
            assertTrue(fullSurahPlan.isFullSurah)
            assertEquals(QuranReciter.ALAFASY, fullSurahPlan.effectiveReciter)
            assertTrue(fullSurahPlan.mediaUri.toString().endsWith("/002.mp3"))

            // playSingleAyah preserves activeReciter (ALAFASY) as playbackReciter with zero Muaiqly override
            controller.playSingleAyah(2, 255, 286)
            assertEquals(QuranReciter.ALAFASY, controller.activeReciter)
            assertEquals(QuranReciter.ALAFASY, controller.playbackReciter)
            assertTrue(controller.isSingleAyahPlayback)
            assertFalse(controller.isFullSurahPlayback)
            assertEquals(255, controller.currentAyahNumber)
        } finally {
            QuranAudioHelper.deleteDownloadedSurah(context, QuranReciter.ALAFASY, 2)
            controller.release()
        }
    }

    @Test
    fun `verify animationsEnabled and animationsPromptShown persistence across AppState and NoorSettingsRepository`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorSettingsRepository.getInstance(context)
        repo.clearAllBlocking()

        val initialState = AppState.fromContext(context)
        assertTrue("Animations must default to true", initialState.animationsEnabled)
        assertFalse("Animation startup prompt must default to false", initialState.animationsPromptShown)

        initialState.setAnimationsEnabled(false)
        initialState.setAnimationsPromptShown(true)
        assertFalse(initialState.animationsEnabled)
        assertTrue(initialState.animationsPromptShown)

        runBlocking { repo.awaitPendingWrites() }
        val reloadedState = AppState.fromContext(context)
        assertFalse("Disabled animation preference must persist", reloadedState.animationsEnabled)
        assertTrue("Prompt shown flag must persist", reloadedState.animationsPromptShown)

        reloadedState.setAnimationsEnabled(true)
        runBlocking { repo.awaitPendingWrites() }
        val reEnabledState = AppState.fromContext(context)
        assertTrue("Re-enabled animation preference must persist", reEnabledState.animationsEnabled)
    }

    @Test
    fun `verify categorized settings, animation controls, and decluttered hub keys across AR EN FR`() {
        val newUiKeys = listOf(
            StringKey.SETTINGS_CAT_GENERAL,
            StringKey.SETTINGS_CAT_GENERAL_DESC,
            StringKey.SETTINGS_CAT_APPEARANCE,
            StringKey.SETTINGS_CAT_APPEARANCE_DESC,
            StringKey.SETTINGS_CAT_PRAYER,
            StringKey.SETTINGS_CAT_PRAYER_DESC,
            StringKey.SETTINGS_CAT_QURAN,
            StringKey.SETTINGS_CAT_QURAN_DESC,
            StringKey.SETTINGS_CAT_CALENDAR_ABOUT,
            StringKey.SETTINGS_CAT_CALENDAR_ABOUT_DESC,
            StringKey.SETTINGS_BACK_TO_CATEGORIES,
            StringKey.SETTINGS_SUBTAB_ALERTS,
            StringKey.SETTINGS_SUBTAB_CALC,
            StringKey.SETTINGS_SUBTAB_REMINDERS,
            StringKey.SETTINGS_ANIMATIONS_TITLE,
            StringKey.SETTINGS_ANIMATIONS_DESC,
            StringKey.SETTINGS_ANIMATIONS_ON_BADGE,
            StringKey.SETTINGS_ANIMATIONS_OFF_BADGE,
            StringKey.ANIMATIONS_PROMPT_TITLE,
            StringKey.ANIMATIONS_PROMPT_DESC,
            StringKey.ANIMATIONS_ENABLE_RECOMMENDED,
            StringKey.ANIMATIONS_ENABLE_RECOMMENDED_DESC,
            StringKey.ANIMATIONS_DISABLE_LITE,
            StringKey.ANIMATIONS_DISABLE_LITE_DESC,
            StringKey.ONBOARDING_PERF_TITLE,
            StringKey.ONBOARDING_PERF_DESC,
            StringKey.KHATMAH_TAB_TODAY,
            StringKey.KHATMAH_TAB_PLAN,
            StringKey.DASHBOARD_SPIRITUAL_TAB_AYAH,
            StringKey.DASHBOARD_SPIRITUAL_TAB_HADITH,
            StringKey.HIJRI_OPEN_CONVERTER,
            StringKey.PRAYER_TODAY_COMPLETED_SHORT
        )
        for (lang in AppLanguage.entries) {
            for (key in newUiKeys) {
                val resolved = key.resolve(lang)
                assertTrue("Missing translation for $key in $lang", resolved.isNotBlank() && resolved != key.name)
            }
        }
    }

    @Test
    fun `verify all 5 widgets provide real raster preview images across locales and RTL drawables`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val widgetIntent = Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
            `package` = app.packageName
        }
        @Suppress("DEPRECATION")
        val receivers = app.packageManager.queryBroadcastReceivers(
            widgetIntent,
            android.content.pm.PackageManager.GET_META_DATA
        )
        assertEquals(5, receivers.size)

        val expectedPreviewDrawables = setOf(
            R.drawable.widget_preview_circular,
            R.drawable.widget_preview_countdown_pill,
            R.drawable.widget_preview_strip,
            R.drawable.widget_preview_full,
            R.drawable.widget_preview_daily_verse
        )
        val discoveredPreviews = mutableSetOf<Int>()
        val androidNs = "http://schemas.android.com/apk/res/android"
        for (resolveInfo in receivers) {
            val metaXmlRes = resolveInfo.activityInfo.metaData?.getInt("android.appwidget.provider") ?: 0
            assertTrue(metaXmlRes != 0)
            var previewImageRes = 0
            app.resources.getXml(metaXmlRes).use { parser ->
                var eventType = parser.eventType
                while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                    if (eventType == org.xmlpull.v1.XmlPullParser.START_TAG && parser.name == "appwidget-provider") {
                        previewImageRes = parser.getAttributeResourceValue(androidNs, "previewImage", 0)
                    }
                    eventType = parser.next()
                }
            }
            assertTrue(
                "${resolveInfo.activityInfo.name} must not fall back to ic_widget_crescent",
                previewImageRes != 0 && previewImageRes != R.drawable.ic_widget_crescent
            )
            discoveredPreviews += previewImageRes
        }
        assertEquals(expectedPreviewDrawables, discoveredPreviews)

        // Verify localized raster preview bitmaps load cleanly in en, ar, and fr
        for (localeTag in listOf("en", "ar", "fr")) {
            val localeConfig = android.content.res.Configuration(app.resources.configuration).apply {
                setLocale(java.util.Locale.forLanguageTag(localeTag))
                setLayoutDirection(java.util.Locale.forLanguageTag(localeTag))
            }
            val localizedContext = app.createConfigurationContext(localeConfig)
            for (previewRes in expectedPreviewDrawables) {
                val drawable = localizedContext.getDrawable(previewRes)
                assertNotNull("Missing preview drawable $previewRes for $localeTag", drawable)
                assertTrue(
                    "Preview $previewRes for $localeTag must be large raster artwork",
                    drawable!!.intrinsicWidth >= 400 && drawable.intrinsicHeight >= 150
                )
            }
            // Verify RTL/LTR progress and pill background drawables resolve cleanly
            assertNotNull(localizedContext.getDrawable(R.drawable.widget_pill_main_left_bg))
            assertNotNull(localizedContext.getDrawable(R.drawable.widget_side_date_right_bg))
            assertNotNull(localizedContext.getDrawable(R.drawable.widget_progress_bar))
            assertNotNull(localizedContext.getDrawable(R.drawable.widget_progress_bar_red))
        }

        // Verify DailyVerseWidgetUpdater responsive resize options build cleanly
        val compactOpts = android.os.Bundle().apply {
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 210)
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90)
        }
        val dailyViews = DailyVerseWidgetUpdater.buildDailyVerseRemoteViews(
            context = app,
            ayah = QuranRepository.getDailyAyah(),
            language = AppLanguage.ARABIC,
            options = compactOpts
        )
        assertNotNull(dailyViews)
    }

    @Test
    fun `verify quranReadingStyle persistence roundtrip and isMushafMode bidirectional sync`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorSettingsRepository.getInstance(context)
        repo.clearAllBlocking()

        val initialState = AppState.fromContext(context)
        assertEquals(
            com.example.ui.components.QuranReadingStyle.CONTINUOUS_MUSHAF,
            initialState.quranReadingStyle
        )
        assertTrue(initialState.isMushafMode)

        initialState.setQuranReadingStyle(com.example.ui.components.QuranReadingStyle.PAGES_604)
        assertEquals(
            com.example.ui.components.QuranReadingStyle.PAGES_604,
            initialState.quranReadingStyle
        )
        assertTrue(initialState.isMushafMode)

        runBlocking { repo.awaitPendingWrites() }
        val reloadedPages604 = AppState.fromContext(context)
        assertEquals(
            com.example.ui.components.QuranReadingStyle.PAGES_604,
            reloadedPages604.quranReadingStyle
        )
        assertTrue(reloadedPages604.isMushafMode)

        reloadedPages604.setMushafMode(false)
        assertEquals(
            com.example.ui.components.QuranReadingStyle.VERSE_BY_VERSE,
            reloadedPages604.quranReadingStyle
        )
        assertFalse(reloadedPages604.isMushafMode)

        runBlocking { repo.awaitPendingWrites() }
        val reloadedVerseByVerse = AppState.fromContext(context)
        assertEquals(
            com.example.ui.components.QuranReadingStyle.VERSE_BY_VERSE,
            reloadedVerseByVerse.quranReadingStyle
        )
        assertFalse(reloadedVerseByVerse.isMushafMode)
    }

    @Test
    fun `verify reactive KhatmahPlan updates repository SSOT and MushafPageMapper targets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorSettingsRepository.getInstance(context)
        repo.clearAllBlocking()

        val created = KhatmahManager.startNewPlan(
            context = context,
            targetDays = 30,
            startPage = 50,
            reminderEnabled = false
        )
        assertEquals(50, created.safeCurrentPage)
        assertEquals(50, repo.loadKhatmahPlan().safeCurrentPage)

        val advanced = KhatmahManager.markTodayPortionComplete(context, created)
        assertTrue(advanced.safeCurrentPage > created.safeCurrentPage)
        assertEquals(advanced.safeCurrentPage, repo.loadKhatmahPlan().safeCurrentPage)
        assertEquals(1, repo.loadKhatmahPlan().completedPortionsCount)

        // Verify Mushaf page resolution for single-page Surah, Ayat al-Kursi (2:255), and final Surah
        assertEquals(1, MushafPageMapper.pageForAyah(1, 5))
        assertEquals(42, MushafPageMapper.pageForAyah(2, 255))
        assertEquals(604, MushafPageMapper.pageForAyah(114, 6))

        // Verify audio controller defaults & MediaService intent constant contract
        val controller = QuranAudioPlayerController(context) { { _ -> } }
        try {
            assertEquals(1.0f, controller.playbackSpeed, 0.001f)
            controller.setPlaybackSpeed(1.5f)
            assertEquals(1.5f, controller.playbackSpeed, 0.001f)
            controller.setPlaybackSpeed(3.0f)
            assertEquals(2.0f, controller.playbackSpeed, 0.001f)
            assertEquals("extra_target_screen", com.example.di.AppIntentExtras.EXTRA_TARGET_SCREEN)
        } finally {
            controller.release()
        }
    }
}
