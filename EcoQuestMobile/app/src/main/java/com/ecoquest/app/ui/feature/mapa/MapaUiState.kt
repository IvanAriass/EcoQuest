package com.ecoquest.app.ui.feature.mapa

/** Punto geográfico simple, independiente de la librería de mapas. */
data class Coordenada(
    val latitud: Double,
    val longitud: Double
)

const val CENTRO_LAT_POR_DEFECTO = 40.4168
const val CENTRO_LNG_POR_DEFECTO = -3.7038
const val ZOOM_POR_DEFECTO = 6.0
const val ZOOM_UBICACION_ENFOCADA = 16.0

data class MapaUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val ubicaciones: List<UbicacionItem> = emptyList(),
    val centro: Coordenada = Coordenada(CENTRO_LAT_POR_DEFECTO, CENTRO_LNG_POR_DEFECTO),
    val zoom: Double = ZOOM_POR_DEFECTO,
    val seleccion: Coordenada? = null
) {
    /** Eventos que realmente se pueden pintar en el mapa. */
    val ubicacionesEnMapa: List<UbicacionItem> get() = ubicaciones.filter { it.tieneCoordenadas }
}

data class UbicacionItem(
    val id: Long = 0,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val titulo: String = "",
    val subtitulo: String = "",
    val tipo: String = "evento"
) {
    val tieneCoordenadas: Boolean get() = latitud != null && longitud != null
}
