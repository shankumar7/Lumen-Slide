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
import androidx.compose.ui.graphics.luminance

private val LightScheme = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = CoralSoft,
    onPrimaryContainer = Color(0xFF5A1A0B),
    secondary = Mint,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = Color(0xFF0B3D29),
    tertiary = Color(0xFF9A6A00),
    onTertiary = Color.White,
    tertiaryContainer = SunnySoft,
    onTertiaryContainer = Color(0xFF3D2A00),
    background = PaperGround,
    onBackground = CocoaInk,
    surface = PaperGround,
    onSurface = CocoaInk,
    surfaceVariant = PaperHigh,
    onSurfaceVariant = CocoaMuted,
    surfaceContainerLowest = PaperCard,
    surfaceContainerLow = PaperLow,
    surfaceContainer = PaperContainer,
    surfaceContainerHigh = PaperHigh,
    surfaceContainerHighest = PaperHighest,
    surfaceBright = PaperCard,
    surfaceDim = PaperHighest,
    inverseSurface = Color(0xFF3A2C25),
    inverseOnSurface = Color(0xFFFFF8EF),
    inversePrimary = Color(0xFFFF9C82),
    outline = PaperLineStrong,
    outlineVariant = PaperLine,
    error = Color(0xFFD7263D),
    onError = Color.White,
    errorContainer = BerrySoft,
    onErrorContainer = Color(0xFF5C0A1E),
    scrim = Color(0xFF1C1916)
)

private val DarkScheme = darkColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF6B2A1B),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = Mint,
    onSecondary = Color(0xFF00281A),
    secondaryContainer = Color(0xFF14503A),
    onSecondaryContainer = MintSoft,
    tertiary = Sunny,
    onTertiary = Color(0xFF3D2A00),
    tertiaryContainer = Color(0xFF5A4200),
    onTertiaryContainer = SunnySoft,
    background = NightGround,
    onBackground = CreamInk,
    surface = NightGround,
    onSurface = CreamInk,
    surfaceVariant = NightHigh,
    onSurfaceVariant = CreamMuted,
    surfaceContainerLowest = NightCard,
    surfaceContainerLow = NightLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,
    surfaceBright = NightHighest,
    surfaceDim = NightGround,
    inverseSurface = CreamInk,
    inverseOnSurface = Color(0xFF2A2521),
    inversePrimary = CoralLip,
    outline = NightLineStrong,
    outlineVariant = NightLine,
    error = Color(0xFFFF8FA6),
    onError = Color(0xFF5C0A1E),
    errorContainer = Color(0xFF6E1B33),
    onErrorContainer = BerrySoft,
    scrim = Color.Black
)

private val LumenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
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

/**
 * A candy colour used as text on the page background. The bright tone reads well on the dark
 * theme; on light paper it is deepened so it keeps at least 4.5:1 contrast.
 */
@Composable
fun accentText(color: Color): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
        color
    } else {
        Color(red = color.red * 0.5f, green = color.green * 0.5f, blue = color.blue * 0.5f, alpha = color.alpha)
    }
