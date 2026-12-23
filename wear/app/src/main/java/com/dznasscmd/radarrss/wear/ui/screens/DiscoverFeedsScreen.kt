package com.dznasscmd.radarrss.wear.ui.screens

import android.app.Activity
import android.app.RemoteInput
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.input.RemoteInputIntentHelper
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.data.DiscoveryResult
import com.dznasscmd.radarrss.wear.data.FeedCatalog
import com.dznasscmd.radarrss.wear.model.WatchFeed
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors

private const val REMOTE_INPUT_KEY = "rss_url_query"
private val DiscoverPadding = PaddingValues(horizontal = 12.dp, vertical = 28.dp)

@Composable
fun DiscoverFeedsScreen(
    state: WatchUiState,
    discoveryState: DiscoveryResult,
    onDiscoverUrl: (String) -> Unit,
    onClearDiscovery: () -> Unit,
    onAddFeed: (WatchFeed) -> Unit,
    onToggleFeedActive: (String) -> Unit,
    onRemoveFeed: (String) -> Unit,
    onRestoreDefaults: () -> Unit,
) {
    val listState = rememberScalingLazyListState()
    val inputPrompt = stringResource(R.string.discover_input_prompt)

    val inputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bundle = RemoteInput.getResultsFromIntent(result.data)
            val query = bundle?.getCharSequence(REMOTE_INPUT_KEY)?.toString()?.trim()
            if (!query.isNullOrBlank()) {
                onDiscoverUrl(query)
            }
        }
    }

    val installedUrls = remember(state.feeds) {
        state.feeds.map { it.url.lowercase().trimEnd('/') }.toSet()
    }

    val catalogToShow = remember(installedUrls) {
        FeedCatalog.items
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
            contentPadding = DiscoverPadding,
            autoCentering = AutoCenteringParams(itemIndex = 0),
            rotaryScrollableBehavior = RotaryScrollableDefaults.behavior(listState),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            item(key = "header") {
                ListHeader {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.discover_title),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RadarColors.TextPrimary,
                        )
                    }
                }
            }

            // Primary action: Add by URL or site domain (opens native Watch voice/keyboard/phone input)
            item(key = "add_by_url") {
                Chip(
                    onClick = {
                        val remoteInput = RemoteInput.Builder(REMOTE_INPUT_KEY)
                            .setLabel(inputPrompt)
                            .build()
                        val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
                        RemoteInputIntentHelper.putRemoteInputsExtra(intent, listOf(remoteInput))
                        inputLauncher.launch(intent)
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.discover_add_url),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(R.string.discover_add_url_hint),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Live discovery state (searching / found results / error)
            when (discoveryState) {
                is DiscoveryResult.Idle -> Unit
                is DiscoveryResult.Searching -> {
                    item(key = "discover_loading") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                indicatorColor = MaterialTheme.colors.primary,
                                strokeWidth = 2.5.dp,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.discover_searching),
                                fontSize = 11.sp,
                                color = RadarColors.TextSecondary,
                            )
                        }
                    }
                }
                is DiscoveryResult.Error -> {
                    item(key = "discover_error") {
                        val msg = if (discoveryState.reason == "invalid_url") {
                            stringResource(R.string.discover_error_invalid_url)
                        } else {
                            stringResource(R.string.discover_error_not_found)
                        }
                        Chip(
                            onClick = onClearDiscovery,
                            label = {
                                Text(
                                    text = msg,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = ChipDefaults.secondaryChipColors(
                                backgroundColor = RadarColors.BreakingRed.copy(alpha = 0.2f),
                                contentColor = RadarColors.TextPrimary,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                is DiscoveryResult.Found -> {
                    item(key = "discover_results_hdr") {
                        Text(
                            text = stringResource(R.string.discover_results_title, discoveryState.feeds.size),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colors.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                        )
                    }
                    items(
                        items = discoveryState.feeds,
                        key = { "found_${it.id}" },
                    ) { feed ->
                        val added = installedUrls.contains(feed.url.lowercase().trimEnd('/'))
                        val onClick = remember(feed.url, added) {
                            {
                                if (!added) {
                                    onAddFeed(feed)
                                    onClearDiscovery()
                                }
                            }
                        }
                        Chip(
                            onClick = onClick,
                            label = {
                                Text(
                                    text = feed.title,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            secondaryLabel = {
                                Text(
                                    text = if (added) stringResource(R.string.discover_added) else feed.url,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = if (added) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            colors = if (added) {
                                ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface)
                            } else {
                                ChipDefaults.primaryChipColors()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Curated catalog section (one-tap add/remove)
            item(key = "catalog_header") {
                Text(
                    text = stringResource(R.string.discover_catalog_title),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RadarColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp),
                )
            }

            items(
                items = catalogToShow,
                key = { "cat_${it.id}" },
            ) { feed ->
                val isInstalled = installedUrls.contains(feed.url.lowercase().trimEnd('/'))
                val matchingFeed = remember(state.feeds, feed.url) {
                    state.feeds.firstOrNull {
                        it.url.lowercase().trimEnd('/') == feed.url.lowercase().trimEnd('/')
                    }
                }
                val clickHandler = remember(isInstalled, matchingFeed?.id, feed.id) {
                    {
                        if (isInstalled && matchingFeed != null) {
                            onRemoveFeed(matchingFeed.id)
                        } else {
                            onAddFeed(feed)
                        }
                    }
                }
                Chip(
                    onClick = clickHandler,
                    label = {
                        Text(
                            text = if (feed.icon.isNotBlank()) "${feed.icon} ${feed.title}" else feed.title,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = if (isInstalled) {
                                stringResource(R.string.discover_added_tap_remove)
                            } else {
                                stringResource(R.string.discover_tap_add, feed.category.uppercase())
                            },
                            fontSize = 9.5.sp,
                            color = if (isInstalled) RadarColors.SuccessGreen else RadarColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (isInstalled) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = if (isInstalled) RadarColors.SuccessGreen else MaterialTheme.colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Your feeds section (toggle active or delete custom feeds)
            item(key = "my_feeds_header") {
                Text(
                    text = stringResource(
                        R.string.discover_my_feeds_title,
                        state.feeds.count { it.active },
                        state.feeds.size,
                    ),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RadarColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp),
                )
            }

            items(
                items = state.feeds,
                key = { "my_${it.id}" },
            ) { feed ->
                val isCustom = feed.id.startsWith("custom_")
                val onClick = remember(feed.id, isCustom) {
                    {
                        if (isCustom) onRemoveFeed(feed.id) else onToggleFeedActive(feed.id)
                    }
                }
                Chip(
                    onClick = onClick,
                    label = {
                        Text(
                            text = feed.title,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = when {
                                isCustom -> stringResource(R.string.discover_custom_tap_remove)
                                feed.active -> stringResource(R.string.discover_active_tap_pause)
                                else -> stringResource(R.string.discover_paused_tap_enable)
                            },
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (isCustom) Icons.Rounded.DeleteOutline else Icons.Rounded.RssFeed,
                            contentDescription = null,
                            tint = when {
                                isCustom -> RadarColors.BreakingRed
                                feed.active -> MaterialTheme.colors.primary
                                else -> RadarColors.TextMuted
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(key = "restore_defaults") {
                Chip(
                    onClick = onRestoreDefaults,
                    label = {
                        Text(
                            text = stringResource(R.string.discover_restore_defaults),
                            fontSize = 11.5.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.SurfaceElevated),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
        }
    }
}
