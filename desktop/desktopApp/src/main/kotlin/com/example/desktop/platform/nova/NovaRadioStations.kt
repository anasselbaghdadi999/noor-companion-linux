package com.example.desktop.platform.nova

import com.example.data.quran.QuranReciter

/**
 * A small, curated set of the Quran Radio catalogue that ships with Nova Island.
 * Streams are the same public mp3quran/qurango endpoints, but the desktop player
 * uses JavaFX/ffplay instead of Electron's <audio> element.
 */
data class NovaStation(
    val id: String,
    val name: String,
    val group: String,
    val url: String,
    val live: Boolean = true,
    val searchTerms: String = ""
)

object NovaRadioStations {
    private val popularSurahs: List<Triple<Int, String, String>> = listOf(
        Triple(1, "الفاتحة", "al fatihah"),
        Triple(2, "البقرة", "al baqarah"),
        Triple(18, "الكهف", "al kahf"),
        Triple(19, "مريم", "maryam"),
        Triple(20, "طه", "taha"),
        Triple(36, "يس", "yasin"),
        Triple(55, "الرحمن", "ar rahman"),
        Triple(56, "الواقعة", "al waqiah"),
        Triple(67, "الملك", "al mulk"),
        Triple(78, "النبأ", "an naba"),
        Triple(93, "الضحى", "ad duha"),
        Triple(112, "الإخلاص", "al ikhlas")
    )

    val all: List<NovaStation> = buildList {
        add(NovaStation("cairo", "إذاعة القرآن الكريم من القاهرة", "الإذاعات", "https://stream.radiojar.com/8s5u5tpdtwzuv", searchTerms = "cairo egypt radio"))
        add(NovaStation("saudi", "إذاعة القرآن الكريم من السعودية", "الإذاعات", "https://stream.radiojar.com/0tpy1h0kxtzuv", searchTerms = "saudi radio"))

        add(NovaStation("maher", "ماهر المعيقلي", "القرّاء", "https://backup.qurango.net/radio/maher", searchTerms = "maher muaiqly"))
        add(NovaStation("abdulbasit", "عبدالباسط عبدالصمد", "القرّاء", "https://backup.qurango.net/radio/abdulbasit_abdulsamad", searchTerms = "abdul basit"))
        add(NovaStation("minshawi", "محمد صديق المنشاوي", "القرّاء", "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi", searchTerms = "minshawi"))
        add(NovaStation("husary", "محمود خليل الحصري", "القرّاء", "https://backup.qurango.net/radio/mahmoud_khalil_alhussary", searchTerms = "husary"))
        add(NovaStation("shuraim", "سعود الشريم", "القرّاء", "https://backup.qurango.net/radio/saud_alshuraim", searchTerms = "shuraim"))
        add(NovaStation("sudais", "عبدالرحمن السديس", "القرّاء", "https://backup.qurango.net/radio/abdulrahman_alsudaes", searchTerms = "sudais"))
        add(NovaStation("ghamdi", "سعد الغامدي", "القرّاء", "https://backup.qurango.net/radio/saad_alghamdi", searchTerms = "ghamdi"))
        add(NovaStation("shatri", "أبو بكر الشاطري", "القرّاء", "https://backup.qurango.net/radio/shaik_abu_bakr_al_shatri", searchTerms = "shatri"))
        add(NovaStation("yasser", "ياسر الدوسري", "القرّاء", "https://backup.qurango.net/radio/yasser_aldosari", searchTerms = "yasser dosari"))
        add(NovaStation("ajmy", "أحمد العجمي", "القرّاء", "https://backup.qurango.net/radio/ahmad_alajmy", searchTerms = "ajmy"))

        add(NovaStation("athkar-sabah", "أذكار الصباح", "الأذكار والرقية", "https://backup.qurango.net/radio/athkar_sabah", searchTerms = "morning athkar"))
        add(NovaStation("athkar-masa", "أذكار المساء", "الأذكار والرقية", "https://backup.qurango.net/radio/athkar_masa", searchTerms = "evening athkar"))
        add(NovaStation("roqiah", "الرقية الشرعية", "الأذكار والرقية", "https://backup.qurango.net/radio/roqiah", searchTerms = "ruqyah"))
        add(NovaStation("sakeenah", "آيات السكينة", "الأذكار والرقية", "https://backup.qurango.net/radio/sakeenah", searchTerms = "sakinah calm"))

        add(NovaStation("tafseer", "تفسير القرآن الكريم", "التفسير والحديث", "https://backup.qurango.net/radio/tafseer", searchTerms = "tafsir"))
        add(NovaStation("mukhtasar", "المختصر في التفسير", "التفسير والحديث", "https://backup.qurango.net/radio/mukhtasartafsir", searchTerms = "mukhtasar tafsir"))
        add(NovaStation("riyad", "رياض الصالحين", "التفسير والحديث", "https://backup.qurango.net/radio/riyad", searchTerms = "riyad salihin"))
        add(NovaStation("bukhari", "صحيح البخاري", "التفسير والحديث", "https://backup.qurango.net/radio/saheh-bokharee", searchTerms = "bukhari"))
        add(NovaStation("muslim", "صحيح مسلم", "التفسير والحديث", "https://backup.qurango.net/radio/saheh-muslim", searchTerms = "muslim"))

        add(NovaStation("mix", "تلاوات متنوعة", "تلاوات", "https://backup.qurango.net/radio/mix", searchTerms = "mix tilawat"))
        add(NovaStation("salma", "تلاوات خاشعة", "تلاوات", "https://backup.qurango.net/radio/salma", searchTerms = "khashia calm"))
        add(NovaStation("tarateel", "تراتيل قصيرة", "تلاوات", "https://backup.qurango.net/radio/tarateel", searchTerms = "tarateel"))

        add(NovaStation("quran-en", "ترجمة معاني القرآن — الإنجليزية", "ترجمات المعاني", "https://backup.qurango.net/radio/translation_quran_english_basit", searchTerms = "english translation"))
        add(NovaStation("quran-fr", "ترجمة معاني القرآن — الفرنسية", "ترجمات المعاني", "https://backup.qurango.net/radio/translation_quran_french", searchTerms = "french traduction"))

        popularSurahs.forEach { (number, name, english) ->
            add(
                NovaStation(
                    id = "surah:$number",
                    name = "سورة $name",
                    group = "سور مختارة",
                    url = QuranReciter.ALAFASY.surahUrl(number),
                    live = false,
                    searchTerms = "surah $english $number"
                )
            )
        }
    }

    val groups: List<String> = all.map { it.group }.distinct()

    fun byId(id: String?): NovaStation = all.firstOrNull { it.id == id } ?: all.first()

}
