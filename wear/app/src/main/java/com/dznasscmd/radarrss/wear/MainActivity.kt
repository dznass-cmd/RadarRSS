package com.dznasscmd.radarrss.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.ui.RadarWearViewModel
import com.dznasscmd.radarrss.wear.ui.localizedContext
import com.dznasscmd.radarrss.wear.ui.screens.ArticleScreen
import com.dznasscmd.radarrss.wear.ui.screens.CategoriesScreen
import com.dznasscmd.radarrss.wear.ui.screens.DiscoverFeedsScreen
import com.dznasscmd.radarrss.wear.ui.screens.HomeScreen
import com.dznasscmd.radarrss.wear.ui.screens.SettingsScreen
import com.dznasscmd.radarrss.wear.ui.theme.RadarWearTheme
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: RadarWearViewModel by viewModels()
    private val deepLinkArticleId = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsState()
            val discoveryState by viewModel.discoveryState.collectAsState()
            val pendingArticleId by deepLinkArticleId.collectAsState()
            val baseContext = LocalContext.current
            val effectiveContext = remember(baseContext, state.settings.languageOverride) {
                localizedContext(baseContext, state.settings.languageOverride)
            }
            val isPortuguese = remember(effectiveContext) {
                val locale = effectiveContext.resources.configuration.locales[0] ?: Locale.getDefault()
                locale.language.equals("pt", ignoreCase = true)
            }

            // Memoize filtered list so loading/phone-status updates do not re-filter articles every frame.
            val filteredArticles = remember(
                state.articles,
                state.selectedCategory,
                state.unreadOnly,
                state.bookmarkedIds,
                state.readIds,
            ) {
                state.articles.filter { article ->
                    val matchesCategory = when (state.selectedCategory) {
                        FeedCategory.ALL -> true
                        FeedCategory.BOOKMARKS -> state.bookmarkedIds.contains(article.id)
                        else -> article.sourceCategory.equals(state.selectedCategory.key, ignoreCase = true)
                    }
                    val matchesRead = if (state.unreadOnly) !state.readIds.contains(article.id) else true
                    matchesCategory && matchesRead
                }
            }

            CompositionLocalProvider(
                LocalContext provides effectiveContext,
                LocalConfiguration provides effectiveContext.resources.configuration,
            ) {
                RadarWearTheme(accentOption = state.settings.accentColor) {
                    val navController = rememberSwipeDismissableNavController()

                    val onArticleClick = remember(navController) {
                        { article: WatchArticle ->
                            viewModel.markRead(article.id, true)
                            navController.navigate("article/${article.id}")
                        }
                    }
                    val onCategoriesClick = remember(navController) {
                        { navController.navigate("categories") }
                    }
                    val onDiscoverClick = remember(navController) {
                        { navController.navigate("discover") }
                    }
                    val onSettingsClick = remember(navController) {
                        { navController.navigate("settings") }
                    }
                    val onRefreshClick = remember {
                        { viewModel.refreshAll() }
                    }

                    // Deep-link straight into an article when tapped from the Wear OS Tile
                    LaunchedEffect(pendingArticleId) {
                        val id = pendingArticleId
                        if (!id.isNullOrBlank()) {
                            viewModel.reloadFromCache()
                            navController.navigate("article/$id") {
                                launchSingleTop = true
                            }
                            deepLinkArticleId.value = null
                        }
                    }

                    SwipeDismissableNavHost(
                        navController = navController,
                        startDestination = "home",
                    ) {
                        composable("home") {
                            HomeScreen(
                                state = state,
                                filteredArticles = filteredArticles,
                                isPortuguese = isPortuguese,
                                onArticleClick = onArticleClick,
                                onCategoriesClick = onCategoriesClick,
                                onSettingsClick = onSettingsClick,
                                onRefreshClick = onRefreshClick,
                            )
                        }

                        composable("categories") {
                            CategoriesScreen(
                                state = state,
                                onSelectCategory = remember(navController) {
                                    { category: FeedCategory ->
                                        viewModel.selectCategory(category)
                                        navController.popBackStack()
                                    }
                                },
                                onToggleUnreadOnly = remember { { viewModel.toggleUnreadOnly() } },
                                onOpenDiscover = onDiscoverClick,
                            )
                        }

                        composable("discover") {
                            DiscoverFeedsScreen(
                                state = state,
                                discoveryState = discoveryState,
                                onDiscoverUrl = remember { { input -> viewModel.discoverFeeds(input) } },
                                onClearDiscovery = remember { { viewModel.clearDiscovery() } },
                                onAddFeed = remember { { feed -> viewModel.addFeed(feed) } },
                                onToggleFeedActive = remember { { id -> viewModel.toggleFeedActive(id) } },
                                onRemoveFeed = remember { { id -> viewModel.removeFeed(id) } },
                                onRestoreDefaults = remember { { viewModel.restoreDefaultFeeds() } },
                            )
                        }

                        composable(
                            route = "article/{articleId}",
                            arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                        ) { backStackEntry ->
                            val articleId = backStackEntry.arguments?.getString("articleId").orEmpty()
                            val article = remember(state.articles, articleId) {
                                state.articles.firstOrNull { it.id == articleId }
                            }
                            val isRead = state.readIds.contains(articleId)
                            val isBookmarked = state.bookmarkedIds.contains(articleId)
                            ArticleScreen(
                                article = article,
                                isRead = isRead,
                                isBookmarked = isBookmarked,
                                showImages = state.settings.showImages,
                                isPortuguese = isPortuguese,
                                onToggleBookmark = remember(articleId) {
                                    { viewModel.toggleBookmark(articleId) }
                                },
                                onToggleRead = remember(articleId, isRead) {
                                    { viewModel.markRead(articleId, !isRead) }
                                },
                                onOpenOnPhone = remember {
                                    { target: WatchArticle -> viewModel.openArticleOnPhone(target) }
                                },
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                state = state,
                                onSyncWithPhone = remember { { viewModel.syncWithPhoneNow() } },
                                onOpenDiscover = onDiscoverClick,
                                onSelectAccent = remember { { option -> viewModel.setAccentColor(option) } },
                                onCycleLanguage = remember(state.settings.languageOverride) {
                                    {
                                        val next = when (state.settings.languageOverride) {
                                            null -> "pt"
                                            "pt" -> "en"
                                            else -> null
                                        }
                                        viewModel.setLanguageOverride(next)
                                    }
                                },
                                onToggleShowImages = remember { { enabled -> viewModel.setShowImages(enabled) } },
                                onToggleNotifications = remember { { enabled -> viewModel.setNotificationsEnabled(enabled) } },
                                onToggleNotifyAll = remember { { enabled -> viewModel.setNotifyAllHeadlines(enabled) } },
                                onClearReadHistory = remember { { viewModel.clearReadHistory() } },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val extraId = intent.getStringExtra(EXTRA_ARTICLE_ID)
        if (!extraId.isNullOrBlank()) {
            deepLinkArticleId.value = extraId
            return
        }
        val uri = intent.data
        if (uri != null && uri.scheme == "radarrss" && uri.host == "article") {
            val id = uri.lastPathSegment
            if (!id.isNullOrBlank()) {
                deepLinkArticleId.value = id
            }
        }
    }

    companion object {
        const val EXTRA_ARTICLE_ID = "extra_article_id"
    }
}
