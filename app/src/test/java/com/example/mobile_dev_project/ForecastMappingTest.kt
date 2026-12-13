package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.remote.CurrentDto
import com.example.mobile_dev_project.data.remote.ForecastDto
import com.example.mobile_dev_project.data.remote.toEntity
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ForecastMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    @Test fun liveResponseMapsAllOfflineFields() {
        val raw = requireNotNull(javaClass.getResource("/forecast-live.json")).readText()
        val response = json.decodeFromString<ForecastDto>(raw)
        val entity = response.toEntity()
        val timeStampedWeather = entity.timeStampedWeathers.first()
        val weather = timeStampedWeather.weather
        assertEquals(-18000, entity.timeZone)
        assertEquals(1795737600, timeStampedWeather.time)
        assertEquals(66.0, weather.humidity)
        assertEquals("overcast clouds", weather.description)
        assertEquals(273.47, weather.temp)
        assertEquals("https://openweathermap.org/payload/api/media/file/04n.png", weather.iconUrl)
    }
}
