package com.example

import android.content.SharedPreferences
import com.example.data.DailyRepository
import com.example.data.LevelProgressDao
import com.example.data.LevelProgressEntity
import com.example.data.ProgressRepository
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.PuzzleLevel
import com.example.game.PuzzlePhysics
import com.example.ui.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun solvingLevelBlocksFurtherInputAndRecordsCompletion() {
        val vm = newViewModel()
        vm.startLevel(1)
        val level = vm.playState.value.level
        val solution = requireNotNull(PuzzlePhysics.solveOptimal(level)) { "level 1 must be solvable" }

        solution.forEach { vm.swipe(it) }

        val solved = vm.playState.value
        assertTrue("puck should be marked solved", solved.isSolved)
        assertFalse("solved board must not accept input", solved.acceptsInput)
        assertEquals(level.parMoves, solved.moves)

        val completion = awaitNotNull { vm.playState.value.completion }
        assertNotNull("completion should be recorded", completion)
        assertEquals(3, completion!!.stars)
        assertEquals(level.parMoves, completion.moves)
        assertEquals(level.parMoves, completion.parMoves)

        val movesBefore = solved.moves
        val posBefore = solved.puckPos
        for (dir in Direction.entries) {
            vm.swipe(dir)
            vm.undo()
        }
        val after = vm.playState.value
        assertEquals("swipe/undo after solve must not change moves", movesBefore, after.moves)
        assertEquals("swipe/undo after solve must not change puck position", posBefore, after.puckPos)
    }

    @Test
    fun laserHitCostsAMoveAndCanBeUndone() {
        val vm = newViewModel()
        vm.startLevel(81)
        val level = vm.playState.value.level
        val approach = requireNotNull(findHazardApproach(level)) {
            "level 81 should have a laser reachable through non-hazard slides"
        }

        approach.prefix.forEach { vm.swipe(it) }
        val beforeHit = vm.playState.value
        assertEquals(approach.prefix.size, beforeHit.moves)
        assertFalse(beforeHit.isHazardAlert)

        vm.swipe(approach.hazardDir)
        val hit = vm.playState.value
        assertEquals("laser hit should send the puck back to start", level.start, hit.puckPos)
        assertEquals("laser hit should cost exactly one move", beforeHit.moves + 1, hit.moves)
        assertTrue("laser hit should raise the hazard alert", hit.isHazardAlert)
        assertTrue("laser hit should be recorded in history", hit.history.isNotEmpty())
        assertEquals(beforeHit.history.size + 1, hit.history.size)

        vm.undo()
        val undone = vm.playState.value
        assertEquals("undo should restore the pre-hit position", beforeHit.puckPos, undone.puckPos)
        assertEquals("undo should restore the pre-hit move count", beforeHit.moves, undone.moves)
        assertEquals(beforeHit.collectedKeys, undone.collectedKeys)
        assertFalse(undone.isHazardAlert)
    }

    @Test
    fun hintCapsStarsAtTwo() {
        val vm = newViewModel()
        vm.startLevel(1)
        val level = vm.playState.value.level

        vm.requestHint()
        val hinted = requireNotNull(awaitNotNull { vm.playState.value.takeIf { it.hintDirection != null } }) {
            "hint should arrive within the timeout"
        }
        assertEquals(1, hinted.hintsUsed)
        assertFalse(hinted.isComputingHint)
        assertEquals("a hint must not move the puck", level.start, hinted.puckPos)

        val solution = requireNotNull(
            PuzzlePhysics.solveOptimal(level, startPos = hinted.puckPos, collectedKeys = hinted.collectedKeys)
        ) { "level 1 must be solvable from the hinted position" }
        assertEquals("hint should suggest the first step of an optimal route", solution.first(), hinted.hintDirection)

        solution.forEach { vm.swipe(it) }

        val completion = awaitNotNull { vm.playState.value.completion }
        assertNotNull("completion should be recorded", completion)
        assertEquals("a hint caps the result at 2 stars even at par", 2, completion!!.stars)
        assertEquals(1, completion.hintsUsed)
    }

    @Test
    fun dailyRunRecordsStreakAndHasNoNextLevel() {
        val vm = newViewModel()
        vm.startDaily()
        val level = vm.playState.value.level
        assertTrue("daily play should use a daily board", level.isDaily)

        val solution = requireNotNull(PuzzlePhysics.solveOptimal(level)) { "daily level must be solvable" }
        solution.forEach { vm.swipe(it) }

        val completion = awaitNotNull { vm.playState.value.completion }
        assertNotNull("daily completion should be recorded", completion)
        assertTrue(completion!!.isDaily)
        assertFalse("daily runs never advance to a next level", completion.hasNextLevel)
        assertEquals(1, completion.dailyStreak)
        assertEquals(1, vm.dailyProgress.value.currentStreak)
        assertTrue(vm.dailyProgress.value.completedToday)
    }

    // --- helpers -----------------------------------------------------------------------------

    private fun newViewModel(prefs: SharedPreferences = FakePrefs()): GameViewModel =
        GameViewModel(
            progressRepository = ProgressRepository(FakeDao()),
            dailyRepository = DailyRepository(prefs)
        )

    /**
     * Polls [read] for up to ~2 seconds. Needed for the paths that hop to Dispatchers.Default
     * or Dispatchers.IO, where the result lands asynchronously.
     */
    private fun <T : Any> awaitNotNull(timeoutMs: Long = 2_000, read: () -> T?): T? {
        val deadline = System.nanoTime() + timeoutMs * 1_000_000L
        while (true) {
            read()?.let { return it }
            if (System.nanoTime() >= deadline) return null
            Thread.sleep(10)
        }
    }

    private data class HazardApproach(val prefix: List<Direction>, val hazardDir: Direction)

    /**
     * Breadth-first search over (position, collected keys) using only slides that neither hit a
     * hazard nor reach the goal. Returns the first state from which some slide hits a laser.
     */
    private fun findHazardApproach(level: PuzzleLevel, maxStates: Int = 50_000): HazardApproach? {
        class Node(val pos: GridPos, val keys: Set<GridPos>, val path: List<Direction>)

        val queue = ArrayDeque<Node>()
        val seen = HashSet<Pair<GridPos, Set<GridPos>>>()
        val start = Node(level.start, emptySet(), emptyList())
        queue.add(start)
        seen.add(start.pos to start.keys)

        while (queue.isNotEmpty() && seen.size <= maxStates) {
            val node = queue.removeFirst()
            for (dir in Direction.entries) {
                val res = PuzzlePhysics.simulateSlide(level, node.pos, node.keys, dir)
                if (res.hitHazard) return HazardApproach(node.path, dir)
                if (!res.moved || res.reachedGoal) continue
                if (seen.add(res.endPos to res.collectedKeys)) {
                    queue.add(Node(res.endPos, res.collectedKeys, node.path + dir))
                }
            }
        }
        return null
    }

    private class FakeDao : LevelProgressDao {
        private val rows = MutableStateFlow<List<LevelProgressEntity>>(emptyList())

        override fun observeAllProgress(): Flow<List<LevelProgressEntity>> = rows

        override suspend fun getProgress(levelNumber: Int): LevelProgressEntity? =
            rows.value.firstOrNull { it.levelNumber == levelNumber }

        override suspend fun upsertProgress(progress: LevelProgressEntity) {
            rows.update { list -> list.filterNot { it.levelNumber == progress.levelNumber } + progress }
        }

        override suspend fun clearAllProgress() {
            rows.value = emptyList()
        }
    }

    private class FakePrefs : SharedPreferences {
        private val data = HashMap<String, Any>()

        @Synchronized
        override fun getAll(): MutableMap<String, *> = HashMap(data)

        @Synchronized
        override fun getString(key: String, defValue: String?): String? =
            data[key] as? String ?: defValue

        @Suppress("UNCHECKED_CAST")
        @Synchronized
        override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
            (data[key] as? Set<String>)?.toMutableSet() ?: defValues

        @Synchronized
        override fun getInt(key: String, defValue: Int): Int = data[key] as? Int ?: defValue

        @Synchronized
        override fun getLong(key: String, defValue: Long): Long = data[key] as? Long ?: defValue

        @Synchronized
        override fun getFloat(key: String, defValue: Float): Float = data[key] as? Float ?: defValue

        @Synchronized
        override fun getBoolean(key: String, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue

        @Synchronized
        override fun contains(key: String): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = FakeEditor()

        override fun registerOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) = Unit

        override fun unregisterOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) = Unit

        private inner class FakeEditor : SharedPreferences.Editor {
            // Staged writes, applied atomically on apply()/commit() like the real Editor.
            private val pending = HashMap<String, Any>()
            private var clearRequested = false

            private fun stage(key: String, value: Any?): SharedPreferences.Editor {
                // Like Android, a null value means "remove this key".
                pending[key] = value ?: REMOVED
                return this
            }

            override fun putString(key: String, value: String?): SharedPreferences.Editor = stage(key, value)

            override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor =
                stage(key, values?.toSet())

            override fun putInt(key: String, value: Int): SharedPreferences.Editor = stage(key, value)

            override fun putLong(key: String, value: Long): SharedPreferences.Editor = stage(key, value)

            override fun putFloat(key: String, value: Float): SharedPreferences.Editor = stage(key, value)

            override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = stage(key, value)

            override fun remove(key: String): SharedPreferences.Editor = stage(key, null)

            override fun clear(): SharedPreferences.Editor {
                clearRequested = true
                pending.clear()
                return this
            }

            override fun commit(): Boolean {
                applyStaged()
                return true
            }

            override fun apply() {
                applyStaged()
            }

            private fun applyStaged() {
                synchronized(this@FakePrefs) {
                    if (clearRequested) data.clear()
                    for ((key, value) in pending) {
                        if (value === REMOVED) data.remove(key) else data[key] = value
                    }
                }
                pending.clear()
                clearRequested = false
            }
        }

        private companion object {
            val REMOVED = Any()
        }
    }
}
