package com.glondonot.gpsaplication.data

import com.google.android.gms.maps.model.LatLng

/**
 * Representa un punto de interés en el mapa
 */
data class PointOfInterest(
    val id: String,
    val name: String,
    val type: PlaceType,
    val location: LatLng,
    val address: String = "",
    val rating: Float = 0f,
    val distance: Float = 0f // Distancia en metros desde el usuario
)

/**
 * Tipos de lugares de interés
 */
enum class PlaceType(val displayName: String, val searchQuery: String) {
    HOSPITAL("Hospital", "hospital"),
    TOURIST_ATTRACTION("Atracción Turística", "tourist_attraction"),
    RESTAURANT("Restaurante", "restaurant"),
    PARK("Parque", "park"),
    MUSEUM("Museo", "museum"),
    SHOPPING_MALL("Centro Comercial", "shopping_mall"),
    GAS_STATION("Gasolinera", "gas_station"),
    PHARMACY("Farmacia", "pharmacy"),
    ALL("Todos", "")
}
