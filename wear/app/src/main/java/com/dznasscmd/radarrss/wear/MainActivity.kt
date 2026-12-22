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
import com.dznasscmd.radarrss.wear.ui.RadarWearViewModel
import com.dznasscmd.radarrss.wear.ui.localizedContext
import com.dznasscmd.radarrss.wear.ui.screens.ArticleScreen
import com.dznasscmd.radarrss.wear.ui.screens.CategoriesScreen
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
            val pendingArticleId by deepLinkArticleId.collectAsState()
            val baseContext = LocalContext.current
            val effectiveContext = remember(baseContext, state.settings.languageOverride) {
                localizedContext(baseContext, state.settings.languageOverride)
            }
            val effectiveLocale = remember(effectiveContext) {
                effectiveContext.resources.configuration.locales[0] ?: Locale.getDefault()
            }
            val isPortuguese = effectiveLocale.language.equals("pt", ignoreCase = true)

            CompositionLocalProvider(
                LocalContext provides effectiveContext,
                LocalConfiguration provides effectiveContext.resources.configuration,
            ) {
                RadarWearTheme(accentOption = state.settings.accentColor) {
                    val navController = rememberSwipeDismissableNavController()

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
                                filteredArticles = viewModel.filteredArticles(state),
                                isPortuguese = isPortuguese,
                                onArticleClick = { article ->
                                    viewModel.markRead(article.id, true)
                                    navController.navigate("article/${article.id}")
                                },
                                onCategoriesClick = { navController.navigate("categories") },
                                onSettingsClick = { navController.navigate("settings") },
                                onRefreshClick = { viewModel.refreshAll() },
                            )
                        }

                        composable("categories") {
                            CategoriesScreen(
                                state = state,
                                onSelectCategory = { category ->
                                    viewModel.selectCategory(category)
                                    navController.popBackStack()
                                },
                                onToggleUnreadOnly = { viewModel.toggleUnreadOnly() },
                            )
                        }

                        composable(
                            route = "article/{articleId}",
                            arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                        ) { backStackEntry ->
                            val articleId = backStackEntry.arguments?.getString("articleId").orEmpty()
                            val article = viewModel.findArticleById(articleId)
                            ArticleScreen(
                                article = article,
                                isRead = state.readIds.contains(articleId),
                                isBookmarked = state.bookmarkedIds.contains(articleId),
                                isPortuguese = isPortuguese,
                                onToggleBookmark = { viewModel.toggleBookmark(articleId) },
                                onToggleRead = {
                                    val currentlyRead = state.readIds.contains(articleId)
                                    viewModel.markRead(articleId, !currentlyRead)
                                },
                                onOpenOnPhone = { target -> viewModel.openArticleOnPhone(target) },
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                state = state,
                                onSyncWithPhone = { viewModel.syncWithPhoneNow() },
                                onSelectAccent = { option -> viewModel.setAccentColor(option) },
                                onCycleLanguage = {
                                    val next = when (state.settings.languageOverride) {
                                        null -> "pt"
                                        "pt" -> "en"
                                        else -> null
                                    }
                                    viewModel.setLanguageOverride(next)
                                },
                                onClearReadHistory = { viewModel.clearReadHistory() },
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
