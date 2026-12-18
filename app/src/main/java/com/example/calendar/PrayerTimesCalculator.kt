package com.example.calendar

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimesCalculator {
    // Syria uses UTC+3 year-round since October 2022
    private const val SYRIA_TIMEZONE_OFFSET = 3.0
    private const val FAJR_ANGLE = 18.0
    private const val ISHA_ANGLE = 17.5

    fun calculate(
        date: GregorianDate,
        governorate: SyrianGovernorate,
        currentMinutesOfDay: Int? = null,
        language: com.example.data.AppLanguage = com.example.data.AppLanguage.ARABIC
    ): PrayerTimes {
        val jd = julianDayAtNoon(date.year, date.month, date.day) - SYRIA_TIMEZONE_OFFSET / 24.0
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))

        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqOfTime = q / 15.0 - fixHour(ra)

        val dhuhrHours = 12.0 + SYRIA_TIMEZONE_OFFSET - governorate.longitude / 15.0 - eqOfTime

        val sunriseDiff = sunAngleTime(0.833, governorate.latitude, decl)
        val fajrDiff = sunAngleTime(FAJR_ANGLE, governorate.latitude, decl)
        val ishaDiff = sunAngleTime(ISHA_ANGLE, governorate.latitude, decl)
        val asrDiff = asrAngleTime(1.0, governorate.latitude, decl)

        val fajrMin = toMinutes(dhuhrHours - fajrDiff)
        val sunriseMin = toMinutes(dhuhrHours - sunriseDiff)
        val dhuhrMin = toMinutes(dhuhrHours) + 1 // 1-min ihtiyat
        val asrMin = toMinutes(dhuhrHours + asrDiff)
        val maghribMin = toMinutes(dhuhrHours + sunriseDiff) + 1
        val ishaMin = toMinutes(dhuhrHours + ishaDiff)

        val en = language == com.example.data.AppLanguage.ENGLISH
        val slots = listOf(
            PrayerTimeSlot("fajr", if (en) "Fajr" else "الفجر", formatMinutes12h(fajrMin, en), fajrMin),
            PrayerTimeSlot("sunrise", if (en) "Sunrise" else "الشروق", formatMinutes12h(sunriseMin, en), sunriseMin),
            PrayerTimeSlot("dhuhr", if (en) "Dhuhr" else "الظهر", formatMinutes12h(dhuhrMin, en), dhuhrMin),
            PrayerTimeSlot("asr", if (en) "Asr" else "العصر", formatMinutes12h(asrMin, en), asrMin),
            PrayerTimeSlot("maghrib", if (en) "Maghrib" else "المغرب", formatMinutes12h(maghribMin, en), maghribMin),
            PrayerTimeSlot("isha", if (en) "Isha" else "العشاء", formatMinutes12h(ishaMin, en), ishaMin)
        )

        val nextId = if (currentMinutesOfDay != null) {
            slots.firstOrNull { it.minutesFromMidnight > currentMinutesOfDay }?.id ?: "fajr"
        } else {
            null
        }

        return PrayerTimes(slots = slots, nextPrayerId = nextId)
    }

    fun currentSyriaMinutesOfDay(): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Damascus"))
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    private fun julianDayAtNoon(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val cosVal = (-sinDeg(angle) - sinDeg(lat) * sinDeg(decl)) / (cosDeg(lat) * cosDeg(decl))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return acosDeg(clamped) / 15.0
    }

    private fun asrAngleTime(factor: Double, lat: Double, decl: Double): Double {
        val angle = -atanDeg(1.0 / (factor + tanDeg(kotlin.math.abs(lat - decl))))
        return sunAngleTime(angle, lat, decl)
    }

    private fun toMinutes(hours: Double): Int {
        val normalized = ((hours % 24.0) + 24.0) % 24.0
        return (normalized * 60.0).roundToInt()
    }

    private fun formatMinutes12h(totalMinutes: Int, english: Boolean = false): String {
        val norm = ((totalMinutes % 1440) + 1440) % 1440
        val hour24 = norm / 60
        val min = norm % 60
        val suffix = if (english) {
            if (hour24 < 12) "AM" else "PM"
        } else {
            if (hour24 < 12) "ص" else "م"
        }
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%d:%02d %s".format(java.util.Locale.US, hour12, min, suffix)
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun sinDeg(d: Double) = sin(degToRad(d))
    private fun cosDeg(d: Double) = cos(degToRad(d))
    private fun tanDeg(d: Double) = tan(degToRad(d))
    private fun asinDeg(x: Double) = radToDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double) = radToDeg(acos(x.coerceIn(-1.0, 1.0)))
    private fun atanDeg(x: Double) = radToDeg(atan(x))
    private fun atan2Deg(y: Double, x: Double) = radToDeg(kotlin.math.atan2(y, x))

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
