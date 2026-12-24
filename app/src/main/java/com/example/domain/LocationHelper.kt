package com.example.domain

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class DetectedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryName: String,
    val timezoneId: String
)

object LocationHelper {
    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): Result<DetectedLocation> = withContext(Dispatchers.IO) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            val location = suspendCancellableCoroutine { cont ->
                cont.invokeOnCancellation { cts.cancel() }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc -> cont.resume(loc) }
                    .addOnFailureListener { cont.resume(null) }
            }

            if (location == null) {
                return@withContext Result.failure(IllegalStateException("Unable to obtain GPS fix. Please select a city manually or check location services."))
            }

            var city = "Detected Location"
            var country = ""
            try {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale.getDefault())
                    .getFromLocation(location.latitude, location.longitude, 1)
                val first = addresses?.firstOrNull()
                if (first != null) {
                    city = first.locality ?: first.subAdminArea ?: first.adminArea ?: city
                    country = first.countryName ?: ""
                }
            } catch (_: Exception) {
                // Geocoder unavailable offline; keep coordinates cleanly
            }

            Result.success(
                DetectedLocation(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    cityName = city,
                    countryName = country,
                    timezoneId = TimeZone.getDefault().id
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
