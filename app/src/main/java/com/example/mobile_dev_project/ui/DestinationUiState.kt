package com.example.mobile_dev_project.ui

import com.example.mobile_dev_project.data.model.Weather
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.AttractionPreview
import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.model.Forecast
import com.example.mobile_dev_project.data.model.Itinerary
import com.example.mobile_dev_project.data.model.ResolvedPlace
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.data.repo.AppSettings

data class DestinationUiState(
    val destinations: List<Destination> = emptyList(),
    val selectedDestinationId: String? = null,
    val selectedDestination: Destination? = null,
    val destinationAttractions: List<Attraction> = listOf(),
    val selectedAttractionId: String? = null,
    val selectedAttraction: Attraction? = null,
    val itineraries: List<Itinerary> = emptyList(),
    val selectedItinerary: Itinerary? = null,
    val itineraryAttractions: List<Attraction> = emptyList(),
    val favoriteAttractionIds: Set<String> = setOf(),
    val isLoading: Boolean = false,
    val loadings: Map<Task, Status>,
    val currentWeather : Weather?,
    val forecast: Forecast?,
    val foundDestination: ResolvedPlace?,
    val foundAttractions: List<AttractionPreview>,
    val selectedApiAttractionXid: String?,
    val selectedApiAttraction: AttractionPreview?,
    val destinationNotFound: Boolean,
    val invalidDestinationName: Boolean,
    val invalidRadiusCoordinates: Boolean,
    val favoriteAttractions: List<Attraction> = emptyList(),
    val settings: AppSettings = AppSettings(),
)