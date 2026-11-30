using CommunityToolkit.Mvvm.ComponentModel;
using EcoQuestDesktop.Services;
using System.Globalization;

namespace EcoQuestDesktop.ViewModels
{
    /// <summary>
    /// ViewModel del selector de ubicación: mantiene el punto elegido sobre el
    /// mapa y expone el HTML que pinta el WebView2.
    /// </summary>
    public partial class MapaSelectorVM : ObservableObject
    {
        private const double CentroLatPorDefecto = 40.4168;
        private const double CentroLngPorDefecto = -3.7038;
        private const int ZoomInicial = 6;
        private const int ZoomSeleccion = 15;

        [ObservableProperty]
        private string _htmlMapa = string.Empty;

        [ObservableProperty]
        private string _coordenadasTexto = "Sin ubicación seleccionada";

        public double? Latitud { get; private set; }

        public double? Longitud { get; private set; }

        public bool TieneUbicacion => Latitud.HasValue && Longitud.HasValue;

        public MapaSelectorVM()
        {
            GenerarHtml();
        }

        public void Seleccionar(double latitud, double longitud)
        {
            Latitud = latitud;
            Longitud = longitud;
            CoordenadasTexto = string.Format(
                CultureInfo.InvariantCulture,
                "Lat: {0:F6}  |  Lng: {1:F6}",
                latitud,
                longitud);
            OnPropertyChanged(nameof(TieneUbicacion));
        }

        public void Limpiar()
        {
            Latitud = null;
            Longitud = null;
            CoordenadasTexto = "Sin ubicación seleccionada";
            OnPropertyChanged(nameof(TieneUbicacion));
            GenerarHtml();
        }

        private void GenerarHtml()
        {
            HtmlMapa = MapaHtmlBuilder.Construir(
                CentroLatPorDefecto,
                CentroLngPorDefecto,
                TieneUbicacion ? ZoomSeleccion : ZoomInicial,
                seleccionLat: Latitud,
                seleccionLng: Longitud);
        }
    }
}
