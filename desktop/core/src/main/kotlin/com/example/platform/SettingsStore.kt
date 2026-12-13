package com.example.platform

import com.example.core.NourLog
import com.example.state.NoorSettingsSnapshot
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption

/**
 * JSON settings store with schema version, atomic replace and a `.bak` copy.
 * The snapshot intentionally matches the Android model, so prayer calculation,
 * khatmah, bookmarks, azkar progress and appearance choices survive the port.
 */
class SettingsStore(private val paths: XdgPaths = XdgPaths.default()) {

    companion object {
        const val SCHEMA_VERSION = 1
    }

    private data class Envelope(
        val schemaVersion: Int = SCHEMA_VERSION,
        val settings: NoorSettingsSnapshot = NoorSettingsSnapshot()
    )

    private val gson = GsonBuilder().setPrettyPrinting().serializeNulls().create()

    @Volatile
    private var cached: NoorSettingsSnapshot? = null

    fun load(): NoorSettingsSnapshot {
        cached?.let { return it }
        paths.ensureDirectories()
        val loaded = readFile(paths.settingsFile) ?: readFile(backupFile(paths.settingsFile))
        val result = loaded ?: NoorSettingsSnapshot()
        cached = result
        return result
    }

    fun save(snapshot: NoorSettingsSnapshot) {
        paths.ensureDirectories()
        cached = snapshot
        val envelope = Envelope(SCHEMA_VERSION, snapshot)
        writeAtomic(paths.settingsFile, gson.toJson(envelope))
    }

    /** Import/export helpers used by Settings → Data. */
    fun exportTo(target: Path): Boolean = runCatching {
        val envelope = Envelope(SCHEMA_VERSION, load())
        writeAtomic(target, gson.toJson(envelope))
        true
    }.onFailure { NourLog.warn("SettingsStore.exportTo(${target.fileName})", it) }
        .getOrDefault(false)

    fun importFrom(source: Path): NoorSettingsSnapshot? = runCatching {
        val snapshot = readFile(source) ?: return null
        cached = snapshot
        save(snapshot)
        snapshot
    }.onFailure { NourLog.warn("SettingsStore.importFrom(${source.fileName})", it) }
        .getOrNull()

    private fun readFile(path: Path): NoorSettingsSnapshot? {
        if (!Files.isRegularFile(path)) return null
        return runCatching {
            val text = Files.readString(path)
            val root = JsonParser.parseString(text)
            if (root.isJsonObject && root.asJsonObject.has("settings")) {
                val obj = root.asJsonObject.getAsJsonObject("settings")
                gson.fromJson(obj, NoorSettingsSnapshot::class.java)
            } else {
                gson.fromJson(text, NoorSettingsSnapshot::class.java)
            }
        }.onFailure { NourLog.warn("SettingsStore.readFile(${path.fileName})", it) }
            .getOrNull()
    }

    private fun backupFile(path: Path): Path =
        path.resolveSibling(path.fileName.toString() + ".bak")

    private fun writeAtomic(target: Path, content: String) {
        Files.createDirectories(target.parent)
        val tmp = target.resolveSibling(target.fileName.toString() + ".tmp")
        try {
            Files.newOutputStream(
                tmp,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            ).use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            FileChannel.open(tmp, StandardOpenOption.WRITE).use { it.force(true) }
            paths.chmodPrivate(tmp)
            if (Files.exists(target)) {
                runCatching {
                    Files.copy(target, backupFile(target), StandardCopyOption.REPLACE_EXISTING)
                }
            }
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: Exception) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
            }
            paths.chmodPrivate(target)
        } finally {
            runCatching { Files.deleteIfExists(tmp) }
        }
    }

    fun snapshotAsJson(snapshot: NoorSettingsSnapshot = load()): String {
        val obj: JsonObject = gson.toJsonTree(Envelope(SCHEMA_VERSION, snapshot)).asJsonObject
        return gson.toJson(obj)
    }
}
