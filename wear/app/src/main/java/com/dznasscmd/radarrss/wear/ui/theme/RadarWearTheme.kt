package com.dznasscmd.radarrss.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import com.dznasscmd.radarrss.wear.model.AccentOption

object RadarColors {
    val Background = Color(0xFF000000) // True AMOLED black for Galaxy Watch 7
    val Surface = Color(0xFF14171D)
    val SurfaceElevated = Color(0xFF1E222B)
    val TextPrimary = Color(0xFFF4F4F5)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF71717A)
    val BreakingRed = Color(0xFFEF4444)
    val SuccessGreen = Color(0xFF10B981)
}

fun accentColorOf(option: AccentOption): Color = Color(option.hex)

@Composable
fun RadarWearTheme(
    accentOption: AccentOption = AccentOption.ORANGE,
    content: @Composable () -> Unit,
) {
    val accent = accentColorOf(accentOption)
    val wearColors = Colors(
        primary = accent,
        primaryVariant = accent.copy(alpha = 0.85f),
        secondary = Color(0xFF10B981),
        secondaryVariant = Color(0xFF059669),
        background = RadarColors.Background,
        surface = RadarColors.Surface,
        error = RadarColors.BreakingRed,
        onPrimary = Color(0xFF09090B),
        onSecondary = Color(0xFF09090B),
        onBackground = RadarColors.TextPrimary,
        onSurface = RadarColors.TextPrimary,
        onSurfaceVariant = RadarColors.TextSecondary,
        onError = Color.White,
    )

    MaterialTheme(
        colors = wearColors,
        content = content,
    )
}
