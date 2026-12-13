package com.example.mobile_dev_project.data.local.entity

import androidx.room.*

@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = AttractionEntity::class,
            parentColumns = ["id"],
            childColumns = ["attractionId"]
        )
    ]
)
data class FavoriteEntity(
    @PrimaryKey val attractionId: String
)