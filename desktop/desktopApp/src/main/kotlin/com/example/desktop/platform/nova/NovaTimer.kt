package com.example.desktop.platform.nova

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.math.PI
import kotlin.math.sin

enum class NovaTimerPhase { NONE, FOCUS, BREAK }

data class NovaTimerSnapshot(
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val running: Boolean = false,
    val phase: NovaTimerPhase = NovaTimerPhase.NONE,
    val focusRound: Int = 0,
    val alarm: Boolean = false,
    val completedLabel: String = ""
) {
    val active: Boolean get() = running || remainingSeconds > 0 || alarm
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

/**
 * Island timer: quick presets, a free ±5 min timer up to three hours, and focus
 * rounds (focus → short break, every fourth break is long). The 30-second alarm
 * keeps ringing until dismissed, matching Nova's timer behaviour.
 */
object NovaTimer {
    var state: NovaTimerSnapshot by mutableStateOf(NovaTimerSnapshot())
        private set

    private val executor = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "nova-timer").apply { isDaemon = true }
    }
    @Volatile private var endAt = 0L
    @Volatile private var focusMinutes = 25
    @Volatile private var breakMinutes = 5
    @Volatile private var longBreakMinutes = 15
    @Volatile private var lastAlarmAt = 0L

    init {
        executor.scheduleWithFixedDelay({ runCatching { tick() } }, 0, 250, TimeUnit.MILLISECONDS)
    }

    fun configure(focus: Int, shortBreak: Int, longBreak: Int) {
        focusMinutes = focus.coerceIn(1, 180)
        breakMinutes = shortBreak.coerceIn(1, 60)
        longBreakMinutes = longBreak.coerceIn(1, 120)
    }

    fun selectMinutes(minutes: Int) {
        val safe = minutes.coerceIn(1, 180)
        stopAlarm(silent = true)
        endAt = 0L
        state = NovaTimerSnapshot(totalSeconds = safe * 60, remainingSeconds = safe * 60)
    }

    fun adjust(deltaMinutes: Int) {
        if (state.running || state.phase != NovaTimerPhase.NONE && state.phase != NovaTimerPhase.NONE) return
        val total = ((state.totalSeconds / 60) + deltaMinutes).coerceIn(1, 180)
        endAt = 0L
        state = state.copy(
            totalSeconds = total * 60,
            remainingSeconds = total * 60,
            alarm = false,
            completedLabel = ""
        )
    }

    fun adjustSeconds(deltaSeconds: Int) {
        if (state.running) return
        val total = (state.totalSeconds + deltaSeconds).coerceIn(60, 3 * 3600)
        state = state.copy(
            totalSeconds = total,
            remainingSeconds = total,
            phase = NovaTimerPhase.NONE,
            alarm = false
        )
    }

    fun toggle() {
        val current = state
        if (current.alarm) {
            stopAlarm()
            return
        }
        if (current.running) {
            val remaining = ((endAt - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
            endAt = 0
            state = current.copy(remainingSeconds = remaining, running = false)
            return
        }
        val total = if (current.totalSeconds > 0) current.totalSeconds else 5 * 60
        val remaining = if (current.remainingSeconds > 0) current.remainingSeconds else total
        endAt = System.currentTimeMillis() + remaining * 1000L
        state = current.copy(totalSeconds = total, remainingSeconds = remaining, running = true, alarm = false)
    }

    fun reset() {
        stopAlarm(silent = true)
        endAt = 0L
        state = NovaTimerSnapshot()
    }

    fun startFocus() {
        stopAlarm(silent = true)
        beginPhase(NovaTimerPhase.FOCUS, focusMinutes, round = 0)
    }

    fun dismissAlarm() = stopAlarm()

    private fun beginPhase(phase: NovaTimerPhase, minutes: Int, round: Int = state.focusRound) {
        val seconds = minutes.coerceIn(1, 180) * 60
        endAt = System.currentTimeMillis() + seconds * 1000L
        state = NovaTimerSnapshot(
            totalSeconds = seconds,
            remainingSeconds = seconds,
            running = true,
            phase = phase,
            focusRound = round
        )
    }

    private fun tick() {
        val current = state
        if (current.running && endAt > 0L) {
            val remaining = ((endAt - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
            if (remaining != current.remainingSeconds) {
                state = current.copy(remainingSeconds = remaining)
            }
            if (remaining <= 0) finishSession()
        }
        if (state.alarm && System.currentTimeMillis() - lastAlarmAt >= 30_000L) {
            ring()
        }
    }

    private fun finishSession() {
        val current = state
        endAt = 0L
        when (current.phase) {
            NovaTimerPhase.FOCUS -> {
                val round = current.focusRound + 1
                val breakLength = if (round % 4 == 0) longBreakMinutes else breakMinutes
                state = current.copy(
                    running = true,
                    alarm = true,
                    phase = NovaTimerPhase.BREAK,
                    focusRound = round,
                    totalSeconds = breakLength * 60,
                    remainingSeconds = breakLength * 60,
                    completedLabel = "focus"
                )
                endAt = System.currentTimeMillis() + breakLength * 60_000L
                ring()
            }
            NovaTimerPhase.BREAK -> {
                state = current.copy(
                    running = true,
                    alarm = true,
                    phase = NovaTimerPhase.FOCUS,
                    totalSeconds = focusMinutes * 60,
                    remainingSeconds = focusMinutes * 60,
                    completedLabel = "break"
                )
                endAt = System.currentTimeMillis() + focusMinutes * 60_000L
                ring()
            }
            NovaTimerPhase.NONE -> {
                state = current.copy(
                    running = false,
                    remainingSeconds = 0,
                    alarm = true,
                    completedLabel = "timer"
                )
                ring()
            }
        }
    }

    private fun stopAlarm(silent: Boolean = false) {
        lastAlarmAt = 0L
        if (state.alarm) state = state.copy(alarm = false, completedLabel = "")
        if (silent) Unit
    }

    private fun ring() {
        lastAlarmAt = System.currentTimeMillis()
        NovaTones.alarm()
    }
}

/** Three soft notes generated on the fly, so no extra audio asset is needed. */
object NovaTones {
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "nova-tones").apply { isDaemon = true }
    }

    fun alarm() {
        executor.execute {
            val played = runCatching { play() }.getOrDefault(false)
            if (!played) {
                runCatching {
                    repeat(3) {
                        java.awt.Toolkit.getDefaultToolkit().beep()
                        Thread.sleep(180)
                    }
                }
            }
        }
    }

    private fun play(): Boolean {
        val sampleRate = 44_100f
        val format = AudioFormat(sampleRate, 16, 1, true, false)
        val notes = listOf(880.0, 1_108.0, 1_318.0)
        val noteMs = 210
        val totalSamples = (sampleRate * (notes.size * noteMs + 120) / 1000f).toInt()
        val buffer = ByteArray(totalSamples * 2)
        var index = 0
        for ((noteIndex, frequency) in notes.withIndex()) {
            val start = (sampleRate * noteIndex * noteMs / 1000f).toInt()
            val length = (sampleRate * noteMs / 1000f).toInt()
            for (i in 0 until length) {
                val attack = (i / (sampleRate * 0.012f)).coerceAtMost(1f)
                val decay = (1f - i.toFloat() / length).coerceIn(0f, 1f)
                val envelope = attack * decay
                val value = (sin(2.0 * PI * frequency * i / sampleRate) * 8_000 * envelope).toInt()
                val target = (start + i) * 2
                if (target + 1 < buffer.size) {
                    buffer[target] = (value and 0xFF).toByte()
                    buffer[target + 1] = ((value shr 8) and 0xFF).toByte()
                }
                index = target
            }
        }
        val line = AudioSystem.getSourceDataLine(format)
        line.open(format)
        line.start()
        line.write(buffer, 0, index + 2)
        line.drain()
        line.close()
        return true
    }
}
