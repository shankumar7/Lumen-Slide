package com.example

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DailyRepository
import com.example.data.GameDatabase
import com.example.data.ProgressRepository
import com.example.data.RewardsRepository
import com.example.game.Chapter
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.theme.LumenSlideTheme
import com.example.updates.ApkInstaller
import com.example.updates.HttpApkDownloader
import com.example.updates.UpdateDownloader
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bar icons follow the light or dark theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val database = GameDatabase.getInstance(applicationContext)
        val repository = ProgressRepository(database.levelProgressDao())
        val dailyRepository = DailyRepository(applicationContext)
        val updateDownloader = HttpApkDownloader(applicationContext)
        val rewardsRepository = RewardsRepository(applicationContext)
        val appContext = applicationContext

        setContent {
            LumenSlideTheme {
                LumenSlideApp(
                    repository = repository,
                    dailyRepository = dailyRepository,
                    updateDownloader = updateDownloader,
                    rewardsRepository = rewardsRepository,
                    canAutoDownload = { isUnmeteredNetwork(appContext) },
                    onOpenRelease = { url ->
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    onInstallUpdate = { path -> ApkInstaller.install(this, File(path)) }
                )
            }
        }
    }
}

/** True on Wi-Fi or another network that is not billed by the megabyte. */
private fun isUnmeteredNetwork(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
    val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
}

@Composable
fun LumenSlideApp(
    repository: ProgressRepository,
    dailyRepository: DailyRepository,
    updateDownloader: UpdateDownloader,
    rewardsRepository: RewardsRepository,
    canAutoDownload: () -> Boolean,
    onOpenRelease: (String) -> Unit,
    onInstallUpdate: (String) -> Unit
) {
    val factory = remember(repository, dailyRepository, updateDownloader, rewardsRepository) {
        GameViewModel.Factory(
            repository = repository,
            dailyRepository = dailyRepository,
            updateDownloader = updateDownloader,
            rewardsRepository = rewardsRepository,
            canAutoDownload = canAutoDownload
        )
    }
    val viewModel: GameViewModel = viewModel(factory = factory)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAppResumed() }

    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val overallProgress by viewModel.overallProgress.collectAsStateWithLifecycle()
    val playState by viewModel.playState.collectAsStateWithLifecycle()
    val updateCheck by viewModel.updateCheck.collectAsStateWithLifecycle()
    val dailyProgress by viewModel.dailyProgress.collectAsStateWithLifecycle()
    val rewards by viewModel.rewards.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(tween(durationMillis = 210, delayMillis = 90)) togetherWith fadeOut(tween(durationMillis = 90))
        },
        label = "screen_transition"
    ) { target ->
        when (target) {
            is AppScreen.Home -> {
                // Roll "today" and the streak over if the app stayed open past midnight.
                LaunchedEffect(Unit) { viewModel.refreshDaily() }
                HomeScreen(
                    overallProgress = overallProgress,
                    dailyProgress = dailyProgress,
                    updateCheck = updateCheck,
                    rewards = rewards,
                    onContinuePlay = { levelNum -> viewModel.startLevel(levelNum, fromLevelSelect = false) },
                    onPlayDaily = { viewModel.startDaily() },
                    onOpenLevelSelect = { chapterIdx -> viewModel.openLevelSelect(chapterIdx) },
                    onCheckForUpdates = { viewModel.checkForUpdates() },
                    onDownloadUpdate = { viewModel.downloadUpdate() },
                    onInstallUpdate = onInstallUpdate,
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

            is AppScreen.Daily -> {
                PlayScreen(
                    state = playState,
                    bestMovesForLevel = dailyProgress.bestMovesToday,
                    onSwipe = { dir -> viewModel.swipe(dir) },
                    onUndo = { viewModel.undo() },
                    onHint = { viewModel.requestHint() },
                    onRestart = { viewModel.restartLevel() },
                    onNextLevel = { viewModel.navigateHome() },
                    onOpenLevelSelect = { viewModel.navigateHome() },
                    onBack = { viewModel.navigateHome() }
                )
            }
        }
    }
}
