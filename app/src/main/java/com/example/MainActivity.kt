package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DailyRepository
import com.example.data.GameDatabase
import com.example.data.ProgressRepository
import com.example.data.RewardsRepository
import com.example.data.SettingsRepository
import com.example.data.ThemeMode
import com.example.game.Chapter
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.MainTab
import com.example.ui.components.BottomTabBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.tab
import com.example.ui.theme.LumenSlideTheme
import com.example.updates.ApkInstaller
import com.example.updates.HttpApkDownloader
import com.example.updates.UpdateDownloader
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val database = GameDatabase.getInstance(applicationContext)
        val repository = ProgressRepository(database.levelProgressDao())
        val dailyRepository = DailyRepository(applicationContext)
        val updateDownloader = HttpApkDownloader(applicationContext)
        val rewardsRepository = RewardsRepository(applicationContext)
        val settingsRepository = SettingsRepository(applicationContext)
        val appContext = applicationContext

        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Status and navigation bar icons follow the theme the player picked, not only the system's.
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            LumenSlideTheme(darkTheme = dark) {
                val systemHaptics = LocalHapticFeedback.current
                val haptics = remember(settings.hapticsEnabled, systemHaptics) {
                    if (settings.hapticsEnabled) systemHaptics else SilentHaptics
                }
                CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                    LumenSlideApp(
                        repository = repository,
                        dailyRepository = dailyRepository,
                        updateDownloader = updateDownloader,
                        rewardsRepository = rewardsRepository,
                        settingsRepository = settingsRepository,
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
}

/** Used when the player turns vibration off in Settings. */
private object SilentHaptics : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

/** True on Wi-Fi or another network that is not billed by the megabyte. */
private fun isUnmeteredNetwork(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
    val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
}

/**
 * Hides the phone's navigation bar (gesture pill or 3-button bar) while a level is on screen, so
 * the board gets the whole height. A swipe in from the edge shows it briefly.
 */
@Composable
private fun ImmersivePlay(playing: Boolean) {
    val context = LocalContext.current
    LaunchedEffect(playing) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (playing) {
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        } else {
            controller.show(WindowInsetsCompat.Type.navigationBars())
        }
    }
}

@Composable
fun LumenSlideApp(
    repository: ProgressRepository,
    dailyRepository: DailyRepository,
    updateDownloader: UpdateDownloader,
    rewardsRepository: RewardsRepository,
    settingsRepository: SettingsRepository,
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
    val settings by settingsRepository.settings.collectAsStateWithLifecycle()

    val currentTab = screen.tab
    ImmersivePlay(playing = currentTab == null)

    // Back from any other tab returns Home; back on Home leaves the app as usual.
    BackHandler(enabled = currentTab != null && currentTab != MainTab.HOME) {
        viewModel.openTab(MainTab.HOME)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                // The tab bar sits on top of the system navigation bar, so screens above it skip that inset.
                .then(if (currentTab != null) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier)
        ) {
            AnimatedContent(
                targetState = screen,
                // Switching chapters inside Levels updates in place instead of fading the whole screen.
                contentKey = { it::class },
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
                            onOpenQuests = { viewModel.openTab(MainTab.QUESTS) },
                            onOpenProfile = { viewModel.openTab(MainTab.PROFILE) },
                            onCheckForUpdates = { viewModel.checkForUpdates() },
                            onDownloadUpdate = { viewModel.downloadUpdate() },
                            onInstallUpdate = onInstallUpdate,
                            onOpenRelease = onOpenRelease
                        )
                    }

                    is AppScreen.LevelSelect -> {
                        val chapterIndex = (screen as? AppScreen.LevelSelect)?.chapterIndex ?: target.chapterIndex
                        LevelSelectScreen(
                            selectedChapterIndex = chapterIndex,
                            overallProgress = overallProgress,
                            onSelectChapter = { idx -> viewModel.selectChapterTab(idx) },
                            onSelectLevel = { levelNum -> viewModel.startLevel(levelNum, fromLevelSelect = true) },
                            onToggleFreePlay = { viewModel.toggleFreePlay() },
                            onBack = { viewModel.openTab(MainTab.HOME) },
                            showBackButton = false
                        )
                    }

                    is AppScreen.Quests -> {
                        QuestsScreen(
                            dailyProgress = dailyProgress,
                            rewards = rewards,
                            onPlayDaily = { viewModel.startDaily() },
                            onClaimQuest = { index -> viewModel.claimQuest(index) }
                        )
                    }

                    is AppScreen.Profile -> {
                        ProfileScreen(
                            overallProgress = overallProgress,
                            dailyProgress = dailyProgress,
                            rewards = rewards,
                            settings = settings,
                            updateCheck = updateCheck,
                            onThemeChange = settingsRepository::setThemeMode,
                            onHapticsChange = settingsRepository::setHapticsEnabled,
                            onCheckForUpdates = { viewModel.checkForUpdates() },
                            onDownloadUpdate = { viewModel.downloadUpdate() },
                            onInstallUpdate = onInstallUpdate,
                            onOpenRelease = onOpenRelease,
                            onResetProgress = { viewModel.resetAllProgress() }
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
                            onNextLevel = { viewModel.navigateBackFromPlay() },
                            onOpenLevelSelect = { viewModel.navigateBackFromPlay() },
                            onBack = { viewModel.navigateBackFromPlay() }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = currentTab != null,
            enter = slideInVertically(tween(220)) { it } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(160)) { it } + fadeOut(tween(160))
        ) {
            // Keep the last tab highlighted while the bar slides away into a level.
            val shown = remember { arrayOf(MainTab.HOME) }
            if (currentTab != null) shown[0] = currentTab
            BottomTabBar(
                selected = shown[0],
                onSelect = { viewModel.openTab(it) },
                questBadge = rewards.claimableQuests
            )
        }
    }
}
