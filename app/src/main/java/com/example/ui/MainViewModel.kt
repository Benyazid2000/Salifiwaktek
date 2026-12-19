package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.AdhanAlarmScheduler
import com.example.data.audio.AdhanCatalog
import com.example.data.audio.AdhanNotificationHelper
import com.example.data.audio.AdhanPlaybackService
import com.example.data.audio.PlayerState
import com.example.data.audio.QuranAudioPlayer
import com.example.data.preferences.AdhanPreferences
import com.example.data.calculator.HijriDate
import com.example.data.calculator.HijriDateHelper
import com.example.data.calculator.PrayerTimeCalculator
import com.example.data.calculator.QiblaCalculator
import com.example.data.calculator.QiblaInfo
import com.example.data.localization.AppLanguage
import com.example.data.localization.LocalizationProvider
import com.example.data.localization.LocalizedStrings
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.DhikrItem
import com.example.data.model.FajrMonitorInfo
import com.example.data.model.MorningDhikr
import com.example.data.model.Prayer
import com.example.data.model.PrayerTimeItem
import com.example.data.model.Reciter
import com.example.data.model.RevelationType
import com.example.data.model.Surah
import com.example.data.repository.MorningDhikrData
import com.example.data.repository.QuranData
import com.example.data.sensor.CompassSensorManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class AppTab(val id: String) {
    PRAYER("prayer"),
    QIBLA("qibla"),
    QURAN("quran"),
    TASBIH("tasbih")
}

data class NextPrayerCountdown(
    val prayer: Prayer,
    val prayerTimeFormatted: String,
    val remainingFormattedArabic: String,
    val progressRatio: Float,
    val isTomorrow: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val audioPlayer = QuranAudioPlayer(application.applicationContext)
    private val compassSensor = CompassSensorManager(application.applicationContext)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    // Language state (Arabic / English)
    private val initialLanguage = if (AdhanPreferences.getLanguageCode(application) == "en") {
        AppLanguage.ENGLISH
    } else {
        AppLanguage.ARABIC
    }
    private val _currentLanguage = MutableStateFlow(initialLanguage)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _strings = MutableStateFlow(LocalizationProvider.get(initialLanguage))
    val strings: StateFlow<LocalizedStrings> = _strings.asStateFlow()

    // Navigation
    private val _selectedTab = MutableStateFlow(AppTab.PRAYER)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    // Location & Calculation (Restored from preferences; defaults to Morocco Ministry of Habous Method)
    private val initialCity = AdhanPreferences.getSavedCity(application)
    private val _selectedCity = MutableStateFlow(initialCity)
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    // Morocco time strictly regulated on 0 Greenwich line (GMT+0)
    private val _isMoroccoGmtPlusOne = MutableStateFlow(AdhanPreferences.isMoroccoGmtPlusOne(application))
    val isMoroccoGmtPlusOne: StateFlow<Boolean> = _isMoroccoGmtPlusOne.asStateFlow()

    // Manual minute calibration offset (defaults to 0 for exact GPS calculation)
    private val _manualMinuteOffset = MutableStateFlow(AdhanPreferences.getManualOffsetMinutes(application))
    val manualMinuteOffset: StateFlow<Int> = _manualMinuteOffset.asStateFlow()

    private val _currentCityTime = MutableStateFlow("")
    val currentCityTime: StateFlow<String> = _currentCityTime.asStateFlow()

    private val _calculationMethod = MutableStateFlow(AdhanPreferences.getSavedCalculationMethod(application))
    val calculationMethod: StateFlow<CalculationMethod> = _calculationMethod.asStateFlow()

    // Prayer times & Countdown
    private val _prayerTimes = MutableStateFlow<List<PrayerTimeItem>>(emptyList())
    val prayerTimes: StateFlow<List<PrayerTimeItem>> = _prayerTimes.asStateFlow()

    private val _nextPrayerCountdown = MutableStateFlow<NextPrayerCountdown?>(null)
    val nextPrayerCountdown: StateFlow<NextPrayerCountdown?> = _nextPrayerCountdown.asStateFlow()

    // Dedicated Fajr Prayer & Suhoor Monitor
    private val _fajrMonitorInfo = MutableStateFlow<FajrMonitorInfo?>(null)
    val fajrMonitorInfo: StateFlow<FajrMonitorInfo?> = _fajrMonitorInfo.asStateFlow()

    private val _isFajrAlarmEnabled = MutableStateFlow(AdhanPreferences.isFajrAlarmEnabled(application))
    val isFajrAlarmEnabled: StateFlow<Boolean> = _isFajrAlarmEnabled.asStateFlow()

    // Global Automatic Adhan Voice at Prayer Time (ON/OFF toggle)
    private val _isAdhanAlertEnabled = MutableStateFlow(AdhanPreferences.isAdhanEnabled(application))
    val isAdhanAlertEnabled: StateFlow<Boolean> = _isAdhanAlertEnabled.asStateFlow()

    private val _selectedAdhanName = MutableStateFlow(AdhanPreferences.getSelectedAdhanName(application))
    val selectedAdhanName: StateFlow<String> = _selectedAdhanName.asStateFlow()

    private val _currentTriggeredPrayer = MutableStateFlow<Prayer?>(null)
    val currentTriggeredPrayer: StateFlow<Prayer?> = _currentTriggeredPrayer.asStateFlow()

    private val _hijriDate = MutableStateFlow(HijriDateHelper.getHijriDate())
    val hijriDate: StateFlow<HijriDate> = _hijriDate.asStateFlow()

    private val _gregorianDateFormatted = MutableStateFlow("")
    val gregorianDateFormatted: StateFlow<String> = _gregorianDateFormatted.asStateFlow()

    // Qibla Compass
    val azimuth: StateFlow<Float> = compassSensor.azimuth
    val hasCompassSensor: StateFlow<Boolean> = compassSensor.hasSensor

    private val _qiblaInfo = MutableStateFlow(
        QiblaCalculator.calculate(
            initialCity.latitude,
            initialCity.longitude
        )
    )
    val qiblaInfo: StateFlow<QiblaInfo> = _qiblaInfo.asStateFlow()

    private var wasAligned = false

    // Quran State
    val playerState: StateFlow<PlayerState> = audioPlayer.state

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _revelationFilter = MutableStateFlow<RevelationType?>(null)
    val revelationFilter: StateFlow<RevelationType?> = _revelationFilter.asStateFlow()

    val filteredSurahs: StateFlow<List<Surah>> = combine(
        _searchQuery,
        _revelationFilter
    ) { query, revFilter ->
        QuranData.surahs.filter { surah ->
            val matchesFilter = revFilter == null || surah.revelationType == revFilter
            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                val clean = query.trim()
                val normalizedClean = clean.replace("-", "").replace("'", "").replace(" ", "")
                surah.arabicName.contains(clean) ||
                    surah.frenchName.contains(clean, ignoreCase = true) ||
                    surah.frenchName.replace("-", "").replace("'", "").replace(" ", "")
                        .contains(normalizedClean, ignoreCase = true) ||
                    surah.number.toString() == clean
            }
            matchesFilter && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, QuranData.surahs)

    private val _selectedSurahForReading = MutableStateFlow<Surah?>(null)
    val selectedSurahForReading: StateFlow<Surah?> = _selectedSurahForReading.asStateFlow()

    // Tasbih State
    private val _currentDhikr = MutableStateFlow(DhikrItem.PRESETS.first())
    val currentDhikr: StateFlow<DhikrItem> = _currentDhikr.asStateFlow()

    private val _dhikrCount = MutableStateFlow(0)
    val dhikrCount: StateFlow<Int> = _dhikrCount.asStateFlow()

    private val _dhikrTarget = MutableStateFlow(33)
    val dhikrTarget: StateFlow<Int> = _dhikrTarget.asStateFlow()

    private val _totalDhikrSession = MutableStateFlow(0)
    val totalDhikrSession: StateFlow<Int> = _totalDhikrSession.asStateFlow()

    // Morning Adhkar State (أذكار الصباح)
    private val _morningDhikrs = MutableStateFlow(MorningDhikrData.morningDhikrs)
    val morningDhikrs: StateFlow<List<MorningDhikr>> = _morningDhikrs.asStateFlow()

    // Ticker Job
    private var tickerJob: Job? = null

    init {
        AdhanNotificationHelper.ensureChannel(application)
        updateDateStrings()
        refreshPrayerTimes()
        startLivePrayerCountdown()
        compassSensor.startListening()
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            QuranData.preload(application)
        }
    }

    fun refreshLocalizedPricing() {
        _strings.value = LocalizationProvider.get(_currentLanguage.value)
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        _strings.value = LocalizationProvider.get(language)
        AdhanPreferences.setLanguageCode(getApplication(), if (language == AppLanguage.ENGLISH) "en" else "ar")
        updateDateStrings()
    }

    fun toggleLanguage() {
        val next = if (_currentLanguage.value == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
        setLanguage(next)
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setCity(city: CityLocation) {
        _selectedCity.value = city
        if (city.isMorocco) {
            _isMoroccoGmtPlusOne.value = false // 0 ligne Greenwich (GMT+0)
            _calculationMethod.value = CalculationMethod.MOROCCO
        }
        _qiblaInfo.value = QiblaCalculator.calculate(city.latitude, city.longitude)
        refreshPrayerTimes()
    }

    fun setGpsLocation(result: com.example.data.location.GpsResolutionResult.Success) {
        setCustomLocation(
            name = result.labelArabic,
            lat = result.latitude,
            lng = result.longitude,
            englishName = result.labelEnglish,
            countryArabic = result.countryArabic,
            countryEnglish = result.countryEnglish
        )
    }

    fun setCustomLocation(
        name: String,
        lat: Double,
        lng: Double,
        englishName: String? = null,
        countryArabic: String? = null,
        countryEnglish: String? = null
    ) {
        val isInMorocco = (lat in 20.5..36.2 && lng in -17.5..-0.95)
        val nearestCity = CityLocation.findNearestCity(lat, lng)
        val resolvedName = if (name.isBlank() || name == "موقعي الحالي") {
            if (nearestCity != null) "${nearestCity.nameArabic} (GPS)"
            else if (isInMorocco) "موقعي بالمغرب (GPS)"
            else "موقعي الحالي (GPS)"
        } else {
            name
        }
        val country = countryArabic?.takeIf { it.isNotBlank() }
            ?: if (isInMorocco) "المغرب" else (nearestCity?.countryArabic ?: "موقعي الحالي")
        val nameEn = englishName?.takeIf { it.isNotBlank() }
            ?: nearestCity?.nameEnglish?.takeIf { it.isNotBlank() }?.let { "$it (GPS)" }
            ?: resolvedName
        val countryEn = countryEnglish?.takeIf { it.isNotBlank() }
            ?: if (isInMorocco) "Morocco" else (nearestCity?.countryEnglish ?: "Current Location")
        val tz = if (isInMorocco) {
            _isMoroccoGmtPlusOne.value = false // Strictly 0 ligne Greenwich (GMT+0)
            "GMT"
        } else {
            nearestCity?.timeZoneId ?: TimeZone.getDefault().id
        }
        val custom = CityLocation(resolvedName, country, lat, lng, tz, nameEn, countryEn)
        _selectedCity.value = custom
        if (isInMorocco) {
            _calculationMethod.value = CalculationMethod.MOROCCO
        }
        _qiblaInfo.value = QiblaCalculator.calculate(lat, lng)
        triggerHapticFeedback(pattern = true)
        refreshPrayerTimes()
    }

    fun adjustManualMinutes(delta: Int) {
        _manualMinuteOffset.value = (_manualMinuteOffset.value + delta).coerceIn(-30, 30)
        triggerHapticFeedback(pattern = false)
        refreshPrayerTimes()
    }

    fun resetManualMinutes() {
        _manualMinuteOffset.value = 0
        triggerHapticFeedback(pattern = true)
        refreshPrayerTimes()
    }

    fun setCalculationMethod(method: CalculationMethod) {
        _calculationMethod.value = method
        refreshPrayerTimes()
    }

    fun setSimulatedAzimuth(deg: Float) {
        compassSensor.setSimulatedAzimuth(deg)
        checkQiblaAlignment(deg)
    }

    fun checkQiblaAlignment(deviceAzimuth: Float) {
        val qiblaBearing = _qiblaInfo.value.qiblaBearing
        var diff = abs(deviceAzimuth - qiblaBearing)
        if (diff > 180f) diff = 360f - diff

        val isAligned = diff < 4.0f
        if (isAligned && !wasAligned) {
            triggerHapticFeedback(pattern = true)
        }
        wasAligned = isAligned
    }

    fun toggleMoroccoTimezone() {
        val next = !_isMoroccoGmtPlusOne.value
        _isMoroccoGmtPlusOne.value = next
        triggerHapticFeedback(pattern = true)
        updateCityLiveTime()
        refreshPrayerTimes()
    }

    private fun updateCityLiveTime() {
        val city = _selectedCity.value
        val effectiveTz = city.getEffectiveTimeZone(_isMoroccoGmtPlusOne.value)
        val cal = Calendar.getInstance(effectiveTz)
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.timeZone = effectiveTz
        _currentCityTime.value = sdf.format(cal.time)
    }

    // --- PRAYER TIMES REFRESH ---
    fun refreshPrayerTimes() {
        val city = _selectedCity.value
        val method = _calculationMethod.value
        val effectiveTz = city.getEffectiveTimeZone(_isMoroccoGmtPlusOne.value)
        val cal = Calendar.getInstance(effectiveTz)

        val times = PrayerTimeCalculator.calculate(
            calendar = cal,
            latitude = city.latitude,
            longitude = city.longitude,
            method = method,
            timeZone = effectiveTz,
            manualOffsetMinutes = _manualMinuteOffset.value
        )
        _prayerTimes.value = times
        updateCountdownState(times)
        updateCityLiveTime()

        val appCtx = getApplication<Application>()
        AdhanPreferences.savePrayerScheduleConfig(
            context = appCtx,
            city = city,
            method = method,
            isMoroccoGmtPlusOne = _isMoroccoGmtPlusOne.value,
            manualOffsetMinutes = _manualMinuteOffset.value
        )
        AdhanAlarmScheduler.rescheduleAll(appCtx)
    }

    private fun startLivePrayerCountdown() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                updateCityLiveTime()
                updateCountdownState(_prayerTimes.value)
                checkQiblaAlignment(azimuth.value)
                delay(1000)
            }
        }
    }

    private fun updateCountdownState(items: List<PrayerTimeItem>) {
        if (items.isEmpty()) return

        val now = System.currentTimeMillis()
        checkAndTriggerPrayerTimeAdhan(items, now)

        val nextItem = items.find { it.isNext } ?: items.first()

        var remainingMillis = nextItem.timestampMillis - now
        if (remainingMillis < 0) {
            refreshPrayerTimes()
            return
        }

        val totalSeconds = remainingMillis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        val formatted = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)

        _nextPrayerCountdown.value = NextPrayerCountdown(
            prayer = nextItem.prayer,
            prayerTimeFormatted = nextItem.timeFormatted,
            remainingFormattedArabic = formatted,
            progressRatio = 0.5f,
            isTomorrow = nextItem.isTomorrow
        )

        // Calculate dedicated Fajr & Suhoor monitor state
        val fajrItem = items.find { it.prayer == Prayer.FAJR }
        if (fajrItem != null) {
            val fajrRemaining = if (fajrItem.isTomorrow) {
                fajrItem.timestampMillis - now
            } else if (fajrItem.timestampMillis > now) {
                fajrItem.timestampMillis - now
            } else {
                (fajrItem.timestampMillis + 24 * 60 * 60 * 1000L) - now
            }

            val isTomorrowFajr = fajrItem.isTomorrow || fajrItem.timestampMillis <= now
            val fTotalSec = (fajrRemaining / 1000).coerceAtLeast(0)
            val fHours = fTotalSec / 3600
            val fMins = (fTotalSec % 3600) / 60
            val fSecs = fTotalSec % 60
            val fRemainingFormatted = String.format(Locale.getDefault(), "%02d:%02d:%02d", fHours, fMins, fSecs)

            // Imsak time is 15 minutes before Fajr
            val imsakCal = Calendar.getInstance().apply {
                timeInMillis = fajrItem.timestampMillis - (15 * 60 * 1000L)
            }
            val imsakFormatted = String.format(Locale.getDefault(), "%02d:%02d", imsakCal.get(Calendar.HOUR_OF_DAY), imsakCal.get(Calendar.MINUTE))

            _fajrMonitorInfo.value = FajrMonitorInfo(
                fajrTimeFormatted = fajrItem.timeFormatted,
                remainingFormatted = fRemainingFormatted,
                remainingMillis = fajrRemaining,
                isTomorrow = isTomorrowFajr,
                imsakTimeFormatted = imsakFormatted,
                isAlarmActive = _isFajrAlarmEnabled.value
            )
        }
    }

    private fun checkAndTriggerPrayerTimeAdhan(items: List<PrayerTimeItem>, nowMillis: Long) {
        if (!_isAdhanAlertEnabled.value) return

        val appCtx = getApplication<Application>()
        val lastTriggeredTs = AdhanPreferences.getLastTriggeredTimestamp(appCtx)

        val duePrayer = items.firstOrNull { item ->
            item.prayer.isFard &&
                !(item.prayer == Prayer.FAJR && !_isFajrAlarmEnabled.value) &&
                nowMillis >= item.timestampMillis &&
                nowMillis < item.timestampMillis + 60_000L &&
                abs(item.timestampMillis - lastTriggeredTs) >= 45_000L
        } ?: return

        AdhanPreferences.setLastTriggeredTimestamp(appCtx, duePrayer.timestampMillis)
        _currentTriggeredPrayer.value = duePrayer.prayer
        val adhanName = _selectedAdhanName.value
        audioPlayer.playAdhan(adhanName)
        AdhanNotificationHelper.postNotification(
            context = appCtx,
            prayerId = duePrayer.prayer.id,
            prayerTimeFormatted = duePrayer.timeFormatted,
            adhanName = adhanName
        )
        triggerHapticFeedback(pattern = true)
    }

    fun setAdhanAlertEnabled(enabled: Boolean) {
        val appCtx = getApplication<Application>()
        _isAdhanAlertEnabled.value = enabled
        AdhanPreferences.setAdhanEnabled(appCtx, enabled)
        triggerHapticFeedback(pattern = enabled)
        if (!enabled) {
            stopAdhan()
            AdhanAlarmScheduler.cancelAll(appCtx)
        } else {
            AdhanAlarmScheduler.rescheduleAll(appCtx)
        }
    }

    fun toggleAdhanAlert() {
        setAdhanAlertEnabled(!_isAdhanAlertEnabled.value)
    }

    fun selectAdhanVoice(adhanName: String) {
        val resolved = if (AdhanCatalog.options.any { it.id == adhanName }) adhanName else AdhanCatalog.DEFAULT_ADHAN_ID
        _selectedAdhanName.value = resolved
        AdhanPreferences.setSelectedAdhanName(getApplication(), resolved)
    }

    fun toggleFajrAlarm() {
        val appCtx = getApplication<Application>()
        val next = !_isFajrAlarmEnabled.value
        _isFajrAlarmEnabled.value = next
        AdhanPreferences.setFajrAlarmEnabled(appCtx, next)
        _fajrMonitorInfo.value = _fajrMonitorInfo.value?.copy(isAlarmActive = next)
        AdhanAlarmScheduler.rescheduleAll(appCtx)
        triggerHapticFeedback(pattern = next)
    }

    private fun updateDateStrings() {
        val cal = Calendar.getInstance()
        _hijriDate.value = HijriDateHelper.getHijriDate(cal)

        val isArabic = _currentLanguage.value == AppLanguage.ARABIC
        val sdf = if (isArabic) {
            SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
        } else {
            SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.ENGLISH)
        }
        _gregorianDateFormatted.value = sdf.format(cal.time)
    }

    // --- QURAN ACTIONS ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setRevelationFilter(filter: RevelationType?) {
        _revelationFilter.value = filter
    }

    fun openSurahReader(surah: Surah) {
        _selectedSurahForReading.value = surah
    }

    fun closeSurahReader() {
        _selectedSurahForReading.value = null
    }

    fun playSurah(surah: Surah) {
        audioPlayer.playSurah(surah)
    }

    fun toggleQuranPlayPause() {
        audioPlayer.togglePlayPause()
    }

    fun seekQuranTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }

    fun setReciter(reciter: Reciter) {
        audioPlayer.setReciter(reciter)
    }

    fun setQuranPlaybackSpeed(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
    }

    fun playNextSurah() {
        audioPlayer.playNext()
    }

    fun playPreviousSurah() {
        audioPlayer.playPrevious()
    }

    fun stopQuran() {
        audioPlayer.stopQuran()
    }

    fun clearQuranError() {
        audioPlayer.clearQuranError()
    }

    fun playAdhan(adhanName: String = _selectedAdhanName.value) {
        selectAdhanVoice(adhanName)
        audioPlayer.playAdhan(adhanName)
    }

    fun stopAdhan() {
        _currentTriggeredPrayer.value = null
        audioPlayer.stopAdhan()
        AdhanPlaybackService.stop(getApplication())
    }

    fun clearAdhanError() {
        audioPlayer.clearAdhanError()
    }

    // --- TASBIH ACTIONS ---
    fun selectDhikr(dhikr: DhikrItem) {
        _currentDhikr.value = dhikr
        _dhikrCount.value = 0
        _dhikrTarget.value = dhikr.defaultTarget
    }

    fun incrementDhikr() {
        val next = _dhikrCount.value + 1
        _dhikrCount.value = next
        _totalDhikrSession.value += 1

        val target = _dhikrTarget.value
        if (target > 0 && next >= target) {
            triggerHapticFeedback(pattern = true)
        } else {
            triggerHapticFeedback(pattern = false)
        }
    }

    fun resetDhikr() {
        _dhikrCount.value = 0
    }

    fun setDhikrTarget(target: Int) {
        _dhikrTarget.value = target
    }

    // --- MORNING ADHKAR ACTIONS (أذكار الصباح) ---
    fun incrementMorningDhikr(id: String) {
        _morningDhikrs.value = _morningDhikrs.value.map { dhikr ->
            if (dhikr.id == id && dhikr.currentCount < dhikr.repetitions) {
                val newCount = dhikr.currentCount + 1
                val completed = newCount >= dhikr.repetitions
                triggerHapticFeedback(pattern = completed)
                dhikr.copy(currentCount = newCount)
            } else {
                dhikr
            }
        }
    }

    fun resetMorningDhikrs() {
        _morningDhikrs.value = _morningDhikrs.value.map { it.copy(currentCount = 0) }
    }

    private fun triggerHapticFeedback(pattern: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (pattern) {
                    val timings = longArrayOf(0, 80, 50, 80)
                    val amplitudes = intArrayOf(0, 200, 0, 255)
                    vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    vibrator?.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            } else {
                @Suppress("DEPRECATION")
                if (pattern) {
                    vibrator?.vibrate(longArrayOf(0, 80, 50, 80), -1)
                } else {
                    vibrator?.vibrate(25)
                }
            }
        } catch (e: Exception) {
            // Sensor/vibrator not present on emulator
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        compassSensor.stopListening()
        audioPlayer.release()
    }
}
