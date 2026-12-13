package com.example.mobile_dev_project.data.model

import androidx.annotation.DrawableRes

data class Attraction(
    val id: String,
    val destinationId: String,
    val name: String,
    val categories: List<AttractionCategories>,
    val coordinates: Coordinates,
    val description: String,
    @param:DrawableRes val imageRes: Int,
    val xid: String? = null,
    val remoteCategory: String? = null,
    val imageUrl: String? = null
)

// Unique ID, destination ID, name, categories, latitude, longitude, description, image resource reference.