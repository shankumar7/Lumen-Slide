package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Direction
import com.example.ui.LevelCompletion
import com.example.ui.PlayUiState
import com.example.ui.theme.BeaconGold
import com.example.ui.theme.DimSlate
import com.example.ui.theme.HazardCoral
import com.example.ui.theme.HazardCoralDeep
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeck
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StarlightWhite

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
    val accent = level.chapter.accentColor

    // Game-event haptics
    LaunchedEffect(state.hazardFlashId) {
        if (state.hazardFlashId > 0L) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    LaunchedEffect(state.collectedKeys.size) {
        if (state.collectedKeys.isNotEmpty()) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    LaunchedEffect(state.isSolved) {
        if (state.isSolved) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun triggerSwipe(dir: Direction) {
        if (!state.acceptsInput) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSwipe(dir)
    }

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top HUD Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("play_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_content_desc),
                            tint = StarlightWhite
                        )
                    }

                    // Level & Chapter Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenLevelSelect)
                            .testTag("play_level_pill")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (level.isDaily) "Daily Rift" else stringResource(R.string.level_label, level.levelNumber),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = StarlightWhite
                            )
                            Text(
                                text = level.chapter.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenLevelSelect,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("play_level_grid_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = stringResource(R.string.all_levels),
                            tint = MistSlate
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Scoreboard Strip (Moves / Par / Best / Live Stars)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianDeck,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatMetric(
                            label = stringResource(R.string.moves_label),
                            value = "${state.moves}",
                            valueColor = if (state.moves <= level.parMoves) LumenCyan else BeaconGold
                        )
                        StatMetric(
                            label = stringResource(R.string.par_label),
                            value = "${level.parMoves}",
                            valueColor = StarlightWhite
                        )
                        StatMetric(
                            label = stringResource(R.string.best_label),
                            value = bestMovesForLevel?.toString() ?: "—",
                            valueColor = MistSlate
                        )

                        // Live Star Forecast
                        val projectedStars = state.projectedStars(maxOf(state.moves, 1))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            for (i in 1..3) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (i <= projectedStars) BeaconGold else DimSlate.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Optional Keys Counter & Status Banner
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (level.keys.isNotEmpty()) {
                        val allCollected = state.collectedKeys.size >= level.keys.size
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (allCollected) BeaconGold.copy(alpha = 0.22f) else ObsidianCard,
                            border = BorderStroke(
                                1.dp,
                                if (allCollected) BeaconGold else BeaconGold.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = BeaconGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.keys_remaining_format,
                                        state.collectedKeys.size,
                                        level.keys.size
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BeaconGold
                                )
                            }
                        }
                    }

                    val bannerText = state.statusMessage ?: stringResource(R.string.swipe_hint)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.isHazardAlert) HazardCoralDeep else ObsidianCard.copy(alpha = 0.7f),
                        border = BorderStroke(
                            1.dp,
                            if (state.isHazardAlert) HazardCoral.copy(alpha = 0.7f) else ObsidianBorder.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.isHazardAlert) StarlightWhite else MistSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Adaptive Board Area
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val boardSize = minOf(maxWidth, maxHeight)
                    GameBoardCanvas(
                        level = level,
                        puckPos = state.puckPos,
                        collectedKeys = state.collectedKeys,
                        lastTrailSegments = state.lastTrailSegments,
                        slideEventId = state.slideEventId,
                        hintDirection = state.hintDirection,
                        hazardFlashId = state.hazardFlashId,
                        onSwipe = ::triggerSwipe,
                        modifier = Modifier.size(boardSize)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Row: Undo / Hint / Restart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionPillButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = stringResource(R.string.undo),
                        enabled = state.history.isNotEmpty() && state.acceptsInput,
                        tint = StarlightWhite,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUndo()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("undo_button")
                    )
                    ActionPillButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = when {
                            state.isComputingHint -> "..."
                            state.hintsUsed > 0 -> "Hint ×${state.hintsUsed}"
                            else -> stringResource(R.string.hint)
                        },
                        enabled = !state.isComputingHint && state.acceptsInput,
                        tint = BeaconGold,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onHint()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hint_button")
                    )
                    ActionPillButton(
                        icon = Icons.Rounded.Refresh,
                        label = stringResource(R.string.restart),
                        enabled = state.acceptsInput,
                        tint = LumenCyan,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRestart()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("restart_button")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Compact Accessible Directional Controls (complements full-board swipes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DirectionPadButton(
                        icon = Icons.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.move_left_desc),
                        highlighted = state.hintDirection == Direction.LEFT,
                        onClick = { triggerSwipe(Direction.LEFT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dpad_left")
                    )
                    DirectionPadButton(
                        icon = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.move_up_desc),
                        highlighted = state.hintDirection == Direction.UP,
                        onClick = { triggerSwipe(Direction.UP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dpad_up")
                    )
                    DirectionPadButton(
                        icon = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.move_down_desc),
                        highlighted = state.hintDirection == Direction.DOWN,
                        onClick = { triggerSwipe(Direction.DOWN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dpad_down")
                    )
                    DirectionPadButton(
                        icon = Icons.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.move_right_desc),
                        highlighted = state.hintDirection == Direction.RIGHT,
                        onClick = { triggerSwipe(Direction.RIGHT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dpad_right")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Level Complete Celebration Modal Overlay
            AnimatedVisibility(
                visible = state.completion != null,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.95f)
            ) {
                state.completion?.let { completion ->
                    LevelCompleteOverlay(
                        completion = completion,
                        accentColor = accent,
                        onReplay = onRestart,
                        onNextLevel = onNextLevel,
                        onLevelSelect = onOpenLevelSelect
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMetric(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DimSlate
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun ActionPillButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) ObsidianCard else ObsidianDeck.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            if (enabled) ObsidianBorder else ObsidianBorder.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) tint else DimSlate,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) StarlightWhite else DimSlate
            )
        }
    }
}

@Composable
private fun DirectionPadButton(
    icon: ImageVector,
    contentDescription: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) BeaconGold.copy(alpha = 0.24f) else ObsidianElevated,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) BeaconGold else ObsidianBorder
        ),
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) BeaconGold else StarlightWhite,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun LevelCompleteOverlay(
    completion: LevelCompletion,
    accentColor: Color,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onLevelSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .testTag("level_complete_card")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (completion.isNewBest) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BeaconGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, BeaconGold)
                    ) {
                        Text(
                            text = stringResource(R.string.new_best_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BeaconGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                // 3 Golden Stars Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        val earned = i <= completion.stars
                        Box(
                            modifier = Modifier
                                .size(if (i == 2) 56.dp else 46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (earned) BeaconGold.copy(alpha = 0.18f) else ObsidianDeck
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (earned) BeaconGold else DimSlate.copy(alpha = 0.45f),
                                modifier = Modifier.size(if (i == 2) 36.dp else 28.dp)
                            )
                        }
                    }
                }

                Text(
                    text = when {
                        completion.isDaily -> "Daily Rift cleared!"
                        completion.hasNextLevel -> stringResource(R.string.level_complete, completion.levelNumber)
                        else -> stringResource(R.string.all_100_complete)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Finished in ${completion.moves} moves (Par ${completion.parMoves})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSlate,
                    textAlign = TextAlign.Center
                )

                if (completion.hintsUsed > 0) {
                    Text(
                        text = "Hint used: stars capped at ${PlayUiState.MAX_STARS_WITH_HINT}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSlate,
                        textAlign = TextAlign.Center
                    )
                }

                if (completion.isDaily && completion.dailyStreak > 0) {
                    val streakUnit = if (completion.dailyStreak == 1) "day" else "days"
                    Text(
                        text = "Streak: ${completion.dailyStreak} $streakUnit",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = BeaconGold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (completion.hasNextLevel) {
                    Button(
                        onClick = onNextLevel,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LumenCyan,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("next_level_button")
                    ) {
                        Text(
                            text = "${stringResource(R.string.next_level)} (${completion.levelNumber + 1})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplay,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StarlightWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("replay_level_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.replay))
                    }

                    OutlinedButton(
                        onClick = onLevelSelect,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StarlightWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("overlay_levels_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (completion.isDaily) "Home" else "Levels")
                    }
                }
            }
        }
    }
}
