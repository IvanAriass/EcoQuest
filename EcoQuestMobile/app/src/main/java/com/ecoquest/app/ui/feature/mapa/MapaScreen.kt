package com.ecoquest.app.ui.feature.mapa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ecoquest.app.ui.components.mapa.MapaLibreView
import com.ecoquest.app.ui.components.mapa.MarcadorMapa
import kotlinx.coroutines.launch
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

@Composable
fun MapaScreen(
    uiState: MapaUiState,
    onEvent: (MapaEvent) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var mapa by remember { mutableStateOf<MapLibreMap?>(null) }

    val marcadores = remember(uiState.ubicaciones) {
        uiState.ubicaciones.mapNotNull { ubicacion ->
            val latitud = ubicacion.latitud ?: return@mapNotNull null
            val longitud = ubicacion.longitud ?: return@mapNotNull null
            MarcadorMapa(
                latitud = latitud,
                longitud = longitud,
                titulo = ubicacion.titulo,
                subtitulo = ubicacion.subtitulo
            )
        }
    }

    val seleccionMapa = remember(uiState.seleccion) {
        uiState.seleccion?.let { LatLng(it.latitud, it.longitud) }
    }

    fun centrarEnMiUbicacion() {
        val mapaActual = mapa
        val ubicacion = obtenerUltimaUbicacion(context)
        if (mapaActual == null || ubicacion == null) {
            scope.launch { snackbarHostState.showSnackbar("No se ha podido obtener tu ubicación") }
            return
        }
        mapaActual.animateCamera(
            CameraUpdateFactory.newLatLngZoom(ubicacion, ZOOM_UBICACION_ENFOCADA),
            600
        )
    }

    val permisoUbicacionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        if (permisos.values.any { it }) {
            centrarEnMiUbicacion()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        // HomeScreen ya aplica los insets del sistema: si este Scaffold los
        // volviera a aplicar, el mapa quedaría desplazado hacia abajo.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            MapaLibreView(
                modifier = Modifier.fillMaxSize(),
                centroInicial = LatLng(uiState.centro.latitud, uiState.centro.longitud),
                zoomInicial = uiState.zoom,
                marcadores = marcadores,
                seleccion = seleccionMapa,
                onMapaClick = { latLng ->
                    onEvent(MapaEvent.OnMapaClick(latLng.latitude, latLng.longitude))
                },
                onMapaListo = { mapa = it }
            )

            if (!uiState.isLoading && uiState.ubicacionesEnMapa.isEmpty()) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Todavía no hay eventos en el mapa",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cuando se cree un evento con ubicación aparecerá aquí.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            uiState.seleccion?.let { seleccion ->
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Ubicación seleccionada",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Lat: ${"%.6f".format(seleccion.latitud)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Lng: ${"%.6f".format(seleccion.longitud)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onEvent(MapaEvent.OnLimpiarSeleccion) }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Quitar selección"
                            )
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = {
                    if (tienePermisoUbicacion(context)) {
                        centrarEnMiUbicacion()
                    } else {
                        permisoUbicacionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Centrar en mi ubicación"
                )
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(42.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun tienePermisoUbicacion(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

private fun obtenerUltimaUbicacion(context: Context): LatLng? {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val proveedores = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )
    for (proveedor in proveedores) {
        val posicion = runCatching { locationManager.getLastKnownLocation(proveedor) }.getOrNull()
        if (posicion != null) {
            return LatLng(posicion.latitude, posicion.longitude)
        }
    }
    return null
}
