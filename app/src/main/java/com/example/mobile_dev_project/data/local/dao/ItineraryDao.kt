package com.example.mobile_dev_project.data.local.dao

import androidx.room.*
import com.example.mobile_dev_project.data.local.ItineraryWithAttractions
import com.example.mobile_dev_project.data.local.entity.ItineraryEntity
import com.example.mobile_dev_project.data.local.entity.ItineraryAttractionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItineraryDao {

    @Insert
    suspend fun insert(itinerary: ItineraryEntity): Long

    @Query("SELECT * FROM itineraries WHERE id = :id")
    suspend fun getItinerary(id: Long): ItineraryEntity?

    @Transaction
    @Query("SELECT * FROM itineraries")
    fun observeItineraries(): Flow<List<ItineraryWithAttractions>>

    @Query("UPDATE itineraries SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String): Int

    @Query("DELETE FROM itineraries WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAttraction(itineraryAttraction: ItineraryAttractionEntity)

    @Query(
    """
        DELETE FROM itinerary_attractions 
        WHERE itineraryId = :itineraryId AND attractionId = :attractionId
        """
    )
    suspend fun removeAttraction(itineraryId: Long, attractionId: String)

    // used for testing
    @Query("SELECT COUNT(*) FROM itinerary_attractions WHERE itineraryId = :itineraryId")
    suspend fun countAttractions(itineraryId: Long): Int
}