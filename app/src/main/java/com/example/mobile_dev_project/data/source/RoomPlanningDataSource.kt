package com.example.mobile_dev_project.data.source

import androidx.room.withTransaction
import com.example.mobile_dev_project.data.local.AppDatabase
import javax.inject.Inject

// Provides access to the DAOs from the Room database
class RoomPlanningDataSource @Inject constructor(
    private val database: AppDatabase
) : PlanningDataSource {

    override fun favoriteDao() = database.favoriteDao()

    override fun itineraryDao() = database.itineraryDao()

    override fun attractionDao() = database.attractionDao()

    override fun destinationDao() = database.destinationDao()

    override suspend fun <T> withTransaction(block: suspend () -> T): T =
        database.withTransaction(block)
}