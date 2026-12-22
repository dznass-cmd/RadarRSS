package com.dznasscmd.radarrss.wear.sync

import com.dznasscmd.radarrss.wear.model.AccentOption
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchFeed
import com.dznasscmd.radarrss.wear.model.WatchSettings
import org.json.JSONArray
import org.json.JSONObject

/**
 * Shared Wearable Data Layer contract between the Galaxy Watch 7 app and the RadarRSS Android app.
 *
 * Both apps must share `applicationId = "com.dznasscmd.radarrss"` and the same signing certificate
 * for Play Services Wearable Data Layer delivery.
 */
object DataLayerContract {
    const val PATH_FEEDS = "/radarrss/feeds"
    const val PATH_ARTICLES = "/radarrss/articles"
    const val PATH_SETTINGS = "/radarrss/settings"
    const val PATH_BOOKMARKS = "/radarrss/bookmarks"
    const val PATH_READ_IDS = "/radarrss/read_ids"
    const val PATH_REQUEST_SYNC = "/radarrss/request_sync"
    const val PATH_TOGGLE_BOOKMARK = "/radarrss/toggle_bookmark"

    const val KEY_PAYLOAD = "payload_json"
    const val KEY_UPDATED_AT = "updated_at"

    fun encodeFeeds(feeds: List<WatchFeed>): String {
        val arr = JSONArray()
        for (f in feeds) {
            arr.put(
                JSONObject()
                    .put("id", f.id)
                    .put("title", f.title)
                    .put("url", f.url)
                    .put("category", f.category)
                    .put("icon", f.icon)
                    .put("active", f.active)
            )
        }
        return arr.toString()
    }

    fun decodeFeeds(json: String): List<WatchFeed> {
        if (json.isBlank()) return emptyList()
        val arr = JSONArray(json)
        val out = mutableListOf<WatchFeed>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val url = obj.optString("url").trim()
            if (!url.startsWith("http")) continue
            out.add(
                WatchFeed(
                    id = obj.optString("id").ifBlank { url.hashCode().toString() },
                    title = obj.optString("title").ifBlank { url },
                    url = url,
                    category = obj.optString("category", "custom").ifBlank { "custom" },
                    icon = obj.optString("icon", ""),
                    active = obj.optBoolean("active", true),
                )
            )
        }
        return out
    }

    fun encodeArticles(articles: List<WatchArticle>): String {
        val arr = JSONArray()
        for (a in articles) {
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("title", a.title)
                    .put("link", a.link)
                    .put("snippet", a.snippet)
                    .put("pubDate", a.pubDate)
                    .put("timestamp", a.timestamp)
                    .put("sourceId", a.sourceId)
                    .put("sourceName", a.sourceName)
                    .put("sourceCategory", a.sourceCategory)
                    .put("author", a.author ?: JSONObject.NULL)
                    .put("imageUrl", a.imageUrl ?: JSONObject.NULL)
                    .put("isBreaking", a.isBreaking)
            )
        }
        return arr.toString()
    }

    fun decodeArticles(json: String): List<WatchArticle> {
        if (json.isBlank()) return emptyList()
        val arr = JSONArray(json)
        val out = mutableListOf<WatchArticle>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val title = obj.optString("title").trim()
            val link = obj.optString("link").trim()
            if (title.isBlank() || !link.startsWith("http")) continue
            val author = if (obj.isNull("author")) null else obj.optString("author").ifBlank { null }
            val imageUrl = if (obj.isNull("imageUrl")) null else obj.optString("imageUrl").ifBlank { null }
            out.add(
                WatchArticle(
                    id = obj.optString("id").ifBlank { link.hashCode().toString() },
                    title = title,
                    link = link,
                    snippet = obj.optString("snippet", obj.optString("contentSnippet", "")),
                    pubDate = obj.optString("pubDate", ""),
                    timestamp = obj.optLong("timestamp", 0L),
                    sourceId = obj.optString("sourceId", "sync"),
                    sourceName = obj.optString("sourceName", "Radar RSS"),
                    sourceCategory = obj.optString("sourceCategory", "custom"),
                    author = author,
                    imageUrl = imageUrl,
                    isBreaking = obj.optBoolean("isBreaking", false),
                )
            )
        }
        return out
    }

    fun encodeSettings(settings: WatchSettings): String {
        val keywords = JSONArray()
        settings.breakingKeywords.forEach { keywords.put(it) }
        return JSONObject()
            .put("accentColor", settings.accentColor.key)
            .put("breakingKeywords", keywords)
            .put("language", settings.languageOverride ?: JSONObject.NULL)
            .put("showImages", settings.showImages)
            .put("notificationsEnabled", settings.notificationsEnabled)
            .put("notifyAllHeadlines", settings.notifyAllHeadlines)
            .toString()
    }

    fun decodeSettings(json: String): WatchSettings {
        if (json.isBlank()) return WatchSettings()
        val obj = JSONObject(json)
        val kwArr = obj.optJSONArray("breakingKeywords")
        val keywords = mutableListOf<String>()
        if (kwArr != null) {
            for (i in 0 until kwArr.length()) {
                val kw = kwArr.optString(i).trim()
                if (kw.isNotEmpty()) keywords.add(kw)
            }
        }
        val lang = if (obj.isNull("language")) null else obj.optString("language").ifBlank { null }
        return WatchSettings(
            accentColor = AccentOption.fromKey(obj.optString("accentColor", "orange")),
            breakingKeywords = if (keywords.isNotEmpty()) keywords else WatchSettings().breakingKeywords,
            languageOverride = lang?.takeIf { it == "pt" || it == "en" },
            showImages = obj.optBoolean("showImages", true),
            notificationsEnabled = obj.optBoolean("notificationsEnabled", false),
            notifyAllHeadlines = obj.optBoolean("notifyAllHeadlines", false),
        )
    }

    fun encodeStringSet(ids: Set<String>): String {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStringSet(json: String): Set<String> {
        if (json.isBlank()) return emptySet()
        val arr = JSONArray(json)
        val set = LinkedHashSet<String>()
        for (i in 0 until arr.length()) {
            val id = arr.optString(i).trim()
            if (id.isNotEmpty()) set.add(id)
        }
        return set
    }
}
