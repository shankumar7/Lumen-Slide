package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.lipFor
import com.example.ui.theme.inkOn

/*
 * Chunky, tactile surfaces: every button and card sits on a darker "lip" that reads as a 3D edge.
 * Pressing a button pushes its face down onto the lip, so a tap feels physical.
 */

private val PressEasingMs = 90

/** Colours for a chunky button. Use [ChunkyColors.candy] for the bright filled kind. */
data class ChunkyColors(val face: Color, val lip: Color, val content: Color, val border: Color? = null) {
    companion object {
        fun candy(color: Color, content: Color = inkOn(color)) = ChunkyColors(color, lipFor(color), content)

        @Composable
        fun neutral(): ChunkyColors = ChunkyColors(
            face = MaterialTheme.colorScheme.surfaceContainerLowest,
            lip = MaterialTheme.colorScheme.outlineVariant,
            content = MaterialTheme.colorScheme.onSurface,
            border = MaterialTheme.colorScheme.outlineVariant
        )

        @Composable
        fun disabled(): ChunkyColors = ChunkyColors(
            face = MaterialTheme.colorScheme.surfaceContainerHigh,
            lip = MaterialTheme.colorScheme.surfaceContainerHighest,
            content = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        )
    }
}

/** A button whose face sits [lip] above a darker edge and sinks onto it while pressed. */
@Composable
fun ChunkyButton(
    onClick: () -> Unit,
    colors: ChunkyColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    lip: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val c = if (enabled) colors else ChunkyColors.disabled()
    val sink by animateDpAsState(if (pressed && enabled) lip else 0.dp, tween(PressEasingMs), label = "sink")
    Box(
        modifier = modifier
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        // A fixed size from the caller passes straight to the face; otherwise the face wraps its content.
        propagateMinConstraints = true
    ) {
        // Lip
        Box(
            Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(c.lip, shape)
        )
        // Face
        Row(
            modifier = Modifier
                .padding(bottom = lip)
                .offset(y = sink)
                .background(c.face, shape)
                .then(if (c.border != null) Modifier.border(2.dp, c.border, shape) else Modifier)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides c.content) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(color = c.content)) {
                    content()
                }
            }
        }
    }
}

/** A card with a 2dp outline and a thicker bottom edge, optionally tappable. */
@Composable
fun ChunkyCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    edge: Color = MaterialTheme.colorScheme.outlineVariant,
    shape: Shape = RoundedCornerShape(20.dp),
    lip: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) lip / 2 else 0.dp, tween(PressEasingMs), label = "cardSink")
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
                } else Modifier
            )
    ) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(edge, shape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lip)
                .offset(y = sink)
                .background(color, shape)
                .border(2.dp, edge, shape),
            content = content
        )
    }
}

/** A small rounded pill for stats such as a streak or star count. */
@Composable
fun StatPill(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    edge: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .border(2.dp, edge, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

/** A thick rounded progress bar with a lighter highlight band along its top. */
@Composable
fun ChunkyProgressBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    track: Color = MaterialTheme.colorScheme.surfaceContainerHigh
) {
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(track)
    ) {
        if (f > 0f) {
            Box(
                Modifier
                    .fillMaxWidth(f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color)
            ) {
                Box(
                    Modifier
                        .padding(start = height / 2, end = height / 2, top = height * 0.22f)
                        .fillMaxWidth()
                        .height(height * 0.22f)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.35f))
                )
            }
        }
    }
}

/** Centres content in a coloured rounded square, used for chapter and feature badges. */
@Composable
fun Badge(
    color: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(color),
        contentAlignment = Alignment.Center,
        content = content
    )
}
