package com.dznasscmd.radarrss.wear.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.ui.formatRelativeTime
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors

private val HeroImageShape = RoundedCornerShape(14.dp)

@Composable
fun ArticleScreen(
    article: WatchArticle?,
    isRead: Boolean,
    isBookmarked: Boolean,
    showImages: Boolean,
    isPortuguese: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleRead: () -> Unit,
    onOpenOnPhone: (WatchArticle) -> Boolean,
) {
    val context = LocalContext.current
    val listState = rememberScalingLazyListState()
    val openedMsg = stringResource(R.string.toast_opened_on_phone)
    val openFailedMsg = stringResource(R.string.toast_open_phone_failed)

    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
    ) {
        if (article == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RadarColors.Background),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.article_not_found),
                    color = RadarColors.TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
            }
            return@Scaffold
        }

        val age = remember(article.timestamp, isPortuguese) {
            formatRelativeTime(article.timestamp, isPortuguese)
        }
        val heroUrl = article.imageUrl.takeIf { showImages && !it.isNullOrBlank() }

        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(RadarColors.Background),
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 28.dp),
            autoCentering = AutoCenteringParams(itemIndex = 0),
            rotaryScrollableBehavior = RotaryScrollableDefaults.behavior(listState),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (heroUrl != null) {
                item(key = "hero_image") {
                    val request = remember(heroUrl) {
                        ImageRequest.Builder(context)
                            .data(heroUrl)
                            .size(320, 184)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(HeroImageShape)
                            .background(RadarColors.SurfaceElevated),
                    )
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = article.sourceName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (article.isBreaking) RadarColors.BreakingRed else MaterialTheme.colors.primary,
                    )
                    if (age.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = age,
                            fontSize = 11.sp,
                            color = RadarColors.TextMuted,
                        )
                    }
                }
            }

            item {
                Text(
                    text = article.title,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = RadarColors.TextPrimary,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!article.author.isNullOrBlank()) {
                item {
                    Text(
                        text = article.author,
                        fontSize = 11.sp,
                        color = RadarColors.TextMuted,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (article.snippet.isNotBlank()) {
                item {
                    Text(
                        text = article.snippet,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        color = RadarColors.TextSecondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(2.dp)) }

            item {
                Chip(
                    onClick = {
                        val ok = onOpenOnPhone(article)
                        Toast.makeText(
                            context,
                            if (ok) openedMsg else openFailedMsg,
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.action_open_on_phone),
                            fontSize = 12.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Chip(
                    onClick = onToggleBookmark,
                    label = {
                        Text(
                            text = if (isBookmarked) {
                                stringResource(R.string.action_remove_bookmark)
                            } else {
                                stringResource(R.string.action_bookmark)
                            },
                            fontSize = 12.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Chip(
                    onClick = onToggleRead,
                    label = {
                        Text(
                            text = if (isRead) {
                                stringResource(R.string.action_mark_unread)
                            } else {
                                stringResource(R.string.action_mark_read)
                            },
                            fontSize = 12.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (isRead) Icons.Rounded.MarkEmailUnread else Icons.Rounded.MarkEmailRead,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
