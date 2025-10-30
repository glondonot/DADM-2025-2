package com.glondonot.gpsaplication.utils

import android.content.Context
import android.content.pm.PackageManager

/**
 * Utilidades para la aplicación
 */
object AppUtils {
    
    /**
     * Obtiene la API Key de Google Maps desde el AndroidManifest
     */
    fun getGoogleMapsApiKey(context: Context): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(
                context.packageName,
                PackageManager.GET_META_DATA
            )
            appInfo.metaData?.getString("com.google.android.geo.API_KEY") ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}
