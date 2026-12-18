package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.CalendarMonthCell
import com.example.calendar.DayAlmanacInfo
import com.example.calendar.GregorianDate
import com.example.calendar.HijriDate
import com.example.calendar.LunarObservatory
import com.example.calendar.LunarObservatoryReport
import com.example.calendar.MoonPhaseInfo
import com.example.calendar.NumeralStyle
import com.example.calendar.PrayerTimes
import com.example.calendar.SyrianCalendarEngine
import com.example.calendar.SyrianGovernorate
import com.example.calendar.SyrianOccasion
import com.example.calendar.SyrianProverb
import com.example.calendar.WeekStartDay
import com.example.data.AppLanguage
import com.example.data.HomeZoneState
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.feed.HistoricalDayEvent
import com.example.feed.OnThisDayRepository
import com.example.quran.AudioPlaybackState
import com.example.quran.QuranAudioPlayer
import com.example.quran.QuranReciter
import com.example.quran.QuranRepository
import com.example.quran.SurahContent
import com.example.tools.CompassReading
import com.example.tools.GeoCoordinates
import com.example.tools.HardwareSensorsMonitor
import com.example.tools.HomeLocationMonitor
import com.example.tools.HomeNotificationHelper
import com.example.tools.LightReading
import com.example.tools.MetalReading
import com.example.tools.MorseCodeTransmitter
import com.example.tools.MorseTransmissionState
import com.example.tools.QiblaAndSolarMath
import com.example.ui.theme.AppThemeMode
import com.example.weather.CityWeatherReport
import com.example.weather.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ConverterDirection {
    GREGORIAN_TO_HIJRI,
    HIJRI_TO_GREGORIAN
}

data class DateConverterState(
    val direction: ConverterDirection = ConverterDirection.GREGORIAN_TO_HIJRI,
    val gYear: Int = 2026,
    val gMonth: Int = 12,
    val gDay: Int = 18,
    val hYear: Int = 1448,
    val hMonth: Int = 6,
    val hDay: Int = 28
)

sealed interface SurahLoadState {
    data object Idle : SurahLoadState
    data object Loading : SurahLoadState
    data class Success(val content: SurahContent) : SurahLoadState
    data class Error(val surahNumber: Int, val message: String) : SurahLoadState
}

data class QuranReaderUiState(
    val openedSurahNumber: Int? = null,
    val loadState: SurahLoadState = SurahLoadState.Idle,
    val showTafsirInline: Boolean = false,
    val fontSizeSp: Int = 24
)

sealed interface OnThisDayLoadState {
    data object Loading : OnThisDayLoadState
    data class Success(val events: List<HistoricalDayEvent>) : OnThisDayLoadState
    data class Error(val message: String) : OnThisDayLoadState
}

sealed interface WeatherLoadState {
    data object Loading : WeatherLoadState
    data class Success(val report: CityWeatherReport) : WeatherLoadState
    data class Error(val message: String) : WeatherLoadState
}

data class HomeFenceTelemetry(
    val lastDistanceMeters: Int? = null,
    val statusNote: String = "حدد موقع منزلك لتلقي أذكار الخروج والدخول تلقائياً",
    val statusNoteEn: String = "Save your home location to receive entry & exit Adhkar automatically"
) {
    fun localizedStatus(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) statusNoteEn else statusNote
}

private fun placeholderAlmanac(today: GregorianDate): DayAlmanacInfo = DayAlmanacInfo(
    gregorian = today,
    hijri = HijriDate(1448, 6, 28, ""),
    dayOfWeekIndex = 1,
    dayOfWeekName = "",
    syriacMonthName = "",
    syriacSeasonName = "",
    syriacSeasonNote = "",
    moonPhase = MoonPhaseInfo("", 0, 0.0),
    occasions = emptyList(),
    proverb = SyrianProverb("", ""),
    isFriday = false,
    isOfficialHoliday = false,
    prayerTimes = PrayerTimes(emptyList(), null)
)

private fun placeholderLunarReport(today: GregorianDate): LunarObservatoryReport = LunarObservatoryReport(
    selectedDate = today,
    lunarAgeDays = 0.0,
    lunarAgeHoursRemainder = 0,
    illuminationPercent = 0,
    phaseName = "",
    visibilityStatus = "",
    visibilityDescription = "",
    upcomingEvents = emptyList()
)

data class RafeeqiUiState(
    val today: GregorianDate = GregorianDate(2026, 12, 18),
    val selectedDate: GregorianDate = GregorianDate(2026, 12, 18),
    val displayedYear: Int = 2026,
    val displayedMonth: Int = 12,
    val preferencesLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val almanacInfo: DayAlmanacInfo = placeholderAlmanac(GregorianDate(2026, 12, 18)),
    val lunarReport: LunarObservatoryReport = placeholderLunarReport(GregorianDate(2026, 12, 18)),
    val monthGrid: List<CalendarMonthCell> = emptyList(),
    val monthOccasions: List<Pair<GregorianDate, SyrianOccasion>> = emptyList(),
    val converterState: DateConverterState = DateConverterState(),
    val customCoordinates: GeoCoordinates? = null
) {
    fun activeCoordinates(language: AppLanguage = preferences.language): GeoCoordinates =
        customCoordinates ?: GeoCoordinates(
            latitude = preferences.governorate.latitude,
            longitude = preferences.governorate.longitude,
            sourceLabel = "محافظة ${preferences.governorate.arabicName}",
            englishSourceLabel = "${preferences.governorate.englishName} Governorate"
        )

    val activeCoordinates: GeoCoordinates
        get() = activeCoordinates(preferences.language)
}

class RafeeqiViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val quranRepo = QuranRepository(application.applicationContext)
    private val onThisDayRepo = OnThisDayRepository(application.applicationContext)
    private val weatherRepo = WeatherRepository(application.applicationContext)
    private val audioPlayer = QuranAudioPlayer(viewModelScope)
    private val morseTransmitter = MorseCodeTransmitter(application.applicationContext, viewModelScope)
    private val sensorsMonitor = HardwareSensorsMonitor(application.applicationContext)
    private val homeMonitor = HomeLocationMonitor(application.applicationContext)

    private val todayDate = SyrianCalendarEngine.todayGregorian()
    private val selectedDateFlow = MutableStateFlow(todayDate)
    private val displayedMonthFlow = MutableStateFlow(todayDate.year to todayDate.month)

    private val initialHijri = SyrianCalendarEngine.gregorianToHijri(todayDate, 0)
    private val converterStateFlow = MutableStateFlow(
        DateConverterState(
            gYear = todayDate.year,
            gMonth = todayDate.month,
            gDay = todayDate.day,
            hYear = initialHijri.year,
            hMonth = initialHijri.month,
            hDay = initialHijri.day
        )
    )
    private val customCoordinatesFlow = MutableStateFlow<GeoCoordinates?>(null)

    private val _quranUiState = MutableStateFlow(QuranReaderUiState())
    val quranUiState: StateFlow<QuranReaderUiState> = _quranUiState.asStateFlow()

    private val _onThisDayState = MutableStateFlow<OnThisDayLoadState>(OnThisDayLoadState.Loading)
    val onThisDayState: StateFlow<OnThisDayLoadState> = _onThisDayState.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherLoadState>(WeatherLoadState.Loading)
    val weatherState: StateFlow<WeatherLoadState> = _weatherState.asStateFlow()

    private val _homeFenceTelemetry = MutableStateFlow(HomeFenceTelemetry())
    val homeFenceTelemetry: StateFlow<HomeFenceTelemetry> = _homeFenceTelemetry.asStateFlow()

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state
    val morseState: StateFlow<MorseTransmissionState> = morseTransmitter.state
    val compassReading: StateFlow<CompassReading> = sensorsMonitor.compass
    val metalReading: StateFlow<MetalReading> = sensorsMonitor.metal
    val lightReading: StateFlow<LightReading> = sensorsMonitor.light

    val uiState: StateFlow<RafeeqiUiState> = combine(
        selectedDateFlow,
        displayedMonthFlow,
        prefsRepo.preferencesFlow,
        converterStateFlow,
        customCoordinatesFlow
    ) { selected, (dispYear, dispMonth), prefs, converter, customCoords ->
        val today = SyrianCalendarEngine.todayGregorian()
        val lang = prefs.language
        val almanac = SyrianCalendarEngine.getDayAlmanac(
            date = selected,
            governorate = prefs.governorate,
            hijriOffsetDays = prefs.hijriOffsetDays,
            includeCurrentPrayerHighlight = (selected == today),
            language = lang
        )
        val lunar = LunarObservatory.analyze(selected, prefs.hijriOffsetDays, lang)
        val grid = SyrianCalendarEngine.buildMonthGrid(
            year = dispYear,
            month = dispMonth,
            hijriOffsetDays = prefs.hijriOffsetDays,
            weekStartDay = prefs.weekStartDay,
            language = lang
        )
        val occasions = SyrianCalendarEngine.getMonthOccasions(
            year = dispYear,
            month = dispMonth,
            hijriOffsetDays = prefs.hijriOffsetDays,
            language = lang
        )
        RafeeqiUiState(
            today = today,
            selectedDate = selected,
            displayedYear = dispYear,
            displayedMonth = dispMonth,
            preferencesLoaded = true,
            preferences = prefs,
            almanacInfo = almanac,
            lunarReport = lunar,
            monthGrid = grid,
            monthOccasions = occasions,
            converterState = converter,
            customCoordinates = customCoords
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = RafeeqiUiState(
                today = todayDate,
                selectedDate = todayDate,
                displayedYear = todayDate.year,
                displayedMonth = todayDate.month,
                preferencesLoaded = false,
                almanacInfo = placeholderAlmanac(todayDate),
                lunarReport = placeholderLunarReport(todayDate)
            )
        )

    init {
        viewModelScope.launch {
            val prefs = prefsRepo.preferencesFlow.first()
            loadOnThisDayEvents(todayDate, forceRefresh = false, language = prefs.language)
            loadWeatherForGovernorate(prefs.governorate, forceRefresh = false, language = prefs.language)
            if (prefs.homeSaved && prefs.homeAlertsEnabled) {
                if (homeMonitor.hasFineLocationPermission()) {
                    homeMonitor.registerProximityFence(prefs.homeLatitude, prefs.homeLongitude)
                }
                checkHomeProximityNow()
            }
        }
        viewModelScope.launch {
            prefsRepo.preferencesFlow
                .map { it.language }
                .distinctUntilChanged()
                .drop(1)
                .collect { lang ->
                    loadOnThisDayEvents(selectedDateFlow.value, forceRefresh = false, language = lang)
                    _quranUiState.value.openedSurahNumber?.let { surah ->
                        openSurah(surah)
                    }
                }
        }
    }

    fun refreshWeather(forceRefresh: Boolean = true) {
        val prefs = uiState.value.preferences
        loadWeatherForGovernorate(prefs.governorate, forceRefresh, prefs.language)
    }

    private fun loadWeatherForGovernorate(
        governorate: SyrianGovernorate,
        forceRefresh: Boolean,
        language: AppLanguage = uiState.value.preferences.language
    ) {
        _weatherState.value = WeatherLoadState.Loading
        viewModelScope.launch {
            weatherRepo.loadForecast(
                cityKey = governorate.name,
                cityNameAr = governorate.arabicName,
                latitude = governorate.latitude,
                longitude = governorate.longitude,
                forceRefresh = forceRefresh
            ).onSuccess { report ->
                _weatherState.value = WeatherLoadState.Success(report)
            }.onFailure { err ->
                _weatherState.value = WeatherLoadState.Error(
                    err.localizedMessage ?: if (language == AppLanguage.ENGLISH) {
                        "Unable to load weather forecast"
                    } else {
                        "تعذر جلب نشرة الطقس حالياً"
                    }
                )
            }
        }
    }

    // Calendar & Live Internet Events
    fun stepDay(delta: Int) {
        val next = SyrianCalendarEngine.addDays(selectedDateFlow.value, delta)
        selectedDateFlow.value = next
        displayedMonthFlow.value = next.year to next.month
        loadOnThisDayEvents(next, forceRefresh = false)
    }

    fun goToToday() {
        val today = SyrianCalendarEngine.todayGregorian()
        selectedDateFlow.value = today
        displayedMonthFlow.value = today.year to today.month
        loadOnThisDayEvents(today, forceRefresh = false)
    }

    fun selectDate(date: GregorianDate) {
        selectedDateFlow.value = date
        displayedMonthFlow.value = date.year to date.month
        loadOnThisDayEvents(date, forceRefresh = false)
    }

    fun refreshTodayFeed() {
        loadOnThisDayEvents(selectedDateFlow.value, forceRefresh = true)
    }

    private fun loadOnThisDayEvents(
        date: GregorianDate,
        forceRefresh: Boolean,
        language: AppLanguage = uiState.value.preferences.language
    ) {
        _onThisDayState.value = OnThisDayLoadState.Loading
        viewModelScope.launch {
            onThisDayRepo.loadEventsForDate(date.month, date.day, forceRefresh, language)
                .onSuccess { list ->
                    _onThisDayState.value = OnThisDayLoadState.Success(list)
                }
                .onFailure { err ->
                    _onThisDayState.value = OnThisDayLoadState.Error(
                        err.localizedMessage ?: if (language == AppLanguage.ENGLISH) {
                            "Unable to load today's events from the internet"
                        } else {
                            "تعذر جلب أحداث هذا اليوم من الإنترنت"
                        }
                    )
                }
        }
    }

    fun stepMonth(delta: Int) {
        val (curY, curM) = displayedMonthFlow.value
        val totalMonths = curY * 12 + (curM - 1) + delta
        val newY = totalMonths / 12
        val newM = (totalMonths % 12 + 12) % 12 + 1
        displayedMonthFlow.value = newY.coerceIn(1900, 2150) to newM
    }

    fun jumpMonthToToday() {
        val today = SyrianCalendarEngine.todayGregorian()
        displayedMonthFlow.value = today.year to today.month
        selectedDateFlow.value = today
        loadOnThisDayEvents(today, forceRefresh = false)
    }

    // Preferences actions
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setGovernorate(governorate: SyrianGovernorate) {
        viewModelScope.launch { prefsRepo.setGovernorate(governorate) }
        loadWeatherForGovernorate(governorate, forceRefresh = false)
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch { prefsRepo.setHijriOffset(offset) }
    }

    fun setWeekStartDay(weekStartDay: WeekStartDay) {
        viewModelScope.launch { prefsRepo.setWeekStartDay(weekStartDay) }
    }

    fun setNumeralStyle(style: NumeralStyle) {
        viewModelScope.launch { prefsRepo.setNumeralStyle(style) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    // Tasbeeh actions
    fun incrementTasbeeh(onNewTotal: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val newTotal = prefsRepo.incrementTasbeeh()
            onNewTotal(newTotal)
        }
    }

    fun resetTasbeehSession() {
        viewModelScope.launch { prefsRepo.resetTasbeehSession() }
    }

    fun selectTasbeehPreset(index: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehPreset(index) }
    }

    fun syncTasbeehFromCloud(cloudTotal: Int) {
        viewModelScope.launch { prefsRepo.syncTasbeehTotalFromCloud(cloudTotal) }
    }

    // Home Location Fence & Adhkar Notifications
    fun saveCurrentLocationAsHome(onSaved: (Double, Double) -> Unit = { _, _ -> }): Boolean {
        val coords = QiblaAndSolarMath.readBestLastKnownLocation(getApplication())
        if (coords == null) {
            _homeFenceTelemetry.value = HomeFenceTelemetry(
                lastDistanceMeters = null,
                statusNote = "تعذر قراءة الموقع الحالي — تأكد من تفعيل GPS ومنح إذن الموقع",
                statusNoteEn = "Unable to read current location — check GPS and location permission"
            )
            return false
        }
        viewModelScope.launch {
            val lang = prefsRepo.preferencesFlow.first().language
            prefsRepo.saveHomeLocation(coords.latitude, coords.longitude, enableAlerts = true)
            HomeNotificationHelper.ensureChannel(getApplication(), lang)
            homeMonitor.registerProximityFence(coords.latitude, coords.longitude)
            homeMonitor.startForegroundUpdates { live ->
                evaluateCoordsAgainstHome(live.latitude, live.longitude)
            }
            _homeFenceTelemetry.value = HomeFenceTelemetry(
                lastDistanceMeters = 0,
                statusNote = "تم حفظ موقع المنزل وتفعيل تنبيهات أذكار الدخول والخروج",
                statusNoteEn = "Home location saved & entry/exit Adhkar alerts enabled"
            )
            onSaved(coords.latitude, coords.longitude)
        }
        return true
    }

    fun toggleHomeAlerts(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setHomeAlertsEnabled(enabled)
            val prefs = prefsRepo.preferencesFlow.first()
            if (enabled && prefs.homeSaved) {
                HomeNotificationHelper.ensureChannel(getApplication(), prefs.language)
                homeMonitor.registerProximityFence(prefs.homeLatitude, prefs.homeLongitude)
                checkHomeProximityNow()
            } else {
                homeMonitor.unregisterProximityFence()
            }
        }
    }

    fun clearHomeLocation(onClearedCloud: () -> Unit = {}) {
        viewModelScope.launch {
            prefsRepo.clearHomeLocation()
            homeMonitor.unregisterProximityFence()
            _homeFenceTelemetry.value = HomeFenceTelemetry()
            onClearedCloud()
        }
    }

    fun checkHomeProximityNow() {
        val coords = QiblaAndSolarMath.readBestLastKnownLocation(getApplication()) ?: return
        evaluateCoordsAgainstHome(coords.latitude, coords.longitude)
    }

    private fun evaluateCoordsAgainstHome(lat: Double, lng: Double) {
        viewModelScope.launch {
            val prefs = prefsRepo.preferencesFlow.first()
            if (!prefs.homeSaved) return@launch
            val dist = homeMonitor.distanceMeters(lat, lng, prefs.homeLatitude, prefs.homeLongitude)
            val inside = dist <= HomeLocationMonitor.HOME_RADIUS_METERS
            val nextZone = if (inside) HomeZoneState.INSIDE else HomeZoneState.OUTSIDE

            if (prefs.homeAlertsEnabled &&
                prefs.homeZoneState != HomeZoneState.UNKNOWN &&
                prefs.homeZoneState != nextZone
            ) {
                HomeNotificationHelper.postHomeAdhkarNotification(
                    getApplication(),
                    entering = inside,
                    language = prefs.language
                )
            }
            if (prefs.homeZoneState != nextZone) {
                prefsRepo.setHomeZoneState(nextZone)
            }
            _homeFenceTelemetry.value = HomeFenceTelemetry(
                lastDistanceMeters = dist.toInt(),
                statusNote = if (inside) {
                    "أنت الآن داخل نطاق المنزل (${dist.toInt()} م)"
                } else {
                    "أنت خارج نطاق المنزل (${dist.toInt()} م)"
                },
                statusNoteEn = if (inside) {
                    "Inside home zone (${dist.toInt()} m)"
                } else {
                    "Outside home zone (${dist.toInt()} m)"
                }
            )
        }
    }

    // App Lock PIN actions
    fun enableAppPin(pin: String) {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            viewModelScope.launch { prefsRepo.setAppPin(pin) }
        }
    }

    fun disableAppPin() {
        viewModelScope.launch { prefsRepo.disableAppPin() }
    }

    fun verifyPin(candidate: String): Boolean {
        return prefsRepo.verifyPin(candidate, uiState.value.preferences.pinHash)
    }

    // Converter actions
    fun setConverterDirection(direction: ConverterDirection) {
        converterStateFlow.update { it.copy(direction = direction) }
    }

    fun updateGregorianConverter(yearDelta: Int = 0, monthDelta: Int = 0, dayDelta: Int = 0) {
        converterStateFlow.update { state ->
            val newYear = (state.gYear + yearDelta).coerceIn(1900, 2150)
            val newMonth = ((state.gMonth - 1 + monthDelta) % 12 + 12) % 12 + 1
            val maxDay = SyrianCalendarEngine.daysInGregorianMonth(newYear, newMonth)
            val newDay = if (dayDelta != 0) {
                ((state.gDay - 1 + dayDelta) % maxDay + maxDay) % maxDay + 1
            } else {
                state.gDay.coerceAtMost(maxDay)
            }
            state.copy(gYear = newYear, gMonth = newMonth, gDay = newDay)
        }
    }

    fun setGregorianConverterMonth(month: Int) {
        converterStateFlow.update { state ->
            val maxDay = SyrianCalendarEngine.daysInGregorianMonth(state.gYear, month)
            state.copy(gMonth = month, gDay = state.gDay.coerceAtMost(maxDay))
        }
    }

    fun updateHijriConverter(yearDelta: Int = 0, monthDelta: Int = 0, dayDelta: Int = 0) {
        converterStateFlow.update { state ->
            val newYear = (state.hYear + yearDelta).coerceIn(1300, 1550)
            val newMonth = ((state.hMonth - 1 + monthDelta) % 12 + 12) % 12 + 1
            val maxDay = SyrianCalendarEngine.daysInHijriMonth(newYear, newMonth)
            val newDay = if (dayDelta != 0) {
                ((state.hDay - 1 + dayDelta) % maxDay + maxDay) % maxDay + 1
            } else {
                state.hDay.coerceAtMost(maxDay)
            }
            state.copy(hYear = newYear, hMonth = newMonth, hDay = newDay)
        }
    }

    fun setHijriConverterMonth(month: Int) {
        converterStateFlow.update { state ->
            val maxDay = SyrianCalendarEngine.daysInHijriMonth(state.hYear, month)
            state.copy(hMonth = month, hDay = state.hDay.coerceAtMost(maxDay))
        }
    }

    // Quran & Audio actions
    fun openSurah(surahNumber: Int) {
        val validNum = surahNumber.coerceIn(1, 114)
        _quranUiState.update { it.copy(openedSurahNumber = validNum, loadState = SurahLoadState.Loading) }
        viewModelScope.launch {
            prefsRepo.setLastReadSurah(validNum)
            val lang = prefsRepo.preferencesFlow.first().language
            val result = quranRepo.loadSurah(validNum, lang)
            result.onSuccess { content ->
                _quranUiState.update { state ->
                    if (state.openedSurahNumber == validNum) {
                        state.copy(loadState = SurahLoadState.Success(content))
                    } else state
                }
            }.onFailure { err ->
                _quranUiState.update { state ->
                    if (state.openedSurahNumber == validNum) {
                        state.copy(
                            loadState = SurahLoadState.Error(
                                surahNumber = validNum,
                                message = err.localizedMessage ?: if (lang == AppLanguage.ENGLISH) {
                                    "Unable to load Surah. Check your internet connection."
                                } else {
                                    "تعذر تحميل السورة، تحقق من الاتصال بالإنترنت"
                                }
                            )
                        )
                    } else state
                }
            }
        }
    }

    fun closeSurahReader() {
        _quranUiState.update { it.copy(openedSurahNumber = null) }
    }

    fun toggleInlineTafsir() {
        _quranUiState.update { it.copy(showTafsirInline = !it.showTafsirInline) }
    }

    fun adjustQuranFontSize(delta: Int) {
        _quranUiState.update { it.copy(fontSizeSp = (it.fontSizeSp + delta).coerceIn(18, 36)) }
    }

    fun togglePlaySurah(surahNumber: Int) {
        val preferredReciter = QuranReciter.entries.firstOrNull {
            it.id == uiState.value.preferences.reciterId
        } ?: QuranReciter.ALAFASY
        audioPlayer.togglePlaySurah(surahNumber, preferredReciter)
    }

    fun selectReciter(reciter: QuranReciter) {
        viewModelScope.launch { prefsRepo.setReciterId(reciter.id) }
        audioPlayer.selectReciter(reciter)
    }

    fun seekAudio(positionMs: Int) {
        audioPlayer.seekTo(positionMs)
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    // Tools: Morse, Sensors, Location
    fun encodeMorsePreview(text: String): String = morseTransmitter.encodeText(text)

    fun startMorse(text: String, wpm: Int, useAudio: Boolean, repeatLoop: Boolean) {
        morseTransmitter.startTransmission(text, wpm, useAudio, repeatLoop)
    }

    fun stopMorse() {
        morseTransmitter.stopTransmission()
    }

    fun setCompassActive(active: Boolean) {
        if (active) sensorsMonitor.startCompass() else sensorsMonitor.stopCompass()
    }

    fun setMetalActive(active: Boolean) {
        if (active) sensorsMonitor.startMetal() else sensorsMonitor.stopMetal()
    }

    fun calibrateMetal() {
        sensorsMonitor.calibrateMetalBaseline()
    }

    fun setLightActive(active: Boolean) {
        if (active) sensorsMonitor.startLight() else sensorsMonitor.stopLight()
    }

    fun refreshDeviceLocation(): Boolean {
        val coords = QiblaAndSolarMath.readBestLastKnownLocation(getApplication())
        return if (coords != null) {
            customCoordinatesFlow.value = coords
            evaluateCoordsAgainstHome(coords.latitude, coords.longitude)
            true
        } else {
            false
        }
    }

    fun clearCustomCoordinates() {
        customCoordinatesFlow.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.releasePlayer()
        morseTransmitter.stopTransmission()
        sensorsMonitor.stopAll()
        homeMonitor.stopForegroundUpdates()
    }
}
