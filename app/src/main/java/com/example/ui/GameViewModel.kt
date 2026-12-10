package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import com.example.data.DailyProgress
import com.example.data.DailyRepository
import com.example.data.LevelProgressEntity
import com.example.data.ProgressRepository
import com.example.data.RewardOutcome
import com.example.data.RewardsRepository
import com.example.data.RewardsState
import com.example.game.BadgeStats
import com.example.game.ClearFacts
import com.example.game.Rewards
import com.example.game.Chapter
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.LevelGenerator
import com.example.game.PuzzleLevel
import com.example.game.PuzzlePhysics
import com.example.updates.GitHubReleaseUpdateChecker
import com.example.updates.UpdateDownloader
import com.example.updates.ReleaseCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The four destinations in the bottom tab bar. */
enum class MainTab { HOME, LEVELS, QUESTS, PROFILE }

sealed interface AppScreen {
    data object Home : AppScreen
    data class LevelSelect(val chapterIndex: Int = 0) : AppScreen
    data object Quests : AppScreen
    data object Profile : AppScreen
    data class Play(val levelNumber: Int) : AppScreen
    data object Daily : AppScreen
}

/** The tab a screen belongs to, or null for full-screen play. */
val AppScreen.tab: MainTab?
    get() = when (this) {
        AppScreen.Home -> MainTab.HOME
        is AppScreen.LevelSelect -> MainTab.LEVELS
        AppScreen.Quests -> MainTab.QUESTS
        AppScreen.Profile -> MainTab.PROFILE
        is AppScreen.Play, AppScreen.Daily -> null
    }

data class MoveSnapshot(
    val puckPos: GridPos,
    val collectedKeys: Set<GridPos>,
    val moves: Int
)

data class LevelCompletion(
    val levelNumber: Int,
    val moves: Int,
    val parMoves: Int,
    val stars: Int,
    val isNewBest: Boolean,
    val hasNextLevel: Boolean,
    val hintsUsed: Int = 0,
    val isDaily: Boolean = false,
    val dailyStreak: Int = 0,
    /** Points, rank and badges from this clear; null when rewards are not wired in. */
    val reward: RewardOutcome? = null
)

data class PlayUiState(
    val level: PuzzleLevel = LevelGenerator.getLevel(1),
    val puckPos: GridPos = LevelGenerator.getLevel(1).start,
    val collectedKeys: Set<GridPos> = emptySet(),
    val moves: Int = 0,
    val history: List<MoveSnapshot> = emptyList(),
    val lastTrailSegments: List<List<GridPos>> = emptyList(),
    val slideEventId: Long = 0L,
    val hintDirection: Direction? = null,
    val statusMessage: String? = null,
    val isHazardAlert: Boolean = false,
    val hazardFlashId: Long = 0L,
    val isComputingHint: Boolean = false,
    /** Hints taken since this level was opened (restarts included); any hint caps the result at 2 stars. */
    val hintsUsed: Int = 0,
    /** Set the moment the puck reaches an unlocked beacon, before the result is saved. */
    val isSolved: Boolean = false,
    val completion: LevelCompletion? = null
) {
    val acceptsInput: Boolean get() = !isSolved && completion == null

    /** Stars this attempt would earn if it ended in [moves] moves. */
    fun projectedStars(moves: Int): Int {
        val raw = level.calculateStars(moves)
        return if (hintsUsed > 0) minOf(raw, MAX_STARS_WITH_HINT) else raw
    }

    companion object {
        const val MAX_STARS_WITH_HINT = 2
    }
}

data class OverallProgressUiState(
    val progressByLevel: Map<Int, LevelProgressEntity> = emptyMap(),
    val completedCount: Int = 0,
    val totalStars: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val freePlayUnlocked: Boolean = false
)

enum class UpdateCheckStatus {
    IDLE, CHECKING, UP_TO_DATE, AVAILABLE, FAILED, DOWNLOADING, READY_TO_INSTALL, DOWNLOAD_FAILED
}

data class UpdateCheckUiState(
    val status: UpdateCheckStatus = UpdateCheckStatus.IDLE,
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val latestVersion: String? = null,
    val releaseUrl: String? = null,
    val releaseNotes: String? = null,
    val apkUrl: String? = null,
    val apkSizeBytes: Long? = null,
    /** 0..1 while downloading with a known size, null when the size is unknown. */
    val downloadProgress: Float? = null,
    val downloadedApkPath: String? = null
) {
    /** True when a newer release exists, whatever stage its download is at. */
    val hasUpdate: Boolean
        get() = status == UpdateCheckStatus.AVAILABLE ||
            status == UpdateCheckStatus.DOWNLOADING ||
            status == UpdateCheckStatus.READY_TO_INSTALL ||
            status == UpdateCheckStatus.DOWNLOAD_FAILED

    val canDownloadInApp: Boolean get() = apkUrl != null
}

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val dailyRepository: DailyRepository,
    private val updateDownloader: UpdateDownloader? = null,
    private val releaseUpdateChecker: GitHubReleaseUpdateChecker = GitHubReleaseUpdateChecker(),
    private val rewardsRepository: RewardsRepository? = null,
    /** True when a release may download on its own (an unmetered network such as Wi-Fi). */
    private val canAutoDownload: () -> Boolean = { false },
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _freePlayUnlocked = MutableStateFlow(false)

    val overallProgress: StateFlow<OverallProgressUiState> = combine(
        progressRepository.progressByLevel,
        _freePlayUnlocked
    ) { map, freePlay ->
        val completedCount = map.size
        val totalStars = map.values.sumOf { it.stars }
        val maxCompleted = map.keys.maxOrNull() ?: 0
        val highestUnlocked = (maxCompleted + 1).coerceIn(1, Chapter.TOTAL_LEVELS)
        OverallProgressUiState(
            progressByLevel = map,
            completedCount = completedCount,
            totalStars = totalStars,
            highestUnlockedLevel = highestUnlocked,
            freePlayUnlocked = freePlay
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OverallProgressUiState()
    )

    private val _playState = MutableStateFlow(createInitialPlayState(1))
    val playState: StateFlow<PlayUiState> = _playState.asStateFlow()

    val dailyProgress: StateFlow<DailyProgress> = dailyRepository.progress

    private val _updateCheck = MutableStateFlow(UpdateCheckUiState())
    val updateCheck: StateFlow<UpdateCheckUiState> = _updateCheck.asStateFlow()

    val rewards: StateFlow<RewardsState> = rewardsRepository?.state ?: MutableStateFlow(RewardsState())

    private var returnToLevelSelectChapter: Int? = null

    /** Where the Daily Rift returns to: the tab it was started from. */
    private var dailyReturnScreen: AppScreen = AppScreen.Home

    /** Perfect (3-star) clears in a row this session; a lower result breaks the chain. */
    private var perfectCombo = 0

    private var lastUpdateCheckAt = 0L

    init {
        checkForUpdates()
    }

    /** Called when the app comes back to the foreground: refreshes today's goal and re-checks releases now and then. */
    fun onAppResumed() {
        rewardsRepository?.refresh(DailyRepository.currentEpochDay(clock()))
        if (clock() - lastUpdateCheckAt >= UPDATE_RECHECK_MILLIS) checkForUpdates()
    }

    fun checkForUpdates() {
        val status = _updateCheck.value.status
        if (status == UpdateCheckStatus.CHECKING ||
            status == UpdateCheckStatus.DOWNLOADING ||
            status == UpdateCheckStatus.READY_TO_INSTALL
        ) return
        lastUpdateCheckAt = clock()
        _updateCheck.update { it.copy(status = UpdateCheckStatus.CHECKING) }
        viewModelScope.launch {
            _updateCheck.value = try {
                when (val result = releaseUpdateChecker.check(BuildConfig.VERSION_NAME)) {
                    is ReleaseCheckResult.UpdateAvailable -> UpdateCheckUiState(
                        status = UpdateCheckStatus.AVAILABLE,
                        latestVersion = result.version,
                        releaseUrl = result.releaseUrl,
                        releaseNotes = result.releaseNotes,
                        apkUrl = result.apkUrl,
                        apkSizeBytes = result.apkSizeBytes
                    )
                    is ReleaseCheckResult.UpToDate -> UpdateCheckUiState(
                        status = UpdateCheckStatus.UP_TO_DATE,
                        latestVersion = result.latestVersion
                    )
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                UpdateCheckUiState(status = UpdateCheckStatus.FAILED)
            }
            // Over-the-air: on Wi-Fi the new version downloads quietly, so it is one tap to install.
            val checked = _updateCheck.value
            if (checked.status == UpdateCheckStatus.AVAILABLE && checked.canDownloadInApp &&
                updateDownloader != null && runCatching(canAutoDownload).getOrDefault(false)
            ) {
                downloadUpdate()
            }
        }
    }

    /** Downloads the newer release's APK; the UI then hands the file to Android's installer. */
    fun downloadUpdate() {
        val current = _updateCheck.value
        val downloader = updateDownloader ?: return
        val url = current.apkUrl ?: return
        val version = current.latestVersion ?: return
        if (current.status != UpdateCheckStatus.AVAILABLE &&
            current.status != UpdateCheckStatus.DOWNLOAD_FAILED
        ) return

        _updateCheck.update { it.copy(status = UpdateCheckStatus.DOWNLOADING, downloadProgress = 0f) }
        viewModelScope.launch {
            try {
                val file = downloader.download(url, version) { progress ->
                    _updateCheck.update { state ->
                        if (state.status == UpdateCheckStatus.DOWNLOADING) {
                            state.copy(downloadProgress = progress)
                        } else state
                    }
                }
                _updateCheck.update {
                    it.copy(
                        status = UpdateCheckStatus.READY_TO_INSTALL,
                        downloadProgress = 1f,
                        downloadedApkPath = file.absolutePath
                    )
                }
            } catch (cancellation: CancellationException) {
                _updateCheck.update { it.copy(status = UpdateCheckStatus.AVAILABLE, downloadProgress = null) }
                throw cancellation
            } catch (_: Exception) {
                _updateCheck.update {
                    it.copy(status = UpdateCheckStatus.DOWNLOAD_FAILED, downloadProgress = null)
                }
            }
        }
    }

    fun navigateHome() {
        returnToLevelSelectChapter = null
        _screen.value = AppScreen.Home
    }

    /** Switches tabs. The Levels tab opens on the chapter of the next level to play. */
    fun openTab(tab: MainTab) {
        returnToLevelSelectChapter = null
        _screen.value = when (tab) {
            MainTab.HOME -> AppScreen.Home
            MainTab.LEVELS -> {
                val current = _screen.value
                if (current is AppScreen.LevelSelect) current
                else AppScreen.LevelSelect(Chapter.forLevel(overallProgress.value.highestUnlockedLevel).index)
            }
            MainTab.QUESTS -> {
                dailyRepository.refresh()
                rewardsRepository?.refresh(DailyRepository.currentEpochDay(clock()))
                AppScreen.Quests
            }
            MainTab.PROFILE -> AppScreen.Profile
        }
    }

    /** Pays out a finished quest; returns the XP it gave (0 if it was not ready). */
    fun claimQuest(index: Int): Int =
        rewardsRepository?.claimQuest(index, DailyRepository.currentEpochDay(clock())) ?: 0

    fun openLevelSelect(chapterIndex: Int = 0) {
        val clamped = chapterIndex.coerceIn(0, Chapter.entries.lastIndex)
        _screen.value = AppScreen.LevelSelect(clamped)
    }

    fun selectChapterTab(chapterIndex: Int) {
        val clamped = chapterIndex.coerceIn(0, Chapter.entries.lastIndex)
        if (_screen.value is AppScreen.LevelSelect) {
            _screen.value = AppScreen.LevelSelect(clamped)
        }
    }

    fun toggleFreePlay() {
        _freePlayUnlocked.update { !it }
    }

    fun startLevel(levelNumber: Int, fromLevelSelect: Boolean = false) {
        val clamped = levelNumber.coerceIn(1, Chapter.TOTAL_LEVELS)
        returnToLevelSelectChapter = if (fromLevelSelect) Chapter.forLevel(clamped).index else null
        // Levels generate in a few milliseconds and are cached, so load them synchronously:
        // the previous board must never stay live (and swipeable) while the new one appears.
        _playState.value = createInitialPlayState(clamped)
        _screen.value = AppScreen.Play(clamped)
    }

    fun startDaily() {
        dailyRepository.refresh()
        returnToLevelSelectChapter = null
        dailyReturnScreen = _screen.value.takeIf { it == AppScreen.Quests } ?: AppScreen.Home
        val level = LevelGenerator.dailyLevel(dailyRepository.progress.value.today)
        _playState.value = PlayUiState(
            level = level,
            puckPos = level.start,
            statusMessage = level.mechanicHint
        )
        _screen.value = AppScreen.Daily
    }

    fun refreshDaily() {
        dailyRepository.refresh()
    }

    fun navigateBackFromPlay() {
        val chapter = returnToLevelSelectChapter
        if (_screen.value == AppScreen.Daily) {
            _screen.value = dailyReturnScreen
        } else if (chapter != null) {
            _screen.value = AppScreen.LevelSelect(chapter)
        } else {
            _screen.value = AppScreen.Home
        }
    }

    fun swipe(direction: Direction) {
        val current = _playState.value
        if (!current.acceptsInput) return

        val result = PuzzlePhysics.simulateSlide(
            level = current.level,
            fromPos = current.puckPos,
            alreadyCollectedKeys = current.collectedKeys,
            direction = direction
        )
        if (!result.moved) return

        val snapshot = MoveSnapshot(
            puckPos = current.puckPos,
            collectedKeys = current.collectedKeys,
            moves = current.moves
        )
        val newMoves = current.moves + 1
        val newHistory = current.history + snapshot

        if (result.hitHazard) {
            // The hit still costs a move, but it can be undone instead of wiping the whole run.
            _playState.update { state ->
                state.copy(
                    puckPos = state.level.start,
                    collectedKeys = emptySet(),
                    moves = newMoves,
                    history = newHistory,
                    lastTrailSegments = result.pathSegments,
                    slideEventId = state.slideEventId + 1L,
                    hintDirection = null,
                    statusMessage = "Laser hit. Back to the start. Undo rewinds that slide.",
                    isHazardAlert = true,
                    hazardFlashId = state.hazardFlashId + 1L
                )
            }
            return
        }

        if (result.reachedGoal) {
            val stars = current.projectedStars(newMoves)
            val level = current.level
            val levelNum = level.levelNumber
            val par = level.parMoves
            val hintsUsed = current.hintsUsed
            _playState.update { state ->
                state.copy(
                    puckPos = result.endPos,
                    collectedKeys = result.collectedKeys,
                    moves = newMoves,
                    history = newHistory,
                    lastTrailSegments = result.pathSegments,
                    slideEventId = state.slideEventId + 1L,
                    hintDirection = null,
                    statusMessage = null,
                    isHazardAlert = false,
                    isSolved = true
                )
            }

            viewModelScope.launch {
                val dailyDay = level.dailyEpochDay
                val previousStars: Int?
                if (dailyDay != null) {
                    val daily = dailyRepository.progress.value
                    previousStars = if (daily.completedToday) daily.starsToday else null
                } else {
                    previousStars = progressRepository.progressByLevel.first()[levelNum]?.stars
                }
                val firstClear = previousStars == null
                // Perfect first clears build a combo; anything less breaks it; replays leave it alone.
                if (firstClear) perfectCombo = if (stars >= 3) perfectCombo + 1 else 0
                val combo = if (firstClear) perfectCombo else 0
                val isNewBest = if (dailyDay != null) {
                    withContext(Dispatchers.IO) {
                        dailyRepository.recordCompletion(dailyDay, newMoves, stars)
                    }
                } else {
                    progressRepository.recordLevelCompletion(
                        levelNumber = levelNum,
                        moves = newMoves,
                        stars = stars
                    )
                }
                val reward = awardPoints(
                    stars = stars,
                    previousStars = previousStars ?: 0,
                    moves = newMoves,
                    par = par,
                    hintsUsed = hintsUsed,
                    firstClear = firstClear,
                    isNewBest = isNewBest,
                    combo = combo,
                    isDaily = dailyDay != null,
                    noHint = hintsUsed == 0,
                    underPar = newMoves < par
                )
                _playState.update { state ->
                    if (state.level === level && state.isSolved) {
                        state.copy(
                            completion = LevelCompletion(
                                levelNumber = levelNum,
                                moves = newMoves,
                                parMoves = par,
                                stars = stars,
                                isNewBest = isNewBest,
                                hasNextLevel = dailyDay == null && levelNum < Chapter.TOTAL_LEVELS,
                                hintsUsed = hintsUsed,
                                isDaily = dailyDay != null,
                                dailyStreak = if (dailyDay != null) dailyRepository.progress.value.currentStreak else 0,
                                reward = reward
                            )
                        )
                    } else state
                }
            }
        } else {
            _playState.update { state ->
                state.copy(
                    puckPos = result.endPos,
                    collectedKeys = result.collectedKeys,
                    moves = newMoves,
                    history = newHistory,
                    lastTrailSegments = result.pathSegments,
                    slideEventId = state.slideEventId + 1L,
                    hintDirection = null,
                    statusMessage = if (state.isHazardAlert || state.hintDirection != null) {
                        state.level.mechanicHint
                    } else {
                        state.statusMessage
                    },
                    isHazardAlert = false
                )
            }
        }
    }

    /** Adds the points for one clear. Points are a bonus: if saving fails, the result still shows. */
    private suspend fun awardPoints(
        stars: Int,
        previousStars: Int,
        moves: Int,
        par: Int,
        hintsUsed: Int,
        firstClear: Boolean,
        isNewBest: Boolean,
        combo: Int,
        isDaily: Boolean,
        noHint: Boolean,
        underPar: Boolean
    ): RewardOutcome? {
        val rewards = rewardsRepository ?: return null
        return try {
            val lines = Rewards.pointsFor(
                stars = stars,
                previousStars = previousStars,
                moves = moves,
                par = par,
                hintsUsed = hintsUsed,
                firstClear = firstClear,
                isNewBest = isNewBest,
                combo = combo,
                isDaily = isDaily
            )
            val progress = progressRepository.progressByLevel.first()
            val starsByLevel = progress.mapValues { it.value.stars }
            val longestStreak = dailyRepository.progress.value.longestStreak
            withContext(Dispatchers.IO) {
                val facts = ClearFacts(stars = stars, noHint = noHint, underPar = underPar, isDaily = isDaily, xp = 0)
                rewards.award(lines, DailyRepository.currentEpochDay(clock()), combo, facts) { xp, bestCombo ->
                    BadgeStats(
                        levelsCleared = progress.size,
                        threeStarLevels = starsByLevel.count { it.value >= 3 },
                        hasPerfectChapter = Rewards.hasPerfectChapter(starsByLevel),
                        bestCombo = bestCombo,
                        longestDailyStreak = longestStreak,
                        totalXp = xp
                    )
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }
    }

    fun undo() {
        val current = _playState.value
        if (!current.acceptsInput || current.history.isEmpty()) return
        val last = current.history.last()
        _playState.update { state ->
            state.copy(
                puckPos = last.puckPos,
                collectedKeys = last.collectedKeys,
                moves = last.moves,
                history = state.history.dropLast(1),
                lastTrailSegments = emptyList(),
                hintDirection = null,
                isHazardAlert = false,
                statusMessage = state.level.mechanicHint
            )
        }
    }

    fun restartLevel() {
        val current = _playState.value
        _playState.value = PlayUiState(
            level = current.level,
            puckPos = current.level.start,
            statusMessage = current.level.mechanicHint,
            slideEventId = current.slideEventId + 1L,
            // A restart keeps the hint penalty so a revealed route can't be replayed for 3 stars.
            hintsUsed = current.hintsUsed
        )
    }

    fun nextLevel() {
        val currentLevel = _playState.value.level
        if (currentLevel.isDaily) return
        val currentNum = currentLevel.levelNumber
        if (currentNum < Chapter.TOTAL_LEVELS) {
            startLevel(currentNum + 1, fromLevelSelect = returnToLevelSelectChapter != null)
        }
    }

    fun requestHint() {
        val current = _playState.value
        if (!current.acceptsInput || current.isComputingHint) return

        _playState.update { it.copy(isComputingHint = true) }
        val snapshotLevel = current.level
        val snapshotPos = current.puckPos
        val snapshotKeys = current.collectedKeys

        viewModelScope.launch {
            val solution = withContext(Dispatchers.Default) {
                PuzzlePhysics.solveOptimal(
                    level = snapshotLevel,
                    startPos = snapshotPos,
                    collectedKeys = snapshotKeys,
                    maxDepth = 24
                )
            }
            _playState.update { state ->
                if (state.level !== snapshotLevel ||
                    state.puckPos != snapshotPos ||
                    state.collectedKeys != snapshotKeys ||
                    !state.acceptsInput
                ) {
                    state.copy(isComputingHint = false)
                } else {
                    val dir = solution?.firstOrNull()
                    if (dir != null) {
                        state.copy(
                            isComputingHint = false,
                            hintDirection = dir,
                            hintsUsed = state.hintsUsed + 1,
                            isHazardAlert = false,
                            statusMessage = "Hint: slide ${dir.label.lowercase()}. Hints cap this level at 2 stars."
                        )
                    } else {
                        state.copy(
                            isComputingHint = false,
                            hintDirection = null,
                            isHazardAlert = true,
                            statusMessage = "No route from here. Undo or restart."
                        )
                    }
                }
            }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            progressRepository.resetAllProgress()
            withContext(Dispatchers.IO) {
                dailyRepository.reset()
                rewardsRepository?.reset()
            }
            perfectCombo = 0
        }
    }

    private fun createInitialPlayState(levelNumber: Int): PlayUiState {
        val level = LevelGenerator.getLevel(levelNumber)
        return PlayUiState(
            level = level,
            puckPos = level.start,
            statusMessage = level.mechanicHint
        )
    }

    private companion object {
        const val UPDATE_RECHECK_MILLIS = 3 * 60 * 60 * 1000L
    }

    class Factory(
        private val repository: ProgressRepository,
        private val dailyRepository: DailyRepository,
        private val updateDownloader: UpdateDownloader? = null,
        private val releaseUpdateChecker: GitHubReleaseUpdateChecker = GitHubReleaseUpdateChecker(),
        private val rewardsRepository: RewardsRepository? = null,
        private val canAutoDownload: () -> Boolean = { false }
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                return GameViewModel(
                    repository,
                    dailyRepository,
                    updateDownloader,
                    releaseUpdateChecker,
                    rewardsRepository,
                    canAutoDownload
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
