package com.dznasscmd.radarrss.wear.data

import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchFeed
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.regex.Pattern

/**
 * Lightweight streaming XML parser supporting RSS 2.0, RSS 1.0/RDF, and Atom feeds.
 * Accepts an injectable [XmlPullParser] factory so it can run directly in JVM unit tests.
 */
class RssXmlParser(
    private val parserFactory: () -> XmlPullParser,
) {
    fun parse(
        inputStream: InputStream,
        feed: WatchFeed,
        breakingKeywords: List<String> = emptyList(),
        maxItems: Int = 12,
    ): List<WatchArticle> {
        val text = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parse(text, feed, breakingKeywords, maxItems)
    }

    fun parse(
        rawXml: String,
        feed: WatchFeed,
        breakingKeywords: List<String> = emptyList(),
        maxItems: Int = 12,
    ): List<WatchArticle> {
        val cleanedXml = sanitizeXml(rawXml)
        if (cleanedXml.isBlank()) return emptyList()

        val parser = parserFactory()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(cleanedXml))

        val items = mutableListOf<WatchArticle>()
        var eventType = parser.eventType

        var inEntry = false
        var title = ""
        var link = ""
        var description = ""
        var contentEncoded = ""
        var pubDate = ""
        var author = ""
        var guid = ""
        var imageUrl: String? = null

        fun resetItem() {
            title = ""
            link = ""
            description = ""
            contentEncoded = ""
            pubDate = ""
            author = ""
            guid = ""
            imageUrl = null
        }

        while (eventType != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = localName(parser.name)
                    when {
                        tag == "item" || tag == "entry" -> {
                            inEntry = true
                            resetItem()
                        }
                        inEntry && tag == "title" -> {
                            title = readSafeText(parser)
                        }
                        inEntry && tag == "link" -> {
                            val href = parser.getAttributeValue(null, "href")
                            val rel = parser.getAttributeValue(null, "rel")
                            val textVal = readSafeText(parser)
                            if (!href.isNullOrBlank()) {
                                if (rel == null || rel == "alternate" || link.isBlank()) {
                                    link = href.trim()
                                }
                            } else if (textVal.isNotBlank() && link.isBlank()) {
                                link = textVal.trim()
                            }
                        }
                        inEntry && (tag == "description" || tag == "summary") -> {
                            val textVal = readSafeText(parser)
                            if (description.isBlank() || textVal.length > description.length) {
                                description = textVal
                            }
                        }
                        inEntry && (tag == "encoded" || tag == "content") -> {
                            val textVal = readSafeText(parser)
                            if (textVal.length > contentEncoded.length) {
                                contentEncoded = textVal
                            }
                            val mediaUrl = parser.getAttributeValue(null, "url")
                            val medium = parser.getAttributeValue(null, "medium")
                            val type = parser.getAttributeValue(null, "type") ?: ""
                            if (imageUrl == null && !mediaUrl.isNullOrBlank() &&
                                (medium == "image" || type.startsWith("image/") || looksLikeImage(mediaUrl))
                            ) {
                                imageUrl = normalizeImageUrl(mediaUrl)
                            }
                        }
                        inEntry && tag == "enclosure" -> {
                            val url = parser.getAttributeValue(null, "url")
                            val type = parser.getAttributeValue(null, "type") ?: ""
                            if (imageUrl == null && !url.isNullOrBlank() &&
                                (type.startsWith("image/") || looksLikeImage(url))
                            ) {
                                imageUrl = normalizeImageUrl(url)
                            }
                        }
                        inEntry && tag == "thumbnail" -> {
                            val url = parser.getAttributeValue(null, "url")
                            if (imageUrl == null && !url.isNullOrBlank()) {
                                imageUrl = normalizeImageUrl(url)
                            }
                        }
                        inEntry && (tag == "pubdate" || tag == "published" || tag == "updated" || tag == "date") -> {
                            if (pubDate.isBlank()) {
                                pubDate = readSafeText(parser)
                            }
                        }
                        inEntry && (tag == "author" || tag == "creator") -> {
                            val textVal = readSafeText(parser)
                            if (textVal.isNotBlank() && author.isBlank()) {
                                author = textVal
                            }
                        }
                        inEntry && tag == "name" && author.isBlank() -> {
                            val textVal = readSafeText(parser)
                            if (textVal.isNotBlank()) author = textVal
                        }
                        inEntry && (tag == "guid" || tag == "id") -> {
                            val textVal = readSafeText(parser)
                            if (textVal.isNotBlank()) guid = textVal
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = localName(parser.name)
                    if (inEntry && (tag == "item" || tag == "entry")) {
                        val cleanTitle = cleanText(title)
                        val cleanLink = link.trim()
                        if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                            val rawBody = if (description.isNotBlank()) description else contentEncoded
                            val snippet = cleanText(rawBody).take(420)
                            val finalImage = imageUrl ?: extractFirstImageUrl(rawBody + " " + contentEncoded)
                            val ts = parseTimestamp(pubDate)
                            val id = buildStableId(feed.id, guid.ifBlank { cleanLink })
                            val normalizedKeywords = breakingKeywords
                                .map { it.trim().lowercase(Locale.ROOT) }
                                .filter { it.isNotEmpty() }
                            val isBreaking = normalizedKeywords.any { kw ->
                                cleanTitle.lowercase(Locale.ROOT).contains(kw)
                            }
                            items.add(
                                WatchArticle(
                                    id = id,
                                    title = cleanTitle,
                                    link = cleanLink,
                                    snippet = snippet,
                                    pubDate = pubDate.ifBlank { "" },
                                    timestamp = ts,
                                    sourceId = feed.id,
                                    sourceName = feed.title,
                                    sourceCategory = feed.category,
                                    author = cleanText(author).ifBlank { null },
                                    imageUrl = finalImage,
                                    isBreaking = isBreaking,
                                )
                            )
                        }
                        inEntry = false
                    }
                }
            }
            eventType = parser.next()
        }

        return items
    }

    private fun readSafeText(parser: XmlPullParser): String {
        val sb = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> {
                    sb.append(parser.text ?: "")
                }
                XmlPullParser.START_TAG -> {
                    depth++
                }
                XmlPullParser.END_TAG -> {
                    depth--
                }
                XmlPullParser.END_DOCUMENT -> break
            }
        }
        return sb.toString().trim()
    }

    private fun localName(rawName: String?): String {
        if (rawName.isNullOrBlank()) return ""
        val colon = rawName.indexOf(':')
        val name = if (colon >= 0 && colon + 1 < rawName.length) rawName.substring(colon + 1) else rawName
        return name.lowercase(Locale.ROOT)
    }

    companion object {
        private val HTML_TAG_REGEX = Pattern.compile("<[^>]*>", Pattern.DOTALL)
        private val SCRIPT_STYLE_REGEX = Pattern.compile("<(script|style)[^>]*>.*?</\\1>", Pattern.DOTALL or Pattern.CASE_INSENSITIVE)
        private val WHITESPACE_REGEX = Pattern.compile("\\s+")
        private val IMG_SRC_REGEX = Pattern.compile("<img[^>]+(?:data-src|data-original|data-lazy-src|data-hi-res-src|src)=[\"']([^\"'\\s>]+)[\"']", Pattern.CASE_INSENSITIVE)
        private val IMG_SRCSET_REGEX = Pattern.compile("<(?:img|source)[^>]+srcset=[\"']([^\"'\\s,>]+)", Pattern.CASE_INSENSITIVE)
        private val IMAGE_EXT_REGEX = Pattern.compile("\\.(jpg|jpeg|png|webp|avif|gif)(?:[?#]|$)", Pattern.CASE_INSENSITIVE)
        private val CONTROL_CHARS_REGEX = Regex("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]")
        private val DECIMAL_ENTITY_REGEX = Regex("&#(\\d+);")
        private val HEX_ENTITY_REGEX = Regex("&#x([0-9a-fA-F]+);")

        private val DATE_FORMATS = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "EEE, d MMM yyyy HH:mm:ss Z",
            "dd MMM yyyy HH:mm:ss Z",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
        )

        private val THREAD_LOCAL_FORMATTERS = ThreadLocal.withInitial {
            val utc = TimeZone.getTimeZone("UTC")
            DATE_FORMATS.map { pattern ->
                SimpleDateFormat(pattern, Locale.US).apply { timeZone = utc }
            }
        }

        fun sanitizeXml(raw: String): String =
            raw.trimStart('\uFEFF', ' ', '\t', '\r', '\n')
                .replace(CONTROL_CHARS_REGEX, "")

        fun cleanText(input: String): String {
            if (input.isBlank()) return ""
            val decodedFirst = decodeHtmlEntities(input)
            val withoutScripts = SCRIPT_STYLE_REGEX.matcher(decodedFirst).replaceAll(" ")
            val withoutTags = HTML_TAG_REGEX.matcher(withoutScripts).replaceAll(" ")
            val decodedAgain = decodeHtmlEntities(withoutTags)
            return WHITESPACE_REGEX.matcher(decodedAgain).replaceAll(" ").trim()
        }

        fun decodeHtmlEntities(input: String): String {
            if (input.indexOf('&') < 0) return input
            val basic = input
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&nbsp;", " ")
                .replace("&hellip;", "…")
                .replace("&mdash;", "—")
                .replace("&ndash;", "–")
            if (basic.indexOf("&#") < 0) return basic
            val withDecimal = DECIMAL_ENTITY_REGEX.replace(basic) { match ->
                match.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: match.value
            }
            return HEX_ENTITY_REGEX.replace(withDecimal) { match ->
                match.groupValues[1].toIntOrNull(16)?.toChar()?.toString() ?: match.value
            }
        }

        fun normalizeImageUrl(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            var clean = raw.replace("&amp;", "&").trim()
            if (clean.startsWith("data:", ignoreCase = true)) return null
            if (clean.startsWith("//")) clean = "https:$clean"
            if (!clean.startsWith("http://", ignoreCase = true) &&
                !clean.startsWith("https://", ignoreCase = true)
            ) return null
            if (clean.contains("pixel", ignoreCase = true) ||
                clean.contains("tracker", ignoreCase = true) ||
                clean.contains("1x1", ignoreCase = true)
            ) return null
            return clean
        }

        fun extractFirstImageUrl(html: String): String? {
            if (html.isBlank()) return null
            val decoded = decodeHtmlEntities(html)
            val srcMatcher = IMG_SRC_REGEX.matcher(decoded)
            while (srcMatcher.find()) {
                val url = normalizeImageUrl(srcMatcher.group(1))
                if (url != null) return url
            }
            val srcsetMatcher = IMG_SRCSET_REGEX.matcher(decoded)
            while (srcsetMatcher.find()) {
                val url = normalizeImageUrl(srcsetMatcher.group(1))
                if (url != null) return url
            }
            return null
        }

        fun looksLikeImage(url: String): Boolean = IMAGE_EXT_REGEX.matcher(url).find()

        fun parseTimestamp(raw: String?): Long {
            if (raw.isNullOrBlank()) return 0L
            val candidate = raw.trim()
            val formatters = THREAD_LOCAL_FORMATTERS.get() ?: return 0L
            for (fmt in formatters) {
                try {
                    val parsed = fmt.parse(candidate)
                    if (parsed != null) return parsed.time
                } catch (_: Exception) {
                    // Try next pattern
                }
            }
            return 0L
        }

        fun buildStableId(sourceId: String, rawKey: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest("$sourceId|$rawKey".toByteArray(Charsets.UTF_8))
            return digest.take(8).joinToString("") { "%02x".format(it) }
        }
    }
}
