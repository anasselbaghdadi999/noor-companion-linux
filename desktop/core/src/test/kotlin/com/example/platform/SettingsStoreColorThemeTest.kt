package com.example.platform

import com.example.state.AppColorTheme
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsStoreColorThemeTest {

    private fun temporaryPaths(): XdgPaths {
        val root = Files.createTempDirectory("nour-settings-test")
        return XdgPaths(
            configHome = root.resolve("config"),
            dataHome = root.resolve("data"),
            cacheHome = root.resolve("cache"),
            stateHome = root.resolve("state"),
            runtimeHome = root.resolve("run")
        )
    }

    @Test
    fun `color theme persists with the rest of the snapshot`() {
        val paths = temporaryPaths()
        val store = SettingsStore(paths)
        assertEquals(AppColorTheme.EMERALD_GOLD, store.load().colorTheme)

        store.save(store.load().copy(colorTheme = AppColorTheme.DEEP_TEAL))

        assertEquals(AppColorTheme.DEEP_TEAL, SettingsStore(paths).load().colorTheme)
    }

    @Test
    fun `older settings files without a color theme default to emerald`() {
        val paths = temporaryPaths()
        paths.ensureDirectories()
        Files.writeString(
            paths.settingsFile,
            """{"schemaVersion":1,"settings":{"themeMode":"DARK","language":"ENGLISH"}}"""
        )

        val loaded = SettingsStore(paths).load()

        assertEquals(AppColorTheme.EMERALD_GOLD, loaded.colorTheme)
    }
}
