package com.example

import android.content.SharedPreferences
import com.example.data.DailyRepository
import com.example.data.LevelProgressDao
import com.example.data.LevelProgressEntity
import com.example.data.ProgressRepository
import com.example.data.RewardsRepository
import com.example.game.Badge
import com.example.game.BadgeStats
import com.example.game.ClearFacts
import com.example.game.QuestKind
import com.example.game.Quests
import com.example.game.RewardLine
import com.example.ui.AppScreen
import com.example.ui.MainTab
import com.example.ui.tab
import com.example.game.RewardKind
import com.example.ui.UpdateCheckStatus
import com.example.updates.GitHubReleaseUpdateChecker
import com.example.updates.ReleaseCheckResult
import com.example.updates.UpdateDownloader
import java.io.File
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

    @Test
    fun clearsEarnXpRanksAndBadges() {
        val rewards = RewardsRepository(FakePrefs())
        val vm = GameViewModel(
            progressRepository = ProgressRepository(FakeDao()),
            dailyRepository = DailyRepository(FakePrefs()),
            rewardsRepository = rewards
        )
        vm.startLevel(1)
        val level = vm.playState.value.level
        val solution = requireNotNull(PuzzlePhysics.solveOptimal(level))

        solution.forEach { vm.swipe(it) }
        val first = requireNotNull(awaitNotNull { vm.playState.value.completion?.reward })
        // First clear 20 + 3 stars 30 + on par 10 + no hint 5.
        assertEquals(65, first.total)
        assertEquals(listOf(Badge.FIRST_SLIDE), first.newBadges)
        assertFalse(first.rankedUp)

        // A second perfect first clear continues the combo and crosses into rank 2 (100 XP).
        vm.startLevel(2)
        PuzzlePhysics.solveOptimal(vm.playState.value.level)!!.forEach { vm.swipe(it) }
        val second = requireNotNull(awaitNotNull { vm.playState.value.completion?.reward })
        assertEquals(5, second.lines.single { it.kind == RewardKind.COMBO }.points)
        assertTrue("crossing 100 XP should rank up", second.rankedUp)

        // Replaying an already perfect level pays only the small replay bonus.
        vm.startLevel(1)
        solution.forEach { vm.swipe(it) }
        val replay = requireNotNull(awaitNotNull { vm.playState.value.completion?.reward })
        assertEquals(5, replay.total)
        assertEquals(first.total + second.total + replay.total, rewards.state.value.totalXp)
        assertEquals(rewards.state.value.totalXp, vm.rewards.value.totalXp)
    }

    @Test
    fun newReleaseDownloadsByItselfOnUnmeteredNetworks() {
        val apk = File.createTempFile("LumenSlide-9.9.9", ".apk").apply { deleteOnExit() }
        var downloads = 0
        val checker = object : GitHubReleaseUpdateChecker() {
            override suspend fun check(currentVersion: String) = ReleaseCheckResult.UpdateAvailable(
                version = "9.9.9",
                releaseUrl = "https://github.com/shankumar7/Lumen-Slide/releases/tag/v9.9.9",
                releaseNotes = null,
                apkUrl = "https://github.com/shankumar7/Lumen-Slide/releases/download/v9.9.9/LumenSlide.apk",
                apkSizeBytes = 1L
            )
        }
        val downloader = UpdateDownloader { _, _, onProgress ->
            downloads++
            onProgress(1f)
            apk
        }
        val vm = GameViewModel(
            progressRepository = ProgressRepository(FakeDao()),
            dailyRepository = DailyRepository(FakePrefs()),
            updateDownloader = downloader,
            releaseUpdateChecker = checker,
            canAutoDownload = { true }
        )
        val ready = awaitNotNull {
            vm.updateCheck.value.takeIf { it.status == UpdateCheckStatus.READY_TO_INSTALL }
        }
        assertNotNull("update should be downloaded without a tap on Wi-Fi", ready)
        assertEquals(apk.absolutePath, ready!!.downloadedApkPath)
        assertEquals(1, downloads)

        val metered = GameViewModel(
            progressRepository = ProgressRepository(FakeDao()),
            dailyRepository = DailyRepository(FakePrefs()),
            updateDownloader = downloader,
            releaseUpdateChecker = checker,
            canAutoDownload = { false }
        )
        val available = awaitNotNull {
            metered.updateCheck.value.takeIf { it.status == UpdateCheckStatus.AVAILABLE }
        }
        assertNotNull("on mobile data the update waits for a tap", available)
        assertEquals(1, downloads)
    }

    @Test
    fun questsTrackClearsPayOnceAndResetNextDay() {
        val prefs = FakePrefs()
        val rewards = RewardsRepository(prefs)
        val day = 20_000L
        rewards.refresh(day)
        val quests = rewards.state.value.quests
        assertEquals(Quests.PER_DAY, quests.size)
        assertEquals("the Daily Rift is always the first quest", QuestKind.PLAY_DAILY, quests.first().spec.kind)
        assertEquals("quests are all different kinds", quests.size, quests.map { it.spec.kind }.toSet().size)

        // A Daily Rift clear completes the first quest and is reported on the result screen.
        val facts = ClearFacts(stars = 3, noHint = true, underPar = true, isDaily = true, xp = 0)
        val outcome = rewards.award(listOf(RewardLine(RewardKind.FIRST_CLEAR, 20)), day, combo = 1, facts = facts) { xp, combo ->
            BadgeStats(0, 0, false, combo, 0, xp)
        }
        assertTrue(outcome.questsCompleted.any { it.kind == QuestKind.PLAY_DAILY })
        val ready = rewards.state.value.quests.first()
        assertTrue(ready.claimable)

        val before = rewards.state.value.totalXp
        assertEquals(ready.spec.rewardXp, rewards.claimQuest(0, day))
        assertEquals(before + ready.spec.rewardXp, rewards.state.value.totalXp)
        assertEquals("a quest pays only once", 0, rewards.claimQuest(0, day))
        assertTrue(rewards.state.value.quests.first().claimed)

        // Next day: fresh quests, nothing carried over.
        rewards.refresh(day + 1)
        assertTrue(rewards.state.value.quests.none { it.claimed || it.progress > 0 })
        rewards.award(listOf(RewardLine(RewardKind.REPLAY, 5)), day + 1, combo = 0,
            facts = facts.copy(isDaily = false)) { xp, combo -> BadgeStats(0, 0, false, combo, 0, xp) }
        assertEquals(
            "yesterday's daily clear must not count today",
            0, rewards.state.value.quests.first().progress
        )
    }

    @Test
    fun tabsNavigateAndDailyReturnsToQuests() {
        val vm = newViewModel()
        vm.openTab(MainTab.QUESTS)
        assertEquals(AppScreen.Quests, vm.screen.value)
        vm.startDaily()
        assertEquals(AppScreen.Daily, vm.screen.value)
        assertEquals("play screens hide the tab bar", null, vm.screen.value.tab)
        vm.navigateBackFromPlay()
        assertEquals("the Daily Rift returns to the tab it started from", AppScreen.Quests, vm.screen.value)

        vm.openTab(MainTab.LEVELS)
        assertTrue(vm.screen.value is AppScreen.LevelSelect)
        vm.openTab(MainTab.PROFILE)
        assertEquals(MainTab.PROFILE, vm.screen.value.tab)
        vm.openTab(MainTab.HOME)
        assertEquals(AppScreen.Home, vm.screen.value)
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
