package com.example.mobile_dev_project.data.repo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class AppSettings(
    val setCelsius: Boolean = true,
    val showCategories: Boolean = true
) {
    fun displayTemperature(celsius: Double): Double {
        return if (setCelsius) {
            celsius
        }
        else {
            celsius * 9.0 / 5.0 + 32.0
        }
    }

    fun temperatureUnit(): String {
        return if (setCelsius) "°C" else "°F"
    }
}

@Singleton
class SettingsRepository @Inject constructor(
    private val store: DataStore<Preferences>
) {
    val settings: Flow<AppSettings> = store.data.map { values ->
        AppSettings(
            setCelsius = values[SET_CELS] ?: true,
            showCategories = values[SHOW_CAT] ?: true,
        )
    }
    suspend fun setSetCelsius(value: Boolean) { store.edit { it[SET_CELS] = value } }
    suspend fun setShowCategories(value: Boolean) { store.edit { it[SHOW_CAT] = value } }

    private companion object {
        val SET_CELS = booleanPreferencesKey("set_celsius")
        val SHOW_CAT = booleanPreferencesKey("show_categories")
    }
}
