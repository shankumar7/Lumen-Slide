package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/** A rounded bubble with a tail on its left edge, pointing back at Pebble. */
@Composable
fun SpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    edge: Color = MaterialTheme.colorScheme.outlineVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    maxLines: Int = 3
) {
    val shape = RoundedCornerShape(18.dp)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .size(width = 12.dp, height = 20.dp)
                .offset(x = 2.dp)
                .zIndex(1f)
        ) {
            val tail = Path().apply {
                moveTo(size.width, 0f)
                lineTo(0f, size.height / 2f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(tail, color)
            val outline = Path().apply {
                moveTo(size.width, 0f)
                lineTo(0f, size.height / 2f)
                lineTo(size.width, size.height)
            }
            drawPath(outline, edge, style = Stroke(width = 2.dp.toPx()))
            // Cover the bubble's border where the tail joins it
            drawLine(color, Offset(size.width, 2.dp.toPx()), Offset(size.width, size.height - 2.dp.toPx()), 3.dp.toPx())
        }
        Box(
            modifier = Modifier
                .background(color, shape)
                .border(2.dp, edge, shape)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(text = text, style = style, color = textColor, maxLines = maxLines)
        }
    }
}
