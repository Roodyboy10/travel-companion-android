package com.example.mobile_dev_project.data.model

data class AttractionPreview(
    val xid: String, val name: String,
    val description: String, val image: String?,
    val category: String = "Category unavailable",
    val lat: Double? = null, val lon: Double? = null)