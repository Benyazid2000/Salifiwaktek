package com.example.data.audio

import com.example.R

data class AdhanVoiceOption(
    val id: String,
    val arabicTitle: String,
    val arabicSubtitle: String,
    val englishTitle: String,
    val englishSubtitle: String,
    val audioUrl: String,
    val rawResId: Int
)

object AdhanCatalog {
    const val DEFAULT_ADHAN_ID = "أذان الحرم المكي"

    val options = listOf(
        AdhanVoiceOption(
            id = "أذان الحرم المكي",
            arabicTitle = "أذان الحرم المكي",
            arabicSubtitle = "تسجيل نقي من المسجد الحرام بمكة المكرمة",
            englishTitle = "Makkah Haram Adhan",
            englishSubtitle = "Pure recitation from Al-Masjid Al-Haram",
            audioUrl = "https://cdn.aladhan.com/audio/adhans/a1.mp3",
            rawResId = R.raw.adhan_makkah
        ),
        AdhanVoiceOption(
            id = "أذان المسجد النبوي",
            arabicTitle = "أذان المسجد النبوي",
            arabicSubtitle = "الأذان الخاشع من المسجد النبوي الشريف",
            englishTitle = "Madinah Nabawi Adhan",
            englishSubtitle = "Serene Adhan from Al-Masjid An-Nabawi",
            audioUrl = "https://cdn.aladhan.com/audio/adhans/a2.mp3",
            rawResId = R.raw.adhan_madinah
        ),
        AdhanVoiceOption(
            id = "أذان المسجد الأقصى",
            arabicTitle = "أذان المسجد الأقصى",
            arabicSubtitle = "أذان مبارك من رحاب المسجد الأقصى بالقدس",
            englishTitle = "Al-Aqsa Mosque Adhan",
            englishSubtitle = "Blessed call to prayer from Al-Aqsa",
            audioUrl = "https://cdn.aladhan.com/audio/adhans/a7.mp3",
            rawResId = R.raw.adhan_alaqsa
        )
    )

    fun getAudioUrl(adhanName: String): String =
        options.firstOrNull { it.id == adhanName }?.audioUrl ?: options.first().audioUrl

    fun getRawResId(adhanName: String): Int =
        options.firstOrNull { it.id == adhanName }?.rawResId ?: options.first().rawResId

    fun getEnglishTitle(adhanName: String): String =
        options.firstOrNull { it.id == adhanName }?.englishTitle ?: options.first().englishTitle
}
