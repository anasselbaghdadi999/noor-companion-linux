package com.example.desktop.platform.nova

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import java.io.File
import java.net.URI
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Linux media bridge: MPRIS over D-Bus (org.mpris.MediaPlayer2).
 *
 * Any MPRIS-capable player is supported without extra plugins: VLC, Rhythmbox,
 * Spotify, Firefox/Chrome/Brave (YouTube included), mpv with mpris and so on.
 * Windows media sessions do not exist on Linux, so this is the native replacement.
 */
data class NovaMediaSnapshot(
    val available: Boolean = false,
    val playerBus: String = "",
    val playerName: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val playing: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1f,
    val muted: Boolean = false,
    val canGoNext: Boolean = false,
    val canGoPrevious: Boolean = false,
    val canSeek: Boolean = false,
    val artUrl: String = "",
    val trackId: String = "",
    val updatedAt: Long = 0L,
    val error: String? = null
)

object NovaMedia {
    var state: NovaMediaSnapshot by mutableStateOf(NovaMediaSnapshot())
        private set
    var artwork: ImageBitmap? by mutableStateOf(null)
        private set

    private val started = AtomicBoolean(false)
    private val executor = Executors.newScheduledThreadPool(2) { r ->
        Thread(r, "nova-mpris").apply { isDaemon = true }
    }
    @Volatile private var bus: String? = null
    @Volatile private var lastArtUrl: String = ""
    @Volatile private var lastVolume: Float = 1f
    @Volatile private var lastTrackKey: String = ""

    fun ensureStarted() {
        if (!started.compareAndSet(false, true)) return
        executor.scheduleWithFixedDelay({ runCatching { poll() } }, 0, 1_500, TimeUnit.MILLISECONDS)
    }

    fun playPause() = command("PlayPause") {
        state = state.copy(playing = !state.playing, updatedAt = System.currentTimeMillis())
    }

    fun play() = command("Play") { state = state.copy(playing = true) }

    fun pause() = command("Pause") { state = state.copy(playing = false) }

    fun next() = command("Next")

    fun previous() = command("Previous")

    fun toggleMute() {
        val target = if (state.muted || state.volume <= 0.001f) {
            lastVolume.coerceAtLeast(0.15f)
        } else {
            0f
        }
        setVolume(target)
    }

    fun setVolume(value: Float) {
        val safe = value.coerceIn(0f, 1f)
        if (safe > 0.001f) lastVolume = safe
        state = state.copy(volume = safe, muted = safe <= 0.001f)
        val target = bus ?: return
        executor.execute {
            exec(
                "gdbus", "call", "--session", "--dest", target,
                "--object-path", "/org/mpris/MediaPlayer2",
                "--method", "org.freedesktop.DBus.Properties.Set",
                "org.mpris.MediaPlayer2.Player", "Volume", "<$safe>"
            )
        }
    }

    fun seekTo(seconds: Double) {
        val target = bus ?: return
        val micros = (seconds.coerceAtLeast(0.0) * 1_000_000.0).toLong()
        val track = state.trackId
        val currentMicros = state.positionMs * 1_000L
        state = state.copy(positionMs = (seconds * 1000).toLong(), updatedAt = System.currentTimeMillis())
        executor.execute {
            // SetPosition is the accurate call; a few browser MPRIS implementations only
            // expose Seek, so fall back to a relative seek.
            val absolute = if (track.isNotBlank()) {
                exec(
                    "gdbus", "call", "--session", "--dest", target,
                    "--object-path", "/org/mpris/MediaPlayer2",
                    "--method", "org.mpris.MediaPlayer2.Player.SetPosition",
                    track, micros.toString()
                )
            } else {
                null
            }
            if (absolute == null) {
                val delta = micros - currentMicros
                exec(
                    "gdbus", "call", "--session", "--dest", target,
                    "--object-path", "/org/mpris/MediaPlayer2",
                    "--method", "org.mpris.MediaPlayer2.Player.Seek",
                    delta.toString()
                )
            }
        }
    }

    fun refreshNow() {
        executor.execute { runCatching { poll() } }
    }

    private fun command(method: String, optimistic: () -> Unit = {}) {
        val target = bus ?: return
        optimistic()
        executor.execute {
            exec(
                "gdbus", "call", "--session", "--dest", target,
                "--object-path", "/org/mpris/MediaPlayer2",
                "--method", "org.mpris.MediaPlayer2.Player.$method"
            )
            Thread.sleep(180)
            runCatching { poll() }
        }
    }

    private fun poll() {
        val names = listPlayerNames()
        if (names.isEmpty()) {
            bus = null
            state = NovaMediaSnapshot()
            artwork = null
            lastArtUrl = ""
            lastTrackKey = ""
            return
        }

        var target = bus?.takeIf { it in names }
        if (target == null) {
            target = names.firstOrNull { playerStatus(it) == "Playing" }
                ?: names.firstOrNull { playerStatus(it) != "Stopped" }
                ?: names.first()
            bus = target
        }

        val player = getAll(target, "org.mpris.MediaPlayer2.Player") ?: return
        val root = getAll(target, "org.mpris.MediaPlayer2").orEmpty()

        val playback = Regex("'PlaybackStatus': <'([^']*)'>").find(player)?.groupValues?.get(1) ?: "Stopped"
        val title = firstString(player, "xesam:title")
        val album = firstString(player, "xesam:album")
        val artist = artistList(player)
        val durMicros = firstLong(player, "mpris:length") ?: 0L
        val positionMicros = firstLong(player, "Position") ?: 0L
        val track = Regex("'mpris:trackid': <objectpath '([^']*)'>").find(player)?.groupValues?.get(1).orEmpty()
        val artUrl = firstString(player, "mpris:artUrl")
        val volume = Regex("'Volume': <([0-9.eE+-]+)>").find(player)?.groupValues?.get(1)?.toFloatOrNull() ?: 1f
        val canNext = bool(player, "CanGoNext")
        val canPrev = bool(player, "CanGoPrevious")
        val canSeek = bool(player, "CanSeek")
        val identity = firstString(root, "Identity").ifBlank { friendlyBusName(target) }

        if (volume > 0.001f) lastVolume = volume

        val trackKey = "$target|$title|$artist|$artUrl"
        if (trackKey != lastTrackKey) {
            lastTrackKey = trackKey
            if (artUrl != lastArtUrl) {
                lastArtUrl = artUrl
                artwork = loadArtwork(artUrl)
            }
        }

        state = NovaMediaSnapshot(
            available = title.isNotBlank() || playback != "Stopped",
            playerBus = target,
            playerName = identity,
            title = title.ifBlank { "—" },
            artist = artist,
            album = album,
            playing = playback == "Playing",
            positionMs = positionMicros / 1000L,
            durationMs = durMicros / 1000L,
            volume = volume.coerceIn(0f, 1f),
            muted = volume <= 0.001f,
            canGoNext = canNext,
            canGoPrevious = canPrev,
            canSeek = canSeek,
            artUrl = artUrl,
            trackId = track,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun listPlayerNames(): List<String> {
        val out = exec(
            "gdbus", "call", "--session", "--dest", "org.freedesktop.DBus",
            "--object-path", "/org/freedesktop/DBus",
            "--method", "org.freedesktop.DBus.ListNames"
        ) ?: return emptyList()
        return Regex("'([^']+)'").findAll(out)
            .map { it.groupValues[1] }
            .filter { it.startsWith("org.mpris.MediaPlayer2.") }
            .filterNot { it.contains("playerctld") }
            .distinct()
            .take(8)
            .toList()
    }

    private fun playerStatus(target: String): String {
        val out = exec(
            "gdbus", "call", "--session", "--dest", target,
            "--object-path", "/org/mpris/MediaPlayer2",
            "--method", "org.freedesktop.DBus.Properties.Get",
            "org.mpris.MediaPlayer2.Player", "PlaybackStatus"
        ) ?: return "Stopped"
        return Regex("'([^']*)'").find(out)?.groupValues?.get(1) ?: "Stopped"
    }

    private fun getAll(target: String, iface: String): String? = exec(
        "gdbus", "call", "--session", "--dest", target,
        "--object-path", "/org/mpris/MediaPlayer2",
        "--method", "org.freedesktop.DBus.Properties.GetAll", iface
    )

    private fun firstString(text: String, key: String): String {
        val pattern = Regex("'" + Regex.escape(key) + "': <'((?:[^'\\\\]|\\\\.)*)'>")
        return pattern.find(text)?.groupValues?.get(1)?.let(::unescape).orEmpty()
    }

    private fun firstLong(text: String, key: String): Long? {
        val pattern = Regex("'" + Regex.escape(key) + "': <(?:u?int(?:16|32|64) )?(-?\\d+)>")
        return pattern.find(text)?.groupValues?.get(1)?.toLongOrNull()
    }

    private fun bool(text: String, key: String): Boolean =
        Regex("'" + Regex.escape(key) + "': <(true|false)>").find(text)?.groupValues?.get(1) == "true"

    private fun artistList(text: String): String {
        val inner = Regex("'xesam:artist': <\\[(.*?)](?:,\\s*'|>|\\})", RegexOption.DOT_MATCHES_ALL)
            .find(text)?.groupValues?.get(1) ?: return ""
        return Regex("'((?:[^'\\\\]|\\\\.)*)'").findAll(inner)
            .map { unescape(it.groupValues[1]) }
            .filter { it.isNotBlank() }
            .joinToString(", ")
    }

    private fun unescape(value: String): String = value
        .replace("\\'", "'")
        .replace("\\\\", "\\")
        .replace("\\n", "\n")
        .replace("\\t", "\t")

    private fun friendlyBusName(target: String): String {
        val raw = target.removePrefix("org.mpris.MediaPlayer2.")
        return raw.substringBefore('.').replaceFirstChar { it.uppercase() }
    }

    private fun loadArtwork(url: String): ImageBitmap? {
        if (url.isBlank()) return null
        return runCatching {
            val bytes = when {
                url.startsWith("file://") -> File(URI(url)).readBytes()
                url.startsWith("http://") || url.startsWith("https://") -> {
                    val connection = URL(url).openConnection().apply {
                        connectTimeout = 4_000
                        readTimeout = 6_000
                        setRequestProperty("User-Agent", "Nour-Companion/2.7.0 (Linux)")
                    }
                    connection.getInputStream().use { it.readBytes() }
                }
                File(url).isFile -> File(url).readBytes()
                else -> return null
            }
            if (bytes.isEmpty()) return null
            Image.makeFromEncoded(bytes).toComposeImageBitmap()
        }.getOrNull()
    }

    private fun exec(vararg command: String): String? = LinuxExec.run(command.toList(), timeoutMs = 2_500)
}

/** Tiny process helper used by the Linux-native Nova services. */
object LinuxExec {
    fun run(command: List<String>, timeoutMs: Long = 5_000, stdin: ByteArray? = null): String? {
        return runCatching {
            val process = ProcessBuilder(command)
                .redirectErrorStream(true)
                .start()
            if (stdin != null) {
                process.outputStream.use { it.write(stdin) }
            } else {
                process.outputStream.close()
            }
            val output = process.inputStream.readBytes()
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly()
                null
            } else {
                String(output)
            }
        }.getOrNull()
    }

    fun available(command: String): Boolean =
        listOf("/usr/bin/$command", "/bin/$command").any { File(it).canExecute() }
}
