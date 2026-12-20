package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.example.data.local.AppLanguage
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

data class IndianState(
    val nameEn: String,
    val nameHi: String
)

data class IndianDistrict(
    val nameEn: String,
    val nameHi: String,
    val stateEn: String,
    val stateHi: String
)

data class IndianCity(
    val nameEn: String,
    val nameHi: String,
    val districtEn: String,
    val districtHi: String,
    val state: String,
    val stateHi: String,
    val latitude: Double,
    val longitude: Double
)

data class LocationFilter(
    val state: String = IndianCities.ALL_INDIA,
    val district: String = IndianCities.ALL,
    val city: String = IndianCities.ALL
) {
    val isAllIndia: Boolean get() = state == IndianCities.ALL_INDIA || state.isBlank()
}

data class LocationSearchResult(
    val states: List<IndianState>,
    val districts: List<IndianDistrict>,
    val cities: List<IndianCity>
)

object IndianCities {
    const val ALL_INDIA = "All India"
    const val ALL = "All"

    val all: List<IndianCity> by lazy {
        buildList {
            addAll(indiaLocationsNorth)
            addAll(indiaLocationsCentral)
            addAll(indiaLocationsWest)
            addAll(indiaLocationsEast)
            addAll(indiaLocationsSouth)
            addAll(indiaLocationsNorthEast)
        }.distinctBy {
            "${it.state.lowercase()}|${it.districtEn.lowercase()}|${it.nameEn.lowercase()}"
        }
    }

    val states: List<IndianState> by lazy {
        all.distinctBy { it.state }
            .map { IndianState(nameEn = it.state, nameHi = it.stateHi) }
            .sortedBy { it.nameEn }
    }

    val popularCities: List<IndianCity> by lazy {
        val names = listOf(
            "Delhi NCR", "Lucknow", "Jaipur", "Mumbai", "Patna",
            "Bengaluru", "Indore", "Varanasi", "Pune", "Ahmedabad", "Hyderabad", "Kolkata"
        )
        names.mapNotNull { findByName(it) }
    }

    fun findState(name: String): IndianState? =
        states.firstOrNull { it.nameEn.equals(name, ignoreCase = true) || it.nameHi == name }

    fun districtsForState(stateEn: String): List<IndianDistrict> =
        all.filter { it.state.equals(stateEn, ignoreCase = true) }
            .distinctBy { it.districtEn }
            .map { IndianDistrict(it.districtEn, it.districtHi, it.state, it.stateHi) }
            .sortedBy { it.nameEn }

    fun citiesForDistrict(stateEn: String, districtEn: String): List<IndianCity> =
        all.filter {
            it.state.equals(stateEn, ignoreCase = true) &&
                it.districtEn.equals(districtEn, ignoreCase = true)
        }

    fun citiesInState(stateEn: String): List<IndianCity> =
        all.filter { it.state.equals(stateEn, ignoreCase = true) }

    fun findByName(name: String): IndianCity? {
        if (name.isBlank() || name.equals(ALL_INDIA, ignoreCase = true) || name.equals(ALL, ignoreCase = true)) {
            return null
        }
        return all.firstOrNull { it.nameEn.equals(name, ignoreCase = true) || it.nameHi == name }
            ?: all.firstOrNull { it.districtEn.equals(name, ignoreCase = true) || it.districtHi == name }
    }

    fun search(query: String): LocationSearchResult {
        val q = query.trim()
        if (q.isBlank()) return LocationSearchResult(emptyList(), emptyList(), emptyList())
        val matchingStates = states.filter {
            it.nameEn.contains(q, ignoreCase = true) || it.nameHi.contains(q, ignoreCase = true)
        }
        val matchingDistricts = all.distinctBy { "${it.state}|${it.districtEn}" }
            .map { IndianDistrict(it.districtEn, it.districtHi, it.state, it.stateHi) }
            .filter {
                it.nameEn.contains(q, ignoreCase = true) ||
                    it.nameHi.contains(q, ignoreCase = true)
            }
        val matchingCities = all.filter {
            it.nameEn.contains(q, ignoreCase = true) ||
                it.nameHi.contains(q, ignoreCase = true) ||
                it.districtEn.contains(q, ignoreCase = true) ||
                it.districtHi.contains(q, ignoreCase = true)
        }
        return LocationSearchResult(
            states = matchingStates.take(15),
            districts = matchingDistricts.take(40),
            cities = matchingCities.take(60)
        )
    }

    fun matchesLocation(
        itemCity: String,
        itemState: String,
        filter: LocationFilter
    ): Boolean {
        if (filter.isAllIndia) return true
        if (filter.city != ALL && filter.city.isNotBlank()) {
            return itemCity.equals(filter.city, ignoreCase = true)
        }
        val resolvedCity = findByName(itemCity)
        if (filter.district != ALL && filter.district.isNotBlank()) {
            val districtMatch = resolvedCity?.districtEn.equals(filter.district, ignoreCase = true) ||
                itemCity.equals(filter.district, ignoreCase = true)
            val stateMatch = itemState.equals(filter.state, ignoreCase = true) ||
                resolvedCity?.state.equals(filter.state, ignoreCase = true)
            return districtMatch && stateMatch
        }
        return itemState.equals(filter.state, ignoreCase = true) ||
            resolvedCity?.state.equals(filter.state, ignoreCase = true)
    }

    fun formatFilterChipLabel(filter: LocationFilter, language: AppLanguage): String {
        if (filter.isAllIndia) {
            return if (language == AppLanguage.HINDI) "संपूर्ण भारत" else ALL_INDIA
        }
        if (filter.city != ALL && filter.city.isNotBlank()) {
            val cityObj = findByName(filter.city)
            return if (language == AppLanguage.HINDI) cityObj?.nameHi ?: filter.city else cityObj?.nameEn ?: filter.city
        }
        if (filter.district != ALL && filter.district.isNotBlank()) {
            val distObj = all.firstOrNull {
                it.state.equals(filter.state, ignoreCase = true) &&
                    it.districtEn.equals(filter.district, ignoreCase = true)
            }
            val distName = if (language == AppLanguage.HINDI) distObj?.districtHi ?: filter.district else distObj?.districtEn ?: filter.district
            return if (language == AppLanguage.HINDI) "$distName जिला" else "$distName Dist."
        }
        val st = findState(filter.state)
        return if (language == AppLanguage.HINDI) st?.nameHi ?: filter.state else st?.nameEn ?: filter.state
    }

    fun formatCityWithDistrictAndState(cityName: String, stateName: String, language: AppLanguage): String {
        val obj = findByName(cityName)
        return if (obj != null) {
            if (language == AppLanguage.HINDI) {
                if (obj.nameHi == obj.districtHi) "${obj.nameHi}, ${obj.stateHi}"
                else "${obj.nameHi} (${obj.districtHi}), ${obj.stateHi}"
            } else {
                if (obj.nameEn == obj.districtEn) "${obj.nameEn}, ${obj.state}"
                else "${obj.nameEn} (${obj.districtEn}), ${obj.state}"
            }
        } else {
            "$cityName, $stateName"
        }
    }

    fun referenceCoordinates(filter: LocationFilter): Pair<Double, Double>? {
        if (filter.isAllIndia) return null
        if (filter.city != ALL && filter.city.isNotBlank()) {
            findByName(filter.city)?.let { return it.latitude to it.longitude }
        }
        if (filter.district != ALL && filter.district.isNotBlank()) {
            citiesForDistrict(filter.state, filter.district).firstOrNull()?.let {
                return it.latitude to it.longitude
            }
        }
        citiesInState(filter.state).firstOrNull()?.let { return it.latitude to it.longitude }
        return null
    }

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
