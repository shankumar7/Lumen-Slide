package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import com.example.data.LevelProgressEntity
import com.example.data.ProgressRepository
import com.example.game.Chapter
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.LevelGenerator
import com.example.game.PuzzleLevel
import com.example.game.PuzzlePhysics
import com.example.updates.GitHubReleaseUpdateChecker
import com.example.updates.ReleaseCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface AppScreen {
    data object Home : AppScreen
    data class LevelSelect(val chapterIndex: Int = 0) : AppScreen
    data class Play(val levelNumber: Int) : AppScreen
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
    val hasNextLevel: Boolean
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
    val completion: LevelCompletion? = null
)

data class OverallProgressUiState(
    val progressByLevel: Map<Int, LevelProgressEntity> = emptyMap(),
    val completedCount: Int = 0,
    val totalStars: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val freePlayUnlocked: Boolean = false
)

enum class UpdateCheckStatus { IDLE, CHECKING, UP_TO_DATE, AVAILABLE, FAILED }

data class UpdateCheckUiState(
    val status: UpdateCheckStatus = UpdateCheckStatus.IDLE,
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val latestVersion: String? = null,
    val releaseUrl: String? = null,
    val releaseNotes: String? = null
)

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val releaseUpdateChecker: GitHubReleaseUpdateChecker = GitHubReleaseUpdateChecker()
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

    private val _updateCheck = MutableStateFlow(UpdateCheckUiState())
    val updateCheck: StateFlow<UpdateCheckUiState> = _updateCheck.asStateFlow()

    private var returnToLevelSelectChapter: Int? = null

    init {
        checkForUpdates()
    }

    fun checkForUpdates() {
        if (_updateCheck.value.status == UpdateCheckStatus.CHECKING) return
        _updateCheck.update { it.copy(status = UpdateCheckStatus.CHECKING) }
        viewModelScope.launch {
            _updateCheck.value = try {
                when (val result = releaseUpdateChecker.check(BuildConfig.VERSION_NAME)) {
                    is ReleaseCheckResult.UpdateAvailable -> UpdateCheckUiState(
                        status = UpdateCheckStatus.AVAILABLE,
                        latestVersion = result.version,
                        releaseUrl = result.releaseUrl,
                        releaseNotes = result.releaseNotes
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
        }
    }

    fun navigateHome() {
        returnToLevelSelectChapter = null
        _screen.value = AppScreen.Home
    }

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
        _screen.value = AppScreen.Play(clamped)

        viewModelScope.launch {
            val loadedLevel = withContext(Dispatchers.Default) {
                LevelGenerator.getLevel(clamped)
            }
            _playState.value = PlayUiState(
                level = loadedLevel,
                puckPos = loadedLevel.start,
                statusMessage = loadedLevel.mechanicHint
            )
        }
    }

    fun navigateBackFromPlay() {
        val chapter = returnToLevelSelectChapter
        if (chapter != null) {
            _screen.value = AppScreen.LevelSelect(chapter)
        } else {
            _screen.value = AppScreen.Home
        }
    }

    fun swipe(direction: Direction) {
        val current = _playState.value
        if (current.completion != null) return

        val result = PuzzlePhysics.simulateSlide(
            level = current.level,
            fromPos = current.puckPos,
            alreadyCollectedKeys = current.collectedKeys,
            direction = direction
        )
        if (!result.moved) return

        if (result.hitHazard) {
            _playState.update { state ->
                state.copy(
                    puckPos = state.level.start,
                    collectedKeys = emptySet(),
                    moves = 0,
                    history = emptyList(),
                    lastTrailSegments = result.pathSegments,
                    slideEventId = state.slideEventId + 1L,
                    hintDirection = null,
                    statusMessage = "Laser hit! Puck reset to start.",
                    isHazardAlert = true,
                    hazardFlashId = state.hazardFlashId + 1L
                )
            }
            return
        }

        val snapshot = MoveSnapshot(
            puckPos = current.puckPos,
            collectedKeys = current.collectedKeys,
            moves = current.moves
        )
        val newMoves = current.moves + 1
        val newHistory = current.history + snapshot

        if (result.reachedGoal) {
            val stars = current.level.calculateStars(newMoves)
            val levelNum = current.level.levelNumber
            val par = current.level.parMoves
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
                    isHazardAlert = false
                )
            }

            viewModelScope.launch {
                val isNewBest = progressRepository.recordLevelCompletion(
                    levelNumber = levelNum,
                    moves = newMoves,
                    stars = stars
                )
                _playState.update { state ->
                    if (state.level.levelNumber == levelNum) {
                        state.copy(
                            completion = LevelCompletion(
                                levelNumber = levelNum,
                                moves = newMoves,
                                parMoves = par,
                                stars = stars,
                                isNewBest = isNewBest,
                                hasNextLevel = levelNum < Chapter.TOTAL_LEVELS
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

    fun undo() {
        val current = _playState.value
        if (current.completion != null || current.history.isEmpty()) return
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
            statusMessage = current.level.mechanicHint
        )
    }

    fun nextLevel() {
        val currentNum = _playState.value.level.levelNumber
        if (currentNum < Chapter.TOTAL_LEVELS) {
            startLevel(currentNum + 1, fromLevelSelect = returnToLevelSelectChapter != null)
        }
    }

    fun requestHint() {
        val current = _playState.value
        if (current.completion != null || current.isComputingHint) return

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
                if (state.level.levelNumber != snapshotLevel.levelNumber ||
                    state.puckPos != snapshotPos
                ) {
                    state.copy(isComputingHint = false)
                } else {
                    val dir = solution?.firstOrNull()
                    if (dir != null) {
                        state.copy(
                            isComputingHint = false,
                            hintDirection = dir,
                            isHazardAlert = false,
                            statusMessage = "Hint: Slide ${dir.label} (${solution.size} moves to goal)"
                        )
                    } else {
                        state.copy(
                            isComputingHint = false,
                            hintDirection = null,
                            isHazardAlert = true,
                            statusMessage = "Try Undo or Restart — optimal route is back a step!"
                        )
                    }
                }
            }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            progressRepository.resetAllProgress()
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

    class Factory(
        private val repository: ProgressRepository,
        private val releaseUpdateChecker: GitHubReleaseUpdateChecker = GitHubReleaseUpdateChecker()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                return GameViewModel(repository, releaseUpdateChecker) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
