package com.example.mobile_dev_project.data.model

import androidx.annotation.DrawableRes

data class Destination(
    val id: String,
    val name: String,
    val region: String,
    val country: String,
    val coordinates: Coordinates,
    val description: String,
    @param:DrawableRes val imageRes: Int,
);

//Unique ID, name, region, country, latitude, longitude, description. Supply a local image reference here or through an associated local mapping for the Destination List.