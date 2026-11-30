package com.ecoquest.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.decode.SvgDecoder
import com.ecoquest.app.data.local.seed.SeedDataInitializer
import dagger.hilt.android.HiltAndroidApp
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import javax.inject.Inject

@HiltAndroidApp
class EcoQuestApp : Application(), ImageLoaderFactory {

    @Inject
    lateinit var seedDataInitializer: SeedDataInitializer

    override fun onCreate() {
        super.onCreate()
        // MapLibre debe inicializarse una única vez, antes de crear cualquier MapView.
        // La sobrecarga de un solo argumento no registra la configuración en 11.7.0 y
        // provoca MapLibreConfigurationException al inflar el MapView.
        MapLibre.getInstance(this, null, WellKnownTileServer.MapLibre)
        seedDataInitializer.initialize()
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components { add(SvgDecoder.Factory()) }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(50 * 1024 * 1024)
                    .build()
            }
            .build()
    }
}
