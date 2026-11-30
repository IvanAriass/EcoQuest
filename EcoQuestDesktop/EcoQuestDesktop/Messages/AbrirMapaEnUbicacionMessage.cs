namespace EcoQuestDesktop.Messages
{
    /// <summary>
    /// Pide a la ventana principal que abra el mapa centrado en unas coordenadas.
    /// </summary>
    public class AbrirMapaEnUbicacionMessage
    {
        public AbrirMapaEnUbicacionMessage(double latitud, double longitud)
        {
            Latitud = latitud;
            Longitud = longitud;
        }

        public double Latitud { get; }

        public double Longitud { get; }
    }
}
