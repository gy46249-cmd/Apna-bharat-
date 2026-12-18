package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
    private val keySelectedCity = stringPreferencesKey("selected_city")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")

    val currentUserIdFlow: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[keyUserId]?.takeIf { it > 0L }
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        if (prefs[keyLanguage] == AppLanguage.HINDI.code) AppLanguage.HINDI else AppLanguage.ENGLISH
    }

    val selectedCityFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keySelectedCity] ?: "All India"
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

    suspend fun setSelectedCity(city: String) {
        context.dataStore.edit { prefs ->
            prefs[keySelectedCity] = city
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyDarkTheme] = enabled
        }
    }
}
