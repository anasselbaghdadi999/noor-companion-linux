package com.example.data.quran

import com.example.localization.StringKey

enum class QuranReciter(
    val id: String,
    val surahBaseUrl: String,
    val ayahBaseUrl: String?,
    val nameKey: StringKey
) {
    ALAFASY(
        id = "alafasy",
        surahBaseUrl = "https://server8.mp3quran.net/afs",
        ayahBaseUrl = "https://everyayah.com/data/Alafasy_128kbps",
        nameKey = StringKey.RECITER_ALAFASY
    ),
    MUAIQLY(
        id = "muaiqly",
        surahBaseUrl = "https://server12.mp3quran.net/maher",
        ayahBaseUrl = "https://everyayah.com/data/MaherAlMuaiqly128kbps",
        nameKey = StringKey.RECITER_MUAIQLY
    ),
    DOSARI(
        id = "dosari",
        surahBaseUrl = "https://server11.mp3quran.net/yasser",
        ayahBaseUrl = "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps",
        nameKey = StringKey.RECITER_DOSARI
    ),
    HUSARY(
        id = "husary",
        surahBaseUrl = "https://server13.mp3quran.net/husr",
        ayahBaseUrl = "https://everyayah.com/data/Husary_128kbps",
        nameKey = StringKey.RECITER_HUSARY
    ),
    ABDUL_BASIT(
        id = "abdul_basit",
        surahBaseUrl = "https://server7.mp3quran.net/basit",
        ayahBaseUrl = "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps",
        nameKey = StringKey.RECITER_ABDUL_BASIT
    ),
    ISLAM_SOBHI(
        id = "islam_sobhi",
        surahBaseUrl = "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem",
        ayahBaseUrl = null,
        nameKey = StringKey.RECITER_ISLAM_SOBHI
    ),
    LUHAIDAN(
        id = "luhaidan",
        surahBaseUrl = "https://server8.mp3quran.net/lhdan",
        ayahBaseUrl = null,
        nameKey = StringKey.RECITER_LUHAIDAN
    );

    val supportsPerAyah: Boolean
        get() = ayahBaseUrl != null

    fun surahUrl(surahNumber: Int): String =
        "%s/%03d.mp3".format(surahBaseUrl, surahNumber.coerceIn(1, 114))

    fun ayahUrl(surahNumber: Int, ayahNumber: Int): String? {
        val base = ayahBaseUrl ?: return null
        return "%s/%03d%03d.mp3".format(base, surahNumber, ayahNumber)
    }

    companion object {
        val perAyahReciters: List<QuranReciter>
            get() = entries.filter { it.supportsPerAyah }

        fun fromId(id: String?): QuranReciter =
            entries.firstOrNull { it.id == id } ?: ISLAM_SOBHI
    }
}
