package com.example.mobile_dev_project.data.model

data class ResolvedPlace(
    val name: String, val country: String,
    val lat: Double, val lon: Double,
    val partialMatch: Boolean = false
)