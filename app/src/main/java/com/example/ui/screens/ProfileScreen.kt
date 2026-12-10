package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppSettings
import com.example.data.DailyProgress
import com.example.data.RewardsState
import com.example.data.ThemeMode
import com.example.game.Chapter
import com.example.ui.OverallProgressUiState
import com.example.ui.UpdateCheckStatus
import com.example.ui.UpdateCheckUiState
import com.example.ui.components.AchievementMedal
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyCard
import com.example.ui.components.ChunkyColors
import com.example.ui.components.ChunkyProgressBar
import com.example.ui.components.Mascot
import com.example.ui.components.PebbleMood
import com.example.ui.components.RankEmblem
import com.example.ui.components.TileGlyph
import com.example.ui.components.XpColor
import com.example.ui.components.chapterGlyph
import com.example.ui.components.rankColor
import com.example.ui.theme.Berry
import com.example.ui.theme.Mint
import com.example.ui.theme.Sky
import com.example.ui.theme.StarYellow
import com.example.ui.theme.Tangerine
import com.example.ui.theme.accentText
import com.example.ui.theme.inkOn
import com.example.game.Badge as Achievement

/** The Profile tab: rank and stats, every badge, chapter mastery and the app's settings. */
@Composable
fun ProfileScreen(
    overallProgress: OverallProgressUiState,
    dailyProgress: DailyProgress,
    rewards: RewardsState,
    settings: AppSettings,
    updateCheck: UpdateCheckUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: (String) -> Unit,
    onOpenRelease: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    var showHowToPlay by rememberSaveable { mutableStateOf(false) }
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }
    var showUpdateDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .testTag("profile_screen"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "title") { ScreenTitle(title = stringResource(R.string.tab_profile)) }
                item(key = "hero") { ProfileHero(rewards) }
                item(key = "stats") { StatsGrid(overallProgress, dailyProgress, rewards) }
                item(key = "badges_header") { SectionTitle(stringResource(R.string.badges_title), stringResource(R.string.badges_count, rewards.badges.size, Achievement.entries.size)) }
                item(key = "badges") { BadgeList(rewards.badges) }
                item(key = "mastery_header") { SectionTitle(stringResource(R.string.chapter_mastery)) }
                item(key = "mastery") { ChapterMastery(overallProgress) }
                item(key = "settings_header") { SectionTitle(stringResource(R.string.settings_title)) }
                item(key = "settings") {
                    SettingsCard(
                        settings = settings,
                        updateCheck = updateCheck,
                        onThemeChange = onThemeChange,
                        onHapticsChange = onHapticsChange,
                        onHowToPlay = { showHowToPlay = true },
                        onCheckUpdates = {
                            showUpdateDialog = true
                            onCheckForUpdates()
                        },
                        onReset = { showResetConfirm = true }
                    )
                }
                item(key = "version") {
                    Text(
                        stringResource(R.string.version_footer, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }

    if (showHowToPlay) HowToPlayDialog(onDismiss = { showHowToPlay = false })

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
            onInstall = onInstallUpdate,
            onOpenRelease = { updateCheck.releaseUrl?.let(onOpenRelease) }
        )
    }
}

@Composable
private fun SectionTitle(title: String, trailing: String? = null) {
    Row(
        modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileHero(rewards: RewardsState) {
    val rank = rewards.rank
    val next = rewards.nextRank
    val color = rankColor(rank.number)
    ChunkyCard(color = color, edge = com.example.ui.theme.lipFor(color), lip = 6.dp, modifier = Modifier.testTag("profile_hero")) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Mascot(mood = PebbleMood.HAPPY, size = 84.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.rank_label, rank.number).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = inkOn(color).copy(alpha = 0.85f)
                    )
                    Text(rank.title, style = MaterialTheme.typography.displaySmall, color = inkOn(color))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = inkOn(color), modifier = Modifier.size(18.dp))
                        com.example.ui.components.FitText(
                            stringResource(R.string.xp_total, rewards.totalXp),
                            style = MaterialTheme.typography.titleSmall,
                            color = inkOn(color),
                            minScale = 0.75f
                        )
                    }
                }
                RankEmblem(number = rank.number, size = 52.dp)
            }
            Spacer(Modifier.height(14.dp))
            ChunkyProgressBar(
                fraction = rewards.rankProgress,
                color = Color.White,
                track = com.example.ui.theme.lipFor(color),
                height = 14.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (next != null) {
                    stringResource(R.string.xp_to_rank, next.minXp - rewards.totalXp, next.title)
                } else {
                    stringResource(R.string.top_rank)
                },
                style = MaterialTheme.typography.labelLarge,
                color = inkOn(color)
            )
        }
    }
}

private data class StatItem(val icon: ImageVector, val tint: Color, val value: String, val label: Int)

@Composable
private fun StatsGrid(progress: OverallProgressUiState, daily: DailyProgress, rewards: RewardsState) {
    val perfect = progress.progressByLevel.values.count { it.stars >= 3 }
    val items = listOf(
        StatItem(Icons.Rounded.TaskAlt, Mint, "${progress.completedCount}/${Chapter.TOTAL_LEVELS}", R.string.stat_levels),
        StatItem(Icons.Rounded.Star, StarYellow, "${progress.totalStars}/${Chapter.TOTAL_LEVELS * 3}", R.string.stat_stars),
        StatItem(Icons.Rounded.Verified, Berry, "$perfect", R.string.stat_perfect),
        StatItem(Icons.Rounded.LocalFireDepartment, Tangerine, "${daily.longestStreak}", R.string.stat_longest_streak),
        StatItem(Icons.Rounded.MilitaryTech, Sky, "×${rewards.bestCombo}", R.string.stat_best_combo),
        StatItem(Icons.Rounded.Bolt, XpColor, "${rewards.xpToday}", R.string.stat_xp_today)
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("stats_grid")) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { item ->
                    ChunkyCard(modifier = Modifier.weight(1f)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(item.value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    stringResource(item.label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeList(earned: Set<Achievement>) {
    ChunkyCard(modifier = Modifier.testTag("badge_list")) {
        Column(Modifier.padding(vertical = 6.dp)) {
            Achievement.entries.forEachIndexed { i, badge ->
                val got = badge in earned
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AchievementMedal(badge, earned = got, size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            badge.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (got) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(badge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (got) {
                        Text(stringResource(R.string.badge_earned), style = MaterialTheme.typography.labelMedium, color = accentText(Mint))
                    }
                }
                if (i < Achievement.entries.lastIndex) {
                    HorizontalDivider(Modifier.padding(start = 72.dp, end = 14.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun ChapterMastery(progress: OverallProgressUiState) {
    ChunkyCard(modifier = Modifier.testTag("chapter_mastery")) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Chapter.entries.forEach { chapter ->
                val range = chapter.startLevel..chapter.endLevel
                val stars = range.sumOf { progress.progressByLevel[it]?.stars ?: 0 }
                val max = range.count() * 3
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .background(chapter.accentColor, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        TileGlyph(type = chapterGlyph(chapter), size = 24.dp, tint = inkOn(chapter.accentColor))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(
                                chapter.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                stringResource(R.string.stars_of, stars, max),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        ChunkyProgressBar(
                            fraction = stars / max.toFloat(),
                            color = chapter.accentColor,
                            height = 10.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    settings: AppSettings,
    updateCheck: UpdateCheckUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onHowToPlay: () -> Unit,
    onCheckUpdates: () -> Unit,
    onReset: () -> Unit
) {
    ChunkyCard(modifier = Modifier.testTag("settings_card")) {
        Column(Modifier.padding(vertical = 6.dp)) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(stringResource(R.string.setting_theme), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to R.string.theme_system,
                        ThemeMode.LIGHT to R.string.theme_light,
                        ThemeMode.DARK to R.string.theme_dark
                    ).forEach { (mode, label) ->
                        val selected = settings.themeMode == mode
                        ChunkyButton(
                            onClick = { onThemeChange(mode) },
                            colors = if (selected) ChunkyColors.candy(Sky) else ChunkyColors.neutral(),
                            lip = 3.dp,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("theme_${mode.name.lowercase()}")
                        ) {
                            Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            SettingsDivider()
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Switch) { onHapticsChange(!settings.hapticsEnabled) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("haptics_setting"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingIcon(Icons.Rounded.Vibration, Tangerine)
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(R.string.setting_haptics),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = settings.hapticsEnabled,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(checkedTrackColor = Mint, checkedThumbColor = Color.White)
                )
            }
            SettingsDivider()
            SettingsRow(Icons.AutoMirrored.Rounded.HelpOutline, Sky, stringResource(R.string.how_to_play), null, "settings_how_to_play", onHowToPlay)
            SettingsDivider()
            SettingsRow(
                Icons.Rounded.SystemUpdate,
                Mint,
                stringResource(R.string.check_for_updates),
                when (updateCheck.status) {
                    UpdateCheckStatus.UP_TO_DATE -> stringResource(R.string.update_up_to_date_short, updateCheck.currentVersion)
                    UpdateCheckStatus.READY_TO_INSTALL -> stringResource(R.string.update_installable_title, updateCheck.latestVersion.orEmpty())
                    UpdateCheckStatus.AVAILABLE, UpdateCheckStatus.DOWNLOAD_FAILED ->
                        stringResource(R.string.update_ready_title, updateCheck.latestVersion.orEmpty())
                    UpdateCheckStatus.DOWNLOADING -> stringResource(R.string.update_downloading)
                    else -> stringResource(R.string.version_footer, updateCheck.currentVersion)
                },
                "settings_check_updates",
                onCheckUpdates
            )
            SettingsDivider()
            SettingsRow(
                Icons.Rounded.DeleteForever,
                MaterialTheme.colorScheme.error,
                stringResource(R.string.reset_progress),
                null,
                "settings_reset",
                onReset,
                titleColor = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SettingIcon(icon: ImageVector, color: Color) {
    Box(
        Modifier
            .size(36.dp)
            .background(color, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = inkOn(color), modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String?,
    tag: String,
    onClick: () -> Unit,
    titleColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingIcon(icon, color)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
