package com.example.mobile_dev_project.data.local

import androidx.room.*
import com.example.mobile_dev_project.data.local.entity.ItineraryAttractionEntity
import com.example.mobile_dev_project.data.local.entity.ItineraryEntity

data class ItineraryWithAttractions(
    @Embedded
    val itinerary: ItineraryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "itineraryId",
    )
    val attractions: List<ItineraryAttractionEntity>
)