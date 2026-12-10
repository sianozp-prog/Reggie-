package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val OnlyCfcDarkColorScheme = darkColorScheme(
    primary = ChelseaRoyalBlue,
    onPrimary = BroadcastWhite,
    primaryContainer = GraphiteElevated,
    onPrimaryContainer = BroadcastWhite,
    secondary = SkyHighlight,
    onSecondary = ObsidianBlack,
    secondaryContainer = SecondaryCanvas,
    onSecondaryContainer = BroadcastWhite,
    tertiary = PitchEmerald,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = BroadcastWhite,
    surface = GraphiteSurface,
    onSurface = BroadcastWhite,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = CoolSlate,
    surfaceContainerLow = SecondaryCanvas,
    surfaceContainer = GraphiteSurface,
    surfaceContainerHigh = GraphiteElevated,
    outline = SteelBorder,
    outlineVariant = SecondaryCanvas,
    error = CrimsonRed,
    onError = BroadcastWhite
)

private val OnlyCfcLightColorScheme = lightColorScheme(
    primary = ChelseaRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E6FB),
    onPrimaryContainer = ChelseaRoyalBlue,
    secondary = SkyHighlight,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryCanvas,
    onSecondaryContainer = InkDark,
    tertiary = PitchEmerald,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = InkDark,
    surface = LightSurface,
    onSurface = InkDark,
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLow = LightSecondaryCanvas,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceAlt,
    outline = LightBorder,
    outlineVariant = LightSurfaceAlt,
    error = CrimsonRed,
    onError = Color.White
)

val OnlyCfcShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun OnlyCfcTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) OnlyCfcDarkColorScheme else OnlyCfcLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = OnlyCfcTypography,
        shapes = OnlyCfcShapes,
        content = content
    )
}
