package com.example.data.calculator

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class QiblaInfo(
    val qiblaBearing: Float,      // Qibla direction in degrees relative to true North (0..360)
    val distanceKm: Double,       // Distance to Kaaba in kilometers
    val cardinalDirectionArabic: String // e.g. "شرق - جنوب شرق (119°)"
)

object QiblaCalculator {
    const val MECCA_LAT = 21.422487
    const val MECCA_LNG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates the Qibla angle (bearing from True North to the Kaaba)
     * and the direct geodesic distance to Mecca.
     */
    fun calculate(userLat: Double, userLng: Double): QiblaInfo {
        val lat1Rad = Math.toRadians(userLat)
        val lat2Rad = Math.toRadians(MECCA_LAT)
        val dLngRad = Math.toRadians(MECCA_LNG - userLng)

        val y = sin(dLngRad)
        val x = cos(lat1Rad) * tan(lat2Rad) - sin(lat1Rad) * cos(dLngRad)
        val initialBearingRad = atan2(y, x)
        val bearingDeg = ((Math.toDegrees(initialBearingRad) + 360.0) % 360.0).toFloat()

        // Haversine formula for distance
        val dLatRad = lat2Rad - lat1Rad
        val a = sin(dLatRad / 2) * sin(dLatRad / 2) +
                cos(lat1Rad) * cos(lat2Rad) *
                sin(dLngRad / 2) * sin(dLngRad / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val distance = EARTH_RADIUS_KM * c

        val cardinal = getCardinalDirectionArabic(bearingDeg)

        return QiblaInfo(
            qiblaBearing = bearingDeg,
            distanceKm = distance,
            cardinalDirectionArabic = cardinal
        )
    }

    private fun getCardinalDirectionArabic(deg: Float): String {
        val directions = arrayOf(
            "الشمال", "شمال - شمال شرق", "شمال شرق", "شرق - شمال شرق",
            "الشرق", "شرق - جنوب شرق", "جنوب شرق", "جنوب - جنوب شرق",
            "الجنوب", "جنوب - جنوب غرب", "جنوب غرب", "غرب - جنوب غرب",
            "الغرب", "غرب - شمال غرب", "شمال غرب", "شمال - شمال غرب"
        )
        val index = (((deg + 11.25f) % 360) / 22.5f).toInt()
        return directions[index.coerceIn(0, directions.size - 1)]
    }
}
