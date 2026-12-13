package com.example.mobile_dev_project.data.remote

import com.example.mobile_dev_project.data.model.ResolvedPlace
import kotlinx.serialization.Serializable

@Serializable
data class PlaceDto(
    val name: String? = null,
    val country: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val partialMatch: Boolean = false
)
fun PlaceDto.toModel(): ResolvedPlace {
    val latitude = requireNotNull(lat)
    val longitude = requireNotNull(lon)
    require(latitude.isFinite() && latitude in -90.0..90.0)
    require(longitude.isFinite() &&
            longitude in -180.0..180.0)
    return ResolvedPlace(
        requireNotNull(name).also {
            require(it.isNotBlank()) },
        country?.takeIf { it.isNotBlank() }
            ?: "Unknown country",
        latitude, longitude, partialMatch)
}
