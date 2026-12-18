package com.example.weather

import android.content.Context
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: OpenMeteoCurrent? = null,
    val daily: OpenMeteoDaily? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDaily(
    val time: List<String> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int> = emptyList(),
    @Json(name = "temperature_2m_max") val tempMax: List<Double> = emptyList(),
    @Json(name = "temperature_2m_min") val tempMin: List<Double> = emptyList(),
    @Json(name = "precipitation_probability_max") val precipProb: List<Int?> = emptyList()
)

data class DailyWeatherDay(
    val isoDate: String,
    val weatherCode: Int,
    val maxTempC: Int,
    val minTempC: Int,
    val precipPercent: Int
)

data class CityWeatherReport(
    val cityNameAr: String,
    val currentTempC: Int,
    val feelsLikeC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val currentCode: Int,
    val forecastDays: List<DailyWeatherDay>
)

private interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("forecast_days") forecastDays: Int = 16,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

class WeatherRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val responseAdapter = moshi.adapter(OpenMeteoResponse::class.java)

    private val api: OpenMeteoApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    suspend fun loadForecast(
        cityKey: String,
        cityNameAr: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): Result<CityWeatherReport> = withContext(Dispatchers.IO) {
        val safeKey = cityKey.replace(Regex("[^A-Za-z0-9_]"), "_")
        val cacheFile = File(context.filesDir, "weather_${safeKey}.json")

        if (!forceRefresh && cacheFile.exists()) {
            val ageMs = System.currentTimeMillis() - cacheFile.lastModified()
            if (ageMs < 30 * 60 * 1000L) {
                runCatching {
                    val cached = responseAdapter.fromJson(cacheFile.readText(Charsets.UTF_8))
                    if (cached != null) return@withContext Result.success(mapReport(cityNameAr, cached))
                }
            }
        }

        val networkResult = runCatching {
            val resp = api.getForecast(latitude = latitude, longitude = longitude)
            runCatching { cacheFile.writeText(responseAdapter.toJson(resp), Charsets.UTF_8) }
            mapReport(cityNameAr, resp)
        }

        if (networkResult.isSuccess) return@withContext networkResult

        if (cacheFile.exists()) {
            runCatching {
                val fallback = responseAdapter.fromJson(cacheFile.readText(Charsets.UTF_8))
                if (fallback != null) return@withContext Result.success(mapReport(cityNameAr, fallback))
            }
        }

        return@withContext networkResult
    }

    private fun mapReport(cityNameAr: String, resp: OpenMeteoResponse): CityWeatherReport {
        val cur = resp.current ?: OpenMeteoCurrent()
        val daily = resp.daily ?: OpenMeteoDaily()
        val count = daily.time.size
        val days = (0 until count).map { idx ->
            DailyWeatherDay(
                isoDate = daily.time[idx],
                weatherCode = daily.weatherCode.getOrElse(idx) { 0 },
                maxTempC = daily.tempMax.getOrElse(idx) { 0.0 }.roundToInt(),
                minTempC = daily.tempMin.getOrElse(idx) { 0.0 }.roundToInt(),
                precipPercent = daily.precipProb.getOrNull(idx) ?: 0
            )
        }
        return CityWeatherReport(
            cityNameAr = cityNameAr,
            currentTempC = cur.temperature2m.roundToInt(),
            feelsLikeC = cur.apparentTemperature.roundToInt(),
            humidityPercent = cur.relativeHumidity2m,
            windKmh = cur.windSpeed10m.roundToInt(),
            currentCode = cur.weatherCode,
            forecastDays = days
        )
    }

    companion object {
        fun describeWmoCode(code: Int, english: Boolean = false): String = when (code) {
            0 -> if (english) "Clear sky" else "سماء صافية"
            1, 2 -> if (english) "Partly cloudy" else "غائم جزئياً"
            3 -> if (english) "Overcast" else "غائم كلياً"
            45, 48 -> if (english) "Foggy" else "ضباب"
            51, 53, 55, 56, 57 -> if (english) "Drizzle" else "رذاذ خفيف"
            61, 63, 65, 66, 67 -> if (english) "Rain" else "أمطار"
            71, 73, 75, 77 -> if (english) "Snowfall" else "ثلوج"
            80, 81, 82 -> if (english) "Rain showers" else "زخات مطرية"
            85, 86 -> if (english) "Snow showers" else "زخات ثلجية"
            95, 96, 99 -> if (english) "Thunderstorm" else "عواصف رعدية"
            else -> if (english) "Moderate" else "طقس معتدل"
        }
    }
}
