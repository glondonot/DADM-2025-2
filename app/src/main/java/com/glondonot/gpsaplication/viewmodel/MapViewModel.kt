package com.glondonot.gpsaplication.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glondonot.gpsaplication.data.PlaceType
import com.glondonot.gpsaplication.data.PointOfInterest
import com.glondonot.gpsaplication.data.UserPreferences
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel principal de la aplicación
 */
class MapViewModel(application: Application) : AndroidViewModel(application) {
    
    private val userPreferences = UserPreferences(application)
    
    // Estado de la ubicación del usuario
    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation: StateFlow<LatLng?> = _userLocation.asStateFlow()
    
    // Lista de puntos de interés
    private val _pointsOfInterest = MutableStateFlow<List<PointOfInterest>>(emptyList())
    val pointsOfInterest: StateFlow<List<PointOfInterest>> = _pointsOfInterest.asStateFlow()
    
    // Radio de búsqueda en kilómetros
    private val _searchRadius = MutableStateFlow(userPreferences.getSearchRadius())
    val searchRadius: StateFlow<Float> = _searchRadius.asStateFlow()
    
    // Tipo de lugar seleccionado
    private val _selectedPlaceType = MutableStateFlow(
        PlaceType.valueOf(userPreferences.getPlaceType())
    )
    val selectedPlaceType: StateFlow<PlaceType> = _selectedPlaceType.asStateFlow()
    
    // Estado de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Mensajes de error
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // Permisos otorgados
    private val _hasLocationPermission = MutableStateFlow(false)
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()
    
    /**
     * Actualiza la ubicación del usuario
     */
    fun updateUserLocation(location: LatLng) {
        viewModelScope.launch {
            _userLocation.value = location
        }
    }
    
    /**
     * Actualiza el radio de búsqueda
     */
    fun updateSearchRadius(radius: Float) {
        viewModelScope.launch {
            _searchRadius.value = radius
            userPreferences.setSearchRadius(radius)
        }
    }
    
    /**
     * Actualiza el tipo de lugar seleccionado
     */
    fun updatePlaceType(type: PlaceType) {
        viewModelScope.launch {
            _selectedPlaceType.value = type
            userPreferences.setPlaceType(type.name)
        }
    }
    
    /**
     * Actualiza los puntos de interés
     */
    fun updatePointsOfInterest(points: List<PointOfInterest>) {
        viewModelScope.launch {
            _pointsOfInterest.value = points
        }
    }
    
    /**
     * Actualiza el estado de carga
     */
    fun setLoading(loading: Boolean) {
        _isLoading.value = loading
    }
    
    /**
     * Establece un mensaje de error
     */
    fun setError(message: String?) {
        _errorMessage.value = message
    }
    
    /**
     * Limpia el mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Actualiza el estado de permisos
     */
    fun setLocationPermission(granted: Boolean) {
        _hasLocationPermission.value = granted
    }
    
    /**
     * Calcula la distancia entre dos puntos en metros
     */
    fun calculateDistance(start: LatLng, end: LatLng): Float {
        val results = FloatArray(1)
        Location.distanceBetween(
            start.latitude, start.longitude,
            end.latitude, end.longitude,
            results
        )
        return results[0]
    }
    
    /**
     * Filtra puntos de interés por distancia
     */
    fun filterPointsByRadius(points: List<PointOfInterest>): List<PointOfInterest> {
        val currentLocation = _userLocation.value ?: return emptyList()
        val radiusMeters = _searchRadius.value * 1000 // Convertir km a metros
        
        return points.filter { point ->
            val distance = calculateDistance(currentLocation, point.location)
            distance <= radiusMeters
        }.map { point ->
            point.copy(distance = calculateDistance(currentLocation, point.location))
        }.sortedBy { it.distance }
    }
}
