package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameCatalog
import com.example.ui.AppScreen
import com.example.ui.NeonRushViewModel
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShareCardScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonRushTheme
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.OrbitronFamily

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NeonRushTheme {
                NeonRushRoot()
            }
        }
    }
}

@Composable
fun NeonRushRoot(vm: NeonRushViewModel = viewModel()) {
    val snapshot by vm.playerSnapshot.collectAsStateWithLifecycle()
    val missions by vm.missions.collectAsStateWithLifecycle()
    val achievements by vm.achievements.collectAsStateWithLifecycle()
    val weeklyRuns by vm.weeklyRuns.collectAsStateWithLifecycle()
    val allTimeRuns by vm.allTimeRuns.collectAsStateWithLifecycle()
    val screen by vm.screen.collectAsStateWithLifecycle()
    val isPaused by vm.isPaused.collectAsStateWithLifecycle()
    val runSessionId by vm.runSessionId.collectAsStateWithLifecycle()
    val lastSummary by vm.lastSummary.collectAsStateWithLifecycle()
    val toastMsg by vm.bannerToast.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> vm.onLifecycleResume()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> vm.onLifecyclePause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val selectedChar = GameCatalog.characterById(snapshot.profile.selectedCharacterId)
    val selectedSkin = GameCatalog.skinById(snapshot.profile.selectedSkinId)
    val dailyEvent = vm.dailyEvent
    val claimableMissions = missions.count { it.isCompleted && !it.claimed } +
        achievements.count { it.unlocked && !it.claimed }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_nav"
        ) { currentScreen ->
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(
                    snapshot = snapshot,
                    character = selectedChar,
                    trailSkin = selectedSkin,
                    dailyEvent = dailyEvent,
                    claimableMissionsCount = claimableMissions,
                    onPlay = { vm.startNewRun() },
                    onOpenShop = { vm.navigate(AppScreen.SHOP) },
                    onOpenMissions = { vm.navigate(AppScreen.MISSIONS) },
                    onOpenDailyRewards = { vm.navigate(AppScreen.DAILY_REWARDS) },
                    onOpenLeaderboard = { vm.navigate(AppScreen.LEADERBOARD) },
                    onOpenSettings = { vm.navigate(AppScreen.SETTINGS) },
                    onCharacterTapped = {
                        vm.soundEngine.playJump()
                        vm.haptics.lightTap()
                    }
                )

                AppScreen.PLAYING -> key(runSessionId) {
                    GameplayScreen(
                        character = selectedChar,
                        trailSkin = selectedSkin,
                        dailyEvent = dailyEvent,
                        isPaused = isPaused,
                        soundEnabled = snapshot.profile.soundEnabled,
                        musicEnabled = snapshot.profile.musicEnabled,
                        audioCallbacks = vm.gameAudioCallbacks,
                        onTogglePause = { vm.setPaused(it) },
                        onToggleSound = { vm.toggleSound() },
                        onToggleMusic = { vm.toggleMusic() },
                        onRestart = { vm.startNewRun() },
                        onQuitHome = { vm.navigate(AppScreen.HOME) },
                        onGameOver = { vm.onRunCompleted(it) }
                    )
                }

                AppScreen.GAME_OVER -> {
                    val summary = lastSummary
                    if (summary != null) {
                        GameOverScreen(
                            summary = summary,
                            bestScore = snapshot.profile.bestScore,
                            onRetry = { vm.startNewRun() },
                            onHome = { vm.navigate(AppScreen.HOME) },
                            onShareScore = { vm.navigate(AppScreen.SHARE_CARD) }
                        )
                    } else {
                        vm.navigate(AppScreen.HOME)
                    }
                }

                AppScreen.SHOP -> ShopScreen(
                    snapshot = snapshot,
                    onSelectOrBuyCharacter = { vm.selectOrBuyCharacter(it) },
                    onSelectOrBuySkin = { vm.selectOrBuySkin(it) },
                    onBack = { vm.navigate(AppScreen.HOME) }
                )

                AppScreen.MISSIONS -> MissionsScreen(
                    coins = snapshot.profile.coins,
                    missions = missions,
                    achievements = achievements,
                    onClaimMission = { vm.claimMission(it) },
                    onClaimAchievement = { vm.claimAchievement(it) },
                    onBack = { vm.navigate(AppScreen.HOME) }
                )

                AppScreen.DAILY_REWARDS -> DailyRewardsScreen(
                    snapshot = snapshot,
                    onClaimDailyReward = { vm.claimDailyReward() },
                    onBack = { vm.navigate(AppScreen.HOME) }
                )

                AppScreen.LEADERBOARD -> LeaderboardScreen(
                    coins = snapshot.profile.coins,
                    weeklyRuns = weeklyRuns,
                    allTimeRuns = allTimeRuns,
                    dailyEvent = dailyEvent,
                    onPlayNow = { vm.startNewRun() },
                    onBack = { vm.navigate(AppScreen.HOME) }
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    snapshot = snapshot,
                    onToggleSound = { vm.toggleSound(it) },
                    onToggleMusic = { vm.toggleMusic(it) },
                    onToggleHaptics = { vm.toggleHaptics(it) },
                    onSaveName = { vm.updatePlayerName(it) },
                    onResetProgress = { vm.resetProgress() },
                    onBack = { vm.navigate(AppScreen.HOME) }
                )

                AppScreen.SHARE_CARD -> {
                    val summary = lastSummary
                    if (summary != null) {
                        ShareCardScreen(
                            playerName = snapshot.profile.playerName,
                            playerLevel = snapshot.level,
                            summary = summary,
                            bestScore = snapshot.profile.bestScore,
                            coins = snapshot.profile.coins,
                            onBack = { vm.navigate(AppScreen.GAME_OVER) }
                        )
                    } else {
                        vm.navigate(AppScreen.HOME)
                    }
                }
            }
        }

        // Global Neon Celebration Toast Banner
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = NeonSurface.copy(alpha = 0.96f),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
            ) {
                Text(
                    text = toastMsg.orEmpty(),
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}
