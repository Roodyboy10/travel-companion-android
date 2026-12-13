package com.example.mobile_dev_project.data.model

data class Forecast(
    val timeStampedWeathers : List<TimeStampedWeather>,
    val timeZone: Int
)

data class TimeStampedWeather(
    val time: Long,
    val weather: Weather,
)