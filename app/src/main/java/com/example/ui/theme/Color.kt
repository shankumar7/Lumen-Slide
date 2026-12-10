package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Playful palette: warm paper grounds and flat candy colours. Every bright colour has a darker
// "lip" shade used for the chunky 3D edge under buttons and cards. No gradients: see DESIGN.md.

// Light: warm paper
internal val PaperGround = Color(0xFFFFF8EF)
internal val PaperCard = Color(0xFFFFFFFF)
internal val PaperLow = Color(0xFFFDF1E3)
internal val PaperContainer = Color(0xFFF8EADA)
internal val PaperHigh = Color(0xFFF2E2CF)
internal val PaperHighest = Color(0xFFEAD7C1)
internal val CocoaInk = Color(0xFF3A2C25)
internal val CocoaMuted = Color(0xFF85736A)
internal val PaperLine = Color(0xFFEBDCCB)
internal val PaperLineStrong = Color(0xFFB9A595)

// Dark: cosy night
internal val NightGround = Color(0xFF1C1916)
internal val NightCard = Color(0xFF2A2521)
internal val NightLow = Color(0xFF231F1C)
internal val NightContainer = Color(0xFF2F2A25)
internal val NightHigh = Color(0xFF3A332D)
internal val NightHighest = Color(0xFF453D36)
internal val CreamInk = Color(0xFFF8EFE4)
internal val CreamMuted = Color(0xFFBFB0A2)
internal val NightLine = Color(0xFF433B34)
internal val NightLineStrong = Color(0xFF7C6E62)

// Candy colours and their lips
val Coral = Color(0xFFFF6B4A)
val CoralLip = Color(0xFFD94E2F)
val CoralSoft = Color(0xFFFFE2D9)
val Mint = Color(0xFF2FC48A)
val MintLip = Color(0xFF1E9E6C)
val MintSoft = Color(0xFFD6F5E8)
val Sunny = Color(0xFFFFC23D)
val SunnyLip = Color(0xFFE09B12)
val SunnySoft = Color(0xFFFFF0C9)
val Sky = Color(0xFF3FB3F0)
val SkyLip = Color(0xFF2490CC)
val SkySoft = Color(0xFFD9F0FC)
val Berry = Color(0xFFF2547A)
val BerryLip = Color(0xFFC93A5D)
val BerrySoft = Color(0xFFFFDCE5)
val Tangerine = Color(0xFFFF8C3A)
val TangerineLip = Color(0xFFD96B1C)

/** Fill for star icons in both themes. */
val StarYellow = Color(0xFFFFC23D)

// Chapter colours (identical in both themes; always paired with a tile glyph and a name).
val ChapterDawn = Sky
val ChapterEmerald = Mint
val ChapterAmber = Color(0xFFFFB020)
val ChapterCopper = Tangerine
val ChapterCrimson = Berry

/** The darker edge colour for a candy colour, used for chunky 3D lips. */
fun lipFor(color: Color): Color = when (color) {
    Coral -> CoralLip
    Mint -> MintLip
    Sunny -> SunnyLip
    Sky -> SkyLip
    Berry -> BerryLip
    Tangerine -> TangerineLip
    ChapterAmber -> Color(0xFFD98E00)
    else -> Color(
        red = color.red * 0.8f,
        green = color.green * 0.8f,
        blue = color.blue * 0.8f,
        alpha = color.alpha
    )
}

/**
 * Text and icon colour for content drawn on a bright candy [face]. White only when it reads
 * clearly (4.5:1); otherwise a deep ink of the same hue, so labels never blend into the fill.
 */
fun inkOn(face: Color): Color {
    val white = (1.05f) / (face.luminance() + 0.05f)
    if (white >= 4.5f) return Color.White
    return Color(red = face.red * 0.26f, green = face.green * 0.26f, blue = face.blue * 0.26f, alpha = 1f)
}

/** Colours used to draw the board and tile glyphs. */
@Immutable
data class BoardColors(
    val ice: Color,
    val iceAlt: Color,
    val frame: Color,
    val frameLip: Color,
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
    val stoneShade: Color,
    val stoneHandle: Color,
    val face: Color,
    val cheek: Color,
    val sweep: Color,
    val hint: Color
)

val LightBoardColors = BoardColors(
    ice = Color(0xFFEAF6FC),
    iceAlt = Color(0xFFDFF0F9),
    frame = PaperCard,
    frameLip = PaperLine,
    wall = Color(0xFF9C8B80),
    wallTop = Color(0xFFB8A89C),
    stopPad = Mint,
    stopPadBar = Color.White,
    key = Sunny,
    keyOutline = SunnyLip,
    portalA = Tangerine,
    portalB = Sky,
    laser = Berry,
    laserGround = BerrySoft,
    houseOuter = Coral,
    houseInner = Sunny,
    houseWhite = Color.White,
    houseLocked = Color(0xFFB7C6CF),
    stone = Color(0xFF8FA3B0),
    stoneShade = Color(0xFF6F8594),
    stoneHandle = Coral,
    face = CocoaInk,
    cheek = Color(0xFFFF9C8A),
    sweep = Color(0xFF8FBFD8),
    hint = Coral
)

val DarkBoardColors = BoardColors(
    ice = Color(0xFF233038),
    iceAlt = Color(0xFF1E2A31),
    frame = NightCard,
    frameLip = Color(0xFF14110F),
    wall = Color(0xFF7D6E64),
    wallTop = Color(0xFF998A7F),
    stopPad = Mint,
    stopPadBar = Color(0xFF103B2A),
    key = Sunny,
    keyOutline = SunnyLip,
    portalA = Tangerine,
    portalB = Sky,
    laser = Berry,
    laserGround = Color(0xFF4A2530),
    houseOuter = Coral,
    houseInner = Sunny,
    houseWhite = CreamInk,
    houseLocked = Color(0xFF5B6B74),
    stone = Color(0xFFA7B8C3),
    stoneShade = Color(0xFF7D909C),
    stoneHandle = Coral,
    face = Color(0xFF221A16),
    cheek = Color(0xFFFF9C8A),
    sweep = Color(0xFF4F7488),
    hint = Sunny
)

val LocalBoardColors = staticCompositionLocalOf { LightBoardColors }
