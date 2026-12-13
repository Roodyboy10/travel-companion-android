package com.example.mobile_dev_project.data.local.entity

import androidx.room.*

@Entity(
    tableName = "itinerary_attractions",
    primaryKeys = ["itineraryId", "attractionId"],
    foreignKeys = [
        ForeignKey(
            entity = ItineraryEntity::class,
            parentColumns = ["id"],
            childColumns = ["itineraryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AttractionEntity::class,
            parentColumns = ["id"],
            childColumns = ["attractionId"]
        )
    ],
    indices = [Index("attractionId")]
)
data class ItineraryAttractionEntity(
    val itineraryId: Long,
    val attractionId: String,
)