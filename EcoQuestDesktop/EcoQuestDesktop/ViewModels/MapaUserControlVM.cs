using CommunityToolkit.Mvvm.ComponentModel;
using EcoQuestDesktop.Models;
using EcoQuestDesktop.Services;
using System.Collections.ObjectModel;
using System.Globalization;
using System.Linq;

namespace EcoQuestDesktop.ViewModels
{
    public partial class MapaUserControlVM : ObservableObject
    {
        private const double CentroLatPorDefecto = 40.4168;
        private const double CentroLngPorDefecto = -3.7038;
        private const int ZoomInicial = 6;
        private const int ZoomSeleccion = 15;

        [ObservableProperty]
        private string _htmlMapa = string.Empty;

        [ObservableProperty]
        private string _estadoCarga = "Cargando eventos...";

        [ObservableProperty]
        private string _coordenadasSeleccionadas = string.Empty;

        private double? _latitudFoco;
        private double? _longitudFoco;

        public ObservableCollection<UbicacionMapa> Marcadores { get; } = new();

        public MapaUserControlVM()
        {
            CargarUbicaciones();
        }

        /// <summary>
        /// Centra el mapa en la ubicación indicada. Se recuerda para que al
        /// recargar los eventos se mantenga el punto enfocado.
        /// </summary>
        public void EnfocarEn(double latitud, double longitud)
        {
            _latitudFoco = latitud;
            _longitudFoco = longitud;
            CoordenadasSeleccionadas = string.Format(
                CultureInfo.InvariantCulture,
                "Lat: {0:F6}  |  Lng: {1:F6}",
                latitud,
                longitud);
            GenerarHtml();
        }

        /// <summary>Quita el enfoque y vuelve a la vista general de eventos.</summary>
        public void LimpiarFoco()
        {
            _latitudFoco = null;
            _longitudFoco = null;
            CoordenadasSeleccionadas = string.Empty;
            GenerarHtml();
        }

        public void ActualizarCoordenadas(string latStr, string lngStr)
        {
            if (double.TryParse(latStr, NumberStyles.Any, CultureInfo.InvariantCulture, out var lat) &&
                double.TryParse(lngStr, NumberStyles.Any, CultureInfo.InvariantCulture, out var lng))
            {
                CoordenadasSeleccionadas = $"Lat: {lat:F6}  |  Lng: {lng:F6}";
            }
        }

        public void CargarUbicaciones()
        {
            Marcadores.Clear();

            try
            {
                foreach (var evento in ApiRestService.GetEventos()
                             .Where(e => e.Latitud.HasValue && e.Longitud.HasValue))
                {
                    Marcadores.Add(new UbicacionMapa
                    {
                        Id = evento.EventoId,
                        Latitud = evento.Latitud!.Value,
                        Longitud = evento.Longitud!.Value,
                        Titulo = evento.Nombre,
                        Subtitulo = evento.Ubicacion,
                        Tipo = "evento"
                    });
                }

                EstadoCarga = Marcadores.Count == 1
                    ? "1 evento en el mapa"
                    : $"{Marcadores.Count} eventos en el mapa";
            }
            catch
            {
                EstadoCarga = "No se pudieron cargar los eventos";
            }

            GenerarHtml();
        }

        private void GenerarHtml()
        {
            if (_latitudFoco.HasValue && _longitudFoco.HasValue)
            {
                HtmlMapa = MapaHtmlBuilder.Construir(
                    _latitudFoco.Value,
                    _longitudFoco.Value,
                    ZoomSeleccion,
                    Marcadores,
                    seleccionLat: _latitudFoco,
                    seleccionLng: _longitudFoco);
                return;
            }

            var centroLat = Marcadores.Count > 0 ? Marcadores[0].Latitud : CentroLatPorDefecto;
            var centroLng = Marcadores.Count > 0 ? Marcadores[0].Longitud : CentroLngPorDefecto;

            HtmlMapa = MapaHtmlBuilder.Construir(centroLat, centroLng, ZoomInicial, Marcadores);
        }
    }
}
