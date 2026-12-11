package com.example.desktop.platform.nova

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

enum class NovaRadioPhase { STOPPED, CONNECTING, PLAYING, RECONNECTING, PAUSED_FOR_PRAYER, ERROR }

data class NovaRadioSnapshot(
    val stationId: String = "cairo",
    val stationName: String = "إذاعة القرآن الكريم من القاهرة",
    val group: String = "الإذاعات",
    val phase: NovaRadioPhase = NovaRadioPhase.STOPPED,
    val volume: Float = 0.8f,
    val live: Boolean = true,
    val error: String? = null,
    val reconnectAttempt: Int = 0
) {
    val playing: Boolean get() = phase == NovaRadioPhase.PLAYING || phase == NovaRadioPhase.CONNECTING || phase == NovaRadioPhase.RECONNECTING
}

/**
 * Quran radio with the same behaviour as Nova's plugin: live stream, automatic
 * reconnect with 2/5/15 s back-off, a stall grace period, volume, and an optional
 * stop at prayer time. JavaFX Media is the native Linux player; ffplay is the
 * fallback when the JavaFX media pipeline cannot open the stream.
 */
object NovaRadio {
    var state: NovaRadioSnapshot by mutableStateOf(NovaRadioSnapshot())
        private set

    private val RETRY_SECONDS = intArrayOf(2, 5, 15)
    private val STALL_MS = 10_000L
    private val fxStarted = AtomicBoolean(false)
    private val scheduler = Executors.newScheduledThreadPool(2) { r ->
        Thread(r, "nova-radio").apply { isDaemon = true }
    }
    private var player: MediaPlayer? = null
    private var fallback: Process? = null
    @Volatile private var wantPlaying = false
    @Volatile private var pauseAtPrayer = true
    @Volatile private var fails = 0
    @Volatile private var stallTask: ScheduledFuture<*>? = null
    @Volatile private var retryTask: ScheduledFuture<*>? = null
    @Volatile private var current: NovaStation = NovaRadioStations.byId("cairo")

    fun configure(stationId: String, volumePercent: Int, pauseAtPrayerEnabled: Boolean) {
        pauseAtPrayer = pauseAtPrayerEnabled
        val station = NovaRadioStations.byId(stationId)
        val volume = (volumePercent.coerceIn(0, 100)) / 100f
        val stationChanged = station.id != current.id
        current = station
        state = state.copy(
            stationId = station.id,
            stationName = station.name,
            group = station.group,
            volume = volume,
            live = station.live
        )
        player?.let { runCatching { it.volume = volume.toDouble() } }
        if (stationChanged && wantPlaying) {
            stopInternal()
            play()
        }
    }

    fun openStation(id: String) {
        val station = NovaRadioStations.byId(id)
        current = station
        state = state.copy(stationId = station.id, stationName = station.name, group = station.group, live = station.live)
        stopInternal()
        play()
    }

    fun toggle() {
        if (wantPlaying) stop() else play()
    }

    fun play() {
        if (wantPlaying) return
        wantPlaying = true
        fails = 0
        state = state.copy(phase = NovaRadioPhase.CONNECTING, error = null, reconnectAttempt = 0)
        connect()
    }

    fun stop(reason: NovaRadioPhase = NovaRadioPhase.STOPPED) {
        wantPlaying = false
        stopInternal()
        state = state.copy(phase = reason, error = null, reconnectAttempt = 0)
    }

    fun pauseForPrayer(): Boolean {
        if (!wantPlaying || !pauseAtPrayer) return false
        stop(NovaRadioPhase.PAUSED_FOR_PRAYER)
        return true
    }

    fun setVolume(volume: Float) {
        val safe = volume.coerceIn(0f, 1f)
        state = state.copy(volume = safe)
        player?.let { runCatching { it.volume = safe.toDouble() } }
        fallback?.let { process ->
            // ffplay cannot change volume while running; restart silently at the new level.
            if (wantPlaying) {
                process.destroy()
                fallback = null
                connectFallback(current.url, safe)
            }
        }
    }

    fun restart() {
        if (!wantPlaying) return
        stopInternal()
        play()
    }

    private fun connect() {
        if (!wantPlaying) return
        cancelRetry()
        state = state.copy(phase = if (fails > 0) NovaRadioPhase.RECONNECTING else NovaRadioPhase.CONNECTING, reconnectAttempt = fails)
        if (!ensureJavaFx()) {
            connectFallback(current.url, state.volume)
            return
        }
        Platform.runLater {
            try {
                releasePlayer()
                val media = Media(current.url)
                val p = MediaPlayer(media)
                p.volume = state.volume.toDouble()
                p.setOnPlaying {
                    fails = 0
                    cancelStall()
                    state = state.copy(phase = NovaRadioPhase.PLAYING, error = null, reconnectAttempt = 0, live = current.live)
                }
                p.setOnPaused {
                    if (wantPlaying) state = state.copy(phase = NovaRadioPhase.PLAYING)
                }
                p.setOnStalled {
                    beginStallWatch()
                }
                p.setOnError {
                    val message = p.error?.message ?: "stream error"
                    playerDropped(message)
                }
                p.setOnEndOfMedia {
                    if (current.live) playerDropped("stream ended") else {
                        stopInternal()
                        state = state.copy(phase = NovaRadioPhase.STOPPED)
                    }
                }
                p.setOnHalted { if (wantPlaying) beginStallWatch() }
                player = p
                p.play()
            } catch (e: Exception) {
                connectFallback(current.url, state.volume, e.message)
            }
        }
    }

    private fun beginStallWatch() {
        if (!wantPlaying) return
        cancelStall()
        stallTask = scheduler.schedule({
            val p = player
            if (wantPlaying && (p == null || p.status != MediaPlayer.Status.PLAYING)) {
                playerDropped("stream stalled")
            }
        }, STALL_MS, TimeUnit.MILLISECONDS)
    }

    private fun playerDropped(message: String) {
        if (!wantPlaying) return
        cancelStall()
        if (!current.live) {
            stopInternal()
            state = state.copy(phase = NovaRadioPhase.ERROR, error = message)
            return
        }
        val wait = RETRY_SECONDS[fails.coerceAtMost(RETRY_SECONDS.size - 1)]
        fails++
        state = state.copy(phase = NovaRadioPhase.RECONNECTING, error = null, reconnectAttempt = fails)
        cancelRetry()
        retryTask = scheduler.schedule({ connect() }, wait.toLong(), TimeUnit.SECONDS)
    }

    private fun connectFallback(url: String, volume: Float, reason: String? = null) {
        if (!wantPlaying) return
        val ffplay = listOf("/usr/bin/ffplay", "/usr/bin/ffplay6").firstOrNull { File(it).canExecute() }
        if (ffplay == null) {
            wantPlaying = false
            state = state.copy(
                phase = NovaRadioPhase.ERROR,
                error = reason ?: "No audio backend for this stream"
            )
            return
        }
        runCatching {
            val process = ProcessBuilder(
                ffplay, "-nodisp", "-autoexit", "-loglevel", "quiet",
                "-volume", (volume * 100).toInt().coerceIn(0, 100).toString(), url
            ).redirectErrorStream(true).start()
            fallback = process
            state = state.copy(phase = NovaRadioPhase.PLAYING, error = null)
            Thread {
                runCatching { process.waitFor() }
                if (fallback === process) {
                    fallback = null
                    if (wantPlaying) playerDropped("ffplay stopped")
                }
            }.apply { isDaemon = true }.start()
        }.onFailure {
            wantPlaying = false
            state = state.copy(phase = NovaRadioPhase.ERROR, error = it.message)
        }
    }

    private fun stopInternal() {
        cancelRetry()
        cancelStall()
        if (fxStarted.get()) {
            Platform.runLater { releasePlayer() }
        }
        fallback?.destroy()
        fallback = null
    }

    private fun releasePlayer() {
        runCatching {
            player?.stop()
            player?.dispose()
        }
        player = null
    }

    private fun cancelRetry() {
        retryTask?.cancel(false)
        retryTask = null
    }

    private fun cancelStall() {
        stallTask?.cancel(false)
        stallTask = null
    }

    private fun ensureJavaFx(): Boolean {
        if (fxStarted.get()) return true
        return try {
            Platform.startup { }
            fxStarted.set(true)
            true
        } catch (_: IllegalStateException) {
            fxStarted.set(true)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
