package com.example.mobile_dev_project.data.local

import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.local.entity.*
import com.example.mobile_dev_project.data.model.*

fun Destination.toEntity(): DestinationEntity {
    return DestinationEntity(
        id = id,
        name = name,
        country = country,
        region = region,
        coordinates = coordinates
    )
}

fun Attraction.toEntity(): AttractionEntity {
    return AttractionEntity(
        id = id,
        destinationId = destinationId,
        xid = xid,
        name = name,
        categories =  remoteCategory ?: categories.joinToString(",") { it.name },
        description = description,
        coordinates = coordinates,
        imageUrl = imageUrl
    )
}

fun ItineraryWithAttractions.toModel(): Itinerary {
    return Itinerary(
        id = itinerary.id.toString(),
        name = itinerary.name,
        attractionIds = attractions.map { it.attractionId }
    )
}

fun ResolvedPlace.toDestination(): Destination {
    return Destination(
        id = "$country:$name:$lat:$lon",
        name = name,
        region = "",
        country = country,
        coordinates = Coordinates(lat, lon),
        description = "",
        imageRes = R.drawable.drawing_box
    )
}

fun AttractionPreview.toAttraction(destinationId: String): Attraction {
    return Attraction(
        id = xid,
        destinationId = destinationId,
        name = name,
        categories = emptyList(),
        coordinates = Coordinates(
            requireNotNull(lat),
            requireNotNull(lon)
        ),
        description = description,
        imageRes = R.drawable.drawing_box,
        xid = xid,
        remoteCategory = category,
        imageUrl = image
    )
}

fun DestinationEntity.toModel(): Destination {
    return Destination(
        id = id,
        name = name,
        region = region.orEmpty(),
        country = country,
        coordinates = coordinates,
        description = "",
        imageRes = R.drawable.drawing_box
    )
}

fun AttractionEntity.toModel(): Attraction {
    return Attraction(
        id = id,
        destinationId = destinationId,
        name = name,
        categories = emptyList(),
        coordinates = coordinates,
        description = description.orEmpty(),
        imageRes = R.drawable.drawing_box,
        xid = xid,
        remoteCategory = categories,
        imageUrl = imageUrl
    )
}