package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.data.model.CityLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs

enum class GpsFailureReason {
    PERMISSION_DENIED,
    LOCATION_SERVICES_DISABLED,
    NO_FIX_AVAILABLE
}

sealed interface GpsResolutionResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val labelArabic: String,
        val labelEnglish: String,
        val countryArabic: String,
        val countryEnglish: String
    ) : GpsResolutionResult

    data class Error(val reason: GpsFailureReason) : GpsResolutionResult
}

object GpsLocationResolver {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(lm)
    }

    @SuppressLint("MissingPermission")
    suspend fun resolveCurrentGpsLocation(context: Context): GpsResolutionResult {
        if (!hasLocationPermission(context)) {
            return GpsResolutionResult.Error(GpsFailureReason.PERMISSION_DENIED)
        }

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm != null && !LocationManagerCompat.isLocationEnabled(lm)) {
            return GpsResolutionResult.Error(GpsFailureReason.LOCATION_SERVICES_DISABLED)
        }

        // 1. Try fresh active fix via FusedLocationProviderClient
        var location: Location? = fetchFusedCurrentLocation(context)

        // 2. Fallback to Android LocationManager active current location (works even without Play Services)
        if (location == null && lm != null) {
            location = fetchLocationManagerCurrent(context, lm)
        }

        // 3. Fallback to freshest cached location from FusedLocationProviderClient or LocationManager
        if (location == null) {
            val fusedLast = fetchFusedLastLocation(context)
            val lmLast = lm?.let { getFreshestLastKnownLocation(it) }
            location = pickFresherLocation(fusedLast, lmLast)
        }

        if (location == null) {
            return GpsResolutionResult.Error(GpsFailureReason.NO_FIX_AVAILABLE)
        }

        val lat = location.latitude
        val lng = location.longitude
        return buildSuccessResult(context, lat, lng)
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedCurrentLocation(context: Context): Location? {
        return withTimeoutOrNull(6000L) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val cts = CancellationTokenSource()
                val priority = if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    Priority.PRIORITY_HIGH_ACCURACY
                } else {
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY
                }
                suspendCancellableCoroutine { cont ->
                    cont.invokeOnCancellation { cts.cancel() }
                    client.getCurrentLocation(priority, cts.token)
                        .addOnSuccessListener { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedLastLocation(context: Context): Location? {
        return withTimeoutOrNull(2000L) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                suspendCancellableCoroutine { cont ->
                    client.lastLocation
                        .addOnSuccessListener { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLocationManagerCurrent(
        context: Context,
        lm: LocationManager
    ): Location? {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)
            ) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) add(LocationManager.GPS_PROVIDER)
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) add(LocationManager.NETWORK_PROVIDER)
        }
        for (provider in providers) {
            val loc = withTimeoutOrNull(4000L) {
                try {
                    val signal = CancellationSignal()
                    suspendCancellableCoroutine<Location?> { cont ->
                        cont.invokeOnCancellation { signal.cancel() }
                        LocationManagerCompat.getCurrentLocation(
                            lm,
                            provider,
                            signal,
                            ContextCompat.getMainExecutor(context)
                        ) { result ->
                            if (cont.isActive) cont.resume(result)
                        }
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (loc != null) return loc
        }
        return null
    }

    @SuppressLint("MissingPermission")
    private fun getFreshestLastKnownLocation(lm: LocationManager): Location? {
        val candidates = listOfNotNull(
            runCatching { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull(),
            runCatching { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { lm.getLastKnownLocation(LocationManager.FUSED_PROVIDER) }.getOrNull()
            } else null,
            runCatching { lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
        )
        return candidates.maxByOrNull { it.time }
    }

    private fun pickFresherLocation(a: Location?, b: Location?): Location? {
        if (a == null) return b
        if (b == null) return a
        return if (a.time >= b.time) a else b
    }

    private suspend fun buildSuccessResult(
        context: Context,
        lat: Double,
        lng: Double
    ): GpsResolutionResult.Success {
        val isInMorocco = (lat in 20.5..36.2 && lng in -17.5..-0.95)
        val nearest = CityLocation.findNearestCity(lat, lng)
        val isVeryCloseToKnownCity = nearest != null &&
            abs(nearest.latitude - lat) < 0.15 &&
            abs(nearest.longitude - lng) < 0.15

        val arAddress = reverseGeocode(context, lat, lng, Locale("ar"))
        val enAddress = reverseGeocode(context, lat, lng, Locale.ENGLISH)

        val geocodedArCity = arAddress?.let {
            it.locality ?: it.subAdminArea ?: it.adminArea
        }?.takeIf { it.isNotBlank() }

        val geocodedEnCity = enAddress?.let {
            it.locality ?: it.subAdminArea ?: it.adminArea
        }?.takeIf { it.isNotBlank() }

        val baseAr = when {
            isVeryCloseToKnownCity && nearest != null -> nearest.nameArabic
            geocodedArCity != null -> geocodedArCity
            nearest != null -> nearest.nameArabic
            isInMorocco -> "موقعي بالمغرب"
            else -> "موقعي الحالي"
        }

        val baseEn = when {
            isVeryCloseToKnownCity && nearest != null -> nearest.nameEnglish.ifBlank { nearest.nameArabic }
            geocodedEnCity != null -> geocodedEnCity
            nearest != null -> nearest.nameEnglish.ifBlank { nearest.nameArabic }
            isInMorocco -> "Morocco"
            else -> "Current Location"
        }

        val countryAr = when {
            isInMorocco -> "المغرب"
            !arAddress?.countryName.isNullOrBlank() -> arAddress!!.countryName
            nearest != null -> nearest.countryArabic
            else -> "موقعي الحالي"
        }

        val countryEn = when {
            isInMorocco -> "Morocco"
            !enAddress?.countryName.isNullOrBlank() -> enAddress!!.countryName
            nearest != null -> nearest.countryEnglish.ifBlank { nearest.countryArabic }
            else -> "Current Location"
        }

        return GpsResolutionResult.Success(
            latitude = lat,
            longitude = lng,
            labelArabic = "$baseAr (GPS)",
            labelEnglish = "$baseEn (GPS)",
            countryArabic = countryAr,
            countryEnglish = countryEn
        )
    }

    private suspend fun reverseGeocode(
        context: Context,
        lat: Double,
        lng: Double,
        locale: Locale
    ): Address? {
        if (!Geocoder.isPresent()) return null
        return withTimeoutOrNull(2500L) {
            withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, locale)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(lat, lng, 1) { addresses ->
                                if (cont.isActive) cont.resume(addresses.firstOrNull())
                            }
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun openLocationSourceSettings(context: Context) {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            openAppSettings(context)
        }
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
