package com.dznasscmd.radarrss.wear.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.CardDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.ui.categoryLabel
import com.dznasscmd.radarrss.wear.ui.formatRelativeTime
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors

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
    val unreadCount = filteredArticles.count { !state.readIds.contains(it.id) }

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
    ) {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(RadarColors.Background),
            state = listState,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 28.dp),
            autoCentering = AutoCenteringParams(itemIndex = 0),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Header brand + unread / sync status
            item {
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onCategoriesClick,
                        modifier = Modifier.size(38.dp),
                        colors = ButtonDefaults.secondaryButtonColors(
                            backgroundColor = if (state.selectedCategory != FeedCategory.ALL || state.unreadOnly) {
                                MaterialTheme.colors.primary.copy(alpha = 0.25f)
                            } else {
                                RadarColors.SurfaceElevated
                            }
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = stringResource(R.string.categories_title),
                            tint = if (state.selectedCategory != FeedCategory.ALL || state.unreadOnly) {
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
            if (state.selectedCategory != FeedCategory.ALL || state.unreadOnly) {
                item {
                    val label = buildString {
                        append(categoryLabel(state.selectedCategory))
                        if (state.unreadOnly) {
                            append(" · ")
                            append(stringResource(R.string.filter_unread_short))
                        }
                    }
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
                item {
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
                    ArticleHeadlineCard(
                        article = article,
                        isRead = state.readIds.contains(article.id),
                        isBookmarked = state.bookmarkedIds.contains(article.id),
                        isPortuguese = isPortuguese,
                        onClick = { onArticleClick(article) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleHeadlineCard(
    article: WatchArticle,
    isRead: Boolean,
    isBookmarked: Boolean,
    isPortuguese: Boolean,
    onClick: () -> Unit,
) {
    val age = formatRelativeTime(article.timestamp, isPortuguese)
    val accent = MaterialTheme.colors.primary

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        backgroundPainter = CardDefaults.cardBackgroundPainter(
            startBackgroundColor = RadarColors.Surface,
            endBackgroundColor = RadarColors.Surface,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
            Text(
                text = article.title,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = if (isRead) FontWeight.Normal else FontWeight.SemiBold,
                color = if (isRead) RadarColors.TextSecondary else RadarColors.TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
