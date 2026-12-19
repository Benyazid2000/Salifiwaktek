package com.example.data.preferences

import android.content.Context
import com.example.data.audio.AdhanCatalog
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation

object AdhanPreferences {

    private const val PREFS_NAME = "prayontime_adhan_prefs"
    private const val KEY_ADHAN_ENABLED = "adhan_auto_enabled"
    private const val KEY_FAJR_ALARM_ENABLED = "fajr_alarm_enabled"
    private const val KEY_SELECTED_ADHAN = "selected_adhan_name"
    private const val KEY_LAST_TRIGGERED_TS = "last_triggered_prayer_ts"

    // Persisted location/method for background & boot rescheduling
    private const val KEY_CITY_NAME = "city_name_ar"
    private const val KEY_CITY_NAME_EN = "city_name_en"
    private const val KEY_CITY_COUNTRY = "city_country_ar"
    private const val KEY_CITY_COUNTRY_EN = "city_country_en"
    private const val KEY_CITY_LAT = "city_lat"
    private const val KEY_CITY_LNG = "city_lng"
    private const val KEY_CITY_TZ = "city_tz"
    private const val KEY_CALC_METHOD = "calc_method_id"
    private const val KEY_MOROCCO_GMT_PLUS_ONE = "morocco_gmt_plus_one"
    private const val KEY_MANUAL_OFFSET_MIN = "manual_offset_minutes"
    private const val KEY_LANGUAGE = "app_language"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isAdhanEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ADHAN_ENABLED, true)

    fun setAdhanEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ADHAN_ENABLED, enabled).apply()
    }

    fun isFajrAlarmEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_FAJR_ALARM_ENABLED, true)

    fun setFajrAlarmEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_FAJR_ALARM_ENABLED, enabled).apply()
    }

    fun getSelectedAdhanName(context: Context): String =
        prefs(context).getString(KEY_SELECTED_ADHAN, AdhanCatalog.DEFAULT_ADHAN_ID)
            ?: AdhanCatalog.DEFAULT_ADHAN_ID

    fun setSelectedAdhanName(context: Context, adhanName: String) {
        prefs(context).edit().putString(KEY_SELECTED_ADHAN, adhanName).apply()
    }

    fun getLastTriggeredTimestamp(context: Context): Long =
        prefs(context).getLong(KEY_LAST_TRIGGERED_TS, 0L)

    fun setLastTriggeredTimestamp(context: Context, timestampMillis: Long) {
        prefs(context).edit().putLong(KEY_LAST_TRIGGERED_TS, timestampMillis).apply()
    }

    fun getLanguageCode(context: Context): String =
        prefs(context).getString(KEY_LANGUAGE, "ar") ?: "ar"

    fun setLanguageCode(context: Context, code: String) {
        prefs(context).edit().putString(KEY_LANGUAGE, code).apply()
    }

    fun savePrayerScheduleConfig(
        context: Context,
        city: CityLocation,
        method: CalculationMethod,
        isMoroccoGmtPlusOne: Boolean,
        manualOffsetMinutes: Int
    ) {
        prefs(context).edit()
            .putString(KEY_CITY_NAME, city.nameArabic)
            .putString(KEY_CITY_NAME_EN, city.nameEnglish)
            .putString(KEY_CITY_COUNTRY, city.countryArabic)
            .putString(KEY_CITY_COUNTRY_EN, city.countryEnglish)
            .putString(KEY_CITY_LAT, city.latitude.toString())
            .putString(KEY_CITY_LNG, city.longitude.toString())
            .putString(KEY_CITY_TZ, city.timeZoneId)
            .putString(KEY_CALC_METHOD, method.id)
            .putBoolean(KEY_MOROCCO_GMT_PLUS_ONE, isMoroccoGmtPlusOne)
            .putInt(KEY_MANUAL_OFFSET_MIN, manualOffsetMinutes)
            .apply()
    }

    fun hasSavedCity(context: Context): Boolean {
        val p = prefs(context)
        return p.contains(KEY_CITY_NAME) && p.contains(KEY_CITY_LAT) && p.contains(KEY_CITY_LNG)
    }

    fun getSavedCity(context: Context): CityLocation {
        val p = prefs(context)
        val defaultCity = CityLocation.DEFAULT_CITIES.first()
        val name = p.getString(KEY_CITY_NAME, null) ?: return defaultCity
        val country = p.getString(KEY_CITY_COUNTRY, null) ?: return defaultCity
        val lat = p.getString(KEY_CITY_LAT, null)?.toDoubleOrNull() ?: return defaultCity
        val lng = p.getString(KEY_CITY_LNG, null)?.toDoubleOrNull() ?: return defaultCity
        val tz = p.getString(KEY_CITY_TZ, null) ?: return defaultCity
        val nameEn = p.getString(KEY_CITY_NAME_EN, null).orEmpty()
        val countryEn = p.getString(KEY_CITY_COUNTRY_EN, null).orEmpty()
        return CityLocation(
            nameArabic = name,
            countryArabic = country,
            latitude = lat,
            longitude = lng,
            timeZoneId = tz,
            nameEnglish = nameEn,
            countryEnglish = countryEn
        )
    }

    fun getSavedCalculationMethod(context: Context): CalculationMethod {
        val id = prefs(context).getString(KEY_CALC_METHOD, null)
        return CalculationMethod.values().firstOrNull { it.id == id }
            ?: if (getSavedCity(context).isMorocco) CalculationMethod.MOROCCO else CalculationMethod.UMM_AL_QURA
    }

    fun isMoroccoGmtPlusOne(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MOROCCO_GMT_PLUS_ONE, false)

    fun getManualOffsetMinutes(context: Context): Int =
        prefs(context).getInt(KEY_MANUAL_OFFSET_MIN, 0)
}
