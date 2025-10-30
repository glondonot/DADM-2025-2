package com.glondonot.gpsaplication.services.api

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interfaz de Retrofit para Google Places API
 */
interface PlacesApi {
    
    /**
     * Búsqueda de lugares cercanos usando Nearby Search
     * https://developers.google.com/maps/documentation/places/web-service/search-nearby
     */
    @GET("nearbysearch/json")
    suspend fun searchNearby(
        @Query("location") location: String,
        @Query("radius") radius: Int,
        @Query("type") type: String?,
        @Query("key") apiKey: String,
        @Query("language") language: String = "es"
    ): PlacesResponse
}
