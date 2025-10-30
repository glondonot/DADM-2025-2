package com.glondonot.gpsaplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.glondonot.gpsaplication.data.PlaceType
import com.glondonot.gpsaplication.data.PointOfInterest
import kotlin.math.roundToInt

/**
 * Tarjeta que muestra información de un punto de interés
 */
@Composable
fun PlaceCard(
    place: PointOfInterest,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono del tipo de lugar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(getPlaceTypeColor(place.type).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getPlaceTypeIcon(place.type),
                    contentDescription = null,
                    tint = getPlaceTypeColor(place.type),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Información del lugar
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = place.type.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (place.address.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Distancia
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatDistance(place.distance),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            // Rating si está disponible
            if (place.rating > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = String.format("%.1f", place.rating),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

/**
 * Lista de lugares
 */
@Composable
fun PlacesList(
    places: List<PointOfInterest>,
    onPlaceClick: (PointOfInterest) -> Unit,
    modifier: Modifier = Modifier
) {
    if (places.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No se encontraron lugares cercanos",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Intenta aumentar el radio de búsqueda",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(modifier = modifier) {
            item {
                Text(
                    text = "${places.size} lugares encontrados",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            items(places, key = { it.id }) { place ->
                PlaceCard(
                    place = place,
                    onClick = { onPlaceClick(place) }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Obtiene el icono según el tipo de lugar
 */
@Composable
private fun getPlaceTypeIcon(type: PlaceType): ImageVector {
    return when (type) {
        PlaceType.HOSPITAL -> Icons.Default.LocalHospital
        PlaceType.TOURIST_ATTRACTION -> Icons.Default.Explore
        PlaceType.RESTAURANT -> Icons.Default.Restaurant
        PlaceType.PARK -> Icons.Default.Grass
        PlaceType.MUSEUM -> Icons.Default.AccountBalance
        PlaceType.SHOPPING_MALL -> Icons.Default.ShoppingCart
        PlaceType.GAS_STATION -> Icons.Default.LocalGasStation
        PlaceType.PHARMACY -> Icons.Default.LocalPharmacy
        PlaceType.ALL -> Icons.Default.Place
    }
}

/**
 * Obtiene el color según el tipo de lugar
 */
@Composable
private fun getPlaceTypeColor(type: PlaceType): Color {
    return when (type) {
        PlaceType.HOSPITAL -> Color(0xFFE53935)
        PlaceType.TOURIST_ATTRACTION -> Color(0xFF1E88E5)
        PlaceType.RESTAURANT -> Color(0xFFFB8C00)
        PlaceType.PARK -> Color(0xFF43A047)
        PlaceType.MUSEUM -> Color(0xFF8E24AA)
        PlaceType.SHOPPING_MALL -> Color(0xFFD81B60)
        PlaceType.GAS_STATION -> Color(0xFF3949AB)
        PlaceType.PHARMACY -> Color(0xFF00897B)
        PlaceType.ALL -> Color(0xFF546E7A)
    }
}

/**
 * Formatea la distancia en metros a km o m
 */
private fun formatDistance(distanceMeters: Float): String {
    return if (distanceMeters >= 1000) {
        String.format("%.1f km", distanceMeters / 1000)
    } else {
        "${distanceMeters.roundToInt()} m"
    }
}
