package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.Chapter
import com.example.game.TileType
import com.example.ui.theme.BoardColors
import com.example.ui.theme.LocalBoardColors

/*
 * Chunky tile drawings shared by the board, the legend and the chapter badges.
 * Every function draws inside the square cell whose top-left is [topLeft] and side is [side].
 * Shapes carry meaning on their own so colour is never the only cue.
 */

/** A raised block: darker lip underneath, lighter face on top. */
private fun DrawScope.drawBlock(face: Color, lip: Color, topLeft: Offset, side: Float, inset: Float, radius: Float) {
    val lipH = side * 0.1f
    val w = side - inset * 2
    val h = side - inset * 2 - lipH
    val origin = topLeft + Offset(inset, inset)
    drawRoundRect(lip, origin + Offset(0f, lipH), Size(w, h), CornerRadius(radius))
    drawRoundRect(face, origin, Size(w, h), CornerRadius(radius))
}

fun DrawScope.drawWallTile(colors: BoardColors, topLeft: Offset, side: Float) {
    drawBlock(colors.wallTop, colors.wall, topLeft, side, side * 0.05f, side * 0.2f)
    // Two little chips so walls read as stone blocks
    val c = topLeft + Offset(side / 2f, side * 0.44f)
    val chip = Color.Black.copy(alpha = 0.14f)
    drawCircle(chip, side * 0.07f, c + Offset(-side * 0.16f, -side * 0.1f))
    drawCircle(chip, side * 0.05f, c + Offset(side * 0.18f, side * 0.08f))
}

fun DrawScope.drawStopPadTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val padSide = side * 0.64f
    val padTopLeft = topLeft + Offset((side - padSide) / 2f, (side - padSide) / 2f - side * 0.03f)
    val lip = side * 0.07f
    drawRoundRect(
        color = com.example.ui.theme.lipFor(colors.stopPad),
        topLeft = padTopLeft + Offset(0f, lip),
        size = Size(padSide, padSide),
        cornerRadius = CornerRadius(padSide * 0.3f)
    )
    drawRoundRect(colors.stopPad, padTopLeft, Size(padSide, padSide), CornerRadius(padSide * 0.3f))
    val barH = padSide * 0.16f
    drawRoundRect(
        color = colors.stopPadBar,
        topLeft = padTopLeft + Offset(padSide * 0.22f, (padSide - barH) / 2f),
        size = Size(padSide * 0.56f, barH),
        cornerRadius = CornerRadius(barH / 2f)
    )
}

fun DrawScope.drawKeyTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val c = topLeft + Offset(side / 2f, side / 2f)
    val r = side * 0.3f
    val gem = Path().apply {
        moveTo(c.x, c.y - r)
        lineTo(c.x + r * 0.8f, c.y - r * 0.1f)
        lineTo(c.x, c.y + r)
        lineTo(c.x - r * 0.8f, c.y - r * 0.1f)
        close()
    }
    drawPath(gem, colors.keyOutline)
    val inner = Path().apply {
        moveTo(c.x, c.y - r * 0.78f)
        lineTo(c.x + r * 0.6f, c.y - r * 0.1f)
        lineTo(c.x, c.y + r * 0.62f)
        lineTo(c.x - r * 0.6f, c.y - r * 0.1f)
        close()
    }
    drawPath(inner, colors.key)
    // Sparkle
    drawLine(Color.White.copy(alpha = 0.85f), c + Offset(-r * 0.32f, -r * 0.18f), c + Offset(-r * 0.12f, -r * 0.42f), side * 0.045f, StrokeCap.Round)
}

fun DrawScope.drawPortalTile(colors: BoardColors, topLeft: Offset, side: Float, isPairA: Boolean) {
    val c = topLeft + Offset(side / 2f, side / 2f)
    val stroke = side * 0.1f
    if (isPairA) {
        val color = colors.portalA
        drawCircle(color.copy(alpha = 0.22f), side * 0.38f, c)
        drawCircle(color, side * 0.28f, c, style = Stroke(stroke))
        drawCircle(color, side * 0.09f, c)
    } else {
        val color = colors.portalB
        val s = side * 0.6f
        drawRoundRect(color.copy(alpha = 0.22f), c - Offset(side * 0.38f, side * 0.38f), Size(side * 0.76f, side * 0.76f), CornerRadius(side * 0.22f))
        drawRoundRect(color, c - Offset(s / 2f, s / 2f), Size(s, s), CornerRadius(s * 0.28f), style = Stroke(stroke))
        val inner = side * 0.17f
        drawRoundRect(color, c - Offset(inner / 2f, inner / 2f), Size(inner, inner), CornerRadius(inner * 0.3f))
    }
}

fun DrawScope.drawLaserTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val inset = side * 0.1f
    drawRoundRect(
        color = colors.laserGround,
        topLeft = topLeft + Offset(inset, inset),
        size = Size(side - inset * 2, side - inset * 2),
        cornerRadius = CornerRadius(side * 0.22f)
    )
    val a = side * 0.32f
    val b = side * 0.68f
    val w = side * 0.12f
    drawLine(colors.laser, topLeft + Offset(a, a), topLeft + Offset(b, b), w, StrokeCap.Round)
    drawLine(colors.laser, topLeft + Offset(b, a), topLeft + Offset(a, b), w, StrokeCap.Round)
}

/** The house: a target. Dashed-looking grey rings while keys are still missing. */
fun DrawScope.drawHouseTile(colors: BoardColors, topLeft: Offset, side: Float, unlocked: Boolean) {
    val c = topLeft + Offset(side / 2f, side / 2f)
    val outer = side * 0.43f
    if (unlocked) {
        drawCircle(com.example.ui.theme.lipFor(colors.houseOuter), outer, c + Offset(0f, side * 0.04f))
        drawCircle(colors.houseOuter, outer, c)
        drawCircle(colors.houseWhite, outer * 0.7f, c)
        drawCircle(colors.houseInner, outer * 0.46f, c)
        drawCircle(colors.houseWhite, outer * 0.17f, c)
    } else {
        val stroke = Stroke(width = side * 0.06f, cap = StrokeCap.Round)
        drawCircle(colors.houseLocked, outer, c, style = stroke)
        drawCircle(colors.houseLocked, outer * 0.58f, c, style = stroke)
        drawCircle(colors.houseLocked, outer * 0.17f, c)
    }
}

/** The stone on the board is Pebble. */
fun DrawScope.drawStone(colors: BoardColors, center: Offset, cellSide: Float, mood: PebbleMood = PebbleMood.HAPPY) {
    drawPebble(colors, center + Offset(0f, cellSide * 0.04f), cellSide * 0.34f, mood)
}

/** Draws one tile type centred in a cell; EMPTY draws nothing. */
fun DrawScope.drawTile(
    colors: BoardColors,
    type: TileType,
    topLeft: Offset,
    side: Float,
    houseUnlocked: Boolean = true
) {
    when (type) {
        TileType.WALL -> drawWallTile(colors, topLeft, side)
        TileType.STOP_PAD -> drawStopPadTile(colors, topLeft, side)
        TileType.KEY -> drawKeyTile(colors, topLeft, side)
        TileType.PORTAL_A -> drawPortalTile(colors, topLeft, side, isPairA = true)
        TileType.PORTAL_B -> drawPortalTile(colors, topLeft, side, isPairA = false)
        TileType.HAZARD -> drawLaserTile(colors, topLeft, side)
        TileType.GOAL -> drawHouseTile(colors, topLeft, side, houseUnlocked)
        TileType.EMPTY -> Unit
    }
}

/** A tile glyph on its own, for legends and badges. Pass [tint] to recolour the glyph's main pigment. */
@Composable
fun TileGlyph(
    type: TileType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color? = null
) {
    val base = LocalBoardColors.current
    val colors = if (tint == null) base else base.copy(
        wall = tint.copy(alpha = 0.7f),
        wallTop = tint,
        stopPad = tint,
        stopPadBar = if (tint == Color.White) Color.Black.copy(alpha = 0.25f) else Color.White,
        key = tint,
        keyOutline = tint.copy(alpha = 0.7f),
        portalA = tint,
        portalB = tint,
        laser = tint,
        laserGround = tint.copy(alpha = 0.22f),
        houseOuter = tint
    )
    Canvas(modifier = modifier.size(size)) {
        drawTile(colors, type, Offset.Zero, this.size.minDimension)
    }
}

/** Pebble as a small glyph for legends. */
@Composable
fun StoneGlyph(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Mascot(mood = PebbleMood.HAPPY, size = size, modifier = modifier, still = true)
}

/** The tile each chapter introduces, used as that chapter's emblem. */
fun chapterGlyph(chapter: Chapter): TileType = when (chapter) {
    Chapter.DAWN_COURTYARD -> TileType.WALL
    Chapter.EMERALD_ANCHOR -> TileType.STOP_PAD
    Chapter.AMBER_SANCTUM -> TileType.KEY
    Chapter.COPPER_RIFT -> TileType.PORTAL_A
    Chapter.CRIMSON_CROWN -> TileType.HAZARD
}
