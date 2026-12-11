package com.example.platform

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermission
import java.nio.file.attribute.PosixFilePermissions

/**
 * XDG Base Directory layout for Nour Companion.
 *
 * Nothing is written inside /opt or /usr. Removing the .deb never deletes user data.
 */
class XdgPaths(
    val configHome: Path = envPath("XDG_CONFIG_HOME", "~/.config"),
    val dataHome: Path = envPath("XDG_DATA_HOME", "~/.local/share"),
    val cacheHome: Path = envPath("XDG_CACHE_HOME", "~/.cache"),
    val stateHome: Path = envPath("XDG_STATE_HOME", "~/.local/state"),
    val runtimeHome: Path = runtimeDir()
) {
    val configDir: Path = configHome.resolve("nour-companion")
    val dataDir: Path = dataHome.resolve("nour-companion")
    val cacheDir: Path = cacheHome.resolve("nour-companion")
    val stateDir: Path = stateHome.resolve("nour-companion")
    val logsDir: Path = stateDir.resolve("logs")
    val audioDir: Path = dataDir.resolve("audio")
    val tafsirCacheDir: Path = cacheDir.resolve("tafsir")
    val httpCacheDir: Path = cacheDir.resolve("http")
    val quranIndexDir: Path = cacheDir.resolve("quran-index")
    val runDir: Path = runtimeHome.resolve("nour-companion")

    /** XDG user directories (user-dirs.dirs), used by the Nova downloads/system tabs. */
    val downloadsDir: Path = userDir("XDG_DOWNLOAD_DIR", "Downloads")
    val picturesDir: Path = userDir("XDG_PICTURES_DIR", "Pictures")

    val settingsFile: Path = configDir.resolve("settings.json")
    val userDataFile: Path = dataDir.resolve("user-data.json")
    val lockFile: Path = runDir.resolve("nour-companion.lock")
    val fireHistoryFile: Path = stateDir.resolve("fired-prayers.json")
    val logFile: Path = logsDir.resolve("nour-companion.log")
    val daemonPidFile: Path = runDir.resolve("daemon.pid")

    fun ensureDirectories() {
        listOf(configDir, dataDir, cacheDir, stateDir, logsDir, audioDir, tafsirCacheDir, httpCacheDir, quranIndexDir, runDir).forEach { dir ->
            try {
                Files.createDirectories(dir)
                // Private directories: prayers, bookmarks and location are personal data.
                runCatching {
                    Files.setPosixFilePermissions(
                        dir,
                        PosixFilePermissions.fromString("rwx------")
                    )
                }
            } catch (_: Exception) {
                // Keep the app usable even on a filesystem without POSIX permissions.
            }
        }
        cleanupStaleRuntime()
    }

    private fun cleanupStaleRuntime() {
        runCatching {
            if (Files.exists(daemonPidFile)) {
                val pid = Files.readString(daemonPidFile).trim().toLongOrNull()
                val alive = pid != null && ProcessHandle.of(pid).map { it.isAlive }.orElse(false)
                if (!alive) Files.deleteIfExists(daemonPidFile)
            }
        }
    }

    /**
     * Reads a path from ~/.config/user-dirs.dirs. The XDG helper is not always installed,
     * so the file is parsed directly and the conventional folder is used as a fallback.
     */
    private fun userDir(key: String, fallbackName: String): Path {
        val home = System.getProperty("user.home")
        val fallback = Path.of(home, fallbackName).toAbsolutePath().normalize()
        return runCatching {
            val file = configHome.resolve("user-dirs.dirs").toFile()
            if (!file.isFile) return fallback
            val pattern = Regex("""^\s*${Regex.escape(key)}="([^"]*)"""", RegexOption.MULTILINE)
            val raw = pattern.find(file.readText())?.groupValues?.get(1) ?: return fallback
            val expanded = raw
                .replace("\$HOME", home)
                .replace("\${HOME}", home)
            if (expanded.isBlank()) fallback else Path.of(expanded).toAbsolutePath().normalize()
        }.getOrDefault(fallback)
    }

    fun sharedResource(vararg parts: String): File {
        val system = File("/usr/share/nour-companion").resolve(parts.joinToString("/"))
        if (system.exists()) return system
        // Development fallback: repository desktop resources.
        return File("desktop/desktopApp/src/main/resources").resolve(parts.joinToString("/"))
    }

    fun chmodPrivate(path: Path) {
        runCatching {
            Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-------"))
        }
    }

    companion object {
        fun default(): XdgPaths = XdgPaths()

        private fun envPath(name: String, fallback: String): Path {
            val raw = System.getenv(name)?.takeIf { it.isNotBlank() } ?: fallback
            return Path.of(expandTilde(raw)).toAbsolutePath().normalize()
        }

        private fun runtimeDir(): Path {
            val raw = System.getenv("XDG_RUNTIME_DIR")?.takeIf { it.isNotBlank() }
            if (raw != null) {
                val p = Path.of(raw)
                if (Files.isDirectory(p)) return p
            }
            return Path.of(System.getProperty("java.io.tmpdir"), "nour-companion-${System.getProperty("user.name")}")
        }

        private fun expandTilde(raw: String): String {
            if (raw == "~") return System.getProperty("user.home")
            if (raw.startsWith("~/")) return System.getProperty("user.home") + raw.substring(1)
            return raw
        }
    }
}
