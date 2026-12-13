package com.example.mobile_dev_project.data.remote

import android.R
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.AttractionPreview
import kotlinx.serialization.Serializable

@Serializable
data class AttractionDto(
    val xid: String, val name: String? = null,
    val point: PointDto? = null,
    val preview: PreviewDto? = null,
    val wikipedia_extracts: ExtractDto? = null,
    val kinds: String? = null)
@Serializable data class PreviewDto(
    val source: String? = null)

@Serializable data class PointDto(
    val lat: Double? = null, val lon: Double? = null)
@Serializable data class ExtractDto(
    val text: String? = null)
fun AttractionDto.toPreview(): AttractionPreview {
    require(xid.isNotBlank())
    return AttractionPreview(xid,
        name?.takeIf { it.isNotBlank() } ?: "Unnamed attraction",
        wikipedia_extracts?.text?.takeIf { it.isNotBlank() }
            ?: "No description available",
        formatUrlImageSize(preview?.source),
        kinds?.split(',')?.firstOrNull { it.isNotBlank() }
            ?.trim()?.replace('_', ' ')
            ?: "Category unavailable",
        point?.lat?.takeIf {
            it.isFinite() && it in -90.0..90.0 },
        point?.lon?.takeIf {
            it.isFinite() && it in -180.0..180.0 })
}

// The api serves the image previews in formats unsupported by Wikimedia commons
// This method coerces all sizes to be 330px to make it consistent and make sure it is supported
private fun formatUrlImageSize(url: String?): String?{
    if(url != null && url.startsWith("https://")){
        return url.replace("\\d+px-".toRegex(), "330px-" )
    }
    return null
}