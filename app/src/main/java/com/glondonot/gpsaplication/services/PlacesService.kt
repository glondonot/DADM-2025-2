package com.glondonot.gpsaplication.services

import android.content.Context
import android.util.Log
import com.glondonot.gpsaplication.data.PlaceType
import com.glondonot.gpsaplication.data.PointOfInterest
import com.glondonot.gpsaplication.services.api.PlacesApi
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Servicio para buscar lugares cercanos usando Google Places API
 */
class PlacesService(private val context: Context, private val apiKey: String) {
    
    companion object {
        private const val TAG = "PlacesService"
        private const val BASE_URL = "https://maps.googleapis.com/maps/api/place/"
    }
    
    private val api: PlacesApi by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PlacesApi::class.java)
    }
    
    /**
     * Busca lugares cercanos según tipo y radio usando Google Places API
     */
    suspend fun searchNearbyPlaces(
        location: LatLng,
        radiusMeters: Float,
        placeType: PlaceType
    ): List<PointOfInterest> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Buscando lugares cerca de: ${location.latitude}, ${location.longitude}")
            Log.d(TAG, "Radio: $radiusMeters metros, Tipo: ${placeType.name}")
            
            val locationParam = "${location.latitude},${location.longitude}"
            val type = if (placeType == PlaceType.ALL) null else placeType.searchQuery
            
            val response = api.searchNearby(
                location = locationParam,
                radius = radiusMeters.toInt(),
                type = type,
                apiKey = apiKey
            )
            
            when (response.status) {
                "OK" -> {
                    Log.d(TAG, "Encontrados ${response.results.size} lugares")
                    response.results.map { result ->
                        PointOfInterest(
                            id = result.placeId,
                            name = result.name,
                            type = mapTypeFromString(result.types.firstOrNull() ?: ""),
                            location = LatLng(
                                result.geometry.location.lat,
                                result.geometry.location.lng
                            ),
                            address = result.vicinity ?: "",
                            rating = result.rating ?: 0f,
                            distance = 0f // Se calculará en el ViewModel
                        )
                    }
                }
                "ZERO_RESULTS" -> {
                    Log.d(TAG, "No se encontraron lugares en el área")
                    emptyList()
                }
                "INVALID_REQUEST" -> {
                    Log.e(TAG, "Petición inválida: ${response.errorMessage}")
                    emptyList()
                }
                "REQUEST_DENIED" -> {
                    Log.e(TAG, "Petición denegada - Verifica tu API Key: ${response.errorMessage}")
                    emptyList()
                }
                else -> {
                    Log.e(TAG, "Error desconocido: ${response.status} - ${response.errorMessage}")
                    emptyList()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al buscar lugares: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * Mapea el tipo de lugar de Google a nuestro PlaceType
     */
    private fun mapTypeFromString(typeString: String): PlaceType {
        return when (typeString) {
            "hospital" -> PlaceType.HOSPITAL
            "tourist_attraction" -> PlaceType.TOURIST_ATTRACTION
            "restaurant", "food", "cafe" -> PlaceType.RESTAURANT
            "park" -> PlaceType.PARK
            "museum" -> PlaceType.MUSEUM
            "shopping_mall", "store" -> PlaceType.SHOPPING_MALL
            "gas_station" -> PlaceType.GAS_STATION
            "pharmacy", "drugstore" -> PlaceType.PHARMACY
            else -> PlaceType.ALL
        }
    }
}
