package com.dznasscmd.radarrss.wear.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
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
import com.dznasscmd.radarrss.wear.BuildConfig
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.AccentOption
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.notifications.WatchNotificationHelper
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors
import com.dznasscmd.radarrss.wear.ui.theme.accentColorOf

@Composable
fun SettingsScreen(
    state: WatchUiState,
    onSyncWithPhone: () -> Unit,
    onOpenDiscover: () -> Unit,
    onSelectAccent: (AccentOption) -> Unit,
    onCycleLanguage: () -> Unit,
    onToggleShowImages: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleNotifyAll: (Boolean) -> Unit,
    onClearReadHistory: () -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberScalingLazyListState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onToggleNotifications(granted)
    }

    val languageLabel = when (state.settings.languageOverride) {
        "pt" -> stringResource(R.string.lang_pt_br)
        "en" -> stringResource(R.string.lang_en)
        else -> stringResource(R.string.lang_system)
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
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 28.dp),
            autoCentering = AutoCenteringParams(itemIndex = 0),
            rotaryScrollableBehavior = RotaryScrollableDefaults.behavior(listState),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "header") {
                ListHeader {
                    Text(
                        text = stringResource(R.string.settings_title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RadarColors.TextPrimary,
                    )
                }
            }

            // Discover & add RSS feeds
            item(key = "open_discover") {
                Chip(
                    onClick = onOpenDiscover,
                    label = {
                        Text(
                            text = stringResource(R.string.discover_title),
                            fontSize = 12.sp,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(R.string.discover_entry_hint),
                            fontSize = 10.sp,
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

            // Phone companion sync status & manual trigger
            item(key = "sync_phone") {
                Chip(
                    onClick = onSyncWithPhone,
                    label = {
                        Text(
                            text = stringResource(R.string.action_sync_phone),
                            fontSize = 12.sp,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = if (state.phoneConnected) {
                                state.phoneNodeName ?: stringResource(R.string.phone_connected)
                            } else {
                                stringResource(R.string.phone_standalone_mode)
                            },
                            fontSize = 10.sp,
                            color = if (state.phoneConnected) RadarColors.SuccessGreen else RadarColors.TextSecondary,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (state.isSyncingPhone) Icons.Rounded.Sync else Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Images toggle
            item(key = "toggle_images") {
                ToggleChip(
                    checked = state.settings.showImages,
                    onCheckedChange = onToggleShowImages,
                    label = {
                        Text(
                            text = stringResource(R.string.settings_show_images),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    toggleControl = { Switch(checked = state.settings.showImages) },
                    colors = ToggleChipDefaults.toggleChipColors(
                        checkedStartBackgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.25f),
                        checkedEndBackgroundColor = RadarColors.Surface,
                        uncheckedStartBackgroundColor = RadarColors.Surface,
                        uncheckedEndBackgroundColor = RadarColors.Surface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // News notifications toggle (requests POST_NOTIFICATIONS on Wear OS 4+/5)
            item(key = "toggle_notifications") {
                ToggleChip(
                    checked = state.settings.notificationsEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !WatchNotificationHelper.hasNotificationPermission(context)
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onToggleNotifications(enable)
                        }
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.settings_notifications),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = if (state.settings.notifyAllHeadlines) {
                                stringResource(R.string.settings_notif_all_short)
                            } else {
                                stringResource(R.string.settings_notif_breaking_short)
                            },
                            fontSize = 10.sp,
                        )
                    },
                    toggleControl = { Switch(checked = state.settings.notificationsEnabled) },
                    colors = ToggleChipDefaults.toggleChipColors(
                        checkedStartBackgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.25f),
                        checkedEndBackgroundColor = RadarColors.Surface,
                        uncheckedStartBackgroundColor = RadarColors.Surface,
                        uncheckedEndBackgroundColor = RadarColors.Surface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.settings.notificationsEnabled) {
                item(key = "toggle_notify_all") {
                    ToggleChip(
                        checked = state.settings.notifyAllHeadlines,
                        onCheckedChange = onToggleNotifyAll,
                        label = {
                            Text(
                                text = stringResource(R.string.settings_notify_all),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        toggleControl = { Switch(checked = state.settings.notifyAllHeadlines) },
                        colors = ToggleChipDefaults.toggleChipColors(
                            checkedStartBackgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.25f),
                            checkedEndBackgroundColor = RadarColors.Surface,
                            uncheckedStartBackgroundColor = RadarColors.Surface,
                            uncheckedEndBackgroundColor = RadarColors.Surface,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Accent color picker matching RadarRSS themes
            item(key = "accent_picker") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.settings_accent_color),
                        fontSize = 11.sp,
                        color = RadarColors.TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                    val rows = AccentOption.entries.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (row in rows) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (option in row) {
                                    val selected = option == state.settings.accentColor
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(accentColorOf(option))
                                            .then(
                                                if (selected) {
                                                    Modifier.border(2.5.dp, Color.White, CircleShape)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { onSelectAccent(option) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Language switcher (System -> PT-BR -> EN)
            item(key = "language") {
                Chip(
                    onClick = onCycleLanguage,
                    label = {
                        Text(
                            text = stringResource(R.string.settings_language),
                            fontSize = 12.sp,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = languageLabel,
                            fontSize = 10.sp,
                            color = MaterialTheme.colors.primary,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Clear read history
            item(key = "clear_read") {
                Chip(
                    onClick = onClearReadHistory,
                    label = {
                        Text(
                            text = stringResource(R.string.action_clear_read),
                            fontSize = 12.sp,
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(R.string.items_count, state.readIds.size),
                            fontSize = 10.sp,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(backgroundColor = RadarColors.Surface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Feeds count & app version footer
            item(key = "footer") {
                Text(
                    text = stringResource(
                        R.string.settings_footer,
                        state.feeds.count { it.active },
                        BuildConfig.VERSION_NAME
                    ),
                    fontSize = 10.sp,
                    color = RadarColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                )
            }
        }
    }
}
