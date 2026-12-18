package com.example.quran

import android.content.Context
import com.example.data.AppLanguage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.File
import java.util.concurrent.TimeUnit

private interface AlQuranApiService {
    @GET("surah/{number}/editions/quran-uthmani,{tafsirEdition}")
    suspend fun getSurahWithTafsir(
        @Path("number") surahNumber: Int,
        @Path("tafsirEdition") tafsirEdition: String
    ): AlQuranEditionsResponse
}

class QuranRepository(context: Context) {

    private val cacheDir = File(context.filesDir, "quran_cache").apply { mkdirs() }

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val cachedAdapter = moshi.adapter(CachedSurahPayload::class.java)

    private val api: AlQuranApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }

    suspend fun loadSurah(
        surahNumber: Int,
        language: AppLanguage = AppLanguage.ARABIC
    ): Result<SurahContent> = withContext(Dispatchers.IO) {
        val summary = SurahCatalog.byNumber(surahNumber)
        val edition = if (language == AppLanguage.ENGLISH) "en.sahih" else "ar.muyassar"
        val cacheFile = File(cacheDir, "surah_${surahNumber}_${language.code}.json")

        if (cacheFile.exists()) {
            runCatching {
                val json = cacheFile.readText()
                cachedAdapter.fromJson(json)
            }.getOrNull()?.let { payload ->
                if (payload.ayahs.isNotEmpty()) {
                    return@withContext Result.success(
                        SurahContent(surah = summary, ayahs = payload.ayahs, isFromCache = true)
                    )
                }
            }
        }

        val networkResult = runCatching {
            val response = api.getSurahWithTafsir(surahNumber, edition)
            val editions = response.data
            if (editions.size < 2) error("Missing Quran or Tafsir edition in response")
            val quranAyahs = editions[0].ayahs
            val tafsirAyahs = editions[1].ayahs

            val merged = quranAyahs.mapIndexed { idx, qAyah ->
                val rawText = if (surahNumber != 1 && surahNumber != 9 && idx == 0) {
                    qAyah.text.removePrefix("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ").trim()
                        .removePrefix("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ").trim()
                } else {
                    qAyah.text
                }
                val tafsirText = tafsirAyahs.getOrNull(idx)?.text.orEmpty()
                QuranAyah(
                    numberInSurah = qAyah.numberInSurah,
                    text = rawText,
                    tafsir = tafsirText
                )
            }

            runCatching {
                cacheFile.writeText(
                    cachedAdapter.toJson(CachedSurahPayload(surahNumber = surahNumber, ayahs = merged))
                )
            }

            SurahContent(surah = summary, ayahs = merged, isFromCache = false)
        }

        if (networkResult.isSuccess) {
            return@withContext networkResult
        }

        if (language == AppLanguage.ARABIC) {
            SurahCatalog.bundledOfflineSurahs[surahNumber]?.let { offlineAyahs ->
                return@withContext Result.success(
                    SurahContent(surah = summary, ayahs = offlineAyahs, isFromCache = true)
                )
            }
        } else {
            SurahCatalog.bundledOfflineSurahsEn[surahNumber]?.let { offlineAyahs ->
                return@withContext Result.success(
                    SurahContent(surah = summary, ayahs = offlineAyahs, isFromCache = true)
                )
            }
        }

        Result.failure(
            networkResult.exceptionOrNull()
                ?: IllegalStateException(
                    if (language == AppLanguage.ENGLISH) "Unable to load Surah" else "تعذر تحميل السورة"
                )
        )
    }
}
