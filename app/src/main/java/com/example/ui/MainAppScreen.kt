package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.localization.AppLanguage
import com.example.ui.components.BottomPlayerBar
import com.example.ui.dialogs.AdhanPlayerDialog
import com.example.ui.dialogs.CitySelectorDialog
import com.example.ui.dialogs.PrivacyPolicyDialog
import com.example.ui.dialogs.SurahReaderDialog
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun MainAppScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()

    val layoutDirection = if (currentLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
        val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
        val calculationMethod by viewModel.calculationMethod.collectAsStateWithLifecycle()
        val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
        val nextCountdown by viewModel.nextPrayerCountdown.collectAsStateWithLifecycle()
        val fajrMonitorInfo by viewModel.fajrMonitorInfo.collectAsStateWithLifecycle()
        val isMoroccoGmtPlusOne by viewModel.isMoroccoGmtPlusOne.collectAsStateWithLifecycle()
        val currentCityTime by viewModel.currentCityTime.collectAsStateWithLifecycle()
        val manualMinuteOffset by viewModel.manualMinuteOffset.collectAsStateWithLifecycle()
        val hijriDate by viewModel.hijriDate.collectAsStateWithLifecycle()
        val gregorianDate by viewModel.gregorianDateFormatted.collectAsStateWithLifecycle()

        val azimuth by viewModel.azimuth.collectAsStateWithLifecycle()
        val hasCompassSensor by viewModel.hasCompassSensor.collectAsStateWithLifecycle()
        val qiblaInfo by viewModel.qiblaInfo.collectAsStateWithLifecycle()

        val playerState by viewModel.playerState.collectAsStateWithLifecycle()
        val filteredSurahs by viewModel.filteredSurahs.collectAsStateWithLifecycle()
        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
        val revelationFilter by viewModel.revelationFilter.collectAsStateWithLifecycle()
        val selectedSurahForReading by viewModel.selectedSurahForReading.collectAsStateWithLifecycle()

        val currentDhikr by viewModel.currentDhikr.collectAsStateWithLifecycle()
        val dhikrCount by viewModel.dhikrCount.collectAsStateWithLifecycle()
        val dhikrTarget by viewModel.dhikrTarget.collectAsStateWithLifecycle()
        val totalDhikrSession by viewModel.totalDhikrSession.collectAsStateWithLifecycle()

        val morningDhikrs by viewModel.morningDhikrs.collectAsStateWithLifecycle()
        val isAdhanAlertEnabled by viewModel.isAdhanAlertEnabled.collectAsStateWithLifecycle()
        val selectedAdhanName by viewModel.selectedAdhanName.collectAsStateWithLifecycle()
        val currentTriggeredPrayer by viewModel.currentTriggeredPrayer.collectAsStateWithLifecycle()

        // Dialog states
        var showCityDialog by remember { mutableStateOf(false) }
        var showAdhanDialog by remember { mutableStateOf(false) }
        var showPrivacyPolicyDialog by remember { mutableStateOf(false) }

        BackHandler(enabled = selectedTab != AppTab.PRAYER) {
            viewModel.selectTab(AppTab.PRAYER)
        }

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            viewModel.refreshPrayerTimes()
            viewModel.refreshLocalizedPricing()
        }

        Scaffold(
            bottomBar = {
                Column {
                    // Persistent Mini Player above bottom bar
                    AnimatedVisibility(
                        visible = playerState.currentSurah != null && (playerState.isPlaying || playerState.isBuffering || playerState.currentPositionMs > 0 || playerState.errorMessage != null),
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
                    ) {
                        BottomPlayerBar(
                            playerState = playerState,
                            currentLanguage = currentLanguage,
                            onTogglePlayPause = { viewModel.toggleQuranPlayPause() },
                            onNext = { viewModel.playNextSurah() },
                            onPrevious = { viewModel.playPreviousSurah() },
                            onStop = {
                                viewModel.stopQuran()
                                viewModel.clearQuranError()
                            },
                            onRetry = {
                                playerState.currentSurah?.let { viewModel.playSurah(it) }
                            },
                            onBarClick = {
                                playerState.currentSurah?.let { viewModel.openSurahReader(it) }
                            }
                        )
                    }

                    // Navigation Bar
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == AppTab.PRAYER,
                            onClick = { viewModel.selectTab(AppTab.PRAYER) },
                            icon = { Icon(Icons.Default.AccessTime, contentDescription = strings.prayerTab) },
                            label = { Text(strings.prayerTab, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_prayer")
                        )

                        NavigationBarItem(
                            selected = selectedTab == AppTab.QIBLA,
                            onClick = { viewModel.selectTab(AppTab.QIBLA) },
                            icon = { Icon(Icons.Default.Explore, contentDescription = strings.qiblaTab) },
                            label = { Text(strings.qiblaTab, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_qibla")
                        )

                        NavigationBarItem(
                            selected = selectedTab == AppTab.QURAN,
                            onClick = { viewModel.selectTab(AppTab.QURAN) },
                            icon = { Icon(Icons.Default.MenuBook, contentDescription = strings.quranTab) },
                            label = { Text(strings.quranTab, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_quran")
                        )

                        NavigationBarItem(
                            selected = selectedTab == AppTab.TASBIH,
                            onClick = { viewModel.selectTab(AppTab.TASBIH) },
                            icon = { Icon(Icons.Default.TouchApp, contentDescription = strings.tasbihTab) },
                            label = { Text(strings.tasbihTab, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_tasbih")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    AppTab.PRAYER -> {
                        PrayerScreen(
                            city = selectedCity,
                            calculationMethod = calculationMethod,
                            prayerTimes = prayerTimes,
                            nextCountdown = nextCountdown,
                            fajrMonitorInfo = fajrMonitorInfo,
                            hijriDate = hijriDate,
                            gregorianDate = gregorianDate,
                            strings = strings,
                            currentLanguage = currentLanguage,
                            isAdhanPlaying = playerState.isAdhanPlaying,
                            isAdhanBuffering = playerState.isAdhanBuffering,
                            activeAdhanName = playerState.activeAdhanName,
                            isAdhanAlertEnabled = isAdhanAlertEnabled,
                            selectedAdhanName = selectedAdhanName,
                            currentTriggeredPrayer = currentTriggeredPrayer,
                            isMoroccoGmtPlusOne = isMoroccoGmtPlusOne,
                            currentCityTime = currentCityTime,
                            manualMinuteOffset = manualMinuteOffset,
                            onCityClick = { showCityDialog = true },
                            onUseGpsLocation = { gpsResult ->
                                viewModel.setGpsLocation(gpsResult)
                            },
                            onAdjustManualMinutes = { viewModel.adjustManualMinutes(it) },
                            onResetManualMinutes = { viewModel.resetManualMinutes() },
                            onAdhanClick = { showAdhanDialog = true },
                            onStopAdhan = { viewModel.stopAdhan() },
                            onToggleAdhanAlert = { viewModel.setAdhanAlertEnabled(it) },
                            onToggleFajrAlarm = { viewModel.toggleFajrAlarm() },
                            onToggleMoroccoTimezone = { viewModel.toggleMoroccoTimezone() },
                            onPrivacyPolicyClick = { showPrivacyPolicyDialog = true },
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onCalculationMethodSelected = { viewModel.setCalculationMethod(it) }
                        )
                    }

                    AppTab.QIBLA -> {
                        QiblaScreen(
                            city = selectedCity,
                            qiblaInfo = qiblaInfo,
                            azimuth = azimuth,
                            hasSensor = hasCompassSensor,
                            strings = strings,
                            currentLanguage = currentLanguage,
                            onSimulatedAzimuthChange = { viewModel.setSimulatedAzimuth(it) },
                            onPrivacyPolicyClick = { showPrivacyPolicyDialog = true },
                            onToggleLanguage = { viewModel.toggleLanguage() }
                        )
                    }

                    AppTab.QURAN -> {
                        QuranScreen(
                            surahs = filteredSurahs,
                            playerState = playerState,
                            searchQuery = searchQuery,
                            revelationFilter = revelationFilter,
                            strings = strings,
                            currentLanguage = currentLanguage,
                            onSearchChange = { viewModel.setSearchQuery(it) },
                            onFilterChange = { viewModel.setRevelationFilter(it) },
                            onSurahClick = { viewModel.openSurahReader(it) },
                            onPlaySurah = { viewModel.playSurah(it) },
                            onTogglePlayPause = { viewModel.toggleQuranPlayPause() },
                            onSelectReciter = { viewModel.setReciter(it) },
                            onClearError = { viewModel.clearQuranError() },
                            onPrivacyPolicyClick = { showPrivacyPolicyDialog = true },
                            onToggleLanguage = { viewModel.toggleLanguage() }
                        )
                    }

                    AppTab.TASBIH -> {
                        TasbihScreen(
                            currentDhikr = currentDhikr,
                            count = dhikrCount,
                            target = dhikrTarget,
                            totalSession = totalDhikrSession,
                            morningDhikrs = morningDhikrs,
                            strings = strings,
                            currentLanguage = currentLanguage,
                            onIncrement = { viewModel.incrementDhikr() },
                            onReset = { viewModel.resetDhikr() },
                            onSelectDhikr = { viewModel.selectDhikr(it) },
                            onSetTarget = { viewModel.setDhikrTarget(it) },
                            onIncrementMorningDhikr = { viewModel.incrementMorningDhikr(it) },
                            onResetMorningDhikrs = { viewModel.resetMorningDhikrs() },
                            onPrivacyPolicyClick = { showPrivacyPolicyDialog = true },
                            onToggleLanguage = { viewModel.toggleLanguage() }
                        )
                    }
                }
            }
        }

        // Surah Reader Modal
        selectedSurahForReading?.let { surah ->
            SurahReaderDialog(
                surah = surah,
                playerState = playerState,
                currentLanguage = currentLanguage,
                onPlaySurah = { viewModel.playSurah(it) },
                onTogglePlayPause = { viewModel.toggleQuranPlayPause() },
                onClearError = { viewModel.clearQuranError() },
                onDismiss = { viewModel.closeSurahReader() }
            )
        }

        // City Selector Dialog
        if (showCityDialog) {
            CitySelectorDialog(
                currentCity = selectedCity,
                currentLanguage = currentLanguage,
                onCitySelected = { viewModel.setCity(it) },
                onUseGpsLocation = { gpsResult ->
                    viewModel.setGpsLocation(gpsResult)
                },
                onDismiss = { showCityDialog = false }
            )
        }

        // Adhan Preview & Voice Selection Dialog
        if (showAdhanDialog) {
            AdhanPlayerDialog(
                isPlaying = playerState.isAdhanPlaying,
                isBuffering = playerState.isAdhanBuffering,
                activeAdhan = playerState.activeAdhanName,
                selectedAdhanName = selectedAdhanName,
                isAdhanAlertEnabled = isAdhanAlertEnabled,
                errorMessage = playerState.adhanErrorMessage,
                currentLanguage = currentLanguage,
                onToggleAdhanAlert = { viewModel.setAdhanAlertEnabled(it) },
                onPlayAdhan = { viewModel.playAdhan(it) },
                onStopAdhan = { viewModel.stopAdhan() },
                onClearError = { viewModel.clearAdhanError() },
                onDismiss = { showAdhanDialog = false }
            )
        }

        // Google Play Compliant Privacy Policy Dialog
        if (showPrivacyPolicyDialog) {
            PrivacyPolicyDialog(
                currentLanguage = currentLanguage,
                localizedPrice = com.example.data.model.SubscriptionPricing.forLocale(),
                onDismiss = { showPrivacyPolicyDialog = false }
            )
        }
    }
}
