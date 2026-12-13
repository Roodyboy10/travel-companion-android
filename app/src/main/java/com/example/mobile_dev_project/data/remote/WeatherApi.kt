package com.example.mobile_dev_project.data.remote


import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("weather") suspend fun current(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") key: String,
        @Query("units") units: String = "metric")
            : CurrentDto

        @GET("forecast") suspend fun forecast(
            @Query("lat") lat: Double,
            @Query("lon") lon: Double,
            @Query("appid") key: String,
            @Query("units") units: String = "metric")
                : ForecastDto
}
