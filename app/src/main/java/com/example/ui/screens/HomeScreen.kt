package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyProgress
import com.example.game.Chapter
import com.example.ui.OverallProgressUiState
import com.example.ui.UpdateCheckStatus
import com.example.ui.UpdateCheckUiState
import com.example.ui.theme.AnchorEmerald
import com.example.ui.theme.BeaconGold
import com.example.ui.theme.HazardCoral
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenCyanDeep
import com.example.ui.theme.LumenCyanGlow
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeck
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RiftViolet
import com.example.ui.theme.StarlightWhite

@Composable
fun HomeScreen(
    overallProgress: OverallProgressUiState,
    dailyProgress: DailyProgress,
    updateCheck: UpdateCheckUiState,
    onContinuePlay: (Int) -> Unit,
    onPlayDaily: () -> Unit,
    onOpenLevelSelect: (Int) -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenRelease: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    var showHowToPlay by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val nextLevelToPlay = overallProgress.highestUnlockedLevel
    val allCompleted = overallProgress.completedCount >= Chapter.TOTAL_LEVELS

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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Banner Card
                item(key = "hero_card") {
                    HeroBannerCard(
                        overallProgress = overallProgress,
                        nextLevel = nextLevelToPlay,
                        allCompleted = allCompleted,
                        onPlayClick = { onContinuePlay(nextLevelToPlay) },
                        onAllLevelsClick = {
                            onOpenLevelSelect(Chapter.forLevel(nextLevelToPlay).index)
                        },
                        onHowToPlayClick = { showHowToPlay = true },
                        onResetClick = { showResetConfirm = true },
                        onCheckForUpdates = {
                            showUpdateDialog = true
                            onCheckForUpdates()
                        },
                        updateCheck = updateCheck
                    )
                }

                if (updateCheck.status == UpdateCheckStatus.AVAILABLE && updateCheck.releaseUrl != null) {
                    item(key = "update_available") {
                        UpdateAvailableCard(
                            version = updateCheck.latestVersion.orEmpty(),
                            onOpenRelease = { onOpenRelease(updateCheck.releaseUrl) }
                        )
                    }
                }

                item(key = "daily_rift") {
                    DailyRiftCard(progress = dailyProgress, onPlay = onPlayDaily)
                }

                // Section Header
                item(key = "chapters_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.chapters_heading),
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite
                        )
                        Text(
                            text = stringResource(
                                R.string.levels_completed_format,
                                overallProgress.completedCount
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = LumenCyan
                        )
                    }
                }

                // 5 Chapter Cards (20 levels each = 100 levels)
                items(Chapter.entries, key = { it.name }) { chapter ->
                    val chapterLevels = chapter.startLevel..chapter.endLevel
                    val completedInChapter = chapterLevels.count {
                        overallProgress.progressByLevel.containsKey(it)
                    }
                    val starsInChapter = chapterLevels.sumOf {
                        overallProgress.progressByLevel[it]?.stars ?: 0
                    }
                    val isUnlocked = overallProgress.freePlayUnlocked ||
                        overallProgress.highestUnlockedLevel >= chapter.startLevel

                    ChapterCard(
                        chapter = chapter,
                        completedCount = completedInChapter,
                        starsEarned = starsInChapter,
                        isUnlocked = isUnlocked,
                        onClick = { onOpenLevelSelect(chapter.index) }
                    )
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianCard,
            titleContentColor = StarlightWhite,
            textContentColor = MistSlate,
            title = {
                Text(
                    text = stringResource(R.string.reset_progress_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_progress_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HazardCoral,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.confirm_reset))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text(stringResource(R.string.cancel), color = MistSlate)
                }
            }
        )
    }

    if (showUpdateDialog) {
        UpdateCheckDialog(
            state = updateCheck,
            onDismiss = { showUpdateDialog = false },
            onCheckAgain = onCheckForUpdates,
            onOpenRelease = {
                showUpdateDialog = false
                updateCheck.releaseUrl?.let(onOpenRelease)
            }
        )
    }
}

@Composable
private fun DailyRiftCard(
    progress: DailyProgress,
    onPlay: () -> Unit
) {
    val done = progress.completedToday
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, if (done) BeaconGold.copy(alpha = 0.6f) else RiftViolet.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPlay)
            .testTag("daily_rift_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(RiftViolet.copy(alpha = 0.55f), HazardCoral.copy(alpha = 0.35f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (done) Icons.Rounded.Star else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (done) BeaconGold else StarlightWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Rift",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = StarlightWhite
                )
                Text(
                    text = if (done) {
                        "Cleared in ${progress.bestMovesToday} moves · ${progress.starsToday}★ · tap to improve"
                    } else {
                        "A fresh board for everyone, every day"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSlate
                )
            }
            if (progress.currentStreak > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${progress.currentStreak}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BeaconGold
                    )
                    Text(
                        text = if (progress.currentStreak == 1) "day" else "days",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateAvailableCard(
    version: String,
    onOpenRelease: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = LumenCyanDeep.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, LumenCyan.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdateAlt,
                contentDescription = null,
                tint = LumenCyanGlow,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Update available",
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightWhite
                )
                Text(
                    text = "Lumen Slide $version is available",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSlate
                )
            }
            TextButton(onClick = onOpenRelease) {
                Text("View", color = LumenCyanGlow)
            }
        }
    }
}

@Composable
private fun UpdateCheckDialog(
    state: UpdateCheckUiState,
    onDismiss: () -> Unit,
    onCheckAgain: () -> Unit,
    onOpenRelease: () -> Unit
) {
    val title = when (state.status) {
        UpdateCheckStatus.CHECKING -> "Checking for updates"
        UpdateCheckStatus.UP_TO_DATE -> "You’re up to date"
        UpdateCheckStatus.AVAILABLE -> "A new version is ready"
        UpdateCheckStatus.FAILED -> "Couldn’t check right now"
        UpdateCheckStatus.IDLE -> "App updates"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        titleContentColor = StarlightWhite,
        textContentColor = MistSlate,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.status == UpdateCheckStatus.CHECKING) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = LumenCyan,
                            strokeWidth = 2.dp
                        )
                        Text("Looking for the latest release…")
                    }
                } else {
                    val message = when (state.status) {
                        UpdateCheckStatus.UP_TO_DATE -> "You’re running ${state.currentVersion}. The latest release is ${state.latestVersion ?: state.currentVersion}."
                        UpdateCheckStatus.AVAILABLE -> "Version ${state.latestVersion} is ready to download. You’ll review the release before installing it."
                        UpdateCheckStatus.FAILED -> "Couldn’t reach GitHub’s public release feed. Check your connection and try again."
                        UpdateCheckStatus.IDLE -> "Check GitHub for the latest Lumen Slide release."
                        UpdateCheckStatus.CHECKING -> "Looking for the latest release…"
                    }
                    Text(message, style = MaterialTheme.typography.bodyMedium)
                    if (state.status == UpdateCheckStatus.AVAILABLE && !state.releaseNotes.isNullOrBlank()) {
                        Text(
                            text = state.releaseNotes.take(360),
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSlate
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                state.status == UpdateCheckStatus.AVAILABLE -> TextButton(onClick = onOpenRelease) {
                    Text("View release", color = LumenCyan)
                }
                state.status != UpdateCheckStatus.CHECKING -> TextButton(onClick = onCheckAgain) {
                    Text("Check again", color = LumenCyan)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = MistSlate) }
        }
    )
}

@Composable
private fun HeroBannerCard(
    overallProgress: OverallProgressUiState,
    nextLevel: Int,
    allCompleted: Boolean,
    onPlayClick: () -> Unit,
    onAllLevelsClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    onResetClick: () -> Unit,
    onCheckForUpdates: () -> Unit,
    updateCheck: UpdateCheckUiState
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianDeck,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Artwork Header with Seamless Gradient Scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
            ) {
                PuzzleHeaderArt(modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid.copy(alpha = 0.20f),
                                    ObsidianDeck.copy(alpha = 0.65f),
                                    ObsidianDeck
                                )
                            )
                        )
                )

                // Top Utility Row (Stars pill + Help & Reset)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianVoid.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, BeaconGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = BeaconGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    R.string.stars_earned_format,
                                    overallProgress.totalStars
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = StarlightWhite
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onCheckForUpdates,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("check_for_updates_button")
                        ) {
                            if (updateCheck.status == UpdateCheckStatus.CHECKING) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = LumenCyan,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdateAlt,
                                    contentDescription = "Check for updates",
                                    tint = if (updateCheck.status == UpdateCheckStatus.AVAILABLE) {
                                        LumenCyanGlow
                                    } else {
                                        StarlightWhite
                                    }
                                )
                            }
                        }
                        IconButton(
                            onClick = onHowToPlayClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("how_to_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = stringResource(R.string.how_to_play),
                                tint = StarlightWhite
                            )
                        }
                        if (overallProgress.completedCount > 0) {
                            IconButton(
                                onClick = onResetClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reset_progress_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.reset_progress),
                                    tint = MistSlate
                                )
                            }
                        }
                    }
                }

                // Title Overlay anchored bottom-left
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = StarlightWhite
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSlate
                    )
                }
            }

            // Action Buttons & Overall Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LinearProgressIndicator(
                    progress = { overallProgress.completedCount / Chapter.TOTAL_LEVELS.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = LumenCyan,
                    trackColor = ObsidianCard,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlayClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LumenCyan,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(54.dp)
                            .testTag("play_continue_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (allCompleted) {
                                stringResource(R.string.play_again_master)
                            } else {
                                stringResource(R.string.continue_level, nextLevel)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onAllLevelsClick,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = StarlightWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("all_levels_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = LumenCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "100 Levels",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PuzzleHeaderArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(ObsidianDeck)) {
        val routePoints = listOf(
            Offset(size.width * 0.46f, size.height * 0.78f),
            Offset(size.width * 0.46f, size.height * 0.58f),
            Offset(size.width * 0.63f, size.height * 0.58f),
            Offset(size.width * 0.63f, size.height * 0.39f),
            Offset(size.width * 0.84f, size.height * 0.39f),
            Offset(size.width * 0.84f, size.height * 0.21f)
        )
        val mazeLines = listOf(
            listOf(0.40f to 0.18f, 0.40f to 0.49f, 0.57f to 0.49f),
            listOf(0.57f to 0.49f, 0.57f to 0.31f, 0.75f to 0.31f),
            listOf(0.75f to 0.31f, 0.75f to 0.56f, 0.94f to 0.56f),
            listOf(0.48f to 0.70f, 0.54f to 0.70f, 0.54f to 0.64f),
            listOf(0.89f to 0.16f, 0.95f to 0.16f, 0.95f to 0.26f)
        )

        mazeLines.forEach { points ->
            val path = Path().apply {
                points.forEachIndexed { index, (x, y) ->
                    val point = Offset(size.width * x, size.height * y)
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }
            drawPath(
                path = path,
                color = MistSlate.copy(alpha = 0.28f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val route = Path().apply {
            routePoints.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        drawPath(
            path = route,
            color = LumenCyan.copy(alpha = 0.18f),
            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = route,
            color = LumenCyan,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val start = routePoints.first()
        drawCircle(LumenCyan.copy(alpha = 0.16f), radius = 12.dp.toPx(), center = start)
        drawCircle(LumenCyan, radius = 4.dp.toPx(), center = start)

        val goal = routePoints.last()
        val beacon = Path().apply {
            moveTo(goal.x, goal.y - 7.dp.toPx())
            lineTo(goal.x + 7.dp.toPx(), goal.y)
            lineTo(goal.x, goal.y + 7.dp.toPx())
            lineTo(goal.x - 7.dp.toPx(), goal.y)
            close()
        }
        drawPath(beacon, BeaconGold)
    }
}

@Composable
private fun ChapterCard(
    chapter: Chapter,
    completedCount: Int,
    starsEarned: Int,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val totalInChapter = chapter.endLevel - chapter.startLevel + 1
    val maxChapterStars = totalInChapter * 3

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnlocked) chapter.accentColor.copy(alpha = 0.36f) else ObsidianBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.index}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Luminous Chapter Number Pill
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(chapter.accentColor.copy(alpha = if (isUnlocked) 0.18f else 0.08f))
                    .border(
                        width = 1.dp,
                        color = chapter.accentColor.copy(alpha = if (isUnlocked) 0.55f else 0.2f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "0${chapter.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) chapter.accentColor else MistSlate
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = chapter.accentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = chapter.mechanicTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = chapter.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "${stringResource(R.string.chapter_levels_range, chapter.startLevel, chapter.endLevel)} · ${chapter.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSlate
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { completedCount / totalInChapter.toFloat() },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = chapter.accentColor,
                        trackColor = ObsidianVoid,
                        strokeCap = StrokeCap.Round
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = BeaconGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$starsEarned/$maxChapterStars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSlate
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open ${chapter.title}",
                tint = if (isUnlocked) chapter.accentColor else MistSlate,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        titleContentColor = StarlightWhite,
        textContentColor = MistSlate,
        title = {
            Text(
                text = stringResource(R.string.how_to_play),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Swipe anywhere on the board (or tap the directional buttons) to glide your crystal puck. It keeps sliding until it hits a wall or stops on a special tile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSlate
                )
                LegendRow(
                    icon = Icons.Rounded.Diamond,
                    tint = BeaconGold,
                    title = "Goal Beacon & Prism Keys",
                    description = "Collect every golden key on the board to unlock the beacon, then glide into it."
                )
                LegendRow(
                    icon = Icons.Rounded.RadioButtonChecked,
                    tint = AnchorEmerald,
                    title = "Emerald Stop Pads (Ch. 2+)",
                    description = "Catches your puck mid-slide so you can change direction in open space."
                )
                LegendRow(
                    icon = Icons.Rounded.Sync,
                    tint = RiftViolet,
                    title = "Warp Portals (Ch. 4+)",
                    description = "Paired vortex rings teleport your puck across the board while preserving momentum."
                )
                LegendRow(
                    icon = Icons.Rounded.WarningAmber,
                    tint = HazardCoral,
                    title = "Laser Hazards (Ch. 5)",
                    description = "Avoid crimson X emitters — hitting one resets your puck to the start."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LumenCyan,
                    contentColor = ObsidianVoid
                ),
                modifier = Modifier.testTag("close_how_to_play_button")
            ) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Composable
private fun LegendRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = StarlightWhite
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MistSlate
            )
        }
    }
}
