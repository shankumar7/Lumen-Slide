package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AnchorEmerald
import com.example.ui.theme.BeaconGold
import com.example.ui.theme.HazardCoral
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.RiftViolet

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
        subtitle = "Master momentum & walls",
        mechanicTag = "Pure Slide",
        startLevel = 1,
        endLevel = 20,
        accentColor = LumenCyan
    ),
    EMERALD_ANCHOR(
        index = 1,
        title = "Emerald Anchor",
        subtitle = "Stop mid-flight on anchor pads",
        mechanicTag = "+ Stop Pads",
        startLevel = 21,
        endLevel = 40,
        accentColor = AnchorEmerald
    ),
    AMBER_SANCTUM(
        index = 2,
        title = "Amber Sanctum",
        subtitle = "Collect prism keys to unlock exit",
        mechanicTag = "+ Prism Keys",
        startLevel = 41,
        endLevel = 60,
        accentColor = BeaconGold
    ),
    VIOLET_RIFT(
        index = 3,
        title = "Violet Rift",
        subtitle = "Warp through paired portals",
        mechanicTag = "+ Warp Portals",
        startLevel = 61,
        endLevel = 80,
        accentColor = RiftViolet
    ),
    CRIMSON_CROWN(
        index = 4,
        title = "Crimson Crown",
        subtitle = "Dodge lasers & master every tile",
        mechanicTag = "+ Laser Hazards",
        startLevel = 81,
        endLevel = 100,
        accentColor = HazardCoral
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
