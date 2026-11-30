using EcoQuestDesktop.ViewModels;
using Microsoft.Web.WebView2.Core;
using System.ComponentModel;
using System.Globalization;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;

namespace EcoQuestDesktop.Views.Mapas
{
    public partial class MapaSelectorUserControl : System.Windows.Controls.UserControl
    {
        private MapaSelectorVM? _viewModel;

        public MapaSelectorUserControl()
        {
            InitializeComponent();

            DataContextChanged += OnDataContextChanged;
            Loaded += OnLoaded;
            Unloaded += OnUnloaded;

            AdjuntarViewModel(DataContext);
        }

        private void OnDataContextChanged(object sender, DependencyPropertyChangedEventArgs e) =>
            AdjuntarViewModel(e.NewValue);

        private void AdjuntarViewModel(object? dataContext)
        {
            if (_viewModel != null)
            {
                _viewModel.PropertyChanged -= OnViewModelPropertyChanged;
            }

            _viewModel = dataContext as MapaSelectorVM;

            if (_viewModel != null)
            {
                _viewModel.PropertyChanged += OnViewModelPropertyChanged;

                // Si el DataContext llega después de que el control esté cargado,
                // arrancamos el mapa en ese momento.
                if (IsLoaded)
                {
                    _ = InicializarMapaAsync();
                }
            }
        }

        private async void OnLoaded(object sender, RoutedEventArgs e) =>
            await InicializarMapaAsync();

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
            if (e.PropertyName == nameof(MapaSelectorVM.HtmlMapa) &&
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
                double.TryParse(partes[0], NumberStyles.Any, CultureInfo.InvariantCulture, out var latitud) &&
                double.TryParse(partes[1], NumberStyles.Any, CultureInfo.InvariantCulture, out var longitud))
            {
                _viewModel?.Seleccionar(latitud, longitud);
            }
        }
    }
}
