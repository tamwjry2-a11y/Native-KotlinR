package com.example.data.local

import com.example.data.Achievement
import com.example.data.DailyMission
import com.example.data.GameCatalog
import com.example.data.MissionType
import com.example.data.RunSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class PlayerSnapshot(
    val profile: PlayerProfileEntity,
    val level: Int,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
    val unlockedCharacters: Set<String>,
    val unlockedSkins: Set<String>,
    val canClaimDailyReward: Boolean,
    val nextDailyRewardDay: Int
)

class GameRepository(private val dao: NeonRushDao) {

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    suspend fun ensureInitialized() {
        val today = currentEpochDay()
        var profile = dao.getProfile()
        if (profile == null) {
            profile = PlayerProfileEntity(lastMissionResetEpochDay = today)
            dao.upsertProfile(profile)
        }
        if (profile.lastMissionResetEpochDay != today || dao.getMissions().isEmpty()) {
            val freshMissions = selectDailyMissionsForDay(today).map {
                MissionProgressEntity(missionId = it.id, current = 0, claimed = false)
            }
            dao.clearMissions()
            dao.upsertMissions(freshMissions)
            dao.upsertProfile(profile.copy(lastMissionResetEpochDay = today))
        }
        if (dao.getAchievements().isEmpty()) {
            val initAch = GameCatalog.achievementTemplates.map {
                AchievementStateEntity(it.id, unlocked = false, claimed = false)
            }
            dao.upsertAchievements(initAch)
        }
    }

    private fun selectDailyMissionsForDay(epochDay: Long): List<DailyMission> {
        val pool = GameCatalog.dailyMissionPool
        val offset = ((epochDay % pool.size) + pool.size).toInt() % pool.size
        return List(4) { i -> pool[(offset + i) % pool.size] }
    }

    val playerSnapshot: Flow<PlayerSnapshot> = dao.observeProfile().map { raw ->
        val p = raw ?: PlayerProfileEntity()
        val (lvl, rem) = GameCatalog.computeLevelAndRemainder(p.totalXp)
        val today = currentEpochDay()
        val canClaim = p.lastClaimedRewardEpochDay < today
        val nextDay = if (p.lastClaimedRewardEpochDay == today - 1L || p.lastClaimedRewardEpochDay == today) {
            if (canClaim) ((p.dailyStreakDay % 7) + 1) else p.dailyStreakDay.coerceIn(1, 7)
        } else {
            1
        }
        PlayerSnapshot(
            profile = p,
            level = lvl,
            xpIntoLevel = rem,
            xpForNextLevel = GameCatalog.xpForNextLevel(lvl),
            unlockedCharacters = p.unlockedCharactersCsv.split(",").filter { it.isNotBlank() }.toSet(),
            unlockedSkins = p.unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toSet(),
            canClaimDailyReward = canClaim,
            nextDailyRewardDay = nextDay
        )
    }

    val missionsFlow: Flow<List<DailyMission>> = combine(
        dao.observeProfile(),
        dao.observeMissions()
    ) { profile, progressList ->
        val epochDay = profile?.lastMissionResetEpochDay ?: currentEpochDay()
        val activeTemplates = selectDailyMissionsForDay(epochDay)
        val map = progressList.associateBy { it.missionId }
        activeTemplates.map { tmpl ->
            val st = map[tmpl.id]
            tmpl.copy(
                current = (st?.current ?: 0).coerceAtMost(tmpl.target),
                claimed = st?.claimed ?: false
            )
        }
    }

    val achievementsFlow: Flow<List<Achievement>> = dao.observeAchievements().map { states ->
        val map = states.associateBy { it.achievementId }
        GameCatalog.achievementTemplates.map { tmpl ->
            val st = map[tmpl.id]
            tmpl.copy(
                unlocked = st?.unlocked ?: false,
                claimed = st?.claimed ?: false
            )
        }
    }

    val allTimeLeaderboard: Flow<List<RunRecordEntity>> = dao.observeTopRunsAllTime()

    fun weeklyLeaderboard(): Flow<List<RunRecordEntity>> {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 86_400_000L
        return dao.observeTopRunsSince(sevenDaysAgo)
    }

    suspend fun recordCompletedRun(
        score: Int,
        distanceMeters: Int,
        coinsCollected: Int,
        maxCombo: Int,
        nearMisses: Int,
        jumps: Int,
        slides: Int
    ): RunSummary {
        ensureInitialized()
        val profile = dao.getProfile() ?: PlayerProfileEntity()
        val (oldLevel, _) = GameCatalog.computeLevelAndRemainder(profile.totalXp)
        val isNewRecord = score > profile.bestScore
        val xpEarned = (distanceMeters / 5) + (coinsCollected * 2) + (nearMisses * 15) + 25
        val newTotalXp = profile.totalXp + xpEarned
        val (newLevel, _) = GameCatalog.computeLevelAndRemainder(newTotalXp)
        val leveledUpTo = if (newLevel > oldLevel) newLevel else null

        val updatedProfile = profile.copy(
            coins = profile.coins + coinsCollected,
            totalXp = newTotalXp,
            bestScore = maxOf(profile.bestScore, score),
            bestDistance = maxOf(profile.bestDistance, distanceMeters),
            totalRuns = profile.totalRuns + 1,
            totalCoinsCollected = profile.totalCoinsCollected + coinsCollected,
            totalNearMisses = profile.totalNearMisses + nearMisses
        )
        dao.upsertProfile(updatedProfile)

        dao.insertRunRecord(
            RunRecordEntity(
                playerName = updatedProfile.playerName,
                characterId = updatedProfile.selectedCharacterId,
                score = score,
                distanceMeters = distanceMeters,
                coinsCollected = coinsCollected,
                maxCombo = maxCombo,
                nearMisses = nearMisses,
                timestampMillis = System.currentTimeMillis()
            )
        )

        // Update daily missions
        val activeTemplates = selectDailyMissionsForDay(updatedProfile.lastMissionResetEpochDay)
        val existingMissions = dao.getMissions().associateBy { it.missionId }
        val updatedMissions = activeTemplates.map { tmpl ->
            val prev = existingMissions[tmpl.id]
            val prevVal = prev?.current ?: 0
            val nextVal = when (tmpl.type) {
                MissionType.DISTANCE -> prevVal + distanceMeters
                MissionType.COINS -> prevVal + coinsCollected
                MissionType.JUMPS -> prevVal + jumps
                MissionType.SLIDES -> prevVal + slides
                MissionType.NEAR_MISSES -> prevVal + nearMisses
                MissionType.SCORE -> maxOf(prevVal, score)
            }.coerceAtMost(tmpl.target)
            MissionProgressEntity(tmpl.id, nextVal, prev?.claimed ?: false)
        }
        dao.upsertMissions(updatedMissions)
        val newlyCompletedMissions = updatedMissions.count { m ->
            val tmpl = activeTemplates.find { it.id == m.missionId }
            val prev = existingMissions[m.missionId]?.current ?: 0
            tmpl != null && prev < tmpl.target && m.current >= tmpl.target
        }

        // Evaluate achievements
        val unlockedChars = updatedProfile.unlockedCharactersCsv.split(",").filter { it.isNotBlank() }.size
        val achMap = dao.getAchievements().associateBy { it.achievementId }.toMutableMap()
        val newlyUnlocked = mutableListOf<Achievement>()

        fun checkAch(id: String, condition: Boolean) {
            if (!condition) return
            val existing = achMap[id]
            if (existing == null || !existing.unlocked) {
                achMap[id] = AchievementStateEntity(id, unlocked = true, claimed = existing?.claimed ?: false)
                GameCatalog.achievementTemplates.find { it.id == id }?.let {
                    newlyUnlocked.add(it.copy(unlocked = true, claimed = false))
                }
            }
        }

        checkAch("ach_first_run", updatedProfile.totalRuns >= 1)
        checkAch("ach_dist_500", distanceMeters >= 500)
        checkAch("ach_dist_1200", distanceMeters >= 1200)
        checkAch("ach_combo_8", maxCombo >= 8)
        checkAch("ach_nearmiss_5", nearMisses >= 5)
        checkAch("ach_coins_1000", updatedProfile.totalCoinsCollected >= 1000)
        checkAch("ach_shop_2", unlockedChars >= 2)
        checkAch("ach_shop_5", unlockedChars >= 5)
        checkAch("ach_score_5000", score >= 5000)
        checkAch("ach_level_5", newLevel >= 5)

        if (newlyUnlocked.isNotEmpty()) {
            dao.upsertAchievements(achMap.values.toList())
        }

        return RunSummary(
            score = score,
            distanceMeters = distanceMeters,
            coinsCollected = coinsCollected,
            maxCombo = maxCombo,
            nearMisses = nearMisses,
            jumps = jumps,
            slides = slides,
            xpEarned = xpEarned,
            isNewRecord = isNewRecord,
            previousBest = profile.bestScore,
            characterId = updatedProfile.selectedCharacterId,
            newlyUnlockedAchievements = newlyUnlocked,
            completedMissionsCount = newlyCompletedMissions,
            leveledUpTo = leveledUpTo
        )
    }

    suspend fun purchaseOrSelectCharacter(characterId: String): Boolean {
        val profile = dao.getProfile() ?: return false
        val charDef = GameCatalog.characterById(characterId)
        val unlocked = profile.unlockedCharactersCsv.split(",").filter { it.isNotBlank() }.toMutableSet()

        if (unlocked.contains(characterId)) {
            dao.upsertProfile(profile.copy(selectedCharacterId = characterId))
            return true
        }
        if (profile.coins < charDef.price) return false

        unlocked.add(characterId)
        val updated = profile.copy(
            coins = profile.coins - charDef.price,
            selectedCharacterId = characterId,
            unlockedCharactersCsv = unlocked.joinToString(",")
        )
        dao.upsertProfile(updated)

        // Check shop achievements
        val achMap = dao.getAchievements().associateBy { it.achievementId }.toMutableMap()
        if (unlocked.size >= 2 && achMap["ach_shop_2"]?.unlocked != true) {
            achMap["ach_shop_2"] = AchievementStateEntity("ach_shop_2", unlocked = true, claimed = false)
        }
        if (unlocked.size >= 5 && achMap["ach_shop_5"]?.unlocked != true) {
            achMap["ach_shop_5"] = AchievementStateEntity("ach_shop_5", unlocked = true, claimed = false)
        }
        dao.upsertAchievements(achMap.values.toList())
        return true
    }

    suspend fun purchaseOrSelectSkin(skinId: String): Boolean {
        val profile = dao.getProfile() ?: return false
        val skin = GameCatalog.skinById(skinId)
        val (level, _) = GameCatalog.computeLevelAndRemainder(profile.totalXp)
        val unlocked = profile.unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()

        if (unlocked.contains(skinId)) {
            dao.upsertProfile(profile.copy(selectedSkinId = skinId))
            return true
        }
        if (level < skin.unlockLevel || profile.coins < skin.price) return false

        unlocked.add(skinId)
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - skin.price,
                selectedSkinId = skinId,
                unlockedSkinsCsv = unlocked.joinToString(",")
            )
        )
        return true
    }

    suspend fun claimMission(missionId: String): Boolean {
        val profile = dao.getProfile() ?: return false
        val active = selectDailyMissionsForDay(profile.lastMissionResetEpochDay)
        val tmpl = active.find { it.id == missionId } ?: return false
        val missions = dao.getMissions().associateBy { it.missionId }.toMutableMap()
        val state = missions[missionId] ?: return false
        if (state.claimed || state.current < tmpl.target) return false

        missions[missionId] = state.copy(claimed = true)
        dao.upsertMissions(missions.values.toList())
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + tmpl.rewardCoins,
                totalXp = profile.totalXp + tmpl.rewardXp
            )
        )
        return true
    }

    suspend fun claimAchievement(achievementId: String): Boolean {
        val profile = dao.getProfile() ?: return false
        val tmpl = GameCatalog.achievementTemplates.find { it.id == achievementId } ?: return false
        val map = dao.getAchievements().associateBy { it.achievementId }.toMutableMap()
        val state = map[achievementId] ?: return false
        if (!state.unlocked || state.claimed) return false

        map[achievementId] = state.copy(claimed = true)
        dao.upsertAchievements(map.values.toList())
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + tmpl.rewardCoins,
                totalXp = profile.totalXp + tmpl.rewardXp
            )
        )
        return true
    }

    suspend fun claimDailyReward(): DailyRewardClaimResult? {
        val profile = dao.getProfile() ?: return null
        val today = currentEpochDay()
        if (profile.lastClaimedRewardEpochDay >= today) return null

        val nextDay = if (profile.lastClaimedRewardEpochDay == today - 1L) {
            ((profile.dailyStreakDay % 7) + 1)
        } else {
            1
        }
        val reward = GameCatalog.dailyRewards[nextDay - 1]
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + reward.coins,
                totalXp = profile.totalXp + reward.xp,
                dailyStreakDay = nextDay,
                lastClaimedRewardEpochDay = today
            )
        )
        return DailyRewardClaimResult(day = nextDay, coins = reward.coins, xp = reward.xp)
    }

    suspend fun updateSettings(
        soundEnabled: Boolean? = null,
        musicEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        playerName: String? = null
    ) {
        val profile = dao.getProfile() ?: return
        dao.upsertProfile(
            profile.copy(
                soundEnabled = soundEnabled ?: profile.soundEnabled,
                musicEnabled = musicEnabled ?: profile.musicEnabled,
                hapticsEnabled = hapticsEnabled ?: profile.hapticsEnabled,
                playerName = playerName?.trim()?.take(14)?.uppercase()?.ifBlank { profile.playerName }
                    ?: profile.playerName
            )
        )
    }

    suspend fun resetAllProgress() {
        val today = currentEpochDay()
        dao.clearRunRecords()
        dao.clearMissions()
        dao.clearAchievements()
        dao.upsertProfile(PlayerProfileEntity(lastMissionResetEpochDay = today))
        ensureInitialized()
    }
}

data class DailyRewardClaimResult(
    val day: Int,
    val coins: Int,
    val xp: Int
)
