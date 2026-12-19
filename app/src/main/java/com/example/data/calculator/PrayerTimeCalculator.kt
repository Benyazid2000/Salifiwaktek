package com.example.data.calculator

import com.example.data.model.CalculationMethod
import com.example.data.model.Prayer
import com.example.data.model.PrayerTimeItem
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private fun d2r(d: Double): Double = Math.toRadians(d)
    private fun r2d(r: Double): Double = Math.toDegrees(r)

    fun fixHour(a: Double): Double {
        var h = a - 24.0 * floor(a / 24.0)
        if (h < 0) h += 24.0
        return h
    }

    private fun fixAngle(a: Double): Double {
        var ang = a - 360.0 * floor(a / 360.0)
        if (ang < 0) ang += 360.0
        return ang
    }

    fun extractHoursAndMinutes(rawHoursDecimal: Double, manualOffsetMinutes: Int = 0): Pair<Int, Int> {
        val hDecimal = fixHour(rawHoursDecimal + (manualOffsetMinutes / 60.0))
        var hours = floor(hDecimal).toInt()
        var minutes = floor((hDecimal - hours) * 60.0).toInt()
        if (minutes >= 60) {
            minutes -= 60
            hours = (hours + 1) % 24
        }
        return hours to minutes
    }

    /**
     * Calculates the raw decimal hours for each prayer on a given date, location, and timezone.
     * Fully honors the requested timezone (including Greenwich GMT+0 or GMT+1) and method ihtiyat offsets.
     */
    fun calculateRaw(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone
    ): Map<Prayer, Double> {
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }

        // TimeZone offset in hours including daylight savings
        val zoneOffsetHours = timeZone.getOffset(cal.timeInMillis).toDouble() / (1000.0 * 60.0 * 60.0)

        // Julian Date
        val jd = julianDate(year, month, day)
        val d = jd - 2451545.0

        // Sun parameters
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(d2r(g)) + 0.020 * sin(d2r(2 * g)))
        val e = 23.439 - 0.00000036 * d

        val sinDec = sin(d2r(e)) * sin(d2r(l))
        val decRad = asin(sinDec)

        val raRad = atan2(cos(d2r(e)) * sin(d2r(l)), cos(d2r(l)))
        val raDeg = fixAngle(r2d(raRad))

        // Normalized angle difference prevents +/-24h jump near vernal equinox (q ~ 0 vs ra ~ 360)
        val deltaAngle = fixAngle(q - raDeg + 180.0) - 180.0
        val eqtHours = deltaAngle / 15.0

        // Solar Noon (Zawal / Midday) in local hours
        val solarNoon = fixHour(12.0 + zoneOffsetHours - (longitude / 15.0) - eqtHours)

        val latRad = d2r(latitude)

        // Hour angle helper
        fun hourAngle(altitudeDeg: Double): Double {
            val altRad = d2r(altitudeDeg)
            val cosHA = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
            val clamped = cosHA.coerceIn(-1.0, 1.0)
            return r2d(acos(clamped)) / 15.0
        }

        // Sunrise & Sunset angle (sun center is at -0.8333 degrees)
        val sunriseHA = hourAngle(-0.8333)

        // Fajr angle
        val fajrHA = hourAngle(-method.fajrAngle)

        // Asr (Shafi'i & Maliki standard shadow ratio = 1)
        val asrAlt = r2d(atan(1.0 / (1.0 + tan(abs(latRad - decRad)))))
        val asrHA = hourAngle(asrAlt)

        // Isha
        val ishaHA = if (method.ishaIntervalMin > 0) 0.0 else hourAngle(-method.ishaAngle)

        val fajrHours = fixHour(solarNoon - fajrHA)
        val sunriseHours = fixHour(solarNoon - sunriseHA + (method.sunriseAdjustmentMin / 60.0))
        val dhuhrHours = fixHour(solarNoon + (method.dhuhrAdjustmentMin / 60.0))
        val asrHours = fixHour(solarNoon + asrHA)
        val sunsetHours = fixHour(solarNoon + sunriseHA + (method.maghribAdjustmentMin / 60.0))
        val ishaHours = if (method.ishaIntervalMin > 0) {
            fixHour(sunsetHours + (method.ishaIntervalMin / 60.0))
        } else {
            fixHour(solarNoon + ishaHA + (method.ishaAdjustmentMin / 60.0))
        }

        return mapOf(
            Prayer.FAJR to fajrHours,
            Prayer.SHURUQ to sunriseHours,
            Prayer.DHUHR to dhuhrHours,
            Prayer.ASR to asrHours,
            Prayer.MAGHRIB to sunsetHours,
            Prayer.ISHA to ishaHours
        )
    }

    /**
     * Calculates prayer times for a specific date, location and calculation method.
     * Accurately determines the next upcoming Adhan (fard prayer only).
     */
    fun calculate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone = calendar.timeZone,
        manualOffsetMinutes: Int = 0
    ): List<PrayerTimeItem> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val rawTimes = calculateRaw(year, month, day, latitude, longitude, method, timeZone)

        val nowMillis = System.currentTimeMillis()
        val calBase = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val items = Prayer.values().map { prayer ->
            val (hours, minutes) = extractHoursAndMinutes(
                rawHoursDecimal = rawTimes[prayer] ?: 12.0,
                manualOffsetMinutes = manualOffsetMinutes
            )

            val prayerCal = (calBase.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, hours)
                set(Calendar.MINUTE, minutes)
            }

            val formatted = String.format(Locale.getDefault(), "%02d:%02d", hours, minutes)
            PrayerTimeItem(
                prayer = prayer,
                timeFormatted = formatted,
                timestampMillis = prayerCal.timeInMillis
            )
        }

        // Determine the next upcoming Adhan prayer:
        // IMPORTANT: Shuruq (Sunrise) does NOT have an Adhan.
        // The daily Adhans are only the 5 Fard prayers: Fajr, Dhuhr, Asr, Maghrib, Isha.
        val fardItems = items.filter { it.prayer.isFard }
        val nextFard = fardItems.firstOrNull { it.timestampMillis > nowMillis }

        return if (nextFard != null) {
            // There is still a prayer today with upcoming Adhan
            items.map { item ->
                item.copy(isNext = (item.prayer == nextFard.prayer), isTomorrow = false)
            }
        } else {
            // All prayers today have passed!
            // The next Adhan is tomorrow's Fajr!
            val tomorrowCal = (calBase.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val tomorrowRaw = calculateRaw(
                year = tomorrowCal.get(Calendar.YEAR),
                month = tomorrowCal.get(Calendar.MONTH) + 1,
                day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
                latitude = latitude,
                longitude = longitude,
                method = method,
                timeZone = timeZone
            )
            val (tHours, tMinutes) = extractHoursAndMinutes(
                rawHoursDecimal = tomorrowRaw[Prayer.FAJR] ?: 5.0,
                manualOffsetMinutes = manualOffsetMinutes
            )

            val tomorrowFajrCal = (tomorrowCal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, tHours)
                set(Calendar.MINUTE, tMinutes)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            items.map { item ->
                if (item.prayer == Prayer.FAJR) {
                    item.copy(
                        isNext = true,
                        isTomorrow = true,
                        timestampMillis = tomorrowFajrCal.timeInMillis
                    )
                } else {
                    item.copy(isNext = false, isTomorrow = false)
                }
            }
        }
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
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
}
