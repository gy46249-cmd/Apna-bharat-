package com.example.data.location

import kotlin.math.cos
import kotlin.math.sin

internal fun dist(
    stateEn: String,
    stateHi: String,
    distEn: String,
    distHi: String,
    lat: Double,
    lon: Double,
    vararg towns: Pair<String, String>
): List<IndianCity> {
    val entries = if (towns.isEmpty()) arrayOf(distEn to distHi) else towns
    return entries.mapIndexed { idx, (nameEn, nameHi) ->
        if (idx == 0) {
            IndianCity(nameEn, nameHi, distEn, distHi, stateEn, stateHi, lat, lon)
        } else {
            // Deterministic slight radial offset so secondary towns have distinct nearby coordinates
            val angle = idx * 1.15
            val radius = 0.08 + ((idx % 4) * 0.04)
            IndianCity(
                nameEn = nameEn,
                nameHi = nameHi,
                districtEn = distEn,
                districtHi = distHi,
                state = stateEn,
                stateHi = stateHi,
                latitude = lat + sin(angle) * radius,
                longitude = lon + cos(angle) * radius
            )
        }
    }
}
