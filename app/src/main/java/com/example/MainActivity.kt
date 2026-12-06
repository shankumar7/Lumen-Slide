package com.example

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameDatabase
import com.example.data.ProgressRepository
import com.example.game.Chapter
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.theme.LumenSlideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = GameDatabase.getInstance(applicationContext)
        val repository = ProgressRepository(database.levelProgressDao())

        setContent {
            LumenSlideTheme {
                LumenSlideApp(
                    repository = repository,
                    onOpenRelease = { url ->
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                )
            }
        }
    }
}

@Composable
fun LumenSlideApp(
    repository: ProgressRepository,
    onOpenRelease: (String) -> Unit
) {
    val factory = remember(repository) { GameViewModel.Factory(repository) }
    val viewModel: GameViewModel = viewModel(factory = factory)

    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val overallProgress by viewModel.overallProgress.collectAsStateWithLifecycle()
    val playState by viewModel.playState.collectAsStateWithLifecycle()
    val updateCheck by viewModel.updateCheck.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = screen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_transition"
    ) { target ->
        when (target) {
            is AppScreen.Home -> {
                HomeScreen(
                    overallProgress = overallProgress,
                    updateCheck = updateCheck,
                    onContinuePlay = { levelNum -> viewModel.startLevel(levelNum, fromLevelSelect = false) },
                    onOpenLevelSelect = { chapterIdx -> viewModel.openLevelSelect(chapterIdx) },
                    onCheckForUpdates = { viewModel.checkForUpdates() },
                    onOpenRelease = onOpenRelease,
                    onResetProgress = { viewModel.resetAllProgress() }
                )
            }

            is AppScreen.LevelSelect -> {
                LevelSelectScreen(
                    selectedChapterIndex = target.chapterIndex,
                    overallProgress = overallProgress,
                    onSelectChapter = { idx -> viewModel.selectChapterTab(idx) },
                    onSelectLevel = { levelNum -> viewModel.startLevel(levelNum, fromLevelSelect = true) },
                    onToggleFreePlay = { viewModel.toggleFreePlay() },
                    onBack = { viewModel.navigateHome() }
                )
            }

            is AppScreen.Play -> {
                val bestMoves = overallProgress.progressByLevel[playState.level.levelNumber]?.bestMoves
                PlayScreen(
                    state = playState,
                    bestMovesForLevel = bestMoves,
                    onSwipe = { dir -> viewModel.swipe(dir) },
                    onUndo = { viewModel.undo() },
                    onHint = { viewModel.requestHint() },
                    onRestart = { viewModel.restartLevel() },
                    onNextLevel = { viewModel.nextLevel() },
                    onOpenLevelSelect = {
                        viewModel.openLevelSelect(Chapter.forLevel(playState.level.levelNumber).index)
                    },
                    onBack = { viewModel.navigateBackFromPlay() }
                )
            }
        }
    }
}
