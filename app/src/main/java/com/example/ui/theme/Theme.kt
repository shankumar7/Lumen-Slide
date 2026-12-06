package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LumenDarkColorScheme = darkColorScheme(
    primary = LumenCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = LumenCyanDeep,
    onPrimaryContainer = LumenCyanGlow,
    secondary = BeaconGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = BeaconGoldDeep,
    onSecondaryContainer = BeaconGoldGlow,
    tertiary = RiftViolet,
    onTertiary = ObsidianVoid,
    tertiaryContainer = RiftVioletDeep,
    onTertiaryContainer = StarlightWhite,
    background = ObsidianVoid,
    onBackground = StarlightWhite,
    surface = ObsidianDeck,
    onSurface = StarlightWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistSlate,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianDeck,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    outline = ObsidianBorder,
    outlineVariant = DimSlate,
    error = HazardCoral,
    onError = ObsidianVoid,
    errorContainer = HazardCoralDeep,
    onErrorContainer = StarlightWhite
)

private val LumenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LumenSlideTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LumenDarkColorScheme,
        typography = LumenTypography,
        shapes = LumenShapes,
        content = content
    )
}
