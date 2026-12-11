package com.example.desktop.platform.nova

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.desktop.platform.Notifier
import com.example.desktop.platform.PrayerEvent
import com.example.localization.AppLanguage
import com.example.platform.XdgPaths
import com.google.gson.JsonParser
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardOpenOption
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.roundToInt

data class NovaWeather(
    val tempC: Int = 0,
    val code: Int = 0,
    val isDay: Boolean = true,
    val highC: Int = 0,
    val lowC: Int = 0,
    val city: String = "",
    val updatedAt: Long = 0L
)

data class NovaSystemSnapshot(
    val cpu: Float = 0f,
    val ram: Float = 0f,
    val ramUsed: Long = 0L,
    val ramTotal: Long = 0L,
    val link: String = "none",
    val internet: Boolean = false,
    val pingMs: Long? = null,
    val downSpeed: Long = 0L,
    val upSpeed: Long = 0L,
    val micUsers: List<String> = emptyList(),
    val cameraUsers: List<String> = emptyList(),
    val videoDevices: List<String> = emptyList(),
    val brightness: Int = 50,
    val brightnessReadable: Boolean = false,
    val brightnessWritable: Boolean = false,
    val clipboard: List<String> = emptyList(),
    val weather: NovaWeather? = null,
    val weatherError: String? = null,
    val screenshotPath: String? = null
)

/**
 * Native Linux system panel: /proc for CPU, memory and network; ping for latency;
 * /sys + GNOME D-Bus (or xrandr) for brightness; X11/Wayland clipboard tools for
 * history; xwd/ffmpeg, grim or gnome-screenshot for screenshots; Open-Meteo for
 * weather. No Windows WMI or PowerShell is involved.
 */
object NovaSystem {
    var state: NovaSystemSnapshot by mutableStateOf(NovaSystemSnapshot())
        private set

    private val started = AtomicBoolean(false)
    private val executor = Executors.newScheduledThreadPool(5) { r ->
        Thread(r, "nova-system").apply { isDaemon = true }
    }
    private var paths: XdgPaths? = null
    private var language = AppLanguage.ARABIC
    @Volatile private var latitude: Double? = null
    @Volatile private var longitude: Double? = null
    @Volatile private var cityName: String = ""
    @Volatile private var weatherFetchedAt = 0L

    private var lastCpuTotal = 0L
    private var lastCpuIdle = 0L
    private var lastNetRx = 0L
    private var lastNetTx = 0L
    private var lastNetAt = 0L
    private var lastClipboard = ""
    private var xrandrBrightness = 1.0

    fun configure(xdgPaths: XdgPaths, lat: Double, lon: Double, city: String, appLanguage: AppLanguage) {
        paths = xdgPaths
        language = appLanguage
        val moved = latitude != lat || longitude != lon
        latitude = lat
        longitude = lon
        cityName = city
        if (started.compareAndSet(false, true)) {
            executor.scheduleWithFixedDelay({ runCatching { updateCpuRam() } }, 0, 2, TimeUnit.SECONDS)
            executor.scheduleWithFixedDelay({ runCatching { updateNetwork() } }, 0, 2, TimeUnit.SECONDS)
            executor.scheduleWithFixedDelay({ runCatching { updatePing() } }, 0, 15, TimeUnit.SECONDS)
            executor.scheduleWithFixedDelay({ runCatching { updateDevices() } }, 0, 5, TimeUnit.SECONDS)
            executor.scheduleWithFixedDelay({ runCatching { updateBrightness() } }, 0, 8, TimeUnit.SECONDS)
            executor.scheduleWithFixedDelay({ runCatching { updateClipboard() } }, 0, 1_500, TimeUnit.MILLISECONDS)
            executor.scheduleWithFixedDelay({ runCatching { updateWeatherIfDue() } }, 1, 60, TimeUnit.SECONDS)
        }
        if (moved || weatherFetchedAt == 0L) {
            weatherFetchedAt = 0L
            executor.execute { runCatching { fetchWeather() } }
        }
    }

    fun refreshWeather() {
        weatherFetchedAt = 0L
        executor.execute { runCatching { fetchWeather() } }
    }

    /** Captures off the UI thread: xwd/ffmpeg can take a moment on a busy X server. */
    fun requestScreenshot() {
        executor.execute { runCatching { captureScreenshot() } }
    }

    fun copyClipboard(text: String) {
        val input = text.toByteArray(Charsets.UTF_8)
        if (!System.getenv("WAYLAND_DISPLAY").isNullOrBlank() && LinuxExec.available("wl-copy")) {
            LinuxExec.run(listOf("wl-copy"), timeoutMs = 2_000, stdin = input)
        } else if (LinuxExec.available("xclip")) {
            LinuxExec.run(listOf("xclip", "-selection", "clipboard", "-i"), timeoutMs = 2_000, stdin = input)
        }
        lastClipboard = text
        state = state.copy(clipboard = (listOf(text) + state.clipboard.filterNot { it == text }).take(12))
    }

    fun clearClipboard() {
        state = state.copy(clipboard = emptyList())
    }

    fun setBrightness(percent: Int) {
        val value = percent.coerceIn(1, 100)
        state = state.copy(brightness = value)
        executor.execute {
            if (writeSysfsBrightness(value)) return@execute
            val gnome = setGnomeBrightness(value)
            if (gnome) return@execute
            setXrandrBrightness(value / 100.0)
        }
    }

    fun captureScreenshot(): Path? {
        val targetPaths = paths ?: return null
        val folder = targetPaths.picturesDir.resolve("Screenshots")
        runCatching { Files.createDirectories(folder) }
        val name = "Nour-${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))}.png"
        val target = folder.resolve(name)
        val ok = when {
            LinuxExec.available("gnome-screenshot") ->
                LinuxExec.run(listOf("gnome-screenshot", "-f", target.toString()), 20_000) != null
            LinuxExec.available("spectacle") ->
                LinuxExec.run(listOf("spectacle", "-b", "-n", "-o", target.toString()), 20_000) != null
            !System.getenv("WAYLAND_DISPLAY").isNullOrBlank() && LinuxExec.available("grim") ->
                LinuxExec.run(listOf("grim", target.toString()), 20_000) != null
            LinuxExec.available("scrot") ->
                LinuxExec.run(listOf("scrot", "-z", target.toString()), 20_000) != null
            LinuxExec.available("import") ->
                LinuxExec.run(listOf("import", "-window", "root", target.toString()), 20_000) != null
            LinuxExec.available("xwd") && LinuxExec.available("ffmpeg") -> captureWithXwd(target)
            else -> false
        }
        if (!ok || !target.toFile().isFile) {
            state = state.copy(screenshotPath = null)
            return null
        }
        state = state.copy(screenshotPath = target.toString())
        val message = when (language) {
            AppLanguage.ARABIC -> "تم حفظ لقطة الشاشة في $name"
            AppLanguage.ENGLISH -> "Screenshot saved as $name"
            AppLanguage.FRENCH -> "Capture d'écran enregistrée sous $name"
        }
        Notifier.send(PrayerEvent("Nour — لقطة الشاشة", message, urgency = "normal"), targetPaths)
        return target
    }

    private fun captureWithXwd(target: Path): Boolean {
        return runCatching {
            val xwd = ProcessBuilder("/usr/bin/xwd", "-root", "-silent")
                .redirectErrorStream(true)
                .start()
            val ffmpeg = ProcessBuilder(
                "/usr/bin/ffmpeg", "-y", "-loglevel", "error", "-i", "pipe:0", target.toString()
            ).redirectErrorStream(true).start()
            xwd.inputStream.use { input ->
                ffmpeg.outputStream.use { output -> input.copyTo(output) }
            }
            xwd.waitFor(10, TimeUnit.SECONDS)
            ffmpeg.waitFor(20, TimeUnit.SECONDS) && ffmpeg.exitValue() == 0 && target.toFile().isFile
        }.getOrDefault(false)
    }

    private fun updateCpuRam() {
        val stat = runCatching { Files.readAllLines(Paths.get("/proc/stat")) }.getOrDefault(emptyList())
        val line = stat.firstOrNull { it.startsWith("cpu ") } ?: return
        val parts = line.trim().split(Regex("\\s+")).drop(1).mapNotNull { it.toLongOrNull() }
        if (parts.size < 4) return
        val idle = parts[3] + (parts.getOrNull(4) ?: 0L)
        val total = parts.sum()
        val cpu = if (lastCpuTotal > 0 && total > lastCpuTotal) {
            val totalDelta = total - lastCpuTotal
            val idleDelta = idle - lastCpuIdle
            ((totalDelta - idleDelta).toFloat() / totalDelta).coerceIn(0f, 1f)
        } else 0f
        lastCpuTotal = total
        lastCpuIdle = idle

        val mem = runCatching { Files.readAllLines(Paths.get("/proc/meminfo")) }.getOrDefault(emptyList())
        val totalKb = mem.firstOrNull { it.startsWith("MemTotal:") }?.let { Regex("(\\d+)").find(it)?.groupValues?.get(1)?.toLongOrNull() } ?: 0L
        val availableKb = mem.firstOrNull { it.startsWith("MemAvailable:") }?.let { Regex("(\\d+)").find(it)?.groupValues?.get(1)?.toLongOrNull() } ?: 0L
        val ramTotal = totalKb * 1024L
        val used = (ramTotal - availableKb * 1024L).coerceAtLeast(0L)
        val ram = if (ramTotal > 0) used.toFloat() / ramTotal else 0f
        state = state.copy(cpu = cpu, ram = ram, ramUsed = used, ramTotal = ramTotal)
    }

    private fun updateNetwork() {
        val now = System.currentTimeMillis()
        val lines = runCatching { Files.readAllLines(Paths.get("/proc/net/dev")) }.getOrDefault(emptyList())
        var rx = 0L
        var tx = 0L
        for (line in lines.drop(2)) {
            val name = line.substringBefore(':').trim()
            if (name == "lo" || name.isBlank()) continue
            val values = line.substringAfter(':').trim().split(Regex("\\s+"))
            rx += values.getOrNull(0)?.toLongOrNull() ?: 0L
            tx += values.getOrNull(8)?.toLongOrNull() ?: 0L
        }
        val down = if (lastNetAt > 0 && rx >= lastNetRx) (rx - lastNetRx) * 1000L / max(1L, now - lastNetAt) else 0L
        val up = if (lastNetAt > 0 && tx >= lastNetTx) (tx - lastNetTx) * 1000L / max(1L, now - lastNetAt) else 0L
        lastNetRx = rx
        lastNetTx = tx
        lastNetAt = now
        val iface = defaultInterface()
        val link = when {
            iface == null -> "none"
            Files.exists(Paths.get("/sys/class/net/$iface/wireless")) -> "wifi"
            else -> "ethernet"
        }
        state = state.copy(link = link, downSpeed = down.coerceAtLeast(0), upSpeed = up.coerceAtLeast(0))
    }

    private fun defaultInterface(): String? = runCatching {
        val route = Files.readAllLines(Paths.get("/proc/net/route")).drop(1)
        route.map { it.trim().split(Regex("\\s+")) }
            .firstOrNull { it.size > 2 && it[1] == "00000000" }
            ?.firstOrNull()
            ?.takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun updatePing() {
        val ping = listOf("/usr/bin/ping", "/bin/ping").firstOrNull { File(it).canExecute() }
        var internet = false
        var ms: Long? = null
        if (ping != null) {
            val out = LinuxExec.run(listOf(ping, "-c", "1", "-W", "1", "1.1.1.1"), 2_500)
            if (out != null) {
                val match = Regex("time=([0-9.]+) ms").find(out)
                internet = match != null
                ms = match?.groupValues?.get(1)?.toDoubleOrNull()?.roundToInt()?.toLong()
            }
        }
        if (!internet) {
            internet = runCatching {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress("1.1.1.1", 443), 1_500)
                }
                true
            }.getOrDefault(false)
        }
        state = state.copy(internet = internet, pingMs = ms)
    }

    private fun updateDevices() {
        val videos = runCatching {
            Files.list(Paths.get("/dev")).use { stream ->
                stream.map { it.fileName.toString() }
                    .filter { it.startsWith("video") }
                    .sorted()
                    .toList()
            }
        }.getOrDefault(emptyList())
        val mic = LinkedHashSet<String>()
        val camera = LinkedHashSet<String>()
        runCatching {
            Files.list(Paths.get("/proc")).use { processes ->
                processes.filter { p -> p.fileName.toString().all(Char::isDigit) }
                    .limit(400)
                    .forEach { pid ->
                        val fdDir = pid.resolve("fd")
                        runCatching {
                            Files.list(fdDir).use { fds ->
                                fds.limit(120).forEach { fd ->
                                    val link = runCatching { Files.readSymbolicLink(fd).toString() }.getOrNull() ?: return@forEach
                                    val name = processName(pid)
                                    if (link.startsWith("/dev/snd/pcm") && link.contains('c')) mic.add(name)
                                    if (link.startsWith("/dev/video")) camera.add(name)
                                }
                            }
                        }
                    }
            }
        }
        state = state.copy(
            micUsers = mic.toList().take(4),
            cameraUsers = camera.toList().take(4),
            videoDevices = videos
        )
    }

    private fun processName(pid: Path): String {
        val comm = runCatching { Files.readString(pid.resolve("comm")).trim() }.getOrNull()
        return comm?.takeIf { it.isNotBlank() } ?: "pid ${pid.fileName}"
    }

    private fun backlightDir(): Path? = runCatching {
        Files.list(Paths.get("/sys/class/backlight")).use { it.findFirst().orElse(null) }
    }.getOrNull()

    private fun updateBrightness() {
        val dir = backlightDir()
        if (dir != null) {
            val current = runCatching { Files.readString(dir.resolve("brightness")).trim().toLong() }.getOrNull()
            val max = runCatching { Files.readString(dir.resolve("max_brightness")).trim().toLong() }.getOrNull()
            val writable = runCatching { Files.isWritable(dir.resolve("brightness")) }.getOrDefault(false)
            if (current != null && max != null && max > 0) {
                state = state.copy(
                    brightness = (current * 100 / max).toInt().coerceIn(0, 100),
                    brightnessReadable = true,
                    brightnessWritable = writable
                )
                if (writable) return
            }
        }
        val gnome = readGnomeBrightness()
        if (gnome != null) {
            state = state.copy(brightness = gnome, brightnessReadable = true, brightnessWritable = true)
            return
        }
        val xrandr = LinuxExec.available("xrandr")
        state = state.copy(
            brightness = (xrandrBrightness * 100).roundToInt().coerceIn(1, 100),
            brightnessReadable = xrandr,
            brightnessWritable = xrandr
        )
    }

    private fun writeSysfsBrightness(percent: Int): Boolean {
        val dir = backlightDir() ?: return false
        return runCatching {
            val max = Files.readString(dir.resolve("max_brightness")).trim().toLong()
            val value = (max * percent / 100).coerceAtLeast(1)
            Files.writeString(
                dir.resolve("brightness"), value.toString(),
                StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING
            )
            true
        }.getOrDefault(false)
    }

    private fun readGnomeBrightness(): Int? {
        val out = LinuxExec.run(
            listOf(
                "gdbus", "call", "--session", "--dest", "org.gnome.SettingsDaemon.Power",
                "--object-path", "/org/gnome/SettingsDaemon/Power",
                "--method", "org.freedesktop.DBus.Properties.Get",
                "org.gnome.SettingsDaemon.Power.Screen", "Brightness"
            ), 1_500
        ) ?: return null
        return Regex("<(\\d+)>").find(out)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun setGnomeBrightness(percent: Int): Boolean {
        val out = LinuxExec.run(
            listOf(
                "gdbus", "call", "--session", "--dest", "org.gnome.SettingsDaemon.Power",
                "--object-path", "/org/gnome/SettingsDaemon/Power",
                "--method", "org.freedesktop.DBus.Properties.Set",
                "org.gnome.SettingsDaemon.Power.Screen", "Brightness", "<int32 $percent>"
            ), 2_000
        )
        return out != null
    }

    private fun setXrandrBrightness(value: Double) {
        val monitor = monitorName() ?: return
        xrandrBrightness = value.coerceIn(0.2, 1.0)
        LinuxExec.run(
            listOf("xrandr", "--output", monitor, "--brightness", "%.2f".format(xrandrBrightness)),
            3_000
        )
    }

    private fun monitorName(): String? {
        val out = LinuxExec.run(listOf("xrandr", "--listmonitors"), 2_000) ?: return null
        val line = out.lines().firstOrNull { it.contains('+') } ?: return null
        return Regex("""\+[*]?([A-Za-z0-9_.-]+)""").find(line)?.groupValues?.get(1)
    }

    private fun updateClipboard() {
        val wayland = !System.getenv("WAYLAND_DISPLAY").isNullOrBlank()
        val text = if (wayland && LinuxExec.available("wl-paste")) {
            LinuxExec.run(listOf("wl-paste", "-n"), 1_000)
        } else {
            LinuxExec.run(listOf("xclip", "-selection", "clipboard", "-o"), 1_200)
        }
        val value = text?.trim()?.take(600)
        if (value.isNullOrBlank() || value == lastClipboard) return
        lastClipboard = value
        state = state.copy(clipboard = (listOf(value) + state.clipboard.filterNot { it == value }).take(12))
    }

    private fun updateWeatherIfDue() {
        if (System.currentTimeMillis() - weatherFetchedAt < 20 * 60_000L) return
        fetchWeather()
    }

    private fun fetchWeather() {
        val lat = latitude ?: return
        val lon = longitude ?: return
        weatherFetchedAt = System.currentTimeMillis()
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,weather_code,is_day" +
            "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
        val client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()
        runCatching {
            val request = HttpRequest.newBuilder(URI(url))
                .timeout(Duration.ofSeconds(9))
                .header("User-Agent", "Nour-Companion/2.7.0 (Linux)")
                .GET()
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() !in 200..299) error("HTTP ${response.statusCode()}")
            val root = JsonParser.parseString(response.body()).asJsonObject
            val current = root.getAsJsonObject("current")
            val daily = root.getAsJsonObject("daily")
            val temp = current.get("temperature_2m").asDouble.roundToInt()
            val code = current.get("weather_code").asInt
            val day = current.get("is_day")?.asInt != 0
            val hi = daily.getAsJsonArray("temperature_2m_max")?.firstOrNull()?.asDouble?.roundToInt() ?: temp
            val lo = daily.getAsJsonArray("temperature_2m_min")?.firstOrNull()?.asDouble?.roundToInt() ?: temp
            state = state.copy(
                weather = NovaWeather(temp, code, day, hi, lo, cityName, System.currentTimeMillis()),
                weatherError = null
            )
        }.onFailure {
            state = state.copy(weatherError = it.message ?: "weather unavailable")
        }
    }
}
