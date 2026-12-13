package com.example.mobile_dev_project.data.local.dao

import androidx.room.*
import com.example.mobile_dev_project.data.local.entity.DestinationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DestinationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(destination: DestinationEntity)

    @Query("SELECT * FROM destinations")
    fun observeDestinations(): Flow<List<DestinationEntity>>

    @Query("SELECT * FROM destinations WHERE id = :id")
    suspend fun getDestination(id: String): DestinationEntity?
}
