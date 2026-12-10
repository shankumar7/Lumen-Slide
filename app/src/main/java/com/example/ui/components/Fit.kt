package com.example.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import kotlin.math.roundToInt

/**
 * One line of text that shrinks its font (down to [minScale] of the style's size) until it
 * fits the width it is given, so labels never wrap or get cut on small screens or with
 * large system text.
 */
@Composable
fun FitText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    minScale: Float = 0.6f
) {
    val base = LocalTextStyle.current.merge(style)
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val maxWidth = constraints.maxWidth
        val fitted = remember(text, base, maxWidth) {
            if (maxWidth == Constraints.Infinity || !base.fontSize.isSpecified) return@remember base
            var scale = 1f
            var candidate = base
            while (scale > minScale) {
                val width = measurer.measure(text, candidate, maxLines = 1, softWrap = false).size.width
                if (width <= maxWidth) break
                scale = maxOf(minScale, scale * 0.92f)
                candidate = base.copy(
                    fontSize = base.fontSize * scale,
                    letterSpacing = if (base.letterSpacing.isSpecified) base.letterSpacing * scale else TextUnit.Unspecified
                )
            }
            candidate
        }
        Text(
            text = text,
            style = fitted,
            color = color,
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Lays out [content] and, when it is taller than the space given, scales it down from the top
 * centre so it fits without scrolling. Before scaling it re-lays the content out wider (by the
 * inverse of the scale), so text re-wraps into fewer lines and the result still fills the width.
 */
@Composable
fun FitToHeight(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    SubcomposeLayout(modifier) { constraints ->
        val maxW = constraints.maxWidth
        fun measureAt(width: Int, slot: Any) = subcompose(slot, content).first().measure(
            Constraints(minWidth = 0, maxWidth = width, minHeight = 0, maxHeight = Constraints.Infinity)
        )
        var placeable = measureAt(maxW, "natural")
        var scale = 1f
        if (constraints.hasBoundedHeight && placeable.height > constraints.maxHeight && maxW != Constraints.Infinity) {
            val first = constraints.maxHeight / placeable.height.toFloat()
            val wide = measureAt((maxW / first).roundToInt(), "wide")
            placeable = wide
            scale = minOf(1f, constraints.maxHeight / wide.height.toFloat(), maxW / wide.width.toFloat())
        }
        val width = constraints.constrainWidth((placeable.width * scale).roundToInt())
        val height = constraints.constrainHeight((placeable.height * scale).roundToInt())
        layout(width, height) {
            placeable.placeWithLayer(((width - placeable.width) / 2f).roundToInt(), 0) {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0.5f, 0f)
            }
        }
    }
}
