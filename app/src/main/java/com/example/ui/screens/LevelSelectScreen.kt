package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Chapter
import com.example.ui.OverallProgressUiState
import com.example.ui.theme.BeaconGold
import com.example.ui.theme.DimSlate
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeck
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StarlightWhite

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

    val chapter = Chapter.entries.getOrElse(selectedChapterIndex) { Chapter.DAWN_COURTYARD }
    val levelNumbers = (chapter.startLevel..chapter.endLevel).toList()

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
                    .widthIn(max = 680.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("level_select_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back_content_desc),
                                tint = StarlightWhite
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.level_select_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = StarlightWhite
                            )
                            Text(
                                text = "${overallProgress.completedCount}/100 cleared · ${overallProgress.totalStars}/300 ★",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate
                            )
                        }
                    }

                    // Free Play Unlock Chip (allows testing any of the 100 levels immediately)
                    FilterChip(
                        selected = overallProgress.freePlayUnlocked,
                        onClick = onToggleFreePlay,
                        label = {
                            Text(
                                text = if (overallProgress.freePlayUnlocked) "All Open" else "Free Play",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (overallProgress.freePlayUnlocked) {
                                    Icons.Rounded.LockOpen
                                } else {
                                    Icons.Rounded.Lock
                                },
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianCard,
                            labelColor = MistSlate,
                            iconColor = MistSlate,
                            selectedContainerColor = LumenCyan.copy(alpha = 0.2f),
                            selectedLabelColor = LumenCyan,
                            selectedLeadingIconColor = LumenCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = overallProgress.freePlayUnlocked,
                            borderColor = ObsidianBorder,
                            selectedBorderColor = LumenCyan.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("free_play_toggle")
                    )
                }

                // 5 Chapter Tabs
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(Chapter.entries, key = { it.name }) { item ->
                        val isSelected = item.index == chapter.index
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) item.accentColor.copy(alpha = 0.22f) else ObsidianCard,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) item.accentColor else ObsidianBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectChapter(item.index) }
                                .testTag("chapter_tab_${item.index}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Ch ${item.index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) item.accentColor else MistSlate
                                )
                                Text(
                                    text = "${item.startLevel}–${item.endLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) StarlightWhite else DimSlate
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selected Chapter Info Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianDeck,
                    border = BorderStroke(1.dp, chapter.accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite
                            )
                            Text(
                                text = chapter.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSlate
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = chapter.accentColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = chapter.mechanicTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = chapter.accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 20-Level Grid for Selected Chapter
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 76.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(levelNumbers, key = { it }) { levelNum ->
                        val record = overallProgress.progressByLevel[levelNum]
                        val isUnlocked = overallProgress.freePlayUnlocked ||
                            levelNum <= overallProgress.highestUnlockedLevel
                        val isCurrentNext = levelNum == overallProgress.highestUnlockedLevel && record == null

                        LevelTileCard(
                            levelNumber = levelNum,
                            stars = record?.stars ?: 0,
                            isCompleted = record != null,
                            isUnlocked = isUnlocked,
                            isCurrentNext = isCurrentNext,
                            accentColor = chapter.accentColor,
                            onClick = {
                                if (isUnlocked) onSelectLevel(levelNum)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelTileCard(
    levelNumber: Int,
    stars: Int,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isCurrentNext: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val bgColor = when {
        isCurrentNext -> accentColor.copy(alpha = 0.22f)
        isCompleted -> ObsidianCard
        isUnlocked -> ObsidianDeck
        else -> ObsidianVoid
    }
    val borderColor = when {
        isCurrentNext -> accentColor
        isCompleted -> accentColor.copy(alpha = 0.45f)
        isUnlocked -> ObsidianBorder
        else -> ObsidianBorder.copy(alpha = 0.45f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isCurrentNext) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_tile_$levelNumber")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!isUnlocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Level $levelNumber locked",
                    tint = DimSlate,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$levelNumber",
                    style = MaterialTheme.typography.labelMedium,
                    color = DimSlate
                )
            } else {
                Text(
                    text = "$levelNumber",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrentNext) accentColor else StarlightWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (isCompleted) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (s <= stars) BeaconGold else DimSlate.copy(alpha = 0.45f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                } else if (isCurrentNext) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accentColor)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "NEXT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianVoid,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "OPEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSlate
                    )
                }
            }
        }
    }
}
