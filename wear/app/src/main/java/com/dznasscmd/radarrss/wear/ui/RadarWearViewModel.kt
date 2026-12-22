package com.dznasscmd.radarrss.wear.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.wear.tiles.TileService
import com.dznasscmd.radarrss.wear.RadarWearApp
import com.dznasscmd.radarrss.wear.model.AccentOption
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.sync.WearDataListenerService
import com.dznasscmd.radarrss.wear.tile.RadarTileService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RadarWearViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RadarWearApp
    private val cache = app.cacheStore
    private val fetcher = app.rssFetcher
    private val phoneSync = app.phoneSyncManager

    private val _uiState = MutableStateFlow(
        WatchUiState(
            articles = cache.loadArticles(),
            feeds = cache.loadFeeds(),
            readIds = cache.loadReadIds(),
            bookmarkedIds = cache.loadBookmarkedIds(),
            settings = cache.loadSettings(),
            syncOrigin = cache.loadSyncOrigin(),
            lastUpdatedAt = cache.loadLastUpdatedAt(),
        )
    )
    val uiState: StateFlow<WatchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            WearDataListenerService.syncEvents.collect {
                reloadFromCache()
            }
        }
        viewModelScope.launch {
            refreshPhoneStatus()
            val staleMs = 10 * 60 * 1000L
            val age = System.currentTimeMillis() - _uiState.value.lastUpdatedAt
            if (_uiState.value.articles.isEmpty() || age > staleMs) {
                refreshAll()
            }
        }
    }

    fun reloadFromCache() {
        _uiState.update { state ->
            state.copy(
                articles = cache.loadArticles(),
                feeds = cache.loadFeeds(),
                readIds = cache.loadReadIds(),
                bookmarkedIds = cache.loadBookmarkedIds(),
                settings = cache.loadSettings(),
                syncOrigin = cache.loadSyncOrigin(),
                lastUpdatedAt = cache.loadLastUpdatedAt(),
            )
        }
    }

    fun refreshPhoneStatus() {
        viewModelScope.launch {
            val status = phoneSync.checkPhoneStatus()
            _uiState.update {
                it.copy(
                    phoneConnected = status.connected,
                    phoneNodeName = status.nodeName,
                )
            }
        }
    }

    fun refreshAll() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // 1. Ping phone in parallel style so synced phone updates arrive if available.
            val phoneStatus = phoneSync.checkPhoneStatus()
            val requestedPhone = if (phoneStatus.connected) {
                phoneSync.requestSyncFromPhone()
            } else {
                false
            }
            _uiState.update {
                it.copy(
                    phoneConnected = phoneStatus.connected,
                    phoneNodeName = phoneStatus.nodeName,
                )
            }

            // 2. Always fetch standalone RSS feeds directly as primary/fallback hybrid source.
            val currentFeeds = cache.loadFeeds()
            val settings = _uiState.value.settings
            val result = fetcher.fetchFeeds(currentFeeds, settings.breakingKeywords)
            if (result.articles.isNotEmpty()) {
                val origin = if (requestedPhone) SyncOrigin.HYBRID else SyncOrigin.STANDALONE
                val now = System.currentTimeMillis()
                cache.saveArticles(result.articles, origin, now)
                _uiState.update {
                    it.copy(
                        articles = result.articles,
                        feeds = currentFeeds,
                        syncOrigin = origin,
                        lastUpdatedAt = now,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
                requestTileRefresh()
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (it.articles.isEmpty()) "fetch_failed" else null,
                    )
                }
            }
        }
    }

    fun syncWithPhoneNow() {
        if (_uiState.value.isSyncingPhone) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingPhone = true) }
            val status = phoneSync.checkPhoneStatus()
            val sent = if (status.connected) phoneSync.requestSyncFromPhone() else false
            _uiState.update {
                it.copy(
                    isSyncingPhone = false,
                    phoneConnected = status.connected,
                    phoneNodeName = status.nodeName,
                    errorMessage = if (!sent && !status.connected) "phone_offline" else null,
                )
            }
        }
    }

    fun selectCategory(category: FeedCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleUnreadOnly() {
        _uiState.update { it.copy(unreadOnly = !it.unreadOnly) }
    }

    fun markRead(articleId: String, read: Boolean = true) {
        _uiState.update { state ->
            val updated = if (read) state.readIds + articleId else state.readIds - articleId
            cache.saveReadIds(updated)
            state.copy(readIds = updated)
        }
        requestTileRefresh()
    }

    fun toggleBookmark(articleId: String) {
        var isNowBookmarked = false
        _uiState.update { state ->
            isNowBookmarked = !state.bookmarkedIds.contains(articleId)
            val updated = if (isNowBookmarked) state.bookmarkedIds + articleId else state.bookmarkedIds - articleId
            cache.saveBookmarkedIds(updated)
            state.copy(bookmarkedIds = updated)
        }
        viewModelScope.launch {
            phoneSync.notifyBookmarkToggle(articleId, isNowBookmarked)
        }
    }

    fun openArticleOnPhone(article: WatchArticle): Boolean =
        phoneSync.openArticleOnPhone(article.link)

    fun setAccentColor(option: AccentOption) {
        val updated = _uiState.value.settings.copy(accentColor = option)
        cache.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
        requestTileRefresh()
    }

    fun setLanguageOverride(lang: String?) {
        val normalized = lang?.takeIf { it == "pt" || it == "en" }
        val updated = _uiState.value.settings.copy(languageOverride = normalized)
        cache.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun clearReadHistory() {
        cache.saveReadIds(emptySet())
        _uiState.update { it.copy(readIds = emptySet()) }
        requestTileRefresh()
    }

    fun filteredArticles(state: WatchUiState = _uiState.value): List<WatchArticle> {
        return state.articles.filter { article ->
            val matchesCategory = when (state.selectedCategory) {
                FeedCategory.ALL -> true
                FeedCategory.BOOKMARKS -> state.bookmarkedIds.contains(article.id)
                else -> article.sourceCategory.equals(state.selectedCategory.key, ignoreCase = true)
            }
            val matchesRead = if (state.unreadOnly) !state.readIds.contains(article.id) else true
            matchesCategory && matchesRead
        }
    }

    fun findArticleById(articleId: String): WatchArticle? =
        _uiState.value.articles.firstOrNull { it.id == articleId }

    private fun requestTileRefresh() {
        com.dznasscmd.radarrss.wear.tile.WatchSurfaceUpdater.requestAll(getApplication())
    }
}
