package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class IndianCity(
    val nameEn: String,
    val nameHi: String,
    val state: String,
    val latitude: Double,
    val longitude: Double
)

object IndianCities {
    val all = listOf(
        IndianCity("Delhi NCR", "दिल्ली एनसीआर", "Delhi", 28.6139, 77.2090),
        IndianCity("Mumbai", "मुंबई", "Maharashtra", 19.0760, 72.8777),
        IndianCity("Bengaluru", "बेंगलुरु", "Karnataka", 12.9716, 77.5946),
        IndianCity("Jaipur", "जयपुर", "Rajasthan", 26.9124, 75.7873),
        IndianCity("Lucknow", "लखनऊ", "Uttar Pradesh", 26.8467, 80.9462),
        IndianCity("Patna", "पटना", "Bihar", 25.5941, 85.1376),
        IndianCity("Hyderabad", "हैदराबाद", "Telangana", 17.3850, 78.4867),
        IndianCity("Pune", "पुणे", "Maharashtra", 18.5204, 73.8567),
        IndianCity("Ahmedabad", "अहमदाबाद", "Gujarat", 23.0225, 72.5714),
        IndianCity("Kolkata", "कोलकाता", "West Bengal", 22.5726, 88.3639),
        IndianCity("Chennai", "चेन्नई", "Tamil Nadu", 13.0827, 80.2707),
        IndianCity("Indore", "इंदौर", "Madhya Pradesh", 22.7196, 75.8577),
        IndianCity("Varanasi", "वाराणसी", "Uttar Pradesh", 25.3176, 82.9739),
        IndianCity("Chandigarh", "चंडीगढ़", "Chandigarh", 30.7333, 76.7794),
        IndianCity("Bhopal", "भोपाल", "Madhya Pradesh", 23.2599, 77.4126),
        IndianCity("Nagpur", "नागपुर", "Maharashtra", 21.1458, 79.0882)
    )

    fun findByName(name: String): IndianCity? =
        all.firstOrNull { it.nameEn.equals(name, ignoreCase = true) || it.nameHi == name }

    fun nearestCity(lat: Double, lon: Double): IndianCity =
        all.minByOrNull { haversineKm(lat, lon, it.latitude, it.longitude) } ?: all.first()

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

data class DeviceCoordinates(
    val latitude: Double,
    val longitude: Double,
    val nearestCity: IndianCity
)

class LocationHelper(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun fetchCoarseLocation(): DeviceCoordinates? {
        return try {
            val tokenSource = CancellationTokenSource()
            val location = suspendCancellableCoroutine { cont ->
                cont.invokeOnCancellation { tokenSource.cancel() }
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            cont.resume(loc)
                        } else {
                            fusedClient.lastLocation
                                .addOnSuccessListener { last -> cont.resume(last) }
                                .addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
            }
            location?.let {
                DeviceCoordinates(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    nearestCity = IndianCities.nearestCity(it.latitude, it.longitude)
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
