package com.example

import com.example.game.Chapter
import com.example.game.LevelGenerator
import com.example.game.PuzzleLevel
import com.example.game.PuzzlePhysics
import com.example.game.TileType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelGeneratorTest {

    @Test
    fun all100LevelsAreSolvableAndProgressInDifficulty() {
        val chapterParAverages = mutableMapOf<Chapter, MutableList<Int>>()

        for (levelNum in 1..Chapter.TOTAL_LEVELS) {
            val level = LevelGenerator.getLevel(levelNum)
            assertEquals("Level number mismatch", levelNum, level.levelNumber)

            val solution = PuzzlePhysics.solveOptimal(level, maxDepth = 24)
            assertNotNull("Level $levelNum must be solvable", solution)
            val moves = solution!!.size
            assertTrue("Level $levelNum optimal moves ($moves) should be >= 2", moves >= 2)
            assertEquals(
                "Level $levelNum parMoves should match optimal BFS length",
                moves,
                level.parMoves
            )

            // Verify replaying the optimal solution actually completes the level without hitting hazards
            var pos = level.start
            var keys = emptySet<com.example.game.GridPos>()
            var reached = false
            for (dir in solution) {
                val res = PuzzlePhysics.simulateSlide(level, pos, keys, dir)
                assertTrue("Move $dir on level $levelNum must move puck", res.moved)
                assertTrue("Move $dir on level $levelNum must not hit hazard", !res.hitHazard)
                pos = res.endPos
                keys = res.collectedKeys
                if (res.reachedGoal) reached = true
            }
            assertTrue("Optimal solution on level $levelNum must reach goal", reached)

            chapterParAverages.getOrPut(level.chapter) { mutableListOf() }.add(moves)
        }

        val ch1Avg = chapterParAverages[Chapter.DAWN_COURTYARD]!!.average()
        val ch3Avg = chapterParAverages[Chapter.AMBER_SANCTUM]!!.average()
        val ch5Avg = chapterParAverages[Chapter.CRIMSON_CROWN]!!.average()

        assertTrue(
            "Chapter 3 avg ($ch3Avg) should be harder than Chapter 1 avg ($ch1Avg)",
            ch3Avg > ch1Avg
        )
        assertTrue(
            "Chapter 5 avg ($ch5Avg) should be harder than Chapter 3 avg ($ch3Avg)",
            ch5Avg > ch3Avg
        )
    }

    @Test
    fun keysAndHazardsChangeTheOptimalRouteFromChapter3On() {
        val weakLevels = mutableListOf<String>()
        for (levelNum in 41..Chapter.TOTAL_LEVELS) {
            val level = LevelGenerator.getLevel(levelNum)
            if (level.keys.isNotEmpty()) {
                val keyless = level.copy(
                    grid = level.grid.map { r -> r.map { if (it == TileType.KEY) TileType.EMPTY else it } },
                    keys = emptyList()
                )
                val direct = PuzzlePhysics.solveOptimal(keyless, maxDepth = level.parMoves)
                if (direct != null && direct.size >= level.parMoves) weakLevels += "$levelNum keys"
            }
            if (level.grid.any { TileType.HAZARD in it }) {
                val safe = level.copy(
                    grid = level.grid.map { r -> r.map { if (it == TileType.HAZARD) TileType.EMPTY else it } }
                )
                val reckless = PuzzlePhysics.solveOptimal(safe, maxDepth = level.parMoves)
                if (reckless != null && reckless.size >= level.parMoves) weakLevels += "$levelNum hazards"
            }
        }
        assertTrue("Decorative mechanics found in: $weakLevels", weakLevels.isEmpty())
    }

    @Test
    fun dailyLevelsAreDeterministicAndSolvable() {
        val firstDay = 20_000L
        for (day in firstDay until firstDay + 28) {
            val level = LevelGenerator.dailyLevel(day)
            assertEquals(day, level.dailyEpochDay)
            assertTrue(level.isDaily)
            assertEquals(LevelGenerator.DAILY_LEVEL_NUMBER, level.levelNumber)
            val solution = PuzzlePhysics.solveOptimal(level, maxDepth = 24)
            assertNotNull("Daily level for day $day must be solvable", solution)
            assertEquals("Daily par for day $day", solution!!.size, level.parMoves)
            assertTrue("Daily level for day $day should be a real puzzle", level.parMoves >= 6)
            assertEquals(level.grid, LevelGenerator.dailyLevel(day).grid)
        }
        val boards: Set<List<List<TileType>>> = (firstDay until firstDay + 7).map { LevelGenerator.dailyLevel(it).grid }.toSet()
        assertEquals("Each day of the week should have a distinct board", 7, boards.size)
    }

    @Suppress("unused")
    private fun describe(level: PuzzleLevel) = "L${level.levelNumber} par=${level.parMoves}"
}
