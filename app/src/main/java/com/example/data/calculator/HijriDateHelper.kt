package com.example.data.calculator

import java.util.Calendar

data class HijriDate(
    val day: Int,
    val monthNumber: Int,
    val monthNameArabic: String,
    val monthNameFrench: String,
    val year: Int
) {
    val formattedFrench: String
        get() = "$day $monthNameFrench $year H"

    val formattedArabic: String
        get() = "$day $monthNameArabic $year هـ"
}

object HijriDateHelper {

    private val HIJRI_MONTHS_FRENCH = arrayOf(
        "Mouharram", "Safar", "Rabi' al-Awwal", "Rabi' ath-Thani",
        "Joumada al-Oula", "Joumada ath-Thaniya", "Rajab", "Cha'bane",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )

    private val HIJRI_MONTHS_ARABIC = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    /**
     * Converts a Gregorian calendar date to approximate Islamic Hijri date using Kuwaiti algorithm.
     */
    fun getHijriDate(calendar: Calendar = Calendar.getInstance()): HijriDate {
        var day = calendar.get(Calendar.DAY_OF_MONTH)
        var month = calendar.get(Calendar.MONTH) // 0-based
        var year = calendar.get(Calendar.YEAR)

        var m = month + 1
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }

        val a = Math.floor(y / 100.0)
        val b = 2 - a + Math.floor(a / 4.0)
        val jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5

        val z = jd - 1948440.0 + 10632.0
        val n = Math.floor((z - 1) / 10631.0)
        val z2 = z - 10631.0 * n + 354.0
        val j = (Math.floor((10985.0 - z2) / 5316.0)) * (Math.floor((50.0 * z2) / 17719.0)) +
                (Math.floor(z2 / 5670.0)) * (Math.floor((43.0 * z2) / 15238.0))
        val z3 = z2 - (Math.floor((30.0 - j) / 15.0)) * (Math.floor((17719.0 * j) / 50.0)) -
                (Math.floor(j / 16.0)) * (Math.floor((15238.0 * j) / 43.0)) + 29
        val mHijri = Math.floor((24.0 * z3) / 709.0).toInt()
        val dHijri = (z3 - Math.floor((709.0 * mHijri) / 24.0)).toInt()
        val yHijri = (30 * n + j - 30).toInt()

        val monthIdx = (mHijri - 1).coerceIn(0, 11)

        return HijriDate(
            day = dHijri.coerceIn(1, 30),
            monthNumber = mHijri,
            monthNameArabic = HIJRI_MONTHS_ARABIC[monthIdx],
            monthNameFrench = HIJRI_MONTHS_FRENCH[monthIdx],
            year = yHijri
        )
    }
}
