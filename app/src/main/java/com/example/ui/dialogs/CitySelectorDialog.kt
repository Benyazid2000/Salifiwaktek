package com.example.ui.dialogs

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat
import com.example.data.localization.AppLanguage
import com.example.data.location.GpsFailureReason
import com.example.data.location.GpsLocationResolver
import com.example.data.location.GpsResolutionResult
import com.example.data.location.findActivity
import com.example.data.model.CityLocation
import com.example.ui.components.KeyboardLanguageToggleBadge
import com.example.ui.components.VirtualKeyboardRibbon
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch

@Composable
fun CitySelectorDialog(
    currentCity: CityLocation,
    currentLanguage: AppLanguage = AppLanguage.ARABIC,
    onCitySelected: (CityLocation) -> Unit,
    onUseGpsLocation: (GpsResolutionResult.Success) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var isLocatingGps by remember { mutableStateOf(false) }
    var gpsFailureReason by remember { mutableStateOf<GpsFailureReason?>(null) }

    // Keyboard language and expansion state
    var keyboardInputLang by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    var isKeyboardExpanded by remember { mutableStateOf(false) }

    val quickCitiesArabic = listOf(
        "الرباط", "الدار البيضاء", "الرشيدية", "القنيطرة", "مراكش",
        "فاس", "أكادير", "طنجة", "مكة", "المدينة", "القاهرة", "باريس"
    )
    val quickCitiesEnglish = listOf(
        "Rabat", "Casablanca", "Errachidia", "Kenitra", "Marrakech",
        "Fez", "Agadir", "Tangier", "Makkah", "Madinah", "Cairo", "Paris"
    )

    val filteredCities = remember(query) {
        if (query.isBlank()) {
            CityLocation.DEFAULT_CITIES
        } else {
            CityLocation.DEFAULT_CITIES.filter { it.matchesQuery(query) }
        }
    }

    fun triggerLiveGpsFix() {
        if (isLocatingGps) return
        gpsFailureReason = null
        isLocatingGps = true
        scope.launch {
            val result = GpsLocationResolver.resolveCurrentGpsLocation(context)
            isLocatingGps = false
            when (result) {
                is GpsResolutionResult.Success -> {
                    onUseGpsLocation(result)
                    onDismiss()
                }
                is GpsResolutionResult.Error -> {
                    gpsFailureReason = result.reason
                }
            }
        }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineGranted || coarseGranted) {
            triggerLiveGpsFix()
        } else {
            gpsFailureReason = GpsFailureReason.PERMISSION_DENIED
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (keyboardInputLang == AppLanguage.ARABIC) "اختيار المدينة" else "Select City",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_city_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (currentLanguage == AppLanguage.ARABIC) "إغلاق" else "Close"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // GPS Auto Button
                Button(
                    onClick = {
                        if (GpsLocationResolver.hasLocationPermission(context)) {
                            triggerLiveGpsFix()
                        } else {
                            requestPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    enabled = !isLocatingGps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("use_gps_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLocatingGps) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.ARABIC) "جاري تحديد موقعك عبر GPS..." else "Locating via GPS...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "GPS",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (keyboardInputLang == AppLanguage.ARABIC) "تحديد موقعي تلقائياً (GPS)" else "Use GPS Location",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                gpsFailureReason?.let { reason ->
                    Spacer(modifier = Modifier.height(8.dp))
                    val statusText = when (reason) {
                        GpsFailureReason.PERMISSION_DENIED -> if (currentLanguage == AppLanguage.ARABIC) {
                            "يرجى منح إذن الموقع من الإعدادات أو اختيار مدينتك من القائمة أدناه."
                        } else {
                            "Location permission is denied. Enable it in Settings or pick your city below."
                        }
                        GpsFailureReason.LOCATION_SERVICES_DISABLED -> if (currentLanguage == AppLanguage.ARABIC) {
                            "خدمة الموقع (GPS) معطلة في الهاتف. قم بتفعيلها أو اختر مدينتك أدناه."
                        } else {
                            "Device GPS is turned off. Turn on Location or select your city below."
                        }
                        GpsFailureReason.NO_FIX_AVAILABLE -> if (currentLanguage == AppLanguage.ARABIC) {
                            "تعذر التقاط إشارة GPS حالياً. أعد المحاولة أو ابحث عن مدينتك (مثل الرشيدية) أدناه."
                        } else {
                            "Could not acquire GPS fix right now. Retry or search your city (e.g. Errachidia) below."
                        }
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (reason == GpsFailureReason.LOCATION_SERVICES_DISABLED || reason == GpsFailureReason.PERMISSION_DENIED) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                if (reason == GpsFailureReason.LOCATION_SERVICES_DISABLED) {
                                    GpsLocationResolver.openLocationSourceSettings(context)
                                } else {
                                    GpsLocationResolver.openAppSettings(context)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_location_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (reason == GpsFailureReason.LOCATION_SERVICES_DISABLED) {
                                    if (currentLanguage == AppLanguage.ARABIC) "تفعيل GPS في إعدادات الهاتف" else "Turn On Device GPS"
                                } else {
                                    if (currentLanguage == AppLanguage.ARABIC) "فتح إعدادات الإذن" else "Open Location Settings"
                                },
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search field with Keyboard Language Toggle [ AR | EN ]
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(if (keyboardInputLang == AppLanguage.ARABIC) "ابحث بالعربية أو بالإنجليزية..." else "Search in Arabic or English...")
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "بحث")
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                            KeyboardLanguageToggleBadge(
                                activeLanguage = keyboardInputLang,
                                onLanguageChange = { keyboardInputLang = it },
                                isKeyboardExpanded = isKeyboardExpanded,
                                onToggleKeyboardExpanded = { isKeyboardExpanded = !isKeyboardExpanded }
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Virtual Keyboard Ribbon
                AnimatedVisibility(
                    visible = isKeyboardExpanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    VirtualKeyboardRibbon(
                        activeLanguage = keyboardInputLang,
                        quickSuggestions = if (keyboardInputLang == AppLanguage.ARABIC) quickCitiesArabic else quickCitiesEnglish,
                        onSuggestionClick = { query = it },
                        onLetterClick = { query += it },
                        onBackspace = {
                            if (query.isNotEmpty()) query = query.dropLast(1)
                        },
                        onClear = { query = "" }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // List of cities or empty state
                if (filteredCities.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                            .testTag("city_empty_state"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (currentLanguage == AppLanguage.ARABIC) "لم يتم العثور على مدينة مطابقة" else "No matching city found",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { query = "" },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(
                                text = if (currentLanguage == AppLanguage.ARABIC) "عرض جميع المدن" else "Show All Cities",
                                color = Color.White
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        items(filteredCities) { city ->
                            val isSelected = city.nameArabic == currentCity.nameArabic && city.countryArabic == currentCity.countryArabic
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onCitySelected(city)
                                        onDismiss()
                                    }
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (currentLanguage == AppLanguage.ARABIC) city.nameArabic else "${city.nameEnglish} (${city.nameArabic})",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (currentLanguage == AppLanguage.ARABIC) city.countryArabic else city.countryEnglish,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "تم الاختيار",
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
