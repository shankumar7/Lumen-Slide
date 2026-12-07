package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightScheme = lightColorScheme(
    primary = HouseRed,
    onPrimary = Color.White,
    primaryContainer = HouseRedContainerLight,
    onPrimaryContainer = Color(0xFF410004),
    secondary = Color(0xFF3E474B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE3E5),
    onSecondaryContainer = Color(0xFF1A2124),
    tertiary = HouseYellowText,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE08A),
    onTertiaryContainer = Color(0xFF261A00),
    background = IceGround,
    onBackground = GraniteInk,
    surface = IceGround,
    onSurface = GraniteInk,
    surfaceVariant = IceHigh,
    onSurfaceVariant = GraniteInkMuted,
    surfaceContainerLowest = IceLowest,
    surfaceContainerLow = IceLow,
    surfaceContainer = IceContainer,
    surfaceContainerHigh = IceHigh,
    surfaceContainerHighest = IceHighest,
    surfaceBright = IceLowest,
    surfaceDim = IceHighest,
    inverseSurface = Color(0xFF2B3133),
    inverseOnSurface = Color(0xFFEEF2F2),
    inversePrimary = HouseRedLight,
    outline = HairlineLight,
    outlineVariant = HairlineLightSoft,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    scrim = Color.Black
)

private val DarkScheme = darkColorScheme(
    primary = HouseRedLight,
    onPrimary = Color(0xFF5F0D12),
    primaryContainer = HouseRedContainerDark,
    onPrimaryContainer = Color(0xFFFFDAD7),
    secondary = Color(0xFFBEC8CB),
    onSecondary = Color(0xFF283033),
    secondaryContainer = Color(0xFF3E474B),
    onSecondaryContainer = Color(0xFFDCE3E5),
    tertiary = HouseYellowLight,
    onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5C4300),
    onTertiaryContainer = Color(0xFFFFE08A),
    background = NightGround,
    onBackground = FrostInk,
    surface = NightGround,
    onSurface = FrostInk,
    surfaceVariant = NightHigh,
    onSurfaceVariant = FrostInkMuted,
    surfaceContainerLowest = NightLowest,
    surfaceContainerLow = NightLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,
    surfaceBright = NightHighest,
    surfaceDim = NightLowest,
    inverseSurface = FrostInk,
    inverseOnSurface = Color(0xFF2B3133),
    inversePrimary = HouseRed,
    outline = HairlineDark,
    outlineVariant = HairlineDarkSoft,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black
)

private val LumenShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LumenSlideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalBoardColors provides if (darkTheme) DarkBoardColors else LightBoardColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = LumenTypography,
            shapes = LumenShapes,
            content = content
        )
    }
}
