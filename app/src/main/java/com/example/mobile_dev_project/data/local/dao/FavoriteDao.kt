package com.example.mobile_dev_project.data.local.dao

import androidx.room.*
import com.example.mobile_dev_project.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    // This handles adding an already favorite attraction to favorite without thorwing an error
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE attractionId = :attractionId")
    suspend fun delete(attractionId: String)

    @Query("SELECT attractionId FROM favorites")
    fun observeFavoriteAttractionIds(): Flow<List<String>>
}