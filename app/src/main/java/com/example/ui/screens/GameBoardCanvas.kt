package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.PuzzleLevel
import com.example.game.TileType
import com.example.ui.theme.AnchorEmerald
import com.example.ui.theme.BeaconGold
import com.example.ui.theme.BeaconGoldGlow
import com.example.ui.theme.HazardCoral
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenCyanGlow
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeck
import com.example.ui.theme.RiftViolet
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TileFloor
import com.example.ui.theme.TileFloorAlt
import com.example.ui.theme.WallSlateSide
import com.example.ui.theme.WallSlateTop
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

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
    val animRow = remember(level.levelNumber) { Animatable(puckPos.row.toFloat()) }
    val animCol = remember(level.levelNumber) { Animatable(puckPos.col.toFloat()) }
    val trailAlpha = remember(level.levelNumber) { Animatable(0f) }
    val hazardFlash = remember(level.levelNumber) { Animatable(0f) }

    // Smoothly animate puck along slide segments (snapping cleanly across portal warps)
    LaunchedEffect(level.levelNumber, puckPos, slideEventId) {
        if (lastTrailSegments.isNotEmpty() && slideEventId > 0L) {
            trailAlpha.snapTo(0.9f)
            launch {
                trailAlpha.animateTo(0f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
            }
            for ((segIndex, segment) in lastTrailSegments.withIndex()) {
                if (segment.isEmpty()) continue
                if (segIndex > 0) {
                    // Instant warp snap to twin portal
                    animRow.snapTo(segment.first().row.toFloat())
                    animCol.snapTo(segment.first().col.toFloat())
                }
                val end = segment.last()
                val dist = abs(end.row - animRow.value) + abs(end.col - animCol.value)
                val duration = (45 + dist * 24).toInt().coerceIn(70, 210)
                coroutineScope {
                    launch {
                        animRow.animateTo(
                            end.row.toFloat(),
                            animationSpec = tween(duration, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        animCol.animateTo(
                            end.col.toFloat(),
                            animationSpec = tween(duration, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
            // Ensure final sync with logical puck position (e.g., if hazard reset back to start)
            if (animRow.value != puckPos.row.toFloat() || animCol.value != puckPos.col.toFloat()) {
                animRow.snapTo(puckPos.row.toFloat())
                animCol.snapTo(puckPos.col.toFloat())
            }
        } else {
            animRow.snapTo(puckPos.row.toFloat())
            animCol.snapTo(puckPos.col.toFloat())
        }
    }

    LaunchedEffect(hazardFlashId) {
        if (hazardFlashId > 0L) {
            hazardFlash.snapTo(0.65f)
            hazardFlash.animateTo(0f, animationSpec = tween(420))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "board_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_anim"
    )
    val spinDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_anim"
    )

    val allKeysCollected = collectedKeys.size >= level.keys.size
    val chapterAccent = level.chapter.accentColor

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        chapterAccent.copy(alpha = 0.14f),
                        ObsidianDeck
                    )
                )
            )
            .border(
                width = 1.5.dp,
                color = if (hazardFlash.value > 0.05f) {
                    HazardCoral.copy(alpha = 0.7f + hazardFlash.value * 0.3f)
                } else {
                    chapterAccent.copy(alpha = 0.38f)
                },
                shape = RoundedCornerShape(22.dp)
            )
            .padding(10.dp)
            .testTag("game_board_canvas")
            .semantics {
                contentDescription = "Puzzle board level ${level.levelNumber}. Swipe to slide the crystal puck."
            }
            .pointerInput(level.levelNumber) {
                var accumX = 0f
                var accumY = 0f
                var swipedThisDrag = false
                val threshold = 32f
                detectDragGestures(
                    onDragStart = {
                        accumX = 0f
                        accumY = 0f
                        swipedThisDrag = false
                    },
                    onDragEnd = {
                        accumX = 0f
                        accumY = 0f
                        swipedThisDrag = false
                    },
                    onDragCancel = {
                        accumX = 0f
                        accumY = 0f
                        swipedThisDrag = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (swipedThisDrag) return@detectDragGestures
                        accumX += dragAmount.x
                        accumY += dragAmount.y
                        if (abs(accumX) >= threshold || abs(accumY) >= threshold) {
                            swipedThisDrag = true
                            val dir = if (abs(accumX) > abs(accumY)) {
                                if (accumX > 0f) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (accumY > 0f) Direction.DOWN else Direction.UP
                            }
                            onSwipe(dir)
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = level.cols
            val rows = level.rows
            val cellSize = minOf(size.width / cols, size.height / rows)
            val boardW = cellSize * cols
            val boardH = cellSize * rows
            val offsetX = (size.width - boardW) / 2f
            val offsetY = (size.height - boardH) / 2f
            val gap = cellSize * 0.065f
            val tileCorner = cellSize * 0.18f

            fun cellCenter(r: Float, c: Float): Offset = Offset(
                x = offsetX + (c + 0.5f) * cellSize,
                y = offsetY + (r + 0.5f) * cellSize
            )

            // 1. Draw tiles
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val left = offsetX + c * cellSize + gap
                    val top = offsetY + r * cellSize + gap
                    val side = cellSize - gap * 2f
                    val pos = GridPos(r, c)
                    val tile = level.tileAt(r, c)

                    // Base floor cell
                    val floorColor = if ((r + c) % 2 == 0) TileFloor else TileFloorAlt
                    drawRoundRect(
                        color = floorColor,
                        topLeft = Offset(left, top),
                        size = Size(side, side),
                        cornerRadius = CornerRadius(tileCorner, tileCorner)
                    )
                    drawRoundRect(
                        color = ObsidianBorder.copy(alpha = 0.28f),
                        topLeft = Offset(left, top),
                        size = Size(side, side),
                        cornerRadius = CornerRadius(tileCorner, tileCorner),
                        style = Stroke(width = 1f)
                    )

                    val center = cellCenter(r.toFloat(), c.toFloat())

                    when (tile) {
                        TileType.WALL -> drawWallTile(left, top, side, tileCorner)
                        TileType.STOP_PAD -> drawStopPad(center, side, pulse)
                        TileType.PORTAL_A -> drawPortal(center, side, RiftViolet, spinDegrees, isPrimary = true)
                        TileType.PORTAL_B -> drawPortal(center, side, Color(0xFF38BDF8), -spinDegrees, isPrimary = false)
                        TileType.HAZARD -> drawHazard(center, side, pulse)
                        TileType.KEY -> {
                            if (pos !in collectedKeys) {
                                drawPrismKey(center, side, pulse, spinDegrees)
                            }
                        }
                        TileType.GOAL -> drawGoalBeacon(center, side, allKeysCollected, pulse)
                        TileType.EMPTY -> Unit
                    }
                }
            }

            // 2. Draw fading luminous slide trail
            if (trailAlpha.value > 0.01f && lastTrailSegments.isNotEmpty()) {
                val trailColor = if (hazardFlash.value > 0.05f) HazardCoral else LumenCyan
                for (segment in lastTrailSegments) {
                    if (segment.size < 2) continue
                    val startPt = cellCenter(segment.first().row.toFloat(), segment.first().col.toFloat())
                    val endPt = cellCenter(segment.last().row.toFloat(), segment.last().col.toFloat())
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                trailColor.copy(alpha = 0.06f * trailAlpha.value),
                                trailColor.copy(alpha = 0.65f * trailAlpha.value)
                            ),
                            start = startPt,
                            end = endPt
                        ),
                        start = startPt,
                        end = endPt,
                        strokeWidth = cellSize * 0.24f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // 3. Draw crystal puck at smoothly interpolated coordinates
            val puckCenter = cellCenter(animRow.value, animCol.value)
            drawCrystalPuck(puckCenter, cellSize, pulse)

            // 4. Draw hint chevron if requested
            if (hintDirection != null) {
                drawHintArrow(puckCenter, cellSize, hintDirection, pulse)
            }

            // 5. Subtle crimson flash vignette on hazard collision
            if (hazardFlash.value > 0.01f) {
                drawRoundRect(
                    color = HazardCoral.copy(alpha = hazardFlash.value * 0.25f),
                    topLeft = Offset(offsetX, offsetY),
                    size = Size(boardW, boardH),
                    cornerRadius = CornerRadius(18f, 18f)
                )
            }
        }
    }
}

private fun DrawScope.drawWallTile(left: Float, top: Float, side: Float, corner: Float) {
    // Sculpted 3D-like raised obsidian pillar
    drawRoundRect(
        color = WallSlateSide,
        topLeft = Offset(left, top),
        size = Size(side, side),
        cornerRadius = CornerRadius(corner, corner)
    )
    val inset = side * 0.1f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(WallSlateTop, Color(0xFF1F2B44)),
            start = Offset(left, top),
            end = Offset(left + side, top + side)
        ),
        topLeft = Offset(left + inset * 0.4f, top + inset * 0.25f),
        size = Size(side - inset * 0.8f, side - inset * 0.9f),
        cornerRadius = CornerRadius(corner * 0.78f, corner * 0.78f)
    )
    drawRoundRect(
        color = StarlightWhite.copy(alpha = 0.12f),
        topLeft = Offset(left + inset * 0.4f, top + inset * 0.25f),
        size = Size(side - inset * 0.8f, side - inset * 0.9f),
        cornerRadius = CornerRadius(corner * 0.78f, corner * 0.78f),
        style = Stroke(width = 1.5f)
    )
}

private fun DrawScope.drawStopPad(center: Offset, side: Float, pulse: Float) {
    val outerRadius = side * (0.34f + pulse * 0.03f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AnchorEmerald.copy(alpha = 0.34f), Color.Transparent),
            center = center,
            radius = side * 0.48f
        ),
        radius = side * 0.48f,
        center = center
    )
    drawCircle(
        color = AnchorEmerald.copy(alpha = 0.85f),
        radius = outerRadius,
        center = center,
        style = Stroke(width = side * 0.065f)
    )
    drawCircle(
        color = AnchorEmerald.copy(alpha = 0.45f),
        radius = side * 0.18f,
        center = center,
        style = Stroke(width = side * 0.045f)
    )
    drawCircle(
        color = AnchorEmerald,
        radius = side * 0.075f,
        center = center
    )
}

private fun DrawScope.drawPortal(
    center: Offset,
    side: Float,
    color: Color,
    rotation: Float,
    isPrimary: Boolean
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = side * 0.5f
        ),
        radius = side * 0.5f,
        center = center
    )
    rotate(degrees = rotation, pivot = center) {
        val ringR = side * 0.33f
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - ringR, center.y - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = side * 0.075f, cap = StrokeCap.Round)
        )
        drawArc(
            color = color.copy(alpha = 0.65f),
            startAngle = 180f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - ringR, center.y - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = side * 0.075f, cap = StrokeCap.Round)
        )
    }
    if (isPrimary) {
        drawCircle(color = StarlightWhite.copy(alpha = 0.85f), radius = side * 0.09f, center = center)
    } else {
        // Diamond core distinguishes Portal B from Portal A visually
        val r = side * 0.12f
        val path = Path().apply {
            moveTo(center.x, center.y - r)
            lineTo(center.x + r, center.y)
            lineTo(center.x, center.y + r)
            lineTo(center.x - r, center.y)
            close()
        }
        drawPath(path, color = StarlightWhite.copy(alpha = 0.9f))
    }
}

private fun DrawScope.drawPrismKey(center: Offset, side: Float, pulse: Float, spin: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(BeaconGold.copy(alpha = 0.38f + pulse * 0.12f), Color.Transparent),
            center = center,
            radius = side * 0.48f
        ),
        radius = side * 0.48f,
        center = center
    )
    rotate(degrees = spin * 0.35f, pivot = center) {
        val r = side * (0.25f + pulse * 0.025f)
        val diamond = Path().apply {
            moveTo(center.x, center.y - r)
            lineTo(center.x + r * 0.78f, center.y)
            lineTo(center.x, center.y + r)
            lineTo(center.x - r * 0.78f, center.y)
            close()
        }
        drawPath(diamond, color = BeaconGold)
        drawPath(diamond, color = BeaconGoldGlow, style = Stroke(width = side * 0.045f))
    }
    drawCircle(color = StarlightWhite, radius = side * 0.055f, center = center)
}

private fun DrawScope.drawHazard(center: Offset, side: Float, pulse: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(HazardCoral.copy(alpha = 0.35f + pulse * 0.16f), Color.Transparent),
            center = center,
            radius = side * 0.48f
        ),
        radius = side * 0.48f,
        center = center
    )
    val arm = side * 0.24f
    val stroke = side * 0.085f
    drawLine(
        color = HazardCoral,
        start = Offset(center.x - arm, center.y - arm),
        end = Offset(center.x + arm, center.y + arm),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = HazardCoral,
        start = Offset(center.x + arm, center.y - arm),
        end = Offset(center.x - arm, center.y + arm),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = Color(0xFFFFE4E6),
        radius = side * 0.07f,
        center = center
    )
}

private fun DrawScope.drawGoalBeacon(
    center: Offset,
    side: Float,
    unlocked: Boolean,
    pulse: Float
) {
    val baseColor = if (unlocked) BeaconGold else BeaconGold.copy(alpha = 0.32f)
    if (unlocked) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BeaconGold.copy(alpha = 0.55f), Color.Transparent),
                center = center,
                radius = side * (0.52f + pulse * 0.08f)
            ),
            radius = side * (0.52f + pulse * 0.08f),
            center = center
        )
        // Expanding halo ring
        drawCircle(
            color = BeaconGoldGlow.copy(alpha = (1f - pulse) * 0.65f),
            radius = side * (0.28f + pulse * 0.18f),
            center = center,
            style = Stroke(width = side * 0.045f)
        )
    }

    val r = side * (if (unlocked) 0.30f else 0.26f)
    val beacon = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r, center.y)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r, center.y)
        close()
    }
    if (unlocked) {
        drawPath(
            path = beacon,
            brush = Brush.radialGradient(
                colors = listOf(StarlightWhite, BeaconGoldGlow, BeaconGold),
                center = center,
                radius = r
            )
        )
    } else {
        drawPath(
            path = beacon,
            color = baseColor,
            style = Stroke(width = side * 0.065f)
        )
        // Small inner lock dot indicating keys needed
        drawCircle(
            color = BeaconGold.copy(alpha = 0.55f),
            radius = side * 0.075f,
            center = center
        )
    }
}

private fun DrawScope.drawCrystalPuck(center: Offset, cellSize: Float, pulse: Float) {
    val radius = cellSize * 0.34f
    // Outer cyan bloom
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LumenCyan.copy(alpha = 0.55f + pulse * 0.12f), Color.Transparent),
            center = center,
            radius = cellSize * 0.56f
        ),
        radius = cellSize * 0.56f,
        center = center
    )
    // Main crystal body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(StarlightWhite, LumenCyanGlow, LumenCyan, Color(0xFF0891B2)),
            center = Offset(center.x - radius * 0.22f, center.y - radius * 0.22f),
            radius = radius * 1.25f
        ),
        radius = radius,
        center = center
    )
    // Crisp specular edge
    drawCircle(
        color = StarlightWhite.copy(alpha = 0.85f),
        radius = radius * 0.92f,
        center = center,
        style = Stroke(width = cellSize * 0.04f)
    )
}

private fun DrawScope.drawHintArrow(
    puckCenter: Offset,
    cellSize: Float,
    direction: Direction,
    pulse: Float
) {
    val dist = cellSize * (0.48f + pulse * 0.10f)
    val tip = Offset(
        x = puckCenter.x + direction.dc * dist,
        y = puckCenter.y + direction.dr * dist
    )
    val arrowSize = cellSize * 0.16f
    val path = Path().apply {
        when (direction) {
            Direction.UP -> {
                moveTo(tip.x, tip.y - arrowSize)
                lineTo(tip.x + arrowSize, tip.y + arrowSize * 0.5f)
                lineTo(tip.x - arrowSize, tip.y + arrowSize * 0.5f)
            }
            Direction.DOWN -> {
                moveTo(tip.x, tip.y + arrowSize)
                lineTo(tip.x + arrowSize, tip.y - arrowSize * 0.5f)
                lineTo(tip.x - arrowSize, tip.y - arrowSize * 0.5f)
            }
            Direction.LEFT -> {
                moveTo(tip.x - arrowSize, tip.y)
                lineTo(tip.x + arrowSize * 0.5f, tip.y - arrowSize)
                lineTo(tip.x + arrowSize * 0.5f, tip.y + arrowSize)
            }
            Direction.RIGHT -> {
                moveTo(tip.x + arrowSize, tip.y)
                lineTo(tip.x - arrowSize * 0.5f, tip.y - arrowSize)
                lineTo(tip.x - arrowSize * 0.5f, tip.y + arrowSize)
            }
        }
        close()
    }
    drawPath(path, color = BeaconGoldGlow)
    drawPath(path, color = BeaconGold, style = Stroke(width = 2f))
}
