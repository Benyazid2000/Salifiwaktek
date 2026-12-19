package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.calculator.PrayerTimeCalculator
import com.example.data.calculator.QiblaCalculator
import com.example.data.localization.AppLanguage
import com.example.data.localization.LocalizationProvider
import com.example.data.model.CalculationMethod
import com.example.data.repository.MorningDhikrData
import com.example.data.repository.QuranData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue(appName == "صلي في وقتك" || appName == "Prayontime")
    }

    @Test
    fun `localization provider returns valid arabic and english strings`() {
        val ar = LocalizationProvider.get(AppLanguage.ARABIC)
        val en = LocalizationProvider.get(AppLanguage.ENGLISH)

        assertEquals("صلي في وقتك", ar.appName)
        assertEquals("الصلوات", ar.prayerTab)
        assertEquals("Prayers", en.prayerTab)
        assertEquals("Qibla", en.qiblaTab)
    }

    @Test
    fun `prayer times calculation returns all daily prayers`() {
        val cal = Calendar.getInstance()
        val times = PrayerTimeCalculator.calculate(
            calendar = cal,
            latitude = 21.4225, // Makkah
            longitude = 39.8262,
            method = CalculationMethod.UMM_AL_QURA
        )
        assertEquals(6, times.size)
    }

    @Test
    fun `morocco prayer times calculation returns accurate times and valid next adhan`() {
        val tzGmt = java.util.TimeZone.getTimeZone("GMT")
        val calOct2 = Calendar.getInstance(tzGmt).apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 2)
        }
        val timesOct2 = PrayerTimeCalculator.calculate(
            calendar = calOct2,
            latitude = 34.0209, // Rabat
            longitude = -6.8416,
            method = CalculationMethod.MOROCCO,
            timeZone = tzGmt
        )
        val dhuhrOct2 = timesOct2.find { it.prayer == com.example.data.model.Prayer.DHUHR }
        val maghribOct2 = timesOct2.find { it.prayer == com.example.data.model.Prayer.MAGHRIB }
        assertEquals("12:22", dhuhrOct2?.timeFormatted)
        assertEquals("18:16", maghribOct2?.timeFormatted)

        val calOct4 = Calendar.getInstance(tzGmt).apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 4)
        }
        val timesOct4 = PrayerTimeCalculator.calculate(
            calendar = calOct4,
            latitude = 34.0209, // Rabat
            longitude = -6.8416,
            method = CalculationMethod.MOROCCO,
            timeZone = tzGmt
        )
        val dhuhrOct4 = timesOct4.find { it.prayer == com.example.data.model.Prayer.DHUHR }
        assertEquals("12:22", dhuhrOct4?.timeFormatted)
        assertEquals(6, timesOct4.size)
        val nextPrayer = timesOct4.find { it.isNext }
        assertTrue(nextPrayer != null)
    }

    @Test
    fun `kenitra morocco prayer times match official ministry schedule on dec 8 2026`() {
        val tzGmt = java.util.TimeZone.getTimeZone("GMT")
        val calDec8 = Calendar.getInstance(tzGmt).apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 8)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        val times = PrayerTimeCalculator.calculate(
            calendar = calDec8,
            latitude = 34.2610, // Kenitra
            longitude = -6.5802,
            method = CalculationMethod.MOROCCO,
            timeZone = tzGmt
        )
        val byPrayer = times.associateBy { it.prayer }
        assertEquals("05:45", byPrayer[com.example.data.model.Prayer.FAJR]?.timeFormatted)
        assertEquals("07:16", byPrayer[com.example.data.model.Prayer.SHURUQ]?.timeFormatted)
        assertEquals("12:23", byPrayer[com.example.data.model.Prayer.DHUHR]?.timeFormatted)
        assertEquals("14:58", byPrayer[com.example.data.model.Prayer.ASR]?.timeFormatted)
        assertEquals("17:21", byPrayer[com.example.data.model.Prayer.MAGHRIB]?.timeFormatted)
        assertEquals("18:41", byPrayer[com.example.data.model.Prayer.ISHA]?.timeFormatted)
    }

    @Test
    fun `qibla calculation gives valid bearing`() {
        val qibla = QiblaCalculator.calculate(48.8566, 2.3522) // Paris
        assertTrue(qibla.qiblaBearing in 0f..360f)
        assertTrue(qibla.distanceKm > 4000.0)
    }

    @Test
    fun `quran catalog contains all 114 surahs`() {
        assertEquals(114, QuranData.surahs.size)
        assertEquals("الفاتحة", QuranData.getSurah(1)?.arabicName)
        assertEquals("الناس", QuranData.getSurah(114)?.arabicName)
    }

    @Test
    fun `morning adhkar catalog contains complete authentic items`() {
        val adhkar = MorningDhikrData.morningDhikrs
        assertTrue(adhkar.size >= 12)
        assertTrue(adhkar.any { it.id == "kursi" })
        assertTrue(adhkar.any { it.id == "sayyid_istighfar" })
    }

    @Test
    fun `subscription reference pricing is unified in USD across all locales`() {
        val locales = listOf(
            java.util.Locale.US,
            java.util.Locale.FRANCE,
            java.util.Locale.UK,
            java.util.Locale("ar", "MA"),
            java.util.Locale("ar", "SA"),
            java.util.Locale("ar", "AE"),
            java.util.Locale.JAPAN
        )
        locales.forEach { locale ->
            val price = com.example.data.model.SubscriptionPricing.forLocale(locale)
            assertEquals("3.99", price.amount)
            assertEquals("USD", price.currencyCode)
            assertEquals("3.99 USD / month", price.formattedMonthly(false))
            assertTrue(price.formattedMonthly(true).contains("3.99 USD"))
        }

        val forbidden = listOf("DHS", "MAD", "GBP", "EUR", "SAR", "AED", "JPY")
        locales.forEach { locale ->
            val enStrings = LocalizationProvider.get(AppLanguage.ENGLISH, locale)
            val arStrings = LocalizationProvider.get(AppLanguage.ARABIC, locale)
            assertTrue(enStrings.priceMonthly.contains("3.99 USD"))
            assertTrue(arStrings.priceMonthly.contains("3.99 USD"))
            forbidden.forEach { currency ->
                assertFalse(enStrings.priceMonthly.contains(currency, ignoreCase = true))
                assertFalse(arStrings.priceMonthly.contains(currency, ignoreCase = true))
            }
        }
    }

    @Test
    fun `all 114 surahs return non-empty authentic verses offline`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (surahNumber in 1..114) {
            val verses = QuranData.getVersesForSurah(context, surahNumber)
            assertTrue("Surah $surahNumber must have verses", verses.isNotEmpty())
            assertTrue("Surah $surahNumber first verse must not be blank", verses.first().arabicText.isNotBlank())
        }
        val fatiha = QuranData.getVersesForSurah(context, 1)
        assertEquals(7, fatiha.size)
        val baqarah = QuranData.getVersesForSurah(context, 2)
        assertEquals(286, baqarah.size)
        val nas = QuranData.getVersesForSurah(context, 114)
        assertEquals(6, nas.size)
    }

    @Test
    fun `reciter audio urls point to direct https cdn endpoints`() {
        com.example.data.model.Reciter.AVAILABLE_RECITERS.forEach { reciter ->
            val url = reciter.getAudioUrl(1)
            assertTrue(url.startsWith("https://cdn.mp3quran.net/audio/"))
            assertTrue(url.endsWith("/001.mp3"))
        }
    }

    @Test
    fun `adhan preferences persist enable disable toggle and selected muezzin`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(com.example.data.preferences.AdhanPreferences.isAdhanEnabled(context))

        com.example.data.preferences.AdhanPreferences.setAdhanEnabled(context, false)
        assertFalse(com.example.data.preferences.AdhanPreferences.isAdhanEnabled(context))

        com.example.data.preferences.AdhanPreferences.setAdhanEnabled(context, true)
        assertTrue(com.example.data.preferences.AdhanPreferences.isAdhanEnabled(context))

        com.example.data.preferences.AdhanPreferences.setSelectedAdhanName(context, "أذان المسجد النبوي")
        assertEquals("أذان المسجد النبوي", com.example.data.preferences.AdhanPreferences.getSelectedAdhanName(context))

        com.example.data.preferences.AdhanPreferences.setFajrAlarmEnabled(context, false)
        assertFalse(com.example.data.preferences.AdhanPreferences.isFajrAlarmEnabled(context))
    }

    @Test
    fun `adhan catalog provides valid stream urls and offline raw resources for all muezzin voices`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(3, com.example.data.audio.AdhanCatalog.options.size)
        com.example.data.audio.AdhanCatalog.options.forEach { option ->
            assertTrue(option.audioUrl.startsWith("https://cdn.aladhan.com/audio/adhans/"))
            assertTrue(option.audioUrl.endsWith(".mp3"))
            assertTrue(option.rawResId != 0)
            context.resources.openRawResourceFd(option.rawResId).use { afd ->
                assertTrue("Bundled Adhan raw resource must be non-empty", afd.length > 10_000L)
            }
        }
    }

    @Test
    fun `city catalog supports bilingual arabic and english search including over 40 moroccan cities`() {
        val cities = com.example.data.model.CityLocation.DEFAULT_CITIES
        val moroccanCities = cities.filter { it.isMorocco }
        assertTrue("Expected > 14 Moroccan cities, found ${moroccanCities.size}", moroccanCities.size >= 50)
        assertTrue(cities.any { it.matchesQuery("Kenitra") })
        assertTrue(cities.any { it.matchesQuery("القنيطرة") })
        assertTrue(cities.any { it.matchesQuery("Erfoud") })
        assertTrue(cities.any { it.matchesQuery("Temara") })
        assertTrue(cities.any { it.matchesQuery("Berkane") })
        assertTrue(cities.any { it.matchesQuery("Ifrane") })
        assertTrue(cities.any { it.matchesQuery("Laayoune") })
        assertTrue(cities.any { it.matchesQuery("Dakhla") })
        assertTrue(cities.any { it.matchesQuery("Rabat") })
        assertTrue(cities.any { it.matchesQuery("Morocco") })
        assertTrue(cities.any { it.matchesQuery("Casablanca") })
        assertTrue(cities.all { it.nameEnglish.isNotBlank() && it.countryEnglish.isNotBlank() })
    }

    @Test
    fun `main viewmodel normalizes surah search queries and toggles adhan alert state`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        com.example.data.preferences.AdhanPreferences.setAdhanEnabled(app, true)
        val viewModel = com.example.ui.MainViewModel(app)

        viewModel.setSearchQuery("Yasin")
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertTrue(viewModel.filteredSurahs.value.any { it.number == 36 })
        assertTrue(viewModel.filteredSurahs.value.size < 10)

        viewModel.setSearchQuery("Ya-Sin")
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertTrue(viewModel.filteredSurahs.value.any { it.number == 36 })

        viewModel.setSearchQuery("")
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertEquals(114, viewModel.filteredSurahs.value.size)

        assertTrue(viewModel.isAdhanAlertEnabled.value)
        viewModel.setAdhanAlertEnabled(false)
        assertFalse(viewModel.isAdhanAlertEnabled.value)
        assertFalse(com.example.data.preferences.AdhanPreferences.isAdhanEnabled(app))

        viewModel.toggleAdhanAlert()
        assertTrue(viewModel.isAdhanAlertEnabled.value)
        assertTrue(com.example.data.preferences.AdhanPreferences.isAdhanEnabled(app))
    }

    @Test
    fun `errachidia morocco is in city catalog with valid gps coordinates and prayer schedule`() {
        val cities = com.example.data.model.CityLocation.DEFAULT_CITIES
        val errachidia = cities.find { it.matchesQuery("Errachidia") }
        assertTrue("Errachidia must exist in DEFAULT_CITIES", errachidia != null)
        assertEquals("الرشيدية", errachidia?.nameArabic)
        assertTrue(errachidia!!.matchesQuery("الرشيدية"))
        assertTrue(errachidia.isMorocco)
        assertTrue(errachidia.coordinatesFormatted.contains("W"))
        assertFalse(errachidia.coordinatesFormatted.contains("-"))

        val nearest = com.example.data.model.CityLocation.findNearestCity(31.94, -4.43)
        assertEquals("الرشيدية", nearest?.nameArabic)

        val tzGmt = java.util.TimeZone.getTimeZone("GMT")
        val calDec8 = Calendar.getInstance(tzGmt).apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 8)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        val errachidiaTimes = PrayerTimeCalculator.calculate(
            calendar = calDec8,
            latitude = errachidia.latitude,
            longitude = errachidia.longitude,
            method = CalculationMethod.MOROCCO,
            timeZone = tzGmt
        )
        assertEquals(6, errachidiaTimes.size)
        for (i in 0 until errachidiaTimes.size - 1) {
            assertTrue(
                "Prayer ${errachidiaTimes[i].prayer} (${errachidiaTimes[i].timeFormatted}) should precede ${errachidiaTimes[i + 1].prayer} (${errachidiaTimes[i + 1].timeFormatted})",
                errachidiaTimes[i].timeFormatted < errachidiaTimes[i + 1].timeFormatted
            )
        }

        val rabat = cities.first { it.matchesQuery("Rabat") }
        val rabatTimes = PrayerTimeCalculator.calculate(
            calendar = calDec8,
            latitude = rabat.latitude,
            longitude = rabat.longitude,
            method = CalculationMethod.MOROCCO,
            timeZone = tzGmt
        )
        assertTrue(
            "Errachidia Dhuhr must differ from Rabat Dhuhr",
            errachidiaTimes[2].timeFormatted != rabatTimes[2].timeFormatted
        )
    }

    @Test
    fun `gps location and selected city persist across viewmodel recreation`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val gpsResult = com.example.data.location.GpsResolutionResult.Success(
            latitude = 31.9314,
            longitude = -4.4266,
            labelArabic = "الرشيدية (GPS)",
            labelEnglish = "Errachidia (GPS)",
            countryArabic = "المغرب",
            countryEnglish = "Morocco"
        )

        val vm1 = com.example.ui.MainViewModel(app)
        vm1.setLanguage(AppLanguage.ENGLISH)
        vm1.setGpsLocation(gpsResult)

        val vm2 = com.example.ui.MainViewModel(app)
        assertEquals(AppLanguage.ENGLISH, vm2.currentLanguage.value)
        assertEquals(31.9314, vm2.selectedCity.value.latitude, 0.0001)
        assertEquals(-4.4266, vm2.selectedCity.value.longitude, 0.0001)
        assertEquals("الرشيدية (GPS)", vm2.selectedCity.value.nameArabic)
        assertEquals("Errachidia (GPS)", vm2.selectedCity.value.nameEnglish)
        assertEquals("Morocco", vm2.selectedCity.value.countryEnglish)
        assertTrue(vm2.selectedCity.value.isMorocco)
    }
}
