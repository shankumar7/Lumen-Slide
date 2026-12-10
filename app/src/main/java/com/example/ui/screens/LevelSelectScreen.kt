package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelProgressEntity
import com.example.game.Chapter
import com.example.ui.OverallProgressUiState
import com.example.ui.components.Badge
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyCard
import com.example.ui.components.ChunkyColors
import com.example.ui.components.ChunkyProgressBar
import com.example.ui.components.Mascot
import com.example.ui.components.PebbleMood
import com.example.ui.components.TileGlyph
import com.example.ui.components.chapterGlyph
import com.example.ui.theme.lipFor
import kotlin.math.sin
import com.example.ui.theme.inkOn
import com.example.ui.theme.accentText

@Composable
fun LevelSelectScreen(
    selectedChapterIndex: Int,
    overallProgress: OverallProgressUiState,
    onSelectChapter: (Int) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onToggleFreePlay: () -> Unit,
    onBack: () -> Unit,
    /** False when shown as a tab: tabs are top-level, so there is nothing to go back to. */
    showBackButton: Boolean = true
) {
    BackHandler(onBack = onBack)
    val chapter = Chapter.entries[selectedChapterIndex.coerceIn(0, Chapter.entries.lastIndex)]
    var menuOpen by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBackButton) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("level_select_back")) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back_content_desc)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(
                        stringResource(R.string.level_select_title),
                        style = if (showBackButton) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.free_play)) },
                                trailingIcon = {
                                    Checkbox(checked = overallProgress.freePlayUnlocked, onCheckedChange = null)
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
                ChapterChips(selected = chapter, onSelect = onSelectChapter)
            }
        }
    ) { innerPadding ->
        val listState = rememberLazyListState()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp)
            ) {
                item(key = "banner_${chapter.index}") {
                    ChapterBanner(chapter = chapter, progress = overallProgress.progressByLevel)
                    Spacer(Modifier.height(20.dp))
                }
                val levels = (chapter.startLevel..chapter.endLevel).toList()
                items(levels, key = { it }) { levelNumber ->
                    val record = overallProgress.progressByLevel[levelNumber]
                    val unlocked = overallProgress.freePlayUnlocked ||
                        levelNumber <= overallProgress.highestUnlockedLevel
                    val isNext = levelNumber == overallProgress.highestUnlockedLevel && record == null
                    PathStop(
                        indexInChapter = levelNumber - chapter.startLevel,
                        levelNumber = levelNumber,
                        accent = chapter.accentColor,
                        record = record,
                        unlocked = unlocked,
                        isNext = isNext,
                        onClick = { onSelectLevel(levelNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterChips(selected: Chapter, onSelect: (Int) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Chapter.entries.toList(), key = { it.index }) { item ->
            val isSelected = item == selected
            ChunkyButton(
                onClick = { onSelect(item.index) },
                colors = if (isSelected) ChunkyColors.candy(item.accentColor) else ChunkyColors.neutral(),
                shape = RoundedCornerShape(50),
                lip = 3.dp,
                contentPadding = PaddingValues(start = 10.dp, end = 16.dp),
                modifier = Modifier
                    .height(46.dp)
                    .testTag("chapter_tab_${item.index}")
            ) {
                TileGlyph(
                    type = chapterGlyph(item),
                    size = 22.dp,
                    tint = if (isSelected) inkOn(item.accentColor) else item.accentColor
                )
                Spacer(Modifier.width(6.dp))
                Text(item.title, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ChapterBanner(chapter: Chapter, progress: Map<Int, LevelProgressEntity>) {
    val range = chapter.startLevel..chapter.endLevel
    val cleared = range.count { progress.containsKey(it) }
    val stars = range.sumOf { progress[it]?.stars ?: 0 }
    val accent = chapter.accentColor
    ChunkyCard(color = accent, edge = lipFor(accent), lip = 6.dp) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.chapter_number, chapter.index + 1).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = inkOn(accent).copy(alpha = 0.85f)
                    )
                    Text(chapter.title, style = MaterialTheme.typography.headlineMedium, color = inkOn(accent))
                    Text(chapter.subtitle, style = MaterialTheme.typography.bodyMedium, color = inkOn(accent).copy(alpha = 0.9f))
                }
                Badge(color = Color.White.copy(alpha = 0.22f), modifier = Modifier.size(60.dp), shape = RoundedCornerShape(18.dp)) {
                    TileGlyph(type = chapterGlyph(chapter), size = 38.dp, tint = inkOn(accent))
                }
            }
            Spacer(Modifier.height(12.dp))
            ChunkyProgressBar(
                fraction = cleared / range.count().toFloat(),
                color = Color.White,
                track = lipFor(accent),
                height = 12.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.chapter_progress, cleared, range.count(), stars, range.count() * 3),
                style = MaterialTheme.typography.labelMedium,
                color = inkOn(accent)
            )
        }
    }
}

/** One stop on the winding path. Stops sway left and right so the chapter reads as a trail. */
@Composable
private fun PathStop(
    indexInChapter: Int,
    levelNumber: Int,
    accent: Color,
    record: LevelProgressEntity?,
    unlocked: Boolean,
    isNext: Boolean,
    onClick: () -> Unit
) {
    val sway = sin(indexInChapter * 0.9f)
    val nodeSize = if (isNext) 84.dp else 72.dp
    val description = when {
        !unlocked -> stringResource(R.string.level_locked_desc, levelNumber)
        record != null -> stringResource(R.string.level_cleared_desc, levelNumber, record.stars, record.bestMoves)
        else -> stringResource(R.string.level_label, levelNumber)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isNext) 150.dp else 112.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset(x = (sway * 84).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isNext) {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(12.dp))
                        .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        stringResource(R.string.start).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = accentText(accent)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            Box(
                modifier = if (isNext) {
                    Modifier
                        .border(5.dp, accent.copy(alpha = 0.3f), CircleShape)
                        .padding(7.dp)
                } else Modifier
            ) {
                ChunkyButton(
                    onClick = onClick,
                    enabled = unlocked,
                    colors = when {
                        record != null || isNext -> ChunkyColors.candy(accent)
                        else -> ChunkyColors.neutral().copy(content = accent)
                    },
                    shape = CircleShape,
                    lip = 6.dp,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(width = nodeSize, height = nodeSize + 6.dp)
                        .semantics { contentDescription = description }
                        .testTag("level_cell_$levelNumber")
                ) {
                    if (!unlocked) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(26.dp))
                    } else {
                        Text(
                            "$levelNumber",
                            style = if (isNext) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            }
            if (record != null) {
                Spacer(Modifier.height(4.dp))
                StarRow(earned = record.stars, size = 18.dp)
            }
        }
        if (isNext) {
            // Pebble waits on the far side of the next stop.
            Mascot(
                mood = PebbleMood.HAPPY,
                size = 84.dp,
                modifier = Modifier.offset(x = (sway * 84).dp + (if (sway >= 0f) -120 else 120).dp, y = 14.dp)
            )
        }
    }
}
