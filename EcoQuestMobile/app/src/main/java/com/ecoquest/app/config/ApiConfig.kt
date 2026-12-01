package com.ecoquest.app.config

import com.ecoquest.app.BuildConfig

/**
 * Punto único de configuración de la URL de la API.
 *
 * El valor viene de local.properties (clave apiBaseUrl), por ejemplo:
 *
 *   # Emulador contra la API local (por defecto)
 *   apiBaseUrl=http://10.0.2.2:9000/api/
 *
 *   # API desplegada en Render
 *   apiBaseUrl=https://ecoquest-api.onrender.com/api/
 *
 * No editar en el código: cambiar en local.properties y sincronizar Gradle.
 */
object ApiConfig {

    /** URL base de la API, siempre con barra final (la exige Retrofit). */
    val baseUrl: String = BuildConfig.API_BASE_URL.let {
        if (it.endsWith("/")) it else "$it/"
    }

    /** URL base sin barra final, para componer rutas. */
    val apiBase: String = baseUrl.trimEnd('/')

    /** Origen (esquema://host:puerto) usado para reescribir URLs de localhost. */
    val origen: String = apiBase.substringBefore("/api")

    private const val LOCALHOST = "http://localhost:9000"

    /**
     * Devuelve una URL descargable para la imagen recibida.
     * @param entidad ruta de la entidad, por ejemplo "usuarios/imagen".
     */
    fun normalizarImagen(imagen: String?, entidad: String): String {
        if (imagen.isNullOrBlank()) return imagen.orEmpty()
        return if (imagen.startsWith("http://") || imagen.startsWith("https://"))
            imagen.replace(LOCALHOST, origen)
        else
            "$apiBase/$entidad/$imagen"
    }
}
