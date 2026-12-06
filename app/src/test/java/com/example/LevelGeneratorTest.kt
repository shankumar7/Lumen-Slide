package com.example

import com.example.game.Chapter
import com.example.game.LevelGenerator
import com.example.game.PuzzlePhysics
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
}
