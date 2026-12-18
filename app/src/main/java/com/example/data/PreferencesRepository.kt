package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianGovernorate
import com.example.calendar.WeekStartDay
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafeeqi_prefs")

enum class HomeZoneState {
    UNKNOWN,
    INSIDE,
    OUTSIDE
}

enum class AppLanguage(val code: String, val displayName: String) {
    ARABIC("ar", "العربية"),
    ENGLISH("en", "English")
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ARABIC,
    val governorate: SyrianGovernorate = SyrianGovernorate.DAMASCUS,
    val hasSelectedGovernorate: Boolean = false,
    val hijriOffsetDays: Int = 0,
    val weekStartDay: WeekStartDay = WeekStartDay.SATURDAY,
    val numeralStyle: NumeralStyle = NumeralStyle.EASTERN_ARABIC,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val lastReadSurah: Int = 1,
    val reciterId: String = "alafasy",
    val tasbeehTotal: Int = 0,
    val tasbeehSession: Int = 0,
    val tasbeehPresetIndex: Int = 0,
    val homeSaved: Boolean = false,
    val homeLatitude: Double = 0.0,
    val homeLongitude: Double = 0.0,
    val homeAlertsEnabled: Boolean = false,
    val homeZoneState: HomeZoneState = HomeZoneState.UNKNOWN,
    val pinLockEnabled: Boolean = false,
    val pinHash: String = ""
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val GOVERNORATE = stringPreferencesKey("governorate")
        val HAS_SELECTED_GOV = booleanPreferencesKey("has_selected_governorate")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val WEEK_START = stringPreferencesKey("week_start")
        val NUMERAL_STYLE = stringPreferencesKey("numeral_style")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val TASBEEH_TOTAL = intPreferencesKey("tasbeeh_total")
        val TASBEEH_SESSION = intPreferencesKey("tasbeeh_session")
        val TASBEEH_PRESET = intPreferencesKey("tasbeeh_preset")
        val HOME_SAVED = booleanPreferencesKey("home_saved")
        val HOME_LAT = doublePreferencesKey("home_lat")
        val HOME_LNG = doublePreferencesKey("home_lng")
        val HOME_ALERTS_ENABLED = booleanPreferencesKey("home_alerts_enabled")
        val HOME_ZONE_STATE = stringPreferencesKey("home_zone_state")
        val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = prefs[Keys.LANGUAGE]?.let { name ->
                AppLanguage.entries.firstOrNull { it.name == name }
            } ?: AppLanguage.ARABIC,
            governorate = prefs[Keys.GOVERNORATE]?.let { name ->
                SyrianGovernorate.entries.firstOrNull { it.name == name }
            } ?: SyrianGovernorate.DAMASCUS,
            hasSelectedGovernorate = prefs[Keys.HAS_SELECTED_GOV] ?: false,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            weekStartDay = prefs[Keys.WEEK_START]?.let { name ->
                WeekStartDay.entries.firstOrNull { it.name == name }
            } ?: WeekStartDay.SATURDAY,
            numeralStyle = prefs[Keys.NUMERAL_STYLE]?.let { name ->
                NumeralStyle.entries.firstOrNull { it.name == name }
            } ?: NumeralStyle.EASTERN_ARABIC,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.SYSTEM,
            lastReadSurah = (prefs[Keys.LAST_READ_SURAH] ?: 1).coerceIn(1, 114),
            reciterId = prefs[Keys.RECITER_ID] ?: "alafasy",
            tasbeehTotal = (prefs[Keys.TASBEEH_TOTAL] ?: 0).coerceAtLeast(0),
            tasbeehSession = (prefs[Keys.TASBEEH_SESSION] ?: 0).coerceAtLeast(0),
            tasbeehPresetIndex = (prefs[Keys.TASBEEH_PRESET] ?: 0).coerceAtLeast(0),
            homeSaved = prefs[Keys.HOME_SAVED] ?: false,
            homeLatitude = prefs[Keys.HOME_LAT] ?: 0.0,
            homeLongitude = prefs[Keys.HOME_LNG] ?: 0.0,
            homeAlertsEnabled = prefs[Keys.HOME_ALERTS_ENABLED] ?: false,
            homeZoneState = prefs[Keys.HOME_ZONE_STATE]?.let { name ->
                HomeZoneState.entries.firstOrNull { it.name == name }
            } ?: HomeZoneState.UNKNOWN,
            pinLockEnabled = prefs[Keys.PIN_LOCK_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: ""
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setGovernorate(governorate: SyrianGovernorate) {
        context.dataStore.edit {
            it[Keys.GOVERNORATE] = governorate.name
            it[Keys.HAS_SELECTED_GOV] = true
        }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setWeekStartDay(weekStartDay: WeekStartDay) {
        context.dataStore.edit { it[Keys.WEEK_START] = weekStartDay.name }
    }

    suspend fun setNumeralStyle(style: NumeralStyle) {
        context.dataStore.edit { it[Keys.NUMERAL_STYLE] = style.name }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLastReadSurah(surahNumber: Int) {
        context.dataStore.edit { it[Keys.LAST_READ_SURAH] = surahNumber.coerceIn(1, 114) }
    }

    suspend fun setReciterId(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun incrementTasbeeh(): Int {
        var newTotal = 0
        context.dataStore.edit { prefs ->
            newTotal = (prefs[Keys.TASBEEH_TOTAL] ?: 0) + 1
            prefs[Keys.TASBEEH_TOTAL] = newTotal
            prefs[Keys.TASBEEH_SESSION] = (prefs[Keys.TASBEEH_SESSION] ?: 0) + 1
        }
        return newTotal
    }

    suspend fun resetTasbeehSession() {
        context.dataStore.edit { it[Keys.TASBEEH_SESSION] = 0 }
    }

    suspend fun setTasbeehPreset(index: Int) {
        context.dataStore.edit {
            it[Keys.TASBEEH_PRESET] = index.coerceAtLeast(0)
            it[Keys.TASBEEH_SESSION] = 0
        }
    }

    suspend fun syncTasbeehTotalFromCloud(cloudTotal: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.TASBEEH_TOTAL] ?: 0
            if (cloudTotal > current) {
                prefs[Keys.TASBEEH_TOTAL] = cloudTotal
            }
        }
    }

    suspend fun saveHomeLocation(lat: Double, lng: Double, enableAlerts: Boolean) {
        context.dataStore.edit {
            it[Keys.HOME_SAVED] = true
            it[Keys.HOME_LAT] = lat
            it[Keys.HOME_LNG] = lng
            it[Keys.HOME_ALERTS_ENABLED] = enableAlerts
            it[Keys.HOME_ZONE_STATE] = HomeZoneState.INSIDE.name
        }
    }

    suspend fun setHomeAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HOME_ALERTS_ENABLED] = enabled }
    }

    suspend fun setHomeZoneState(zone: HomeZoneState) {
        context.dataStore.edit { it[Keys.HOME_ZONE_STATE] = zone.name }
    }

    suspend fun clearHomeLocation() {
        context.dataStore.edit {
            it[Keys.HOME_SAVED] = false
            it[Keys.HOME_ALERTS_ENABLED] = false
            it[Keys.HOME_LAT] = 0.0
            it[Keys.HOME_LNG] = 0.0
            it[Keys.HOME_ZONE_STATE] = HomeZoneState.UNKNOWN.name
        }
    }

    suspend fun setAppPin(pin: String) {
        val hash = sha256(pin)
        context.dataStore.edit {
            it[Keys.PIN_HASH] = hash
            it[Keys.PIN_LOCK_ENABLED] = true
        }
    }

    suspend fun disableAppPin() {
        context.dataStore.edit {
            it[Keys.PIN_LOCK_ENABLED] = false
            it[Keys.PIN_HASH] = ""
        }
    }

    fun verifyPin(candidate: String, storedHash: String): Boolean {
        if (storedHash.isEmpty()) return true
        return sha256(candidate) == storedHash
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
