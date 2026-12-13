package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.remote.ForecastDto
import com.example.mobile_dev_project.data.remote.PlaceDto
import com.example.mobile_dev_project.data.remote.toEntity
import com.example.mobile_dev_project.data.remote.toModel
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ResolvedPlaceMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    @Test fun resolvedPlaceMapsAllFields() {
        val raw = requireNotNull(javaClass.getResource("/resolved-place.json")).readText()
        val response = json.decodeFromString<PlaceDto>(raw)
        val entity = response.toModel()
        assertEquals("london", entity.name)
        assertEquals("GB", entity.country)
        assertEquals(51.50853, entity.lat, 0.1)
        assertEquals(-0.12574, entity.lon, 0.1)
        assertEquals(false, entity.partialMatch)
    }
}