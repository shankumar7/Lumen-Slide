package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

/** Body and UI face. */
val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold)
)

/** Scoreboard face for headlines and numbers. */
val BarlowCondensed = FontFamily(
    Font(R.font.barlowcondensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlowcondensed_bold, FontWeight.Bold)
)

/** Tabular figures so counters don't shift width as they change. */
const val TabularFigures = "tnum"

private fun condensed(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.em,
    fontFeatureSettings = TabularFigures
)

private fun barlow(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = Barlow,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.em
)

val LumenTypography = Typography(
    displayLarge = condensed(57, 60, FontWeight.Bold, -0.01),
    displayMedium = condensed(45, 50, FontWeight.Bold, -0.01),
    displaySmall = condensed(36, 42, FontWeight.Bold),
    headlineLarge = condensed(32, 38, FontWeight.Bold),
    headlineMedium = condensed(28, 34, FontWeight.SemiBold),
    headlineSmall = condensed(24, 30, FontWeight.SemiBold),
    titleLarge = condensed(22, 28, FontWeight.SemiBold),
    titleMedium = barlow(16, 22, FontWeight.SemiBold),
    titleSmall = barlow(14, 20, FontWeight.SemiBold),
    bodyLarge = barlow(16, 24, FontWeight.Normal),
    bodyMedium = barlow(14, 20, FontWeight.Normal),
    bodySmall = barlow(12, 16, FontWeight.Normal, 0.01),
    labelLarge = barlow(14, 20, FontWeight.SemiBold, 0.01),
    labelMedium = barlow(12, 16, FontWeight.Medium, 0.02),
    labelSmall = barlow(11, 16, FontWeight.Medium, 0.03)
)
