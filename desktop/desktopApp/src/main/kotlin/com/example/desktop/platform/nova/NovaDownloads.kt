package com.example.desktop.platform.nova

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.desktop.platform.Notifier
import com.example.desktop.platform.PrayerEvent
import com.example.localization.AppLanguage
import com.example.platform.XdgPaths
import java.io.File
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLDecoder
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardWatchEventKinds
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min

enum class NovaDownloadStatus { DOWNLOADING, PAUSED, COMPLETED, ERROR }

data class NovaDownloadItem(
    val id: String,
    val name: String,
    val path: Path,
    val url: String = "",
    val source: String = "folder",
    val status: NovaDownloadStatus = NovaDownloadStatus.DOWNLOADING,
    val downloaded: Long = 0L,
    val total: Long = 0L,
    val speed: Long = 0L,
    val etaSeconds: Long? = null,
    val error: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progress: Float? get() = if (total > 0) (downloaded.toFloat() / total).coerceIn(0f, 1f) else null
    val managed: Boolean get() = source == "nour"
    val partial: Boolean get() = status == NovaDownloadStatus.DOWNLOADING || status == NovaDownloadStatus.PAUSED
}

/**
 * XDG-native download monitor.
 *
 * Browser downloads are visible while they are being written as .crdownload,
 * .part, .opdownload, .download, .tmp or .partial files in the XDG download
 * folder (WatchService + a one-second size poll for progress and speed).
 * Pause/resume is only possible for downloads Nour manages itself, because a
 * browser's partial file cannot be resumed by another process; those rows say so
 * rather than pretending to pause them.
 */
object NovaDownloads {
    var items: List<NovaDownloadItem> by mutableStateOf(emptyList())
        private set
    var folder: Path = Path.of(System.getProperty("user.home"), "Downloads")
        private set

    private val started = AtomicBoolean(false)
    private val executor = Executors.newScheduledThreadPool(4) { r ->
        Thread(r, "nova-downloads").apply { isDaemon = true }
    }
    private val lock = Any()
    private val managed = ConcurrentHashMap<String, ManagedTask>()
    private val folderEntries = LinkedHashMap<String, FolderEntry>()
    private val seenAtStart = HashSet<String>()
    private var paths: XdgPaths? = null
    private var primed = false
    private var lastScan = 0L
    @Volatile private var language = AppLanguage.ARABIC

    private val partialSuffixes = listOf(
        ".crdownload", ".part", ".opdownload", ".download", ".partial", ".tmp", ".!ut", ".aria2", ".nourpart"
    )

    private class ManagedTask(
        val id: String,
        val url: String,
        val target: Path,
        val part: Path,
        val name: String,
        val createdAt: Long = System.currentTimeMillis()
    ) {
        @Volatile var status: NovaDownloadStatus = NovaDownloadStatus.DOWNLOADING
        @Volatile var downloaded: Long = 0L
        @Volatile var total: Long = 0L
        @Volatile var speed: Long = 0L
        @Volatile var error: String? = null
        @Volatile var paused = false
        @Volatile var connection: HttpURLConnection? = null
        @Volatile var lastReportAt = 0L
    }

    private class FolderEntry(
        var path: Path,
        var partial: Boolean,
        var size: Long,
        var lastSize: Long,
        var lastAt: Long,
        var speed: Long,
        val firstSeen: Long,
        var completedAt: Long = 0L
    )

    fun configure(xdgPaths: XdgPaths, appLanguage: AppLanguage) {
        paths = xdgPaths
        language = appLanguage
        folder = xdgPaths.downloadsDir.toFile().let { if (it.isDirectory) it.toPath() else Path.of(System.getProperty("user.home"), "Downloads") }
        runCatching { Files.createDirectories(folder) }
        if (started.compareAndSet(false, true)) {
            startWatcher()
            executor.scheduleWithFixedDelay({ runCatching { scan() } }, 0, 1_000, TimeUnit.MILLISECONDS)
            executor.scheduleWithFixedDelay({ runCatching { publish() } }, 0, 700, TimeUnit.MILLISECONDS)
        }
    }

    fun download(urlText: String): Boolean {
        val url = urlText.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) return false
        val id = "nour:${System.nanoTime()}"
        val fileName = runCatching {
            val raw = URI(url).path.substringAfterLast('/')
            URLDecoder.decode(raw, "UTF-8").ifBlank { "download-${System.currentTimeMillis()}" }
        }.getOrDefault("download-${System.currentTimeMillis()}")
        val safeName = fileName.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(160)
        val target = uniqueTarget(folder.resolve(safeName))
        val part = target.resolveSibling(target.fileName.toString() + ".nourpart")
        val task = ManagedTask(id, url, target, part, target.fileName.toString())
        managed[id] = task
        publish()
        executor.execute { runManaged(task) }
        return true
    }

    fun pause(id: String) {
        managed[id]?.let { task ->
            if (task.status != NovaDownloadStatus.DOWNLOADING) return
            task.paused = true
            runCatching { task.connection?.disconnect() }
            task.speed = 0L
            task.status = NovaDownloadStatus.PAUSED
            publish()
        }
    }

    fun resume(id: String) {
        val task = managed[id] ?: return
        if (task.status != NovaDownloadStatus.PAUSED && task.status != NovaDownloadStatus.ERROR) return
        task.paused = false
        task.error = null
        task.status = NovaDownloadStatus.DOWNLOADING
        publish()
        executor.execute { runManaged(task) }
    }

    fun remove(id: String) {
        val task = managed.remove(id) ?: return
        task.paused = true
        runCatching { task.connection?.disconnect() }
        runCatching { Files.deleteIfExists(task.part) }
        publish()
    }

    fun dismissCompleted() {
        managed.entries.removeIf { task ->
            val done = task.value.status == NovaDownloadStatus.COMPLETED
            if (done) {
                folderEntries.entries.removeIf { it.value.path.toAbsolutePath() == task.value.target.toAbsolutePath() }
            }
            done
        }
        folderEntries.entries.removeIf { !it.value.partial && it.value.completedAt > 0L }
        publish()
    }

    fun open(item: NovaDownloadItem) {
        if (item.status != NovaDownloadStatus.COMPLETED) return
        LinuxExec.run(listOf("xdg-open", item.path.toAbsolutePath().toString()), 4_000)
    }

    fun reveal(item: NovaDownloadItem) {
        val parent = item.path.parent ?: return
        LinuxExec.run(listOf("xdg-open", parent.toAbsolutePath().toString()), 4_000)
    }

    fun openFolder() {
        runCatching { Files.createDirectories(folder) }
        LinuxExec.run(listOf("xdg-open", folder.toAbsolutePath().toString()), 4_000)
    }

    fun refreshNow() {
        executor.execute { runCatching { scan() } }
    }

    val active: Boolean
        get() = items.any { it.status == NovaDownloadStatus.DOWNLOADING }

    val totalSpeed: Long
        get() = items.filter { it.status == NovaDownloadStatus.DOWNLOADING }.sumOf { it.speed }

    /** Overall progress when every moving download has a known size, otherwise null. */
    val overallProgress: Float?
        get() {
            val moving = items.filter { it.status == NovaDownloadStatus.DOWNLOADING }
            if (moving.isEmpty() || moving.any { it.total <= 0 }) return null
            val total = moving.sumOf { it.total }
            val done = moving.sumOf { min(it.downloaded, it.total) }
            return if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else null
        }

    private fun startWatcher() {
        executor.execute {
            runCatching {
                while (true) {
                    val service = FileSystems.getDefault().newWatchService()
                    service.use { watch ->
                        folder.register(
                            watch,
                            StandardWatchEventKinds.ENTRY_CREATE,
                            StandardWatchEventKinds.ENTRY_DELETE,
                            StandardWatchEventKinds.ENTRY_MODIFY
                        )
                        while (true) {
                            val watchKey = watch.take()
                            watchKey.pollEvents()
                            watchKey.reset()
                        }
                    }
                }
            }
        }
    }

    private fun scan() = synchronized(lock) {
        val now = System.currentTimeMillis()
        if (now - lastScan < 850) return@synchronized
        lastScan = now

        val files = runCatching {
            Files.list(folder).use { stream ->
                stream.filter { Files.isRegularFile(it) }
                    .limit(300)
                    .toList()
            }
        }.getOrDefault(emptyList()).filterNot { isManagedPath(it) }

        val initialScan = !primed
        if (initialScan) {
            files.forEach { seenAtStart.add(it.toAbsolutePath().toString()) }
        }

        val livePaths = HashSet<String>()
        for (file in files) {
            val key = file.toAbsolutePath().toString()
            val name = file.fileName.toString()
            val partial = partialSuffixes.any { name.lowercase().endsWith(it) }
            val size = runCatching { Files.size(file) }.getOrDefault(0L)
            val modified = runCatching { Files.getLastModifiedTime(file).toMillis() }.getOrDefault(0L)
            val entry = folderEntries[key]
            if (partial) {
                livePaths.add(key)
                if (entry == null) {
                    folderEntries[key] = FolderEntry(file, true, size, size, now, 0L, now)
                    if (!initialScan) announceStart(displayName(name))
                } else {
                    val delta = max(0L, size - entry.size)
                    val elapsed = max(1L, now - entry.lastAt)
                    if (delta > 0) entry.speed = (delta * 1000L / elapsed)
                    else if (now - entry.lastAt > 6_000L) entry.speed = 0L
                    entry.size = size
                    entry.lastAt = now
                }
            } else {
                val recent = modified >= now - 15 * 60_000L
                val wasPartial = entry?.partial == true
                if ((recent && key !in seenAtStart) || (recent && wasPartial)) {
                    if (entry == null) {
                        folderEntries[key] = FolderEntry(file, false, size, size, now, 0L, now, completedAt = now)
                        if (!initialScan) announceDone(displayName(name))
                    } else if (wasPartial) {
                        entry.partial = false
                        entry.completedAt = now
                        entry.size = size
                        announceDone(displayName(name))
                    } else if (entry.completedAt == 0L) {
                        entry.completedAt = now
                    }
                }
            }
        }

        // A partial file that disappeared has either finished (renamed) or been cancelled.
        folderEntries.entries.removeIf { (key, entry) ->
            if (entry.partial && key !in livePaths) {
                val finalPath = finalPathOf(entry.path)
                if (Files.exists(finalPath)) {
                    entry.partial = false
                    entry.completedAt = now
                    entry.path = finalPath
                    entry.size = runCatching { Files.size(finalPath) }.getOrDefault(entry.size)
                    false
                } else {
                    true
                }
            } else if (!entry.partial && entry.completedAt > 0 && now - entry.completedAt > 60 * 60_000L) {
                true
            } else {
                false
            }
        }
        primed = true
        publishLocked()
    }

    private fun finalPathOf(partial: Path): Path {
        val name = partial.fileName.toString()
        val suffix = partialSuffixes.firstOrNull { name.lowercase().endsWith(it) } ?: return partial
        return partial.resolveSibling(name.dropLast(suffix.length))
    }

    /**
     * A managed download already has its own row, with a real URL, resume and ETA.
     * Watching its .nourpart/final file as well used to show the same download twice.
     */
    private fun isManagedPath(file: Path): Boolean {
        val absolute = file.toAbsolutePath().normalize()
        return managed.values.any { task ->
            task.target.toAbsolutePath().normalize() == absolute ||
                task.part.toAbsolutePath().normalize() == absolute
        }
    }

    private fun publish() = synchronized(lock) { publishLocked() }

    private fun publishLocked() {
        val folderItems = folderEntries.map { (key, entry) ->
            NovaDownloadItem(
                id = "folder:$key",
                name = displayName(entry.path.fileName.toString()),
                path = entry.path,
                source = "folder",
                status = if (entry.partial) NovaDownloadStatus.DOWNLOADING else NovaDownloadStatus.COMPLETED,
                downloaded = entry.size,
                total = 0L,
                speed = entry.speed,
                createdAt = entry.firstSeen
            )
        }
        val managedItems = managed.values.map { task ->
            val eta = if (task.speed > 0 && task.total > task.downloaded) {
                (task.total - task.downloaded) / task.speed
            } else null
            NovaDownloadItem(
                id = task.id,
                name = task.name,
                path = task.target,
                url = task.url,
                source = "nour",
                status = task.status,
                downloaded = task.downloaded,
                total = task.total,
                speed = task.speed,
                etaSeconds = eta,
                error = task.error,
                createdAt = task.createdAt
            )
        }
        val merged = (managedItems + folderItems).sortedWith(
            compareBy<NovaDownloadItem> {
                when (it.status) {
                    NovaDownloadStatus.DOWNLOADING -> 0
                    NovaDownloadStatus.PAUSED -> 1
                    NovaDownloadStatus.ERROR -> 2
                    NovaDownloadStatus.COMPLETED -> 3
                }
            }.thenByDescending { it.createdAt }
        )
        items = merged
    }

    private fun runManaged(task: ManagedTask) {
        if (task.paused) return
        var connection: HttpURLConnection? = null
        try {
            while (true) {
                if (task.paused) {
                    task.status = NovaDownloadStatus.PAUSED
                    return
                }
                val existing = runCatching { Files.size(task.part) }.getOrDefault(0L)
                task.downloaded = existing
                connection = (URI(task.url).toURL().openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20_000
                    readTimeout = 30_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Nour-Companion/2.7.0 (Linux)")
                    if (existing > 0) setRequestProperty("Range", "bytes=$existing-")
                }
                task.connection = connection
                val code = connection.responseCode
                if (code !in 200..299) error("HTTP $code")
                if (code == 200 && existing > 0) {
                    // The server ignored Range: restart from the beginning.
                    runCatching { Files.deleteIfExists(task.part) }
                    task.downloaded = 0L
                }
                val length = connection.contentLengthLong
                task.total = if (length > 0) length + (if (code == 206) existing else 0L) else 0L
                task.status = NovaDownloadStatus.DOWNLOADING
                connection.inputStream.use { input ->
                    RandomAccessFile(task.part.toFile(), "rw").use { output ->
                        if (code == 200) output.setLength(0)
                        output.seek(task.downloaded)
                        val buffer = ByteArray(128 * 1024)
                        var lastTick = System.currentTimeMillis()
                        var lastBytes = task.downloaded
                        while (true) {
                            if (task.paused) return
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            task.downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastTick >= 700L) {
                                val rate = ((task.downloaded - lastBytes) * 1000L / max(1L, now - lastTick))
                                task.speed = (task.speed * 0.45f + rate * 0.55f).toLong()
                                lastTick = now
                                lastBytes = task.downloaded
                            }
                        }
                        output.fd.sync()
                    }
                }
                if (task.downloaded > 0) {
                    runCatching {
                        Files.move(
                            task.part, task.target,
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING
                        )
                    }.onFailure {
                        task.error = it.message
                        task.status = NovaDownloadStatus.ERROR
                        return
                    }
                    task.speed = 0
                    task.status = NovaDownloadStatus.COMPLETED
                    announceDone(task.name)
                    return
                }
                error("Empty download")
            }
        } catch (e: Exception) {
            if (task.paused) {
                task.status = NovaDownloadStatus.PAUSED
            } else {
                task.status = NovaDownloadStatus.ERROR
                task.error = e.message ?: "Download failed"
            }
        } finally {
            runCatching { connection?.disconnect() }
            task.connection = null
            publish()
        }
    }

    private fun uniqueTarget(target: Path): Path {
        if (!Files.exists(target)) return target
        val name = target.fileName.toString()
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var index = 1
        while (true) {
            val candidate = target.resolveSibling("$base ($index)$ext")
            if (!Files.exists(candidate)) return candidate
            index++
        }
    }

    private fun displayName(raw: String): String {
        var name = raw
        partialSuffixes.firstOrNull { name.lowercase().endsWith(it) }?.let {
            name = name.dropLast(it.length)
        }
        return name.ifBlank { raw }
    }

    private fun announceStart(name: String) {
        notify(
            ar = "بدأ تنزيل $name",
            en = "Download started: $name",
            fr = "Téléchargement démarré : $name"
        )
    }

    private fun announceDone(name: String) {
        notify(
            ar = "اكتمل تنزيل $name",
            en = "Download complete: $name",
            fr = "Téléchargement terminé : $name"
        )
    }

    private fun notify(ar: String, en: String, fr: String) {
        val message = when (language) {
            AppLanguage.ARABIC -> ar
            AppLanguage.ENGLISH -> en
            AppLanguage.FRENCH -> fr
        }
        val targetPaths = paths ?: return
        runCatching { Notifier.send(PrayerEvent("Nour — التنزيلات", message, urgency = "normal"), targetPaths) }
    }
}
