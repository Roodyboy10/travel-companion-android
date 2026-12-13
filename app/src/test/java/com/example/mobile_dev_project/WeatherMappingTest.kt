package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.remote.CurrentDto
import com.example.mobile_dev_project.data.remote.toEntity
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class WeatherMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    @Test fun liveResponseMapsAllOfflineFields() {
        val raw = requireNotNull(javaClass.getResource("/weather-live.json")).readText()
        val response = json.decodeFromString<CurrentDto>(raw)
        val entity = response.toEntity()
        assertEquals(67.0, entity.humidity)
        assertEquals("overcast clouds", entity.description)
        assertEquals(273.46, entity.temp)
        assertEquals("https://openweathermap.org/payload/api/media/file/04n.png", entity.iconUrl)
    }
}
