package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyProgress
import com.example.data.RewardsState
import com.example.game.Chapter
import com.example.game.TileType
import com.example.ui.OverallProgressUiState
import com.example.ui.UpdateCheckStatus
import com.example.ui.UpdateCheckUiState
import com.example.ui.components.Badge
import com.example.ui.components.BadgeShelf
import com.example.ui.components.RankCard
import com.example.ui.components.XpPill
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyCard
import com.example.ui.components.ChunkyColors
import com.example.ui.components.ChunkyProgressBar
import com.example.ui.components.Mascot
import com.example.ui.components.PebbleMood
import com.example.ui.components.SpeechBubble
import com.example.ui.components.StatPill
import com.example.ui.components.StoneGlyph
import com.example.ui.components.TileGlyph
import com.example.ui.components.chapterGlyph
import com.example.ui.theme.Sky
import com.example.ui.theme.SkySoft
import com.example.ui.theme.StarYellow
import com.example.ui.theme.Sunny
import com.example.ui.theme.SunnySoft
import com.example.ui.theme.Tangerine
import com.example.ui.theme.lipFor
import kotlin.math.roundToInt
import com.example.ui.theme.inkOn
import com.example.ui.theme.accentText

@Composable
fun HomeScreen(
    overallProgress: OverallProgressUiState,
    dailyProgress: DailyProgress,
    updateCheck: UpdateCheckUiState,
    rewards: RewardsState = RewardsState(),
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

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "top") {
                    TopStats(
                        streak = dailyProgress.currentStreak,
                        stars = overallProgress.totalStars,
                        xp = rewards.totalXp,
                        menuOpen = menuOpen,
                        onMenuOpen = { menuOpen = it },
                        onHelp = { showHowToPlay = true },
                        onCheckUpdates = {
                            menuOpen = false
                            showUpdateDialog = true
                            onCheckForUpdates()
                        },
                        onReset = {
                            menuOpen = false
                            showResetConfirm = true
                        }
                    )
                }

                item(key = "pebble") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Mascot(mood = PebbleMood.HAPPY, size = 112.dp)
                        SpeechBubble(
                            text = when {
                                allCleared -> stringResource(R.string.pebble_all_done)
                                overallProgress.completedCount == 0 -> stringResource(R.string.pebble_start)
                                else -> stringResource(R.string.pebble_continue, nextLevel)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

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
                        UpdateCard(
                            state = updateCheck,
                            onOpen = {
                                val path = updateCheck.downloadedApkPath
                                if (updateCheck.status == UpdateCheckStatus.READY_TO_INSTALL && path != null) {
                                    onInstallUpdate(path)
                                } else {
                                    showUpdateDialog = true
                                }
                            }
                        )
                    }
                }

                item(key = "rank") {
                    RankCard(rewards = rewards)
                }

                item(key = "daily") {
                    DailyRiftCard(progress = dailyProgress, onPlay = onPlayDaily)
                }

                item(key = "journey") {
                    JourneyCard(progress = overallProgress)
                }

                item(key = "badges") {
                    BadgeShelf(earned = rewards.badges)
                }

                item(key = "chapters_header") {
                    Text(
                        text = stringResource(R.string.chapters_heading),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier
                            .padding(top = 8.dp, start = 4.dp)
                            .semantics { heading() }
                    )
                }

                Chapter.entries.forEach { chapter ->
                    item(key = "chapter_${chapter.index}") {
                        ChapterCard(
                            chapter = chapter,
                            progress = overallProgress,
                            onClick = { onOpenLevelSelect(chapter.index) }
                        )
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
private fun TopStats(
    streak: Int,
    stars: Int,
    xp: Int,
    menuOpen: Boolean,
    onMenuOpen: (Boolean) -> Unit,
    onHelp: () -> Unit,
    onCheckUpdates: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatPill {
            Icon(
                Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (streak > 0) Tangerine else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "$streak",
                style = MaterialTheme.typography.titleMedium,
                color = if (streak > 0) accentText(Tangerine) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        StatPill {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(22.dp))
            Text(text = "$stars", style = MaterialTheme.typography.titleMedium, color = accentText(Sunny))
        }
        XpPill(xp = xp)
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onHelp, modifier = Modifier.testTag("how_to_play_button")) {
            Icon(
                Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = stringResource(R.string.how_to_play),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box {
            IconButton(onClick = { onMenuOpen(true) }, modifier = Modifier.testTag("home_menu_button")) {
                Icon(
                    Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.more_options),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { onMenuOpen(false) }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.check_for_updates)) },
                    onClick = onCheckUpdates,
                    modifier = Modifier.testTag("check_updates_item")
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.reset_progress)) },
                    onClick = onReset,
                    modifier = Modifier.testTag("reset_progress_item")
                )
            }
        }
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
    val accent = chapter.accentColor
    val range = chapter.startLevel..chapter.endLevel
    val clearedInChapter = range.count { progress.progressByLevel.containsKey(it) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ChunkyCard(color = accent, edge = lipFor(accent), lip = 6.dp) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.chapter_number, chapter.index + 1).uppercase() +
                                "  ·  " + chapter.title.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = inkOn(accent).copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (allCleared) {
                                stringResource(R.string.all_cleared_title)
                            } else {
                                stringResource(R.string.level_label, nextLevel)
                            },
                            style = MaterialTheme.typography.displaySmall,
                            color = inkOn(accent)
                        )
                    }
                    Badge(color = Color.White.copy(alpha = 0.22f), modifier = Modifier.size(64.dp), shape = RoundedCornerShape(20.dp)) {
                        TileGlyph(type = chapterGlyph(chapter), size = 40.dp, tint = inkOn(accent))
                    }
                }
                Spacer(Modifier.height(14.dp))
                ChunkyProgressBar(
                    fraction = clearedInChapter / range.count().toFloat(),
                    color = Color.White,
                    track = lipFor(accent),
                    height = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.chapter_cleared_short, clearedInChapter, range.count()),
                    style = MaterialTheme.typography.labelLarge,
                    color = inkOn(accent)
                )
                Spacer(Modifier.height(16.dp))
                ChunkyButton(
                    onClick = onPlay,
                    colors = ChunkyColors(face = Color.White, lip = lipFor(accent).copy(alpha = 0.55f), content = inkOn(accent)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("continue_play_button")
                ) {
                    Text(
                        text = if (allCleared) {
                            stringResource(R.string.play_again_master).uppercase()
                        } else {
                            stringResource(R.string.start).uppercase()
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
        ChunkyButton(
            onClick = onAllLevels,
            colors = ChunkyColors.neutral(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("all_levels_button")
        ) {
            Text(stringResource(R.string.all_levels).uppercase())
        }
    }
}

@Composable
private fun UpdateCard(state: UpdateCheckUiState, onOpen: () -> Unit) {
    ChunkyCard(
        color = SunnySoft,
        edge = Sunny,
        onClick = onOpen,
        modifier = Modifier.testTag("update_card")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Badge(color = Sunny, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = inkOn(Sunny))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.status == UpdateCheckStatus.READY_TO_INSTALL) {
                        stringResource(R.string.update_installable_title, state.latestVersion.orEmpty())
                    } else {
                        stringResource(R.string.update_ready_title, state.latestVersion.orEmpty())
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF3D2A00)
                )
                Text(
                    text = when (state.status) {
                        UpdateCheckStatus.DOWNLOADING -> stringResource(R.string.update_downloading)
                        UpdateCheckStatus.READY_TO_INSTALL -> stringResource(R.string.update_downloaded)
                        UpdateCheckStatus.DOWNLOAD_FAILED -> stringResource(R.string.update_download_failed_short)
                        else -> stringResource(R.string.update_card_body)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5C4500)
                )
            }
        }
    }
}

@Composable
private fun DailyRiftCard(progress: DailyProgress, onPlay: () -> Unit) {
    val done = progress.completedToday
    ChunkyCard(onClick = onPlay, modifier = Modifier.testTag("daily_rift_card")) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Badge(color = SkySoft, modifier = Modifier.size(56.dp), shape = RoundedCornerShape(18.dp)) {
                TileGlyph(type = TileType.GOAL, size = 46.dp)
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
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (progress.currentStreak > 0) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Tangerine,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.streak_pill, progress.currentStreak),
                            style = MaterialTheme.typography.labelMedium,
                            color = accentText(Tangerine)
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            ChunkyButton(
                onClick = onPlay,
                colors = ChunkyColors.candy(Sky),
                modifier = Modifier.height(48.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(stringResource(R.string.play).uppercase())
            }
        }
    }
}

@Composable
private fun JourneyCard(progress: OverallProgressUiState) {
    ChunkyCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StoneGlyph(size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.your_journey), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.levels_of_100, progress.completedCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.stars_earned_format, progress.totalStars),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            ChunkyProgressBar(
                fraction = progress.completedCount / Chapter.TOTAL_LEVELS.toFloat(),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ChapterCard(chapter: Chapter, progress: OverallProgressUiState, onClick: () -> Unit) {
    val range = chapter.startLevel..chapter.endLevel
    val cleared = range.count { progress.progressByLevel.containsKey(it) }
    val stars = range.sumOf { progress.progressByLevel[it]?.stars ?: 0 }
    val unlocked = progress.freePlayUnlocked || progress.highestUnlockedLevel >= chapter.startLevel
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    ChunkyCard(
        onClick = onClick,
        color = if (unlocked) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .heightIn(min = 84.dp)
            .testTag("chapter_row_${chapter.index}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Badge(
                color = if (unlocked) chapter.accentColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                TileGlyph(
                    type = chapterGlyph(chapter),
                    size = 36.dp,
                    tint = if (unlocked) inkOn(chapter.accentColor) else MaterialTheme.colorScheme.outline
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else muted
                )
                Text(
                    text = if (unlocked) {
                        stringResource(R.string.chapter_row_detail, chapter.startLevel, chapter.endLevel, chapter.mechanicTag)
                    } else {
                        stringResource(R.string.unlock_after, chapter.startLevel - 1)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = muted
                )
                if (unlocked) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChunkyProgressBar(
                            fraction = cleared / range.count().toFloat(),
                            color = chapter.accentColor,
                            height = 10.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.chapter_cleared_short, cleared, range.count()),
                            style = MaterialTheme.typography.labelMedium,
                            color = muted
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(text = "$stars", style = MaterialTheme.typography.labelMedium, color = muted)
                    }
                }
            }
            if (!unlocked) {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.locked),
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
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
                LegendRow({ StoneGlyph(size = 36.dp) }, R.string.legend_stone)
                LegendRow({ TileGlyph(TileType.GOAL, size = 32.dp) }, R.string.legend_house)
                LegendRow({ TileGlyph(TileType.WALL, size = 32.dp) }, R.string.legend_wall)
                LegendRow({ TileGlyph(TileType.STOP_PAD, size = 32.dp) }, R.string.legend_stop_pad)
                LegendRow({ TileGlyph(TileType.KEY, size = 32.dp) }, R.string.legend_key)
                LegendRow({
                    Row {
                        TileGlyph(TileType.PORTAL_A, size = 32.dp)
                        TileGlyph(TileType.PORTAL_B, size = 32.dp)
                    }
                }, R.string.legend_portal)
                LegendRow({ TileGlyph(TileType.HAZARD, size = 32.dp) }, R.string.legend_laser)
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
        Box(modifier = Modifier.width(72.dp), contentAlignment = Alignment.CenterStart) { glyph() }
        Text(stringResource(textRes), style = MaterialTheme.typography.bodyMedium)
    }
}
