package com.example.state

import android.net.Uri
import com.example.data.quran.QuranBookmark

/**
 * Pure encoding/decoding helpers for structured preferences persisted in DataStore.
 */
object PreferencesCodecs {

    fun sanitizeLatitude(value: Double): Double {
        return if (value.isFinite() && value in -90.0..90.0) value else NoorSettingsDefaults.DEFAULT_LAT
    }

    fun sanitizeLongitude(value: Double): Double {
        return if (value.isFinite() && value in -180.0..180.0) value else NoorSettingsDefaults.DEFAULT_LON
    }

    fun parseIntSet(raw: String?): Set<Int> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun encodeIntSet(ids: Set<Int>): String {
        return ids.sorted().joinToString(",")
    }

    fun parseEnabledPrayerIds(raw: String?): Set<Int> {
        if (raw == null) return NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS
        if (raw.isBlank()) return emptySet()
        return raw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS }
            .toSet()
    }

    fun parseAzkarProgress(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val out = mutableMapOf<Int, Int>()
        raw.split(";").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val id = parts[0].toIntOrNull()
                val count = parts[1].toIntOrNull()
                if (id != null && count != null && count > 0) {
                    out[id] = count
                }
            }
        }
        return out
    }

    fun encodeAzkarProgress(progress: Map<Int, Int>): String {
        return buildString {
            var first = true
            for ((id, count) in progress) {
                if (count > 0) {
                    if (!first) append(';')
                    append(id).append(':').append(count)
                    first = false
                }
            }
        }
    }

    fun encodeBookmarks(bookmarks: List<QuranBookmark>): String {
        return bookmarks.joinToString("|") { bm ->
            "${bm.surahNumber},${bm.ayahNumber},${bm.timestampMillis},${Uri.encode(bm.label)}"
        }
    }

    fun parseBookmarksList(
        raw: String?,
        fallbackPrimary: QuranBookmark?
    ): List<QuranBookmark> {
        if (!raw.isNullOrBlank()) {
            val parsed = raw.split("|").mapNotNull { entry ->
                val parts = entry.split(",", limit = 4)
                val s = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
                val a = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
                val ts = parts.getOrNull(2)?.toLongOrNull() ?: System.currentTimeMillis()
                val label = parts.getOrNull(3)?.let { Uri.decode(it) }.orEmpty()
                if (s in 1..114 && a >= 1) {
                    QuranBookmark(
                        surahNumber = s,
                        ayahNumber = a,
                        timestampMillis = ts,
                        id = "$s:$a",
                        label = label
                    )
                } else {
                    null
                }
            }
            if (parsed.isNotEmpty()) return parsed.sortedByDescending { it.timestampMillis }
        }
        return listOfNotNull(fallbackPrimary)
    }

    fun encodeManualOffsets(offsets: Map<Int, Int>): String {
        return offsets.entries
            .filter { it.key in NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS && it.value != 0 }
            .sortedBy { it.key }
            .joinToString(";") { "${it.key}:${it.value.coerceIn(-30, 30)}" }
    }

    fun parseManualOffsets(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            val id = parts.getOrNull(0)?.toIntOrNull()
            val offset = parts.getOrNull(1)?.toIntOrNull()
            if (id != null && offset != null && id in NoorSettingsDefaults.DEFAULT_OBLIGATORY_PRAYER_IDS) {
                id to offset.coerceIn(-30, 30)
            } else {
                null
            }
        }.toMap()
    }
}
