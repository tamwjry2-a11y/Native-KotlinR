package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarRed

enum class CharacterStyle {
    CYBER_VISOR,
    SKATER_HOODIE,
    EXO_MECH,
    PHANTOM_NINJA,
    FOX_PARKOUR,
    JETPACK_RACER,
    CRYO_ANDROID,
    NEON_OVERLORD
}

data class RunnerCharacter(
    val id: String,
    val name: String,
    val title: String,
    val description: String,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val style: CharacterStyle,
    val perkLabel: String
)

data class TrailSkin(
    val id: String,
    val name: String,
    val description: String,
    val unlockLevel: Int,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color
)

enum class MissionType {
    DISTANCE,
    COINS,
    JUMPS,
    SLIDES,
    NEAR_MISSES,
    SCORE
}

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val type: MissionType,
    val target: Int,
    val current: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val claimed: Boolean
) {
    val isCompleted: Boolean get() = current >= target
    val progress: Float get() = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val rewardXp: Int,
    val unlocked: Boolean,
    val claimed: Boolean
)

data class DailyRewardDay(
    val day: Int,
    val coins: Int,
    val xp: Int,
    val bonusLabel: String
)

data class DailyEvent(
    val title: String,
    val subtitle: String,
    val coinMultiplier: Float,
    val scoreMultiplier: Float,
    val accentColor: Color
)

data class RunSummary(
    val score: Int,
    val distanceMeters: Int,
    val coinsCollected: Int,
    val maxCombo: Int,
    val nearMisses: Int,
    val jumps: Int,
    val slides: Int,
    val xpEarned: Int,
    val isNewRecord: Boolean,
    val previousBest: Int,
    val characterId: String,
    val newlyUnlockedAchievements: List<Achievement>,
    val completedMissionsCount: Int,
    val leveledUpTo: Int?
)

object GameCatalog {
    val characters: List<RunnerCharacter> = listOf(
        RunnerCharacter(
            id = "volt_7",
            name = "VOLT-7",
            title = "Circuit Sprinter",
            description = "Prototype cyber-runner powered by arc-lightning boots.",
            price = 0,
            primaryColor = ElectricCyan,
            secondaryColor = ElectricBlue,
            accentColor = Color(0xFFE0FFFF),
            style = CharacterStyle.CYBER_VISOR,
            perkLabel = "Starter Runner"
        ),
        RunnerCharacter(
            id = "nova_x",
            name = "NOVA-X",
            title = "Neon Skater",
            description = "Street-smart hover hoodie rebel who owns the midnight grid.",
            price = 250,
            primaryColor = HotPink,
            secondaryColor = NeonPurple,
            accentColor = Color(0xFFFFB3D9),
            style = CharacterStyle.SKATER_HOODIE,
            perkLabel = "+Pulse Flip"
        ),
        RunnerCharacter(
            id = "apex_9",
            name = "APEX-9",
            title = "Titan Striker",
            description = "Armored exo-frame built to smash past heavy roadblocks.",
            price = 500,
            primaryColor = CyberOrange,
            secondaryColor = CoinGold,
            accentColor = Color(0xFFFFF0C2),
            style = CharacterStyle.EXO_MECH,
            perkLabel = "+Plasma Thruster"
        ),
        RunnerCharacter(
            id = "spectra",
            name = "SPECTRA",
            title = "Holo Shinobi",
            description = "Digital phantom slicing through laser gates with phase ribbons.",
            price = 800,
            primaryColor = NeonPurple,
            secondaryColor = HotPink,
            accentColor = Color(0xFFE8C5FF),
            style = CharacterStyle.PHANTOM_NINJA,
            perkLabel = "+Ghost Trail"
        ),
        RunnerCharacter(
            id = "kinetix",
            name = "KINETIX",
            title = "Cyber Kitsune",
            description = "Hyper-agile parkour runner with acoustic fox-ear sensors.",
            price = 1200,
            primaryColor = AcidLime,
            secondaryColor = ElectricCyan,
            accentColor = Color(0xFFD9FFCC),
            style = CharacterStyle.FOX_PARKOUR,
            perkLabel = "+Spring Boots"
        ),
        RunnerCharacter(
            id = "blazer",
            name = "BLAZE-R",
            title = "Comet Ace",
            description = "Twin-wing rocket racer leaving superheated neon contrails.",
            price = 1800,
            primaryColor = SolarRed,
            secondaryColor = CyberOrange,
            accentColor = Color(0xFFFFD6CC),
            style = CharacterStyle.JETPACK_RACER,
            perkLabel = "+Nitro Wings"
        ),
        RunnerCharacter(
            id = "cryo_0",
            name = "CRYO-0",
            title = "Aurora Core",
            description = "Sub-zero prism android radiating crystalline aurora shards.",
            price = 2500,
            primaryColor = Color(0xFF70F8FF),
            secondaryColor = Color(0xFF538DFF),
            accentColor = Color(0xFFFFFFFF),
            style = CharacterStyle.CRYO_ANDROID,
            perkLabel = "+Prism Aura"
        ),
        RunnerCharacter(
            id = "omega",
            name = "OMEGA",
            title = "Neon Overlord",
            description = "Mythic apex champion crowned in pure golden cyber-light.",
            price = 4000,
            primaryColor = CoinGold,
            secondaryColor = HotPink,
            accentColor = ElectricCyan,
            style = CharacterStyle.NEON_OVERLORD,
            perkLabel = "+Prismatic Crown"
        )
    )

    val trailSkins: List<TrailSkin> = listOf(
        TrailSkin(
            id = "skin_pulse",
            name = "Neon Pulse",
            description = "Clean twin-beam synth slipstream.",
            unlockLevel = 1,
            price = 0,
            primaryColor = ElectricCyan,
            secondaryColor = ElectricBlue
        ),
        TrailSkin(
            id = "skin_plasma",
            name = "Plasma Matrix",
            description = "Electric magenta & violet digital sparks.",
            unlockLevel = 2,
            price = 300,
            primaryColor = HotPink,
            secondaryColor = NeonPurple
        ),
        TrailSkin(
            id = "skin_solar",
            name = "Solar Flare",
            description = "Superheated amber & acid-lime afterburner.",
            unlockLevel = 4,
            price = 750,
            primaryColor = CyberOrange,
            secondaryColor = AcidLime
        ),
        TrailSkin(
            id = "skin_prismatic",
            name = "Hyper Prism",
            description = "Legendary multi-spectrum starlight overdrive.",
            unlockLevel = 6,
            price = 1500,
            primaryColor = CoinGold,
            secondaryColor = ElectricCyan
        )
    )

    val dailyRewards: List<DailyRewardDay> = listOf(
        DailyRewardDay(1, coins = 100, xp = 50, bonusLabel = "Starter Surge"),
        DailyRewardDay(2, coins = 200, xp = 75, bonusLabel = "Grid Boost"),
        DailyRewardDay(3, coins = 350, xp = 120, bonusLabel = "Turbo Charge"),
        DailyRewardDay(4, coins = 500, xp = 160, bonusLabel = "Cyber Vault"),
        DailyRewardDay(5, coins = 750, xp = 220, bonusLabel = "Neon Cache"),
        DailyRewardDay(6, coins = 1000, xp = 300, bonusLabel = "Hyper Drive"),
        DailyRewardDay(7, coins = 2000, xp = 500, bonusLabel = "OMEGA JACKPOT")
    )

    val achievementTemplates: List<Achievement> = listOf(
        Achievement("ach_first_run", "Grid Rookie", "Complete your first Neon Rush run.", 100, 60, false, false),
        Achievement("ach_dist_500", "Street Blazer", "Travel 500m in a single run.", 200, 120, false, false),
        Achievement("ach_dist_1200", "City Phantom", "Travel 1,200m in a single run.", 500, 250, false, false),
        Achievement("ach_combo_8", "Flow State", "Reach an x8 Combo Multiplier.", 250, 150, false, false),
        Achievement("ach_nearmiss_5", "Razor Edge", "Score 5 Near-Miss bonuses in one run.", 300, 160, false, false),
        Achievement("ach_coins_1000", "Vault Hunter", "Collect 1,000 lifetime coins.", 350, 180, false, false),
        Achievement("ach_shop_2", "Squad Up", "Unlock 2 runners in the Neon Shop.", 300, 150, false, false),
        Achievement("ach_shop_5", "Cyber Crew", "Unlock 5 runners in the Neon Shop.", 800, 350, false, false),
        Achievement("ach_score_5000", "Neon Legend", "Score 5,000+ points in a single run.", 600, 300, false, false),
        Achievement("ach_level_5", "Overclocked", "Reach Player Level 5.", 500, 250, false, false)
    )

    val dailyMissionPool: List<DailyMission> = listOf(
        DailyMission("m_dist_400", "Midnight Dash", "Run 400m total today", MissionType.DISTANCE, 400, 0, 120, 80, false),
        DailyMission("m_dist_1200", "Hyper Marathon", "Run 1,200m total today", MissionType.DISTANCE, 1200, 0, 280, 150, false),
        DailyMission("m_coins_60", "Coin Magnet", "Collect 60 coins today", MissionType.COINS, 60, 0, 150, 90, false),
        DailyMission("m_jumps_25", "Sky Hopper", "Perform 25 jumps today", MissionType.JUMPS, 25, 0, 130, 80, false),
        DailyMission("m_slides_20", "Laser Limbo", "Perform 20 slides today", MissionType.SLIDES, 20, 0, 130, 80, false),
        DailyMission("m_nearmiss_6", "Daredevil", "Pull off 6 Near Misses today", MissionType.NEAR_MISSES, 6, 0, 240, 140, false),
        DailyMission("m_score_2500", "High Voltage", "Reach 2,500 score in a run", MissionType.SCORE, 2500, 0, 300, 180, false)
    )

    private val dailyEvents: List<DailyEvent> = listOf(
        DailyEvent("DOUBLE COIN SURGE", "1.5x Coins on every run today!", 1.5f, 1.0f, CoinGold),
        DailyEvent("HYPER SCORE DRIVE", "1.35x Score boost active!", 1.0f, 1.35f, ElectricCyan),
        DailyEvent("NEON OVERCHARGE", "1.25x Coins & 1.25x Score!", 1.25f, 1.25f, HotPink),
        DailyEvent("TURBO WEEKEND", "1.5x Score multiplier active!", 1.0f, 1.5f, NeonPurple)
    )

    fun eventForEpochDay(epochDay: Long): DailyEvent {
        val index = ((epochDay % dailyEvents.size) + dailyEvents.size).toInt() % dailyEvents.size
        return dailyEvents[index]
    }

    fun characterById(id: String): RunnerCharacter =
        characters.find { it.id == id } ?: characters.first()

    fun skinById(id: String): TrailSkin =
        trailSkins.find { it.id == id } ?: trailSkins.first()

    fun xpForNextLevel(level: Int): Int = 200 + (level - 1) * 150

    fun computeLevelAndRemainder(totalXp: Int): Pair<Int, Int> {
        var lvl = 1
        var remaining = totalXp.coerceAtLeast(0)
        while (remaining >= xpForNextLevel(lvl)) {
            remaining -= xpForNextLevel(lvl)
            lvl++
        }
        return lvl to remaining
    }
}
