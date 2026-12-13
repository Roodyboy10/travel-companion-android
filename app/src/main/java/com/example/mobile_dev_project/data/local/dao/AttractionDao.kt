package com.example.mobile_dev_project.data.local.dao

import androidx.room.*
import com.example.mobile_dev_project.data.local.entity.AttractionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttractionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(attraction: AttractionEntity)

    @Query("SELECT * FROM attractions")
    fun observeAttractions(): Flow<List<AttractionEntity>>

    @Query("SELECT * FROM attractions WHERE id = :id")
    suspend fun getAttraction(id: String): AttractionEntity?
}
