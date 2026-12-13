package com.example.mobile_dev_project.data.source

import com.example.mobile_dev_project.data.local.dao.*

// Implemented with assistance from ChatGPT
// Separates the repositories from the actual Room database.
// Allows us to use a fake data source for local JVM tests.
interface PlanningDataSource {

    fun favoriteDao(): FavoriteDao

    fun itineraryDao(): ItineraryDao

    fun attractionDao(): AttractionDao

    fun destinationDao(): DestinationDao

    suspend fun <T> withTransaction(block: suspend () -> T): T
}