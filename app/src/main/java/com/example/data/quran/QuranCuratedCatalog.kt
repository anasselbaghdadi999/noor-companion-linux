package com.example.data.quran

internal object QuranCuratedCatalog {

    private val fatihaAyahs = listOf(
        Ayah(1, 1, 1, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Opening", "أبتدئ قراءة القرآن باسم الله مستعيناً به؛ فـ«الله» علم على الرب تبارك وتعالى، و«الرحمن» ذو الرحمة العامة، و«الرحيم» ذو الرحمة الخاصة بالمؤمنين."),
        Ayah(2, 1, 2, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Praise", "الثناء على الله بصفاته التي كلُّها أوصاف كمال، وبنعمه الظاهرة والباطنة؛ فهو سبحانه المربي جميع الخلق بنعمه، ومالك أمورهم."),
        Ayah(3, 1, 3, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "الرَّحْمَٰنِ الرَّحِيمِ", "Mercy", "الرحمن الذي وسعت رحمته جميع الخلق، والرحيم بالمؤمنين؛ وفيهما تذكير برحمة الله الواسعة."),
        Ayah(4, 1, 4, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "مَالِكِ يَوْمِ الدِّينِ", "Judgment", "هو سبحانه وحده مالك يوم القيامة، يوم الحساب والجزاء على الأعمال."),
        Ayah(5, 1, 5, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "Worship", "نخصك وحدك بالعبادة، ونستعين بك وحدك في جميع أمورنا، فالأمر كله بيدك."),
        Ayah(6, 1, 6, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guidance", "دُلَّنا وأرشدنا وثبتنا على الطريق الواضح الموصل إلى رضاك وجنتك، وهو الإسلام."),
        Ayah(7, 1, 7, "الفاتحة", "Al-Fatihah", "Al-Fatiha", "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Blessing", "طريق الذين أنعمت عليهم من النبيين والصديقين والشهداء والصالحين، غير طريق المغضوب عليهم الذين عرفوا الحق وتركوه، ولا الضالين الذين تاهوا عن الحق لجهلهم.")
    )

    private val asrAyahs = listOf(
        Ayah(1031, 103, 1, "العصر", "Al-'Asr", "Al-Asr", "وَالْعَصْرِ", "Time", "أقسم الله تعالى بالدهر والزمان على أن بني آدم في هلكة ونقصان."),
        Ayah(1032, 103, 2, "العصر", "Al-'Asr", "Al-Asr", "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Reflection", "إن جنس الإنسان لفي خسارة وهلاك إذا لم يؤمن ويعمل صالحاً."),
        Ayah(1033, 103, 3, "العصر", "Al-'Asr", "Al-Asr", "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Patience", "إلا الذين آمنوا بالله وعملوا الأعمال الصالحة، وأوصى بعضهم بعضاً بالتمسك بالحق، وبالصبر على طاعة الله وعن معصيته.")
    )

    private val kawtharAyahs = listOf(
        Ayah(1081, 108, 1, "الكوثر", "Al-Kawthar", "Al-Kawthar", "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Blessing", "إنا أعطيناك أيها النبي الخير الكثير في الدنيا والآخرة، ومنه نهر الكوثر في الجنة."),
        Ayah(1082, 108, 2, "الكوثر", "Al-Kawthar", "Al-Kawthar", "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Devotion", "فأخلص لربك صلاتك كلها، واذبح ذبيحتك له وحده شكراً على نعمه."),
        Ayah(1083, 108, 3, "الكوثر", "Al-Kawthar", "Al-Kawthar", "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Triumph", "إن مبغضك ومبغض ما جئت به من الهدى هو المنقطع أثره وذكره من كل خير.")
    )

    private val ikhlasAyahs = listOf(
        Ayah(1121, 112, 1, "الإخلاص", "Al-Ikhlas", "Al-Ikhlas", "قُلْ هُوَ اللَّهُ أَحَدٌ", "Oneness", "قل أيها الرسول: هو الله الواحد الأحد المتفرد بصفات الكمال، لا شريك له."),
        Ayah(1122, 112, 2, "الإخلاص", "Al-Ikhlas", "Al-Ikhlas", "اللَّهُ الصَّمَدُ", "Perfection", "الله المقصود وحده في قضاء الحوائج والرغائب، الكامل في سؤدده وعلمه وقدرته."),
        Ayah(1123, 112, 3, "الإخلاص", "Al-Ikhlas", "Al-Ikhlas", "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Tawhid", "ليس له ولد ولا والد ولا صاحبة، لأنه الغني عن كل شيء."),
        Ayah(1124, 112, 4, "الإخلاص", "Al-Ikhlas", "Al-Ikhlas", "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Incomparable", "ولم يكن له مماثلاً ولا مشابهاً أحد من خلقه في أسمائه وصفاته وأفعاله.")
    )

    private val falaqAyahs = listOf(
        Ayah(1131, 113, 1, "الفلق", "Al-Falaq", "Al-Falaq", "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Protection", "قل أيها الرسول: أعتصم وأستجير برب الصبح الذي يفلق ظلام الليل بضيائه."),
        Ayah(1132, 113, 2, "الفلق", "Al-Falaq", "Al-Falaq", "مِن شَرِّ مَا خَلَقَ", "Refuge", "من شر جميع المخلوقات وأذاها مما خلق الله."),
        Ayah(1133, 113, 3, "الفلق", "Al-Falaq", "Al-Falaq", "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Safety", "ومن شر ليل شديد الظلمة إذا دخل وعمّ، وما ينتشر فيه من الشرور."),
        Ayah(1134, 113, 4, "الفلق", "Al-Falaq", "Al-Falaq", "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Shelter", "ومن شر الساحرات اللاتي ينفثن في عقد الخيوط بغرض الأذى."),
        Ayah(1135, 113, 5, "الفلق", "Al-Falaq", "Al-Falaq", "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Peace", "ومن شر حاسد مبغض للناس يتمنى زوال نعم الله عنهم إذا أظهر حسده.")
    )

    private val nasAyahs = listOf(
        Ayah(1141, 114, 1, "الناس", "An-Nas", "An-Nas", "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Protection", "قل أيها الرسول: أعتصم وأتحصن برب الناس القادر على دفع كل شر ووسوسة."),
        Ayah(1142, 114, 2, "الناس", "An-Nas", "An-Nas", "مَلِكِ النَّاسِ", "Sovereignty", "مالك الناس المتصرف في شؤونهم، الغني عنهم."),
        Ayah(1143, 114, 3, "الناس", "An-Nas", "An-Nas", "إِلَٰهِ النَّاسِ", "Divinity", "معبود الناس بحق، الذي لا معبود بحق سواه."),
        Ayah(1144, 114, 4, "الناس", "An-Nas", "An-Nas", "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Guarding", "من أذى الشيطان الذي يوسوس للإنسان عند الغفلة، ويتأخر ويختفي عند ذكر الله."),
        Ayah(1145, 114, 5, "الناس", "An-Nas", "An-Nas", "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Clarity", "الذي يبث الشكوك والشرور في قلوب الناس وصدورهم."),
        Ayah(1146, 114, 6, "الناس", "An-Nas", "An-Nas", "مِنَ الْجِنَّةِ وَالنَّاسِ", "Shield", "من شياطين الجن وشياطين الإنس الذين يوسوسون بالشر.")
    )

    val preBundledSurahAyahs: Map<Int, List<Ayah>> = mapOf(
        1 to fatihaAyahs,
        103 to asrAyahs,
        108 to kawtharAyahs,
        112 to ikhlasAyahs,
        113 to falaqAyahs,
        114 to nasAyahs
    )

    val curatedSurahs: List<CuratedSurah> = AllSurahsData.allSurahs.map { meta ->
        val bundled = preBundledSurahAyahs[meta.number]
        if (bundled != null) meta.copy(ayahs = bundled) else meta
    }

    val inspiringAyahsPool = listOf(
        Ayah(
            id = 2186,
            surahNumber = 2,
            ayahNumber = 186,
            surahArabicName = "البقرة",
            surahEnglishName = "Al-Baqarah",
            surahFrenchName = "Al-Baqara",
            arabicText = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ",
            themeTag = "Proximity & Dua"
        ),
        Ayah(
            id = 9456,
            surahNumber = 94,
            ayahNumber = 5,
            surahArabicName = "الشرح",
            surahEnglishName = "Ash-Sharh",
            surahFrenchName = "Ash-Sharh",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            themeTag = "Hope & Relief"
        ),
        Ayah(
            id = 1328,
            surahNumber = 13,
            ayahNumber = 28,
            surahArabicName = "الرعد",
            surahEnglishName = "Ar-Ra'd",
            surahFrenchName = "Ar-Ra'd",
            arabicText = "الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            themeTag = "Peace of Mind"
        ),
        Ayah(
            id = 3953,
            surahNumber = 39,
            ayahNumber = 53,
            surahArabicName = "الزمر",
            surahEnglishName = "Az-Zumar",
            surahFrenchName = "Az-Zumar",
            arabicText = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            themeTag = "Divine Mercy"
        ),
        Ayah(
            id = 6503,
            surahNumber = 65,
            ayahNumber = 3,
            surahArabicName = "الطلاق",
            surahEnglishName = "At-Talaq",
            surahFrenchName = "At-Talaq",
            arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ",
            themeTag = "Tawakkul (Trust)"
        ),
        Ayah(
            id = 1407,
            surahNumber = 14,
            ayahNumber = 7,
            surahArabicName = "إبراهيم",
            surahEnglishName = "Ibrahim",
            surahFrenchName = "Ibrahim",
            arabicText = "وَإِذْ تَأَذَّنَ رَبُّكُمْ لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            themeTag = "Gratitude"
        ),
        Ayah(
            id = 20114,
            surahNumber = 20,
            ayahNumber = 114,
            surahArabicName = "طه",
            surahEnglishName = "Ta-Ha",
            surahFrenchName = "Ta-Ha",
            arabicText = "فَتَعَالَى اللَّهُ الْمَلِكُ الْحَقُّ ۗ وَقُل رَّبِّ زِدْنِي عِلْمًا",
            themeTag = "Knowledge"
        ),
        Ayah(
            id = 2152,
            surahNumber = 2,
            ayahNumber = 152,
            surahArabicName = "البقرة",
            surahEnglishName = "Al-Baqarah",
            surahFrenchName = "Al-Baqara",
            arabicText = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            themeTag = "Remembrance"
        ),
        Ayah(
            id = 2187,
            surahNumber = 21,
            ayahNumber = 87,
            surahArabicName = "الأنبياء",
            surahEnglishName = "Al-Anbiya",
            surahFrenchName = "Al-Anbiya",
            arabicText = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            themeTag = "Repentance"
        )
    )

    val allJuzList: List<JuzInfo> = listOf(
        JuzInfo(1, "الجزء ١ • الم", "Juz 1 • Alif-Lam-Mim", "Juz 1 • Alif-Lam-Mim", 1, 1, 2, 141),
        JuzInfo(2, "الجزء ٢ • سيقول", "Juz 2 • Sayaqul", "Juz 2 • Sayaqul", 2, 142, 2, 252),
        JuzInfo(3, "الجزء ٣ • تلك الرسل", "Juz 3 • Tilka Ar-Rusul", "Juz 3 • Tilka Ar-Rusul", 2, 253, 3, 92),
        JuzInfo(4, "الجزء ٤ • لن تنالوا", "Juz 4 • Lan Tanaloo", "Juz 4 • Lan Tanaloo", 3, 93, 4, 23),
        JuzInfo(5, "الجزء ٥ • والمحصنات", "Juz 5 • Wal-Muhsanat", "Juz 5 • Wal-Muhsanat", 4, 24, 4, 147),
        JuzInfo(6, "الجزء ٦ • لا يحب الله", "Juz 6 • La Yuhibbu Allah", "Juz 6 • La Yuhibbu Allah", 4, 148, 5, 81),
        JuzInfo(7, "الجزء ٧ • وإذا سمعوا", "Juz 7 • Wa Idha Sami'u", "Juz 7 • Wa Idha Sami'u", 5, 82, 6, 110),
        JuzInfo(8, "الجزء ٨ • ولو أننا", "Juz 8 • Wa Law Annana", "Juz 8 • Wa Law Annana", 6, 111, 7, 87),
        JuzInfo(9, "الجزء ٩ • قال الملأ", "Juz 9 • Qal Al-Mala'", "Juz 9 • Qal Al-Mala'", 7, 88, 8, 40),
        JuzInfo(10, "الجزء ١٠ • واعلموا", "Juz 10 • Wa'lamu", "Juz 10 • Wa'lamu", 8, 41, 9, 92),
        JuzInfo(11, "الجزء ١١ • يعتذرون", "Juz 11 • Ya'tadhirun", "Juz 11 • Ya'tadhirun", 9, 93, 11, 5),
        JuzInfo(12, "الجزء ١٢ • وما من دابة", "Juz 12 • Wa Ma Min Dabbah", "Juz 12 • Wa Ma Min Dabbah", 11, 6, 12, 52),
        JuzInfo(13, "الجزء ١٣ • وما أبرئ", "Juz 13 • Wa Ma Ubarri'u", "Juz 13 • Wa Ma Ubarri'u", 12, 53, 14, 52),
        JuzInfo(14, "الجزء ١٤ • ربما", "Juz 14 • Rubama", "Juz 14 • Rubama", 15, 1, 16, 128),
        JuzInfo(15, "الجزء ١٥ • سبحان الذي", "Juz 15 • Subhan Alladhi", "Juz 15 • Subhan Alladhi", 17, 1, 18, 74),
        JuzInfo(16, "الجزء ١٦ • قال ألم", "Juz 16 • Qal Alam", "Juz 16 • Qal Alam", 18, 75, 20, 135),
        JuzInfo(17, "الجزء ١٧ • اقترب للناس", "Juz 17 • Iqtaraba Lin-Nas", "Juz 17 • Iqtaraba Lin-Nas", 21, 1, 22, 78),
        JuzInfo(18, "الجزء ١٨ • قد أفلح", "Juz 18 • Qad Aflaha", "Juz 18 • Qad Aflaha", 23, 1, 25, 20),
        JuzInfo(19, "الجزء ١٩ • وقال الذين", "Juz 19 • Wa Qal Alladhina", "Juz 19 • Wa Qal Alladhina", 25, 21, 27, 55),
        JuzInfo(20, "الجزء ٢٠ • أمن خلق", "Juz 20 • A'man Khalaq", "Juz 20 • A'man Khalaq", 27, 56, 29, 45),
        JuzInfo(21, "الجزء ٢١ • اتل ما أوحي", "Juz 21 • Utlu Ma Uhiya", "Juz 21 • Utlu Ma Uhiya", 29, 46, 33, 30),
        JuzInfo(22, "الجزء ٢٢ • ومن يقنت", "Juz 22 • Wa Man Yaqnut", "Juz 22 • Wa Man Yaqnut", 33, 31, 36, 27),
        JuzInfo(23, "الجزء ٢٣ • وما أنزلنا", "Juz 23 • Wa Ma Anzalna", "Juz 23 • Wa Ma Anzalna", 36, 28, 39, 31),
        JuzInfo(24, "الجزء ٢٤ • فمن أظلم", "Juz 24 • Faman Azlam", "Juz 24 • Faman Azlam", 39, 32, 41, 46),
        JuzInfo(25, "الجزء ٢٥ • إليه يرد", "Juz 25 • Ilayhi Yuraddu", "Juz 25 • Ilayhi Yuraddu", 41, 47, 45, 37),
        JuzInfo(26, "الجزء ٢٦ • حم", "Juz 26 • Ha-Mim", "Juz 26 • Ha-Mim", 46, 1, 51, 30),
        JuzInfo(27, "الجزء ٢٧ • قال فما خطبكم", "Juz 27 • Qal Fama Khatbukum", "Juz 27 • Qal Fama Khatbukum", 51, 31, 57, 29),
        JuzInfo(28, "الجزء ٢٨ • قد سمع الله", "Juz 28 • Qad Sami'a Allah", "Juz 28 • Qad Sami'a Allah", 58, 1, 66, 12),
        JuzInfo(29, "الجزء ٢٩ • تبارك الذي", "Juz 29 • Tabarak Alladhi", "Juz 29 • Tabarak Alladhi", 67, 1, 77, 50),
        JuzInfo(30, "الجزء ٣٠ • عمّ", "Juz 30 • Amma", "Juz 30 • Amma", 78, 1, 114, 6)
    )
}
