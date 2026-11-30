using CommunityToolkit.Mvvm.ComponentModel;
using Newtonsoft.Json;
using System.Runtime.Serialization;

namespace EcoQuestDesktop.Models
{
    [DataContract]
    public partial class UbicacionMapa : ObservableObject
    {
        [ObservableProperty]
        [JsonProperty("id")]
        [DataMember]
        private int _id;

        [ObservableProperty]
        [JsonProperty("latitud")]
        [DataMember]
        private double _latitud;

        [ObservableProperty]
        [JsonProperty("longitud")]
        [DataMember]
        private double _longitud;

        [ObservableProperty]
        [JsonProperty("titulo")]
        [DataMember]
        private string _titulo = string.Empty;

        [ObservableProperty]
        [JsonProperty("subtitulo")]
        [DataMember]
        private string _subtitulo = string.Empty;

        [ObservableProperty]
        [JsonProperty("tipo")]
        [DataMember]
        private string _tipo = string.Empty;

        [JsonIgnore]
        public string LatLngTexto => $"{Latitud:F4}, {Longitud:F4}";
    }
}
