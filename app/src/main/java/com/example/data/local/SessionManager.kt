package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "apna_bharat_prefs")

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी")
}

class SessionManager(private val context: Context) {
    private val keyUserId = longPreferencesKey("current_user_id")
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keySelectedState = stringPreferencesKey("selected_state")
    private val keySelectedDistrict = stringPreferencesKey("selected_district")
    private val keySelectedCity = stringPreferencesKey("selected_city")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")

    val currentUserIdFlow: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[keyUserId]?.takeIf { it > 0L }
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        if (prefs[keyLanguage] == AppLanguage.HINDI.code) AppLanguage.HINDI else AppLanguage.ENGLISH
    }

    val locationFilterFlow: Flow<LocationFilter> = context.dataStore.data.map { prefs ->
        val rawState = prefs[keySelectedState]
        val rawDistrict = prefs[keySelectedDistrict]
        val rawCity = prefs[keySelectedCity]
        when {
            rawState == null && (rawCity == null || rawCity == IndianCities.ALL_INDIA) -> {
                LocationFilter()
            }
            rawState == null && rawCity != null -> {
                val cityObj = IndianCities.findByName(rawCity)
                if (cityObj != null) {
                    LocationFilter(cityObj.state, cityObj.districtEn, cityObj.nameEn)
                } else {
                    LocationFilter()
                }
            }
            rawState == IndianCities.ALL_INDIA -> LocationFilter()
            else -> LocationFilter(
                state = rawState ?: IndianCities.ALL_INDIA,
                district = rawDistrict ?: IndianCities.ALL,
                city = rawCity ?: IndianCities.ALL
            )
        }
    }

    val selectedCityFlow: Flow<String> = locationFilterFlow.map { filter ->
        when {
            filter.isAllIndia -> IndianCities.ALL_INDIA
            filter.city != IndianCities.ALL -> filter.city
            filter.district != IndianCities.ALL -> filter.district
            else -> filter.state
        }
    }

    val darkThemeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyDarkTheme] ?: false
    }

    suspend fun setCurrentUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId != null && userId > 0L) {
                prefs[keyUserId] = userId
            } else {
                prefs.remove(keyUserId)
            }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }

    suspend fun setLocationFilter(filter: LocationFilter) {
        context.dataStore.edit { prefs ->
            prefs[keySelectedState] = filter.state
            prefs[keySelectedDistrict] = filter.district
            prefs[keySelectedCity] = filter.city
        }
    }

    suspend fun setSelectedCity(city: String) {
        if (city == IndianCities.ALL_INDIA || city == IndianCities.ALL) {
            setLocationFilter(LocationFilter())
        } else {
            val found = IndianCities.findByName(city)
            if (found != null) {
                setLocationFilter(LocationFilter(found.state, found.districtEn, found.nameEn))
            } else {
                setLocationFilter(LocationFilter())
            }
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyDarkTheme] = enabled
        }
    }
}
