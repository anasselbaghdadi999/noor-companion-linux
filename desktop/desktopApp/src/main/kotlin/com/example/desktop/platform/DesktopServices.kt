package com.example.desktop.platform

import com.example.data.prayer.PrayerScheduleService
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.platform.SettingsStore
import com.example.platform.XdgPaths
import com.example.state.NoorSettingsSnapshot
import com.example.state.PrayerAlertMode
import java.io.File
import java.nio.file.Files
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class PrayerEvent(
    val title: String,
    val body: String,
    val audioFile: String? = null,
    val customAudioPath: String? = null,
    val isAdhan: Boolean = false,
    val urgency: String = "normal"
)

object Notifier {
    fun available(): Boolean = listOf("/usr/bin/notify-send", "/bin/notify-send").any { File(it).canExecute() }

    fun send(event: PrayerEvent, paths: XdgPaths? = null): Boolean {
        val executable = listOf("/usr/bin/notify-send", "/bin/notify-send").firstOrNull { File(it).canExecute() }
        if (executable == null) {
            paths?.let { log(it, "notify-send unavailable: ${event.title} — ${event.body}") }
            return false
        }
        return runCatching {
            val command = mutableListOf(
                executable,
                "-a", "Nour",
                "-i", "nour-companion",
                "-u", event.urgency,
                "-c", "x-nour.prayer",
                "-h", "string:x-canonical-private-synchronous:nour-prayer",
                event.title,
                event.body
            )
            ProcessBuilder(command).start()
            paths?.let { log(it, "notification: ${event.title} — ${event.body}") }
            true
        }.getOrElse {
            paths?.let { p -> log(p, "notification failed: ${it.message}") }
            false
        }
    }

    fun sendTest(paths: XdgPaths, language: AppLanguage): Boolean {
        val title = when (language) {
            AppLanguage.ARABIC -> "نور — إشعار تجريبي"
            AppLanguage.ENGLISH -> "Nour — test notification"
            AppLanguage.FRENCH -> "Nour — notification de test"
        }
        val body = when (language) {
            AppLanguage.ARABIC -> "الإشعارات تعمل. سيصلك تنبيه الأذان في وقته إن شاء الله."
            AppLanguage.ENGLISH -> "Notifications work. You will be notified at prayer time, in shaa Allah."
            AppLanguage.FRENCH -> "Les notifications fonctionnent. Vous serez alerté à l'heure de la prière."
        }
        return send(PrayerEvent(title, body, urgency = "normal"), paths)
    }

    fun log(paths: XdgPaths, line: String) {
        runCatching {
            paths.logsDir.toFile().mkdirs()
            File(paths.logFile.toUri()).appendText(
                "${LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)}  $line\n"
            )
        }
    }
}

/**
 * Desktop replacement for AlarmManager + BroadcastReceiver + WorkManager.
 * The GUI and the optional daemon both call [runOnce]; a create-new-file marker
 * guarantees a prayer is announced exactly once even if both run together.
 */
object PrayerScheduler {

    fun runOnce(paths: XdgPaths, settings: NoorSettingsSnapshot, onEvent: (PrayerEvent) -> Unit) {
        if (!settings.prayerNotificationsEnabled) {
            maybeKhatmahReminder(paths, settings, onEvent)
            return
        }
        val now = Calendar.getInstance(PrayerScheduleService.resolveTimeZone(settings.userTimeZoneId))
        val schedule = PrayerScheduleService.schedule(settings, now)
        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 + now.get(Calendar.MINUTE) * 60 + now.get(Calendar.SECOND)
        val dateKey = schedule.dateKey
        val language = settings.language
        val city = settings.userCityName.ifBlank { schedule.cityName }

        for (prayer in schedule.prayers) {
            if (!prayer.isObligatory || prayer.id !in settings.enabledPrayerIds) continue
            val name = prayer.nameKey.resolve(language)
            val diff = nowSeconds - prayer.totalSecondsOfDay

            // Adhan time (90 second window tolerates suspend/resume and scheduler jitter)
            if (diff in 0..90 && claim(paths, "adhan_${dateKey}_${prayer.id}")) {
                val title = when (language) {
                    AppLanguage.ARABIC -> "الأذان — $name"
                    AppLanguage.ENGLISH -> "Adhan — $name"
                    AppLanguage.FRENCH -> "Adhan — $name"
                }
                val body = when (language) {
                    AppLanguage.ARABIC -> "حان الآن وقت صلاة $name • $city"
                    AppLanguage.ENGLISH -> "It is time for $name prayer • $city"
                    AppLanguage.FRENCH -> "C'est l'heure de la prière $name • $city"
                }
                val customPath = when {
                    prayer.id == 1 && settings.customFajrAdhanPath.isNotBlank() &&
                        File(settings.customFajrAdhanPath).isFile -> settings.customFajrAdhanPath
                    settings.customAdhanPath.isNotBlank() && File(settings.customAdhanPath).isFile ->
                        settings.customAdhanPath
                    else -> null
                }
                val audio = when (settings.prayerAlertMode) {
                    PrayerAlertMode.FULL_ADHAN ->
                        if (customPath == null) {
                            if (prayer.id == 1) "adhan_fajr.mp3" else "adhan_full.mp3"
                        } else null
                    PrayerAlertMode.SHORT_TAKBEER -> "takbeer_short.wav"
                    PrayerAlertMode.VIBRATION_ONLY, PrayerAlertMode.SILENT -> null
                }
                onEvent(
                    PrayerEvent(
                        title = title,
                        body = body,
                        audioFile = audio,
                        customAudioPath = if (settings.prayerAlertMode == PrayerAlertMode.FULL_ADHAN) customPath else null,
                        isAdhan = true,
                        urgency = "critical"
                    )
                )
            }

            // Pre-prayer reminder
            val preMinutes = when {
                prayer.id == 1 && settings.preFajrReminderEnabled -> settings.preFajrReminderMinutes
                now.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY &&
                    prayer.id == 3 && settings.jumuahEarlyReminderEnabled -> settings.jumuahEarlyMinutes
                settings.prePrayerReminderEnabled -> settings.prePrayerReminderMinutes
                else -> 0
            }
            if (preMinutes > 0) {
                val preSeconds = prayer.totalSecondsOfDay - preMinutes * 60
                val preDiff = nowSeconds - preSeconds
                if (preDiff in 0..90 && claim(paths, "pre_${dateKey}_${prayer.id}_$preMinutes")) {
                    val title = when (language) {
                        AppLanguage.ARABIC -> "اقتراب $name"
                        AppLanguage.ENGLISH -> "$name is approaching"
                        AppLanguage.FRENCH -> "$name approche"
                    }
                    val body = when (language) {
                        AppLanguage.ARABIC -> "بعد $preMinutes دقيقة • $city"
                        AppLanguage.ENGLISH -> "In $preMinutes minutes • $city"
                        AppLanguage.FRENCH -> "Dans $preMinutes minutes • $city"
                    }
                    onEvent(PrayerEvent(title, body, urgency = "normal"))
                }
            }

            // Iqamah reminder
            if (settings.iqamahNotificationEnabled && diff >= 0) {
                val iqamahMinute = prayer.totalSecondsOfDay / 60 + settings.iqamahDelayMinutes
                val nowMinute = nowSeconds / 60L
                if (nowMinute == iqamahMinute && claim(paths, "iqamah_${dateKey}_${prayer.id}")) {
                    val title = when (language) {
                        AppLanguage.ARABIC -> "إقامة الصلاة — $name"
                        AppLanguage.ENGLISH -> "Iqamah — $name"
                        AppLanguage.FRENCH -> "Iqama — $name"
                    }
                    onEvent(PrayerEvent(title, city, urgency = "normal"))
                }
            }
        }

        maybeKhatmahReminder(paths, settings, onEvent)
    }

    private fun maybeKhatmahReminder(paths: XdgPaths, settings: NoorSettingsSnapshot, onEvent: (PrayerEvent) -> Unit) {
        val plan = settings.khatmahPlan
        if (!plan.reminderEnabled || plan.status != com.example.data.quran.KhatmahStatus.ACTIVE) return
        val now = Calendar.getInstance()
        if (now.get(Calendar.HOUR_OF_DAY) != plan.reminderHour || now.get(Calendar.MINUTE) != plan.reminderMinute) return
        val today = "%04d-%02d-%02d".format(
            now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH)
        )
        if (!claim(paths, "khatmah_$today")) return
        val (title, body) = when (settings.language) {
            AppLanguage.ARABIC -> "ورد الختمة اليومي" to "صفحتك الحالية ${plan.safeCurrentPage} من 604 • ${plan.dailyRequiredPages()} صفحات اليوم"
            AppLanguage.ENGLISH -> "Daily khatmah portion" to "Page ${plan.safeCurrentPage} of 604 • ${plan.dailyRequiredPages()} pages today"
            AppLanguage.FRENCH -> "Portion quotidienne de khatmah" to "Page ${plan.safeCurrentPage} sur 604 • ${plan.dailyRequiredPages()} pages aujourd'hui"
        }
        onEvent(PrayerEvent(title, body, urgency = "normal"))
    }

    private fun claim(paths: XdgPaths, key: String): Boolean {
        return runCatching {
            val dir = paths.stateDir.resolve("fired")
            Files.createDirectories(dir)
            val marker = dir.resolve(key.replace(Regex("[^A-Za-z0-9_.-]"), "_"))
            marker.toFile().createNewFile()
        }.getOrDefault(false)
    }

    fun cleanupMarkers(paths: XdgPaths, keepDays: Long = 14) {
        runCatching {
            val dir = paths.stateDir.resolve("fired")
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(keepDays)
            dir.toFile().listFiles()?.forEach { if (it.lastModified() < cutoff) it.delete() }
        }
    }
}

object AutostartManager {
    private fun installedBinary(): String? =
        listOf("/usr/bin/nour-companion", "/opt/nour-companion/bin/nour-companion").firstOrNull { File(it).canExecute() }

    private fun autostartFile(paths: XdgPaths): File =
        File(paths.configHome.toFile(), "autostart/nour-companion.desktop")

    fun isEnabled(paths: XdgPaths): Boolean = autostartFile(paths).isFile

    fun enable(paths: XdgPaths): Boolean = runCatching {
        val file = autostartFile(paths)
        file.parentFile.mkdirs()
        val command = installedBinary() ?: "nour-companion"
        file.writeText(
            """
            [Desktop Entry]
            Type=Application
            Name=Nour Companion (reminders)
            Comment=Prayer-time and khatmah reminders in the background
            Exec=$command --daemon
            Terminal=false
            NoDisplay=true
            X-GNOME-Autostart-enabled=true
            """.trimIndent() + "\n"
        )
        true
    }.getOrDefault(false)

    fun disable(paths: XdgPaths): Boolean = runCatching {
        autostartFile(paths).delete()
        stopDaemon(paths)
        true
    }.getOrDefault(false)

    fun daemonPid(paths: XdgPaths): Long? {
        return runCatching {
            if (!paths.daemonPidFile.toFile().isFile) return null
            val pid = Files.readString(paths.daemonPidFile).trim().toLongOrNull() ?: return null
            if (ProcessHandle.of(pid).map { it.isAlive }.orElse(false)) pid else null
        }.getOrNull()
    }

    fun isDaemonRunning(paths: XdgPaths): Boolean = daemonPid(paths) != null

    fun startDaemon(paths: XdgPaths): Boolean {
        if (isDaemonRunning(paths)) return true
        val binary = installedBinary() ?: return false
        return runCatching {
            ProcessBuilder(binary, "--daemon")
                .redirectOutput(ProcessBuilder.Redirect.appendTo(File(paths.logFile.toUri())))
                .redirectErrorStream(true)
                .start()
            true
        }.getOrDefault(false)
    }

    fun stopDaemon(paths: XdgPaths): Boolean {
        val pid = daemonPid(paths) ?: return true
        return runCatching {
            ProcessHandle.of(pid).ifPresent { it.destroy() }
            paths.daemonPidFile.toFile().delete()
            true
        }.getOrDefault(false)
    }
}

object NourDaemon {
    fun run(): Int {
        val paths = XdgPaths.default()
        paths.ensureDirectories()
        if (AutostartManager.daemonPid(paths) != null) {
            Notifier.log(paths, "daemon already running")
            return 0
        }
        val store = SettingsStore(paths)
        Files.writeString(paths.daemonPidFile, ProcessHandle.current().pid().toString())
        paths.chmodPrivate(paths.daemonPidFile)
        Notifier.log(paths, "daemon started pid=${ProcessHandle.current().pid()}")
        Runtime.getRuntime().addShutdownHook(Thread {
            runCatching { Files.deleteIfExists(paths.daemonPidFile) }
            Notifier.log(paths, "daemon stopped")
        })
        var lastCleanup = 0L
        while (true) {
            try {
                val settings = store.load()
                PrayerScheduler.runOnce(paths, settings) { event ->
                    Notifier.send(event, paths)
                    val custom = event.customAudioPath
                    if (custom != null) playFileInBackground(paths, custom)
                    else event.audioFile?.let { playInBackground(paths, it) }
                }
                val now = System.currentTimeMillis()
                if (now - lastCleanup > TimeUnit.HOURS.toMillis(6)) {
                    PrayerScheduler.cleanupMarkers(paths)
                    lastCleanup = now
                }
            } catch (e: Exception) {
                Notifier.log(paths, "daemon error: ${e.message}")
            }
            Thread.sleep(15_000)
        }
    }

    fun playInBackground(paths: XdgPaths, fileName: String) {
        runCatching {
            val file = NourAudio.extractBundled(paths, fileName)
            playFileInBackground(paths, file.absolutePath)
        }.onFailure { Notifier.log(paths, "audio error: ${it.message}") }
    }

    fun playFileInBackground(paths: XdgPaths, path: String) {
        runCatching {
            if (!File(path).isFile) {
                Notifier.log(paths, "cannot play custom adhan: $path is missing")
                return@runCatching
            }
            val ffplay = listOf("/usr/bin/ffplay", "/usr/bin/ffplay6").firstOrNull { File(it).canExecute() }
            if (ffplay != null) {
                ProcessBuilder(ffplay, "-nodisp", "-autoexit", "-loglevel", "quiet", path)
                    .start()
            } else {
                Notifier.log(paths, "cannot play $path: ffplay missing")
            }
        }.onFailure { Notifier.log(paths, "audio error: ${it.message}") }
    }
}
