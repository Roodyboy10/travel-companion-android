package com.example.mobile_dev_project.data.local


import androidx.room.*
import com.example.mobile_dev_project.data.local.dao.*
import com.example.mobile_dev_project.data.local.entity.*

@Database(
    entities = [
        DestinationEntity::class,
        AttractionEntity::class,
        FavoriteEntity::class,
        ItineraryEntity::class,
        ItineraryAttractionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun destinationDao(): DestinationDao
    abstract fun attractionDao(): AttractionDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun itineraryDao(): ItineraryDao

    companion object {
        const val FILE_NAME = "travel_companion.db"
    }
}