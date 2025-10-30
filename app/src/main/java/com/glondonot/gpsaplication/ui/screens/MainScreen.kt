package com.glondonot.gpsaplication.ui.screens

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.glondonot.gpsaplication.data.PointOfInterest
import com.glondonot.gpsaplication.services.LocationService
import com.glondonot.gpsaplication.services.PlacesService
import com.glondonot.gpsaplication.ui.components.MapView
import com.glondonot.gpsaplication.ui.components.PlacesList
import com.glondonot.gpsaplication.utils.AppUtils
import com.glondonot.gpsaplication.viewmodel.MapViewModel
import com.google.accompanist.permissions.*
import kotlinx.coroutines.launch

/**
 * Pantalla principal de la aplicación
 */
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MapViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Estados del ViewModel
    val userLocation by viewModel.userLocation.collectAsState()
    val pointsOfInterest by viewModel.pointsOfInterest.collectAsState()
    val searchRadius by viewModel.searchRadius.collectAsState()
    val selectedPlaceType by viewModel.selectedPlaceType.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    // Servicios
    val locationService = remember { LocationService(context) }
    val apiKey = remember { AppUtils.getGoogleMapsApiKey(context) }
    val placesService = remember { PlacesService(context, apiKey) }
    
    // Estado de la UI
    var showSettings by remember { mutableStateOf(false) }
    var showPlacesList by remember { mutableStateOf(false) }
    var selectedPlace by remember { mutableStateOf<PointOfInterest?>(null) }
    
    // Permisos de ubicación
    val locationPermissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    
    // Función para buscar lugares cercanos
    fun searchNearbyPlaces() {
        val location = userLocation ?: return
        
        // Validar API Key
        if (apiKey.isEmpty() || apiKey == "YOUR_GOOGLE_MAPS_API_KEY_HERE") {
            viewModel.setError("API Key no configurada. Configura tu Google Maps API Key en AndroidManifest.xml")
            return
        }
        
        scope.launch {
            try {
                viewModel.setLoading(true)
                viewModel.clearError()
                
                val places = placesService.searchNearbyPlaces(
                    location = location,
                    radiusMeters = searchRadius * 1000,
                    placeType = selectedPlaceType
                )
                
                val filteredPlaces = viewModel.filterPointsByRadius(places)
                viewModel.updatePointsOfInterest(filteredPlaces)
                
                if (filteredPlaces.isEmpty()) {
                    viewModel.setError("No se encontraron lugares cercanos. Intenta aumentar el radio de búsqueda.")
                }
                
            } catch (e: Exception) {
                viewModel.setError("Error al buscar lugares: ${e.message}")
            } finally {
                viewModel.setLoading(false)
            }
        }
    }
    
    // Obtener ubicación cuando se otorgan los permisos
    LaunchedEffect(locationPermissionsState.allPermissionsGranted) {
        if (locationPermissionsState.allPermissionsGranted) {
            viewModel.setLocationPermission(true)
            
            // Verificar si el GPS está habilitado
            if (!locationService.isLocationEnabled()) {
                viewModel.setError("Por favor, activa el GPS en tu dispositivo")
                return@LaunchedEffect
            }
            
            try {
                // Obtener ubicación actual
                val location = locationService.getCurrentLocation()
                if (location != null) {
                    viewModel.updateUserLocation(location)
                    searchNearbyPlaces()
                } else {
                    viewModel.setError("No se pudo obtener la ubicación")
                }
            } catch (e: Exception) {
                viewModel.setError("Error al obtener ubicación: ${e.message}")
            }
        }
    }
    
    // Buscar lugares solo cuando cambia la ubicación inicial
    LaunchedEffect(userLocation) {
        if (userLocation != null && pointsOfInterest.isEmpty()) {
            searchNearbyPlaces()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Lugares Cercanos")
                        if (userLocation != null) {
                            val radiusText = if (searchRadius < 1f) {
                                "${(searchRadius * 1000).toInt()} m"
                            } else {
                                String.format("%.1f km", searchRadius)
                            }
                            Text(
                                text = "${pointsOfInterest.size} lugares • $radiusText",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                actions = {
                    // Botón de refrescar
                    IconButton(onClick = { searchNearbyPlaces() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                    
                    // Botón de configuración
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Configuración")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Botón para centrar en ubicación del usuario
                if (userLocation != null) {
                    FloatingActionButton(
                        onClick = { 
                            scope.launch {
                                val location = locationService.getCurrentLocation()
                                location?.let { viewModel.updateUserLocation(it) }
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "Mi ubicación")
                    }
                }
                
                // Botón para alternar entre mapa y lista
                FloatingActionButton(
                    onClick = { showPlacesList = !showPlacesList },
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = if (showPlacesList) Icons.Default.Map else Icons.Default.List,
                        contentDescription = if (showPlacesList) "Ver Mapa" else "Ver Lista"
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Solicitar permisos si no están otorgados
            if (!locationPermissionsState.allPermissionsGranted) {
                PermissionRequestScreen(
                    permissionsState = locationPermissionsState
                )
            } else {
                // Mostrar mapa o lista
                if (showPlacesList) {
                    PlacesList(
                        places = pointsOfInterest,
                        onPlaceClick = { place ->
                            selectedPlace = place
                            showPlacesList = false
                        }
                    )
                } else {
                    MapView(
                        userLocation = userLocation,
                        pointsOfInterest = pointsOfInterest,
                        searchRadius = searchRadius,
                        onMarkerClick = { place ->
                            selectedPlace = place
                        }
                    )
                }
            }
            
            // Indicador de carga
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            // Mensaje de error
            errorMessage?.let { message ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearError() }) {
                            Text("OK")
                        }
                    }
                ) {
                    Text(message)
                }
            }
        }
        
        // Pantalla de configuración como diálogo de pantalla completa
        if (showSettings) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showSettings = false },
                properties = androidx.compose.ui.window.DialogProperties(
                    usePlatformDefaultWidth = false
                )
            ) {
                SettingsScreen(
                    viewModel = viewModel,
                    onDismiss = { showSettings = false }
                )
            }
        }
        
        // Detalle del lugar seleccionado
        selectedPlace?.let { place ->
            PlaceDetailDialog(
                place = place,
                onDismiss = { selectedPlace = null }
            )
        }
    }
}

/**
 * Pantalla para solicitar permisos de ubicación
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionRequestScreen(
    permissionsState: MultiplePermissionsState
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Permisos de ubicación",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Esta aplicación necesita acceder a tu ubicación para mostrarte lugares cercanos en el mapa.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { permissionsState.launchMultiplePermissionRequest() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Otorgar permisos")
            }
        }
    }
}

/**
 * Diálogo con detalles del lugar seleccionado
 */
@Composable
fun PlaceDetailDialog(
    place: PointOfInterest,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.Place, contentDescription = null)
        },
        title = {
            Text(text = place.name)
        },
        text = {
            Column {
                Text("Tipo: ${place.type.displayName}")
                if (place.address.isNotEmpty()) {
                    Text("Dirección: ${place.address}")
                }
                Text("Distancia: ${String.format("%.2f", place.distance / 1000)} km")
                if (place.rating > 0) {
                    Text("Calificación: ${String.format("%.1f", place.rating)} ⭐")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
