package com.example.mobile_dev_project.util

import android.content.Intent
import androidx.core.net.toUri
import com.example.mobile_dev_project.data.model.Coordinates

fun buildMapIntent(coordinates: Coordinates): Intent =
    Intent(Intent.ACTION_VIEW).apply {
        data = "geo:${coordinates.latitude},${coordinates.longitude}".toUri()
    }