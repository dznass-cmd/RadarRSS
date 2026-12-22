package com.dznasscmd.radarrss.wear

import android.app.Application
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.data.RssFetcher
import com.dznasscmd.radarrss.wear.notifications.FeedRefreshWorker
import com.dznasscmd.radarrss.wear.sync.PhoneSyncManager
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class RadarWearApp : Application(), ImageLoaderFactory {
    lateinit var cacheStore: RadarCacheStore
        private set
    lateinit var rssFetcher: RssFetcher
        private set
    lateinit var phoneSyncManager: PhoneSyncManager
        private set

    override fun onCreate() {
        super.onCreate()
        cacheStore = RadarCacheStore(this)
        rssFetcher = RssFetcher()
        phoneSyncManager = PhoneSyncManager(this)

        if (cacheStore.loadSettings().notificationsEnabled) {
            FeedRefreshWorker.schedule(this)
        }
    }

    override fun newImageLoader(): ImageLoader {
        // Watch-tuned Coil config: RGB_565 halves bitmap RAM, strict disk/RAM caps, no crossfade jank.
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttp)
            .bitmapConfig(Bitmap.Config.RGB_565)
            .allowRgb565(true)
            .crossfade(false)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.12)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(12L * 1024L * 1024L)
                    .build()
            }
            .build()
    }
}
