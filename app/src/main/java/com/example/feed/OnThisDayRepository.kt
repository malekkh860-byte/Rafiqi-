package com.example.feed

import android.content.Context
import com.example.data.AppLanguage
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class WikiOnThisDayResponse(
    val events: List<WikiOnThisDayEvent> = emptyList()
)

@JsonClass(generateAdapter = true)
data class WikiOnThisDayEvent(
    val text: String = "",
    val year: Int? = null
)

data class HistoricalDayEvent(
    val year: Int,
    val title: String
)

private interface WikipediaFeedApi {
    @Headers("User-Agent: RafeeqiSyrianCompanion/1.0 (Android)")
    @GET("api/rest_v1/feed/onthisday/events/{month}/{day}")
    suspend fun getOnThisDayEvents(
        @Path("month") month: String,
        @Path("day") day: String
    ): WikiOnThisDayResponse
}

class OnThisDayRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val responseAdapter = moshi.adapter(WikiOnThisDayResponse::class.java)

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val arApi: WikipediaFeedApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://ar.wikipedia.org/")
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikipediaFeedApi::class.java)
    }

    private val enApi: WikipediaFeedApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://en.wikipedia.org/")
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikipediaFeedApi::class.java)
    }

    suspend fun loadEventsForDate(
        month: Int,
        day: Int,
        forceRefresh: Boolean = false,
        language: AppLanguage = AppLanguage.ARABIC
    ): Result<List<HistoricalDayEvent>> = withContext(Dispatchers.IO) {
        val mm = String.format(Locale.US, "%02d", month.coerceIn(1, 12))
        val dd = String.format(Locale.US, "%02d", day.coerceIn(1, 31))
        val cacheFile = File(context.filesDir, "onthisday_${language.code}_${mm}_${dd}.json")

        if (!forceRefresh && cacheFile.exists()) {
            runCatching {
                val cached = responseAdapter.fromJson(cacheFile.readText(Charsets.UTF_8))
                if (cached != null && cached.events.isNotEmpty()) {
                    return@withContext Result.success(mapEvents(cached.events))
                }
            }
        }

        return@withContext runCatching {
            val api = if (language == AppLanguage.ENGLISH) enApi else arApi
            val response = api.getOnThisDayEvents(mm, dd)
            if (response.events.isNotEmpty()) {
                runCatching { cacheFile.writeText(responseAdapter.toJson(response), Charsets.UTF_8) }
            }
            mapEvents(response.events)
        }
    }

    private fun mapEvents(raw: List<WikiOnThisDayEvent>): List<HistoricalDayEvent> {
        return raw
            .filter { it.text.isNotBlank() && it.year != null }
            .sortedByDescending { it.year ?: 0 }
            .take(8)
            .map { HistoricalDayEvent(year = it.year ?: 0, title = it.text.trim()) }
    }
}
