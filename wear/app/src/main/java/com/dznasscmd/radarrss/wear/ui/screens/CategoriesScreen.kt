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
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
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
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.FeedCategory
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.ui.categoryLabel
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors

private val CategoriesList = listOf(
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
private val CategoriesPadding = PaddingValues(horizontal = 12.dp, vertical = 28.dp)

@Composable
fun CategoriesScreen(
    state: WatchUiState,
    onSelectCategory: (FeedCategory) -> Unit,
    onToggleUnreadOnly: () -> Unit,
    onOpenDiscover: () -> Unit,
) {
    val listState = rememberScalingLazyListState()

    val counts = remember(state.articles, state.bookmarkedIds) {
        val byCat = HashMap<String, Int>()
        var bookmarkCount = 0
        for (a in state.articles) {
            val key = a.sourceCategory.lowercase()
            byCat[key] = (byCat[key] ?: 0) + 1
            if (state.bookmarkedIds.contains(a.id)) bookmarkCount++
        }
        CategoriesList.associateWith { cat ->
            when (cat) {
                FeedCategory.ALL -> state.articles.size
                FeedCategory.BOOKMARKS -> bookmarkCount
                else -> byCat[cat.key] ?: 0
            }
        }
    }

    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
    ) {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(RadarColors.Background),
            state = listState,
            contentPadding = CategoriesPadding,
            autoCentering = AutoCenteringParams(itemIndex = 0),
            rotaryScrollableBehavior = RotaryScrollableDefaults.behavior(listState),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            item(key = "header") {
                ListHeader {
                    Text(
                        text = stringResource(R.string.categories_title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RadarColors.TextPrimary,
                    )
                }
            }

            item(key = "open_discover") {
                Chip(
                    onClick = onOpenDiscover,
                    label = {
                        Text(
                            text = stringResource(R.string.discover_title),
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(R.string.discover_entry_hint),
                            fontSize = 9.5.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(key = "unread_toggle") {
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

            items(
                items = CategoriesList,
                key = { it.key },
            ) { category ->
                val selected = state.selectedCategory == category
                val count = counts[category] ?: 0
                val clickHandler = remember(category, onSelectCategory) {
                    { onSelectCategory(category) }
                }
                Chip(
                    onClick = clickHandler,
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
