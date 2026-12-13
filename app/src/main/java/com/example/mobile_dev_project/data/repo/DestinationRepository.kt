package com.example.mobile_dev_project.data.repo

import com.example.mobile_dev_project.data.model.*

interface DestinationRepository {
    fun getDestinations(): List<Destination>
    fun getAttractions(destinationId: String): List<Attraction>
    fun getAttractions(): List<Attraction>
    fun getAttraction(attractionId: String): Attraction?
    fun getDestination(id: String): Destination?
    fun registerRemoteAttraction(place: ResolvedPlace, preview: AttractionPreview)
}