package com.example.mobile_dev_project.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PlacesApi {

    @GET("en/places/geoname") suspend fun resolveName(
        @Query("name") name: String,
        @Query("apikey") key: String,
        @Query("country") country: String? = null)
            : PlaceDto

    @GET("en/places/radius") suspend fun getAttractionsAround(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("apikey") key: String,
        @Query("radius") radius: Int = 5000,
        @Query("limit") limit: Int = 20,
        @Query("format") format: String = "json")
            :  List<AttractionDto>

    @GET("en/places/xid/{xid}") suspend fun getAttractionByXID(
        @Path("xid") xid: String,
        @Query("apikey") key: String)
            : AttractionDto
}