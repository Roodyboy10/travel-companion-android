package com.example.mobile_dev_project.data.repo

import com.example.mobile_dev_project.data.local.entity.*
import com.example.mobile_dev_project.data.local.*
import com.example.mobile_dev_project.data.model.Itinerary
import com.example.mobile_dev_project.data.source.PlanningDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultItineraryRepository @Inject constructor(
    private val database: PlanningDataSource,
    private val destRepo: DestinationRepository,
): ItineraryRepository {

    private val itineraryDao = database.itineraryDao()
    private val attractionDao = database.attractionDao()
    private val destinationDao = database.destinationDao()

    override fun observeItineraries(): Flow<List<Itinerary>> =
        itineraryDao.observeItineraries().map { itineraries ->
            itineraries.map { it.toModel() }
        }

    override suspend fun create(name: String): String {
        require(name.isNotBlank()) {
            "New name cannot be blank or only contain whitespace"
        }

        return itineraryDao.insert(
            ItineraryEntity(name = name.trim())
        ).toString()
    }

    override suspend fun rename(itineraryId: String, name: String) {
        require(name.isNotBlank()) {
            "New name cannot be blank or only contain whitespace"
        }

        val updatedRows = itineraryDao.rename(itineraryId.toLong(), name.trim())

        require(updatedRows > 0) {
            "Itinerary ID does not exist"
        }
    }

    override suspend fun delete(itineraryId: String) {
        val deletedRows = itineraryDao.delete(itineraryId.toLong())

        require(deletedRows > 0) {
            "Itinerary ID does not exist"
        }
    }

    override suspend fun addAttraction(itineraryId: String, attractionId: String) {

        database.withTransaction {

            require(itineraryDao.getItinerary(itineraryId.toLong()) != null) {
                "Itinerary ID does not exist"
            }

            if (attractionDao.getAttraction(attractionId) == null) {
                val attraction = destRepo.getAttraction(attractionId)
                    ?: throw IllegalArgumentException(
                        "Attraction ID does not exist"
                    )

                val destination = destRepo.getDestination(attraction.destinationId)
                    ?: throw IllegalArgumentException(
                        "Destination ID does not exist"
                    )

                destinationDao.insert(destination.toEntity())
                attractionDao.insert(attraction.toEntity())
            }

            itineraryDao.addAttraction(
                ItineraryAttractionEntity(itineraryId.toLong(), attractionId)
            )
        }
    }

    override suspend fun removeAttraction(itineraryId: String, attractionId: String) {

        database.withTransaction {

            require(itineraryDao.getItinerary(itineraryId.toLong()) != null) {
                "Itinerary ID does not exist"
            }

            require(
                attractionDao.getAttraction(attractionId) != null ||
                        destRepo.getAttraction(attractionId) != null
            ) {
                "Attraction ID does not exist"
            }

            itineraryDao.removeAttraction(itineraryId.toLong(), attractionId)
        }
    }
}