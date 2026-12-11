package com.example.desktop.platform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.quran.QuranReciter
import com.example.platform.XdgPaths
import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

data class AudioUiState(
    val title: String = "",
    val playing: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val rate: Float = 1f,
    val isAdhan: Boolean = false,
    val source: String? = null
)

/**
 * JavaFX Media provides MP3 + HTTP + seeking without depending on system codecs.
 * The natives are bundled in javafx-media-*-linux.jar (GStreamer-lite).
 */
object NourAudio {
    var state: AudioUiState by mutableStateOf(AudioUiState())
        private set

    private val fxStarted = AtomicBoolean(false)
    private var player: MediaPlayer? = null
    private var fallbackProcess: Process? = null
    private val lock = Any()

    fun playBundled(paths: XdgPaths, fileName: String, title: String, isAdhan: Boolean = true) {
        val file = try {
            extractBundled(paths, fileName)
        } catch (e: Exception) {
            state = AudioUiState(error = e.message, title = title)
            return
        }
        playUri(file.toURI().toString(), title, isAdhan)
    }

    fun playFile(file: File, title: String, isAdhan: Boolean = false) {
        if (!file.isFile) {
            state = AudioUiState(error = "Missing audio file: ${file.name}", title = title)
            return
        }
        playUri(file.toURI().toString(), title, isAdhan)
    }

    fun playUrl(url: String, title: String, isAdhan: Boolean = false) {
        playUri(url, title, isAdhan)
    }

    private fun playUri(uri: String, title: String, isAdhan: Boolean) {
        state = AudioUiState(title = title, loading = true, isAdhan = isAdhan, source = uri)
        stopFallback()
        if (!ensureJavaFx()) {
            playWithExternalPlayer(uri, title, isAdhan)
            return
        }
        Platform.runLater {
            try {
                player?.stop()
                player?.dispose()
                val media = Media(uri)
                val p = MediaPlayer(media)
                p.rate = state.rate.toDouble()
                p.setOnReady {
                    p.play()
                    state = state.copy(playing = true, loading = false, error = null)
                }
                p.setOnPlaying {
                    state = state.copy(playing = true, loading = false)
                }
                p.setOnPaused { state = state.copy(playing = false) }
                p.setOnStopped { state = state.copy(playing = false) }
                p.setOnEndOfMedia {
                    state = state.copy(playing = false)
                    p.stop()
                }
                p.setOnError {
                    val message = p.error?.message ?: "Media error"
                    state = state.copy(playing = false, loading = false, error = message)
                }
                player = p
            } catch (e: Exception) {
                state = state.copy(playing = false, loading = false, error = e.message)
                playWithExternalPlayer(uri, title, isAdhan)
            }
        }
    }

    fun togglePlayPause() {
        if (!ensureJavaFx()) return
        Platform.runLater {
            val p = player ?: return@runLater
            if (p.status == MediaPlayer.Status.PLAYING) {
                p.pause()
            } else if (p.status == MediaPlayer.Status.PAUSED || p.status == MediaPlayer.Status.STOPPED) {
                p.play()
            }
        }
    }

    fun stop() {
        stopFallback()
        if (fxStarted.get()) {
            Platform.runLater {
                player?.stop()
                player?.dispose()
                player = null
            }
        }
        state = state.copy(playing = false, loading = false)
    }

    fun setRate(rate: Float) {
        val safe = rate.coerceIn(0.5f, 2.0f)
        state = state.copy(rate = safe)
        if (fxStarted.get()) {
            Platform.runLater { player?.rate = safe.toDouble() }
        }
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
        } catch (e: Throwable) {
            state = state.copy(error = "JavaFX: ${e.message}", loading = false)
            false
        }
    }

    private fun playWithExternalPlayer(uri: String, title: String, isAdhan: Boolean) {
        val ffplay = listOf("/usr/bin/ffplay", "/usr/bin/ffplay6").firstOrNull { File(it).canExecute() }
        if (ffplay == null) {
            state = AudioUiState(title = title, error = "No audio backend (JavaFX and ffplay unavailable)", isAdhan = isAdhan)
            return
        }
        runCatching {
            val process = ProcessBuilder(
                ffplay, "-nodisp", "-autoexit", "-loglevel", "quiet", uri
            ).redirectErrorStream(true).start()
            synchronized(lock) { fallbackProcess = process }
            state = state.copy(playing = true, loading = false, error = null, title = title, isAdhan = isAdhan)
            Thread {
                runCatching { process.waitFor() }
                synchronized(lock) {
                    if (fallbackProcess === process) {
                        fallbackProcess = null
                        state = state.copy(playing = false)
                    }
                }
            }.apply { isDaemon = true }.start()
        }.onFailure {
            state = state.copy(playing = false, loading = false, error = it.message)
        }
    }

    private fun stopFallback() {
        synchronized(lock) {
            fallbackProcess?.destroy()
            fallbackProcess = null
        }
    }

    fun extractBundled(paths: XdgPaths, fileName: String): File {
        val dir = paths.audioDir.resolve("bundled").toFile()
        dir.mkdirs()
        val target = File(dir, fileName)
        if (target.isFile && target.length() > 1024) return target
        val stream = object {}.javaClass.classLoader?.getResourceAsStream("audio/$fileName")
            ?: error("Bundled audio not found: $fileName")
        stream.use { input ->
            val tmp = File(dir, "$fileName.tmp")
            tmp.outputStream().use { output -> input.copyTo(output) }
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
        }
        return target
    }
}

object RecitationDownloader {
    suspend fun download(
        paths: XdgPaths,
        reciter: QuranReciter,
        surah: Int,
        onProgress: (Float) -> Unit
    ): File = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val dir = paths.audioDir.resolve(reciter.id).toFile()
        dir.mkdirs()
        val target = File(dir, "%03d.mp3".format(surah))
        if (target.isFile && target.length() > 50_000) {
            onProgress(1f)
            return@withContext target
        }
        val tmp = File(dir, "%03d.mp3.part".format(surah))
        val connection = (java.net.URI(reciter.surahUrl(surah)).toURL().openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Nour-Companion/2.7.0 (Linux)")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            val total = connection.contentLengthLong.coerceAtLeast(1L)
            var read = 0L
            connection.inputStream.use { input ->
                tmp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        output.write(buffer, 0, n)
                        read += n
                        onProgress((read.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                    output.flush()
                }
            }
            if (tmp.length() < 10_000) error("Downloaded file is too small")
            java.nio.file.Files.move(
                tmp.toPath(), target.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE
            )
            onProgress(1f)
            target
        } catch (e: Exception) {
            tmp.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }
}
