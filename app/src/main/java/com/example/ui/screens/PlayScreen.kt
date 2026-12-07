package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Direction
import com.example.game.TileType
import com.example.ui.LevelCompletion
import com.example.ui.PlayUiState
import com.example.ui.components.TileGlyph
import com.example.ui.components.pressScale
import com.example.ui.theme.StarYellow

private val SheetEnterEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayScreen(
    state: PlayUiState,
    bestMovesForLevel: Int?,
    onSwipe: (Direction) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onOpenLevelSelect: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val level = state.level

    LaunchedEffect(state.hazardFlashId) {
        if (state.hazardFlashId > 0L) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    LaunchedEffect(state.collectedKeys.size) {
        if (state.collectedKeys.isNotEmpty()) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    LaunchedEffect(state.isSolved) {
        if (state.isSolved) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun slide(direction: Direction) {
        if (!state.acceptsInput) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSwipe(direction)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("play_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back_content_desc)
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (level.isDaily) {
                                    stringResource(R.string.daily_rift)
                                } else {
                                    stringResource(R.string.level_label, level.levelNumber)
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(level.chapter.accentColor)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = level.chapter.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        if (!level.isDaily) {
                            IconButton(
                                onClick = onOpenLevelSelect,
                                modifier = Modifier.testTag("play_level_grid_button")
                            ) {
                                Icon(Icons.Rounded.GridView, contentDescription = stringResource(R.string.all_levels))
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                    Scoreboard(state = state, bestMoves = bestMovesForLevel)

                    StatusLine(state = state)

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val side = minOf(maxWidth, maxHeight)
                        GameBoardCanvas(
                            level = level,
                            puckPos = state.puckPos,
                            collectedKeys = state.collectedKeys,
                            lastTrailSegments = state.lastTrailSegments,
                            slideEventId = state.slideEventId,
                            hintDirection = state.hintDirection,
                            hazardFlashId = state.hazardFlashId,
                            onSwipe = ::slide,
                            modifier = Modifier.size(side)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionButton(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            label = stringResource(R.string.undo),
                            enabled = state.history.isNotEmpty() && state.acceptsInput,
                            onClick = onUndo,
                            modifier = Modifier.weight(1f).testTag("undo_button")
                        )
                        ActionButton(
                            icon = Icons.Rounded.Lightbulb,
                            label = when {
                                state.isComputingHint -> stringResource(R.string.hint_thinking)
                                state.hintsUsed > 0 -> stringResource(R.string.hint_count, state.hintsUsed)
                                else -> stringResource(R.string.hint)
                            },
                            enabled = !state.isComputingHint && state.acceptsInput,
                            onClick = onHint,
                            modifier = Modifier.weight(1f).testTag("hint_button")
                        )
                        ActionButton(
                            icon = Icons.Rounded.Refresh,
                            label = stringResource(R.string.restart),
                            enabled = state.acceptsInput,
                            onClick = onRestart,
                            modifier = Modifier.weight(1f).testTag("restart_button")
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PadButton(Icons.Rounded.KeyboardArrowLeft, stringResource(R.string.move_left_desc),
                            state.hintDirection == Direction.LEFT, state.acceptsInput,
                            { slide(Direction.LEFT) }, Modifier.weight(1f).testTag("dpad_left"))
                        PadButton(Icons.Rounded.KeyboardArrowUp, stringResource(R.string.move_up_desc),
                            state.hintDirection == Direction.UP, state.acceptsInput,
                            { slide(Direction.UP) }, Modifier.weight(1f).testTag("dpad_up"))
                        PadButton(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.move_down_desc),
                            state.hintDirection == Direction.DOWN, state.acceptsInput,
                            { slide(Direction.DOWN) }, Modifier.weight(1f).testTag("dpad_down"))
                        PadButton(Icons.Rounded.KeyboardArrowRight, stringResource(R.string.move_right_desc),
                            state.hintDirection == Direction.RIGHT, state.acceptsInput,
                            { slide(Direction.RIGHT) }, Modifier.weight(1f).testTag("dpad_right"))
                    }
                }
            }
        }

        ResultSheet(
            completion = state.completion,
            onReplay = onRestart,
            onNextLevel = onNextLevel,
            onLevels = onOpenLevelSelect
        )
    }
}

@Composable
private fun Scoreboard(state: PlayUiState, bestMoves: Int?) {
    val level = state.level
    val overPar = state.moves > level.parMoves
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScoreCell(stringResource(R.string.moves_label), Modifier.weight(1f)) {
                ScoreNumber("${state.moves}", if (overPar) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
            ScoreDivider()
            ScoreCell(stringResource(R.string.par_label), Modifier.weight(1f)) {
                ScoreNumber("${level.parMoves}", MaterialTheme.colorScheme.onSurface)
            }
            ScoreDivider()
            ScoreCell(stringResource(R.string.best_label), Modifier.weight(1f)) {
                ScoreNumber(bestMoves?.toString() ?: "–", MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ScoreDivider()
            ScoreCell(stringResource(R.string.stars_label), Modifier.weight(1.2f)) {
                StarRow(earned = state.projectedStars(maxOf(state.moves, 1)), size = 18.dp)
            }
        }
    }
}

@Composable
private fun ScoreDivider() {
    VerticalDivider(
        modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun ScoreCell(label: String, modifier: Modifier, value: @Composable () -> Unit) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(modifier = Modifier.height(30.dp), contentAlignment = Alignment.Center) { value() }
    }
}

@Composable
private fun ScoreNumber(text: String, color: Color) {
    Text(text = text, style = MaterialTheme.typography.headlineSmall, color = color)
}

@Composable
fun StarRow(earned: Int, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..3) {
            val got = i <= earned
            Icon(
                imageVector = if (got) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = null,
                tint = if (got) StarYellow else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(size)
            )
        }
    }
}

@Composable
private fun StatusLine(state: PlayUiState) {
    val level = state.level
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (level.keys.isNotEmpty()) {
            val all = state.collectedKeys.size >= level.keys.size
            Surface(
                shape = RoundedCornerShape(50),
                color = if (all) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TileGlyph(TileType.KEY, size = 18.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.keys_count, state.collectedKeys.size, level.keys.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (all) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        val message = state.statusMessage ?: stringResource(R.string.swipe_hint)
        if (state.isHazardAlert) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier.height(48.dp).pressScale(interaction),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PadButton(
    icon: ImageVector,
    description: String,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.medium,
        colors = if (highlighted) {
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        },
        modifier = modifier.height(56.dp).pressScale(interaction)
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(30.dp))
    }
}

/** Slides up from the bottom when a level is cleared. */
@Composable
private fun ResultSheet(
    completion: LevelCompletion?,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onLevels: () -> Unit
) {
    AnimatedVisibility(
        visible = completion != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(150))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        )
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = completion != null,
            enter = slideInVertically(tween(280, easing = SheetEnterEasing)) { it } + fadeIn(tween(160)),
            exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(180))
        ) {
            // Keep showing the last result while the sheet animates out.
            val shown = remember { arrayOfNulls<LevelCompletion>(1) }
            if (completion != null) shown[0] = completion
            val result = shown[0] ?: return@AnimatedVisibility
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .testTag("level_complete_card")
            ) {
                ResultContent(result, onReplay, onNextLevel, onLevels)
            }
        }
    }
}

@Composable
private fun ResultContent(
    result: LevelCompletion,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onLevels: () -> Unit
) {
    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StarRow(earned = result.stars, size = 44.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = when {
                result.isDaily -> stringResource(R.string.daily_cleared)
                result.hasNextLevel -> stringResource(R.string.level_complete, result.levelNumber)
                else -> stringResource(R.string.all_100_complete)
            },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.result_moves, result.moves, result.parMoves),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        val notes = buildList {
            if (result.isNewBest) add(stringResource(R.string.new_best_badge))
            if (result.isDaily && result.dailyStreak > 0) {
                add(
                    if (result.dailyStreak == 1) stringResource(R.string.streak_one_day)
                    else stringResource(R.string.streak_days, result.dailyStreak)
                )
            }
        }
        if (notes.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = notes.joinToString("  ·  "),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.tertiary,
                textAlign = TextAlign.Center
            )
        }
        if (result.hintsUsed > 0) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.hint_capped, PlayUiState.MAX_STARS_WITH_HINT),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(24.dp))
        if (result.hasNextLevel) {
            Button(
                onClick = onNextLevel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("next_level_button")
            ) {
                Text(stringResource(R.string.next_level_number, result.levelNumber + 1))
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onReplay,
                modifier = Modifier.weight(1f).height(48.dp).testTag("replay_level_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.replay))
            }
            TextButton(
                onClick = onLevels,
                modifier = Modifier.weight(1f).height(48.dp).testTag("overlay_levels_button")
            ) {
                Text(
                    if (result.isDaily) stringResource(R.string.home) else stringResource(R.string.all_levels)
                )
            }
        }
    }
}
