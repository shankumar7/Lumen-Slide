package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ChapterAmber
import com.example.ui.theme.ChapterCopper
import com.example.ui.theme.ChapterCrimson
import com.example.ui.theme.ChapterEmerald
import com.example.ui.theme.ChapterGranite

enum class Direction(val dr: Int, val dc: Int, val label: String) {
    UP(-1, 0, "Up"),
    DOWN(1, 0, "Down"),
    LEFT(0, -1, "Left"),
    RIGHT(0, 1, "Right")
}

data class GridPos(val row: Int, val col: Int)

enum class TileType {
    EMPTY,
    WALL,
    STOP_PAD,
    PORTAL_A,
    PORTAL_B,
    KEY,
    HAZARD,
    GOAL
}

enum class Chapter(
    val index: Int,
    val title: String,
    val subtitle: String,
    val mechanicTag: String,
    val startLevel: Int,
    val endLevel: Int,
    val accentColor: Color
) {
    DAWN_COURTYARD(
        index = 0,
        title = "Dawn Courtyard",
        subtitle = "Slide until something stops you",
        mechanicTag = "Walls",
        startLevel = 1,
        endLevel = 20,
        accentColor = ChapterGranite
    ),
    EMERALD_ANCHOR(
        index = 1,
        title = "Emerald Anchor",
        subtitle = "Stop pads catch the stone mid-slide",
        mechanicTag = "Stop pads",
        startLevel = 21,
        endLevel = 40,
        accentColor = ChapterEmerald
    ),
    AMBER_SANCTUM(
        index = 2,
        title = "Amber Sanctum",
        subtitle = "Collect every key to light the house",
        mechanicTag = "Prism keys",
        startLevel = 41,
        endLevel = 60,
        accentColor = ChapterAmber
    ),
    COPPER_RIFT(
        index = 3,
        title = "Copper Rift",
        subtitle = "Portals send the stone to their twin",
        mechanicTag = "Warp portals",
        startLevel = 61,
        endLevel = 80,
        accentColor = ChapterCopper
    ),
    CRIMSON_CROWN(
        index = 4,
        title = "Crimson Crown",
        subtitle = "Lasers send you back to the start",
        mechanicTag = "Lasers",
        startLevel = 81,
        endLevel = 100,
        accentColor = ChapterCrimson
    );

    companion object {
        const val TOTAL_LEVELS = 100
        const val MAX_TOTAL_STARS = TOTAL_LEVELS * 3

        fun forLevel(levelNumber: Int): Chapter {
            return entries.firstOrNull { levelNumber in it.startLevel..it.endLevel }
                ?: DAWN_COURTYARD
        }
    }
}

data class PuzzleLevel(
    val levelNumber: Int,
    val chapter: Chapter,
    val rows: Int,
    val cols: Int,
    val grid: List<List<TileType>>,
    val start: GridPos,
    val goal: GridPos,
    val keys: List<GridPos>,
    val portalAPair: Pair<GridPos, GridPos>? = null,
    val portalBPair: Pair<GridPos, GridPos>? = null,
    val parMoves: Int,
    val mechanicHint: String? = null,
    /** Local epoch day this board was generated for, or null for a campaign level. */
    val dailyEpochDay: Long? = null
) {
    val isDaily: Boolean get() = dailyEpochDay != null

    fun tileAt(row: Int, col: Int): TileType = grid[row][col]
    fun tileAt(pos: GridPos): TileType = grid[pos.row][pos.col]
    fun inBounds(row: Int, col: Int): Boolean = row in 0 until rows && col in 0 until cols

    fun calculateStars(moves: Int): Int = when {
        moves <= parMoves -> 3
        moves <= parMoves + 2 -> 2
        else -> 1
    }
}

data class SlideResult(
    val endPos: GridPos,
    val pathSegments: List<List<GridPos>>,
    val collectedKeys: Set<GridPos>,
    val hitHazard: Boolean,
    val reachedGoal: Boolean,
    val moved: Boolean,
    val usedPortal: Boolean,
    val usedStopPad: Boolean
)
