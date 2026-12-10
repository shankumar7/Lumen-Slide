package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BoardColors
import com.example.ui.theme.LocalBoardColors
import kotlinx.coroutines.delay

/*
 * Pebble, the game's companion: a round curling stone with a face and a red handle cap.
 * The same drawing is the stone you slide on the board, so the player's piece and the
 * character cheering them on are one and the same.
 */

enum class PebbleMood { HAPPY, CHEER, THINK, OOPS }

/**
 * Draws Pebble centred on [center] with body radius [r]. [look] shifts the pupils
 * (each axis in -1..1); [blink] closes the eyes from 0 (open) to 1 (shut).
 */
fun DrawScope.drawPebble(
    colors: BoardColors,
    center: Offset,
    r: Float,
    mood: PebbleMood = PebbleMood.HAPPY,
    look: Offset = Offset.Zero,
    blink: Float = 0f
) {
    // Soft ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.12f),
        topLeft = center + Offset(-r * 0.85f, r * 0.78f),
        size = Size(r * 1.7f, r * 0.34f)
    )
    // Handle cap: a red bar with a knob, sitting on top of the head
    val capW = r * 1.0f
    val capH = r * 0.34f
    val capTop = center.y - r - capH * 0.45f
    drawRoundRect(
        color = colors.stoneHandle,
        topLeft = Offset(center.x - capW / 2f, capTop),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(capH / 2f)
    )
    drawCircle(colors.stoneHandle, capH * 0.42f, Offset(center.x + capW * 0.38f, capTop - capH * 0.05f))
    // Body, with a darker band to suggest the stone's running edge
    drawCircle(colors.stoneShade, r, center)
    drawCircle(colors.stone, r * 0.9f, center - Offset(0f, r * 0.06f))
    // Cheeks
    val cheekY = center.y + r * 0.2f
    for (side in listOf(-1f, 1f)) {
        drawOval(
            color = colors.cheek.copy(alpha = 0.75f),
            topLeft = Offset(center.x + side * r * 0.55f - r * 0.16f, cheekY - r * 0.09f),
            size = Size(r * 0.32f, r * 0.18f)
        )
    }
    // Eyes
    val eyeY = center.y - r * 0.1f
    val eyeDx = r * 0.32f
    for (side in listOf(-1f, 1f)) {
        val eyeC = Offset(center.x + side * eyeDx, eyeY)
        when {
            mood == PebbleMood.CHEER -> {
                // Happy closed eyes: upward arcs
                val arc = Path().apply {
                    moveTo(eyeC.x - r * 0.14f, eyeC.y + r * 0.04f)
                    quadraticTo(eyeC.x, eyeC.y - r * 0.16f, eyeC.x + r * 0.14f, eyeC.y + r * 0.04f)
                }
                drawPath(arc, colors.face, style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))
            }
            mood == PebbleMood.OOPS -> {
                // Squeezed eyes: > <
                val w = r * 0.12f
                val chevron = Path().apply {
                    moveTo(eyeC.x - side * w, eyeC.y - w)
                    lineTo(eyeC.x + side * w * 0.6f, eyeC.y)
                    lineTo(eyeC.x - side * w, eyeC.y + w)
                }
                drawPath(chevron, colors.face, style = Stroke(width = r * 0.085f, cap = StrokeCap.Round))
            }
            else -> {
                val h = r * 0.27f * (1f - blink.coerceIn(0f, 1f) * 0.9f)
                val w = r * 0.2f
                val lookOffset = if (mood == PebbleMood.THINK) Offset(r * 0.05f, -r * 0.06f) else
                    Offset(look.x * r * 0.06f, look.y * r * 0.06f)
                val c = eyeC + lookOffset
                drawOval(colors.face, Offset(c.x - w / 2f, c.y - h / 2f), Size(w, h))
                if (blink < 0.5f) {
                    drawCircle(Color.White, r * 0.05f, c + Offset(-w * 0.18f, -h * 0.22f))
                }
            }
        }
    }
    // Mouth
    val mouthC = Offset(center.x, center.y + r * 0.24f)
    when (mood) {
        PebbleMood.HAPPY -> {
            val smile = Path().apply {
                moveTo(mouthC.x - r * 0.16f, mouthC.y - r * 0.02f)
                quadraticTo(mouthC.x, mouthC.y + r * 0.16f, mouthC.x + r * 0.16f, mouthC.y - r * 0.02f)
            }
            drawPath(smile, colors.face, style = Stroke(width = r * 0.08f, cap = StrokeCap.Round))
        }
        PebbleMood.CHEER -> {
            val w = r * 0.42f
            val h = r * 0.34f
            val mouth = Path().apply {
                moveTo(mouthC.x - w / 2f, mouthC.y - h * 0.25f)
                lineTo(mouthC.x + w / 2f, mouthC.y - h * 0.25f)
                arcTo(Rect(mouthC.x - w / 2f, mouthC.y - h * 0.95f, mouthC.x + w / 2f, mouthC.y + h * 0.75f), 0f, 180f, false)
                close()
            }
            drawPath(mouth, colors.face)
            drawOval(
                colors.cheek,
                topLeft = Offset(mouthC.x - w * 0.22f, mouthC.y + h * 0.12f),
                size = Size(w * 0.44f, h * 0.32f)
            )
        }
        PebbleMood.THINK -> {
            drawLine(
                colors.face,
                mouthC + Offset(-r * 0.1f, r * 0.03f),
                mouthC + Offset(r * 0.1f, -r * 0.02f),
                r * 0.08f,
                StrokeCap.Round
            )
        }
        PebbleMood.OOPS -> {
            drawOval(colors.face, Offset(mouthC.x - r * 0.09f, mouthC.y - r * 0.05f), Size(r * 0.18f, r * 0.2f))
        }
    }
}

/** Pebble as a standalone character. Blinks every few seconds unless [still] is true. */
@Composable
fun Mascot(
    mood: PebbleMood,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    still: Boolean = false
) {
    val colors = LocalBoardColors.current
    val blink = remember { Animatable(0f) }
    if (!still && mood != PebbleMood.CHEER && mood != PebbleMood.OOPS) {
        LaunchedEffect(mood) {
            while (true) {
                delay(3600)
                blink.animateTo(1f, tween(70))
                blink.animateTo(0f, tween(110))
            }
        }
    }
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.36f
        drawPebble(colors, Offset(this.size.width / 2f, this.size.height * 0.55f), r, mood, blink = blink.value)
    }
}
