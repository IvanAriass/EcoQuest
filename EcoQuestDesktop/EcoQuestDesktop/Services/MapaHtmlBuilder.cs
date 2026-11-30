using System.Collections.Generic;
using System.Globalization;
using System.Linq;
using EcoQuestDesktop.Models;
using Newtonsoft.Json;

namespace EcoQuestDesktop.Services
{
    /// <summary>
    /// Construye el HTML del mapa Leaflet que se muestra dentro del WebView2.
    /// Lo usan tanto la vista de mapa como el selector de ubicación de eventos.
    /// </summary>
    public static class MapaHtmlBuilder
    {
        public static string Construir(
            double centroLat,
            double centroLng,
            int zoom,
            IEnumerable<UbicacionMapa>? marcadores = null,
            double? seleccionLat = null,
            double? seleccionLng = null)
        {
            var marcadoresJson = JsonConvert.SerializeObject(
                (marcadores ?? Enumerable.Empty<UbicacionMapa>()).Select(m => new
                {
                    lat = m.Latitud,
                    lng = m.Longitud,
                    titulo = m.Titulo ?? string.Empty,
                    subtitulo = m.Subtitulo ?? string.Empty,
                    tipo = m.Tipo ?? string.Empty
                }));

            var centroLatStr = centroLat.ToString("F6", CultureInfo.InvariantCulture);
            var centroLngStr = centroLng.ToString("F6", CultureInfo.InvariantCulture);

            var seleccionInicial = seleccionLat.HasValue && seleccionLng.HasValue
                ? string.Format(
                    CultureInfo.InvariantCulture,
                    "[{0:F6}, {1:F6}]",
                    seleccionLat.Value,
                    seleccionLng.Value)
                : "null";

            return $$"""
<!DOCTYPE html>
<html>
<head>
    <meta name='viewport' content='width=device-width, initial-scale=1.0'>
    <meta charset='utf-8'>
    <link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>
    <script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        html, body, #map { width: 100%; height: 100%; }
        .leaflet-popup-content { font-size: 14px; }
        #coord-panel {
            position: absolute; top: 10px; left: 50%; transform: translateX(-50%);
            background: rgba(255,255,255,0.95); padding: 10px 20px;
            border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.2);
            font-family: 'Segoe UI', sans-serif; font-size: 14px;
            z-index: 1000; display: none; text-align: center;
            border: 1px solid #ddd; max-width: 90%;
        }
        #coord-panel strong { color: #1E3A2E; }
        #coord-panel span { color: #555; }
    </style>
</head>
<body>
    <div id='coord-panel'><strong>Ubicación seleccionada</strong><br><span id='coord-text'></span></div>
    <div id='map'></div>
    <script>
        var centro = [{{centroLatStr}}, {{centroLngStr}}];
        var seleccionInicial = {{seleccionInicial}};
        var map = L.map('map', { zoomControl: true })
            .setView(seleccionInicial || centro, {{zoom}});

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        }).addTo(map);

        var marcadores = {{marcadoresJson}};
        var markerSeleccion = null;

        marcadores.forEach(function (m) {
            L.circleMarker([m.lat, m.lng], {
                radius: 10, fillColor: '#E74C3C', color: '#fff', weight: 2, fillOpacity: 0.8
            }).addTo(map).bindPopup(
                '<b>' + m.titulo + '</b><br><span>' + (m.subtitulo || '') + '</span><br><small>' +
                m.lat.toFixed(4) + ', ' + m.lng.toFixed(4) + '</small>'
            );
        });

        function marcarSeleccion(lat, lng, abrirPopup) {
            if (markerSeleccion) { map.removeLayer(markerSeleccion); }
            markerSeleccion = L.circleMarker([lat, lng], {
                radius: 9, fillColor: '#3498DB', color: '#fff', weight: 2, fillOpacity: 0.9
            }).addTo(map).bindPopup(
                '<b>Ubicación seleccionada</b><br>Lat: ' + lat.toFixed(6) + '<br>Lng: ' + lng.toFixed(6)
            );
            if (abrirPopup) { markerSeleccion.openPopup(); }
        }

        if (seleccionInicial) {
            marcarSeleccion(seleccionInicial[0], seleccionInicial[1], false);
        }

        map.on('click', function (e) {
            marcarSeleccion(e.latlng.lat, e.latlng.lng, true);

            document.getElementById('coord-panel').style.display = 'block';
            document.getElementById('coord-text').innerHTML =
                'Lat: ' + e.latlng.lat.toFixed(6) + ' &nbsp;|&nbsp; Lng: ' + e.latlng.lng.toFixed(6);

            try {
                window.chrome.webview.postMessage(e.latlng.lat.toFixed(6) + ',' + e.latlng.lng.toFixed(6));
            } catch (err) { }
        });
    </script>
</body>
</html>
""";
        }
    }
}
