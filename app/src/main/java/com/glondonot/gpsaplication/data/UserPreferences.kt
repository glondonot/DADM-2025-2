package com.glondonot.gpsaplication.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Maneja las preferencias del usuario usando SharedPreferences
 */
class UserPreferences(context: Context) {
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "gps_app_preferences"
        private const val KEY_SEARCH_RADIUS = "search_radius"
        private const val KEY_PLACE_TYPE = "place_type"
        private const val DEFAULT_RADIUS = 1.0f // 1 km por defecto
    }
    
    /**
     * Obtiene el radio de búsqueda en kilómetros
     */
    fun getSearchRadius(): Float {
        return sharedPreferences.getFloat(KEY_SEARCH_RADIUS, DEFAULT_RADIUS)
    }
    
    /**
     * Guarda el radio de búsqueda en kilómetros
     */
    fun setSearchRadius(radius: Float) {
        sharedPreferences.edit().putFloat(KEY_SEARCH_RADIUS, radius).apply()
    }
    
    /**
     * Obtiene el tipo de lugar seleccionado
     */
    fun getPlaceType(): String {
        return sharedPreferences.getString(KEY_PLACE_TYPE, PlaceType.ALL.name) 
            ?: PlaceType.ALL.name
    }
    
    /**
     * Guarda el tipo de lugar seleccionado
     */
    fun setPlaceType(type: String) {
        sharedPreferences.edit().putString(KEY_PLACE_TYPE, type).apply()
    }
}
