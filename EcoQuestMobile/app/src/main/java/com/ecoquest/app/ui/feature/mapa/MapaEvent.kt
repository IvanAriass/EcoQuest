package com.ecoquest.app.ui.feature.mapa

sealed interface MapaEvent {
    data object CargarUbicaciones : MapaEvent
    data class OnMapaClick(val latitud: Double, val longitud: Double) : MapaEvent
    data object OnLimpiarSeleccion : MapaEvent
}
