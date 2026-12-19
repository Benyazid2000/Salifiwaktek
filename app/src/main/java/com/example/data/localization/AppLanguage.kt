package com.example.data.localization

import com.example.data.model.SubscriptionPricing
import java.util.Locale

enum class AppLanguage(val code: String, val labelArabic: String, val labelEnglish: String) {
    ARABIC("ar", "العربية", "Arabic"),
    ENGLISH("en", "الإنجليزية", "English")
}

data class LocalizedStrings(
    val appName: String,
    val prayerTab: String,
    val qiblaTab: String,
    val quranTab: String,
    val tasbihTab: String,
    val nextPrayer: String,
    val timeRemaining: String,
    val todaysPrayers: String,
    val calculationMethod: String,
    val next: String,
    val adhan: String,
    val listen: String,
    val stop: String,
    val pause: String,
    val selectCity: String,
    val useGps: String,
    val searchCity: String,
    val qiblaTitle: String,
    val qiblaAngle: String,
    val distanceToMakkah: String,
    val kmUnit: String,
    val alignedMessage: String,
    val deviceHeading: String,
    val compassSimulation: String,
    val compassHint: String,
    val quranTitle: String,
    val quranSubtitle: String,
    val chooseReciter: String,
    val searchSurah: String,
    val allSurahs: String,
    val makki: String,
    val madani: String,
    val verses: String,
    val morningAdhkar: String,
    val digitalTasbih: String,
    val blessedMorningAdhkar: String,
    val completed: String,
    val reset: String,
    val tapToCount: String,
    val resetCounter: String,
    val totalDhikr: String,
    val freeTarget: String,
    val subscriptionPlus: String,
    val priceMonthly: String,
    val changeLanguage: String
)

object LocalizationProvider {

    val arabicStrings = LocalizedStrings(
        appName = "صلي في وقتك",
        prayerTab = "الصلوات",
        qiblaTab = "القبلة",
        quranTab = "القرآن",
        tasbihTab = "الأذكار",
        nextPrayer = "الصلاة القادمة",
        timeRemaining = "الوقت المتبقي للأذان",
        todaysPrayers = "مواقيت صلوات اليوم",
        calculationMethod = "طريقة الحساب",
        next = "القادمة",
        adhan = "الأذان",
        listen = "استماع",
        stop = "إيقاف",
        pause = "إيقاف مؤقت",
        selectCity = "اختيار المدينة",
        useGps = "تحديد موقعي تلقائياً (GPS)",
        searchCity = "بحث عن مدينة (مكة، الرباط، القاهرة...)",
        qiblaTitle = "تحديد اتجاه القبلة المشرفة",
        qiblaAngle = "زاوية القبلة",
        distanceToMakkah = "المسافة إلى مكة",
        kmUnit = "كم",
        alignedMessage = "الله أكبر! أنت باتجاه الكعبة المشرفة",
        deviceHeading = "الاتجاه الحالي للجهاز: ",
        compassSimulation = "تحريك البوصلة (محاكاة الاتجاه)",
        compassHint = "حرّك الهاتف أو استخدم الشريط لمطابقة مؤشر القبلة مع الكعبة المشرفة",
        quranTitle = "القرآن الكريم",
        quranSubtitle = "تلاوة صوتية مباركة وترتيل لجميع السور",
        chooseReciter = "اختر القارئ المفضل",
        searchSurah = "ابحث عن سورة (الفاتحة، البقرة، يس...)",
        allSurahs = "جميع السور",
        makki = "مكية",
        madani = "مدنية",
        verses = "آيات",
        morningAdhkar = "أذكار الصباح",
        digitalTasbih = "المسبحة الإلكترونية",
        blessedMorningAdhkar = "أذكار الصباح المباركة",
        completed = "مكتمل",
        reset = "إعادة تعيين",
        tapToCount = "المس للتسبيح",
        resetCounter = "تصفير العداد",
        totalDhikr = "مجموع التسبيحات",
        freeTarget = "بدون هدف",
        subscriptionPlus = "صلي في وقتك",
        priceMonthly = SubscriptionPricing.forLocale().formattedMonthly(isArabic = true),
        changeLanguage = "تغيير اللغة"
    )

    val englishStrings = LocalizedStrings(
        appName = "Prayontime",
        prayerTab = "Prayers",
        qiblaTab = "Qibla",
        quranTab = "Quran",
        tasbihTab = "Adhkar",
        nextPrayer = "Next Prayer",
        timeRemaining = "Time Remaining Until Adhan",
        todaysPrayers = "Today's Prayer Times",
        calculationMethod = "Calculation Method",
        next = "Next",
        adhan = "Adhan",
        listen = "Listen",
        stop = "Stop",
        pause = "Pause",
        selectCity = "Select City",
        useGps = "Use Current Location (GPS)",
        searchCity = "Search city (Makkah, Paris, Cairo...)",
        qiblaTitle = "Qibla Compass Direction",
        qiblaAngle = "Qibla Bearing",
        distanceToMakkah = "Distance to Makkah",
        kmUnit = "km",
        alignedMessage = "Allahu Akbar! Facing the Holy Kaaba",
        deviceHeading = "Current Device Heading: ",
        compassSimulation = "Manual Compass Simulation",
        compassHint = "Rotate your device or slider until aligned with the Kaaba",
        quranTitle = "The Holy Quran",
        quranSubtitle = "Blessed audio recitations for all 114 Surahs",
        chooseReciter = "Choose Reciter",
        searchSurah = "Search Surah (Al-Fatiha, Al-Baqarah...)",
        allSurahs = "All Surahs",
        makki = "Meccan",
        madani = "Medinan",
        verses = "Verses",
        morningAdhkar = "Morning Adhkar",
        digitalTasbih = "Digital Tasbih",
        blessedMorningAdhkar = "Blessed Morning Adhkar",
        completed = "Completed",
        reset = "Reset",
        tapToCount = "Tap to Count",
        resetCounter = "Reset Counter",
        totalDhikr = "Total Session Count",
        freeTarget = "Free",
        subscriptionPlus = "Prayontime",
        priceMonthly = SubscriptionPricing.forLocale().formattedMonthly(isArabic = false),
        changeLanguage = "Change Language"
    )

    fun get(language: AppLanguage, locale: Locale = Locale.getDefault()): LocalizedStrings {
        val unified = SubscriptionPricing.forLocale(locale)
        return when (language) {
            AppLanguage.ARABIC -> arabicStrings.copy(
                priceMonthly = unified.formattedMonthly(isArabic = true)
            )
            AppLanguage.ENGLISH -> englishStrings.copy(
                priceMonthly = unified.formattedMonthly(isArabic = false)
            )
        }
    }
}
