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
import com.example.game.TileType
import com.example.ui.theme.BoardColors
import com.example.ui.theme.LocalBoardColors

/*
 * Flat tile drawings shared by the board, the legend and the chapter list.
 * Every function draws inside the square cell whose top-left is [topLeft] and side is [side].
 * Shapes carry meaning on their own so colour is never the only cue.
 */

fun DrawScope.drawWallTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val inset = side * 0.06f
    val corner = CornerRadius(side * 0.1f)
    val blockSize = Size(side - inset * 2, side - inset * 2)
    val origin = topLeft + Offset(inset, inset)
    drawRoundRect(colors.wall, origin, blockSize, corner)
    drawRoundRect(
        color = colors.wallTop,
        topLeft = origin,
        size = Size(blockSize.width, blockSize.height * 0.2f),
        cornerRadius = corner
    )
}

fun DrawScope.drawStopPadTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val padSide = side * 0.62f
    val origin = topLeft + Offset((side - padSide) / 2f, (side - padSide) / 2f)
    drawRoundRect(colors.stopPad, origin, Size(padSide, padSide), CornerRadius(padSide * 0.18f))
    val barHeight = padSide * 0.14f
    drawRoundRect(
        color = colors.stopPadBar,
        topLeft = origin + Offset(padSide * 0.2f, (padSide - barHeight) / 2f),
        size = Size(padSide * 0.6f, barHeight),
        cornerRadius = CornerRadius(barHeight / 2f)
    )
}

fun DrawScope.drawKeyTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val c = topLeft + Offset(side / 2f, side / 2f)
    val r = side * 0.27f
    val diamond = Path().apply {
        moveTo(c.x, c.y - r)
        lineTo(c.x + r * 0.78f, c.y)
        lineTo(c.x, c.y + r)
        lineTo(c.x - r * 0.78f, c.y)
        close()
    }
    drawPath(diamond, colors.key)
    drawPath(diamond, colors.keyOutline, style = Stroke(width = side * 0.045f))
    // Facet line so the key reads as a cut prism, not a generic rhombus.
    drawLine(
        color = colors.keyOutline,
        start = Offset(c.x - r * 0.78f, c.y),
        end = Offset(c.x + r * 0.78f, c.y),
        strokeWidth = side * 0.03f
    )
}

fun DrawScope.drawPortalTile(colors: BoardColors, topLeft: Offset, side: Float, isPairA: Boolean) {
    val c = topLeft + Offset(side / 2f, side / 2f)
    val stroke = side * 0.09f
    if (isPairA) {
        drawCircle(colors.portalA, radius = side * 0.3f, center = c, style = Stroke(stroke))
        drawCircle(colors.portalA, radius = side * 0.1f, center = c)
    } else {
        val s = side * 0.56f
        drawRoundRect(
            color = colors.portalB,
            topLeft = c - Offset(s / 2f, s / 2f),
            size = Size(s, s),
            cornerRadius = CornerRadius(s * 0.22f),
            style = Stroke(stroke)
        )
        val inner = side * 0.18f
        drawRoundRect(
            color = colors.portalB,
            topLeft = c - Offset(inner / 2f, inner / 2f),
            size = Size(inner, inner),
            cornerRadius = CornerRadius(inner * 0.25f)
        )
    }
}

fun DrawScope.drawLaserTile(colors: BoardColors, topLeft: Offset, side: Float) {
    val inset = side * 0.12f
    drawRoundRect(
        color = colors.laserGround,
        topLeft = topLeft + Offset(inset, inset),
        size = Size(side - inset * 2, side - inset * 2),
        cornerRadius = CornerRadius(side * 0.12f)
    )
    val a = side * 0.3f
    val b = side * 0.7f
    val w = side * 0.1f
    drawLine(colors.laser, topLeft + Offset(a, a), topLeft + Offset(b, b), w, StrokeCap.Round)
    drawLine(colors.laser, topLeft + Offset(b, a), topLeft + Offset(a, b), w, StrokeCap.Round)
}

/** The house: the beacon drawn as a curling target. Grey outline rings while keys are missing. */
fun DrawScope.drawHouseTile(colors: BoardColors, topLeft: Offset, side: Float, unlocked: Boolean) {
    val c = topLeft + Offset(side / 2f, side / 2f)
    val outer = side * 0.42f
    if (unlocked) {
        drawCircle(colors.houseOuter, outer, c)
        drawCircle(colors.houseWhite, outer * 0.7f, c)
        drawCircle(colors.houseInner, outer * 0.45f, c)
        drawCircle(colors.houseWhite, outer * 0.16f, c)
    } else {
        val stroke = Stroke(width = side * 0.05f)
        drawCircle(colors.houseLocked, outer, c, style = stroke)
        drawCircle(colors.houseLocked, outer * 0.6f, c, style = stroke)
        drawCircle(colors.houseLocked, outer * 0.16f, c)
    }
}

/** The crystal, drawn as a curling stone seen from above. */
fun DrawScope.drawStone(colors: BoardColors, center: Offset, cellSide: Float) {
    val r = cellSide * 0.36f
    drawCircle(colors.stoneRim, r, center)
    drawCircle(colors.stone, r * 0.8f, center)
    val handleW = r * 1.0f
    val handleH = r * 0.26f
    drawRoundRect(
        color = colors.stoneHandle,
        topLeft = center - Offset(handleW / 2f, handleH / 2f),
        size = Size(handleW, handleH),
        cornerRadius = CornerRadius(handleH / 2f)
    )
    drawCircle(colors.stoneHandle, handleH * 0.75f, center + Offset(handleW * 0.32f, 0f))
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

/** A tile glyph on its own, for legends and lists. Pass [tint] to recolour the glyph's main pigment. */
@Composable
fun TileGlyph(
    type: TileType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color? = null
) {
    val base = LocalBoardColors.current
    val colors = if (tint == null) base else base.copy(
        wall = tint,
        wallTop = tint.copy(alpha = 0.75f),
        stopPad = tint,
        key = tint,
        portalA = tint,
        portalB = tint,
        laser = tint,
        houseOuter = tint
    )
    Canvas(modifier = modifier.size(size)) {
        drawTile(colors, type, Offset.Zero, this.size.minDimension)
    }
}

/** A stone glyph for legends. */
@Composable
fun StoneGlyph(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val colors = LocalBoardColors.current
    Canvas(modifier = modifier.size(size)) {
        drawStone(colors, center, this.size.minDimension)
    }
}

/** The tile each chapter introduces, used as that chapter's emblem. */
fun chapterGlyph(chapter: com.example.game.Chapter): TileType = when (chapter) {
    com.example.game.Chapter.DAWN_COURTYARD -> TileType.WALL
    com.example.game.Chapter.EMERALD_ANCHOR -> TileType.STOP_PAD
    com.example.game.Chapter.AMBER_SANCTUM -> TileType.KEY
    com.example.game.Chapter.COPPER_RIFT -> TileType.PORTAL_A
    com.example.game.Chapter.CRIMSON_CROWN -> TileType.HAZARD
}
