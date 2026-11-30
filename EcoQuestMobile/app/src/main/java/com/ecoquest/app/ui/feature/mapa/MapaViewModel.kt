package com.ecoquest.app.ui.feature.mapa

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecoquest.app.domain.repository.EventoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapaViewModel @Inject constructor(
    private val eventoRepository: EventoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    /**
     * Argumentos opcionales de la ruta [com.ecoquest.app.ui.navigation.Routes.Mapa].
     * Si `enfocar` llega a `true`, el mapa se abre centrado en esa ubicación.
     */
    private val enfocarEnUbicacion: Boolean = savedStateHandle[ARG_ENFOCAR] ?: false
    private val latitudFoco: Double? = if (enfocarEnUbicacion) savedStateHandle[ARG_LATITUD] else null
    private val longitudFoco: Double? = if (enfocarEnUbicacion) savedStateHandle[ARG_LONGITUD] else null

    private val _state = MutableStateFlow(MapaUiState())
    val state: StateFlow<MapaUiState> = _state.asStateFlow()

    /** Solo se centra automáticamente en el primer evento la primera vez. */
    private var centroCalculado = false

    init {
        if (latitudFoco != null && longitudFoco != null) {
            _state.update {
                it.copy(
                    centro = Coordenada(latitudFoco, longitudFoco),
                    zoom = ZOOM_UBICACION_ENFOCADA
                )
            }
            centroCalculado = true
        }
        onEvent(MapaEvent.CargarUbicaciones)
    }

    fun onEvent(event: MapaEvent) {
        when (event) {
            is MapaEvent.CargarUbicaciones -> cargarUbicaciones()
            is MapaEvent.OnMapaClick -> {
                _state.update { it.copy(seleccion = Coordenada(event.latitud, event.longitud)) }
            }
            is MapaEvent.OnLimpiarSeleccion -> _state.update { it.copy(seleccion = null) }
        }
    }

    private fun cargarUbicaciones() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { eventoRepository.refreshEventos() }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message) }
                }
        }
        viewModelScope.launch {
            eventoRepository.getAll().collect { eventos ->
                val ubicaciones = eventos.map { evento ->
                    UbicacionItem(
                        id = evento.id,
                        latitud = evento.latitud,
                        longitud = evento.longitud,
                        titulo = evento.nombre,
                        subtitulo = evento.ubicacion,
                        tipo = "evento"
                    )
                }
                val estadoActual = _state.value
                val centro = if (centroCalculado) estadoActual.centro else centroEnPrimerEvento(ubicaciones)
                _state.update {
                    it.copy(
                        isLoading = false,
                        ubicaciones = ubicaciones,
                        centro = centro,
                        zoom = if (centroCalculado) estadoActual.zoom else ZOOM_POR_DEFECTO
                    )
                }
                centroCalculado = true
            }
        }
    }

    private fun centroEnPrimerEvento(ubicaciones: List<UbicacionItem>): Coordenada {
        val ubicacion = ubicaciones.firstOrNull { it.tieneCoordenadas }
        val latitud = ubicacion?.latitud
        val longitud = ubicacion?.longitud
        return if (latitud != null && longitud != null) {
            Coordenada(latitud, longitud)
        } else {
            Coordenada(CENTRO_LAT_POR_DEFECTO, CENTRO_LNG_POR_DEFECTO)
        }
    }

    private companion object {
        // Deben coincidir con las propiedades de Routes.Mapa.
        const val ARG_LATITUD = "latitud"
        const val ARG_LONGITUD = "longitud"
        const val ARG_ENFOCAR = "enfocar"
    }
}
