package com.example.mobile_dev_project.data.local.entity

import androidx.room.*

@Entity(tableName = "itineraries")
data class ItineraryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)