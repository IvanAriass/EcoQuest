using EcoQuestDesktop.ViewModels;
using Microsoft.Web.WebView2.Core;
using System.ComponentModel;
using System.Globalization;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;

namespace EcoQuestDesktop.Views.Mapas
{
    public partial class MapaUserControl : System.Windows.Controls.UserControl
    {
        private MapaUserControlVM? _viewModel;

        public MapaUserControl()
        {
            InitializeComponent();

            DataContextChanged += OnDataContextChanged;
            Loaded += OnLoaded;
            Unloaded += OnUnloaded;

            // El DataContext se asigna en el XAML, antes de suscribir el evento.
            AdjuntarViewModel(DataContext);
        }

        /// <summary>Centra el mapa en una ubicación concreta.</summary>
        public void EnfocarEn(double latitud, double longitud) =>
            _viewModel?.EnfocarEn(latitud, longitud);

        /// <summary>Vuelve a la vista general del mapa.</summary>
        public void LimpiarFoco() => _viewModel?.LimpiarFoco();

        private void OnDataContextChanged(object sender, DependencyPropertyChangedEventArgs e) =>
            AdjuntarViewModel(e.NewValue);

        private void AdjuntarViewModel(object? dataContext)
        {
            if (_viewModel != null)
            {
                _viewModel.PropertyChanged -= OnViewModelPropertyChanged;
            }

            _viewModel = dataContext as MapaUserControlVM;

            if (_viewModel != null)
            {
                _viewModel.PropertyChanged += OnViewModelPropertyChanged;
            }
        }

        private async void OnLoaded(object sender, RoutedEventArgs e)
        {
            // Al volver a la vista se recargan los eventos para reflejar altas y cambios.
            _viewModel?.CargarUbicaciones();
            await InicializarMapaAsync();
        }

        private void OnUnloaded(object sender, RoutedEventArgs e)
        {
            if (MapWebView.CoreWebView2 != null)
            {
                MapWebView.CoreWebView2.WebMessageReceived -= OnWebMessageReceived;
            }
        }

        private async Task InicializarMapaAsync()
        {
            if (_viewModel == null)
            {
                return;
            }

            await MapWebView.EnsureCoreWebView2Async();

            if (MapWebView.CoreWebView2 == null)
            {
                return;
            }

            MapWebView.CoreWebView2.WebMessageReceived -= OnWebMessageReceived;
            MapWebView.CoreWebView2.WebMessageReceived += OnWebMessageReceived;
            MapWebView.NavigateToString(_viewModel.HtmlMapa);
        }

        private void OnViewModelPropertyChanged(object? sender, PropertyChangedEventArgs e)
        {
            if (e.PropertyName == nameof(MapaUserControlVM.HtmlMapa) &&
                _viewModel != null &&
                MapWebView.CoreWebView2 != null)
            {
                MapWebView.NavigateToString(_viewModel.HtmlMapa);
            }
        }

        private void OnWebMessageReceived(object? sender, CoreWebView2WebMessageReceivedEventArgs e)
        {
            var partes = (e.TryGetWebMessageAsString() ?? string.Empty).Split(',');

            if (partes.Length == 2 &&
                double.TryParse(partes[0], NumberStyles.Any, CultureInfo.InvariantCulture, out _) &&
                double.TryParse(partes[1], NumberStyles.Any, CultureInfo.InvariantCulture, out _))
            {
                _viewModel?.ActualizarCoordenadas(partes[0], partes[1]);
            }
        }
    }
}
