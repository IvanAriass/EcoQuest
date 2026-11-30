package com.ecoquest.app.ui.components.mapa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.maplibre.android.geometry.LatLng

private const val LATITUD_POR_DEFECTO = 40.4168
private const val LONGITUD_POR_DEFECTO = -3.7038
private const val ZOOM_PICKER = 5.0
private const val ZOOM_PICKER_SELECCION = 15.0

/**
 * Selector de ubicación a pantalla completa.
 *
 * Se usa desde los formularios que necesitan coordenadas (por ejemplo al crear
 * un evento) para que el usuario elija el punto tocando el mapa.
 */
@Composable
fun UbicacionPickerDialog(
    latitudInicial: Double? = null,
    longitudInicial: Double? = null,
    onDismiss: () -> Unit,
    onConfirm: (latitud: Double, longitud: Double) -> Unit
) {
    var seleccion by remember {
        mutableStateOf(
            if (latitudInicial != null && longitudInicial != null) {
                LatLng(latitudInicial, longitudInicial)
            } else {
                null
            }
        )
    }

    val centro = seleccion ?: LatLng(LATITUD_POR_DEFECTO, LONGITUD_POR_DEFECTO)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                MapaLibreView(
                    modifier = Modifier.fillMaxSize(),
                    centroInicial = centro,
                    zoomInicial = if (seleccion != null) ZOOM_PICKER_SELECCION else ZOOM_PICKER,
                    seleccion = seleccion,
                    onMapaClick = { latLng -> seleccion = latLng }
                )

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
                            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Elige la ubicación",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toca el mapa para colocar el punto del evento",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar"
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Coordenadas",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = seleccion?.let {
                                "Lat: ${"%.6f".format(it.latitude)}  ·  Lng: ${"%.6f".format(it.longitude)}"
                            } ?: "Ningún punto seleccionado",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text("Cancelar")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    seleccion?.let { onConfirm(it.latitude, it.longitude) }
                                },
                                enabled = seleccion != null,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Usar esta ubicación")
                            }
                        }
                    }
                }
            }
        }
    }
}
