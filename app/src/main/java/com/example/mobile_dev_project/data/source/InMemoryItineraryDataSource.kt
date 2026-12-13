package com.example.mobile_dev_project.data.source

import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.model.Itinerary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryItineraryDataSource {
    // Used to generate unique ids
    private var nextId = 1
    private val itineraries = MutableStateFlow(
        listOf(Itinerary(id = "0", name = "Europe Trip", attractionIds = mutableListOf("1", "2", "3")))
    )

    // Returns a read-only copy
    fun observeItineraries(): StateFlow<List<Itinerary>> = itineraries.asStateFlow()
    fun createItinerary(name:String):String {
        val newItinerary = Itinerary(nextId.toString(), name)
        val newList = itineraries.value + newItinerary
        itineraries.value = newList
        nextId++
        return newItinerary.id
    }
    fun renameItinerary(itineraryId: String, name: String) {
        val index = itineraries.value.indexOfFirst {
            it.id == itineraryId
        }
        if (index == -1) {
            throw IllegalArgumentException("Itinerary ID does not exist")
        }
        //Create a new list and change the specified itinerary name
        itineraries.value = itineraries.value.map { itinerary ->
            if (itinerary.id == itineraryId) {
                itinerary.copy(name = name)
            } else {
                itinerary
            }
        }
    }
    fun delete(itineraryId: String) {
        val foundItinerary = itineraries.value.find { it.id == itineraryId }
        if(foundItinerary == null){
            throw IllegalArgumentException("Itinerary ID does not exist")
        }
        val newList = itineraries.value - foundItinerary
        itineraries.value = newList
    }
    fun addAttraction(itineraryId: String, attractionId: String) {
        val foundItinerary = itineraries.value.find { it.id == itineraryId }
        if(foundItinerary == null){
            throw IllegalArgumentException("Itinerary ID does not exist")
        }
        if(foundItinerary.attractionIds.find {it == attractionId} == null){
            itineraries.value = itineraries.value.map { itinerary ->
                if (itinerary.id == itineraryId) {
                    itinerary.copy(attractionIds = itinerary.attractionIds + attractionId)
                } else {
                    itinerary
                }
            }
        }
    }
    fun removeAttraction(itineraryId: String, attractionId: String) {
        val foundItinerary = itineraries.value.find { it.id == itineraryId }
        if(foundItinerary == null){
            throw IllegalArgumentException("Itinerary ID does not exist")
        }
        if(foundItinerary.attractionIds.find {it == attractionId} != null){
            itineraries.value = itineraries.value.map { itinerary ->
                if (itinerary.id == itineraryId) {
                    itinerary.copy(attractionIds = itinerary.attractionIds - attractionId)
                } else {
                    itinerary
                }
            }
        }
    }
}