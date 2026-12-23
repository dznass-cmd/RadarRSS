package com.dznasscmd.radarrss.wear.data

import androidx.compose.runtime.Immutable
import com.dznasscmd.radarrss.wear.model.WatchFeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.Locale
import java.util.regex.Pattern

@Immutable
sealed interface DiscoveryResult {
    data object Idle : DiscoveryResult
    data object Searching : DiscoveryResult
    data class Found(val feeds: List<WatchFeed>) : DiscoveryResult
    data class Error(val reason: String) : DiscoveryResult
}

/**
 * Discovers RSS/Atom/RDF feeds from either a direct feed URL or a plain website domain.
 * Checks direct XML response first, then HTML `<link rel="alternate">` tags, and finally
 * probes common feed paths (`/feed/`, `/rss.xml`, `/atom.xml`, etc.).
 */
class RssDiscoveryEngine(
    private val connectTimeoutMs: Int = 4_500,
    private val readTimeoutMs: Int = 5_000,
    private val maxHtmlBytes: Int = 180_000,
    private val maxProbedPaths: Int = 5,
) {
    suspend fun discover(rawInput: String): DiscoveryResult = withContext(Dispatchers.IO) {
        val targetUrl = normalizeUserInputUrl(rawInput)
            ?: return@withContext DiscoveryResult.Error("invalid_url")

        // 1. Fetch target URL and check if it is already RSS/Atom/RDF XML.
        val initial = fetchBody(targetUrl)
        if (initial != null) {
            if (isLikelyFeedXml(initial.body, initial.contentType)) {
                val title = extractFeedTitle(initial.body) ?: hostLabel(initial.finalUrl)
                return@withContext DiscoveryResult.Found(listOf(buildFeed(title, initial.finalUrl)))
            }

            // 2. Parse HTML <link rel="alternate" type="application/rss+xml|atom+xml"> tags.
            val alternates = extractAlternateFeedLinks(initial.body, initial.finalUrl)
            if (alternates.isNotEmpty()) {
                return@withContext DiscoveryResult.Found(alternates)
            }
        }

        // 3. Probe common RSS/Atom endpoints for the website origin.
        val origin = extractOrigin(initial?.finalUrl ?: targetUrl)
            ?: return@withContext DiscoveryResult.Error("not_found")
        val discovered = mutableListOf<WatchFeed>()
        val seen = HashSet<String>()
        for (path in COMMON_FEED_PATHS.take(maxProbedPaths)) {
            val candidate = origin + path
            val res = fetchBody(candidate) ?: continue
            if (isLikelyFeedXml(res.body, res.contentType)) {
                val key = res.finalUrl.lowercase(Locale.ROOT).trimEnd('/')
                if (seen.add(key)) {
                    val title = extractFeedTitle(res.body) ?: hostLabel(res.finalUrl)
                    discovered.add(buildFeed(title, res.finalUrl))
                    if (discovered.size >= 3) break
                }
            }
        }

        if (discovered.isNotEmpty()) {
            DiscoveryResult.Found(discovered)
        } else {
            DiscoveryResult.Error("not_found")
        }
    }

    private data class HttpResponse(
        val finalUrl: String,
        val contentType: String,
        val body: String,
    )

    private fun fetchBody(urlString: String): HttpResponse? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            if (url.protocol != "http" && url.protocol != "https") return null
            conn = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                requestMethod = "GET"
                setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, text/html;q=0.9, */*;q=0.8")
                setRequestProperty("User-Agent", "RadarRSS-Wear/0.2.1 (Wear OS)")
            }
            val code = conn.responseCode
            if (code !in 200..299) return null
            val finalUrl = conn.url?.toString() ?: urlString
            val contentType = conn.contentType ?: ""
            val bytes = conn.inputStream.use { stream ->
                val buffer = ByteArray(8192)
                val out = java.io.ByteArrayOutputStream()
                var total = 0
                while (total < maxHtmlBytes) {
                    val read = stream.read(buffer, 0, minOf(buffer.size, maxHtmlBytes - total))
                    if (read <= 0) break
                    out.write(buffer, 0, read)
                    total += read
                }
                out.toByteArray()
            }
            HttpResponse(
                finalUrl = finalUrl,
                contentType = contentType,
                body = String(bytes, Charsets.UTF_8),
            )
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        private val LINK_TAG_REGEX = Pattern.compile("<link\\b[^>]*>", Pattern.CASE_INSENSITIVE)
        private val ATTR_REGEX = Pattern.compile("([a-zA-Z_:][-a-zA-Z0-9_:.]*)\\s*=\\s*([\"'])(.*?)\\2", Pattern.DOTALL)
        private val TITLE_TAG_REGEX = Pattern.compile("<title[^>]*>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?\\s*</title>", Pattern.CASE_INSENSITIVE or Pattern.DOTALL)

        private val COMMON_FEED_PATHS = listOf(
            "/feed/",
            "/rss.xml",
            "/rss",
            "/atom.xml",
            "/feed.xml",
            "/index.xml",
        )

        fun normalizeUserInputUrl(raw: String): String? {
            var trimmed = raw.trim().replace(" ", "")
            if (trimmed.isBlank()) return null
            if (!trimmed.contains("://")) {
                trimmed = "https://$trimmed"
            }
            return try {
                val uri = URI(trimmed)
                val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
                if (scheme != "http" && scheme != "https") return null
                val host = uri.host?.lowercase(Locale.ROOT) ?: return null
                if (!host.contains('.')) return null
                uri.normalize().toString()
            } catch (_: Exception) {
                null
            }
        }

        fun isLikelyFeedXml(body: String, contentType: String = ""): Boolean {
            val ct = contentType.lowercase(Locale.ROOT)
            val head = body.trimStart('\uFEFF', ' ', '\t', '\r', '\n').take(1_200).lowercase(Locale.ROOT)
            val xmlMarker = head.contains("<rss") ||
                head.contains("<feed") ||
                head.contains("<rdf:rdf")
            if (xmlMarker && !head.startsWith("<!doctype html") && !head.startsWith("<html")) {
                return true
            }
            return (ct.contains("rss+xml") || ct.contains("atom+xml")) && xmlMarker
        }

        fun extractAlternateFeedLinks(html: String, baseUrl: String): List<WatchFeed> {
            val out = mutableListOf<WatchFeed>()
            val seen = HashSet<String>()
            val matcher = LINK_TAG_REGEX.matcher(html)
            while (matcher.find()) {
                val tag = matcher.group()
                val attrs = parseAttributes(tag)
                val rel = attrs["rel"]?.lowercase(Locale.ROOT) ?: continue
                if (!rel.contains("alternate")) continue
                val type = attrs["type"]?.lowercase(Locale.ROOT) ?: continue
                if (!type.contains("rss+xml") && !type.contains("atom+xml") && !type.contains("xml")) continue
                val href = attrs["href"]?.trim() ?: continue
                val resolved = resolveUrl(baseUrl, href) ?: continue
                val key = resolved.lowercase(Locale.ROOT).trimEnd('/')
                if (seen.add(key)) {
                    val rawTitle = attrs["title"]?.trim().orEmpty()
                    val cleanTitle = RssXmlParser.cleanText(rawTitle).ifBlank { hostLabel(resolved) }
                    out.add(buildFeed(cleanTitle, resolved))
                    if (out.size >= 5) break
                }
            }
            return out
        }

        fun extractFeedTitle(xml: String): String? {
            val matcher = TITLE_TAG_REGEX.matcher(xml.take(4_000))
            if (!matcher.find()) return null
            val raw = matcher.group(1)?.trim() ?: return null
            return RssXmlParser.cleanText(raw).take(40).ifBlank { null }
        }

        fun buildFeed(title: String, url: String, category: String = "custom", icon: String = "📰"): WatchFeed {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(url.lowercase(Locale.ROOT).trimEnd('/').toByteArray(Charsets.UTF_8))
            val id = "custom_" + digest.take(6).joinToString("") { "%02x".format(it) }
            return WatchFeed(
                id = id,
                title = title.ifBlank { hostLabel(url) },
                url = url,
                category = category,
                icon = icon,
                active = true,
            )
        }

        fun hostLabel(url: String): String {
            return try {
                URI(url).host?.removePrefix("www.") ?: url
            } catch (_: Exception) {
                url
            }
        }

        private fun extractOrigin(url: String): String? {
            return try {
                val uri = URI(url)
                val scheme = uri.scheme ?: return null
                val host = uri.host ?: return null
                val port = if (uri.port > 0) ":${uri.port}" else ""
                "$scheme://$host$port"
            } catch (_: Exception) {
                null
            }
        }

        private fun resolveUrl(baseUrl: String, href: String): String? {
            return try {
                val resolved = URI(baseUrl).resolve(href.replace("&amp;", "&")).normalize().toString()
                if (resolved.startsWith("http://", true) || resolved.startsWith("https://", true)) resolved else null
            } catch (_: Exception) {
                null
            }
        }

        private fun parseAttributes(tag: String): Map<String, String> {
            val map = HashMap<String, String>()
            val matcher = ATTR_REGEX.matcher(tag)
            while (matcher.find()) {
                val key = matcher.group(1)?.lowercase(Locale.ROOT) ?: continue
                val value = matcher.group(3) ?: ""
                map[key] = value
            }
            return map
        }
    }
}
