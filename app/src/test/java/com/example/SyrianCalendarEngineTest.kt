package com.example

import com.example.calendar.GregorianDate
import com.example.calendar.LunarObservatory
import com.example.calendar.NumeralStyle
import com.example.calendar.PrayerTimesCalculator
import com.example.calendar.SyrianCalendarEngine
import com.example.calendar.SyrianGovernorate
import com.example.calendar.WeekStartDay
import com.example.data.AppLanguage
import com.example.quran.SurahCatalog
import com.example.tajweed.TajweedCurriculum
import com.example.tools.QiblaAndSolarMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyrianCalendarEngineTest {

    @Test
    fun hijriRoundTripIsExact() {
        val sample = GregorianDate(2026, 4, 17)
        val hijri = SyrianCalendarEngine.gregorianToHijri(sample)
        val back = SyrianCalendarEngine.hijriToGregorian(hijri.year, hijri.month, hijri.day)
        assertEquals(sample, back)
    }

    @Test
    fun syrianHolidaysDetectedInArabicAndEnglish() {
        val jalaa = GregorianDate(2026, 4, 17)
        val arInfo = SyrianCalendarEngine.getDayAlmanac(
            date = jalaa,
            governorate = SyrianGovernorate.DAMASCUS,
            hijriOffsetDays = 0,
            includeCurrentPrayerHighlight = false,
            language = AppLanguage.ARABIC
        )
        assertTrue(arInfo.isOfficialHoliday)
        assertTrue(arInfo.occasions.any { it.title.contains("الجلاء") })
        assertEquals("نيسان", arInfo.syriacMonthName)

        val enInfo = SyrianCalendarEngine.getDayAlmanac(
            date = jalaa,
            governorate = SyrianGovernorate.DAMASCUS,
            hijriOffsetDays = 0,
            includeCurrentPrayerHighlight = false,
            language = AppLanguage.ENGLISH
        )
        assertTrue(enInfo.isOfficialHoliday)
        assertTrue(enInfo.occasions.any { it.title.contains("Evacuation") })
        assertEquals("April", enInfo.syriacMonthName)
        assertEquals("Friday", enInfo.dayOfWeekName)
        assertFalse(enInfo.moonPhase.name.any { it in '\u0600'..'\u06FF' })
        assertFalse(enInfo.proverb.text.any { it in '\u0600'..'\u06FF' })
    }

    @Test
    fun damascusPrayerTimesAreChronological() {
        val date = GregorianDate(2026, 12, 18)
        val prayers = PrayerTimesCalculator.calculate(date, SyrianGovernorate.DAMASCUS)
        assertEquals(6, prayers.slots.size)
        val mins = prayers.slots.map { it.minutesFromMidnight }
        for (i in 0 until mins.size - 1) {
            assertTrue("Expected prayer $i < ${i + 1}: $mins", mins[i] < mins[i + 1])
        }

        val prayersEn = PrayerTimesCalculator.calculate(date, SyrianGovernorate.DAMASCUS, null, AppLanguage.ENGLISH)
        assertEquals("Fajr", prayersEn.slots.first().arabicName)
        assertEquals("Saturday", WeekStartDay.SATURDAY.localizedName(AppLanguage.ENGLISH))
        assertEquals("Damascus", SyrianGovernorate.DAMASCUS.localizedName(AppLanguage.ENGLISH))
    }

    @Test
    fun easternArabicNumeralFormattingWorks() {
        assertEquals("٢٠٢٦", SyrianCalendarEngine.formatDigits(2026, NumeralStyle.EASTERN_ARABIC))
        assertEquals("2026", SyrianCalendarEngine.formatDigits(2026, NumeralStyle.WESTERN_ARABIC))
    }

    @Test
    fun damascusQiblaBearingIsSoutheastAround164Deg() {
        val bearing = QiblaAndSolarMath.qiblaBearingDegrees(
            SyrianGovernorate.DAMASCUS.latitude,
            SyrianGovernorate.DAMASCUS.longitude
        )
        assertTrue("Damascus Qibla should be ~164 deg, got $bearing", bearing in 155.0..172.0)
    }

    @Test
    fun quranAndTajweedCatalogsAreComplete() {
        assertEquals(114, SurahCatalog.allSurahs.size)
        assertTrue(TajweedCurriculum.categories.size >= 4)
        assertTrue(TajweedCurriculum.quizQuestions.size >= 5)
    }

    @Test
    fun lunarObservatoryProducesFourMilestonesInBothLanguages() {
        val reportAr = LunarObservatory.analyze(GregorianDate(2026, 12, 18), 0, AppLanguage.ARABIC)
        val reportEn = LunarObservatory.analyze(GregorianDate(2026, 12, 18), 0, AppLanguage.ENGLISH)
        assertEquals(4, reportAr.upcomingEvents.size)
        assertEquals(4, reportEn.upcomingEvents.size)
        assertTrue(reportEn.illuminationPercent in 0..100)
        assertFalse(reportEn.phaseName.any { it in '\u0600'..'\u06FF' })
        assertFalse(reportEn.visibilityStatus.any { it in '\u0600'..'\u06FF' })
    }
}
