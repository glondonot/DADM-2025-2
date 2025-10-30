package com.glondonot.gpsaplication.services.api

import com.google.gson.annotations.SerializedName

/**
 * Modelos de datos para Google Places API
 */

data class PlacesResponse(
    @SerializedName("results")
    val results: List<PlaceResult>,
    @SerializedName("status")
    val status: String,
    @SerializedName("error_message")
    val errorMessage: String?
)

data class PlaceResult(
    @SerializedName("place_id")
    val placeId: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("geometry")
    val geometry: Geometry,
    @SerializedName("vicinity")
    val vicinity: String?,
    @SerializedName("rating")
    val rating: Float?,
    @SerializedName("types")
    val types: List<String>,
    @SerializedName("business_status")
    val businessStatus: String?
)

data class Geometry(
    @SerializedName("location")
    val location: Location
)

data class Location(
    @SerializedName("lat")
    val lat: Double,
    @SerializedName("lng")
    val lng: Double
)
