package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.local.ItineraryWithAttractions
import com.example.mobile_dev_project.data.local.dao.*
import com.example.mobile_dev_project.data.local.entity.*
import com.example.mobile_dev_project.data.source.PlanningDataSource
import kotlinx.coroutines.flow.MutableStateFlow

// Replaces Room with in-memory collections for local repository tests.
class FakePlanningDataSource : PlanningDataSource {

    private val destinations = MutableStateFlow<List<DestinationEntity>>(emptyList())
    private val attractions = MutableStateFlow<List<AttractionEntity>>(emptyList())
    private val favorites = MutableStateFlow<List<String>>(emptyList())
    private val itineraries = MutableStateFlow<List<ItineraryWithAttractions>>(emptyList())
    private var nextItineraryId = 1L

    private val destinationDao = object : DestinationDao {
        override suspend fun insert(destination: DestinationEntity) {
            if (getDestination(destination.id) == null)
                destinations.value += destination
        }

        override suspend fun getDestination(id: String): DestinationEntity? =
            destinations.value.find { it.id == id }

        override fun observeDestinations() = destinations
    }

    private val attractionDao = object : AttractionDao {
        override suspend fun insert(attraction: AttractionEntity) {
            if (getAttraction(attraction.id) == null)
                attractions.value += attraction
        }

        override suspend fun getAttraction(id: String): AttractionEntity? =
            attractions.value.find { it.id == id }

        override fun observeAttractions() = attractions
    }

    private val favoriteDao = object : FavoriteDao {
        override suspend fun insert(favorite: FavoriteEntity) {
            if (favorite.attractionId !in favorites.value)
                favorites.value += favorite.attractionId
        }

        override suspend fun delete(attractionId: String) {
            favorites.value = favorites.value.filter { it != attractionId }
        }

        override fun observeFavoriteAttractionIds() = favorites
    }

    private val itineraryDao = object : ItineraryDao {
        override suspend fun insert(itinerary: ItineraryEntity): Long {
            val id = nextItineraryId++
            itineraries.value += ItineraryWithAttractions(
                itinerary = itinerary.copy(id = id),
                attractions = emptyList()
            )
            return id
        }

        override suspend fun getItinerary(id: Long): ItineraryEntity? =
            itineraries.value.find { it.itinerary.id == id }?.itinerary

        override fun observeItineraries() = itineraries

        override suspend fun rename(id: Long, name: String): Int {
            if (getItinerary(id) == null) return 0
            itineraries.value = itineraries.value.map {
                if (it.itinerary.id == id)
                    it.copy(itinerary = it.itinerary.copy(name = name))
                else it
            }
            return 1
        }

        override suspend fun delete(id: Long): Int {
            if (getItinerary(id) == null) return 0
            itineraries.value = itineraries.value.filter { it.itinerary.id != id }
            return 1
        }

        override suspend fun addAttraction(itineraryAttraction: ItineraryAttractionEntity) {
            itineraries.value = itineraries.value.map {
                if (it.itinerary.id == itineraryAttraction.itineraryId &&
                    itineraryAttraction !in it.attractions)
                    it.copy(attractions = it.attractions + itineraryAttraction)
                else it
            }
        }

        override suspend fun removeAttraction(itineraryId: Long, attractionId: String) {
            itineraries.value = itineraries.value.map {
                if (it.itinerary.id == itineraryId)
                    it.copy(attractions = it.attractions.filter { attraction ->
                        attraction.attractionId != attractionId
                    })
                else it
            }
        }

        override suspend fun countAttractions(itineraryId: Long): Int =
            itineraries.value.find { it.itinerary.id == itineraryId }?.attractions?.size ?: 0
    }

    override fun destinationDao() = destinationDao
    override fun attractionDao() = attractionDao
    override fun favoriteDao() = favoriteDao
    override fun itineraryDao() = itineraryDao

    // Executes operations without requiring a real Room transaction.
    override suspend fun <T> withTransaction(block: suspend () -> T): T = block()
}