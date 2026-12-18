package com.example.calendar

import com.example.data.AppLanguage

enum class SyrianGovernorate(
    val arabicName: String,
    val englishName: String,
    val latitude: Double,
    val longitude: Double
) {
    DAMASCUS("دمشق", "Damascus", 33.5138, 36.2765),
    RIF_DIMASHQ("ريف دمشق", "Rif Dimashq", 33.5167, 36.4000),
    ALEPPO("حلب", "Aleppo", 36.2021, 37.1343),
    HOMS("حمص", "Homs", 34.7324, 36.7137),
    HAMA("حماة", "Hama", 35.1318, 36.7578),
    LATAKIA("اللاذقية", "Latakia", 35.5317, 35.7901),
    TARTUS("طرطوس", "Tartus", 34.8959, 35.8867),
    IDLIB("إدلب", "Idlib", 35.9306, 36.6339),
    DARAA("درعا", "Daraa", 32.6189, 36.1021),
    AS_SUWAYDA("السويداء", "As-Suwayda", 32.7089, 36.5695),
    QUNEITRA("القنيطرة", "Quneitra", 33.1259, 35.8246),
    DEIR_EZ_ZOR("دير الزور", "Deir ez-Zor", 35.3359, 40.1408),
    RAQQA("الرقة", "Raqqa", 35.9594, 39.0095),
    AL_HASAKAH("الحسكة", "Al-Hasakah", 36.5072, 40.7485);

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishName else arabicName
}

enum class NumeralStyle {
    EASTERN_ARABIC,
    WESTERN_ARABIC
}

enum class WeekStartDay(
    val arabicName: String,
    val englishName: String,
    val calendarDayConst: Int
) {
    SATURDAY("السبت", "Saturday", java.util.Calendar.SATURDAY),
    SUNDAY("الأحد", "Sunday", java.util.Calendar.SUNDAY),
    MONDAY("الإثنين", "Monday", java.util.Calendar.MONDAY);

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishName else arabicName
}

enum class OccasionCategory {
    OFFICIAL_HOLIDAY,
    RELIGIOUS,
    HERITAGE_SEASON
}

data class GregorianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..30
    val monthName: String
)

data class MoonPhaseInfo(
    val name: String,
    val illuminationPercent: Int,
    val lunarAgeDays: Double
)

data class SyrianOccasion(
    val title: String,
    val isOfficialHoliday: Boolean,
    val category: OccasionCategory
)

data class PrayerTimeSlot(
    val id: String,
    val arabicName: String,
    val formattedTime: String,
    val minutesFromMidnight: Int
)

data class PrayerTimes(
    val slots: List<PrayerTimeSlot>,
    val nextPrayerId: String?
)

data class SyrianProverb(
    val text: String,
    val attribution: String
)

data class DayAlmanacInfo(
    val gregorian: GregorianDate,
    val hijri: HijriDate,
    val dayOfWeekIndex: Int, // 1=Sunday .. 7=Saturday (Calendar constants)
    val dayOfWeekName: String,
    val syriacMonthName: String,
    val syriacSeasonName: String,
    val syriacSeasonNote: String,
    val moonPhase: MoonPhaseInfo,
    val occasions: List<SyrianOccasion>,
    val proverb: SyrianProverb,
    val isFriday: Boolean,
    val isOfficialHoliday: Boolean,
    val prayerTimes: PrayerTimes
)

data class CalendarMonthCell(
    val gregorian: GregorianDate,
    val hijri: HijriDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isFriday: Boolean,
    val isOfficialHoliday: Boolean,
    val hasOccasion: Boolean,
    val occasionTitle: String?
)
