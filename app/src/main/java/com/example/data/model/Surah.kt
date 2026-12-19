package com.example.data.model

enum class RevelationType(val arabicLabel: String) {
    MAKKI("مكية"),
    MADANI("مدنية")
}

data class Verse(
    val number: Int,
    val arabicText: String,
    val translation: String = "",
    val transliteration: String = ""
)

data class Surah(
    val number: Int,
    val arabicName: String,
    val frenchName: String,
    val frenchMeaning: String,
    val versesCount: Int,
    val revelationType: RevelationType,
    val sampleVerses: List<Verse> = emptyList()
) {
    val formattedNumber: String
        get() = String.format("%03d", number)

    val subtitleArabic: String
        get() = "${revelationType.arabicLabel} • $versesCount آية"
}

data class Reciter(
    val id: String,
    val nameArabic: String,
    val riwayahArabic: String,
    val baseUrl: String
) {
    fun getAudioUrl(surahNumber: Int): String {
        return "$baseUrl${String.format("%03d.mp3", surahNumber)}"
    }

    companion object {
        val AVAILABLE_RECITERS = listOf(
            Reciter(
                id = "afasy",
                nameArabic = "مشاري راشد العفاسي",
                riwayahArabic = "حفص عن عاصم - مرتل",
                baseUrl = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/"
            ),
            Reciter(
                id = "basit",
                nameArabic = "عبد الباسط عبد الصمد",
                riwayahArabic = "المصحف المرتل",
                baseUrl = "https://cdn.mp3quran.net/audio/abdulbasit-abdulsamad/r3/"
            ),
            Reciter(
                id = "ghamdi",
                nameArabic = "سعد الغامدي",
                riwayahArabic = "حفص عن عاصم",
                baseUrl = "https://cdn.mp3quran.net/audio/saad-ghamdi/r1/"
            ),
            Reciter(
                id = "maher",
                nameArabic = "ماهر المعيقلي",
                riwayahArabic = "إمام المسجد الحرام",
                baseUrl = "https://cdn.mp3quran.net/audio/maher-muaiqly/r1/"
            ),
            Reciter(
                id = "shatri",
                nameArabic = "أبو بكر الشاطري",
                riwayahArabic = "حفص عن عاصم",
                baseUrl = "https://cdn.mp3quran.net/audio/abubakr-shatri/r1/"
            ),
            Reciter(
                id = "husary",
                nameArabic = "محمود خليل الحصري",
                riwayahArabic = "المصحف المرتل برواية حفص",
                baseUrl = "https://cdn.mp3quran.net/audio/mahmoud-husary/r1/"
            )
        )
    }
}
