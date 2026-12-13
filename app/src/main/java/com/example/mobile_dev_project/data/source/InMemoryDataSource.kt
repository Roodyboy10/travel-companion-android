package com.example.mobile_dev_project.data.source

import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.AttractionCategories
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Destination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryDataSource {
    private val destination = listOf(
        Destination("1", "Milan", "Lombardy", "Italy", Coordinates(45.46427,9.18951),
            "The largest city of northern Italy. Filled with historic architecture along modern infrastructure.",
            R.drawable.duomo_milano),
        Destination("2", "Venice", "Veneto", "Italy", Coordinates( 45.43713, 12.33265),
            "Historic Italian city built on a lagoon. Very popular among romantics",
            R.drawable.maggiore),
        Destination("3", "Marrakesh", "Marrakesh-Safi", "Morocco", Coordinates(31.63623, -8.01041),
            "Moroccan city famous for its culture, food and distinct red ochre buildings",
            R.drawable.jamaa_el_fnaa),
    )
    private val _favoriteAttractionIds = MutableStateFlow(setOf("1", "2"))
    // read-only view that will be exposed to the repo
    val favoriteAttractionIds = _favoriteAttractionIds.asStateFlow()
    private val attractions = listOf(
        Attraction("1","1",
            "Duomo di Milano", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.464211, 9.191383),
            "The most famous cathedral in the entire city",
            R.drawable.duomo_milano),
        Attraction("2","1",
            "Galleria Vittorio Emanuele II", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.46556, 9.19000),"It is said to be one of the first shopping malls ever built",
            R.drawable.gallery),
        Attraction("3","1",
            "Sforzesco Castle", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.4700, 9.1786), "Historic Medieval Castle",
            R.drawable.castle),
        Attraction("4","1",
            "Arco della Pace", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.47587, 9.17245), "Famous arch in the Milan",R.drawable.arco),
        Attraction("5","2",
            "Bridge of Sighs", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.43406,12.34086),"Famous bridge in Venice", R.drawable.venice_bridge_of_sighs),
        Attraction("6","2",
            "Piazza San Marco", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.434185, 12.337817), "Venice's main square"
            ,R.drawable.sanmarco),
        Attraction("7","2",
            "San Giorgio Maggiore", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.4278029, 12.3442091), "Cathedral on the outskirts of the city", R.drawable.maggiore),
        Attraction("8","2",
            "Doge's Palace", listOf(AttractionCategories.HISTORIC),
            Coordinates(45.433899, 12.340000), "Famous palace in Venice",R.drawable.doge),
        Attraction("9","3",
            "Koutoubia Mosque", listOf(AttractionCategories.HISTORIC),
            Coordinates(31.624124, -7.993541), "Large mosque in the heart of the city",
            R.drawable.koutoubia),
        Attraction("10","3",
            "Jamaa El Fna", listOf(AttractionCategories.FOOD),
            Coordinates(31.62582, -7.98924), "Marrakesh's main square",R.drawable.jamaa_el_fnaa),
        Attraction("11","3",
            "Bahia Palace", listOf(AttractionCategories.HISTORIC),
            Coordinates(31.6215917, -7.9822306), "Massive palace hidden in the old city",
            R.drawable.bahia_palace),
        Attraction("12","3",
            "Saddian Tombs", listOf(AttractionCategories.HISTORIC),
            Coordinates(31.6215917, -7.9822306), "Tombs of famous Moroccan figures",R.drawable.saadian_tombs),
    )
    fun getDestinations(): List<Destination> = destination
    fun getAttractions(): List<Attraction> = attractions
    fun getFavoriteAttractionIds(): Set<String> = _favoriteAttractionIds.value
    fun getAttractions(destinationId: String): List<Attraction> = attractions.filter { it.destinationId == destinationId }
    fun getAttraction(attractionId: String): Attraction? = attractions.find { it.id == attractionId }

    fun setFavorite(id : String, favorite: Boolean) {
        val currentIds = _favoriteAttractionIds.value

        if (favorite) {
            // if the attraction exists, build a new set with this id.
            _favoriteAttractionIds.value = currentIds.plus(id)
        }
         else {
            // build a new set without this id.
            _favoriteAttractionIds.value = currentIds.filter { it != id}.toSet()
        }
    }
}
