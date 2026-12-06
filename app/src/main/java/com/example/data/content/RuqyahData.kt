package com.example.data.content

import androidx.compose.runtime.Immutable
import com.example.localization.AppLanguage

@Immutable
data class RuqyahQuranItem(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
    val arabicText: String,
    val englishTranslation: String,
    val frenchTranslation: String,
    val referenceAr: String,
    val referenceEn: String,
    val referenceFr: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.FRENCH -> titleFr
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> ""
        AppLanguage.ENGLISH -> englishTranslation
        AppLanguage.FRENCH -> frenchTranslation
    }

    fun reference(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> referenceAr
        AppLanguage.ENGLISH -> referenceEn
        AppLanguage.FRENCH -> referenceFr
    }
}

@Immutable
data class RuqyahSunnahItem(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val arabicText: String,
    val englishTranslation: String,
    val frenchTranslation: String,
    val repeatCount: Int,
    val sourceAr: String,
    val sourceEn: String,
    val sourceFr: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.FRENCH -> titleFr
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> ""
        AppLanguage.ENGLISH -> englishTranslation
        AppLanguage.FRENCH -> frenchTranslation
    }

    fun source(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> sourceAr
        AppLanguage.ENGLISH -> sourceEn
        AppLanguage.FRENCH -> sourceFr
    }
}

object RuqyahData {
    val quranicItems: List<RuqyahQuranItem> = listOf(
        RuqyahQuranItem(
            id = 1,
            titleAr = "سورة الفاتحة (أم الكتاب والشفاء)",
            titleEn = "Surah Al-Fatihah (The Opening & Healing)",
            titleFr = "Sourate Al-Fatiha (L'Ouverture & Guérison)",
            surahNumber = 1,
            startAyah = 1,
            endAyah = 7,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            englishTranslation = "In the name of Allah, the Entirely Merciful, the Especially Merciful. All praise is due to Allah, Lord of the worlds. The Entirely Merciful, the Especially Merciful. Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path—the path of those upon whom You have bestowed favor, not of those who have evoked Your anger or of those who are astray.",
            frenchTranslation = "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux. Louange à Allah, Seigneur de l'univers. Le Tout Miséricordieux, le Très Miséricordieux, Maître du Jour de la rétribution. C'est Toi seul que nous adorons et c'est Toi seul dont nous implorons secours. Guide-nous dans le droit chemin, le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.",
            referenceAr = "سورة الفاتحة : 1 – 7 • رواه البخاري ومسلم في فضل الرقية بها",
            referenceEn = "Surah Al-Fatihah 1:1-7 • Bukhari & Muslim",
            referenceFr = "Sourate Al-Fatiha 1:1-7 • Boukhari & Mouslim"
        ),
        RuqyahQuranItem(
            id = 2,
            titleAr = "آية الكرسي (أعظم آية في القرآن)",
            titleEn = "Ayat Al-Kursi (Verse of the Throne)",
            titleFr = "Ayat Al-Koursi (Verset du Trône)",
            surahNumber = 2,
            startAyah = 255,
            endAyah = 255,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            englishTranslation = "Allah—there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            frenchTranslation = "Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission ? Il connaît leur passé et leur futur, et de Sa science ils n'embrassent que ce qu'Il veut. Son Trône déborde les cieux et la terre, dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
            referenceAr = "سورة البقرة : 255 • حصن حصين من الشيطان",
            referenceEn = "Surah Al-Baqarah 2:255 • Sahih al-Bukhari",
            referenceFr = "Sourate Al-Baqara 2:255 • Sahih al-Boukhari"
        ),
        RuqyahQuranItem(
            id = 3,
            titleAr = "خواتيم سورة البقرة",
            titleEn = "Last Two Verses of Al-Baqarah",
            titleFr = "Deux derniers versets d'Al-Baqara",
            surahNumber = 2,
            startAyah = 285,
            endAyah = 286,
            arabicText = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ۝ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            englishTranslation = "The Messenger has believed in what was revealed to him from his Lord, and so have the believers. All of them have believed in Allah and His angels and His books and His messengers, saying: 'We make no distinction between any of His messengers,' and they say: 'We hear and we obey. Grant us Your forgiveness, our Lord, and to You is the final destination.' Allah does not charge a soul except with that within its capacity. It will have the consequence of what good it has gained, and it will bear the consequence of what evil it has earned. 'Our Lord, do not impose blame upon us if we have forgotten or erred. Our Lord, and lay not upon us a burden like that which You laid upon those before us. Our Lord, and burden us not with that which we have no ability to bear. And pardon us; and forgive us; and have mercy upon us. You are our protector, so give us victory over the disbelieving people.'",
            frenchTranslation = "Le Messager a cru en ce qu'on a fait descendre vers lui venant de son Seigneur, et aussi les croyants : tous ont cru en Allah, en Ses anges, à Ses livres et en Ses messagers ; en disant : « Nous ne faisons aucune distinction entre Ses messagers. » Et ils ont dit : « Nous avons entendu et obéi. Seigneur, nous implorons Ton pardon. C'est à Toi que sera le retour. » Allah n'impose à aucune âme une charge supérieure à sa capacité. Ce qu'elle a acquis sera en sa faveur, et ce qu'elle a commis sera à sa charge. « Seigneur, ne nous châtie pas s'il nous arrive d'oublier ou de commettre une erreur. Seigneur ! Ne nous charge pas d'un fardeau lourd comme celui que Tu as imposé à ceux d'avant nous. Seigneur ! Ne nous impose pas ce que nous ne pouvons supporter, efface nos fautes, pardonne-nous et fais-nous miséricorde. Tu es Notre Maître, accorde-nous donc la victoire sur les peuples infidèles. »",
            referenceAr = "سورة البقرة : 285 – 286 • من قرأهما في ليلة كفتاه",
            referenceEn = "Surah Al-Baqarah 2:285-286 • Bukhari & Muslim",
            referenceFr = "Sourate Al-Baqara 2:285-286 • Boukhari & Mouslim"
        ),
        RuqyahQuranItem(
            id = 4,
            titleAr = "آيات إبطال السحر والشر (يونس)",
            titleEn = "Nullifying Harm by Allah's Will (Yunus)",
            titleFr = "Dissipation du mal par la volonté d'Allah",
            surahNumber = 10,
            startAyah = 81,
            endAyah = 82,
            arabicText = "فَلَمَّا أَلْقَوْا قَالَ مُوسَىٰ مَا جِئْتُم بِهِ السِّحْرُ ۖ إِنَّ اللَّهَ سَيُبْطِلُهُ ۖ إِنَّ اللَّهَ لَا يُصْلِحُ عَمَلَ الْمُفْسِدِينَ ۝ وَيُحِقُّ اللَّهُ الْحَقَّ بِكَلِمَاتِهِ وَلَوْ كَرِهَ الْمُجْرِمُونَ",
            englishTranslation = "Moses said: 'What you have brought is sorcery; indeed Allah will expose and nullify it. Indeed Allah does not amend the work of corrupters. And Allah establishes the truth by His words.'",
            frenchTranslation = "Moïse dit : « Ce que vous avez apporté est magie ; Allah l'anéantira certainement, car Allah ne fait pas prospérer l'œuvre des corrupteurs. Et Allah fait triompher la vérité par Ses paroles. »",
            referenceAr = "سورة يونس : 81 – 82",
            referenceEn = "Surah Yunus 10:81-82",
            referenceFr = "Sourate Younous 10:81-82"
        ),
        RuqyahQuranItem(
            id = 5,
            titleAr = "القرآن شفاء ورحمة للمؤمنين",
            titleEn = "The Quran as Healing & Mercy",
            titleFr = "Le Coran, guérison et miséricorde",
            surahNumber = 17,
            startAyah = 82,
            endAyah = 82,
            arabicText = "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ ۙ وَلَا يَزِيدُ الظَّالِمِينَ إِلَّا خَسَارًا",
            englishTranslation = "And We send down of the Quran that which is healing and mercy for the believers.",
            frenchTranslation = "Nous faisons descendre du Coran ce qui est une guérison et une miséricorde pour les croyants.",
            referenceAr = "سورة الإسراء : 82",
            referenceEn = "Surah Al-Isra 17:82",
            referenceFr = "Sourate Al-Isra 17:82"
        ),
        RuqyahQuranItem(
            id = 6,
            titleAr = "الثقة بالله الشافي",
            titleEn = "Reliance Upon Allah the Healer",
            titleFr = "Confiance en Allah le Guérisseur",
            surahNumber = 26,
            startAyah = 80,
            endAyah = 80,
            arabicText = "وَإِذَا مَرِضْتُ فَهُوَ يَشْفِينِ",
            englishTranslation = "And when I am ill, it is He who cures me.",
            frenchTranslation = "Et quand je suis malade, c'est Lui qui me guérit.",
            referenceAr = "سورة الشعراء : 80",
            referenceEn = "Surah Ash-Shu'ara 26:80",
            referenceFr = "Sourate Ach-Chou'ara 26:80"
        ),
        RuqyahQuranItem(
            id = 7,
            titleAr = "المعوذات: سورة الإخلاص",
            titleEn = "Surah Al-Ikhlas (Pure Monotheism)",
            titleFr = "Sourate Al-Ikhlas (Le Monothéisme Pur)",
            surahNumber = 112,
            startAyah = 1,
            endAyah = 4,
            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            englishTranslation = "Say: He is Allah, the One. Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent.",
            frenchTranslation = "Dis : Il est Allah, Unique. Allah, le Seul à être imploré. Il n'a jamais engendré et n'a pas été engendré, et nul n'est égal à Lui.",
            referenceAr = "سورة الإخلاص : 1 – 4 • تقرأ ثلاث مرات",
            referenceEn = "Surah Al-Ikhlas 112:1-4 (Repeat 3x)",
            referenceFr = "Sourate Al-Ikhlas 112:1-4 (Répéter 3x)"
        ),
        RuqyahQuranItem(
            id = 8,
            titleAr = "سورة الفلق",
            titleEn = "Surah Al-Falaq (The Daybreak)",
            titleFr = "Sourate Al-Falaq (L'Aube Naissante)",
            surahNumber = 113,
            startAyah = 1,
            endAyah = 5,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            englishTranslation = "Say: I seek refuge in the Lord of daybreak, from the evil of what He created, from the darkness when it settles, from those who blow on knots, and from the evil of an envier when he envies.",
            frenchTranslation = "Dis : Je cherche protection auprès du Seigneur de l'aube naissante, contre le mal des êtres créés, de l'obscurité, des souffleurs sur les nœuds et de l'envieux lorsqu'il envie.",
            referenceAr = "سورة الفلق : 1 – 5 • تقرأ ثلاث مرات",
            referenceEn = "Surah Al-Falaq 113:1-5 (Repeat 3x)",
            referenceFr = "Sourate Al-Falaq 113:1-5 (Répéter 3x)"
        ),
        RuqyahQuranItem(
            id = 9,
            titleAr = "سورة الناس",
            titleEn = "Surah An-Nas (Mankind)",
            titleFr = "Sourate An-Nas (Les Hommes)",
            surahNumber = 114,
            startAyah = 1,
            endAyah = 6,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            englishTranslation = "Say: I seek refuge in the Lord of mankind, the Sovereign of mankind, the God of mankind, from the evil of the retreating whisperer who whispers in the breasts of mankind, from among the jinn and mankind.",
            frenchTranslation = "Dis : Je cherche protection auprès du Seigneur des hommes, le Souverain des hommes, Dieu des hommes, contre le mal du tentateur furtif qui insuffle dans les poitrines.",
            referenceAr = "سورة الناس : 1 – 6 • تقرأ ثلاث مرات",
            referenceEn = "Surah An-Nas 114:1-6 (Repeat 3x)",
            referenceFr = "Sourate An-Nas 114:1-6 (Répéter 3x)"
        )
    )

    val sunnahDuas: List<RuqyahSunnahItem> = listOf(
        RuqyahSunnahItem(
            id = 101,
            titleAr = "دعاء الشفاء التام (رب الناس)",
            titleEn = "Prophetic Prayer for Complete Cure",
            titleFr = "Invocation prophétique pour la guérison",
            arabicText = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا.",
            englishTranslation = "Remove the harm, O Lord of mankind, and heal, for You are the Healer; there is no cure except Your cure—a cure that leaves behind no illness.",
            frenchTranslation = "Ôte le mal, Seigneur des hommes, et guéris car Tu es le Guérisseur ; il n'y a de guérison que Ta guérison, une guérison qui ne laisse aucune maladie.",
            repeatCount = 3,
            sourceAr = "متفق عليه (البخاري ومسلم)",
            sourceEn = "Bukhari & Muslim",
            sourceFr = "Boukhari & Mouslim"
        ),
        RuqyahSunnahItem(
            id = 102,
            titleAr = "الرقية النبوية لجبريل عليه السلام",
            titleEn = "Ruqyah Supplication Taught by Jibril",
            titleFr = "Rouqya enseignée par Jibril (AS)",
            arabicText = "بِاسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللَّهُ يَشْفِيكَ، بِاسْمِ اللَّهِ أَرْقِيكَ.",
            englishTranslation = "In the name of Allah I perform Ruqyah for you from everything that harms you, from the evil of every soul or envious eye; may Allah heal you, in the name of Allah I perform Ruqyah for you.",
            frenchTranslation = "Au nom d'Allah, je t'exorcise contre toute chose qui te nuit, contre le mal de toute âme ou œil envieux ; qu'Allah te guérisse.",
            repeatCount = 3,
            sourceAr = "رواه مسلم",
            sourceEn = "Sahih Muslim",
            sourceFr = "Sahih Mouslim"
        ),
        RuqyahSunnahItem(
            id = 103,
            titleAr = "الدعاء عند موضع الألم",
            titleEn = "Prayer Over a Painful Spot",
            titleFr = "Invocation sur l'endroit douloureux",
            arabicText = "بِسْمِ اللَّهِ (ثلاثاً)، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ (سبع مرات).",
            englishTranslation = "In the name of Allah (3 times). I seek refuge in Allah and His power from the evil of what I feel and fear (7 times).",
            frenchTranslation = "Au nom d'Allah (3 fois). Je cherche refuge auprès d'Allah et de Sa puissance contre le mal que je ressens et que je redoute (7 fois).",
            repeatCount = 7,
            sourceAr = "رواه مسلم",
            sourceEn = "Sahih Muslim",
            sourceFr = "Sahih Mouslim"
        ),
        RuqyahSunnahItem(
            id = 104,
            titleAr = "التعويذ بالكلمات التامات",
            titleEn = "Seeking Refuge in Allah's Perfect Words",
            titleFr = "Protection par les paroles parfaites d'Allah",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            englishTranslation = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            frenchTranslation = "Je cherche protection auprès des paroles parfaites d'Allah contre le mal de ce qu'Il a créé.",
            repeatCount = 3,
            sourceAr = "رواه مسلم",
            sourceEn = "Sahih Muslim",
            sourceFr = "Sahih Mouslim"
        ),
        RuqyahSunnahItem(
            id = 105,
            titleAr = "تعويذ الأبناء والأهل (أعيذكما)",
            titleEn = "Prophetic Protection for Family & Children",
            titleFr = "Protection prophétique pour la famille",
            arabicText = "أُعِيذُكُمْ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ.",
            englishTranslation = "I seek protection for you in the perfect words of Allah from every devil and harmful creature, and from every envious eye.",
            frenchTranslation = "Je vous place sous la protection des paroles parfaites d'Allah contre tout démon, toute bête nuisible et tout mauvais œil.",
            repeatCount = 3,
            sourceAr = "رواه البخاري",
            sourceEn = "Sahih al-Bukhari",
            sourceFr = "Sahih al-Boukhari"
        ),
        RuqyahSunnahItem(
            id = 106,
            titleAr = "دعاء شفاء المريض عند عيادته",
            titleEn = "Seven-Fold Prayer When Visiting the Sick",
            titleFr = "Invocation septuple pour le malade",
            arabicText = "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ.",
            englishTranslation = "I ask Allah the Almighty, Lord of the Magnificent Throne, to heal you.",
            frenchTranslation = "Je demande à Allah l'Immense, Seigneur du Trône immense, de te guérir.",
            repeatCount = 7,
            sourceAr = "رواه أبو داود والترمذي",
            sourceEn = "Abu Dawud & Tirmidhi",
            sourceFr = "Abou Daoud & Tirmidhi"
        ),
        RuqyahSunnahItem(
            id = 107,
            titleAr = "التحصين العام بكلمات الله التامات",
            titleEn = "Refuge From Wrath & Whispers",
            titleFr = "Refuge contre la colère et les suggestions",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ غَضَبِهِ وَعِقَابِهِ، وَشَرِّ عِبَادِهِ، وَمِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَنْ يَحْضُرُونِ.",
            englishTranslation = "I seek refuge in Allah's perfect words from His anger and punishment, from the evil of His servants, and from the whisperings of devils and their presence.",
            frenchTranslation = "Je cherche refuge dans les paroles parfaites d'Allah contre Sa colère, le mal de Ses créatures et les suggestions des démons.",
            repeatCount = 3,
            sourceAr = "رواه أبو داود والترمذي",
            sourceEn = "Abu Dawud & Tirmidhi",
            sourceFr = "Abou Daoud & Tirmidhi"
        )
    )
}
