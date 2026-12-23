package com.dznasscmd.radarrss.wear.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dznasscmd.radarrss.wear.RadarWearApp
import com.dznasscmd.radarrss.wear.model.AccentOption
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.sync.WearDataListenerService
import com.dznasscmd.radarrss.wear.tile.WatchSurfaceUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Keeps all SharedPreferences JSON parsing, persistence, RSS networking, and
 * Tile/Complication IPC off the main thread so Galaxy Watch 7 UI frames stay smooth.
 */
class RadarWearViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RadarWearApp
    private val cache = app.cacheStore
    private val fetcher = app.rssFetcher
    private val phoneSync = app.phoneSyncManager
    private val discoveryEngine = com.dznasscmd.radarrss.wear.data.RssDiscoveryEngine()

    private val _uiState = MutableStateFlow(WatchUiState(isLoading = true))
    val uiState: StateFlow<WatchUiState> = _uiState.asStateFlow()

    private val _discoveryState = MutableStateFlow<com.dznasscmd.radarrss.wear.data.DiscoveryResult>(
        com.dznasscmd.radarrss.wear.data.DiscoveryResult.Idle
    )
    val discoveryState: StateFlow<com.dznasscmd.radarrss.wear.data.DiscoveryResult> = _discoveryState.asStateFlow()

    private var surfaceUpdateJob: Job? = null

    init {
        viewModelScope.launch {
            // Load cached JSON off the main thread for faster, jank-free cold launch.
            val initial = loadSnapshotFromCache()
            _uiState.value = initial.copy(isLoading = initial.articles.isEmpty())

            refreshPhoneStatus()
            val staleMs = 15 * 60 * 1000L
            val age = System.currentTimeMillis() - initial.lastUpdatedAt
            if (initial.articles.isEmpty() || age > staleMs) {
                refreshAll()
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }

        viewModelScope.launch {
            WearDataListenerService.syncEvents.collect {
                reloadFromCache()
            }
        }
    }

    private suspend fun loadSnapshotFromCache(): WatchUiState = withContext(Dispatchers.IO) {
        WatchUiState(
            articles = cache.loadArticles(),
            feeds = cache.loadFeeds(),
            readIds = cache.loadReadIds(),
            bookmarkedIds = cache.loadBookmarkedIds(),
            settings = cache.loadSettings(),
            syncOrigin = cache.loadSyncOrigin(),
            lastUpdatedAt = cache.loadLastUpdatedAt(),
        )
    }

    fun reloadFromCache() {
        viewModelScope.launch {
            val fresh = loadSnapshotFromCache()
            _uiState.update { state ->
                state.copy(
                    articles = fresh.articles,
                    feeds = fresh.feeds,
                    readIds = fresh.readIds,
                    bookmarkedIds = fresh.bookmarkedIds,
                    settings = fresh.settings,
                    syncOrigin = fresh.syncOrigin,
                    lastUpdatedAt = fresh.lastUpdatedAt,
                )
            }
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
        if (_uiState.value.isLoading && _uiState.value.articles.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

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

            val currentFeeds = withContext(Dispatchers.IO) { cache.loadFeeds() }
            val settings = _uiState.value.settings
            val result = fetcher.fetchFeeds(currentFeeds, settings.breakingKeywords)
            if (result.articles.isNotEmpty()) {
                val origin = if (requestedPhone) SyncOrigin.HYBRID else SyncOrigin.STANDALONE
                val now = System.currentTimeMillis()
                withContext(Dispatchers.IO) {
                    cache.saveArticles(result.articles, origin, now)
                }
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
                scheduleSurfaceRefresh()
                viewModelScope.launch(Dispatchers.IO) {
                    com.dznasscmd.radarrss.wear.notifications.WatchNotificationHelper
                        .notifyIfEligible(getApplication(), result.articles)
                }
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
        var updatedIds: Set<String>? = null
        _uiState.update { state ->
            val alreadyMatches = if (read) state.readIds.contains(articleId) else !state.readIds.contains(articleId)
            if (alreadyMatches) return@update state
            val updated = if (read) state.readIds + articleId else state.readIds - articleId
            updatedIds = updated
            state.copy(readIds = updated)
        }
        val toPersist = updatedIds ?: return
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveReadIds(toPersist)
        }
        scheduleSurfaceRefresh()
    }

    fun toggleBookmark(articleId: String) {
        var isNowBookmarked = false
        var updatedIds: Set<String> = emptySet()
        _uiState.update { state ->
            isNowBookmarked = !state.bookmarkedIds.contains(articleId)
            val updated = if (isNowBookmarked) state.bookmarkedIds + articleId else state.bookmarkedIds - articleId
            updatedIds = updated
            state.copy(bookmarkedIds = updated)
        }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveBookmarkedIds(updatedIds)
            phoneSync.notifyBookmarkToggle(articleId, isNowBookmarked)
        }
    }

    fun openArticleOnPhone(article: WatchArticle): Boolean =
        phoneSync.openArticleOnPhone(article.link)

    fun setAccentColor(option: AccentOption) {
        val updated = _uiState.value.settings.copy(accentColor = option)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveSettings(updated)
        }
        scheduleSurfaceRefresh()
    }

    fun setLanguageOverride(lang: String?) {
        val normalized = lang?.takeIf { it == "pt" || it == "en" }
        val updated = _uiState.value.settings.copy(languageOverride = normalized)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveSettings(updated)
        }
    }

    fun setShowImages(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(showImages = enabled)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveSettings(updated)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(notificationsEnabled = enabled)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveSettings(updated)
            if (enabled) {
                com.dznasscmd.radarrss.wear.notifications.WatchNotificationHelper
                    .ensureChannel(getApplication(), updated)
                com.dznasscmd.radarrss.wear.notifications.FeedRefreshWorker
                    .schedule(getApplication())
            } else {
                com.dznasscmd.radarrss.wear.notifications.FeedRefreshWorker
                    .cancel(getApplication())
            }
        }
    }

    fun setNotifyAllHeadlines(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(notifyAllHeadlines = enabled)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveSettings(updated)
        }
    }

    fun discoverFeeds(rawInput: String) {
        viewModelScope.launch {
            _discoveryState.value = com.dznasscmd.radarrss.wear.data.DiscoveryResult.Searching
            _discoveryState.value = discoveryEngine.discover(rawInput)
        }
    }

    fun clearDiscovery() {
        _discoveryState.value = com.dznasscmd.radarrss.wear.data.DiscoveryResult.Idle
    }

    fun addFeed(feed: com.dznasscmd.radarrss.wear.model.WatchFeed) {
        val targetUrl = feed.url.lowercase().trimEnd('/')
        var updatedList: List<com.dznasscmd.radarrss.wear.model.WatchFeed> = emptyList()
        _uiState.update { state ->
            val existingIndex = state.feeds.indexOfFirst { it.url.lowercase().trimEnd('/') == targetUrl }
            updatedList = if (existingIndex >= 0) {
                state.feeds.mapIndexed { idx, f -> if (idx == existingIndex) f.copy(active = true) else f }
            } else {
                listOf(feed.copy(active = true)) + state.feeds
            }
            state.copy(feeds = updatedList)
        }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveFeeds(updatedList)
            val fetched = fetcher.fetchFeeds(listOf(feed.copy(active = true)), _uiState.value.settings.breakingKeywords)
            if (fetched.articles.isNotEmpty()) {
                val merged = com.dznasscmd.radarrss.wear.data.RssFetcher.mergeAndSort(
                    fetched.articles + _uiState.value.articles
                )
                cache.saveArticles(merged, SyncOrigin.STANDALONE)
                _uiState.update { it.copy(articles = merged, lastUpdatedAt = System.currentTimeMillis()) }
                scheduleSurfaceRefresh()
            }
        }
    }

    fun toggleFeedActive(feedId: String) {
        var updatedList: List<com.dznasscmd.radarrss.wear.model.WatchFeed> = emptyList()
        _uiState.update { state ->
            updatedList = state.feeds.map { if (it.id == feedId) it.copy(active = !it.active) else it }
            state.copy(feeds = updatedList)
        }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveFeeds(updatedList)
        }
    }

    fun removeFeed(feedId: String) {
        var updatedList: List<com.dznasscmd.radarrss.wear.model.WatchFeed> = emptyList()
        _uiState.update { state ->
            updatedList = state.feeds.filterNot { it.id == feedId }
            state.copy(feeds = updatedList)
        }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveFeeds(updatedList)
        }
    }

    fun restoreDefaultFeeds() {
        val defaults = com.dznasscmd.radarrss.wear.data.DefaultFeeds.list
        _uiState.update { it.copy(feeds = defaults) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveFeeds(defaults)
        }
    }

    fun clearReadHistory() {
        _uiState.update { it.copy(readIds = emptySet()) }
        viewModelScope.launch(Dispatchers.IO) {
            cache.saveReadIds(emptySet())
        }
        scheduleSurfaceRefresh()
    }

    private fun scheduleSurfaceRefresh() {
        // Coalesce rapid taps off the UI thread so Tile/Complication IPC never causes scroll or nav jank.
        surfaceUpdateJob?.cancel()
        surfaceUpdateJob = viewModelScope.launch(Dispatchers.IO) {
            delay(1_500L)
            WatchSurfaceUpdater.requestAll(getApplication())
        }
    }
}
