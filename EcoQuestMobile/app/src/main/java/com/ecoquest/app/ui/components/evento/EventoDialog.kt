package com.ecoquest.app.ui.components.evento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ecoquest.app.domain.model.Evento
import com.ecoquest.app.ui.components.mapa.UbicacionPickerDialog

sealed interface EventoDialogConfig {
    data object Crear : EventoDialogConfig
    data class Editar(val evento: Evento) : EventoDialogConfig
}

@Composable
fun EventoDialog(
    config: EventoDialogConfig,
    onDismiss: () -> Unit,
    onConfirm: (
        nombre: String,
        descripcion: String,
        fechaHora: String,
        ubicacion: String,
        imagen: String,
        latitud: Double?,
        longitud: Double?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val titulo: String
    val nombreInicial: String
    val descripcionInicial: String
    val fechaHoraInicial: String
    val ubicacionInicial: String
    val imagenInicial: String
    val latitudInicial: Double?
    val longitudInicial: Double?
    when (config) {
        is EventoDialogConfig.Crear -> {
            titulo = "Nuevo evento"
            nombreInicial = ""
            descripcionInicial = ""
            fechaHoraInicial = ""
            ubicacionInicial = ""
            imagenInicial = ""
            latitudInicial = null
            longitudInicial = null
        }
        is EventoDialogConfig.Editar -> {
            titulo = "Editar evento"
            nombreInicial = config.evento.nombre
            descripcionInicial = config.evento.descripcion
            fechaHoraInicial = config.evento.fechaHora
            ubicacionInicial = config.evento.ubicacion
            imagenInicial = config.evento.imagen
            latitudInicial = config.evento.latitud
            longitudInicial = config.evento.longitud
        }
    }

    var nombre by remember { mutableStateOf(nombreInicial) }
    var descripcion by remember { mutableStateOf(descripcionInicial) }
    var fechaHora by remember { mutableStateOf(fechaHoraInicial) }
    var ubicacion by remember { mutableStateOf(ubicacionInicial) }
    var imagen by remember { mutableStateOf(imagenInicial) }
    var latitud by remember { mutableStateOf(latitudInicial) }
    var longitud by remember { mutableStateOf(longitudInicial) }
    var mostrarSelectorMapa by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = fechaHora,
                    onValueChange = { fechaHora = it },
                    label = { Text("Fecha y hora") },
                    placeholder = { Text("Ej: 2026-06-15T20:00:00") },
                    supportingText = { Text("Formato: AAAA-MM-DDTHH:mm:ss") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("Ubicación") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors()
                )

                SelectorUbicacionMapa(
                    latitud = latitud,
                    longitud = longitud,
                    onElegirEnMapa = { mostrarSelectorMapa = true },
                    onQuitar = {
                        latitud = null
                        longitud = null
                    }
                )

                OutlinedTextField(
                    value = imagen,
                    onValueChange = { imagen = it },
                    label = { Text("URL de imagen") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(nombre, descripcion, fechaHora, ubicacion, imagen, latitud, longitud)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "Cancelar",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        shape = RoundedCornerShape(20.dp)
    )

    if (mostrarSelectorMapa) {
        UbicacionPickerDialog(
            latitudInicial = latitud,
            longitudInicial = longitud,
            onDismiss = { mostrarSelectorMapa = false },
            onConfirm = { lat, lng ->
                latitud = lat
                longitud = lng
                mostrarSelectorMapa = false
            }
        )
    }
}

@Composable
private fun SelectorUbicacionMapa(
    latitud: Double?,
    longitud: Double?,
    onElegirEnMapa: () -> Unit,
    onQuitar: () -> Unit
) {
    val latActual = latitud
    val lngActual = longitud

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Ubicación en el mapa",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(
            onClick = onElegirEnMapa,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                if (latActual != null && lngActual != null) {
                    "Cambiar punto en el mapa"
                } else {
                    "Elegir punto en el mapa"
                }
            )
        }
        if (latActual != null && lngActual != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Lat: ${"%.6f".format(latActual)}  ·  Lng: ${"%.6f".format(lngActual)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onQuitar) {
                    Text("Quitar")
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary
)
