package com.dznasscmd.radarrss.wear

import com.dznasscmd.radarrss.wear.model.AccentOption
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchFeed
import com.dznasscmd.radarrss.wear.model.WatchSettings
import com.dznasscmd.radarrss.wear.sync.DataLayerContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataLayerContractTest {

    @Test
    fun roundTripsFeedsJson() {
        val feeds = listOf(
            WatchFeed("techcrunch", "TechCrunch", "https://techcrunch.com/feed/", "tech", "🔥", true),
            WatchFeed("bbc_brasil", "BBC Brasil", "https://feeds.bbci.co.uk/portuguese/rss.xml", "brazil", "🌐", false),
        )
        val encoded = DataLayerContract.encodeFeeds(feeds)
        val decoded = DataLayerContract.decodeFeeds(encoded)
        assertEquals(feeds, decoded)
    }

    @Test
    fun roundTripsArticlesJsonAndSupportsContentSnippetAlias() {
        val articles = listOf(
            WatchArticle(
                id = "abc123",
                title = "Notícia teste",
                link = "https://example.com/news",
                snippet = "Resumo da notícia.",
                pubDate = "Mon, 21 Dec 2026 18:00:00 +0000",
                timestamp = 1_766_340_000_000L,
                sourceId = "cnn_brasil",
                sourceName = "CNN Brasil",
                sourceCategory = "brazil",
                author = null,
                imageUrl = "https://example.com/img.jpg",
                isBreaking = true,
            )
        )
        val decoded = DataLayerContract.decodeArticles(DataLayerContract.encodeArticles(articles))
        assertEquals(articles, decoded)
        assertNull(decoded[0].author)

        // Verify compatibility with RadarRSS phone/web field name "contentSnippet"
        val webShape = """[{"id":"w1","title":"Web Sync","link":"https://example.com/w","contentSnippet":"From phone","sourceName":"Radar"}]"""
        val fromWeb = DataLayerContract.decodeArticles(webShape)
        assertEquals(1, fromWeb.size)
        assertEquals("From phone", fromWeb[0].snippet)
    }

    @Test
    fun roundTripsSettingsAndStringSets() {
        val settings = WatchSettings(
            accentColor = AccentOption.CYAN,
            breakingKeywords = listOf("urgente", "breaking"),
            languageOverride = "pt",
            showImages = false,
            notificationsEnabled = true,
            notifyAllHeadlines = true,
        )
        val decoded = DataLayerContract.decodeSettings(DataLayerContract.encodeSettings(settings))
        assertEquals(settings, decoded)

        val ids = linkedSetOf("id1", "id2", "id3")
        val decodedIds = DataLayerContract.decodeStringSet(DataLayerContract.encodeStringSet(ids))
        assertEquals(ids, decodedIds)
        assertTrue(decodedIds.contains("id2"))
    }
}
