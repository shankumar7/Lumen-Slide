package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

/** Rounded, friendly face for everything. Static weight instances of Nunito (OFL). */
val Nunito = FontFamily(
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black)
)

/** Tabular figures so counters don't shift width as they change. */
const val TabularFigures = "tnum"

private fun nunito(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.em,
    fontFeatureSettings = TabularFigures
)

val LumenTypography = Typography(
    displayLarge = nunito(52, 58, FontWeight.Black, -0.01),
    displayMedium = nunito(42, 48, FontWeight.Black, -0.01),
    displaySmall = nunito(34, 40, FontWeight.Black),
    headlineLarge = nunito(30, 36, FontWeight.Black),
    headlineMedium = nunito(26, 32, FontWeight.ExtraBold),
    headlineSmall = nunito(22, 28, FontWeight.ExtraBold),
    titleLarge = nunito(20, 26, FontWeight.ExtraBold),
    titleMedium = nunito(17, 22, FontWeight.ExtraBold),
    titleSmall = nunito(15, 20, FontWeight.ExtraBold),
    bodyLarge = nunito(17, 24, FontWeight.SemiBold),
    bodyMedium = nunito(15, 21, FontWeight.SemiBold),
    bodySmall = nunito(13, 18, FontWeight.SemiBold),
    labelLarge = nunito(15, 20, FontWeight.ExtraBold, 0.04),
    labelMedium = nunito(13, 16, FontWeight.ExtraBold, 0.03),
    labelSmall = nunito(11, 14, FontWeight.ExtraBold, 0.05)
)
