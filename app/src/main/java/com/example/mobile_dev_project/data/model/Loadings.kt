package com.example.mobile_dev_project.data.model

import com.example.mobile_dev_project.R

enum class Status(val textId: Int) {
    LOADING(R.string.loading),
    ERROR(R.string.error),
    DONE_OR_NOT_LOADING(R.string.done_or_not_loading),
}
enum class Task {
    TOGGLE_FAV,
    SETUP,
    ITINERARY_LOAD,
    FETCH_WEATHER,
    FETCH_FORECAST,
    SEARCH_DESTINATION,
    SEARCH_ATTRACTIONS,
    FETCH_ATTRACTION_DETAILS}
