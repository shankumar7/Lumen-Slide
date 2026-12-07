package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Curling-sheet palette. Flat colour only: see DESIGN.md.

// Light: rink under arena lights
internal val IceGround = Color(0xFFF5F7F7)
internal val IceLowest = Color(0xFFFFFFFF)
internal val IceLow = Color(0xFFEEF2F2)
internal val IceContainer = Color(0xFFE8EDED)
internal val IceHigh = Color(0xFFE1E7E7)
internal val IceHighest = Color(0xFFDAE1E1)
internal val GraniteInk = Color(0xFF15191B)
internal val GraniteInkMuted = Color(0xFF4E585C)
internal val HairlineLight = Color(0xFF7F898C)
internal val HairlineLightSoft = Color(0xFFCBD3D5)

// Dark: arena after hours
internal val NightGround = Color(0xFF111415)
internal val NightLowest = Color(0xFF0C0F10)
internal val NightLow = Color(0xFF171B1C)
internal val NightContainer = Color(0xFF1B2021)
internal val NightHigh = Color(0xFF242A2C)
internal val NightHighest = Color(0xFF2E3537)
internal val FrostInk = Color(0xFFE7ECEC)
internal val FrostInkMuted = Color(0xFFA8B2B5)
internal val HairlineDark = Color(0xFF768083)
internal val HairlineDarkSoft = Color(0xFF384043)

// House red and house yellow
internal val HouseRed = Color(0xFFC21F28)
internal val HouseRedLight = Color(0xFFFF8B85)
internal val HouseRedContainerLight = Color(0xFFFFDAD7)
internal val HouseRedContainerDark = Color(0xFF8C1820)
internal val HouseYellowText = Color(0xFF7A5900)
internal val HouseYellowLight = Color(0xFFF2C14E)

/** Fill for star icons in both themes. */
val StarYellow = Color(0xFFF2B705)

// Chapter pigments (identical in both themes; always paired with a tile glyph).
val ChapterGranite = Color(0xFF4F5A5F)
val ChapterEmerald = Color(0xFF1F8A4E)
val ChapterAmber = Color(0xFFC98A00)
val ChapterCopper = Color(0xFFA4532D)
val ChapterCrimson = Color(0xFFC21F28)

/** Colours used to draw the board and tile glyphs. */
@Immutable
data class BoardColors(
    val ice: Color,
    val pebble: Color,
    val cellLine: Color,
    val wall: Color,
    val wallTop: Color,
    val stopPad: Color,
    val stopPadBar: Color,
    val key: Color,
    val keyOutline: Color,
    val portalA: Color,
    val portalB: Color,
    val laser: Color,
    val laserGround: Color,
    val houseOuter: Color,
    val houseInner: Color,
    val houseWhite: Color,
    val houseLocked: Color,
    val stone: Color,
    val stoneRim: Color,
    val stoneHandle: Color,
    val sweep: Color,
    val hint: Color,
    val boardOutline: Color
)

val LightBoardColors = BoardColors(
    ice = Color(0xFFE8EFEF),
    pebble = Color(0xFFD2DCDD),
    cellLine = Color(0xFFDCE4E5),
    wall = Color(0xFF3E474B),
    wallTop = Color(0xFF59646A),
    stopPad = ChapterEmerald,
    stopPadBar = Color(0xFFDDF3E5),
    key = StarYellow,
    keyOutline = GraniteInk,
    portalA = ChapterCopper,
    portalB = Color(0xFF2B6E6A),
    laser = HouseRed,
    laserGround = Color(0xFFF8D9D6),
    houseOuter = HouseRed,
    houseInner = StarYellow,
    houseWhite = Color(0xFFFFFFFF),
    houseLocked = Color(0xFF9AA4A7),
    stone = Color(0xFF5B656B),
    stoneRim = Color(0xFF8D989D),
    stoneHandle = HouseRed,
    sweep = GraniteInk,
    hint = HouseRed,
    boardOutline = HairlineLightSoft
)

val DarkBoardColors = BoardColors(
    ice = Color(0xFF1A2123),
    pebble = Color(0xFF243032),
    cellLine = Color(0xFF212A2C),
    wall = Color(0xFF6A757A),
    wallTop = Color(0xFF8A959A),
    stopPad = Color(0xFF2FA866),
    stopPadBar = Color(0xFF0F3A22),
    key = StarYellow,
    keyOutline = Color(0xFF0C0F10),
    portalA = Color(0xFFD07A4E),
    portalB = Color(0xFF4FA39D),
    laser = Color(0xFFFF6B66),
    laserGround = Color(0xFF3A1F1F),
    houseOuter = Color(0xFFE5433F),
    houseInner = StarYellow,
    houseWhite = Color(0xFFE7ECEC),
    houseLocked = Color(0xFF5C676B),
    stone = Color(0xFF7D888E),
    stoneRim = Color(0xFFA9B3B7),
    stoneHandle = Color(0xFFE5433F),
    sweep = FrostInk,
    hint = HouseRedLight,
    boardOutline = HairlineDarkSoft
)

val LocalBoardColors = staticCompositionLocalOf { LightBoardColors }
