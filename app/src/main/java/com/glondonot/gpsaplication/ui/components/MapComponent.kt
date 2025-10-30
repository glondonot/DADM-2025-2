package com.glondonot.gpsaplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.glondonot.gpsaplication.data.PointOfInterest
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

/**
 * Componente de mapa con Google Maps
 */
@Composable
fun MapView(
    userLocation: LatLng?,
    pointsOfInterest: List<PointOfInterest>,
    searchRadius: Float,
    onMapClick: (LatLng) -> Unit = {},
    onMarkerClick: (PointOfInterest) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cameraPositionState = rememberCameraPositionState {
        userLocation?.let {
            position = CameraPosition.fromLatLngZoom(it, 13f)
        }
    }
    
    // Actualizar posición de la cámara cuando cambia la ubicación del usuario
    LaunchedEffect(userLocation) {
        userLocation?.let {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(it, 13f)
        }
    }
    
    if (userLocation == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Obteniendo ubicación...",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    } else {
        val userMarkerState = remember(userLocation) {
            MarkerState(position = userLocation)
        }
        
        GoogleMap(
            modifier = modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = false,
                mapType = MapType.NORMAL
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                myLocationButtonEnabled = false,
                compassEnabled = true,
                mapToolbarEnabled = true
            ),
            onMapClick = onMapClick
        ) {
            // Marcador de ubicación del usuario
            Marker(
                state = userMarkerState,
                title = "Mi ubicación",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
            )
            
            // Círculo del radio de búsqueda
            Circle(
                center = userLocation,
                radius = (searchRadius * 1000).toDouble(), // Convertir km a metros
                fillColor = Color.Blue.copy(alpha = 0.1f),
                strokeColor = Color.Blue,
                strokeWidth = 2f
            )
            
            // Marcadores de puntos de interés
            pointsOfInterest.forEach { place ->
                val placeMarkerState = remember(place.id) {
                    MarkerState(position = place.location)
                }
                
                Marker(
                    state = placeMarkerState,
                    title = place.name,
                    snippet = place.type.displayName,
                    icon = BitmapDescriptorFactory.defaultMarker(
                        getMarkerColor(place.type.name)
                    ),
                    onClick = {
                        onMarkerClick(place)
                        true
                    }
                )
            }
        }
    }
}

/**
 * Obtiene el color del marcador según el tipo de lugar
 */
private fun getMarkerColor(typeName: String): Float {
    return when (typeName) {
        "HOSPITAL" -> BitmapDescriptorFactory.HUE_RED
        "TOURIST_ATTRACTION" -> BitmapDescriptorFactory.HUE_BLUE
        "RESTAURANT" -> BitmapDescriptorFactory.HUE_ORANGE
        "PARK" -> BitmapDescriptorFactory.HUE_GREEN
        "MUSEUM" -> BitmapDescriptorFactory.HUE_VIOLET
        "SHOPPING_MALL" -> BitmapDescriptorFactory.HUE_MAGENTA
        "GAS_STATION" -> BitmapDescriptorFactory.HUE_CYAN
        "PHARMACY" -> BitmapDescriptorFactory.HUE_ROSE
        else -> BitmapDescriptorFactory.HUE_YELLOW
    }
}
