package com.dznasscmd.radarrss.wear.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.ui.categoryLabel
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors

@Composable
fun CategoriesScreen(
    state: WatchUiState,
    onSelectCategory: (FeedCategory) -> Unit,
    onToggleUnreadOnly: () -> Unit,
) {
    val listState = rememberScalingLazyListState()

    val categories = listOf(
        FeedCategory.ALL,
        FeedCategory.BOOKMARKS,
        FeedCategory.BRAZIL,
        FeedCategory.TECH,
        FeedCategory.AI,
        FeedCategory.WORLD,
        FeedCategory.FINANCE,
        FeedCategory.SPORTS,
        FeedCategory.ENTERTAINMENT,
    )

    fun countFor(cat: FeedCategory): Int = when (cat) {
        FeedCategory.ALL -> state.articles.size
        FeedCategory.BOOKMARKS -> state.articles.count { state.bookmarkedIds.contains(it.id) }
        else -> state.articles.count { it.sourceCategory.equals(cat.key, ignoreCase = true) }
    }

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
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 28.dp),
            autoCentering = AutoCenteringParams(itemIndex = 0),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            item {
                ListHeader {
                    Text(
                        text = stringResource(R.string.categories_title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RadarColors.TextPrimary,
                    )
                }
            }

            item {
                ToggleChip(
                    checked = state.unreadOnly,
                    onCheckedChange = { onToggleUnreadOnly() },
                    label = {
                        Text(
                            text = stringResource(R.string.filter_unread_only),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    toggleControl = {
                        Switch(checked = state.unreadOnly)
                    },
                    colors = ToggleChipDefaults.toggleChipColors(
                        checkedStartBackgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.25f),
                        checkedEndBackgroundColor = RadarColors.Surface,
                        uncheckedStartBackgroundColor = RadarColors.Surface,
                        uncheckedEndBackgroundColor = RadarColors.Surface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            items(categories) { category ->
                val selected = state.selectedCategory == category
                val count = countFor(category)
                Chip(
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(
                            text = categoryLabel(category),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(R.string.items_count, count),
                            fontSize = 10.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = when {
                                category == FeedCategory.BOOKMARKS -> Icons.Rounded.Bookmark
                                selected -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Layers
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = if (selected) {
                        ChipDefaults.primaryChipColors()
                    } else {
                        ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
