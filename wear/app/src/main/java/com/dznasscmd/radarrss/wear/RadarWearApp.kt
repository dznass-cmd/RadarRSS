package com.dznasscmd.radarrss.wear

import android.app.Application
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.data.RssFetcher
import com.dznasscmd.radarrss.wear.sync.PhoneSyncManager

class RadarWearApp : Application() {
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
    }
}
