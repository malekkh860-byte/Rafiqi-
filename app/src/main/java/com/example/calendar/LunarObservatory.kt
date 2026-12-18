package com.example.calendar

import kotlin.math.abs

data class CrescentPhaseEvent(
    val title: String,
    val date: GregorianDate,
    val hijriDate: HijriDate,
    val daysFromSelected: Int
)

data class LunarObservatoryReport(
    val selectedDate: GregorianDate,
    val lunarAgeDays: Double,
    val lunarAgeHoursRemainder: Int,
    val illuminationPercent: Int,
    val phaseName: String,
    val visibilityStatus: String,
    val visibilityDescription: String,
    val upcomingEvents: List<CrescentPhaseEvent>
)

object LunarObservatory {

    private const val SYNODIC_MONTH = 29.53058867
    private const val NEW_MOON_EPOCH_JDN = 2451550.1

    fun analyze(
        date: GregorianDate,
        hijriOffsetDays: Int,
        language: com.example.data.AppLanguage = com.example.data.AppLanguage.ARABIC
    ): LunarObservatoryReport {
        val en = language == com.example.data.AppLanguage.ENGLISH
        val jdn = SyrianCalendarEngine.gregorianToJdn(date.year, date.month, date.day).toDouble()
        val rawAge = ((jdn - NEW_MOON_EPOCH_JDN) % SYNODIC_MONTH + SYNODIC_MONTH) % SYNODIC_MONTH
        val phase = SyrianCalendarEngine.getMoonPhase(date, language)
        val wholeDays = rawAge.toInt()
        val remHours = ((rawAge - wholeDays) * 24.0).toInt().coerceIn(0, 23)

        val (status, desc) = when {
            rawAge < 0.8 || rawAge > 28.7 -> {
                if (en) {
                    "New Moon — Visibility Not Possible" to "The Moon is too close to the Sun and cannot be sighted with the naked eye or telescope."
                } else {
                    "محاق — الرؤية غير ممكنة" to "القمر قريب جداً من الشمس ولا يمكن رصد الهلال لا بالعين ولا بالتلسكوب."
                }
            }
            rawAge < 1.3 -> {
                if (en) {
                    "Young Crescent — Telescope Only" to "Crescent age is relatively short; sighting requires clear skies, open western horizon, and optical aid."
                } else {
                    "ولادة حديثة — رصد صعب بالتلسكوب" to "عمر الهلال قصير نسبياً؛ يتطلب رصده صفاءً جوياً تاماً وأفقاً غربياً مكشوفاً مع منظار."
                }
            }
            rawAge < 2.2 -> {
                if (en) {
                    "Thin Crescent — Visible in Clear Skies" to "Good chance to sight the crescent after sunset over the clear Syrian horizon."
                } else {
                    "هلال رقيق — ممكن بالعين عند صفاء الأفق" to "تتحسن فرصة رؤية الهلال بعد غروب الشمس في سماء الشام الصافية."
                }
            }
            rawAge < 7.0 -> {
                if (en) {
                    "Clearly Visible to Naked Eye" to "The crescent shines clearly in the western sky after sunset."
                } else {
                    "هلال واضح بالعين المجردة" to "يظهر الهلال واضحاً في السماء الغربية بعد الغروب."
                }
            }
            rawAge in 13.5..16.2 -> {
                if (en) {
                    "Full Illuminated Moon" to "Rises around sunset and illuminates the sky throughout the night."
                } else {
                    "بدر مكتمل ومضيء" to "يشرق البدر مع غروب الشمس ويضيء السماء طوال الليل."
                }
            }
            else -> {
                if (en) {
                    "Clearly Observable Phase" to "The Moon is in its mid or waning phase and easily observable depending on rise/set times."
                } else {
                    "طور مرئي بوضوح" to "القمر في منازله الوسطى أو المتناقصة ويرصد بسهولة حسب وقت الشروق والغروب."
                }
            }
        }

        // Compute next 4 major lunar phase milestones from selected date
        val targets = listOf(
            0.0 to if (en) "New Moon (Conjunction)" else "المحاق (ولادة الهلال)",
            SYNODIC_MONTH * 0.25 to if (en) "First Quarter" else "التربيع الأول",
            SYNODIC_MONTH * 0.50 to if (en) "Full Moon" else "البدر المكتمل",
            SYNODIC_MONTH * 0.75 to if (en) "Last Quarter" else "التربيع الثاني"
        )

        val events = targets.map { (targetAge, title) ->
            var delta = targetAge - rawAge
            if (delta < 0.5) delta += SYNODIC_MONTH
            val daysAhead = delta.toInt().coerceAtLeast(1)
            val eventDate = SyrianCalendarEngine.addDays(date, daysAhead)
            val eventHijri = SyrianCalendarEngine.gregorianToHijri(eventDate, hijriOffsetDays, language)
            CrescentPhaseEvent(
                title = title,
                date = eventDate,
                hijriDate = eventHijri,
                daysFromSelected = daysAhead
            )
        }.sortedBy { it.daysFromSelected }

        return LunarObservatoryReport(
            selectedDate = date,
            lunarAgeDays = rawAge,
            lunarAgeHoursRemainder = remHours,
            illuminationPercent = phase.illuminationPercent,
            phaseName = phase.name,
            visibilityStatus = status,
            visibilityDescription = desc,
            upcomingEvents = events
        )
    }

    fun isCrescentCheckDay(hijriDay: Int): Boolean = hijriDay == 29 || hijriDay == 30 || abs(hijriDay - 1) == 0
}
