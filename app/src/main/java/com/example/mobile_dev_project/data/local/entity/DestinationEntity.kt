package com.example.mobile_dev_project.data.local.entity

import androidx.room.*
import com.example.mobile_dev_project.data.model.Coordinates

@Entity(tableName = "destinations")
data class DestinationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val country: String,
    val region: String?,
    @Embedded val coordinates: Coordinates
)