package com.dznasscmd.radarrss.wear.data

import android.content.Context
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchFeed
import com.dznasscmd.radarrss.wear.model.WatchSettings
import com.dznasscmd.radarrss.wear.sync.DataLayerContract

/**
 * Lightweight persistent store backed by SharedPreferences + JSON for instant startup
 * in both the Compose UI and the Wear OS TileService.
 */
class RadarCacheStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadFeeds(): List<WatchFeed> {
        val raw = prefs.getString(KEY_FEEDS, null) ?: return DefaultFeeds.list
        return try {
            val parsed = DataLayerContract.decodeFeeds(raw)
            if (parsed.isNotEmpty()) parsed else DefaultFeeds.list
        } catch (_: Exception) {
            DefaultFeeds.list
        }
    }

    fun saveFeeds(feeds: List<WatchFeed>) {
        prefs.edit().putString(KEY_FEEDS, DataLayerContract.encodeFeeds(feeds)).apply()
    }

    fun loadArticles(): List<WatchArticle> {
        val raw = prefs.getString(KEY_ARTICLES, null) ?: return emptyList()
        return try {
            DataLayerContract.decodeArticles(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveArticles(articles: List<WatchArticle>, origin: SyncOrigin, updatedAt: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putString(KEY_ARTICLES, DataLayerContract.encodeArticles(articles))
            .putString(KEY_SYNC_ORIGIN, origin.key)
            .putLong(KEY_LAST_UPDATED, updatedAt)
            .apply()
    }

    fun loadReadIds(): Set<String> = prefs.getStringSet(KEY_READ_IDS, emptySet())?.toSet() ?: emptySet()

    fun saveReadIds(ids: Set<String>) {
        // Keep set bounded so preferences stay compact on the watch.
        val trimmed = ids.toList().takeLast(MAX_TRACKED_IDS).toSet()
        prefs.edit().putStringSet(KEY_READ_IDS, trimmed).apply()
    }

    fun loadBookmarkedIds(): Set<String> = prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet()

    fun saveBookmarkedIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_BOOKMARKS, ids).apply()
    }

    fun loadSettings(): WatchSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return WatchSettings()
        return try {
            DataLayerContract.decodeSettings(raw)
        } catch (_: Exception) {
            WatchSettings()
        }
    }

    fun saveSettings(settings: WatchSettings) {
        prefs.edit().putString(KEY_SETTINGS, DataLayerContract.encodeSettings(settings)).apply()
    }

    fun loadSyncOrigin(): SyncOrigin = SyncOrigin.fromKey(prefs.getString(KEY_SYNC_ORIGIN, SyncOrigin.STANDALONE.key))

    fun loadLastUpdatedAt(): Long = prefs.getLong(KEY_LAST_UPDATED, 0L)

    fun loadNotifiedIds(): Set<String> = prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet())?.toSet() ?: emptySet()

    fun saveNotifiedIds(ids: Set<String>) {
        val trimmed = ids.toList().takeLast(MAX_TRACKED_IDS).toSet()
        prefs.edit().putStringSet(KEY_NOTIFIED_IDS, trimmed).apply()
    }

    fun hasSeededNotifications(): Boolean = prefs.getBoolean(KEY_NOTIF_SEEDED, false)

    fun markNotificationsSeeded() {
        prefs.edit().putBoolean(KEY_NOTIF_SEEDED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "radarrss_wear_cache"
        private const val KEY_FEEDS = "feeds_json"
        private const val KEY_ARTICLES = "articles_json"
        private const val KEY_READ_IDS = "read_ids"
        private const val KEY_BOOKMARKS = "bookmarked_ids"
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_SYNC_ORIGIN = "sync_origin"
        private const val KEY_LAST_UPDATED = "last_updated_at"
        private const val KEY_NOTIFIED_IDS = "notified_ids"
        private const val KEY_NOTIF_SEEDED = "notifications_seeded"
        private const val MAX_TRACKED_IDS = 300
    }
}
