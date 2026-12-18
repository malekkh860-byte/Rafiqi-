package com.example.worship

import com.example.data.AppLanguage

enum class DhikrCategory(
    val arabicTitle: String,
    val englishTitle: String,
    val subtitle: String,
    val englishSubtitle: String
) {
    HOME_ENTRY_EXIT(
        "أذكار الدخول والخروج",
        "Home Entry & Exit",
        "تُرسل تلقائياً عند مغادرة المنزل أو العودة إليه",
        "Automatically sent when leaving or returning home"
    ),
    RAMADAN(
        "أذكار رمضان المبارك",
        "Blessed Ramadan",
        "الإفطار والسحور وليلة القدر والعشر الأواخر",
        "Iftar, Suhoor, Laylat al-Qadr, and the Last Ten Nights"
    ),
    SACRED_DAYS(
        "الأيام الفضيلة في الإسلام",
        "Sacred Days in Islam",
        "عرفة وعاشوراء ويوم الجمعة والعيدين",
        "Arafah, Ashura, Jumu'ah, and the Two Eids"
    ),
    MORNING_EVENING(
        "أذكار الصباح والمساء",
        "Morning & Evening",
        "حصن المسلم اليومي ومأثورات النبوة",
        "Daily fortress of remembrance from the Prophetic Sunnah"
    );

    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishTitle else arabicTitle

    fun localizedSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishSubtitle else subtitle
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val title: String,
    val englishTitle: String,
    val arabicText: String,
    val englishTranslation: String,
    val reference: String,
    val englishReference: String,
    val repeatTarget: Int = 1
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishTitle else title

    fun localizedReference(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishReference else reference
}

data class TasbeehPreset(
    val id: String,
    val phrase: String,
    val englishTransliteration: String,
    val virtue: String,
    val englishVirtue: String,
    val targetCount: Int
) {
    fun localizedVirtue(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishVirtue else virtue
}

object AdhkarCatalog {

    val tasbeehPresets: List<TasbeehPreset> = listOf(
        TasbeehPreset(
            "subhanallah",
            "سُبْحَانَ اللَّهِ",
            "SubhanAllah (Glory be to Allah)",
            "تُكتب لك بها ألف حسنة أو يُحط عنك ألف خطيئة",
            "A thousand good deeds are recorded or a thousand sins forgiven",
            33
        ),
        TasbeehPreset(
            "alhamdulillah",
            "الْحَمْدُ لِلَّهِ",
            "Alhamdulillah (All praise is for Allah)",
            "تملأ الميزان شكراً وفضلاً",
            "Fills the scales with gratitude and reward",
            33
        ),
        TasbeehPreset(
            "allahuakbar",
            "اللَّهُ أَكْبَرُ",
            "Allahu Akbar (Allah is the Greatest)",
            "تملأ ما بين السماء والأرض",
            "Fills what is between the heavens and the earth",
            34
        ),
        TasbeehPreset(
            "istighfar",
            "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            "Astaghfirullah wa atubu ilayh",
            "طوبى لمن وجد في صحيفته استغفاراً كثيراً",
            "Glad tidings to those who find abundant seeking of forgiveness",
            100
        ),
        TasbeehPreset(
            "tahlil",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            "La ilaha illAllahu wahdahu la sharika lah",
            "حرز عظيم وأجر عتق رقاب",
            "A mighty shield and immense spiritual reward",
            100
        ),
        TasbeehPreset(
            "salawat",
            "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            "Allahumma salli wa sallim 'ala nabiyyina Muhammad",
            "من صلى عليَّ صلاة صلى الله عليه بها عشراً",
            "Whoever sends blessings upon the Prophet once, Allah blesses tenfold",
            100
        ),
        TasbeehPreset(
            "hawqala",
            "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            "La hawla wa la quwwata illa billah",
            "كنز من كنوز الجنة",
            "A treasure from the treasures of Paradise",
            33
        )
    )

    val allAdhkar: List<DhikrItem> = listOf(
        DhikrItem(
            id = "home_exit",
            category = DhikrCategory.HOME_ENTRY_EXIT,
            title = "دعاء الخروج من المنزل",
            englishTitle = "Supplication Upon Leaving Home",
            arabicText = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ. اللَّهُمَّ إِنِّي أَعُوذُ بِكَ أَنْ أَضِلَّ أَوْ أُضَلَّ، أَوْ أَزِلَّ أَوْ أُزَلَّ، أَوْ أَظْلِمَ أَوْ أُظْلَمَ، أَوْ أَجْهَلَ أَوْ يُجْهَلَ عَلَيَّ.",
            englishTranslation = "In the name of Allah, I place my trust in Allah; there is no power or strength except with Allah. O Allah, I seek refuge in You from going astray or leading others astray.",
            reference = "رواه أبو داود والترمذي",
            englishReference = "Narrated by Abu Dawud & At-Tirmidhi"
        ),
        DhikrItem(
            id = "home_enter",
            category = DhikrCategory.HOME_ENTRY_EXIT,
            title = "دعاء الدخول إلى المنزل",
            englishTitle = "Supplication Upon Entering Home",
            arabicText = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا، اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَوْلِجِ وَخَيْرَ الْمَخْرَجِ، ثم يسلّم على أهله.",
            englishTranslation = "In the name of Allah we enter, and in the name of Allah we leave, and upon Allah our Lord we rely.",
            reference = "رواه أبو داود — والذكر يُنير البيت بالبركة",
            englishReference = "Narrated by Abu Dawud — brings blessing into the home"
        ),
        DhikrItem(
            id = "mosque_enter",
            category = DhikrCategory.HOME_ENTRY_EXIT,
            title = "دعاء الذهاب ودخول المسجد",
            englishTitle = "Supplication Upon Entering the Mosque",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ، وَاجْعَلْ فِي قَلْبِي نُوراً وَفِي بَصَرِي نُوراً.",
            englishTranslation = "O Allah, open for me the gates of Your mercy, and place light in my heart and light in my sight.",
            reference = "رواه مسلم",
            englishReference = "Narrated by Muslim"
        ),
        DhikrItem(
            id = "ramadan_iftar",
            category = DhikrCategory.RAMADAN,
            title = "دعاء الإفطار في رمضان",
            englishTitle = "Iftar Supplication (Breaking Fast)",
            arabicText = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ.",
            englishTranslation = "Thirst has vanished, the veins are quenched, and the reward is assured, if Allah wills.",
            reference = "رواه أبو داود — يُقال عند غروب الشمس",
            englishReference = "Narrated by Abu Dawud — recited at sunset"
        ),
        DhikrItem(
            id = "ramadan_qadr",
            category = DhikrCategory.RAMADAN,
            title = "دعاء ليلة القدر المأثور",
            englishTitle = "Laylat al-Qadr Supplication",
            arabicText = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.",
            englishTranslation = "O Allah, You are Pardoning and You love to pardon, so pardon me.",
            reference = "رواه الترمذي عن عائشة رضي الله عنها",
            englishReference = "Narrated by At-Tirmidhi on the authority of Aisha",
            repeatTarget = 33
        ),
        DhikrItem(
            id = "ramadan_crescent",
            category = DhikrCategory.RAMADAN,
            title = "دعاء رؤية هلال رمضان والأشهر الهجرية",
            englishTitle = "Sighting the New Crescent Moon",
            arabicText = "اللَّهُ أَكْبَرُ، اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالْأَمْنِ وَالْإِيمَانِ، وَالسَّلَامَةِ وَالْإِسْلَامِ، وَالتَّوْفِيقِ لِمَا تُحِبُّ وَتَرْضَى، رَبُّنَا وَرَبُّكَ اللَّهُ.",
            englishTranslation = "Allah is the Greatest. O Allah, bring this crescent upon us with security, faith, peace, Islam, and success in what You love and are pleased with.",
            reference = "رواه الترمذي والدارمي",
            englishReference = "Narrated by At-Tirmidhi & Ad-Darimi"
        ),
        DhikrItem(
            id = "ramadan_suhoor",
            category = DhikrCategory.RAMADAN,
            title = "ذكر السَّحَر والاستغفار قبل الفجر",
            englishTitle = "Pre-Dawn Suhoor & Istighfar",
            arabicText = "اللَّهُمَّ بَارِكْ لَنَا فِي سَحُورِنَا، وَأَعِنَّا عَلَى صِيَامِ النَّهَارِ وَقِيَامِ اللَّيْلِ، أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ.",
            englishTranslation = "O Allah, bless our Suhoor and aid us in fasting the day and standing in prayer by night; I seek forgiveness from Allah.",
            reference = "من آداب السحور والاستغفار بالأسحار",
            englishReference = "Etiquette of pre-dawn meal and prayer"
        ),
        DhikrItem(
            id = "day_arafah",
            category = DhikrCategory.SACRED_DAYS,
            title = "ذكر يوم عرفة (٩ ذو الحجة)",
            englishTitle = "Day of Arafah Dhikr (9 Dhu al-Hijjah)",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            englishTranslation = "There is no deity worthy of worship except Allah alone, without partner. To Him belongs dominion and praise, and He is capable of all things.",
            reference = "خير الدعاء دعاء يوم عرفة — رواه الترمذي",
            englishReference = "Best supplication on the Day of Arafah — At-Tirmidhi",
            repeatTarget = 100
        ),
        DhikrItem(
            id = "day_dhul_hijjah",
            category = DhikrCategory.SACRED_DAYS,
            title = "تكبيرات العشر الأوائل من ذي الحجة والعيدين",
            englishTitle = "Takbirat of Dhu al-Hijjah & Eid",
            arabicText = "اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، لَا إِلَٰهَ إِلَّا اللَّهُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، وَلِلَّهِ الْحَمْدُ.",
            englishTranslation = "Allah is the Greatest, Allah is the Greatest, Allah is the Greatest; there is no god but Allah, Allah is the Greatest, and to Allah belongs all praise.",
            reference = "سنة التكبير في الأيام المعلومات والمعدودات",
            englishReference = "Prophetic Sunnah during the first ten days & Eid",
            repeatTarget = 10
        ),
        DhikrItem(
            id = "day_ashura",
            category = DhikrCategory.SACRED_DAYS,
            title = "ذكر يوم عاشوراء (١٠ محرم)",
            englishTitle = "Day of Ashura Remembrance (10 Muharram)",
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ، اللَّهُمَّ اجْعَلْ لَنَا مِنْ كُلِّ ضِيقٍ مَخْرَجاً، كَمَا نَجَّيْتَ نَبِيَّكَ مُوسَى وَمَنْ مَعَهُ، وَتَقَبَّلْ صِيَامَ عَاشُورَاءَ كَفَّارَةً لِلسَّنَةِ الْمَاضِيَةِ.",
            englishTranslation = "Sufficient for us is Allah, and He is the best Disposer of affairs. Grant us relief from every hardship just as You saved Prophet Moses.",
            reference = "صيام عاشوراء يُكفّر السنة الماضية — رواه مسلم",
            englishReference = "Fasting Ashura expiates the previous year — Muslim"
        ),
        DhikrItem(
            id = "day_friday",
            category = DhikrCategory.SACRED_DAYS,
            title = "سنن وذكر يوم الجمعة المبارك",
            englishTitle = "Blessed Friday Sunnah & Salawat",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ. (مع قراءة سورة الكهف وتحرّي ساعة الإجابة قبل المغرب)",
            englishTranslation = "O Allah, send prayers upon Muhammad and the family of Muhammad as You sent prayers upon Abraham. Recite Surah Al-Kahf and supplicate before Maghrib.",
            reference = "أكثروا من الصلاة عليَّ يوم الجمعة — رواه أبو داود",
            englishReference = "Increase Salawat on Friday — Abu Dawud",
            repeatTarget = 10
        ),
        DhikrItem(
            id = "day_mawlid",
            category = DhikrCategory.SACRED_DAYS,
            title = "ذكرى المولد النبوي والهجرة",
            englishTitle = "Prophetic Love & Hijrah Remembrance",
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِيناً، وَبِمُحَمَّدٍ ﷺ نَبِيًّا وَرَسُولاً، اللَّهُمَّ أَحْيِنَا عَلَى سُنَّتِهِ وَارْزُقْنَا شَفَاعَتَهُ.",
            englishTranslation = "I am pleased with Allah as my Lord, Islam as my faith, and Muhammad (peace be upon him) as Prophet and Messenger.",
            reference = "ذكر شريف في محبة المصطفى ﷺ",
            englishReference = "Traditional remembrance in devotion to the Prophet"
        ),
        DhikrItem(
            id = "sayyid_istighfar",
            category = DhikrCategory.MORNING_EVENING,
            title = "سيد الاستغفار",
            englishTitle = "Master Supplication for Forgiveness",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            englishTranslation = "O Allah, You are my Lord, there is no deity worthy of worship except You. You created me and I am Your servant... forgive me, for none forgives sins except You.",
            reference = "رواه البخاري",
            englishReference = "Narrated by Al-Bukhari"
        ),
        DhikrItem(
            id = "ayat_kursi_note",
            category = DhikrCategory.MORNING_EVENING,
            title = "حفظ الصباح والمساء (المعوذات والكفاية)",
            englishTitle = "Morning & Evening Protection",
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            englishTranslation = "Sufficient for me is Allah; there is no deity except Him. Upon Him I have relied, and He is the Lord of the Mighty Throne.",
            reference = "من قالها حين يصبح وحين يمسي سبع مرات كفاه الله ما أهمه",
            englishReference = "Recited seven times morning and evening for peace of heart",
            repeatTarget = 7
        )
    )
}
