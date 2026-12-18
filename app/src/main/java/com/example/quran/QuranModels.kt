package com.example.quran

import com.example.data.AppLanguage
import com.squareup.moshi.JsonClass

data class SurahSummary(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val revelationType: String,
    val ayahCount: Int
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishName else arabicName

    fun localizedRevelationType(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) {
            if (revelationType == "مكية") "Makki" else "Madani"
        } else {
            revelationType
        }
}

enum class QuranReciter(
    val id: String,
    val arabicName: String,
    val englishName: String,
    val cdnSlug: String
) {
    ALAFASY("alafasy", "مشاري راشد العفاسي", "Mishary Rashid Alafasy", "ar.alafasy"),
    HUSARY("husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary", "ar.husary"),
    ABDULBASIT("abdulbasit", "عبد الباسط عبد الصمد", "Abdul Basit Abdus Samad", "ar.abdulbasitmurattal"),
    MINSHAWI("minshawi", "محمد صديق المنشاوي", "Mohamed Siddiq El-Minshawi", "ar.minshawi");

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishName else arabicName

    fun audioUrlForSurah(surahNumber: Int): String {
        return "https://cdn.islamic.network/quran/audio-surah/128/$cdnSlug/$surahNumber.mp3"
    }
}

@JsonClass(generateAdapter = true)
data class QuranAyah(
    val numberInSurah: Int,
    val text: String,
    val tafsir: String
)

@JsonClass(generateAdapter = true)
data class CachedSurahPayload(
    val surahNumber: Int,
    val ayahs: List<QuranAyah>
)

data class SurahContent(
    val surah: SurahSummary,
    val ayahs: List<QuranAyah>,
    val isFromCache: Boolean
)

// Retrofit DTOs for api.alquran.cloud
@JsonClass(generateAdapter = true)
data class AlQuranEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranEditionData>
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionData(
    val number: Int,
    val name: String,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val numberInSurah: Int,
    val text: String
)
