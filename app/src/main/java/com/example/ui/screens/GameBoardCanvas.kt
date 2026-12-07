package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.PuzzleLevel
import com.example.game.TileType
import com.example.ui.components.drawStone
import com.example.ui.components.drawTile
import com.example.ui.theme.BoardColors
import com.example.ui.theme.LocalBoardColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Strong ease-out: the stone leaves instantly and settles into its stop. */
private val SlideEasing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

@Composable
fun GameBoardCanvas(
    level: PuzzleLevel,
    puckPos: GridPos,
    collectedKeys: Set<GridPos>,
    lastTrailSegments: List<List<GridPos>>,
    slideEventId: Long,
    hintDirection: Direction?,
    hazardFlashId: Long,
    onSwipe: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBoardColors.current
    val currentOnSwipe = rememberUpdatedState(onSwipe)

    val animRow = remember(level) { Animatable(puckPos.row.toFloat()) }
    val animCol = remember(level) { Animatable(puckPos.col.toFloat()) }
    val sweepAlpha = remember(level) { Animatable(0f) }
    val hazardFlash = remember(level) { Animatable(0f) }

    LaunchedEffect(level, puckPos, slideEventId) {
        if (lastTrailSegments.isNotEmpty() && slideEventId > 0L) {
            sweepAlpha.snapTo(1f)
            for ((index, segment) in lastTrailSegments.withIndex()) {
                if (segment.isEmpty()) continue
                if (index > 0) {
                    // Portal hop: cut straight to the twin portal.
                    animRow.snapTo(segment.first().row.toFloat())
                    animCol.snapTo(segment.first().col.toFloat())
                }
                val end = segment.last()
                val distance = abs(end.row - animRow.value) + abs(end.col - animCol.value)
                val duration = (90 + distance * 22).toInt().coerceIn(90, 260)
                coroutineScope {
                    launch { animRow.animateTo(end.row.toFloat(), tween(duration, easing = SlideEasing)) }
                    launch { animCol.animateTo(end.col.toFloat(), tween(duration, easing = SlideEasing)) }
                }
            }
            // A laser hit returns the stone to the start after the fatal slide.
            animRow.snapTo(puckPos.row.toFloat())
            animCol.snapTo(puckPos.col.toFloat())
            sweepAlpha.animateTo(0f, tween(600, easing = LinearEasing))
        } else {
            sweepAlpha.snapTo(0f)
            animRow.snapTo(puckPos.row.toFloat())
            animCol.snapTo(puckPos.col.toFloat())
        }
    }

    LaunchedEffect(hazardFlashId) {
        if (hazardFlashId > 0L) {
            hazardFlash.snapTo(1f)
            hazardFlash.animateTo(0f, tween(360, easing = LinearEasing))
        }
    }

    val houseUnlocked = collectedKeys.size >= level.keys.size
    val boardShape = RoundedCornerShape(16.dp)

    Canvas(
        modifier = modifier
            .clip(boardShape)
            .testTag("game_board_canvas")
            .semantics {
                contentDescription = "Board for level ${level.levelNumber}. Swipe to slide the stone."
            }
            .pointerInput(level) {
                var accumX = 0f
                var accumY = 0f
                var fired = false
                val threshold = 24.dp.toPx()
                detectDragGestures(
                    onDragStart = { accumX = 0f; accumY = 0f; fired = false },
                    onDragEnd = { fired = false },
                    onDragCancel = { fired = false },
                    onDrag = { change, drag ->
                        change.consume()
                        if (fired) return@detectDragGestures
                        accumX += drag.x
                        accumY += drag.y
                        if (abs(accumX) >= threshold || abs(accumY) >= threshold) {
                            fired = true
                            val direction = if (abs(accumX) > abs(accumY)) {
                                if (accumX > 0f) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (accumY > 0f) Direction.DOWN else Direction.UP
                            }
                            currentOnSwipe.value(direction)
                        }
                    }
                )
            }
    ) {
        val cell = minOf(size.width / level.cols, size.height / level.rows)
        val boardW = cell * level.cols
        val boardH = cell * level.rows
        val origin = Offset((size.width - boardW) / 2f, (size.height - boardH) / 2f)

        drawIce(colors, origin, cell, level.rows, level.cols)

        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                val tile = level.tileAt(r, c)
                if (tile == TileType.EMPTY) continue
                if (tile == TileType.KEY && GridPos(r, c) in collectedKeys) continue
                val topLeft = origin + Offset(c * cell, r * cell)
                drawTile(colors, tile, topLeft, cell, houseUnlocked)
            }
        }

        if (sweepAlpha.value > 0.01f) {
            drawSweepMarks(colors, lastTrailSegments, origin, cell, sweepAlpha.value)
        }

        val stoneCenter = origin + Offset((animCol.value + 0.5f) * cell, (animRow.value + 0.5f) * cell)
        drawStone(colors, stoneCenter, cell)

        if (hintDirection != null) {
            drawHintChevron(colors, stoneCenter, cell, hintDirection)
        }

        if (hazardFlash.value > 0.01f) {
            drawRect(colors.laser.copy(alpha = 0.22f * hazardFlash.value), origin, Size(boardW, boardH))
        }

        drawRoundRect(
            color = colors.boardOutline,
            topLeft = origin,
            size = Size(boardW, boardH),
            cornerRadius = CornerRadius(16.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/** Pebbled ice: a flat sheet, faint cell lines and a few fixed pebble dots per cell. */
private fun DrawScope.drawIce(colors: BoardColors, origin: Offset, cell: Float, rows: Int, cols: Int) {
    drawRect(colors.ice, origin, Size(cell * cols, cell * rows))
    val line = 1.dp.toPx()
    for (c in 1 until cols) {
        val x = origin.x + c * cell
        drawLine(colors.cellLine, Offset(x, origin.y), Offset(x, origin.y + rows * cell), line)
    }
    for (r in 1 until rows) {
        val y = origin.y + r * cell
        drawLine(colors.cellLine, Offset(origin.x, y), Offset(origin.x + cols * cell, y), line)
    }
    val dot = cell * 0.035f
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            // Deterministic positions so the pebble pattern never shimmers between frames.
            val seed = (r * 73 + c * 151) % 97
            for (i in 0 until 3) {
                val fx = ((seed * (i + 3) * 37) % 100) / 100f
                val fy = ((seed * (i + 5) * 53) % 100) / 100f
                drawCircle(
                    colors.pebble,
                    dot,
                    origin + Offset((c + 0.15f + fx * 0.7f) * cell, (r + 0.15f + fy * 0.7f) * cell)
                )
            }
        }
    }
}

/** Two thin parallel lines along each slide segment, like a sweeper's broom marks. */
private fun DrawScope.drawSweepMarks(
    colors: BoardColors,
    segments: List<List<GridPos>>,
    origin: Offset,
    cell: Float,
    alpha: Float
) {
    val stroke = 1.5.dp.toPx()
    val gap = cell * 0.12f
    for (segment in segments) {
        if (segment.size < 2) continue
        val start = origin + Offset((segment.first().col + 0.5f) * cell, (segment.first().row + 0.5f) * cell)
        val end = origin + Offset((segment.last().col + 0.5f) * cell, (segment.last().row + 0.5f) * cell)
        val horizontal = segment.first().row == segment.last().row
        val shift = if (horizontal) Offset(0f, gap) else Offset(gap, 0f)
        val color = colors.sweep.copy(alpha = 0.28f * alpha)
        drawLine(color, start + shift, end + shift, stroke, StrokeCap.Round)
        drawLine(color, start - shift, end - shift, stroke, StrokeCap.Round)
    }
}

private fun DrawScope.drawHintChevron(
    colors: BoardColors,
    stoneCenter: Offset,
    cell: Float,
    direction: Direction
) {
    val dx = direction.dc.toFloat()
    val dy = direction.dr.toFloat()
    val tip = stoneCenter + Offset(dx * cell * 0.62f, dy * cell * 0.62f)
    val back = cell * 0.2f
    val spread = cell * 0.18f
    val base = tip - Offset(dx * back, dy * back)
    val perp = Offset(-dy, dx)
    val chevron = Path().apply {
        moveTo(base.x + perp.x * spread, base.y + perp.y * spread)
        lineTo(tip.x, tip.y)
        lineTo(base.x - perp.x * spread, base.y - perp.y * spread)
    }
    drawPath(
        chevron,
        colors.hint,
        style = Stroke(width = cell * 0.08f, cap = StrokeCap.Round)
    )
}
