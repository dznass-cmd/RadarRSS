package com.dznasscmd.radarrss.wear.ui.screens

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
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import com.dznasscmd.radarrss.wear.BuildConfig
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.AccentOption
import com.dznasscmd.radarrss.wear.model.WatchUiState
import com.dznasscmd.radarrss.wear.ui.theme.RadarColors
import com.dznasscmd.radarrss.wear.ui.theme.accentColorOf

@Composable
fun SettingsScreen(
    state: WatchUiState,
    onSyncWithPhone: () -> Unit,
    onSelectAccent: (AccentOption) -> Unit,
    onCycleLanguage: () -> Unit,
    onClearReadHistory: () -> Unit,
) {
    val listState = rememberScalingLazyListState()

    val languageLabel = when (state.settings.languageOverride) {
        "pt" -> stringResource(R.string.lang_pt_br)
        "en" -> stringResource(R.string.lang_en)
        else -> stringResource(R.string.lang_system)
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
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                ListHeader {
                    Text(
                        text = stringResource(R.string.settings_title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RadarColors.TextPrimary,
                    )
                }
            }

            // Phone companion sync status & manual trigger
            item {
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

            // Accent color picker matching RadarRSS themes
            item {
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
            item {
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
            item {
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
            item {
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
