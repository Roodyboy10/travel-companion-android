package com.example.mobile_dev_project.data.repo

import com.example.mobile_dev_project.data.model.Itinerary
import kotlinx.coroutines.flow.Flow

interface ItineraryRepository {
    fun observeItineraries(): Flow<List<Itinerary>>
    suspend fun create(name: String): String
    suspend fun rename(itineraryId: String, name: String)
    suspend fun delete(itineraryId: String)
    suspend fun addAttraction(itineraryId: String, attractionId: String)
    suspend fun removeAttraction(itineraryId: String, attractionId: String)
}