package com.example.calendar

import com.example.data.AppLanguage
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.roundToInt

object SyrianCalendarEngine {

    val syriacMonths = listOf(
        "كانون الثاني",
        "شباط",
        "آذار",
        "نيسان",
        "أيار",
        "حزيران",
        "تموز",
        "آب",
        "أيلول",
        "تشرين الأول",
        "تشرين الثاني",
        "كانون الأول"
    )

    val syriacMonthsEn = listOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December"
    )

    fun localizedSyriacMonth(month: Int, language: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (language == AppLanguage.ENGLISH) syriacMonthsEn[idx] else syriacMonths[idx]
    }

    val hijriMonths = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    val hijriMonthsEn = listOf(
        "Muharram",
        "Safar",
        "Rabi' al-Awwal",
        "Rabi' al-Thani",
        "Jumada al-Ula",
        "Jumada al-Akhirah",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhu al-Qi'dah",
        "Dhu al-Hijjah"
    )

    fun localizedHijriMonth(month: Int, language: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (language == AppLanguage.ENGLISH) hijriMonthsEn[idx] else hijriMonths[idx]
    }

    private val dayNamesByCalendarConst = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    private val dayNamesEnByCalendarConst = mapOf(
        Calendar.SUNDAY to "Sunday",
        Calendar.MONDAY to "Monday",
        Calendar.TUESDAY to "Tuesday",
        Calendar.WEDNESDAY to "Wednesday",
        Calendar.THURSDAY to "Thursday",
        Calendar.FRIDAY to "Friday",
        Calendar.SATURDAY to "Saturday"
    )

    private val shortDayNamesByCalendarConst = mapOf(
        Calendar.SUNDAY to "أحد",
        Calendar.MONDAY to "إثنين",
        Calendar.TUESDAY to "ثلاثاء",
        Calendar.WEDNESDAY to "أربعاء",
        Calendar.THURSDAY to "خميس",
        Calendar.FRIDAY to "جمعة",
        Calendar.SATURDAY to "سبت"
    )

    private val shortDayNamesEnByCalendarConst = mapOf(
        Calendar.SUNDAY to "Sun",
        Calendar.MONDAY to "Mon",
        Calendar.TUESDAY to "Tue",
        Calendar.WEDNESDAY to "Wed",
        Calendar.THURSDAY to "Thu",
        Calendar.FRIDAY to "Fri",
        Calendar.SATURDAY to "Sat"
    )

    private val syrianProverbs = listOf(
        SyrianProverb("دمشقُ يا كنزَ أحلامي ومروحتي، أشكو العروبةَ أم أشكو لكِ العربا", "نزار قباني"),
        SyrianProverb("الجارُ قبل الدار، والرفيقُ قبل الطريق", "مثل شامي مأثور"),
        SyrianProverb("على قدّ بساطك مدّ رجليك", "مثل شعبي سوري"),
        SyrianProverb("يا رايح كتر من الفضايح، ولا تقطع حبل المودة", "حكمة شعبية شامية"),
        SyrianProverb("الباب اللي بيجيك منو الريح، سدّو واستريح", "مثل شامي قديم"),
        SyrianProverb("من عاشر القوم أربعين يوماً صار منهم", "حكمة عربية أصيلة"),
        SyrianProverb("إيد وحدة ما بتصفق", "مثل شعبي سوري"),
        SyrianProverb("سبع صنايع والبخت ضايع", "مثل شامي تراثي"),
        SyrianProverb("الدنيا قايمة قاعدة بالصبر والكلمة الطيبة", "حكمة شامية"),
        SyrianProverb("من جدّ وجد، ومن زرع حصد", "حكمة مأثورة"),
        SyrianProverb("آذار الهدار فيه الزلازل والأمطار", "من أمثال المواسم السورية"),
        SyrianProverb("خبي قرشك الأبيض ليومك الأسود", "مثل شعبي سوري"),
        SyrianProverb("العتب على قدر المحبة", "مثل شامي أصيل"),
        SyrianProverb("ما حكّ جلدك مثل ظفرك، فتولَّ أنت جميع أمرك", "الإمام الشافعي"),
        SyrianProverb("كل ديك على مزبلتو صيّاح", "مثل شعبي سوري"),
        SyrianProverb("اليوم خمر وغداً أمر، والعاقل من اتّعظ بوقته", "حكمة تراثية"),
        SyrianProverb("الصديق وقت الضيق", "مثل عربي مأثور"),
        SyrianProverb("لا تؤجّل عمل اليوم إلى الغد", "حكمة يومية"),
        SyrianProverb("اللي بيتو من قزاز ما يرمي الناس بالحجار", "مثل شامي قديم"),
        SyrianProverb("نيسان يحيي الإنسان بأمطاره ونسائمه", "من أمثال بلاد الشام"),
        SyrianProverb("حلب الشهباء منارةُ الفن والموشحات والقدود", "من تراث الشام"),
        SyrianProverb("قاسيون حارس دمشق، وبردى شريانها النابض بالياسمين", "من وصف دمشق"),
        SyrianProverb("التدبير نصف المعيشة", "حكمة مأثورة"),
        SyrianProverb("لسانك حصانك إن صنته صانك", "حكمة عربية"),
        SyrianProverb("ربّ أخٍ لك لم تلده أمك", "مثل عربي أصيل"),
        SyrianProverb("تشرين الثاني آخر الخريف وبداية البرد اللطيف", "من تقويم الفلاح السوري"),
        SyrianProverb("تموز تنشف فيه الميّ بالقدوز", "من أمثال الصيف الشامي"),
        SyrianProverb("آب اللهّاب يطيب فيه العنب والتين", "من أمثال بلاد الشام"),
        SyrianProverb("أيلول طرفو بالشتي مبلول", "من أمثال الخريف السوري"),
        SyrianProverb("شباط ما عليه رباط، يوم شمس ويوم أمطار", "من أمثال الشتاء الشامي"),
        SyrianProverb("البركة في البكور", "حكمة يومية"),
        SyrianProverb("الوقت كالسيف إن لم تقطعه قطعك", "حكمة مأثورة"),
        SyrianProverb("قلّي من تعاشر، أقلّك من أنت", "مثل مأثور"),
        SyrianProverb("كثرة الطق بتفك اللحام، والصبر مفتاح الفرج", "مثل شعبي سوري"),
        SyrianProverb("من تواضع لله رفعه", "حكمة أصيلة"),
        SyrianProverb("الرضا باليسير يجلب الكثير", "حكمة شامية"),
        SyrianProverb("في الساحل السوري يتعانق البحر والزيتون والسنديان", "من جغرافية سوريا"),
        SyrianProverb("تدمر عروس الصحراء الشامية وشاهدة الحضارة", "من تاريخ سوريا")
    )

    private val syrianProverbsEn = listOf(
        SyrianProverb("Damascus, treasure of my dreams and balm of my heart", "Nizar Qabbani"),
        SyrianProverb("Choose your neighbor before your house, and your companion before the road", "Levantine Proverb"),
        SyrianProverb("Stretch your legs according to the length of your rug", "Syrian Folk Proverb"),
        SyrianProverb("Never sever the cord of affection when parting ways", "Damascene Wisdom"),
        SyrianProverb("Close the door that brings only draft, and rest in peace", "Old Damascene Saying"),
        SyrianProverb("Keep company with people forty days and you become like them", "Classical Arabic Proverb"),
        SyrianProverb("One hand alone cannot clap", "Syrian Folk Proverb"),
        SyrianProverb("Master of seven trades, yet luck may wander", "Heritage Damascene Saying"),
        SyrianProverb("Patience and a kind word hold the world together", "Levantine Wisdom"),
        SyrianProverb("Whoever strives succeeds, and whoever sows reaps", "Traditional Maxim"),
        SyrianProverb("Thunderous March brings late rains and shifting winds", "Syrian Seasonal Almanac"),
        SyrianProverb("Save your white coin for a rainy day", "Syrian Folk Proverb"),
        SyrianProverb("Reproach matches the depth of affection", "Damascene Proverb"),
        SyrianProverb("None tends to your task better than your own hands", "Imam Al-Shafi'i"),
        SyrianProverb("Every rooster crows loudest on its own doorstep", "Syrian Folk Proverb"),
        SyrianProverb("Today passes and tomorrow calls; the wise learn from time", "Heritage Saying"),
        SyrianProverb("A true friend shines in times of hardship", "Arabic Proverb"),
        SyrianProverb("Never postpone today's good work until tomorrow", "Daily Wisdom"),
        SyrianProverb("People in glass houses should not throw stones", "Old Damascene Saying"),
        SyrianProverb("April revives the soul with gentle rain and blossoms", "Levantine Almanac"),
        SyrianProverb("Aleppo the Grey-White is a beacon of music, Muwashshah, and Qudud", "Syrian Heritage"),
        SyrianProverb("Mount Qasioun watches over Damascus, while Barada nourishes its jasmine", "Damascus Lore"),
        SyrianProverb("Wise management is half of livelihood", "Traditional Wisdom"),
        SyrianProverb("Your tongue is your steed; guard it and it will guard you", "Arabic Proverb"),
        SyrianProverb("A loyal brother may be bound by heart rather than birth", "Classical Proverb"),
        SyrianProverb("November closes autumn and welcomes crisp winter air", "Syrian Farmer Almanac"),
        SyrianProverb("July heat dries the stream down to the earthen jar", "Levantine Summer Lore"),
        SyrianProverb("Fiery August ripens the sweet figs and grapes", "Levantine Proverb"),
        SyrianProverb("September carries the first edge of autumn rain", "Syrian Autumn Lore"),
        SyrianProverb("February is unpredictable: a day of sun, a day of showers", "Syrian Winter Saying"),
        SyrianProverb("Blessing lies in rising early", "Daily Wisdom"),
        SyrianProverb("Time is a sword: if you do not cut it, it cuts you", "Classical Maxim"),
        SyrianProverb("Tell me whom you befriend, and I will tell you who you are", "Classic Proverb"),
        SyrianProverb("Steady effort softens iron, and patience is the key to relief", "Syrian Folk Saying"),
        SyrianProverb("Whoever humbles himself for God, God elevates him", "Prophetic Wisdom"),
        SyrianProverb("Contentment with little opens the door to abundance", "Damascene Wisdom"),
        SyrianProverb("On the Syrian coast, the sea embraces olive groves and oak hills", "Syrian Geography"),
        SyrianProverb("Palmyra stands as the bride of the Syrian desert and witness of ages", "Syrian History")
    )

    fun todayGregorian(): GregorianDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Damascus"))
        return GregorianDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun addDays(date: GregorianDate, days: Int): GregorianDate {
        val jdn = gregorianToJdn(date.year, date.month, date.day) + days
        return jdnToGregorian(jdn)
    }

    fun daysInGregorianMonth(year: Int, month: Int): Int {
        val cal = GregorianCalendar(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun daysInHijriMonth(year: Int, month: Int): Int {
        return when {
            month % 2 == 1 -> 30
            month == 12 && isHijriLeapYear(year) -> 30
            else -> 29
        }
    }

    fun isHijriLeapYear(year: Int): Boolean {
        return ((11 * year + 14) % 30) < 11
    }

    fun dayOfWeekConst(date: GregorianDate): Int {
        val cal = GregorianCalendar(date.year, date.month - 1, date.day)
        return cal.get(Calendar.DAY_OF_WEEK)
    }

    fun orderedWeekDays(
        startDay: WeekStartDay,
        language: AppLanguage = AppLanguage.ARABIC
    ): List<Pair<Int, String>> {
        val order = listOf(
            Calendar.SATURDAY,
            Calendar.SUNDAY,
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY
        )
        val startIdx = order.indexOf(startDay.calendarDayConst).coerceAtLeast(0)
        val rotated = order.drop(startIdx) + order.take(startIdx)
        val map = if (language == AppLanguage.ENGLISH) shortDayNamesEnByCalendarConst else shortDayNamesByCalendarConst
        return rotated.map { it to (map[it] ?: "") }
    }

    fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): GregorianDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return GregorianDate(year, month, day)
    }

    fun gregorianToHijri(
        date: GregorianDate,
        offsetDays: Int = 0,
        language: AppLanguage = AppLanguage.ARABIC
    ): HijriDate {
        val jdn = gregorianToJdn(date.year, date.month, date.day) + offsetDays
        return jdnToHijri(jdn, language)
    }

    fun hijriToGregorian(hijriYear: Int, hijriMonth: Int, hijriDay: Int, offsetDays: Int = 0): GregorianDate {
        val jdn = hijriToJdn(hijriYear, hijriMonth, hijriDay) - offsetDays
        return jdnToGregorian(jdn)
    }

    fun jdnToHijri(jdn: Int, language: AppLanguage = AppLanguage.ARABIC): HijriDate {
        val l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val month = ((24 * l3) / 709).coerceIn(1, 12)
        val day = (l3 - (709 * month) / 24).coerceIn(1, 30)
        val year = 30 * n + j - 30
        return HijriDate(year, month, day, localizedHijriMonth(month, language))
    }

    fun hijriToJdn(year: Int, month: Int, day: Int): Int {
        return ((11 * year + 3) / 30) + 354 * year + 30 * month - ((month - 1) / 2) + day + 1948440 - 385
    }

    fun getSyriacSeason(
        date: GregorianDate,
        language: AppLanguage = AppLanguage.ARABIC
    ): Pair<String, String> {
        val md = date.month * 100 + date.day
        if (language == AppLanguage.ENGLISH) {
            return when {
                md >= 1222 || md <= 130 -> "Al-Marba'aniyah (40 Days of Winter)" to "Peak Levantine winter cold and steady seasonal rains"
                md in 131..212 -> "Sa'd al-Dhabih" to "Start of the 50-day chill: crisp late-January cold across Bilad al-Sham"
                md in 213..225 -> "Sa'd Bula'" to "The earth absorbs the rains and fertile soil deepens"
                md in 226..310 -> "Sa'd al-Su'ud" to "Sap rises in branches and almond blossoms open in the Damascus Ghouta"
                md in 311..323 -> "Sa'd al-Khabaya" to "Spring breezes stir and wildflowers dot the Levantine hills"
                md in 324..520 -> "Levantine Spring" to "Damascus jasmine blooms amidst mild, fragrant breezes"
                md in 521..620 -> "Early Summer" to "Warm sunshine as Syrian cherries and apricots begin to ripen"
                md in 621..831 -> "High Summer" to "Season of sweet figs, grapes, and evening courtyard gatherings"
                md in 901..1130 -> "Autumn Harvest" to "Olive and pomegranate harvest as cool evening breezes return"
                else -> "Early Winter" to "First winter showers and crisp evening air"
            }
        }
        return when {
            md >= 1222 || md <= 130 -> "المربعانية" to "ذروة البرد الشتوي وأربعينية المطر والدفء في الديار الشامية"
            md in 131..212 -> "سعد الذابح" to "بداية الخمسينية: برد قارس يذكّر بطقس أواخر كانون"
            md in 213..225 -> "سعد بلع" to "الأرض تبلع المطر وتبدأ التربة بالارتواء"
            md in 226..310 -> "سعد السعود" to "يدور الماء في العود وتتفتح براعم اللوز والمشمش في غوطة دمشق"
            md in 311..323 -> "سعد الخبايا وأيام العجوز" to "تنشط الرياح الربيعية وتظهر الأزهار البرية"
            md in 324..520 -> "الربيع الشامي" to "موسم تفتح الياسمين الدمشقي واعتدال النسائم"
            md in 521..620 -> "بداية القيظ" to "دفء مبكر وبشائر نضوج الكرز والمشمش الشامي"
            md in 621..831 -> "الصيف وجمرة القيظ" to "موسم التين والعنب والسهرات الشامية في الساحات والياسمين"
            md in 901..1130 -> "تشرينيات الخريف" to "موسم قطاف الزيتون والرمان وتلطف الأجواء المسائية"
            else -> "بواكير الشتاء" to "استقبال الأمطار الأولى وبداية ليالي البرد اللطيف"
        }
    }

    fun getMoonPhase(
        date: GregorianDate,
        language: AppLanguage = AppLanguage.ARABIC
    ): MoonPhaseInfo {
        val jdn = gregorianToJdn(date.year, date.month, date.day).toDouble()
        val synodicMonth = 29.53058867
        val daysSinceKnownNewMoon = jdn - 2451550.1
        val age = ((daysSinceKnownNewMoon % synodicMonth) + synodicMonth) % synodicMonth
        val phaseRatio = age / synodicMonth
        val illumination = ((1.0 - cos(2.0 * Math.PI * phaseRatio)) / 2.0 * 100.0).roundToInt().coerceIn(0, 100)

        val name = if (language == AppLanguage.ENGLISH) {
            when {
                age < 1.8 -> "New Moon"
                age < 6.4 -> "Waxing Crescent"
                age < 8.4 -> "First Quarter"
                age < 13.8 -> "Waxing Gibbous"
                age < 16.0 -> "Full Moon"
                age < 21.2 -> "Waning Gibbous"
                age < 23.2 -> "Last Quarter"
                age < 27.8 -> "Waning Crescent"
                else -> "New Moon"
            }
        } else {
            when {
                age < 1.8 -> "محاق"
                age < 6.4 -> "هلال متزايد"
                age < 8.4 -> "تربيع أول"
                age < 13.8 -> "أحدب متزايد"
                age < 16.0 -> "بدر مكتمل"
                age < 21.2 -> "أحدب متناقص"
                age < 23.2 -> "تربيع ثانٍ"
                age < 27.8 -> "هلال متناقص"
                else -> "محاق"
            }
        }
        return MoonPhaseInfo(name = name, illuminationPercent = illumination, lunarAgeDays = age)
    }

    fun getOccasions(
        gregorian: GregorianDate,
        hijri: HijriDate,
        language: AppLanguage = AppLanguage.ARABIC
    ): List<SyrianOccasion> {
        val list = mutableListOf<SyrianOccasion>()
        val en = language == AppLanguage.ENGLISH

        when (gregorian.month to gregorian.day) {
            1 to 1 -> list.add(SyrianOccasion(if (en) "New Year's Day" else "رأس السنة الميلادية", true, OccasionCategory.OFFICIAL_HOLIDAY))
            1 to 7 -> list.add(SyrianOccasion(if (en) "Eastern Orthodox Christmas" else "عيد الميلاد المجيد (التقويم الشرقي)", false, OccasionCategory.RELIGIOUS))
            3 to 8 -> list.add(SyrianOccasion(if (en) "International Women's Day" else "يوم المرأة العالمي", false, OccasionCategory.HERITAGE_SEASON))
            3 to 21 -> {
                list.add(SyrianOccasion(if (en) "Mother's Day & Nowruz" else "عيد الأم وعيد النوروز", true, OccasionCategory.OFFICIAL_HOLIDAY))
                list.add(SyrianOccasion(if (en) "Vernal Equinox (Start of Spring)" else "بداية فصل الربيع فلكياً", false, OccasionCategory.HERITAGE_SEASON))
            }
            4 to 17 -> list.add(SyrianOccasion(if (en) "Syrian Evacuation Day" else "عيد الجلاء الوطني في سوريا", true, OccasionCategory.OFFICIAL_HOLIDAY))
            5 to 1 -> list.add(SyrianOccasion(if (en) "International Workers' Day" else "عيد العمال العالمي", true, OccasionCategory.OFFICIAL_HOLIDAY))
            5 to 6 -> list.add(SyrianOccasion(if (en) "Martyrs' Day" else "عيد الشهداء", true, OccasionCategory.OFFICIAL_HOLIDAY))
            6 to 21 -> list.add(SyrianOccasion(if (en) "Summer Solstice" else "الانقلاب الصيفي وبداية الصيف", false, OccasionCategory.HERITAGE_SEASON))
            9 to 22 -> list.add(SyrianOccasion(if (en) "Autumn Equinox" else "الاعتدال الخريفي", false, OccasionCategory.HERITAGE_SEASON))
            12 to 22 -> list.add(SyrianOccasion(if (en) "Winter Solstice (Al-Marba'aniyah)" else "دخول المربعانية وبداية الشتاء", false, OccasionCategory.HERITAGE_SEASON))
            12 to 25 -> list.add(SyrianOccasion(if (en) "Christmas Day" else "عيد الميلاد المجيد", true, OccasionCategory.OFFICIAL_HOLIDAY))
        }

        when (hijri.month to hijri.day) {
            1 to 1 -> list.add(SyrianOccasion(if (en) "Islamic New Year" else "رأس السنة الهجرية", true, OccasionCategory.OFFICIAL_HOLIDAY))
            1 to 10 -> list.add(SyrianOccasion(if (en) "Day of Ashura" else "يوم عاشوراء", false, OccasionCategory.RELIGIOUS))
            3 to 12 -> list.add(SyrianOccasion(if (en) "Prophet's Birthday (Al-Mawlid)" else "المولد النبوي الشريف", true, OccasionCategory.OFFICIAL_HOLIDAY))
            7 to 27 -> list.add(SyrianOccasion(if (en) "Al-Isra' wal-Mi'raj" else "ذكرى الإسراء والمعراج", false, OccasionCategory.RELIGIOUS))
            9 to 1 -> list.add(SyrianOccasion(if (en) "First Day of Ramadan" else "غرة شهر رمضان المبارك", false, OccasionCategory.RELIGIOUS))
            9 to 27 -> list.add(SyrianOccasion(if (en) "Laylat al-Qadr" else "ليلة القدر المباركة", false, OccasionCategory.RELIGIOUS))
            10 to 1 -> list.add(SyrianOccasion(if (en) "Eid al-Fitr (Day 1)" else "أول أيام عيد الفطر السعيد", true, OccasionCategory.OFFICIAL_HOLIDAY))
            10 to 2 -> list.add(SyrianOccasion(if (en) "Eid al-Fitr (Day 2)" else "ثاني أيام عيد الفطر السعيد", true, OccasionCategory.OFFICIAL_HOLIDAY))
            10 to 3 -> list.add(SyrianOccasion(if (en) "Eid al-Fitr (Day 3)" else "ثالث أيام عيد الفطر السعيد", true, OccasionCategory.OFFICIAL_HOLIDAY))
            12 to 9 -> list.add(SyrianOccasion(if (en) "Day of Arafah" else "وقفة يوم عرفة", false, OccasionCategory.RELIGIOUS))
            12 to 10 -> list.add(SyrianOccasion(if (en) "Eid al-Adha (Day 1)" else "أول أيام عيد الأضحى المبارك", true, OccasionCategory.OFFICIAL_HOLIDAY))
            12 to 11 -> list.add(SyrianOccasion(if (en) "Eid al-Adha (Day 2)" else "ثاني أيام عيد الأضحى المبارك", true, OccasionCategory.OFFICIAL_HOLIDAY))
            12 to 12 -> list.add(SyrianOccasion(if (en) "Eid al-Adha (Day 3)" else "ثالث أيام عيد الأضحى المبارك", true, OccasionCategory.OFFICIAL_HOLIDAY))
            12 to 13 -> list.add(SyrianOccasion(if (en) "Eid al-Adha (Day 4)" else "رابع أيام عيد الأضحى المبارك", true, OccasionCategory.OFFICIAL_HOLIDAY))
        }

        return list
    }

    fun getDayAlmanac(
        date: GregorianDate,
        governorate: SyrianGovernorate,
        hijriOffsetDays: Int,
        includeCurrentPrayerHighlight: Boolean,
        language: AppLanguage = AppLanguage.ARABIC
    ): DayAlmanacInfo {
        val hijri = gregorianToHijri(date, hijriOffsetDays, language)
        val dow = dayOfWeekConst(date)
        val dowName = if (language == AppLanguage.ENGLISH) {
            dayNamesEnByCalendarConst[dow] ?: ""
        } else {
            dayNamesByCalendarConst[dow] ?: ""
        }
        val syriacMonth = localizedSyriacMonth(date.month, language)
        val (seasonName, seasonNote) = getSyriacSeason(date, language)
        val moon = getMoonPhase(date, language)
        val occasions = getOccasions(date, hijri, language)
        val isFriday = dow == Calendar.FRIDAY
        val isHoliday = occasions.any { it.isOfficialHoliday }

        val cal = GregorianCalendar(date.year, date.month - 1, date.day)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val proverbsList = if (language == AppLanguage.ENGLISH) syrianProverbsEn else syrianProverbs
        val proverb = proverbsList[(dayOfYear - 1) % proverbsList.size]

        val currentMin = if (includeCurrentPrayerHighlight) PrayerTimesCalculator.currentSyriaMinutesOfDay() else null
        val prayerTimes = PrayerTimesCalculator.calculate(date, governorate, currentMin, language)

        return DayAlmanacInfo(
            gregorian = date,
            hijri = hijri,
            dayOfWeekIndex = dow,
            dayOfWeekName = dowName,
            syriacMonthName = syriacMonth,
            syriacSeasonName = seasonName,
            syriacSeasonNote = seasonNote,
            moonPhase = moon,
            occasions = occasions,
            proverb = proverb,
            isFriday = isFriday,
            isOfficialHoliday = isHoliday,
            prayerTimes = prayerTimes
        )
    }

    fun buildMonthGrid(
        year: Int,
        month: Int,
        hijriOffsetDays: Int,
        weekStartDay: WeekStartDay,
        language: AppLanguage = AppLanguage.ARABIC
    ): List<CalendarMonthCell> {
        val today = todayGregorian()
        val firstOfMonth = GregorianDate(year, month, 1)
        val firstDow = dayOfWeekConst(firstOfMonth)
        val weekOrder = orderedWeekDays(weekStartDay, language).map { it.first }
        val leadingDays = weekOrder.indexOf(firstDow).coerceAtLeast(0)

        val totalCells = 42
        val startDate = addDays(firstOfMonth, -leadingDays)

        return (0 until totalCells).map { offset ->
            val gDate = addDays(startDate, offset)
            val hDate = gregorianToHijri(gDate, hijriOffsetDays, language)
            val dow = dayOfWeekConst(gDate)
            val occasions = getOccasions(gDate, hDate, language)
            CalendarMonthCell(
                gregorian = gDate,
                hijri = hDate,
                isCurrentMonth = (gDate.year == year && gDate.month == month),
                isToday = (gDate == today),
                isFriday = (dow == Calendar.FRIDAY),
                isOfficialHoliday = occasions.any { it.isOfficialHoliday },
                hasOccasion = occasions.isNotEmpty(),
                occasionTitle = occasions.firstOrNull()?.title
            )
        }
    }

    fun getMonthOccasions(
        year: Int,
        month: Int,
        hijriOffsetDays: Int,
        language: AppLanguage = AppLanguage.ARABIC
    ): List<Pair<GregorianDate, SyrianOccasion>> {
        val maxDay = daysInGregorianMonth(year, month)
        val result = mutableListOf<Pair<GregorianDate, SyrianOccasion>>()
        for (d in 1..maxDay) {
            val gDate = GregorianDate(year, month, d)
            val hDate = gregorianToHijri(gDate, hijriOffsetDays, language)
            val occasions = getOccasions(gDate, hDate, language)
            occasions.forEach { result.add(gDate to it) }
        }
        return result
    }

    fun formatDigits(value: Int, style: NumeralStyle): String = formatDigits(value.toString(), style)

    fun formatDigits(text: String, style: NumeralStyle): String {
        if (style == NumeralStyle.WESTERN_ARABIC) return text
        val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(eastern[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
