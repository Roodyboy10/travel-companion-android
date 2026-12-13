package com.example.mobile_dev_project.data.model

data class Itinerary(
    val id: String,
    val name: String,
    val attractionIds: List<String> = emptyList(),
)