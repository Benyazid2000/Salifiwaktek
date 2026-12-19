package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.TimeZone

enum class Prayer(
    val id: String,
    val arabicName: String,
    val englishName: String,
    val description: String,
    val isFard: Boolean = true
) {
    FAJR("fajr", "الفجر", "Fajr", "صلاة الفجر", true),
    SHURUQ("shuruq", "الشروق", "Sunrise", "شروق الشمس", false),
    DHUHR("dhuhr", "الظهر", "Dhuhr", "صلاة الظهر", true),
    ASR("asr", "العصر", "Asr", "صلاة العصر", true),
    MAGHRIB("maghrib", "المغرب", "Maghrib", "صلاة المغرب", true),
    ISHA("isha", "العشاء", "Isha", "صلاة العشاء", true);

    val icon: ImageVector
        get() = when (this) {
            FAJR -> Icons.Default.WbTwilight
            SHURUQ -> Icons.Default.Brightness5
            DHUHR -> Icons.Default.WbSunny
            ASR -> Icons.Default.Brightness7
            MAGHRIB -> Icons.Default.Brightness6
            ISHA -> Icons.Default.Bedtime
        }
}

data class PrayerTimeItem(
    val prayer: Prayer,
    val timeFormatted: String, // HH:mm
    val timestampMillis: Long,
    val isCurrent: Boolean = false,
    val isNext: Boolean = false,
    val isTomorrow: Boolean = false
)

enum class CalculationMethod(
    val id: String,
    val displayNameArabic: String,
    val displayNameEnglish: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMin: Int = 0,
    val sunriseAdjustmentMin: Int = 0,
    val dhuhrAdjustmentMin: Int = 6,
    val maghribAdjustmentMin: Int = 0,
    val ishaAdjustmentMin: Int = 0
) {
    MOROCCO(
        id = "morocco",
        displayNameArabic = "وزارة الأوقاف والشؤون الإسلامية (المملكة المغربية)",
        displayNameEnglish = "Morocco Ministry of Islamic Affairs (19° / 17°)",
        fajrAngle = 19.0,
        ishaAngle = 17.0,
        sunriseAdjustmentMin = -3,
        dhuhrAdjustmentMin = 6,
        maghribAdjustmentMin = 5,
        ishaAdjustmentMin = 1
    ),
    UMM_AL_QURA("makkah", "جامعة أم القرى (مكة المكرمة)", "Umm Al-Qura (Makkah)", 18.5, 0.0, ishaIntervalMin = 90),
    MUSLIM_WORLD_LEAGUE("mwl", "رابطة العالم الإسلامي (18°)", "Muslim World League (18°)", 18.0, 17.0),
    UOIF_FRANCE("uoif", "فرنسا (مسلمي فرنسا 12°)", "France UOIF (12°)", 12.0, 12.0),
    EGYPTIAN("egypt", "الهيئة المصرية العامة للمساحة (19.5° / 17.5°)", "Egyptian General Authority (19.5°)", 19.5, 17.5),
    KARACHI("karachi", "جامعة العلوم الإسلامية، كراتشي (18°)", "Islamic Sciences Karachi (18°)", 18.0, 18.0),
    ISNA("isna", "الجمعية الإسلامية لأمريكا الشمالية (ISNA)", "ISNA (North America - 15°)", 15.0, 15.0)
}

data class CityLocation(
    val nameArabic: String,
    val countryArabic: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = "UTC",
    val nameEnglish: String = "",
    val countryEnglish: String = ""
) {
    val displayTitle: String
        get() = "$nameArabic، $countryArabic"

    val displayTitleEnglish: String
        get() = if (nameEnglish.isNotBlank() && countryEnglish.isNotBlank()) {
            "$nameEnglish, $countryEnglish"
        } else {
            displayTitle
        }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        val normalizedQ = q.replace("-", "").replace("'", "").replace(" ", "")
        val fields = listOf(nameArabic, countryArabic, nameEnglish, countryEnglish)
        return fields.any { field ->
            field.contains(q, ignoreCase = true) ||
                field.replace("-", "").replace("'", "").replace(" ", "")
                    .contains(normalizedQ, ignoreCase = true)
        }
    }

    val coordinatesFormatted: String
        get() {
            val latDir = if (latitude >= 0) "N" else "S"
            val lngDir = if (longitude >= 0) "E" else "W"
            return String.format(
                java.util.Locale.US,
                "GPS: %.4f° %s, %.4f° %s",
                kotlin.math.abs(latitude),
                latDir,
                kotlin.math.abs(longitude),
                lngDir
            )
        }

    val isMorocco: Boolean
        get() = countryArabic.contains("المغرب") ||
            countryEnglish.contains("Morocco", ignoreCase = true) ||
            timeZoneId == "Africa/Casablanca" ||
            timeZoneId == "GMT" ||
            timeZoneId == "GMT+1" ||
            (latitude in 20.5..36.2 && longitude in -17.5..-0.95)

    fun getEffectiveTimeZone(isMoroccoGmtPlusOne: Boolean = false): TimeZone {
        return if (isMorocco) {
            if (isMoroccoGmtPlusOne) TimeZone.getTimeZone("GMT+1") else TimeZone.getTimeZone("GMT")
        } else {
            TimeZone.getTimeZone(timeZoneId)
        }
    }

    companion object {
        val DEFAULT_CITIES = listOf(
            CityLocation("الرباط", "المغرب", 34.0209, -6.8416, "GMT", "Rabat", "Morocco"),
            CityLocation("الدار البيضاء", "المغرب", 33.5731, -7.5898, "GMT", "Casablanca", "Morocco"),
            CityLocation("سلا", "المغرب", 34.0531, -6.7985, "GMT", "Salé", "Morocco"),
            CityLocation("تمارة", "المغرب", 33.9267, -6.9122, "GMT", "Temara", "Morocco"),
            CityLocation("القنيطرة", "المغرب", 34.2610, -6.5802, "GMT", "Kenitra", "Morocco"),
            CityLocation("الرشيدية", "المغرب", 31.9314, -4.4266, "GMT", "Errachidia", "Morocco"),
            CityLocation("أرفود", "المغرب", 31.4361, -4.2328, "GMT", "Erfoud", "Morocco"),
            CityLocation("الريصاني", "المغرب", 31.2817, -4.2683, "GMT", "Rissani", "Morocco"),
            CityLocation("كلميمة", "المغرب", 31.6914, -4.9539, "GMT", "Goulmima", "Morocco"),
            CityLocation("مراكش", "المغرب", 31.6295, -7.9811, "GMT", "Marrakech", "Morocco"),
            CityLocation("فاس", "المغرب", 34.0181, -5.0078, "GMT", "Fez", "Morocco"),
            CityLocation("طنجة", "المغرب", 35.7595, -5.8340, "GMT", "Tangier", "Morocco"),
            CityLocation("أكادير", "المغرب", 30.4278, -9.5981, "GMT", "Agadir", "Morocco"),
            CityLocation("وجدة", "المغرب", 34.6805, -1.9076, "GMT", "Oujda", "Morocco"),
            CityLocation("بركان", "المغرب", 34.9200, -2.3200, "GMT", "Berkane", "Morocco"),
            CityLocation("تاوريرت", "المغرب", 34.4073, -2.8973, "GMT", "Taourirt", "Morocco"),
            CityLocation("جرسيف", "المغرب", 34.2257, -3.3536, "GMT", "Guercif", "Morocco"),
            CityLocation("تطوان", "المغرب", 35.5785, -5.3684, "GMT", "Tetouan", "Morocco"),
            CityLocation("مكناس", "المغرب", 33.8938, -5.5516, "GMT", "Meknes", "Morocco"),
            CityLocation("إفران", "المغرب", 33.5228, -5.1110, "GMT", "Ifrane", "Morocco"),
            CityLocation("أزرو", "المغرب", 33.4344, -5.2213, "GMT", "Azrou", "Morocco"),
            CityLocation("بني ملال", "المغرب", 32.3373, -6.3498, "GMT", "Beni Mellal", "Morocco"),
            CityLocation("الفقيه بن صالح", "المغرب", 32.5021, -6.6906, "GMT", "Fquih Ben Salah", "Morocco"),
            CityLocation("قلعة السراغنة", "المغرب", 32.0481, -7.4083, "GMT", "El Kelaa des Sraghna", "Morocco"),
            CityLocation("ورزازات", "المغرب", 30.9335, -6.9370, "GMT", "Ouarzazate", "Morocco"),
            CityLocation("ميدلت", "المغرب", 32.6852, -4.7451, "GMT", "Midelt", "Morocco"),
            CityLocation("تنغير", "المغرب", 31.5147, -5.5328, "GMT", "Tinghir", "Morocco"),
            CityLocation("زاكورة", "المغرب", 30.3324, -5.8384, "GMT", "Zagora", "Morocco"),
            CityLocation("الناظور", "المغرب", 35.1681, -2.9335, "GMT", "Nador", "Morocco"),
            CityLocation("الحسيمة", "المغرب", 35.2517, -3.9372, "GMT", "Al Hoceima", "Morocco"),
            CityLocation("آسفي", "المغرب", 32.2994, -9.2372, "GMT", "Safi", "Morocco"),
            CityLocation("الجديدة", "المغرب", 33.2316, -8.5007, "GMT", "El Jadida", "Morocco"),
            CityLocation("المحمدية", "المغرب", 33.6861, -7.3828, "GMT", "Mohammedia", "Morocco"),
            CityLocation("سطات", "المغرب", 33.0010, -7.6166, "GMT", "Settat", "Morocco"),
            CityLocation("برشيد", "المغرب", 33.2655, -7.5875, "GMT", "Berrechid", "Morocco"),
            CityLocation("خريبكة", "المغرب", 32.8811, -6.9063, "GMT", "Khouribga", "Morocco"),
            CityLocation("خنيفرة", "المغرب", 32.9391, -5.6686, "GMT", "Khenifra", "Morocco"),
            CityLocation("تازة", "المغرب", 34.2139, -4.0088, "GMT", "Taza", "Morocco"),
            CityLocation("الخميسات", "المغرب", 33.8240, -6.0663, "GMT", "Khemisset", "Morocco"),
            CityLocation("سيدي قاسم", "المغرب", 34.2215, -5.7077, "GMT", "Sidi Kacem", "Morocco"),
            CityLocation("سيدي سليمان", "المغرب", 34.2648, -5.9260, "GMT", "Sidi Slimane", "Morocco"),
            CityLocation("القصر الكبير", "المغرب", 35.0005, -5.9037, "GMT", "Ksar El Kebir", "Morocco"),
            CityLocation("وزان", "المغرب", 34.7972, -5.5822, "GMT", "Ouezzane", "Morocco"),
            CityLocation("شفشاون", "المغرب", 35.1688, -5.2636, "GMT", "Chefchaouen", "Morocco"),
            CityLocation("العرائش", "المغرب", 35.1932, -6.1557, "GMT", "Larache", "Morocco"),
            CityLocation("الصويرة", "المغرب", 31.5085, -9.7595, "GMT", "Essaouira", "Morocco"),
            CityLocation("تارودانت", "المغرب", 30.4703, -8.8770, "GMT", "Taroudant", "Morocco"),
            CityLocation("تيزنيت", "المغرب", 29.6974, -9.7316, "GMT", "Tiznit", "Morocco"),
            CityLocation("كلميم", "المغرب", 28.9870, -10.0574, "GMT", "Guelmim", "Morocco"),
            CityLocation("طانطان", "المغرب", 28.4380, -11.1032, "GMT", "Tan-Tan", "Morocco"),
            CityLocation("طرفاية", "المغرب", 27.9392, -12.9260, "GMT", "Tarfaya", "Morocco"),
            CityLocation("العيون", "المغرب", 27.1253, -13.1625, "GMT", "Laayoune", "Morocco"),
            CityLocation("السمارة", "المغرب", 26.7384, -11.6719, "GMT", "Smara", "Morocco"),
            CityLocation("بوجدور", "المغرب", 26.1258, -14.4842, "GMT", "Boujdour", "Morocco"),
            CityLocation("الداخلة", "المغرب", 23.7136, -15.9369, "GMT", "Dakhla", "Morocco"),
            CityLocation("مكة المكرمة", "المملكة العربية السعودية", 21.4225, 39.8262, "Asia/Riyadh", "Makkah", "Saudi Arabia"),
            CityLocation("المدينة المنورة", "المملكة العربية السعودية", 24.4672, 39.6111, "Asia/Riyadh", "Madinah", "Saudi Arabia"),
            CityLocation("الرياض", "المملكة العربية السعودية", 24.7136, 46.6753, "Asia/Riyadh", "Riyadh", "Saudi Arabia"),
            CityLocation("القدس الشريف", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", "Jerusalem", "Palestine"),
            CityLocation("الجزائر العاصمة", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", "Algiers", "Algeria"),
            CityLocation("وهران", "الجزائر", 35.6987, -0.6349, "Africa/Algiers", "Oran", "Algeria"),
            CityLocation("قسنطينة", "الجزائر", 36.3650, 6.6147, "Africa/Algiers", "Constantine", "Algeria"),
            CityLocation("تونس العاصمة", "تونس", 36.8065, 10.1815, "Africa/Tunis", "Tunis", "Tunisia"),
            CityLocation("صفاقس", "تونس", 34.7406, 10.7603, "Africa/Tunis", "Sfax", "Tunisia"),
            CityLocation("القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", "Cairo", "Egypt"),
            CityLocation("الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", "Alexandria", "Egypt"),
            CityLocation("دبي", "الإمارات العربية المتحدة", 25.2048, 55.2708, "Asia/Dubai", "Dubai", "UAE"),
            CityLocation("أبوظبي", "الإمارات العربية المتحدة", 24.4539, 54.3773, "Asia/Dubai", "Abu Dhabi", "UAE"),
            CityLocation("إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", "Istanbul", "Turkey"),
            CityLocation("باريس", "فرنسا", 48.8566, 2.3522, "Europe/Paris", "Paris", "France"),
            CityLocation("مرسيليا", "فرنسا", 43.2965, 5.3698, "Europe/Paris", "Marseille", "France"),
            CityLocation("ليون", "فرنسا", 45.7640, 4.8357, "Europe/Paris", "Lyon", "France"),
            CityLocation("بروكسل", "بلجيكا", 50.8503, 4.3517, "Europe/Brussels", "Brussels", "Belgium"),
            CityLocation("لندن", "المملكة المتحدة", 51.5074, -0.1278, "Europe/London", "London", "United Kingdom"),
            CityLocation("داكار", "السنغال", 14.7167, -17.4677, "Africa/Dakar", "Dakar", "Senegal"),
            CityLocation("مونتريال", "كندا", 45.5017, -73.5673, "America/Toronto", "Montreal", "Canada")
        )

        fun findNearestCity(lat: Double, lng: Double): CityLocation? {
            return DEFAULT_CITIES.minByOrNull { city ->
                val dLat = city.latitude - lat
                val dLng = city.longitude - lng
                dLat * dLat + dLng * dLng
            }?.takeIf { nearest ->
                val dLat = kotlin.math.abs(nearest.latitude - lat)
                val dLng = kotlin.math.abs(nearest.longitude - lng)
                dLat < 0.85 && dLng < 0.85
            }
        }
    }
}
