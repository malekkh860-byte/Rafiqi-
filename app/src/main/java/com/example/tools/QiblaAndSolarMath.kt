package com.example.tools

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.example.data.AppLanguage
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoCoordinates(
    val latitude: Double,
    val longitude: Double,
    val sourceLabel: String,
    val englishSourceLabel: String = sourceLabel
) {
    fun localizedSource(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishSourceLabel else sourceLabel
}

object QiblaAndSolarMath {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    fun qiblaBearingDegrees(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LON - lon)
        val y = sin(dLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun distanceToKaabaKm(lat: Double, lon: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLon = Math.toRadians(KAABA_LON - lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).toInt()
    }

    fun currentSolarPosition(lat: Double, lon: Double, timeMillis: Long = System.currentTimeMillis()): Pair<Double, Double> {
        val jd = timeMillis / 86400000.0 + 2440587.5
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))

        val e = 23.439 - 0.00000036 * d
        val raHours = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val declRad = asin((sin(Math.toRadians(e)) * sin(Math.toRadians(l))).coerceIn(-1.0, 1.0))

        val gmst = fixHour(18.697374558 + 24.06570982441908 * d)
        val lmst = fixHour(gmst + lon / 15.0)
        val hourAngleRad = Math.toRadians((lmst - raHours) * 15.0)
        val latRad = Math.toRadians(lat)

        val sinAlt = (sin(latRad) * sin(declRad) + cos(latRad) * cos(declRad) * cos(hourAngleRad)).coerceIn(-1.0, 1.0)
        val altRad = asin(sinAlt)

        val cosAz = ((sin(declRad) - sin(altRad) * sin(latRad)) / (cos(altRad) * cos(latRad))).coerceIn(-1.0, 1.0)
        var azDeg = Math.toDegrees(acos(cosAz))
        if (sin(hourAngleRad) > 0) {
            azDeg = 360.0 - azDeg
        }
        return ((azDeg + 360.0) % 360.0) to Math.toDegrees(altRad)
    }

    fun cardinalDirectionArabic(degrees: Double): String =
        cardinalDirection(degrees, AppLanguage.ARABIC)

    fun cardinalDirection(degrees: Double, language: AppLanguage): String {
        val norm = (degrees % 360.0 + 360.0) % 360.0
        if (language == AppLanguage.ENGLISH) {
            return when {
                norm < 22.5 || norm >= 337.5 -> "North"
                norm < 67.5 -> "Northeast"
                norm < 112.5 -> "East"
                norm < 157.5 -> "Southeast"
                norm < 202.5 -> "South"
                norm < 247.5 -> "Southwest"
                norm < 292.5 -> "West"
                else -> "Northwest"
            }
        }
        return when {
            norm < 22.5 || norm >= 337.5 -> "شمال"
            norm < 67.5 -> "شمال شرق"
            norm < 112.5 -> "شرق"
            norm < 157.5 -> "جنوب شرق"
            norm < 202.5 -> "جنوب"
            norm < 247.5 -> "جنوب غرب"
            norm < 292.5 -> "غرب"
            else -> "شمال غرب"
        }
    }

    @SuppressLint("MissingPermission")
    fun readBestLastKnownLocation(context: Context): GeoCoordinates? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best?.let {
            GeoCoordinates(
                latitude = it.latitude,
                longitude = it.longitude,
                sourceLabel = "موقع الجهاز (GPS / الشبكة)",
                englishSourceLabel = "Device Location (GPS / Network)"
            )
        }
    }

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
