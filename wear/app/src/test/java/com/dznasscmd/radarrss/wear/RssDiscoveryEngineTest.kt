package com.dznasscmd.radarrss.wear

import com.dznasscmd.radarrss.wear.data.FeedCatalog
import com.dznasscmd.radarrss.wear.data.RssDiscoveryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RssDiscoveryEngineTest {

    @Test
    fun normalizesValidInputsAndRejectsUnsafeSchemes() {
        assertEquals("https://tecnoblog.net", RssDiscoveryEngine.normalizeUserInputUrl("tecnoblog.net"))
        assertEquals("https://olhardigital.com.br/feed/", RssDiscoveryEngine.normalizeUserInputUrl("  https://olhardigital.com.br/feed/  "))
        assertEquals("http://example.com/rss.xml", RssDiscoveryEngine.normalizeUserInputUrl("http://example.com/rss.xml"))
        assertNull(RssDiscoveryEngine.normalizeUserInputUrl("file:///etc/passwd"))
        assertNull(RssDiscoveryEngine.normalizeUserInputUrl("javascript:alert(1)"))
        assertNull(RssDiscoveryEngine.normalizeUserInputUrl("notadomain"))
        assertNull(RssDiscoveryEngine.normalizeUserInputUrl("   "))
    }

    @Test
    fun detectsFeedXmlAndRejectsHtmlDocuments() {
        assertTrue(RssDiscoveryEngine.isLikelyFeedXml("<?xml version='1.0'?><rss version='2.0'><channel></channel></rss>"))
        assertTrue(RssDiscoveryEngine.isLikelyFeedXml("<feed xmlns='http://www.w3.org/2005/Atom'><title>X</title></feed>"))
        assertTrue(RssDiscoveryEngine.isLikelyFeedXml("<rdf:RDF xmlns:rdf='http://www.w3.org/1999/02/22-rdf-syntax-ns#'></rdf:RDF>"))
        assertFalse(RssDiscoveryEngine.isLikelyFeedXml("<!doctype html><html><head><title>Home</title></head></html>", "text/html"))
    }

    @Test
    fun extractsAndDeduplicatesAlternateFeedLinksFromHtml() {
        val html = """
            <html>
              <head>
                <link rel="stylesheet" href="/app.css" />
                <link rel="alternate" type="application/rss+xml" title="Blog RSS &amp; News" href="/feed/" />
                <link rel="alternate" type="application/atom+xml" title="Atom Feed" href="https://example.com/atom.xml" />
                <link rel="alternate" type="application/rss+xml" title="Duplicate" href="https://example.com/feed/" />
              </head>
            </html>
        """.trimIndent()

        val found = RssDiscoveryEngine.extractAlternateFeedLinks(html, "https://example.com/articles/1")
        assertEquals(2, found.size)
        assertEquals("Blog RSS & News", found[0].title)
        assertEquals("https://example.com/feed/", found[0].url)
        assertEquals("Atom Feed", found[1].title)
        assertEquals("https://example.com/atom.xml", found[1].url)
    }

    @Test
    fun extractsFeedTitleFromCdataAndPlainXml() {
        val rss = "<rss><channel><title><![CDATA[Tecnoblog &amp; CIA]]></title></channel></rss>"
        assertEquals("Tecnoblog & CIA", RssDiscoveryEngine.extractFeedTitle(rss))
        assertEquals("The Verge", RssDiscoveryEngine.extractFeedTitle("<feed><title>The Verge</title></feed>"))
    }

    @Test
    fun catalogEntriesHaveUniqueHttpsUrls() {
        val urls = FeedCatalog.items.map { it.url.lowercase().trimEnd('/') }
        assertEquals(urls.size, urls.toSet().size)
        assertTrue(FeedCatalog.items.all { it.url.startsWith("https://") })
    }
}
