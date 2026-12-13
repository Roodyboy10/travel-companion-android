package com.example.mobile_dev_project.data.repo

import com.example.mobile_dev_project.data.local.toModel
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.source.PlanningDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SavedPlacesRepository @Inject constructor(
    private val database: PlanningDataSource,
    private val destRepo: DestinationRepository
) {
    fun observeSavedDestinations(): Flow<List<Destination>> =
        database.destinationDao().observeDestinations().map { destinations ->
            destinations.map { entity -> destRepo.getDestinations().find { it.id == entity.id } ?: entity.toModel()
            }
        }

    fun observeSavedAttractions(): Flow<List<Attraction>> =
        database.attractionDao().observeAttractions().map { attractions ->
            attractions.map { entity -> destRepo.getAttractions().find { it.id == entity.id } ?: entity.toModel() }
        }
}