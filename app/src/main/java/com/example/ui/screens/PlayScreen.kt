package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Direction
import com.example.game.TileType
import com.example.ui.LevelCompletion
import com.example.ui.PlayUiState
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyCard
import com.example.ui.components.ChunkyColors
import com.example.ui.components.ChunkyProgressBar
import com.example.ui.components.Mascot
import com.example.ui.components.PebbleMood
import com.example.ui.components.SpeechBubble
import com.example.ui.components.StatPill
import com.example.ui.components.TileGlyph
import com.example.ui.components.chapterGlyph
import com.example.ui.theme.Berry
import com.example.ui.theme.Coral
import com.example.ui.theme.Mint
import com.example.ui.theme.Sky
import com.example.ui.theme.StarYellow
import com.example.ui.theme.Sunny
import com.example.ui.theme.SunnySoft
import com.example.ui.theme.Tangerine
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.components.RewardPanel
import com.example.ui.components.FitText
import com.example.ui.components.FitToHeight
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.theme.inkOn
import com.example.ui.theme.accentText
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.layout.Layout

private val SheetEnterEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

/** Ease-out with a small overshoot, so stars land with a bounce. */
private val PopEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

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

    val mood = when {
        state.isHazardAlert -> PebbleMood.OOPS
        state.isComputingHint || state.hintDirection != null -> PebbleMood.THINK
        state.isSolved -> PebbleMood.CHEER
        else -> PebbleMood.HAPPY
    }

    // No Scaffold here, so set the content colour ourselves: otherwise plain Text falls back
    // to black and disappears on the dark theme.
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            // Short phones (or large system text) get tighter spacing and smaller controls,
            // so the board keeps as much room as possible.
            val compact = maxHeight < 700.dp
            val tight = maxHeight < 600.dp
            val gap = if (tight) 6.dp else if (compact) 8.dp else 12.dp
            Column(modifier = Modifier.fillMaxSize()) {
                TopProgress(
                    state = state,
                    onBack = onBack,
                    onOpenLevelSelect = onOpenLevelSelect
                )
                Spacer(Modifier.height(if (compact) 4.dp else 10.dp))
                InfoPills(state = state, bestMoves = bestMovesForLevel)
                Spacer(Modifier.height(gap))
                PebbleSays(state = state, mood = mood, mascotSize = if (tight) 40.dp else if (compact) 48.dp else 60.dp)
                Spacer(Modifier.height(gap))

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val side = minOf(maxWidth, maxHeight - 6.dp)
                    ChunkyCard(
                        modifier = Modifier.size(width = side, height = side + 6.dp),
                        shape = RoundedCornerShape(24.dp),
                        lip = 6.dp
                    ) {
                        GameBoardCanvas(
                            level = level,
                            puckPos = state.puckPos,
                            collectedKeys = state.collectedKeys,
                            lastTrailSegments = state.lastTrailSegments,
                            slideEventId = state.slideEventId,
                            hintDirection = state.hintDirection,
                            hazardFlashId = state.hazardFlashId,
                            onSwipe = ::slide,
                            mood = if (mood == PebbleMood.THINK) PebbleMood.THINK else PebbleMood.HAPPY,
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(gap + 2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = stringResource(R.string.undo),
                        tint = Sky,
                        enabled = state.history.isNotEmpty() && state.acceptsInput,
                        onClick = onUndo,
                        height = if (compact) 46.dp else 54.dp,
                        modifier = Modifier.weight(1f).testTag("undo_button")
                    )
                    ActionButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = when {
                            state.isComputingHint -> stringResource(R.string.hint_thinking)
                            state.hintsUsed > 0 -> stringResource(R.string.hint_count, state.hintsUsed)
                            else -> stringResource(R.string.hint)
                        },
                        tint = Sunny,
                        enabled = !state.isComputingHint && state.acceptsInput,
                        onClick = onHint,
                        height = if (compact) 46.dp else 54.dp,
                        modifier = Modifier.weight(1f).testTag("hint_button")
                    )
                    ActionButton(
                        icon = Icons.Rounded.Refresh,
                        label = stringResource(R.string.restart),
                        tint = Coral,
                        enabled = state.acceptsInput,
                        onClick = onRestart,
                        height = if (compact) 46.dp else 54.dp,
                        modifier = Modifier.weight(1f).testTag("restart_button")
                    )
                }

                Spacer(Modifier.height(if (compact) 8.dp else 10.dp))

                val padHeight = if (tight) 50.dp else if (compact) 56.dp else 64.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PadButton(Icons.Rounded.KeyboardArrowLeft, stringResource(R.string.move_left_desc),
                        state.hintDirection == Direction.LEFT, state.acceptsInput,
                        { slide(Direction.LEFT) }, Modifier.weight(1f).height(padHeight).testTag("dpad_left"))
                    PadButton(Icons.Rounded.KeyboardArrowUp, stringResource(R.string.move_up_desc),
                        state.hintDirection == Direction.UP, state.acceptsInput,
                        { slide(Direction.UP) }, Modifier.weight(1f).height(padHeight).testTag("dpad_up"))
                    PadButton(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.move_down_desc),
                        state.hintDirection == Direction.DOWN, state.acceptsInput,
                        { slide(Direction.DOWN) }, Modifier.weight(1f).height(padHeight).testTag("dpad_down"))
                    PadButton(Icons.Rounded.KeyboardArrowRight, stringResource(R.string.move_right_desc),
                        state.hintDirection == Direction.RIGHT, state.acceptsInput,
                        { slide(Direction.RIGHT) }, Modifier.weight(1f).height(padHeight).testTag("dpad_right"))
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
}

/** Close button, a moves-versus-par bar, and the level grid shortcut. */
@Composable
private fun TopProgress(state: PlayUiState, onBack: () -> Unit, onOpenLevelSelect: () -> Unit) {
    val level = state.level
    val par = level.parMoves.coerceAtLeast(1)
    val barColor = when {
        state.moves <= level.parMoves -> Mint
        state.moves <= level.parMoves + 2 -> Sunny
        else -> Coral
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("play_back_button")) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = stringResource(R.string.back_content_desc),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        ChunkyProgressBar(
            fraction = state.moves / par.toFloat(),
            color = barColor,
            height = 18.dp,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.moves_of_par, state.moves, level.parMoves),
            style = MaterialTheme.typography.labelLarge,
            color = if (state.moves > level.parMoves) accentText(Coral) else MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!level.isDaily) {
            IconButton(onClick = onOpenLevelSelect, modifier = Modifier.testTag("play_level_grid_button")) {
                Icon(
                    Icons.Rounded.GridView,
                    contentDescription = stringResource(R.string.all_levels),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun InfoPills(state: PlayUiState, bestMoves: Int?) {
    val level = state.level
    // Wraps onto a second line on narrow screens rather than squeezing a pill.
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val accent = level.chapter.accentColor
        StatPill(color = accent, edge = com.example.ui.theme.lipFor(accent)) {
            TileGlyph(type = chapterGlyph(level.chapter), size = 18.dp, tint = inkOn(accent))
            Text(
                text = if (level.isDaily) stringResource(R.string.daily_rift) else stringResource(R.string.level_label, level.levelNumber),
                style = MaterialTheme.typography.labelLarge,
                color = inkOn(accent)
            )
        }
        StatPill {
            StarRow(earned = state.projectedStars(maxOf(state.moves, 1)), size = 16.dp)
        }
        if (level.keys.isNotEmpty()) {
            val all = state.collectedKeys.size >= level.keys.size
            StatPill(
                color = if (all) SunnySoft else MaterialTheme.colorScheme.surfaceContainerLowest,
                edge = if (all) Sunny else MaterialTheme.colorScheme.outlineVariant
            ) {
                TileGlyph(TileType.KEY, size = 18.dp)
                Text(
                    text = stringResource(R.string.keys_count, state.collectedKeys.size, level.keys.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (all) Color(0xFF5C4500) else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (bestMoves != null) {
            Text(
                text = stringResource(R.string.best_pill, bestMoves),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .padding(start = 2.dp)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}

@Composable
private fun PebbleSays(state: PlayUiState, mood: PebbleMood, mascotSize: Dp) {
    val level = state.level
    val message = state.statusMessage ?: when {
        level.keys.isEmpty() -> stringResource(R.string.pebble_swipe)
        state.collectedKeys.size >= level.keys.size -> stringResource(R.string.pebble_keys_done)
        else -> stringResource(R.string.pebble_keys)
    }
    // No fixed height: the bubble grows with large system text instead of cutting lines off.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = mascotSize + 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Mascot(mood = mood, size = mascotSize)
        SpeechBubble(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            color = if (state.isHazardAlert) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
            edge = if (state.isHazardAlert) Berry else MaterialTheme.colorScheme.outlineVariant,
            textColor = if (state.isHazardAlert) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StarRow(earned: Int, size: Dp, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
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
private fun ActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    height: Dp,
    modifier: Modifier = Modifier
) {
    ChunkyButton(
        onClick = onClick,
        enabled = enabled,
        colors = ChunkyColors.neutral(),
        contentPadding = PaddingValues(horizontal = 6.dp),
        modifier = modifier.height(height)
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) tint else MaterialTheme.colorScheme.outline, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(5.dp))
        FitText(label)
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
    ChunkyButton(
        onClick = onClick,
        enabled = enabled,
        colors = if (highlighted) ChunkyColors.candy(Sunny) else ChunkyColors.candy(Sky),
        contentPadding = PaddingValues(0.dp),
        lip = 5.dp,
        modifier = modifier
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(34.dp))
    }
}

/** Slides up from the bottom when a level is cleared, with Pebble cheering and a confetti burst. */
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
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        )
    }
    // Leave the status bar and a sliver of the board visible above the sheet.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = completion != null,
            enter = slideInVertically(tween(300, easing = SheetEnterEasing)) { it } + fadeIn(tween(160)),
            exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(180))
        ) {
            // Keep showing the last result while the sheet animates out.
            val shown = remember { arrayOfNulls<LevelCompletion>(1) }
            if (completion != null) shown[0] = completion
            val result = shown[0] ?: return@AnimatedVisibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .testTag("level_complete_card")
            ) {
                Confetti(modifier = Modifier.matchParentSize())
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    BoxWithConstraints {
                        val room = when {
                            maxHeight >= 760.dp -> SheetRoom.ROOMY
                            maxHeight >= 620.dp -> SheetRoom.MEDIUM
                            else -> SheetRoom.SHORT
                        }
                        ResultContent(result, room, onReplay, onNextLevel, onLevels)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultContent(
    result: LevelCompletion,
    room: SheetRoom,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onLevels: () -> Unit
) {
    val reward = result.reward
    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(
                start = 20.dp, end = 20.dp,
                top = if (room == SheetRoom.ROOMY) 20.dp else 14.dp,
                bottom = if (room == SheetRoom.ROOMY) 20.dp else 12.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Never scrolls. Shorter screens drop the less important parts (Pebble, the subtitle,
        // unlock cards become one line); anything still too tall scales down, and the buttons stay put.
        val roomy = room == SheetRoom.ROOMY
        val short = room == SheetRoom.SHORT
        FitToHeight(modifier = Modifier.weight(1f, fill = false)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (!short) {
            Mascot(mood = PebbleMood.CHEER, size = if (!roomy) 60.dp else if (reward != null) 84.dp else 112.dp)
        }
        PoppingStars(earned = result.stars, big = roomy)
        Spacer(Modifier.height(if (roomy) 10.dp else 6.dp))
        Text(
            text = when {
                result.isDaily -> stringResource(R.string.daily_cleared)
                result.hasNextLevel -> stringResource(R.string.level_complete, result.levelNumber)
                else -> stringResource(R.string.all_100_complete)
            },
            style = if (short) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (!short) Text(
            text = when {
                result.isDaily -> stringResource(R.string.pebble_daily_done)
                result.stars >= 3 -> stringResource(R.string.pebble_three_stars)
                result.stars == 2 -> stringResource(R.string.pebble_two_stars)
                else -> stringResource(R.string.pebble_one_star)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(if (roomy) 14.dp else 10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResultStat(stringResource(R.string.moves_title), "${result.moves}", Sky)
            ResultStat(stringResource(R.string.par_title), "${result.parMoves}", Mint)
            if (result.isNewBest) ResultStat(stringResource(R.string.best_label), stringResource(R.string.new_short), Sunny)
            if (result.isDaily && result.dailyStreak > 0) {
                ResultStat(
                    stringResource(R.string.daily_rift),
                    stringResource(R.string.streak_pill, result.dailyStreak),
                    Tangerine
                )
            }
        }
        if (reward != null) {
            Spacer(Modifier.height(if (roomy) 16.dp else 10.dp))
            RewardPanel(
                outcome = reward,
                maxCards = when (room) {
                    SheetRoom.ROOMY -> 2
                    SheetRoom.MEDIUM -> 1
                    SheetRoom.SHORT -> 0
                },
                compact = !roomy
            )
        }
        if (result.hintsUsed > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.hint_capped, PlayUiState.MAX_STARS_WITH_HINT),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        }
        }
        Spacer(Modifier.height(if (roomy) 20.dp else 12.dp))
        if (result.hasNextLevel) {
            ChunkyButton(
                onClick = onNextLevel,
                colors = ChunkyColors.candy(Mint),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (short) 52.dp else 60.dp)
                    .testTag("next_level_button")
            ) {
                FitText(stringResource(R.string.continue_label).uppercase(), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(if (short) 8.dp else 10.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyButton(
                onClick = onReplay,
                colors = ChunkyColors.neutral(),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(if (short) 48.dp else 54.dp).testTag("replay_level_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                FitText(stringResource(R.string.replay).uppercase())
            }
            ChunkyButton(
                onClick = onLevels,
                colors = ChunkyColors.neutral(),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(if (short) 48.dp else 54.dp).testTag("overlay_levels_button")
            ) {
                FitText(
                    (if (result.isDaily) stringResource(R.string.home) else stringResource(R.string.all_levels)).uppercase()
                )
            }
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String, color: Color) {
    Column(
        modifier = Modifier
            .background(color, RoundedCornerShape(16.dp))
            .padding(start = 3.dp, end = 3.dp, bottom = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = inkOn(color),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(13.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** How much height the result sheet has, which decides what it shows. */
private enum class SheetRoom { ROOMY, MEDIUM, SHORT }

@Composable
private fun PoppingStars(earned: Int, big: Boolean) {
    val haptics = LocalHapticFeedback.current
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        for (i in 1..3) {
            val scale = remember { Animatable(0f) }
            val got = i <= earned
            LaunchedEffect(Unit) {
                scale.animateTo(1f, tween(300, delayMillis = 60 + i * 110, easing = PopEasing))
                // A small tick for every star earned.
                if (got) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (got) StarYellow else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                modifier = Modifier
                    .size(if (big) (if (i == 2) 58.dp else 48.dp) else (if (i == 2) 46.dp else 38.dp))
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
            )
        }
    }
}

/** A one-time burst of flat confetti from behind Pebble that arcs out, falls and fades. */
@Composable
private fun Confetti(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(1800, easing = LinearEasing)) }
    val colors = listOf(Coral, Mint, Sunny, Sky, Berry, Tangerine)
    val pieces = remember {
        val rnd = java.util.Random(7)
        List(28) {
            val angle = Math.toRadians((-165 + rnd.nextFloat() * 150).toDouble())
            val speed = 0.55f + rnd.nextFloat() * 0.6f
            floatArrayOf(
                (cos(angle) * speed).toFloat(),   // velocity x (widths per second)
                (sin(angle) * speed).toFloat(),   // velocity y (heights per second)
                rnd.nextFloat() * 360f,           // spin
                rnd.nextInt(6).toFloat(),         // colour
                if (rnd.nextBoolean()) 1f else 0f // circle or ribbon
            )
        }
    }
    Canvas(modifier = modifier) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        val seconds = t * 1.8f
        val fade = if (t > 0.6f) (1f - t) / 0.4f else 1f
        val origin = Offset(size.width / 2f, 82.dp.toPx())
        val gravity = 0.9f
        pieces.forEach { p ->
            val x = origin.x + p[0] * seconds * size.width * 0.6f
            val y = origin.y + (p[1] * seconds + 0.5f * gravity * seconds * seconds) * size.height * 0.45f
            val color = colors[p[3].toInt()].copy(alpha = fade)
            if (p[4] == 1f) {
                drawCircle(color, 5.dp.toPx(), Offset(x, y))
            } else {
                val squash = kotlin.math.abs(cos(Math.toRadians((p[2] + t * 720f).toDouble())).toFloat()).coerceAtLeast(0.3f)
                val w = 12.dp.toPx()
                val h = 7.dp.toPx() * squash
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x - w / 2f, y - h / 2f),
                    size = Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f)
                )
            }
        }
    }
}
