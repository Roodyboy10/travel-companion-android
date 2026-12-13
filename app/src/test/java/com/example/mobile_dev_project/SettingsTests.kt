package com.example.mobile_dev_project

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.example.mobile_dev_project.data.repo.AppSettings
import com.example.mobile_dev_project.data.repo.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

// Fake storage for JVM testing, with ChatGPT assistance.
private class FakeSettingsStore : DataStore<Preferences> {

    private val values = MutableStateFlow<Preferences>(
        emptyPreferences()
    )
    override val data = values

    override suspend fun updateData(
        transform: suspend (Preferences) -> Preferences
    ): Preferences {
        values.value = transform(values.value)
        return values.value
    }
}

class SettingsTest {
    @Test
    fun defaultsAndDisplayBehavior() = runTest {
        val repository = SettingsRepository(FakeSettingsStore())
        val settings = repository.settings.first()

        assertTrue(settings.setCelsius)
        assertTrue(settings.showCategories)

        assertEquals(20.0, settings.displayTemperature(20.0), 0.001)
        assertEquals("°C", settings.temperatureUnit())
    }
    @Test
    fun changedSettingsAndDisplayBehavior() = runTest {
        val repository = SettingsRepository(FakeSettingsStore())

        repository.setSetCelsius(false)

        var settings = repository.settings.first()

        assertFalse(settings.setCelsius)
        assertTrue(settings.showCategories)

        assertEquals(68.0, settings.displayTemperature(20.0), 0.001)
        assertEquals("°F", settings.temperatureUnit())

        repository.setShowCategories(false)

        settings = repository.settings.first()

        assertFalse(settings.showCategories)
        assertFalse(settings.setCelsius)

        repository.setSetCelsius(true)
        repository.setShowCategories(true)

        assertEquals( AppSettings(), repository.settings.first())
    }
}