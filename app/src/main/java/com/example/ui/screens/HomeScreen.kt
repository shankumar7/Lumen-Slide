package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyProgress
import com.example.game.Chapter
import com.example.game.TileType
import com.example.ui.OverallProgressUiState
import com.example.ui.UpdateCheckStatus
import com.example.ui.UpdateCheckUiState
import com.example.ui.components.StoneGlyph
import com.example.ui.components.TileGlyph
import com.example.ui.components.chapterGlyph
import com.example.ui.theme.StarYellow
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    overallProgress: OverallProgressUiState,
    dailyProgress: DailyProgress,
    updateCheck: UpdateCheckUiState,
    onContinuePlay: (Int) -> Unit,
    onPlayDaily: () -> Unit,
    onOpenLevelSelect: (Int) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: (String) -> Unit,
    onOpenRelease: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    var showHowToPlay by rememberSaveable { mutableStateOf(false) }
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }
    var showUpdateDialog by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val nextLevel = overallProgress.highestUnlockedLevel
    val allCleared = overallProgress.completedCount >= Chapter.TOTAL_LEVELS

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                actions = {
                    IconButton(onClick = { showHowToPlay = true }, modifier = Modifier.testTag("how_to_play_button")) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = stringResource(R.string.how_to_play))
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }, modifier = Modifier.testTag("home_menu_button")) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.check_for_updates)) },
                                onClick = {
                                    menuOpen = false
                                    showUpdateDialog = true
                                    onCheckForUpdates()
                                },
                                modifier = Modifier.testTag("check_updates_item")
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.reset_progress)) },
                                onClick = {
                                    menuOpen = false
                                    showResetConfirm = true
                                },
                                modifier = Modifier.testTag("reset_progress_item")
                            )
                        }
                    }
                }
            )
        }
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
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "continue") {
                    ContinueCard(
                        progress = overallProgress,
                        nextLevel = nextLevel,
                        allCleared = allCleared,
                        onPlay = { onContinuePlay(if (allCleared) Chapter.TOTAL_LEVELS else nextLevel) },
                        onAllLevels = { onOpenLevelSelect(Chapter.forLevel(nextLevel).index) }
                    )
                }

                if (updateCheck.hasUpdate) {
                    item(key = "update") {
                        UpdateCard(state = updateCheck, onOpen = { showUpdateDialog = true })
                    }
                }

                item(key = "daily") {
                    DailyRiftCard(progress = dailyProgress, onPlay = onPlayDaily)
                }

                item(key = "chapters_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, start = 4.dp, end = 4.dp, bottom = 0.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = stringResource(R.string.chapters_heading),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() }
                        )
                        Text(
                            text = stringResource(R.string.levels_completed_format, overallProgress.completedCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item(key = "chapters") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column {
                            Chapter.entries.forEachIndexed { index, chapter ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 72.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                                ChapterRow(
                                    chapter = chapter,
                                    progress = overallProgress,
                                    onClick = { onOpenLevelSelect(chapter.index) }
                                )
                            }
                        }
                    }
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
            title = { Text(stringResource(R.string.reset_progress_title)) },
            text = { Text(stringResource(R.string.reset_progress_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) { Text(stringResource(R.string.confirm_reset)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.testTag("cancel_reset_button")
                ) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showUpdateDialog) {
        UpdateDialog(
            state = updateCheck,
            onDismiss = { showUpdateDialog = false },
            onCheckAgain = onCheckForUpdates,
            onDownload = onDownloadUpdate,
            onInstall = { path -> onInstallUpdate(path) },
            onOpenRelease = { updateCheck.releaseUrl?.let(onOpenRelease) }
        )
    }
}

@Composable
private fun ContinueCard(
    progress: OverallProgressUiState,
    nextLevel: Int,
    allCleared: Boolean,
    onPlay: () -> Unit,
    onAllLevels: () -> Unit
) {
    val chapter = Chapter.forLevel(nextLevel)
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (allCleared) {
                            stringResource(R.string.all_cleared_title)
                        } else {
                            stringResource(R.string.level_label, nextLevel)
                        },
                        style = MaterialTheme.typography.displaySmall
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TileGlyph(type = chapterGlyph(chapter), size = 18.dp, tint = chapter.accentColor)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (allCleared) stringResource(R.string.all_cleared_body) else chapter.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StoneGlyph(size = 56.dp)
            }
            Spacer(Modifier.height(16.dp))
            val fraction = progress.completedCount / Chapter.TOTAL_LEVELS.toFloat()
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                drawStopIndicator = {}
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.levels_completed_format, progress.completedCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.stars_earned_format, progress.totalStars),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("continue_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (allCleared) stringResource(R.string.play_again_master) else stringResource(R.string.play))
                }
                FilledTonalButton(
                    onClick = onAllLevels,
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("all_levels_button")
                ) {
                    Text(stringResource(R.string.all_levels))
                }
            }
        }
    }
}

@Composable
private fun UpdateCard(state: UpdateCheckUiState, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.update_ready_title, state.latestVersion.orEmpty()),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = when (state.status) {
                        UpdateCheckStatus.DOWNLOADING -> stringResource(R.string.update_downloading)
                        UpdateCheckStatus.READY_TO_INSTALL -> stringResource(R.string.update_downloaded)
                        UpdateCheckStatus.DOWNLOAD_FAILED -> stringResource(R.string.update_download_failed_short)
                        else -> stringResource(R.string.update_card_body)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                text = stringResource(R.string.update_view),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun DailyRiftCard(progress: DailyProgress, onPlay: () -> Unit) {
    val done = progress.completedToday
    Surface(
        onClick = onPlay,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_rift_card")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    TileGlyph(type = TileType.GOAL, size = 34.dp)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.daily_rift), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (done) {
                        stringResource(R.string.daily_done, progress.bestMovesToday ?: 0, progress.starsToday)
                    } else {
                        stringResource(R.string.daily_pitch)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progress.currentStreak > 0) {
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${progress.currentStreak}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = if (progress.currentStreak == 1) {
                            stringResource(R.string.streak_unit_one)
                        } else {
                            stringResource(R.string.streak_unit_many)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterRow(chapter: Chapter, progress: OverallProgressUiState, onClick: () -> Unit) {
    val range = chapter.startLevel..chapter.endLevel
    val cleared = range.count { progress.progressByLevel.containsKey(it) }
    val stars = range.sumOf { progress.progressByLevel[it]?.stars ?: 0 }
    val unlocked = progress.freePlayUnlocked || progress.highestUnlockedLevel >= chapter.startLevel
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .testTag("chapter_row_${chapter.index}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                TileGlyph(
                    type = chapterGlyph(chapter),
                    size = 32.dp,
                    tint = if (unlocked) chapter.accentColor else MaterialTheme.colorScheme.outline
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.chapter_row_detail, chapter.startLevel, chapter.endLevel, chapter.mechanicTag),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (unlocked) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.chapter_cleared_short, cleared, range.count()),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "$stars",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.locked),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun UpdateDialog(
    state: UpdateCheckUiState,
    onDismiss: () -> Unit,
    onCheckAgain: () -> Unit,
    onDownload: () -> Unit,
    onInstall: (String) -> Unit,
    onOpenRelease: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.SystemUpdate, contentDescription = null) },
        title = {
            Text(
                when (state.status) {
                    UpdateCheckStatus.IDLE, UpdateCheckStatus.CHECKING -> stringResource(R.string.update_checking)
                    UpdateCheckStatus.UP_TO_DATE -> stringResource(R.string.update_up_to_date)
                    UpdateCheckStatus.FAILED -> stringResource(R.string.update_check_failed)
                    else -> stringResource(R.string.update_ready_title, state.latestVersion.orEmpty())
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (state.status) {
                    UpdateCheckStatus.IDLE, UpdateCheckStatus.CHECKING -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(R.string.update_checking_body))
                        }
                    }
                    UpdateCheckStatus.UP_TO_DATE -> Text(stringResource(R.string.update_up_to_date_body, state.currentVersion))
                    UpdateCheckStatus.FAILED -> Text(stringResource(R.string.update_check_failed_body))
                    else -> {
                        Text(
                            stringResource(R.string.update_versions, state.currentVersion, state.latestVersion.orEmpty()),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.releaseNotes?.let { notes ->
                            Box(
                                modifier = Modifier
                                    .heightIn(max = 220.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(notes.trim(), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        when (state.status) {
                            UpdateCheckStatus.DOWNLOADING -> {
                                val progress = state.downloadProgress
                                if (progress != null) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth(),
                                        drawStopIndicator = {}
                                    )
                                    Text(
                                        stringResource(R.string.update_download_percent, (progress * 100).roundToInt()),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                }
                            }
                            UpdateCheckStatus.READY_TO_INSTALL -> Text(stringResource(R.string.update_install_body))
                            UpdateCheckStatus.DOWNLOAD_FAILED -> Text(
                                stringResource(R.string.update_download_failed),
                                color = MaterialTheme.colorScheme.error
                            )
                            else -> {
                                state.apkSizeBytes?.let { bytes ->
                                    Text(
                                        stringResource(R.string.update_size, bytes / (1024f * 1024f)),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (state.status) {
                UpdateCheckStatus.FAILED -> TextButton(onClick = onCheckAgain) { Text(stringResource(R.string.try_again)) }
                UpdateCheckStatus.AVAILABLE, UpdateCheckStatus.DOWNLOAD_FAILED -> {
                    if (state.canDownloadInApp) {
                        TextButton(onClick = onDownload, modifier = Modifier.testTag("download_update_button")) {
                            Text(
                                if (state.status == UpdateCheckStatus.DOWNLOAD_FAILED) {
                                    stringResource(R.string.try_again)
                                } else {
                                    stringResource(R.string.update_download)
                                }
                            )
                        }
                    } else {
                        TextButton(onClick = onOpenRelease) { Text(stringResource(R.string.update_open_release)) }
                    }
                }
                UpdateCheckStatus.READY_TO_INSTALL -> TextButton(
                    onClick = { state.downloadedApkPath?.let(onInstall) },
                    modifier = Modifier.testTag("install_update_button")
                ) { Text(stringResource(R.string.update_install)) }
                else -> TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            }
        },
        dismissButton = {
            when (state.status) {
                UpdateCheckStatus.AVAILABLE, UpdateCheckStatus.DOWNLOAD_FAILED -> {
                    if (state.canDownloadInApp) {
                        TextButton(onClick = onOpenRelease) { Text(stringResource(R.string.update_open_release)) }
                    } else {
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now)) }
                    }
                }
                UpdateCheckStatus.DOWNLOADING, UpdateCheckStatus.READY_TO_INSTALL ->
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now)) }
                UpdateCheckStatus.FAILED -> TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
                else -> Unit
            }
        }
    )
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.how_to_play)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(stringResource(R.string.how_to_play_intro), style = MaterialTheme.typography.bodyMedium)
                LegendRow({ StoneGlyph(size = 28.dp) }, R.string.legend_stone)
                LegendRow({ TileGlyph(TileType.GOAL, size = 28.dp) }, R.string.legend_house)
                LegendRow({ TileGlyph(TileType.WALL, size = 28.dp) }, R.string.legend_wall)
                LegendRow({ TileGlyph(TileType.STOP_PAD, size = 28.dp) }, R.string.legend_stop_pad)
                LegendRow({ TileGlyph(TileType.KEY, size = 28.dp) }, R.string.legend_key)
                LegendRow({
                    Row {
                        TileGlyph(TileType.PORTAL_A, size = 28.dp)
                        TileGlyph(TileType.PORTAL_B, size = 28.dp)
                    }
                }, R.string.legend_portal)
                LegendRow({ TileGlyph(TileType.HAZARD, size = 28.dp) }, R.string.legend_laser)
                Text(
                    stringResource(R.string.how_to_play_stars),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}

@Composable
private fun LegendRow(glyph: @Composable () -> Unit, textRes: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(60.dp), contentAlignment = Alignment.CenterStart) { glyph() }
        Text(stringResource(textRes), style = MaterialTheme.typography.bodyMedium)
    }
}
