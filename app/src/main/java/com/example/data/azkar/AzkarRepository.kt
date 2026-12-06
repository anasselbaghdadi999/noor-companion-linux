package com.example.data.azkar

object AzkarRepository {

    val allCategories: List<AzkarCategory> = listOf(
        AzkarCategory.MORNING,
        AzkarCategory.EVENING,
        AzkarCategory.TRAVEL,
        AzkarCategory.AFTER_PRAYER,
        AzkarCategory.SLEEP,
        AzkarCategory.WAKING_UP,
        AzkarCategory.HOME_ENTERING,
        AzkarCategory.MOSQUE,
        AzkarCategory.FOOD_DRINK,
        AzkarCategory.ANXIETY_RELIEF,
        AzkarCategory.WUDU,
        AzkarCategory.RAIN_WIND,
        AzkarCategory.PROTECTION_RUQYAH,
        AzkarCategory.PRAISE_GRATITUDE,
        AzkarCategory.MAJLIS,
        AzkarCategory.QURANIC_DUAS
    )

    val morningAzkar = listOf(
        ZikrItem(
            id = 101,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            englishTranslation = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            frenchTranslation = "Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission ? Il connaît leur passé et leur futur. Et, de Sa science, ils n'embrassent que ce qu'Il veut. Son Trône déborde les cieux et la terre dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
            virtue = "من قالها حين يصبح أُجير من الجن حتى يمسي",
            targetCount = 1,
            reference = "سورة البقرة: 255 (آية الكرسي)"
        ),
        ZikrItem(
            id = 108,
            category = AzkarCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿ قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴾",
            englishTranslation = "Say: He is Allah, Who is One. Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent.",
            frenchTranslation = "Dis : Il est Allah, Unique. Allah, Le Seul à être imploré pour ce que nous désirons. Il n'a jamais engendré, n'a pas été engendré non plus. Et nul n'est égal à Lui.",
            virtue = "من قرأ الإخلاص والمعوذتين ثلاثاً حين يصبح وحين يمسي كفته من كل شيء",
            targetCount = 3,
            reference = "سورة الإخلاص • سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 109,
            category = AzkarCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴾",
            englishTranslation = "Say: I seek refuge in the Lord of daybreak, from the evil of that which He created, and from the evil of darkness when it settles, and from the evil of the blowers in knots, and from the evil of an envier when he envies.",
            frenchTranslation = "Dis : Je cherche protection auprès du Seigneur de l'aube naissante, contre le mal des êtres qu'Il a créés, contre le mal de l'obscurité quand elle s'approfondit, contre le mal de celles qui soufflent sur les nœuds, et contre le mal de l'envieux quand il envie.",
            virtue = "تحصين عظيم من الشرور والحسد والسحر كل صباح",
            targetCount = 3,
            reference = "سورة الفلق • سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 110,
            category = AzkarCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿ قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ ﴾",
            englishTranslation = "Say: I seek refuge in the Lord of mankind, the Sovereign of mankind, the God of mankind, from the evil of the retreating whisperer who whispers into the breasts of mankind, from among the jinn and mankind.",
            frenchTranslation = "Dis : Je cherche protection auprès du Seigneur des hommes, Le Souverain des hommes, Dieu des hommes, contre le mal du mauvais conseiller furtif qui souffle le mal dans les poitrines des hommes, qu'il soit djinn ou être humain.",
            virtue = "وقاية من وساوس الشيطان ومكائد الإنس والجن",
            targetCount = 3,
            reference = "سورة الناس • سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 102,
            category = AzkarCategory.MORNING,
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَـهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ. رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَـذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَـذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ.",
            englishTranslation = "We have entered a new day and the whole universe belongs to Allah. Praise be to Allah. There is no god but Allah alone, Who has no partner. O Lord, I ask You for the good of this day and the good of what follows it.",
            frenchTranslation = "Nous voici au matin et le royaume appartient à Allah. Louange à Allah. Nulle divinité sauf Allah, Seul et sans associé. Seigneur, je Te demande le bien de ce jour et le bien qui vient après.",
            virtue = "من أذكار الصباح الجامعة لحفظ العبد وسؤاله الخير",
            targetCount = 1,
            reference = "صحيح مسلم: 2723"
        ),
        ZikrItem(
            id = 103,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ.",
            englishTranslation = "O Allah, You are my Lord, there is no god but You. You created me and I am Your servant, and I abide by Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your blessing upon me, and I acknowledge my sin, so forgive me, for none forgives sins but You.",
            frenchTranslation = "Ô Allah ! Tu es mon Seigneur, il n'y a de divinité que Toi. Tu m'as créé et je suis Ton serviteur. Je Te demande pardon pour le mal que j'ai commis. Je reconnais Tes bienfaits et mes péchés, pardonne-moi donc car nul ne pardonne les péchés sinon Toi.",
            virtue = "سيد الاستغفار: من قالها موقناً بها حين يصبح فمات من يومه دخل الجنة",
            targetCount = 1,
            reference = "صحيح البخاري: 6306"
        ),
        ZikrItem(
            id = 104,
            category = AzkarCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            englishTranslation = "In the name of Allah, with Whose name nothing can cause harm in the earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
            frenchTranslation = "Au nom d'Allah, tel qu'en compagnie de Son Nom rien sur terre ni au ciel ne peut nuire, et Il est l'Audient, l'Omniscient.",
            virtue = "لم يضره شيء حتى يمسي",
            targetCount = 3,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 105,
            category = AzkarCategory.MORNING,
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلاَمِ دِينًا، وَبِمُحَمَّدٍ صلى الله عليه وسلم نَبِيًّا.",
            englishTranslation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad (peace and blessings be upon him) as my Prophet.",
            frenchTranslation = "J'agrée Allah comme Seigneur, l'Islam comme religion et Muhammad (paix et bénédictions sur lui) comme Prophète.",
            virtue = "كان حقاً على الله أن يرضيه يوم القيامة",
            targetCount = 3,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 106,
            category = AzkarCategory.MORNING,
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلاَ تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ.",
            englishTranslation = "O Ever-Living, O Sustainer, in Your mercy I seek relief. Correct all my affairs for me and do not leave me to myself even for the blink of an eye.",
            frenchTranslation = "Ô Vivant, Ô Subsistant par Toi-même, par Ta miséricorde j'implore Ton secours. Améliore toutes mes affaires et ne me laisse pas à moi-même ne serait-ce que le temps d'un clin d'œil.",
            virtue = "دعاء النجاة والتوفيق وصلاح الأحوال",
            targetCount = 1,
            reference = "المستدرك على الصحيحين للحاكم"
        ),
        ZikrItem(
            id = 107,
            category = AzkarCategory.MORNING,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            englishTranslation = "Glory be to Allah and His is the praise, Glory be to Allah the Tremendous.",
            frenchTranslation = "Gloire et louange à Allah, Gloire à Allah l'Immense.",
            virtue = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان حبيبتان إلى الرحمن",
            targetCount = 33,
            reference = "صحيح البخاري ومسلم"
        )
    )

    val eveningAzkar = listOf(
        ZikrItem(
            id = 201,
            category = AzkarCategory.EVENING,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            englishTranslation = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            frenchTranslation = "Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission ? Il connaît leur passé et leur futur. Et, de Sa science, ils n'embrassent que ce qu'Il veut. Son Trône déborde les cieux et la terre dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
            virtue = "من قالها حين يمسي أُجير من الجن حتى يصبح",
            targetCount = 1,
            reference = "سورة البقرة: 255 (آية الكرسي)"
        ),
        ZikrItem(
            id = 208,
            category = AzkarCategory.EVENING,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿ قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴾",
            englishTranslation = "Say: He is Allah, Who is One. Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent.",
            frenchTranslation = "Dis : Il est Allah, Unique. Allah, Le Seul à être imploré. Il n'a jamais engendré, n'a pas été engendré non plus. Et nul n'est égal à Lui.",
            virtue = "من قرأها مع المعوذتين ثلاثاً حين يمسي كفته من كل شيء",
            targetCount = 3,
            reference = "سورة الإخلاص • سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 209,
            category = AzkarCategory.EVENING,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴾",
            englishTranslation = "Say: I seek refuge in the Lord of daybreak, from the evil of that which He created, and from the evil of darkness when it settles, and from the evil of the blowers in knots, and from the evil of an envier when he envies.",
            frenchTranslation = "Dis : Je cherche protection auprès du Seigneur de l'aube naissante, contre le mal des êtres qu'Il a créés, contre le mal de l'obscurité quand elle s'approfondit, contre le mal de celles qui soufflent sur les nœuds, et contre le mal de l'envieux quand il envie.",
            virtue = "حفظ من شرور الليل وظلمته",
            targetCount = 3,
            reference = "سورة الفلق • سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 210,
            category = AzkarCategory.EVENING,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿ قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ ﴾",
            englishTranslation = "Say: I seek refuge in the Lord of mankind, the Sovereign of mankind, the God of mankind, from the evil of the retreating whisperer who whispers into the breasts of mankind, from among the jinn and mankind.",
            frenchTranslation = "Dis : Je cherche protection auprès du Seigneur des hommes, Le Souverain des hommes, Dieu des hommes, contre le mal du mauvais conseiller furtif qui souffle le mal dans les poitrines des hommes, qu'il soit djinn ou être humain.",
            virtue = "وقاية من وساوس الشيطان والشرور في المساء",
            targetCount = 3,
            reference = "سورة الناس • سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 202,
            category = AzkarCategory.EVENING,
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَـهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ. رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَـذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَـذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ.",
            englishTranslation = "We have reached the evening and the whole universe belongs to Allah. Praise be to Allah. O Lord, I ask You for the good of this night and the good of what follows it.",
            frenchTranslation = "Nous voici au soir et le royaume appartient à Allah. Louange à Allah. Seigneur, je Te demande le bien de cette nuit et le bien qui vient après.",
            virtue = "حفظ العبد في ليلته ونيل الأجر العظيم",
            targetCount = 1,
            reference = "صحيح مسلم: 2723"
        ),
        ZikrItem(
            id = 203,
            category = AzkarCategory.EVENING,
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ.",
            englishTranslation = "O Allah, You are my Lord, there is no god but You. You created me and I am Your servant, and I abide by Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your blessing upon me, and I acknowledge my sin, so forgive me, for none forgives sins but You.",
            frenchTranslation = "Ô Allah ! Tu es mon Seigneur, il n'y a de divinité que Toi. Tu m'as créé et je suis Ton serviteur. Je Te demande pardon pour le mal que j'ai commis. Je reconnais Tes bienfaits et mes péchés, pardonne-moi donc car nul ne pardonne les péchés sinon Toi.",
            virtue = "سيد الاستغفار: من قالها موقناً بها حين يمسي فمات من ليلته دخل الجنة",
            targetCount = 1,
            reference = "صحيح البخاري: 6306"
        ),
        ZikrItem(
            id = 204,
            category = AzkarCategory.EVENING,
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            englishTranslation = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            frenchTranslation = "Je cherche protection auprès des paroles parfaites d'Allah contre le mal de ce qu'Il a créé.",
            virtue = "لم تضره حُمة (لدغة أو سم) في تلك الليلة",
            targetCount = 3,
            reference = "صحيح مسلم: 2709"
        ),
        ZikrItem(
            id = 205,
            category = AzkarCategory.EVENING,
            arabicText = "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            englishTranslation = "In the name of Allah, with Whose name nothing can cause harm in the earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
            frenchTranslation = "Au nom d'Allah, tel qu'en compagnie de Son Nom rien sur terre ni au ciel ne peut nuire, et Il est l'Audient, l'Omniscient.",
            virtue = "لم يضره شيء حتى يصبح",
            targetCount = 3,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 206,
            category = AzkarCategory.EVENING,
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلاَمِ دِينًا، وَبِمُحَمَّدٍ صلى الله عليه وسلم نَبِيًّا.",
            englishTranslation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad (peace and blessings be upon him) as my Prophet.",
            frenchTranslation = "J'agrée Allah comme Seigneur, l'Islam comme religion et Muhammad (paix et bénédictions sur lui) comme Prophète.",
            virtue = "كان حقاً على الله أن يرضيه يوم القيامة",
            targetCount = 3,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 207,
            category = AzkarCategory.EVENING,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            englishTranslation = "Glory be to Allah and His is the praise.",
            frenchTranslation = "Gloire et louange à Allah.",
            virtue = "حطت خطاياه وإن كانت مثل زبد البحر",
            targetCount = 33,
            reference = "صحيح البخاري ومسلم"
        )
    )

    val travelAzkar = listOf(
        ZikrItem(
            id = 301,
            category = AzkarCategory.TRAVEL,
            arabicText = "اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ. اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ، وَكَآبَةِ الْمَنْظَرِ، وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالأَهْلِ.",
            englishTranslation = "Allah is the Greatest (3x). Glory to Him who has subjected this to us, and we could not have subdued it by ourselves. O Allah, we ask You on this journey for righteousness, piety, and deeds pleasing to You. O Allah, ease our journey and shorten its distance for us.",
            frenchTranslation = "Allah est le Plus Grand (3x). Gloire à Celui qui a mis ceci à notre service alors que nous n'étions pas capables de le dominer. Ô Allah, nous Te demandons la piété durant ce voyage, facilite-le nous et raccourcis-en la distance.",
            virtue = "دعاء السفر المأثور لحفظ المسافر وتيسير طريقه وأهله",
            targetCount = 1,
            reference = "صحيح مسلم: 1342"
        ),
        ZikrItem(
            id = 302,
            category = AzkarCategory.TRAVEL,
            arabicText = "بِسْمِ اللَّهِ، الْحَمْدُ لِلَّهِ، سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ.",
            englishTranslation = "In the name of Allah, all praise is due to Allah. Glory be to Him Who has subjected this to us while we could never have had it by our efforts, and surely to our Lord we shall return.",
            frenchTranslation = "Au nom d'Allah, louange à Allah. Gloire à Celui qui nous a assujetti cela alors que nous n'étions pas capables de le dominer.",
            virtue = "الذكر المسنون عند الركوب في السيارة أو القطار أو الطائرة",
            targetCount = 1,
            reference = "سورة الزخرف: 13-14 • سنن الترمذي"
        ),
        ZikrItem(
            id = 303,
            category = AzkarCategory.TRAVEL,
            arabicText = "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ.",
            englishTranslation = "Returning, repenting, worshipping, and praising our Lord.",
            frenchTranslation = "Nous voici de retour, repentants, adorateurs et louangeurs envers notre Seigneur.",
            virtue = "يُقال عند الرجوع من السفر والدخول إلى البلد",
            targetCount = 1,
            reference = "صحيح البخاري ومسلم"
        )
    )

    val afterPrayerAzkar = listOf(
        ZikrItem(
            id = 401,
            category = AzkarCategory.AFTER_PRAYER,
            arabicText = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً) اللَّهُمَّ أَنْتَ السَّلاَمُ، وَمِنْكَ السَّلاَمُ، تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَالإِكْرَامِ.",
            englishTranslation = "I seek Allah's forgiveness (3x). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of majesty and honor.",
            frenchTranslation = "Je demande pardon à Allah (3x). Ô Allah, Tu es la Paix et la paix vient de Toi. Béni sois-Tu, ô Détenteur de la majesté et de la munificence.",
            virtue = "أول ما يُقال بعد التسليم من الصلاة المكتوبة",
            targetCount = 1,
            reference = "صحيح مسلم: 591"
        ),
        ZikrItem(
            id = 402,
            category = AzkarCategory.AFTER_PRAYER,
            arabicText = "سُبْحَانَ اللَّهِ.",
            englishTranslation = "Glory be to Allah.",
            frenchTranslation = "Gloire à Allah.",
            virtue = "من سبح دبر كل صلاة ثلاثاً وثلاثين وحمد وكبر غُفرت خطاياه",
            targetCount = 33,
            reference = "صحيح مسلم: 597"
        ),
        ZikrItem(
            id = 403,
            category = AzkarCategory.AFTER_PRAYER,
            arabicText = "الْحَمْدُ لِلَّهِ.",
            englishTranslation = "All praise is due to Allah.",
            frenchTranslation = "Louange à Allah.",
            virtue = "تُقال 33 مرة دبر كل صلاة مفروضة",
            targetCount = 33,
            reference = "صحيح مسلم: 597"
        ),
        ZikrItem(
            id = 404,
            category = AzkarCategory.AFTER_PRAYER,
            arabicText = "اللَّهُ أَكْبَرُ.",
            englishTranslation = "Allah is the Greatest.",
            frenchTranslation = "Allah est le Plus Grand.",
            virtue = "تُقال 33 مرة وتُختم بلا إله إلا الله وحده لا شريك له تمام المائة",
            targetCount = 33,
            reference = "صحيح مسلم: 597"
        ),
        ZikrItem(
            id = 405,
            category = AzkarCategory.AFTER_PRAYER,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            englishTranslation = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            frenchTranslation = "Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission ? Il connaît leur passé et leur futur. Et, de Sa science, ils n'embrassent que ce qu'Il veut. Son Trône déborde les cieux et la terre dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
            virtue = "من قرأ آية الكرسي دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت",
            targetCount = 1,
            reference = "سنن النسائي الكبرى (صححه الألباني)"
        )
    )

    val sleepAzkar = listOf(
        ZikrItem(
            id = 501,
            category = AzkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            englishTranslation = "In Your name, O Allah, I die and I live.",
            frenchTranslation = "C'est en Ton nom, ô Allah, que je meurs et que je vis.",
            virtue = "كان النبي ﷺ إذا أخذ مضجعه قال هذا الذكر المبارك",
            targetCount = 1,
            reference = "صحيح البخاري: 6324"
        ),
        ZikrItem(
            id = 502,
            category = AzkarCategory.SLEEP,
            arabicText = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            englishTranslation = "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            frenchTranslation = "Ô Allah, préserve-moi de Ton châtiment le Jour où Tu ressusciteras Tes serviteurs.",
            virtue = "كان ﷺ يضع يده اليمنى تحت خده ويقولها ثلاث مرات",
            targetCount = 3,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 503,
            category = AzkarCategory.SLEEP,
            arabicText = "سُبْحَانَ اللَّهِ (33)، وَالْحَمْدُ لِلَّهِ (33)، وَاللَّهُ أَكْبَرُ (34).",
            englishTranslation = "Glory be to Allah (33x), Praise be to Allah (33x), Allah is the Greatest (34x).",
            frenchTranslation = "Gloire à Allah (33x), Louange à Allah (33x), Allah est le Plus Grand (34x).",
            virtue = "خير للمؤمن من خادم وتعين على النشاط والقوة",
            targetCount = 1,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 504,
            category = AzkarCategory.SLEEP,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            englishTranslation = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            frenchTranslation = "Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission ? Il connaît leur passé et leur futur. Et, de Sa science, ils n'embrassent que ce qu'Il veut. Son Trône déborde les cieux et la terre dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
            virtue = "من قرأها عند النوم لن يزال عليه من الله حافظ ولا يقربه شيطان حتى يصبح",
            targetCount = 1,
            reference = "صحيح البخاري: 2311"
        )
    )

    val wakingAzkar = listOf(
        ZikrItem(
            id = 601,
            category = AzkarCategory.WAKING_UP,
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            englishTranslation = "All praise is due to Allah, Who gave us life after having caused us to die, and unto Him is the resurrection.",
            frenchTranslation = "Louange à Allah qui nous a redonné la vie après nous avoir fait mourir, et c'est vers Lui que se fera la résurrection.",
            virtue = "أول ما يلهج به المسلم عند استيقاظه من نومه",
            targetCount = 1,
            reference = "صحيح البخاري: 6312"
        ),
        ZikrItem(
            id = 602,
            category = AzkarCategory.WAKING_UP,
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ.",
            englishTranslation = "All praise is due to Allah, Who restored health to my body, returned my soul to me, and permitted me to remember Him.",
            frenchTranslation = "Louange à Allah qui a préservé mon corps, m'a rendu mon âme et m'a permis de L'évoquer.",
            virtue = "شكر الله على نعمتي العافية والحياة",
            targetCount = 1,
            reference = "سنن الترمذي: 3401"
        ),
        ZikrItem(
            id = 603,
            category = AzkarCategory.WAKING_UP,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلاَ إِلَهَ إِلاَّ اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ الْعَلِيِّ الْعَظِيمِ، رَبِّ اغْفِرْ لِي.",
            englishTranslation = "None has the right to be worshipped but Allah alone, Who has no partner. His is the dominion and His is the praise, and He is Able to do all things. Glory is to Allah, Praise is to Allah, none has the right to be worshipped but Allah, Allah is the Greatest, and there is no might nor power except by Allah, the Most High, the Most Great. O my Lord, forgive me.",
            frenchTranslation = "Nul n'est digne d'adoration sauf Allah, Seul et sans associé. À Lui la royauté et la louange, et Il est Omnipotent. Gloire à Allah, louange à Allah, nulle divinité sauf Allah, Allah est le Plus Grand, et il n'y a de force ni de puissance qu'en Allah, le Très Haut, l'Immense. Seigneur, pardonne-moi.",
            virtue = "من تعارّ من الليل فقالها ثم دعا استجيب له، فإن توضأ وصلى قبلت صلاته",
            targetCount = 1,
            reference = "صحيح البخاري: 1154"
        )
    )

    val homeAzkar = listOf(
        ZikrItem(
            id = 701,
            category = AzkarCategory.HOME_ENTERING,
            arabicText = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ.",
            englishTranslation = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            frenchTranslation = "Au nom d'Allah, je place ma confiance en Allah ; il n'y a de force ni de puissance qu'en Allah.",
            virtue = "يُقال له: هُديتَ وكُفيتَ ووُقيتَ، وتنحّى عنه الشيطان",
            targetCount = 1,
            reference = "سنن أبي داود والترمذي (الخروج من المنزل)"
        ),
        ZikrItem(
            id = 702,
            category = AzkarCategory.HOME_ENTERING,
            arabicText = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا.",
            englishTranslation = "In the name of Allah we enter, in the name of Allah we leave, and upon Allah our Lord we depend.",
            frenchTranslation = "C'est au nom d'Allah que nous entrons, au nom d'Allah que nous sortons, et en Allah notre Seigneur que nous plaçons notre confiance.",
            virtue = "يُقال عند دخول المنزل ثم يُسلّم على أهله فتعم البركة",
            targetCount = 1,
            reference = "سنن أبي داود: 5096 (دخول المنزل)"
        )
    )

    val mosqueAzkar = listOf(
        ZikrItem(
            id = 801,
            category = AzkarCategory.MOSQUE,
            arabicText = "اللَّهُمَّ اجْعَلْ فِي قَلْبِي نُوراً، وَفِي لِسَانِي نُوراً، وَفِي سَمْعِي نُوراً، وَفِي بَصَرِي نُوراً، وَمِنْ فَوْقِي نُوراً، وَمِنْ تَحْتِي نُوراً، وَعَنْ يَمِينِي نُوراً، وَعَنْ شِمَالِي نُوراً، وَمِنْ أَمَامِي نُوراً، وَمِنْ خَلْفِي نُوراً، اللَّهُمَّ أَعْطِنِي نُوراً.",
            englishTranslation = "O Allah, place light in my heart, and on my tongue light, and in my hearing light, and in my sight light, and above me light, and below me light, and to my right light, and to my left light, and before me light, and behind me light. O Allah, grant me light.",
            frenchTranslation = "Ô Allah, mets de la lumière dans mon cœur, de la lumière sur ma langue, de la lumière dans mon ouïe et dans ma vue, de la lumière au-dessus de moi et au-dessous de moi, à ma droite et à ma gauche, devant moi et derrière moi. Ô Allah, accorde-moi de la lumière.",
            virtue = "دعاء الذهاب إلى المسجد طلباً للنور والهداية",
            targetCount = 1,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 802,
            category = AzkarCategory.MOSQUE,
            arabicText = "بِسْمِ اللَّهِ، وَالصَّلاَةُ وَالسَّلاَمُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ.",
            englishTranslation = "In the name of Allah, and peace and blessings be upon the Messenger of Allah. O Allah, open for me the gates of Your mercy.",
            frenchTranslation = "Au nom d'Allah, prière et salut sur le Messager d'Allah. Ô Allah, ouvre-moi les portes de Ta miséricorde.",
            virtue = "يُقال عند دخول المسجد مع تقديم الرجل اليمنى",
            targetCount = 1,
            reference = "صحيح مسلم: 713"
        ),
        ZikrItem(
            id = 803,
            category = AzkarCategory.MOSQUE,
            arabicText = "بِسْمِ اللَّهِ، وَالصَّلاَةُ وَالسَّلاَمُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ، اللَّهُمَّ اعْصِمْنِي مِنَ الشَّيْطَانِ الرَّجِيمِ.",
            englishTranslation = "In the name of Allah, and peace and blessings be upon the Messenger of Allah. O Allah, I ask You from Your bounty. O Allah, protect me from the accursed Satan.",
            frenchTranslation = "Au nom d'Allah, prière et salut sur le Messager d'Allah. Ô Allah, je Te demande de Ta grâce et préserve-moi du diable banni.",
            virtue = "يُقال عند الخروج من المسجد مع تقديم الرجل اليسرى",
            targetCount = 1,
            reference = "صحيح مسلم وابن ماجه"
        )
    )

    val foodAzkar = listOf(
        ZikrItem(
            id = 901,
            category = AzkarCategory.FOOD_DRINK,
            arabicText = "بِسْمِ اللَّهِ. (وإن نسي في أوله فليقل: بِسْمِ اللَّهِ فِي أَوَّلِهِ وَآخِرِهِ)",
            englishTranslation = "In the name of Allah. (If forgotten at the beginning: In the name of Allah at its beginning and its end.)",
            frenchTranslation = "Au nom d'Allah. (En cas d'oubli : Au nom d'Allah au début et à la fin.)",
            virtue = "تحل البركة في الطعام ويُمنع الشيطان من المشاركة فيه",
            targetCount = 1,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 902,
            category = AzkarCategory.FOOD_DRINK,
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا، وَرَزَقَنِيهِ، مِنْ غَيْرِ حَوْلٍ مِنِّي وَلاَ قُوَّةٍ.",
            englishTranslation = "All praise is due to Allah, Who fed me this and provided it for me without any might or power from myself.",
            frenchTranslation = "Louange à Allah qui m'a nourri de cela et me l'a accordé sans force ni puissance de ma part.",
            virtue = "من قالها بعد الأكل غُفر له ما تقدم من ذنبه",
            targetCount = 1,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 903,
            category = AzkarCategory.FOOD_DRINK,
            arabicText = "اللَّهُمَّ بَارِكْ لَهُمْ فِيمَا رَزَقْتَهُمْ، وَاغْفِرْ لَهُمْ وَارْحَمْهُمْ.",
            englishTranslation = "O Allah, bless for them what You have provided them, and forgive them and have mercy upon them.",
            frenchTranslation = "Ô Allah, bénis ce que Tu leur as accordé comme subsistance, pardonne-leur et fais-leur miséricorde.",
            virtue = "دعاء الضيف لمن أطعمه وسقاه",
            targetCount = 1,
            reference = "صحيح مسلم: 2042"
        )
    )

    val anxietyAzkar = listOf(
        ZikrItem(
            id = 1001,
            category = AzkarCategory.ANXIETY_RELIEF,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ الْعَظِيمُ الْحَلِيمُ، لاَ إِلَهَ إِلاَّ اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لاَ إِلَهَ إِلاَّ اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ.",
            englishTranslation = "There is no deity worthy of worship except Allah, the Tremendous, the Forbearing. There is no deity except Allah, Lord of the Magnificent Throne. There is no deity except Allah, Lord of the heavens, Lord of the earth, and Lord of the Noble Throne.",
            frenchTranslation = "Point de divinité sauf Allah, l'Immense, l'Indulgent. Point de divinité sauf Allah, Seigneur du Trône immense. Point de divinité sauf Allah, Seigneur des cieux, de la terre et du Trône noble.",
            virtue = "كان رسول الله ﷺ يدعو بها عند الكرب والشدة",
            targetCount = 1,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 1002,
            category = AzkarCategory.ANXIETY_RELIEF,
            arabicText = "لاَ إِلَهَ إِلاَّ أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.",
            englishTranslation = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            frenchTranslation = "Pas de divinité à part Toi ! Pureté à Toi ! J'ai été vraiment du nombre des injustes.",
            virtue = "دعوة ذي النون: لم يدعُ بها رجل مسلم في شيء قط إلا استجاب الله له",
            targetCount = 3,
            reference = "سورة الأنبياء: 87 • سنن الترمذي"
        ),
        ZikrItem(
            id = 1003,
            category = AzkarCategory.ANXIETY_RELIEF,
            arabicText = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلاَ تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لاَ إِلَهَ إِلاَّ أَنْتَ.",
            englishTranslation = "O Allah, it is Your mercy that I hope for, so do not leave me to myself even for the blink of an eye, and set right all my affairs. There is no deity except You.",
            frenchTranslation = "Ô Allah, j'espère Ta miséricorde, ne me laisse donc pas à moi-même le temps d'un clin d'œil, et réforme toutes mes affaires. Nulle divinité sauf Toi.",
            virtue = "دعوات المكروب لتفريج الهم وتيسير الأمر",
            targetCount = 1,
            reference = "سنن أبي داود: 5090"
        ),
        ZikrItem(
            id = 1004,
            category = AzkarCategory.ANXIETY_RELIEF,
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ.",
            englishTranslation = "Sufficient for us is Allah, and He is the best Disposer of affairs.",
            frenchTranslation = "Allah nous suffit ; Il est notre meilleur Garant.",
            virtue = "قالها إبراهيم حين أُلقي في النار وقالها المؤمنون عند الشدائد",
            targetCount = 7,
            reference = "صحيح البخاري: 4563"
        )
    )

    val wuduAzkar = listOf(
        ZikrItem(
            id = 1101,
            category = AzkarCategory.WUDU,
            arabicText = "بِسْمِ اللَّهِ.",
            englishTranslation = "In the name of Allah.",
            frenchTranslation = "Au nom d'Allah.",
            virtue = "التسمية المشروعة قبل البدء بالوضوء",
            targetCount = 1,
            reference = "سنن أبي داود والترمذي"
        ),
        ZikrItem(
            id = 1102,
            category = AzkarCategory.WUDU,
            arabicText = "أَشْهَدُ أَنْ لاَ إِلَـهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّداً عَبْدُهُ وَرَسُولُهُ. اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ.",
            englishTranslation = "I bear witness that there is none worthy of worship except Allah alone without partner, and I bear witness that Muhammad is His servant and Messenger. O Allah, make me among those who repent and among those who purify themselves.",
            frenchTranslation = "J'atteste qu'il n'y a de divinité qu'Allah Seul sans associé, et que Muhammad est Son serviteur et Messager. Ô Allah, compte-moi parmi les repentants et ceux qui se purifient.",
            virtue = "فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء",
            targetCount = 1,
            reference = "صحيح مسلم: 234 والترمذي"
        )
    )

    val rainWindAzkar = listOf(
        ZikrItem(
            id = 1201,
            category = AzkarCategory.RAIN_WIND,
            arabicText = "اللَّهُمَّ صَيِّباً نَافِعاً.",
            englishTranslation = "O Allah, make it a beneficial downpour.",
            frenchTranslation = "Ô Allah, accorde-nous une pluie abondante et bénéfique.",
            virtue = "الدعاء المستحب وقت نزول المطر؛ وهو وقت إجابة",
            targetCount = 1,
            reference = "صحيح البخاري: 1032"
        ),
        ZikrItem(
            id = 1202,
            category = AzkarCategory.RAIN_WIND,
            arabicText = "مُطِرْنَا بِفَضْلِ اللَّهِ وَرَحْمَتِهِ.",
            englishTranslation = "We have been given rain by the grace and mercy of Allah.",
            frenchTranslation = "Nous avons reçu la pluie par la grâce d'Allah et Sa miséricorde.",
            virtue = "شكر الله والاعتراف بفضله بعد نزول الغيث",
            targetCount = 1,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 1203,
            category = AzkarCategory.RAIN_WIND,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَهَا، وَخَيْرَ مَا فِيهَا، وَخَيْرَ مَا أُرْسِلَتْ بِهِ، وَأَعُوذُ بِكَ مِنْ شَرِّهَا، وَشَرِّ مَا فِيهَا، وَشَرِّ مَا أُرْسِلَتْ بِهِ.",
            englishTranslation = "O Allah, I ask You for its good, the good within it, and the good with which it was sent; and I seek refuge in You from its evil, the evil within it, and the evil with which it was sent.",
            frenchTranslation = "Ô Allah, je Te demande son bien et le bien pour lequel elle a été envoyée, et je cherche protection contre son mal.",
            virtue = "دعاء النبي ﷺ عند هبوب الريح",
            targetCount = 1,
            reference = "صحيح مسلم: 899"
        ),
        ZikrItem(
            id = 1204,
            category = AzkarCategory.RAIN_WIND,
            arabicText = "سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلاَئِكَةُ مِنْ خِيفَتِهِ.",
            englishTranslation = "Glory be to Him Whom the thunder exalts with praise, and the angels in awe of Him.",
            frenchTranslation = "Gloire à Celui dont le tonnerre célèbre les louanges ainsi que les anges par crainte de Lui.",
            virtue = "يُقال عند سماع صوت الرعد",
            targetCount = 1,
            reference = "الموطأ (الأدب المفرد للبخاري)"
        )
    )

    val protectionAzkar = listOf(
        ZikrItem(
            id = 1301,
            category = AzkarCategory.PROTECTION_RUQYAH,
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لاَمَّةٍ.",
            englishTranslation = "I seek protection in the perfect words of Allah from every devil and poisonous pest, and from every harmful eye.",
            frenchTranslation = "Je cherche protection auprès des paroles parfaites d'Allah contre tout démon, toute bête nuisible et tout mauvais œil.",
            virtue = "كان النبي ﷺ يعوّذ به الحسن والحسين",
            targetCount = 3,
            reference = "صحيح البخاري: 3371"
        ),
        ZikrItem(
            id = 1302,
            category = AzkarCategory.PROTECTION_RUQYAH,
            arabicText = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لاَ شِفَاءَ إِلاَّ شِفَاؤُكَ، شِفَاءً لاَ يُغَادِرُ سَقَماً.",
            englishTranslation = "Remove the affliction, O Lord of mankind, and heal; You are the Healer. There is no healing except Your healing, a healing that leaves behind no ailment.",
            frenchTranslation = "Dissipe le mal, Seigneur des hommes, et guéris ; Tu es Celui qui guérit, nul ne guérit si ce n'est Toi, d'une guérison qui ne laisse aucune maladie.",
            virtue = "رقية الشفاء والدعاء للمريض",
            targetCount = 3,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 1303,
            category = AzkarCategory.PROTECTION_RUQYAH,
            arabicText = "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ.",
            englishTranslation = "I ask Allah the Almighty, Lord of the Mighty Throne, to heal you.",
            frenchTranslation = "Je demande à Allah l'Immense, Seigneur du Trône immense, de te guérir.",
            virtue = "من عاد مريضاً لم يحضر أجله فقالها سبع مرات إلا عافاه الله",
            targetCount = 7,
            reference = "سنن أبي داود والترمذي"
        )
    )

    val gratitudeAzkar = listOf(
        ZikrItem(
            id = 1401,
            category = AzkarCategory.PRAISE_GRATITUDE,
            arabicText = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلاَ إِلَهَ إِلاَّ اللَّهُ، وَاللَّهُ أَكْبَرُ.",
            englishTranslation = "Glory be to Allah, Praise be to Allah, There is none worthy of worship except Allah, and Allah is the Greatest.",
            frenchTranslation = "Gloire à Allah, Louange à Allah, Nulle divinité sauf Allah, et Allah est le Plus Grand.",
            virtue = "أحب الكلام إلى الله أربع، لا يضرك بأيهن بدأت",
            targetCount = 10,
            reference = "صحيح مسلم: 2137"
        ),
        ZikrItem(
            id = 1402,
            category = AzkarCategory.PRAISE_GRATITUDE,
            arabicText = "لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ.",
            englishTranslation = "There is no might nor power except through Allah.",
            frenchTranslation = "Il n'y a de force ni de puissance que par Allah.",
            virtue = "كنز من كنوز الجنة",
            targetCount = 10,
            reference = "صحيح البخاري ومسلم"
        ),
        ZikrItem(
            id = 1403,
            category = AzkarCategory.PRAISE_GRATITUDE,
            arabicText = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            englishTranslation = "O Allah, help me to remember You, to give thanks to You, and to worship You in the best manner.",
            frenchTranslation = "Ô Allah, aide-moi à T'évoquer, à Te remercier et à T'adorer de la meilleure manière.",
            virtue = "وصية النبي ﷺ لمعاذ بن جبل رضي الله عنه دبر كل صلاة",
            targetCount = 1,
            reference = "سنن أبي داود والنسائي"
        ),
        ZikrItem(
            id = 1404,
            category = AzkarCategory.PRAISE_GRATITUDE,
            arabicText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ.",
            englishTranslation = "O Allah, send prayers and peace upon our Prophet Muhammad.",
            frenchTranslation = "Ô Allah, répands Tes prières et Ta paix sur notre Prophète Muhammad.",
            virtue = "من صلى عليّ واحدة صلى الله عليه عشراً",
            targetCount = 10,
            reference = "صحيح مسلم: 408"
        )
    )

    val majlisAzkar = listOf(
        ZikrItem(
            id = 1501,
            category = AzkarCategory.MAJLIS,
            arabicText = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لاَ إِلَهَ إِلاَّ أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ.",
            englishTranslation = "Glory is to You, O Allah, and praise is to You. I bear witness that there is none worthy of worship except You. I seek Your forgiveness and repent to You.",
            frenchTranslation = "Gloire et louange à Toi, ô Allah. J'atteste qu'il n'y a de divinité que Toi. Je Te demande pardon et je me repens à Toi.",
            virtue = "كفارة المجلس: تغفر ما كان في المجلس من لغو",
            targetCount = 1,
            reference = "سنن الترمذي وأبي داود"
        ),
        ZikrItem(
            id = 1502,
            category = AzkarCategory.MAJLIS,
            arabicText = "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الْغَفُورُ.",
            englishTranslation = "My Lord, forgive me and accept my repentance, for indeed You are the Accepting of Repentance, the Forgiving.",
            frenchTranslation = "Seigneur, pardonne-moi et accepte mon repentir, Tu es certes l'Accueillant au repentir, le Pardonneur.",
            virtue = "كان الصحابة يعدّون لرسول الله ﷺ في المجلس الواحد مائة مرة يقول هذا الدعاء",
            targetCount = 3,
            reference = "سنن أبي داود والترمذي"
        )
    )

    val quranicDuas = listOf(
        ZikrItem(
            id = 1601,
            category = AzkarCategory.QURANIC_DUAS,
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.",
            englishTranslation = "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire.",
            frenchTranslation = "Seigneur ! Accorde-nous belle part ici-bas, et belle part aussi dans l'au-delà ; et protège-nous du châtiment du Feu !",
            virtue = "أكثر دعاء كان يدعو به النبي ﷺ ويجمع خيري الدنيا والآخرة",
            targetCount = 1,
            reference = "سورة البقرة: 201"
        ),
        ZikrItem(
            id = 1602,
            category = AzkarCategory.QURANIC_DUAS,
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي.",
            englishTranslation = "My Lord, expand for me my breast [with assurance] and ease for me my task.",
            frenchTranslation = "Seigneur, ouvre-moi ma poitrine et facilite-moi ma tâche.",
            virtue = "دعاء طلب انشراح الصدر وتيسير الأمور",
            targetCount = 1,
            reference = "سورة طه: 25-26"
        ),
        ZikrItem(
            id = 1603,
            category = AzkarCategory.QURANIC_DUAS,
            arabicText = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ.",
            englishTranslation = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            frenchTranslation = "Seigneur ! Ne laisse pas dévier nos cœurs après que Tu nous aies guidés ; et accorde-nous Ta miséricorde. C'est Toi, certes, le Grand Donateur !",
            virtue = "دعاء الثبات على الهداية والإيمان",
            targetCount = 1,
            reference = "سورة آل عمران: 8"
        ),
        ZikrItem(
            id = 1604,
            category = AzkarCategory.QURANIC_DUAS,
            arabicText = "رَبِّ زِدْنِي عِلْماً.",
            englishTranslation = "My Lord, increase me in knowledge.",
            frenchTranslation = "Ô mon Seigneur, accrois mes connaissances !",
            virtue = "دعاء طلب العلم النافع والبركة في الفهم",
            targetCount = 1,
            reference = "سورة طه: 114"
        )
    )

    fun getAzkarByCategory(category: AzkarCategory): List<ZikrItem> {
        return when (category) {
            AzkarCategory.MORNING -> morningAzkar
            AzkarCategory.EVENING -> eveningAzkar
            AzkarCategory.TRAVEL -> travelAzkar
            AzkarCategory.AFTER_PRAYER -> afterPrayerAzkar
            AzkarCategory.SLEEP -> sleepAzkar
            AzkarCategory.WAKING_UP -> wakingAzkar
            AzkarCategory.HOME_ENTERING -> homeAzkar
            AzkarCategory.MOSQUE -> mosqueAzkar
            AzkarCategory.FOOD_DRINK -> foodAzkar
            AzkarCategory.ANXIETY_RELIEF -> anxietyAzkar
            AzkarCategory.WUDU -> wuduAzkar
            AzkarCategory.RAIN_WIND -> rainWindAzkar
            AzkarCategory.PROTECTION_RUQYAH -> protectionAzkar
            AzkarCategory.PRAISE_GRATITUDE -> gratitudeAzkar
            AzkarCategory.MAJLIS -> majlisAzkar
            AzkarCategory.QURANIC_DUAS -> quranicDuas
        }
    }

    fun getAllAzkar(): List<ZikrItem> = allCategories.flatMap { getAzkarByCategory(it) }
}
