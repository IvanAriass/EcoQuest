package com.ecoquest.app.ui.components.mapa

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.annotations.MarkerOptions

/**
 * Estilo ráster basado en las teselas de OpenStreetMap (las mismas que usa el
 * cliente de escritorio).
 *
 * Se usa un estilo ráster en lugar de uno vectorial porque las teselas vectoriales
 * hacen que MapLibre 11.x se caiga con un SIGSEGV en el emulador de Android
 * (capa de traducción GLES del emulador, `GL2Encoder::s_glDrawElements`).
 */
const val ESTILO_MAPA = """
    {
      "version": 8,
      "sources": {
        "osm": {
          "type": "raster",
          "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
          "tileSize": 256,
          "maxzoom": 19,
          "attribution": "© OpenStreetMap contributors"
        }
      },
      "layers": [
        { "id": "osm", "type": "raster", "source": "osm" }
      ]
    }
"""

private const val ZOOM_POR_DEFECTO = 12.0

/**
 * Marcador que se pinta sobre el mapa.
 */
data class MarcadorMapa(
    val latitud: Double,
    val longitud: Double,
    val titulo: String,
    val subtitulo: String = ""
)

/**
 * Vista de mapa basada en MapLibre reutilizable por cualquier pantalla.
 *
 * Gestiona por sí misma el ciclo de vida del [MapView] y la sincronización de
 * marcadores, de modo que las pantallas solo se preocupen de su estado.
 *
 * @param centroInicial posición de la cámara la primera vez que se carga el mapa.
 * @param zoomInicial nivel de zoom inicial.
 * @param marcadores marcadores que se muestran en el mapa.
 * @param seleccion marcador destacado (por ejemplo el punto elegido por el usuario).
 * @param onMapaClick se invoca al tocar el mapa. Si es `null` el mapa no captura clics.
 * @param onMapaListo se invoca cuando el mapa y su estilo ya están cargados.
 */
@Composable
fun MapaLibreView(
    modifier: Modifier = Modifier,
    centroInicial: LatLng,
    zoomInicial: Double = ZOOM_POR_DEFECTO,
    marcadores: List<MarcadorMapa> = emptyList(),
    seleccion: LatLng? = null,
    onMapaClick: ((LatLng) -> Unit)? = null,
    onMapaListo: ((MapLibreMap) -> Unit)? = null
) {
    val context = LocalContext.current

    // MapLibre exige crear el MapView después de inicializar la librería (EcoQuestApp).
    val mapView = remember {
        MapView(context).apply { onCreate(null) }
    }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }

    val clickActual by rememberUpdatedState(onMapaClick)
    val mapaListoActual by rememberUpdatedState(onMapaListo)

    DisposableEffect(mapView) {
        mapView.onStart()
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            mapView.getMapAsync { map ->
                map.setStyle(Style.Builder().fromJson(ESTILO_MAPA)) {
                    map.cameraPosition = CameraPosition.Builder()
                        .target(centroInicial)
                        .zoom(zoomInicial)
                        .build()

                    map.addOnMapClickListener { latLng ->
                        val handler = clickActual
                        handler?.invoke(LatLng(latLng.latitude, latLng.longitude))
                        handler != null
                    }

                    mapLibreMap = map
                    mapaListoActual?.invoke(map)
                }
            }
            mapView
        }
    )

    // Recentra la cámara cuando cambia el punto de interés (por ejemplo al abrir
    // el mapa desde la ubicación de un evento). No interfiere con el gesto manual
    // porque solo se ejecuta cuando cambia el valor.
    LaunchedEffect(mapLibreMap, centroInicial, zoomInicial) {
        val map = mapLibreMap ?: return@LaunchedEffect
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(centroInicial, zoomInicial),
            600
        )
    }

    // Redibuja los marcadores cuando cambian los datos, el estilo ya está listo.
    LaunchedEffect(mapLibreMap, marcadores, seleccion) {
        val map = mapLibreMap ?: return@LaunchedEffect
        map.clear()
        marcadores.forEach { marcador ->
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(marcador.latitud, marcador.longitud))
                    .title(marcador.titulo)
                    .snippet(marcador.subtitulo)
            )
        }
        seleccion?.let { punto ->
            map.addMarker(
                MarkerOptions()
                    .position(punto)
                    .title("Ubicación seleccionada")
                    .snippet("%.5f, %.5f".format(punto.latitude, punto.longitude))
            )
        }
    }
}
