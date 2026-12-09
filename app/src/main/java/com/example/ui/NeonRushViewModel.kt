package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticsHelper
import com.example.audio.SoundEngine
import com.example.data.DailyEvent
import com.example.data.GameCatalog
import com.example.data.RunSummary
import com.example.data.RunnerCharacter
import com.example.data.TrailSkin
import com.example.data.local.GameRepository
import com.example.data.local.NeonRushDatabase
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.PlayerSnapshot
import com.example.game.GameAudioCallbacks
import com.example.game.RunResultData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME,
    PLAYING,
    GAME_OVER,
    SHOP,
    MISSIONS,
    DAILY_REWARDS,
    LEADERBOARD,
    SETTINGS,
    SHARE_CARD
}

class NeonRushViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NeonRushDatabase.getInstance(application)
    private val repository = GameRepository(db.dao())
    val soundEngine = SoundEngine()
    val haptics = HapticsHelper(application)

    val playerSnapshot: StateFlow<PlayerSnapshot> = repository.playerSnapshot.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerSnapshot(
            profile = PlayerProfileEntity(),
            level = 1,
            xpIntoLevel = 0,
            xpForNextLevel = 200,
            unlockedCharacters = setOf("volt_7"),
            unlockedSkins = setOf("skin_pulse"),
            canClaimDailyReward = true,
            nextDailyRewardDay = 1
        )
    )

    val missions = repository.missionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val achievements = repository.achievementsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val weeklyRuns = repository.weeklyLeaderboard().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allTimeRuns = repository.allTimeLeaderboard.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _screen = MutableStateFlow(AppScreen.HOME)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _runSessionId = MutableStateFlow(1)
    val runSessionId: StateFlow<Int> = _runSessionId.asStateFlow()

    private val _lastSummary = MutableStateFlow<RunSummary?>(null)
    val lastSummary: StateFlow<RunSummary?> = _lastSummary.asStateFlow()

    private val _bannerToast = MutableStateFlow<String?>(null)
    val bannerToast: StateFlow<String?> = _bannerToast.asStateFlow()

    val dailyEvent: DailyEvent
        get() = GameCatalog.eventForEpochDay(repository.currentEpochDay())

    val gameAudioCallbacks = object : GameAudioCallbacks {
        override fun onCoin(combo: Int) {
            soundEngine.playCoin(combo)
            haptics.lightTap()
        }

        override fun onJump() {
            soundEngine.playJump()
            haptics.lightTap()
        }

        override fun onSlide() {
            soundEngine.playSlide()
        }

        override fun onLaneSwitch() {
            soundEngine.playLaneSwitch()
        }

        override fun onNearMiss() {
            soundEngine.playNearMiss()
            haptics.actionPulse()
        }

        override fun onCrash() {
            soundEngine.playCrash()
            haptics.heavyCrash()
        }

        override fun onBoost() {
            soundEngine.playReward()
            haptics.actionPulse()
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            playerSnapshot.collect { snap ->
                soundEngine.soundEnabled = snap.profile.soundEnabled
                soundEngine.musicEnabled = snap.profile.musicEnabled
                haptics.enabled = snap.profile.hapticsEnabled
            }
        }
        soundEngine.startIfReady()
    }

    fun onLifecycleResume() {
        soundEngine.appForegrounded = true
    }

    fun onLifecyclePause() {
        soundEngine.appForegrounded = false
        if (_screen.value == AppScreen.PLAYING) {
            _isPaused.value = true
        }
    }

    fun navigate(target: AppScreen) {
        soundEngine.playClick()
        soundEngine.musicDucked = target != AppScreen.PLAYING
        _screen.value = target
    }

    fun startNewRun() {
        soundEngine.playClick()
        soundEngine.musicDucked = false
        _isPaused.value = false
        _runSessionId.value += 1
        _screen.value = AppScreen.PLAYING
    }

    fun setPaused(paused: Boolean) {
        soundEngine.playClick()
        _isPaused.value = paused
        soundEngine.musicDucked = paused
    }

    fun onRunCompleted(result: RunResultData) {
        viewModelScope.launch {
            delay(520) // Brief dramatic beat to see crash sparks before Game Over screen
            val summary = repository.recordCompletedRun(
                score = result.score,
                distanceMeters = result.distanceMeters,
                coinsCollected = result.coinsCollected,
                maxCombo = result.maxCombo,
                nearMisses = result.nearMisses,
                jumps = result.jumps,
                slides = result.slides
            )
            _lastSummary.value = summary
            soundEngine.musicDucked = true
            _screen.value = AppScreen.GAME_OVER
            if (summary.isNewRecord || summary.newlyUnlockedAchievements.isNotEmpty()) {
                soundEngine.playReward()
            }
        }
    }

    fun selectOrBuyCharacter(character: RunnerCharacter) {
        viewModelScope.launch {
            val wasUnlocked = playerSnapshot.value.unlockedCharacters.contains(character.id)
            val success = repository.purchaseOrSelectCharacter(character.id)
            if (success) {
                if (wasUnlocked) {
                    soundEngine.playClick()
                    showToast("${character.name} equipped!")
                } else {
                    soundEngine.playReward()
                    haptics.actionPulse()
                    showToast("Unlocked & equipped ${character.name}!")
                }
            } else {
                showToast("Need ${character.price} coins to unlock ${character.name}")
            }
        }
    }

    fun selectOrBuySkin(skin: TrailSkin) {
        viewModelScope.launch {
            val wasUnlocked = playerSnapshot.value.unlockedSkins.contains(skin.id)
            val success = repository.purchaseOrSelectSkin(skin.id)
            if (success) {
                if (wasUnlocked) {
                    soundEngine.playClick()
                    showToast("${skin.name} trail equipped!")
                } else {
                    soundEngine.playReward()
                    showToast("Unlocked ${skin.name} trail!")
                }
            } else {
                showToast("Reach Level ${skin.unlockLevel} & ${skin.price} coins to unlock")
            }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            if (repository.claimMission(missionId)) {
                soundEngine.playReward()
                haptics.actionPulse()
                showToast("Mission reward claimed!")
            }
        }
    }

    fun claimAchievement(achievementId: String) {
        viewModelScope.launch {
            if (repository.claimAchievement(achievementId)) {
                soundEngine.playReward()
                haptics.actionPulse()
                showToast("Achievement reward claimed!")
            }
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val result = repository.claimDailyReward()
            if (result != null) {
                soundEngine.playReward()
                haptics.actionPulse()
                showToast("Day ${result.day} claimed: +${result.coins} Coins & +${result.xp} XP!")
            }
        }
    }

    fun toggleSound(enabled: Boolean? = null) {
        val next = enabled ?: !playerSnapshot.value.profile.soundEnabled
        viewModelScope.launch {
            repository.updateSettings(soundEnabled = next)
            if (next) soundEngine.playClick()
        }
    }

    fun toggleMusic(enabled: Boolean? = null) {
        val next = enabled ?: !playerSnapshot.value.profile.musicEnabled
        viewModelScope.launch {
            repository.updateSettings(musicEnabled = next)
            soundEngine.playClick()
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(hapticsEnabled = enabled)
            if (enabled) haptics.lightTap()
        }
    }

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            repository.updateSettings(playerName = name)
            soundEngine.playClick()
            showToast("Callsign updated!")
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            soundEngine.playClick()
            showToast("Local progress reset")
        }
    }

    private fun showToast(msg: String) {
        viewModelScope.launch {
            _bannerToast.value = msg
            delay(2400)
            if (_bannerToast.value == msg) {
                _bannerToast.value = null
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
