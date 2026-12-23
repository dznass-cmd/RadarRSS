package com.dznasscmd.radarrss.wear.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.ui.categoryLabel
import com.dznasscmd.radarrss.wear.ui.formatRelativeTime
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors

private val HeadlineCardShape = RoundedCornerShape(16.dp)
private val HomeContentPadding = PaddingValues(horizontal = 10.dp, vertical = 28.dp)

@Composable
fun HomeScreen(
    state: WatchUiState,
    filteredArticles: List<WatchArticle>,
    isPortuguese: Boolean,
    onArticleClick: (WatchArticle) -> Unit,
    onCategoriesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRefreshClick: () -> Unit,
) {
    val listState = rememberScalingLazyListState()
    val unreadCount = remember(filteredArticles, state.readIds) {
        filteredArticles.count { !state.readIds.contains(it.id) }
    }
    val hasActiveFilter = state.selectedCategory != FeedCategory.ALL || state.unreadOnly

    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
    ) {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(RadarColors.Background),
            state = listState,
            contentPadding = HomeContentPadding,
            autoCentering = AutoCenteringParams(itemIndex = 0),
            rotaryScrollableBehavior = RotaryScrollableDefaults.behavior(listState),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Header brand + unread / sync status
            item(key = "header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colors.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RadarColors.TextPrimary,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (state.syncOrigin == SyncOrigin.PHONE || state.phoneConnected) {
                                Icons.Rounded.PhoneAndroid
                            } else {
                                Icons.Rounded.Wifi
                            },
                            contentDescription = null,
                            tint = if (state.phoneConnected) RadarColors.SuccessGreen else RadarColors.TextMuted,
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.unread_count_badge, unreadCount),
                            fontSize = 11.sp,
                            color = RadarColors.TextSecondary,
                        )
                    }
                }
            }

            // Quick action row (Categories / Refresh / Settings)
            item(key = "actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onCategoriesClick,
                        modifier = Modifier.size(38.dp),
                        colors = ButtonDefaults.secondaryButtonColors(
                            backgroundColor = if (hasActiveFilter) {
                                MaterialTheme.colors.primary.copy(alpha = 0.25f)
                            } else {
                                RadarColors.SurfaceElevated
                            }
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = stringResource(R.string.categories_title),
                            tint = if (hasActiveFilter) {
                                MaterialTheme.colors.primary
                            } else {
                                RadarColors.TextPrimary
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Button(
                        onClick = onRefreshClick,
                        modifier = Modifier.size(42.dp),
                        colors = ButtonDefaults.primaryButtonColors(
                            backgroundColor = MaterialTheme.colors.primary,
                            contentColor = MaterialTheme.colors.onPrimary,
                        ),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                indicatorColor = MaterialTheme.colors.onPrimary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                    Button(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(38.dp),
                        colors = ButtonDefaults.secondaryButtonColors(
                            backgroundColor = RadarColors.SurfaceElevated
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = RadarColors.TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Active filter pill if filtered
            if (hasActiveFilter) {
                item(key = "filter_pill") {
                    val catText = categoryLabel(state.selectedCategory)
                    val unreadText = stringResource(R.string.filter_unread_short)
                    val label = if (state.unreadOnly) "$catText · $unreadText" else catText
                    Chip(
                        onClick = onCategoriesClick,
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors(
                            backgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.2f),
                            contentColor = MaterialTheme.colors.primary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                    )
                }
            }

            // Loading / Empty / Error states
            if (filteredArticles.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                indicatorColor = MaterialTheme.colors.primary,
                                strokeWidth = 3.dp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.loading_feeds),
                                fontSize = 12.sp,
                                color = RadarColors.TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            Text(
                                text = if (state.errorMessage == "fetch_failed") {
                                    stringResource(R.string.error_fetch_feeds)
                                } else {
                                    stringResource(R.string.empty_articles)
                                },
                                fontSize = 12.sp,
                                color = RadarColors.TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Chip(
                                onClick = onRefreshClick,
                                label = {
                                    Text(
                                        text = stringResource(R.string.action_retry),
                                        fontSize = 12.sp,
                                    )
                                },
                                colors = ChipDefaults.primaryChipColors(),
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredArticles,
                    key = { it.id },
                ) { article ->
                    val isRead = state.readIds.contains(article.id)
                    val isBookmarked = state.bookmarkedIds.contains(article.id)
                    val clickHandler = remember(article.id, onArticleClick) {
                        { onArticleClick(article) }
                    }
                    ArticleHeadlineCard(
                        article = article,
                        isRead = isRead,
                        isBookmarked = isBookmarked,
                        showImage = state.settings.showImages,
                        isPortuguese = isPortuguese,
                        onClick = clickHandler,
                    )
                }
            }
        }
    }
}

private val ThumbnailShape = RoundedCornerShape(10.dp)

@Composable
private fun ArticleHeadlineCard(
    article: WatchArticle,
    isRead: Boolean,
    isBookmarked: Boolean,
    showImage: Boolean,
    isPortuguese: Boolean,
    onClick: () -> Unit,
) {
    val age = remember(article.timestamp, isPortuguese) {
        formatRelativeTime(article.timestamp, isPortuguese)
    }
    val accent = MaterialTheme.colors.primary
    val context = LocalContext.current
    val imageUrl = article.imageUrl.takeIf { showImage && !it.isNullOrBlank() }

    // Lightweight Column instead of CardDefaults.cardBackgroundPainter avoids per-frame brush allocations.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(HeadlineCardShape)
            .background(RadarColors.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                if (article.isBreaking) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(RadarColors.BreakingRed)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                } else if (!isRead) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = article.sourceName,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (article.isBreaking) RadarColors.BreakingRed else accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isBookmarked) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(11.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                if (age.isNotEmpty()) {
                    Text(
                        text = age,
                        fontSize = 10.sp,
                        color = RadarColors.TextMuted,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = article.title,
                fontSize = 12.5.sp,
                lineHeight = 15.5.sp,
                fontWeight = if (isRead) FontWeight.Normal else FontWeight.SemiBold,
                color = if (isRead) RadarColors.TextSecondary else RadarColors.TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (imageUrl != null) {
                val request = remember(imageUrl) {
                    ImageRequest.Builder(context)
                        .data(imageUrl)
                        .size(96, 96)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(ThumbnailShape)
                        .background(RadarColors.SurfaceElevated),
                )
            }
        }
    }
}
