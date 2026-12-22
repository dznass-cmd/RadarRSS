package com.dznasscmd.radarrss.wear.model

import androidx.compose.runtime.Immutable

/**
 * Mirrors RadarRSS's core feed, article, and settings types from `src/types.ts`
 * so the Galaxy Watch 7 app stays aligned with the phone/desktop apps.
 */
enum class FeedCategory(val key: String) {
    ALL("all"),
    BOOKMARKS("bookmarks"),
    TECH("tech"),
    BRAZIL("brazil"),
    WORLD("world"),
    FINANCE("finance"),
    AI("ai"),
    SPORTS("sports"),
    ENTERTAINMENT("entertainment"),
    CUSTOM("custom");

    companion object {
        fun fromKey(key: String?): FeedCategory {
            if (key.isNullOrBlank()) return CUSTOM
            return entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: CUSTOM
        }
    }
}

enum class AccentOption(val key: String, val hex: Long) {
    ORANGE("orange", 0xFFF97316),
    EMERALD("emerald", 0xFF10B981),
    CYAN("cyan", 0xFF06B6D4),
    PURPLE("purple", 0xFFA855F7),
    RED("red", 0xFFEF4444),
    AMBER("amber", 0xFFF59E0B),
    BLUE("blue", 0xFF3B82F6),
    PINK("pink", 0xFFEC4899);

    companion object {
        fun fromKey(key: String?): AccentOption =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: ORANGE
    }
}

enum class SyncOrigin(val key: String) {
    STANDALONE("standalone"),
    PHONE("phone"),
    HYBRID("hybrid");

    companion object {
        fun fromKey(key: String?): SyncOrigin =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: STANDALONE
    }
}

@Immutable
data class WatchFeed(
    val id: String,
    val title: String,
    val url: String,
    val category: String = "custom",
    val icon: String = "",
    val active: Boolean = true,
)

@Immutable
data class WatchArticle(
    val id: String,
    val title: String,
    val link: String,
    val snippet: String,
    val pubDate: String,
    val timestamp: Long,
    val sourceId: String,
    val sourceName: String,
    val sourceCategory: String,
    val author: String? = null,
    val imageUrl: String? = null,
    val isBreaking: Boolean = false,
)

@Immutable
data class WatchSettings(
    val accentColor: AccentOption = AccentOption.ORANGE,
    val breakingKeywords: List<String> = listOf("urgente", "breaking", "plantão", "agora", "alert"),
    val languageOverride: String? = null, // null = system, "pt" = pt-BR, "en" = English
    val showImages: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val notifyAllHeadlines: Boolean = false,
)

@Immutable
data class WatchUiState(
    val articles: List<WatchArticle> = emptyList(),
    val feeds: List<WatchFeed> = emptyList(),
    val readIds: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val selectedCategory: FeedCategory = FeedCategory.ALL,
    val unreadOnly: Boolean = false,
    val settings: WatchSettings = WatchSettings(),
    val isLoading: Boolean = false,
    val isSyncingPhone: Boolean = false,
    val phoneConnected: Boolean = false,
    val phoneNodeName: String? = null,
    val syncOrigin: SyncOrigin = SyncOrigin.STANDALONE,
    val lastUpdatedAt: Long = 0L,
    val errorMessage: String? = null,
)
