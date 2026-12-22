package com.dznasscmd.radarrss.wear.data

import android.util.Xml
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchFeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches active RSS/Atom feeds directly over Wi-Fi/LTE on the Galaxy Watch 7.
 * Uses bounded concurrency and short timeouts to preserve watch battery life.
 */
class RssFetcher(
    private val parser: RssXmlParser = RssXmlParser { Xml.newPullParser() },
    private val connectTimeoutMs: Int = 7_000,
    private val readTimeoutMs: Int = 9_000,
    private val maxConcurrentRequests: Int = 4,
    private val maxItemsPerFeed: Int = 8,
    private val maxTotalArticles: Int = 80,
) {
    data class FetchResult(
        val articles: List<WatchArticle>,
        val succeededFeeds: Int,
        val failedFeeds: Int,
    )

    suspend fun fetchFeeds(
        feeds: List<WatchFeed>,
        breakingKeywords: List<String>,
    ): FetchResult = withContext(Dispatchers.IO) {
        val activeFeeds = feeds.filter { it.active && it.url.startsWith("http") }
        if (activeFeeds.isEmpty()) {
            return@withContext FetchResult(emptyList(), 0, 0)
        }

        val semaphore = Semaphore(maxConcurrentRequests)
        var succeeded = 0
        var failed = 0

        val results = coroutineScope {
            activeFeeds.map { feed ->
                async {
                    semaphore.withPermit {
                        fetchSingleFeed(feed, breakingKeywords)
                    }
                }
            }.awaitAll()
        }

        val merged = mutableListOf<WatchArticle>()
        for (list in results) {
            if (list != null) {
                succeeded++
                merged.addAll(list)
            } else {
                failed++
            }
        }

        val deduped = mergeAndSort(merged, maxTotalArticles)
        FetchResult(deduped, succeeded, failed)
    }

    private fun fetchSingleFeed(
        feed: WatchFeed,
        breakingKeywords: List<String>,
    ): List<WatchArticle>? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(feed.url)
            connection = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                requestMethod = "GET"
                setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*")
                setRequestProperty("User-Agent", "RadarRSS-Wear/0.2.1 (Wear OS)")
            }
            val code = connection.responseCode
            if (code in 200..299) {
                connection.inputStream.use { stream ->
                    parser.parse(stream, feed, breakingKeywords, maxItemsPerFeed)
                }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        fun mergeAndSort(
            articles: List<WatchArticle>,
            limit: Int = 80,
        ): List<WatchArticle> {
            val seen = HashSet<String>()
            val unique = mutableListOf<WatchArticle>()
            val sorted = articles.sortedWith(
                compareByDescending<WatchArticle> { it.isBreaking }
                    .thenByDescending { it.timestamp }
            )
            for (item in sorted) {
                val dedupeKey = item.link.lowercase().trimEnd('/')
                if (seen.add(dedupeKey)) {
                    unique.add(item)
                    if (unique.size >= limit) break
                }
            }
            return unique
        }
    }
}
