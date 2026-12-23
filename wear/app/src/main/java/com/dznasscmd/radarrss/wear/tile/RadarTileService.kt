package com.dznasscmd.radarrss.wear.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.dznasscmd.radarrss.wear.MainActivity
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.data.RssFetcher
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.ui.formatRelativeTime
import com.dznasscmd.radarrss.wear.ui.localizedContext
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Wear OS Tile for Samsung Galaxy Watch 7 displaying the latest 3 RadarRSS headlines.
 * Tapping any headline opens the ArticleScreen directly; tapping the refresh pill reloads feeds.
 */
class RadarTileService : TileService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<TileBuilders.Tile> {
        val future = SettableFuture.create<TileBuilders.Tile>()
        val isManualRefresh = requestParams.currentState.lastClickableId == CLICK_REFRESH

        serviceScope.launch {
            try {
                val cache = RadarCacheStore(applicationContext)
                val settings = cache.loadSettings()
                val ctx = localizedContext(applicationContext, settings.languageOverride)
                val isPortuguese = ctx.resources.configuration.locales[0]?.language.equals("pt", ignoreCase = true)

                var articles = cache.loadArticles()
                val ageMs = System.currentTimeMillis() - cache.loadLastUpdatedAt()
                if (articles.isEmpty() || ageMs > STALE_MS || isManualRefresh) {
                    val fetched = withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                        RssFetcher(
                            connectTimeoutMs = 4_000,
                            readTimeoutMs = 4_000,
                            maxConcurrentRequests = 4,
                            maxItemsPerFeed = 5,
                            maxTotalArticles = 40,
                        ).fetchFeeds(cache.loadFeeds().take(8), settings.breakingKeywords)
                    }
                    if (fetched != null && fetched.articles.isNotEmpty()) {
                        articles = fetched.articles
                        cache.saveArticles(articles, SyncOrigin.STANDALONE)
                    }
                }

                val readIds = cache.loadReadIds()
                val unreadCount = articles.count { !readIds.contains(it.id) }
                val topArticles = articles.take(3)
                val accentArgb = settings.accentColor.hex.toInt()

                val layout = buildTileLayout(
                    context = ctx,
                    topArticles = topArticles,
                    unreadCount = unreadCount,
                    accentArgb = accentArgb,
                    isPortuguese = isPortuguese,
                )

                val timeline = TimelineBuilders.Timeline.Builder()
                    .addTimelineEntry(
                        TimelineBuilders.TimelineEntry.Builder()
                            .setLayout(LayoutElementBuilders.Layout.Builder().setRoot(layout).build())
                            .build()
                    )
                    .build()

                val tile = TileBuilders.Tile.Builder()
                    .setResourcesVersion(RESOURCES_VERSION)
                    .setFreshnessIntervalMillis(REFRESH_INTERVAL_MS)
                    .setTileTimeline(timeline)
                    .build()

                future.set(tile)
            } catch (t: Throwable) {
                future.setException(t)
            }
        }
        return future
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> {
        val future = SettableFuture.create<ResourceBuilders.Resources>()
        val resources = ResourceBuilders.Resources.Builder()
            .setVersion(RESOURCES_VERSION)
            .addIdToImageMapping(
                RES_RADAR_ICON,
                ResourceBuilders.ImageResource.Builder()
                    .setAndroidResourceByResId(
                        ResourceBuilders.AndroidImageResourceByResId.Builder()
                            .setResourceId(R.drawable.ic_radar_tile)
                            .build()
                    )
                    .build()
            )
            .build()
        future.set(resources)
        return future
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun buildTileLayout(
        context: Context,
        topArticles: List<WatchArticle>,
        unreadCount: Int,
        accentArgb: Int,
        isPortuguese: Boolean,
    ): LayoutElementBuilders.LayoutElement {
        val packageName = context.packageName

        val rootColumn = LayoutElementBuilders.Column.Builder()
            .setWidth(expand())
            .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)

        // Header: Radar icon + Radar RSS + unread count
        val header = LayoutElementBuilders.Row.Builder()
            .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
            .addContent(
                LayoutElementBuilders.Image.Builder()
                    .setResourceId(RES_RADAR_ICON)
                    .setWidth(dp(14f))
                    .setHeight(dp(14f))
                    .build()
            )
            .addContent(spacerWidth(5f))
            .addContent(
                LayoutElementBuilders.Text.Builder()
                    .setText(context.getString(R.string.app_name))
                    .setFontStyle(
                        LayoutElementBuilders.FontStyle.Builder()
                            .setSize(sp(12f))
                            .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                            .setColor(argb(COLOR_TEXT_PRIMARY))
                            .build()
                    )
                    .build()
            )
            .addContent(spacerWidth(6f))
            .addContent(
                LayoutElementBuilders.Text.Builder()
                    .setText(unreadCount.toString())
                    .setFontStyle(
                        LayoutElementBuilders.FontStyle.Builder()
                            .setSize(sp(11f))
                            .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                            .setColor(argb(accentArgb))
                            .build()
                    )
                    .build()
            )
            .build()

        rootColumn.addContent(header)
        rootColumn.addContent(spacerHeight(6f))

        if (topArticles.isEmpty()) {
            rootColumn.addContent(
                LayoutElementBuilders.Text.Builder()
                    .setText(context.getString(R.string.tile_empty))
                    .setMaxLines(2)
                    .setMultilineAlignment(LayoutElementBuilders.TEXT_ALIGN_CENTER)
                    .setFontStyle(
                        LayoutElementBuilders.FontStyle.Builder()
                            .setSize(sp(12f))
                            .setColor(argb(COLOR_TEXT_SECONDARY))
                            .build()
                    )
                    .build()
            )
        } else {
            topArticles.forEachIndexed { index, article ->
                val age = formatRelativeTime(article.timestamp, isPortuguese)
                val meta = if (age.isNotEmpty()) "${article.sourceName} · $age" else article.sourceName
                val metaColor = if (article.isBreaking) COLOR_BREAKING else accentArgb

                val openArticleAction = ActionBuilders.LaunchAction.Builder()
                    .setAndroidActivity(
                        ActionBuilders.AndroidActivity.Builder()
                            .setPackageName(packageName)
                            .setClassName(MainActivity::class.java.name)
                            .addKeyToExtraMapping(
                                MainActivity.EXTRA_ARTICLE_ID,
                                ActionBuilders.stringExtra(article.id)
                            )
                            .build()
                    )
                    .build()

                val cardContent = LayoutElementBuilders.Column.Builder()
                    .setWidth(expand())
                    .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_START)
                    .addContent(
                        LayoutElementBuilders.Text.Builder()
                            .setText(meta)
                            .setMaxLines(1)
                            .setOverflow(LayoutElementBuilders.TEXT_OVERFLOW_ELLIPSIZE)
                            .setFontStyle(
                                LayoutElementBuilders.FontStyle.Builder()
                                    .setSize(sp(9.5f))
                                    .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                    .setColor(argb(metaColor))
                                    .build()
                            )
                            .build()
                    )
                    .addContent(
                        LayoutElementBuilders.Text.Builder()
                            .setText(article.title)
                            .setMaxLines(if (index < 2) 2 else 1)
                            .setOverflow(LayoutElementBuilders.TEXT_OVERFLOW_ELLIPSIZE)
                            .setMultilineAlignment(LayoutElementBuilders.TEXT_ALIGN_START)
                            .setFontStyle(
                                LayoutElementBuilders.FontStyle.Builder()
                                    .setSize(sp(11f))
                                    .setColor(argb(COLOR_TEXT_PRIMARY))
                                    .build()
                            )
                            .build()
                    )
                    .build()

                val cardBox = LayoutElementBuilders.Box.Builder()
                    .setWidth(expand())
                    .setModifiers(
                        ModifiersBuilders.Modifiers.Builder()
                            .setBackground(
                                ModifiersBuilders.Background.Builder()
                                    .setColor(argb(COLOR_SURFACE))
                                    .setCorner(ModifiersBuilders.Corner.Builder().setRadius(dp(12f)).build())
                                    .build()
                            )
                            .setPadding(
                                ModifiersBuilders.Padding.Builder()
                                    .setStart(dp(10f))
                                    .setEnd(dp(10f))
                                    .setTop(dp(6f))
                                    .setBottom(dp(6f))
                                    .build()
                            )
                            .setClickable(
                                ModifiersBuilders.Clickable.Builder()
                                    .setId("article_${article.id}")
                                    .setOnClick(openArticleAction)
                                    .build()
                            )
                            .build()
                    )
                    .addContent(cardContent)
                    .build()

                rootColumn.addContent(cardBox)
                if (index < topArticles.lastIndex) {
                    rootColumn.addContent(spacerHeight(4f))
                }
            }
        }

        rootColumn.addContent(spacerHeight(6f))

        // Bottom pill actions: Open app + Refresh tile
        val openAppAction = ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(packageName)
                    .setClassName(MainActivity::class.java.name)
                    .build()
            )
            .build()

        val refreshAction = ActionBuilders.LoadAction.Builder().build()

        val bottomRow = LayoutElementBuilders.Row.Builder()
            .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
            .addContent(
                buildPillButton(
                    label = context.getString(R.string.tile_open_app),
                    bgColor = accentArgb,
                    textColor = COLOR_ON_ACCENT,
                    clickId = CLICK_OPEN_APP,
                    action = openAppAction,
                )
            )
            .addContent(spacerWidth(6f))
            .addContent(
                buildPillButton(
                    label = "↻",
                    bgColor = COLOR_SURFACE_ELEVATED,
                    textColor = COLOR_TEXT_PRIMARY,
                    clickId = CLICK_REFRESH,
                    action = refreshAction,
                )
            )
            .build()

        rootColumn.addContent(bottomRow)

        return LayoutElementBuilders.Box.Builder()
            .setWidth(expand())
            .setHeight(expand())
            .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
            .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
            .setModifiers(
                ModifiersBuilders.Modifiers.Builder()
                    .setBackground(
                        ModifiersBuilders.Background.Builder()
                            .setColor(argb(COLOR_BG))
                            .build()
                    )
                    .setPadding(
                        ModifiersBuilders.Padding.Builder()
                            .setStart(dp(18f))
                            .setEnd(dp(18f))
                            .setTop(dp(14f))
                            .setBottom(dp(12f))
                            .build()
                    )
                    .build()
            )
            .addContent(rootColumn.build())
            .build()
    }

    private fun buildPillButton(
        label: String,
        bgColor: Int,
        textColor: Int,
        clickId: String,
        action: ActionBuilders.Action,
    ): LayoutElementBuilders.LayoutElement =
        LayoutElementBuilders.Box.Builder()
            .setModifiers(
                ModifiersBuilders.Modifiers.Builder()
                    .setBackground(
                        ModifiersBuilders.Background.Builder()
                            .setColor(argb(bgColor))
                            .setCorner(ModifiersBuilders.Corner.Builder().setRadius(dp(16f)).build())
                            .build()
                    )
                    .setPadding(
                        ModifiersBuilders.Padding.Builder()
                            .setStart(dp(12f))
                            .setEnd(dp(12f))
                            .setTop(dp(5f))
                            .setBottom(dp(5f))
                            .build()
                    )
                    .setClickable(
                        ModifiersBuilders.Clickable.Builder()
                            .setId(clickId)
                            .setOnClick(action)
                            .build()
                    )
                    .build()
            )
            .addContent(
                LayoutElementBuilders.Text.Builder()
                    .setText(label)
                    .setFontStyle(
                        LayoutElementBuilders.FontStyle.Builder()
                            .setSize(sp(11f))
                            .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                            .setColor(argb(textColor))
                            .build()
                    )
                    .build()
            )
            .build()

    private fun spacerHeight(value: Float) =
        LayoutElementBuilders.Spacer.Builder().setHeight(dp(value)).build()

    private fun spacerWidth(value: Float) =
        LayoutElementBuilders.Spacer.Builder().setWidth(dp(value)).build()

    companion object {
        private const val RESOURCES_VERSION = "1"
        private const val RES_RADAR_ICON = "radar_icon"
        private const val CLICK_OPEN_APP = "open_app"
        private const val CLICK_REFRESH = "refresh_tile"
        private const val STALE_MS = 15 * 60 * 1000L
        private const val REFRESH_INTERVAL_MS = 30 * 60 * 1000L
        private const val FETCH_TIMEOUT_MS = 5_000L

        private const val COLOR_BG = 0xFF000000.toInt()
        private const val COLOR_SURFACE = 0xFF14171D.toInt()
        private const val COLOR_SURFACE_ELEVATED = 0xFF232732.toInt()
        private const val COLOR_TEXT_PRIMARY = 0xFFF4F4F5.toInt()
        private const val COLOR_TEXT_SECONDARY = 0xFFA1A1AA.toInt()
        private const val COLOR_BREAKING = 0xFFEF4444.toInt()
        private const val COLOR_ON_ACCENT = 0xFF09090B.toInt()
    }
}
