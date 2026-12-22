package com.dznasscmd.radarrss.wear.sync

import androidx.wear.tiles.TileService
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.data.RssFetcher
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.tile.RadarTileService
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * Background listener receiving feeds, articles, bookmarks, and settings pushed by the
 * RadarRSS Android phone app. Automatically updates local cache, refreshes surfaces, and
 * posts rich notifications for new eligible articles.
 */
class WearDataListenerService : WearableListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val cache = RadarCacheStore(applicationContext)
        var changed = false
        var pushedArticles: List<com.dznasscmd.radarrss.wear.model.WatchArticle>? = null

        for (event in dataEvents) {
            if (event.type != DataEvent.TYPE_CHANGED) continue
            val path = event.dataItem.uri.path ?: continue
            val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
            val payload = dataMap.getString(DataLayerContract.KEY_PAYLOAD) ?: continue

            try {
                when (path) {
                    DataLayerContract.PATH_FEEDS -> {
                        val feeds = DataLayerContract.decodeFeeds(payload)
                        if (feeds.isNotEmpty()) {
                            cache.saveFeeds(feeds)
                            changed = true
                        }
                    }
                    DataLayerContract.PATH_ARTICLES -> {
                        val articles = DataLayerContract.decodeArticles(payload)
                        if (articles.isNotEmpty()) {
                            val merged = RssFetcher.mergeAndSort(articles)
                            cache.saveArticles(merged, SyncOrigin.PHONE)
                            pushedArticles = merged
                            changed = true
                        }
                    }
                    DataLayerContract.PATH_SETTINGS -> {
                        val settings = DataLayerContract.decodeSettings(payload)
                        cache.saveSettings(settings)
                        changed = true
                    }
                    DataLayerContract.PATH_BOOKMARKS -> {
                        val bookmarks = DataLayerContract.decodeStringSet(payload)
                        cache.saveBookmarkedIds(bookmarks)
                        changed = true
                    }
                    DataLayerContract.PATH_READ_IDS -> {
                        val readIds = DataLayerContract.decodeStringSet(payload)
                        cache.saveReadIds(cache.loadReadIds() + readIds)
                        changed = true
                    }
                }
            } catch (_: Exception) {
                // Ignore malformed payloads from older/incompatible builds
            }
        }

        if (changed) {
            notifyListenersAndTile()
            pushedArticles?.let { list ->
                serviceScope.launch {
                    com.dznasscmd.radarrss.wear.notifications.WatchNotificationHelper
                        .notifyIfEligible(applicationContext, list)
                }
            }
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == DataLayerContract.PATH_ARTICLES) {
            val payload = messageEvent.data.toString(Charsets.UTF_8)
            try {
                val articles = DataLayerContract.decodeArticles(payload)
                if (articles.isNotEmpty()) {
                    val merged = RssFetcher.mergeAndSort(articles)
                    RadarCacheStore(applicationContext)
                        .saveArticles(merged, SyncOrigin.PHONE)
                    notifyListenersAndTile()
                    serviceScope.launch {
                        com.dznasscmd.radarrss.wear.notifications.WatchNotificationHelper
                            .notifyIfEligible(applicationContext, merged)
                    }
                }
            } catch (_: Exception) {
                // Ignore malformed message
            }
        }
    }

    private fun notifyListenersAndTile() {
        _syncEvents.tryEmit(System.currentTimeMillis())
        com.dznasscmd.radarrss.wear.tile.WatchSurfaceUpdater.requestAll(applicationContext)
    }

    companion object {
        private val _syncEvents = MutableSharedFlow<Long>(extraBufferCapacity = 4)
        val syncEvents: SharedFlow<Long> = _syncEvents.asSharedFlow()
    }
}
