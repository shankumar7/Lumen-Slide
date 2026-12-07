package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelProgressEntity
import com.example.game.Chapter
import com.example.ui.OverallProgressUiState
import com.example.ui.components.TileGlyph
import com.example.ui.components.chapterGlyph
import com.example.ui.components.pressScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectScreen(
    selectedChapterIndex: Int,
    overallProgress: OverallProgressUiState,
    onSelectChapter: (Int) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onToggleFreePlay: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val chapter = Chapter.entries[selectedChapterIndex.coerceIn(0, Chapter.entries.lastIndex)]
    var menuOpen by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("level_select_back")) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back_content_desc)
                            )
                        }
                    },
                    title = { Text(stringResource(R.string.level_select_title), style = MaterialTheme.typography.titleLarge) },
                    actions = {
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.more_options))
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.free_play)) },
                                    trailingIcon = {
                                        Checkbox(
                                            checked = overallProgress.freePlayUnlocked,
                                            onCheckedChange = null
                                        )
                                    },
                                    onClick = {
                                        menuOpen = false
                                        onToggleFreePlay()
                                    },
                                    modifier = Modifier.testTag("free_play_toggle")
                                )
                            }
                        }
                    }
                )
                ScrollableTabRow(
                    selectedTabIndex = chapter.index,
                    containerColor = MaterialTheme.colorScheme.surface,
                    edgePadding = 12.dp,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[chapter.index]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    Chapter.entries.forEach { item ->
                        Tab(
                            selected = item == chapter,
                            onClick = { onSelectChapter(item.index) },
                            selectedContentColor = MaterialTheme.colorScheme.onSurface,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = { Text(item.title, style = MaterialTheme.typography.titleSmall) },
                            modifier = Modifier.testTag("chapter_tab_${item.index}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 68.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ChapterHeader(chapter = chapter, progress = overallProgress.progressByLevel)
                }
                items((chapter.startLevel..chapter.endLevel).toList(), key = { it }) { levelNumber ->
                    val record = overallProgress.progressByLevel[levelNumber]
                    val unlocked = overallProgress.freePlayUnlocked ||
                        levelNumber <= overallProgress.highestUnlockedLevel
                    LevelCell(
                        levelNumber = levelNumber,
                        record = record,
                        unlocked = unlocked,
                        isNext = levelNumber == overallProgress.highestUnlockedLevel && record == null,
                        onClick = { onSelectLevel(levelNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterHeader(chapter: Chapter, progress: Map<Int, LevelProgressEntity>) {
    val range = chapter.startLevel..chapter.endLevel
    val cleared = range.count { progress.containsKey(it) }
    val stars = range.sumOf { progress[it]?.stars ?: 0 }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                TileGlyph(type = chapterGlyph(chapter), size = 34.dp, tint = chapter.accentColor)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(chapter.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = chapter.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.chapter_progress, cleared, range.count(), stars, range.count() * 3),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LevelCell(
    levelNumber: Int,
    record: LevelProgressEntity?,
    unlocked: Boolean,
    isNext: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val container = when {
        isNext -> colors.primaryContainer
        record != null -> colors.surfaceContainerHigh
        unlocked -> colors.surfaceContainerLow
        else -> colors.surfaceContainer.copy(alpha = 0.55f)
    }
    val content = when {
        isNext -> colors.onPrimaryContainer
        unlocked -> colors.onSurface
        else -> colors.onSurfaceVariant.copy(alpha = 0.6f)
    }
    val description = when {
        !unlocked -> stringResource(R.string.level_locked_desc, levelNumber)
        record != null -> stringResource(R.string.level_cleared_desc, levelNumber, record.stars, record.bestMoves)
        else -> stringResource(R.string.level_label, levelNumber)
    }
    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = MaterialTheme.shapes.medium,
        color = container,
        border = if (unlocked && record == null && !isNext) BorderStroke(1.dp, colors.outlineVariant) else null,
        interactionSource = interaction,
        modifier = Modifier
            .aspectRatio(1f)
            .pressScale(interaction)
            .semantics { contentDescription = description }
            .testTag("level_cell_$levelNumber")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!unlocked) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            } else {
                Text("$levelNumber", style = MaterialTheme.typography.headlineSmall, color = content)
                if (record != null) {
                    StarRow(earned = record.stars, size = 13.dp)
                }
            }
        }
    }
}
