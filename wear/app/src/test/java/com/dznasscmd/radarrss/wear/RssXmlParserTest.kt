package com.dznasscmd.radarrss.wear

import com.dznasscmd.radarrss.wear.data.RssFetcher
import com.dznasscmd.radarrss.wear.data.RssXmlParser
import com.dznasscmd.radarrss.wear.model.WatchFeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kxml2.io.KXmlParser

class RssXmlParserTest {
    private val parser = RssXmlParser { KXmlParser() }
    private val sampleFeed = WatchFeed(
        id = "tecnoblog",
        title = "Tecnoblog",
        url = "https://tecnoblog.net/feed/",
        category = "tech",
    )

    @Test
    fun parsesRss2WithHtmlCleanupAndBreakingDetection() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:dc="http://purl.org/dc/elements/1.1/">
              <channel>
                <title>Tecnoblog</title>
                <item>
                  <title><![CDATA[URGENTE: Galaxy Watch 7 recebe atualização]]></title>
                  <link>https://tecnoblog.net/noticias/galaxy-watch-7</link>
                  <description><![CDATA[<p>Samsung libera novidade com <b>Wear OS</b> &amp; mais.</p><img src="https://cdn.example.com/watch7.jpg" />]]></description>
                  <pubDate>Mon, 21 Dec 2026 18:00:00 +0000</pubDate>
                  <dc:creator>Redação</dc:creator>
                  <guid>tb-123</guid>
                </item>
                <item>
                  <title>Review completo do relógio</title>
                  <link>https://tecnoblog.net/testes/watch-review</link>
                  <description>Resumo simples sem HTML.</description>
                  <pubDate>Mon, 21 Dec 2026 12:00:00 +0000</pubDate>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val items = parser.parse(xml, sampleFeed, breakingKeywords = listOf("urgente"))
        assertEquals(2, items.size)

        val first = items[0]
        assertEquals("URGENTE: Galaxy Watch 7 recebe atualização", first.title)
        assertEquals("https://tecnoblog.net/noticias/galaxy-watch-7", first.link)
        assertEquals("Samsung libera novidade com Wear OS & mais.", first.snippet)
        assertEquals("https://cdn.example.com/watch7.jpg", first.imageUrl)
        assertEquals("Redação", first.author)
        assertTrue(first.isBreaking)
        assertTrue(first.timestamp > 0L)

        val second = items[1]
        assertFalse(second.isBreaking)
        assertEquals("tecnoblog", second.sourceId)
        assertEquals("tech", second.sourceCategory)
    }

    @Test
    fun parsesAtomFeedWithHrefAlternateLink() {
        val atom = """
            <?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>The Verge</title>
              <entry>
                <title>Wear OS 5 battery tips</title>
                <link rel="alternate" href="https://www.theverge.com/2026/12/wear-os-5" />
                <id>tag:theverge.com,2026:1</id>
                <updated>2026-12-21T15:30:00Z</updated>
                <author><name>Alex</name></author>
                <summary>Simple ways to extend Galaxy Watch 7 battery life.</summary>
              </entry>
            </feed>
        """.trimIndent()

        val feed = WatchFeed("theverge", "The Verge", "https://www.theverge.com/rss/index.xml", "tech")
        val items = parser.parse(atom, feed)
        assertEquals(1, items.size)
        assertEquals("Wear OS 5 battery tips", items[0].title)
        assertEquals("https://www.theverge.com/2026/12/wear-os-5", items[0].link)
        assertEquals("Alex", items[0].author)
        assertNotNull(items[0].timestamp)
        assertTrue(items[0].timestamp > 0L)
    }

    @Test
    fun deduplicatesAndPrioritizesBreakingNews() {
        val xml = """
            <rss version="2.0"><channel>
              <item>
                <title>Regular story</title>
                <link>https://example.com/regular</link>
                <pubDate>Mon, 21 Dec 2026 20:00:00 +0000</pubDate>
              </item>
              <item>
                <title>Breaking alert</title>
                <link>https://example.com/breaking/</link>
                <pubDate>Mon, 21 Dec 2026 10:00:00 +0000</pubDate>
              </item>
              <item>
                <title>Duplicate regular</title>
                <link>https://example.com/regular/</link>
                <pubDate>Mon, 21 Dec 2026 20:00:00 +0000</pubDate>
              </item>
            </channel></rss>
        """.trimIndent()

        val parsed = parser.parse(xml, sampleFeed, breakingKeywords = listOf("breaking"))
        val merged = RssFetcher.mergeAndSort(parsed)
        assertEquals(2, merged.size)
        assertEquals("Breaking alert", merged[0].title)
        assertEquals("Regular story", merged[1].title)
    }

    @Test
    fun extractsLazyLoadedAndProtocolRelativeImagesWhileSkippingPixels() {
        val xml = """
            <rss version="2.0"><channel>
              <item>
                <title>Lazy image test</title>
                <link>https://example.com/lazy</link>
                <description><![CDATA[<img src="https://ads.example.com/pixel-1x1.gif"/><img data-src="//cdn.example.com/hero.webp?w=600" />]]></description>
              </item>
            </channel></rss>
        """.trimIndent()

        val items = parser.parse(xml, sampleFeed)
        assertEquals(1, items.size)
        assertEquals("https://cdn.example.com/hero.webp?w=600", items[0].imageUrl)
    }
}
