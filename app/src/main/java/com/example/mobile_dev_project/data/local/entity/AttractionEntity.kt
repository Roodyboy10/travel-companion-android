package com.example.mobile_dev_project.data.local.entity

import androidx.room.*
import com.example.mobile_dev_project.data.model.Coordinates

@Entity(
    tableName = "attractions",
    foreignKeys = [
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["id"],
            childColumns = ["destinationId"]
        )
    ],
    indices = [
        Index("destinationId")
    ]
)
data class AttractionEntity(
    @PrimaryKey val id: String,
    val destinationId: String,
    val xid: String?,
    val name: String,
    val categories: String?,
    val description: String?,
    @Embedded val coordinates: Coordinates,
    val imageUrl: String?
)