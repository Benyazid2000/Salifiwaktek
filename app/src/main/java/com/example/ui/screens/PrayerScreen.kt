package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.data.audio.AdhanAlarmScheduler
import com.example.data.audio.AdhanCatalog
import com.example.data.calculator.HijriDate
import com.example.data.localization.AppLanguage
import com.example.data.localization.LocalizedStrings
import com.example.data.location.GpsFailureReason
import com.example.data.location.GpsLocationResolver
import com.example.data.location.GpsResolutionResult
import com.example.data.location.findActivity
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.FajrMonitorInfo
import com.example.data.model.Prayer
import com.example.data.model.PrayerTimeItem
import com.example.data.preferences.AdhanPreferences
import com.example.ui.NextPrayerCountdown
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.LanguageSwitcherButton
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import kotlinx.coroutines.launch

@Composable
fun PrayerScreen(
    city: CityLocation,
    calculationMethod: CalculationMethod,
    prayerTimes: List<PrayerTimeItem>,
    nextCountdown: NextPrayerCountdown?,
    fajrMonitorInfo: FajrMonitorInfo?,
    hijriDate: HijriDate,
    gregorianDate: String,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    isAdhanPlaying: Boolean,
    isAdhanBuffering: Boolean = false,
    activeAdhanName: String?,
    isAdhanAlertEnabled: Boolean = true,
    selectedAdhanName: String = AdhanCatalog.DEFAULT_ADHAN_ID,
    currentTriggeredPrayer: Prayer? = null,
    isMoroccoGmtPlusOne: Boolean = false,
    currentCityTime: String = "",
    manualMinuteOffset: Int = 0,
    onCityClick: () -> Unit,
    onUseGpsLocation: (GpsResolutionResult.Success) -> Unit = {},
    onAdjustManualMinutes: (Int) -> Unit = {},
    onResetManualMinutes: () -> Unit = {},
    onAdhanClick: () -> Unit,
    onStopAdhan: () -> Unit,
    onToggleAdhanAlert: (Boolean) -> Unit = {},
    onToggleFajrAlarm: () -> Unit,
    onToggleMoroccoTimezone: () -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onCalculationMethodSelected: (CalculationMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMethodDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header with #صلي في وقتك# and Language Switcher
        item {
            HeroHeader(
                city = city,
                hijriDate = hijriDate,
                gregorianDate = gregorianDate,
                strings = strings,
                currentLanguage = currentLanguage,
                isMoroccoGmtPlusOne = isMoroccoGmtPlusOne,
                currentCityTime = currentCityTime,
                manualMinuteOffset = manualMinuteOffset,
                onCityClick = onCityClick,
                onUseGpsLocation = onUseGpsLocation,
                onAdjustManualMinutes = onAdjustManualMinutes,
                onResetManualMinutes = onResetManualMinutes,
                onAdhanClick = onAdhanClick,
                onToggleMoroccoTimezone = onToggleMoroccoTimezone,
                onPrivacyPolicyClick = onPrivacyPolicyClick,
                onToggleLanguage = onToggleLanguage
            )
        }

        // Next Prayer Hero Card with Live Countdown
        item {
            NextPrayerCard(
                countdown = nextCountdown,
                strings = strings,
                currentLanguage = currentLanguage,
                isAdhanPlaying = isAdhanPlaying,
                isAdhanBuffering = isAdhanBuffering,
                activeAdhanName = activeAdhanName,
                isAdhanAlertEnabled = isAdhanAlertEnabled,
                currentTriggeredPrayer = currentTriggeredPrayer,
                onAdhanClick = onAdhanClick,
                onStopAdhan = onStopAdhan,
                onToggleAdhanAlert = onToggleAdhanAlert
            )
        }

        // Dedicated Auto Adhan Voice ON/OFF Control Card
        item {
            AdhanAlertControlCard(
                isAdhanAlertEnabled = isAdhanAlertEnabled,
                selectedAdhanName = selectedAdhanName,
                currentLanguage = currentLanguage,
                onToggleAdhanAlert = onToggleAdhanAlert,
                onChooseVoiceClick = onAdhanClick
            )
        }

        // Dedicated Fajr Prayer & Suhoor Monitor Card (مراقبة أذان الفجر وموعد السحور)
        fajrMonitorInfo?.let { fajrInfo ->
            item {
                FajrMonitorCard(
                    fajrInfo = fajrInfo,
                    currentLanguage = currentLanguage,
                    onToggleAlarm = onToggleFajrAlarm,
                    onPlayFajrAdhan = onAdhanClick
                )
            }
        }

        // Section Title: Prayer Times List
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.todaysPrayers,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Method picker button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showMethodDialog = true }
                        .testTag("change_method_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = strings.calculationMethod,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.calculationMethod,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 6 Prayer Times Items
        items(prayerTimes) { item ->
            val isHighlighted = item.isNext
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = if (isHighlighted) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("prayer_item_${item.prayer.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (isHighlighted) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.prayer.icon,
                                contentDescription = null,
                                tint = if (isHighlighted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = if (currentLanguage == AppLanguage.ARABIC) item.prayer.arabicName else item.prayer.englishName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (currentLanguage == AppLanguage.ARABIC) item.prayer.description else item.prayer.englishName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isHighlighted) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldPrimary
                            ) {
                                Text(
                                    text = if (currentLanguage == AppLanguage.ARABIC) "القادمة" else "Next",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        if (item.prayer.isFard) {
                            val isThisPrayerAdhanActive = isAdhanAlertEnabled &&
                                (item.prayer != Prayer.FAJR || (fajrMonitorInfo?.isAlarmActive ?: true))
                            IconButton(
                                onClick = {
                                    if (item.prayer == Prayer.FAJR && isAdhanAlertEnabled) {
                                        onToggleFajrAlarm()
                                    } else {
                                        onToggleAdhanAlert(!isAdhanAlertEnabled)
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("prayer_adhan_icon_${item.prayer.id}")
                            ) {
                                Icon(
                                    imageVector = if (isThisPrayerAdhanActive) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = if (currentLanguage == AppLanguage.ARABIC) {
                                        if (isThisPrayerAdhanActive) "صوت الأذان مفعل" else "صوت الأذان معطل"
                                    } else {
                                        if (isThisPrayerAdhanActive) "Adhan sound enabled" else "Adhan sound muted"
                                    },
                                    tint = if (isThisPrayerAdhanActive) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = item.timeFormatted,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isHighlighted) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Calculation Method Selection Dialog
    if (showMethodDialog) {
        Dialog(onDismissRequest = { showMethodDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = strings.calculationMethod,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalculationMethod.values().forEach { method ->
                            val isSelected = method == calculationMethod
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                                else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onCalculationMethodSelected(method)
                                        showMethodDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (currentLanguage == AppLanguage.ARABIC) method.displayNameArabic else method.displayNameEnglish,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FajrMonitorCard(
    fajrInfo: FajrMonitorInfo,
    currentLanguage: AppLanguage,
    onToggleAlarm: () -> Unit,
    onPlayFajrAdhan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = currentLanguage == AppLanguage.ARABIC

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("fajr_monitor_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                Brush.linearGradient(listOf(EmeraldPrimary, EmeraldDark)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isArabic) "مراقبة أذان الفجر والسحور" else "Fajr Adhan & Suhoor Monitor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (fajrInfo.isTomorrow) GoldAccent.copy(alpha = 0.2f) else EmeraldPrimary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = if (isArabic) {
                                        if (fajrInfo.isTomorrow) "فجر الغد" else "فجر اليوم"
                                    } else {
                                        if (fajrInfo.isTomorrow) "Tomorrow" else "Today"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fajrInfo.isTomorrow) GoldAccent else EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isArabic) "عد تنازلي دقيق ثانية بثانية" else "Live second-by-second countdown",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Alarm Bell Toggle Button
                IconButton(
                    onClick = onToggleAlarm,
                    modifier = Modifier.testTag("toggle_fajr_alarm_button")
                ) {
                    Icon(
                        imageVector = if (fajrInfo.isAlarmActive) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = "تنبيه الفجر",
                        tint = if (fajrInfo.isAlarmActive) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Countdown Display
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isArabic) "الوقت المتبقي لأذان الفجر" else "Time Remaining until Fajr Adhan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = fajrInfo.remainingFormatted,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldPrimary,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Details Pills: Fajr Adhan Time & Suhoor / Imsak Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Fajr Adhan Time
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isArabic) "أذان الفجر" else "Fajr Adhan",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = fajrInfo.fajrTimeFormatted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Suhoor / Imsak Time
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.15f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isArabic) "نهاية السحور (الإمساك)" else "Suhoor End (Imsak)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = fajrInfo.imsakTimeFormatted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onPlayFajrAdhan,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("fajr_listen_adhan_button")
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "الاستماع لأذان الفجر" else "Listen to Fajr Adhan",
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun HeroHeader(
    city: CityLocation,
    hijriDate: HijriDate,
    gregorianDate: String,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    isMoroccoGmtPlusOne: Boolean,
    currentCityTime: String,
    manualMinuteOffset: Int,
    onCityClick: () -> Unit,
    onUseGpsLocation: (GpsResolutionResult.Success) -> Unit,
    onAdjustManualMinutes: (Int) -> Unit,
    onResetManualMinutes: () -> Unit,
    onAdhanClick: () -> Unit,
    onToggleMoroccoTimezone: () -> Unit,
    onPrivacyPolicyClick: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLocatingGps by remember { mutableStateOf(false) }
    var gpsStatusFeedback by remember { mutableStateOf<String?>(null) }
    var gpsFailureReason by remember { mutableStateOf<GpsFailureReason?>(null) }

    fun triggerLiveGpsFix() {
        if (isLocatingGps) return
        isLocatingGps = true
        gpsFailureReason = null
        gpsStatusFeedback = if (currentLanguage == AppLanguage.ARABIC) {
            "جاري تحديد موقعك عبر GPS..."
        } else {
            "Locating via GPS..."
        }
        scope.launch {
            val result = GpsLocationResolver.resolveCurrentGpsLocation(context)
            isLocatingGps = false
            when (result) {
                is GpsResolutionResult.Success -> {
                    gpsFailureReason = null
                    onUseGpsLocation(result)
                    gpsStatusFeedback = if (currentLanguage == AppLanguage.ARABIC) {
                        "✓ تم تحديد الموقع: ${result.labelArabic}"
                    } else {
                        "✓ GPS Synced: ${result.labelEnglish}"
                    }
                }
                is GpsResolutionResult.Error -> {
                    gpsFailureReason = result.reason
                    gpsStatusFeedback = when (result.reason) {
                        GpsFailureReason.PERMISSION_DENIED -> if (currentLanguage == AppLanguage.ARABIC) {
                            "يرجى منح إذن الموقع أو اختيار مدينتك يدوياً."
                        } else {
                            "Location permission denied. Enable in Settings or pick your city."
                        }
                        GpsFailureReason.LOCATION_SERVICES_DISABLED -> if (currentLanguage == AppLanguage.ARABIC) {
                            "خدمة GPS معطلة في الهاتف. يرجى تفعيل الموقع من الإعدادات."
                        } else {
                            "Device GPS is off. Turn on Location Services in Settings."
                        }
                        GpsFailureReason.NO_FIX_AVAILABLE -> if (currentLanguage == AppLanguage.ARABIC) {
                            "تعذر التقاط إشارة GPS الآن. أعد المحاولة أو اختر المدينة (الرشيدية...)."
                        } else {
                            "Could not acquire GPS signal right now. Retry or select your city."
                        }
                    }
                }
            }
        }
    }

    var hasAttemptedAutoGps by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasAttemptedAutoGps &&
            GpsLocationResolver.hasLocationPermission(context) &&
            GpsLocationResolver.isLocationEnabled(context) &&
            (!AdhanPreferences.hasSavedCity(context) || city.nameArabic.contains("(GPS)"))
        ) {
            hasAttemptedAutoGps = true
            val result = GpsLocationResolver.resolveCurrentGpsLocation(context)
            if (result is GpsResolutionResult.Success) {
                onUseGpsLocation(result)
                gpsStatusFeedback = if (currentLanguage == AppLanguage.ARABIC) {
                    "✓ تم تحديد الموقع: ${result.labelArabic}"
                } else {
                    "✓ GPS Synced: ${result.labelEnglish}"
                }
            }
        } else {
            hasAttemptedAutoGps = true
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (granted) {
            triggerLiveGpsFix()
        } else {
            gpsFailureReason = GpsFailureReason.PERMISSION_DENIED
            gpsStatusFeedback = if (currentLanguage == AppLanguage.ARABIC) {
                "تم رفض إذن الموقع. افتح الإعدادات أو اختر المدينة من القائمة."
            } else {
                "Location permission denied. Open Settings or select city manually."
            }
            val activity = context.findActivity()
            val canAskAgain = activity != null && (
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_FINE_LOCATION) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            if (!canAskAgain) {
                GpsLocationResolver.openAppSettings(context)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        // Top Toolbar: Prayontime Logo & Privacy Policy & Language Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLogoBadge(
                currentLanguage = currentLanguage,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPrivacyPolicyClick() }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Privacy Policy Shield Button (48dp touch target)
                IconButton(
                    onClick = onPrivacyPolicyClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toolbar_privacy_policy_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Privacy Policy / سياسة الخصوصية",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Language switcher icon button for Arabic & English [🌐 عربي | EN]
                LanguageSwitcherButton(
                    currentLanguage = currentLanguage,
                    onToggleLanguage = onToggleLanguage,
                    testTag = "language_toggle_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // City Selector Row + Direct GPS Sync Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCityClick() }
                    .testTag("city_selector_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = if (currentLanguage == AppLanguage.ARABIC) city.displayTitle else city.displayTitleEnglish,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = city.coordinatesFormatted,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.selectCity,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                    }
                }
            }

            // Direct 1-tap GPS Sync Button ("Régler suivant GPS")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldPrimary,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isLocatingGps) {
                        if (GpsLocationResolver.hasLocationPermission(context)) {
                            triggerLiveGpsFix()
                        } else {
                            gpsPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                    .testTag("direct_gps_sync_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLocatingGps) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "GPS",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isLocatingGps) {
                            if (currentLanguage == AppLanguage.ARABIC) "جاري..." else "GPS..."
                        } else {
                            if (currentLanguage == AppLanguage.ARABIC) "ضبط GPS" else "GPS Sync"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        gpsStatusFeedback?.let { feedback ->
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (gpsFailureReason != null) MaterialTheme.colorScheme.error else EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                gpsFailureReason?.let { reason ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldPrimary.copy(alpha = 0.15f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                when (reason) {
                                    GpsFailureReason.LOCATION_SERVICES_DISABLED -> GpsLocationResolver.openLocationSourceSettings(context)
                                    GpsFailureReason.PERMISSION_DENIED -> GpsLocationResolver.openAppSettings(context)
                                    GpsFailureReason.NO_FIX_AVAILABLE -> onCityClick()
                                }
                            }
                            .testTag("hero_gps_fix_action_button")
                    ) {
                        Text(
                            text = when (reason) {
                                GpsFailureReason.LOCATION_SERVICES_DISABLED -> if (currentLanguage == AppLanguage.ARABIC) "تفعيل GPS" else "Turn On GPS"
                                GpsFailureReason.PERMISSION_DENIED -> if (currentLanguage == AppLanguage.ARABIC) "الإعدادات" else "Settings"
                                GpsFailureReason.NO_FIX_AVAILABLE -> if (currentLanguage == AppLanguage.ARABIC) "اختر المدينة" else "Pick City"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (city.isMorocco) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (currentLanguage == AppLanguage.ARABIC) {
                            if (currentCityTime.isNotBlank()) "توقيت المغرب (خط غرينيتش 0): $currentCityTime" else "توقيت المغرب (خط غرينيتش 0)"
                        } else {
                            if (currentCityTime.isNotBlank()) "Morocco Time (0 Greenwich): $currentCityTime" else "Morocco Time (0 Greenwich)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (!isMoroccoGmtPlusOne) EmeraldPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (!isMoroccoGmtPlusOne) EmeraldPrimary else Color.Gray),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleMoroccoTimezone() }
                        .testTag("morocco_tz_toggle_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isMoroccoGmtPlusOne) {
                                if (currentLanguage == AppLanguage.ARABIC) "توقيت GMT+1" else "GMT+1"
                            } else {
                                if (currentLanguage == AppLanguage.ARABIC) "خط غرينيتش 0 (GMT+0) ✓" else "0 Greenwich (GMT+0) ✓"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isMoroccoGmtPlusOne) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Fine-tune Minute Adjustment Bar ("Régler le temps des prières")
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == AppLanguage.ARABIC) {
                        val sign = if (manualMinuteOffset > 0) "+$manualMinuteOffset" else manualMinuteOffset.toString()
                        "ضبط دقائق الصلاة (GPS): $sign د"
                    } else {
                        val sign = if (manualMinuteOffset > 0) "+$manualMinuteOffset" else manualMinuteOffset.toString()
                        "GPS Prayer Time Calibration: $sign min"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAdjustManualMinutes(-1) }
                            .testTag("minus_minute_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = "-1 د",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }

                    if (manualMinuteOffset != 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.25f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onResetManualMinutes() }
                                .testTag("reset_minute_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "0",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAdjustManualMinutes(1) }
                            .testTag("plus_minute_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = "+1 د",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Hijri and Gregorian Dates
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (currentLanguage == AppLanguage.ARABIC) hijriDate.formattedArabic else hijriDate.formattedFrench,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = gregorianDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdhanAlertControlCard(
    isAdhanAlertEnabled: Boolean,
    selectedAdhanName: String,
    currentLanguage: AppLanguage,
    onToggleAdhanAlert: (Boolean) -> Unit,
    onChooseVoiceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = currentLanguage == AppLanguage.ARABIC
    val context = LocalContext.current

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    var canScheduleExact by remember {
        mutableStateOf(AdhanAlarmScheduler.canScheduleExactAlarms(context))
    }

    var notifDeniedOnce by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasNotifPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        canScheduleExact = AdhanAlarmScheduler.canScheduleExactAlarms(context)
    }

    fun openNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
            } catch (_: Exception) {
            }
        }
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                try {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
                } catch (_: Exception) {
                }
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (!granted) {
            val activity = context.findActivity()
            val canAskAgain = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
            if (notifDeniedOnce || !canAskAgain) {
                openNotificationSettings()
            } else {
                notifDeniedOnce = true
            }
        }
    }

    fun handleToggle(enabled: Boolean) {
        onToggleAdhanAlert(enabled)
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
            if (notifDeniedOnce) {
                openNotificationSettings()
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val displayedVoice = if (isArabic) selectedAdhanName else AdhanCatalog.getEnglishTitle(selectedAdhanName)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAdhanAlertEnabled) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = if (isAdhanAlertEnabled) EmeraldPrimary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("adhan_alert_control_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { handleToggle(!isAdhanAlertEnabled) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = if (isAdhanAlertEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAdhanAlertEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = null,
                            tint = if (isAdhanAlertEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isArabic) "صوت الأذان عند وقت الصلاة" else "Adhan Voice at Prayer Time",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isAdhanAlertEnabled) {
                                if (isArabic) "مُفعّل • $displayedVoice" else "Enabled • $displayedVoice"
                            } else {
                                if (isArabic) "معطّل • لن يُسمع صوت الأذان" else "Muted • Adhan voice is off"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAdhanAlertEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Switch(
                    checked = isAdhanAlertEnabled,
                    onCheckedChange = { handleToggle(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldPrimary
                    ),
                    modifier = Modifier.testTag("adhan_alert_toggle_switch")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.16f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onChooseVoiceClick() }
                        .testTag("change_adhan_voice_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = EmeraldDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "اختيار صوت المؤذن / تجربة" else "Choose Muezzin / Preview",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                    }
                }

                if (isAdhanAlertEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldPrimary.copy(alpha = 0.15f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (notifDeniedOnce) {
                                    openNotificationSettings()
                                } else {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                            .testTag("enable_adhan_notifications_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "السماح بالإشعارات" else "Allow Alerts",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }

            if (isAdhanAlertEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canScheduleExact) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.22f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { openExactAlarmSettings() }
                        .testTag("enable_exact_alarm_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = EmeraldDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "تفعيل الأذان الدقيق عند إغلاق التطبيق"
                                else "Enable exact Adhan when app is closed",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark
                            )
                        }
                        Text(
                            text = if (isArabic) "تفعيل" else "Enable",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextPrayerCard(
    countdown: NextPrayerCountdown?,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    isAdhanPlaying: Boolean,
    isAdhanBuffering: Boolean = false,
    activeAdhanName: String?,
    isAdhanAlertEnabled: Boolean = true,
    currentTriggeredPrayer: Prayer? = null,
    onAdhanClick: () -> Unit,
    onStopAdhan: () -> Unit,
    onToggleAdhanAlert: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isArabic = currentLanguage == AppLanguage.ARABIC

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = EmeraldDark),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("next_prayer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            if (currentTriggeredPrayer != null && (isAdhanPlaying || isAdhanBuffering)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("prayer_time_now_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = EmeraldDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) {
                                    "حان الآن وقت ${currentTriggeredPrayer.description}"
                                } else {
                                    "Time for ${currentTriggeredPrayer.englishName} Prayer"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldDark
                            )
                        }
                        if (isAdhanBuffering) {
                            CircularProgressIndicator(
                                color = EmeraldDark,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            countdown?.let {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(GoldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = countdown.prayer.icon,
                                contentDescription = null,
                                tint = EmeraldDark,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.nextPrayer,
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight
                            )
                            Text(
                                text = if (isArabic) {
                                    if (countdown.isTomorrow) "${countdown.prayer.description} (غداً)" else countdown.prayer.description
                                } else {
                                    if (countdown.isTomorrow) "${countdown.prayer.englishName} (Tomorrow)" else "${countdown.prayer.englishName} (${countdown.prayer.arabicName})"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = Color(0x33FFFFFF),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = countdown.prayerTimeFormatted,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Time remaining label & countdown digits
                Text(
                    text = strings.timeRemaining,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = countdown.remainingFormattedArabic,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldLight,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Adhan Quick Play & Mute/Unmute Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAdhanPlaying || isAdhanBuffering) {
                        Button(
                            onClick = onStopAdhan,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("stop_adhan_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = strings.stop, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isArabic) "إيقاف الأذان" else "Stop Adhan", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onAdhanClick,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("play_adhan_button")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = strings.adhan, tint = EmeraldDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${strings.listen} ${strings.adhan}", color = EmeraldDark, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Quick Enable/Disable Adhan Voice Chip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAdhanAlertEnabled) Color(0x2EFFFFFF) else Color(0x1FFFFFFF),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isAdhanAlertEnabled) GoldLight.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleAdhanAlert(!isAdhanAlertEnabled) }
                            .testTag("next_prayer_adhan_toggle_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isAdhanAlertEnabled) Icons.Default.NotificationsActive else Icons.Default.VolumeOff,
                                contentDescription = if (isArabic) "تفعيل أو تعطيل الأذان" else "Enable or disable Adhan",
                                tint = if (isAdhanAlertEnabled) GoldLight else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAdhanAlertEnabled) {
                                    if (isArabic) "الأذان: مفعل" else "Adhan: ON"
                                } else {
                                    if (isArabic) "الأذان: معطل" else "Adhan: OFF"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdhanAlertEnabled) GoldLight else Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }

                activeAdhanName?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            } ?: run {
                Text(
                    text = if (isArabic) "جاري التحميل..." else "Loading...",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
