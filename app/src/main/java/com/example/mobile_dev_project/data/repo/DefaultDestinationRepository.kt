package com.example.mobile_dev_project.data.repo

import com.example.mobile_dev_project.data.local.*
import com.example.mobile_dev_project.data.model.*
import com.example.mobile_dev_project.data.source.InMemoryDataSource
import javax.inject.Inject

class DefaultDestinationRepository @Inject constructor(
    private val dataSource: InMemoryDataSource,
): DestinationRepository {

    // Temporarily store remote places until the user saves them to Room
    private val remoteDestinations = mutableMapOf<String, Destination>()
    private val remoteAttractions = mutableMapOf<String, Attraction>()

    override fun getDestinations(): List<Destination> = dataSource.getDestinations()
    override fun getAttractions(): List<Attraction> = dataSource.getAttractions()
    override fun getAttractions(destinationId: String): List<Attraction> = dataSource.getAttractions(destinationId)
    override fun getAttraction(attractionId: String): Attraction? = dataSource.getAttraction(attractionId) ?: remoteAttractions[attractionId]

    override fun getDestination(id: String): Destination? = dataSource.getDestinations().find { it.id == id } ?: remoteDestinations[id]

    override fun registerRemoteAttraction(place: ResolvedPlace, preview: AttractionPreview) {

        val destination = place.toDestination()
        val attraction = preview.toAttraction(destination.id)

        require(dataSource.getAttraction(attraction.id) == null) {
            "Attraction is ID already taken"
        }

        remoteDestinations[destination.id] = destination
        remoteAttractions[attraction.id] = attraction
    }
}