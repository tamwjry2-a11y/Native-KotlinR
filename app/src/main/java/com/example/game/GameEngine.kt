package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class ObstacleType {
    ROADBLOCK,        // Low barrier: Jump over or change lane
    LASER_GATE,       // High laser beam: Slide under or change lane
    HOVER_VEHICLE,    // Tall cyber truck/tram: Must change lane
    MOVING_BARRIER,   // Horizontally patrolling drone barrier
    ROTATING_BLADE,   // Spinning plasma saw wheel: Jump over or change lane
    BOOST_PLATFORM    // Safe glowing hover ramp: Ride to launch high & earn bonus!
}

data class ObstacleEntity(
    val id: Int,
    val type: ObstacleType,
    var lane: Float,            // 0f..2f
    val baseLane: Int,
    val moveRange: Float,       // For MOVING_BARRIER
    val moveSpeed: Float,
    var z: Float,               // 1.0 = horizon, 0.0 = bottom
    var phase: Float = 0f,
    var nearMissAwarded: Boolean = false,
    var boostTriggered: Boolean = false
)

data class CoinEntity(
    val id: Int,
    val lane: Float,
    var z: Float,
    val heightOffset: Float = 0f, // 0f = ground, 0.6f = jump arc height
    var collected: Boolean = false
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var color: Color,
    var life: Float,
    var maxLife: Float
)

data class FloatingPopup(
    val text: String,
    var x: Float,
    var y: Float,
    val color: Color,
    var life: Float = 0.85f,
    val maxLife: Float = 0.85f
)

data class BuildingDecor(
    val side: Int, // -1 left, +1 right
    var z: Float,
    val widthNorm: Float,
    val heightNorm: Float,
    val color: Color,
    val accentColor: Color,
    val hasBillboard: Boolean,
    val signLabel: String
)

data class HudSnapshot(
    val score: Int = 0,
    val distanceMeters: Int = 0,
    val coins: Int = 0,
    val combo: Int = 1,
    val comboProgress: Float = 0f,
    val nearMisses: Int = 0,
    val speedFactor: Float = 1.0f
)

data class RunResultData(
    val score: Int,
    val distanceMeters: Int,
    val coinsCollected: Int,
    val maxCombo: Int,
    val nearMisses: Int,
    val jumps: Int,
    val slides: Int
)

interface GameAudioCallbacks {
    fun onCoin(combo: Int)
    fun onJump()
    fun onSlide()
    fun onLaneSwitch()
    fun onNearMiss()
    fun onCrash()
    fun onBoost()
}

class NeonRunnerEngine(
    private val coinEventMultiplier: Float = 1f,
    private val scoreEventMultiplier: Float = 1f,
    private val trailPrimary: Color = ElectricCyan,
    private val trailSecondary: Color = HotPink,
    private val callbacks: GameAudioCallbacks
) {
    // Player state
    var targetLane: Int = 1
        private set
    var currentLaneX: Float = 1f
        private set
    var jumpHeight: Float = 0f // 0..1.35
        private set
    private var jumpVelocity: Float = 0f
    var isJumping: Boolean = false
        private set
    var slideTimer: Float = 0f
        private set
    val isSliding: Boolean get() = slideTimer > 0f && !isJumping
    var isCrashed: Boolean = false
        private set

    // Metrics
    var scoreFloat: Float = 0f
        private set
    var distanceFloat: Float = 0f
        private set
    var coinsCollected: Int = 0
        private set
    var combo: Int = 1
        private set
    var maxCombo: Int = 1
        private set
    var comboTimer: Float = 0f
        private set
    var nearMisses: Int = 0
        private set
    var jumpsCount: Int = 0
        private set
    var slidesCount: Int = 0
        private set

    // World & kinetics
    var worldTime: Float = 0f
        private set
    var trackScroll: Float = 0f
        private set
    var speed: Float = 0.50f // track z-units per second
        private set
    var screenShake: Float = 0f
        private set
    var crashFlashAlpha: Float = 0f
        private set

    val obstacles = mutableListOf<ObstacleEntity>()
    val coins = mutableListOf<CoinEntity>()
    val particles = mutableListOf<Particle>()
    val popups = mutableListOf<FloatingPopup>()
    val buildings = mutableListOf<BuildingDecor>()

    private var nextId = 1
    private var spawnCooldown = 0.7f
    private var trailEmitAccum = 0f
    private val rng = Random(System.currentTimeMillis())

    private val billboardSigns = listOf("NEON", "RUSH", "2099", "CYBER", "TURBO", "GRID", "HYPER")
    private val buildingColors = listOf(ElectricCyan, HotPink, NeonPurple, CyberOrange, AcidLime)

    init {
        // Seed initial skyline buildings along both sides
        for (i in 0 until 14) {
            val z = i / 14f
            buildings.add(createBuilding(-1, z))
            buildings.add(createBuilding(1, z))
        }
    }

    private fun createBuilding(side: Int, z: Float): BuildingDecor {
        val c1 = buildingColors[rng.nextInt(buildingColors.size)]
        val c2 = buildingColors[rng.nextInt(buildingColors.size)]
        return BuildingDecor(
            side = side,
            z = z,
            widthNorm = rng.nextFloat() * 0.08f + 0.09f,
            heightNorm = rng.nextFloat() * 0.24f + 0.16f,
            color = c1,
            accentColor = c2,
            hasBillboard = rng.nextFloat() < 0.45f,
            signLabel = billboardSigns[rng.nextInt(billboardSigns.size)]
        )
    }

    fun swipeLeft() {
        if (isCrashed) return
        if (targetLane > 0) {
            targetLane--
            callbacks.onLaneSwitch()
        }
    }

    fun swipeRight() {
        if (isCrashed) return
        if (targetLane < 2) {
            targetLane++
            callbacks.onLaneSwitch()
        }
    }

    fun swipeUp() {
        if (isCrashed) return
        if (!isJumping) {
            isJumping = true
            slideTimer = 0f
            jumpVelocity = 4.6f
            jumpsCount++
            callbacks.onJump()
        }
    }

    fun swipeDown() {
        if (isCrashed) return
        if (isJumping) {
            // Fast-slam down into slide!
            jumpVelocity = -7.5f
        }
        if (slideTimer <= 0.1f) {
            slidesCount++
            callbacks.onSlide()
        }
        slideTimer = 0.60f
    }

    fun step(dtRaw: Float, canvasWidth: Float, canvasHeight: Float, onGameOver: (RunResultData) -> Unit) {
        val dt = dtRaw.coerceIn(0.001f, 0.045f)
        worldTime += dt

        if (screenShake > 0f) {
            screenShake = (screenShake - dt * 28f).coerceAtLeast(0f)
        }
        if (crashFlashAlpha > 0f) {
            crashFlashAlpha = (crashFlashAlpha - dt * 2.5f).coerceAtLeast(0f)
        }

        updateParticlesAndPopups(dt)

        if (isCrashed) return

        // Difficulty progression: speed scales from 0.50 -> 1.18 with distance
        val targetSpeed = (0.50f + (distanceFloat / 1800f) * 0.68f).coerceIn(0.50f, 1.18f)
        speed += (targetSpeed - speed) * (dt * 2f)

        val deltaZ = speed * dt
        trackScroll = (trackScroll + deltaZ * 7.5f) % 1f

        val metersDelta = deltaZ * 42f
        distanceFloat += metersDelta
        scoreFloat += metersDelta * (1f + (combo - 1) * 0.15f) * scoreEventMultiplier

        // Combo decay
        if (combo > 1) {
            comboTimer -= dt
            if (comboTimer <= 0f) {
                combo = 1
                comboTimer = 0f
            }
        }

        // Smooth lane interpolation
        val laneDiff = targetLane.toFloat() - currentLaneX
        currentLaneX += laneDiff * (dt * 15f).coerceAtMost(1f)

        // Jump physics
        if (isJumping) {
            jumpHeight += jumpVelocity * dt
            jumpVelocity -= 13.8f * dt
            if (jumpHeight <= 0f) {
                jumpHeight = 0f
                jumpVelocity = 0f
                isJumping = false
            }
        }

        // Slide timer
        if (slideTimer > 0f) {
            slideTimer = (slideTimer - dt).coerceAtLeast(0f)
        }

        // Emit runner neon trail
        trailEmitAccum += dt
        if (trailEmitAccum >= 0.028f && canvasWidth > 0f) {
            trailEmitAccum = 0f
            val playerScreen = project(currentLaneX, PLAYER_Z, jumpHeight * 0.25f, canvasWidth, canvasHeight)
            particles.add(
                Particle(
                    x = playerScreen.x + (rng.nextFloat() - 0.5f) * 14f,
                    y = playerScreen.y - 8f,
                    vx = (rng.nextFloat() - 0.5f) * 35f,
                    vy = 70f + rng.nextFloat() * 50f,
                    radius = if (isSliding) 5.5f else 4.2f,
                    color = if (rng.nextBoolean()) trailPrimary else trailSecondary,
                    life = 0.34f,
                    maxLife = 0.34f
                )
            )
            if (isSliding) {
                particles.add(
                    Particle(
                        x = playerScreen.x + (rng.nextFloat() - 0.5f) * 26f,
                        y = playerScreen.y,
                        vx = (rng.nextFloat() - 0.5f) * 140f,
                        vy = -30f - rng.nextFloat() * 60f,
                        radius = 3.5f,
                        color = CyberOrange,
                        life = 0.25f,
                        maxLife = 0.25f
                    )
                )
            }
        }

        // Scroll parallax buildings
        for (b in buildings) {
            b.z -= deltaZ * 0.85f
            if (b.z < -0.08f) {
                b.z += 1.08f
            }
        }

        // Spawn obstacles & coins
        spawnCooldown -= dt
        if (spawnCooldown <= 0f) {
            spawnWave()
            val difficultyFactor = ((speed - 0.50f) / 0.68f).coerceIn(0f, 1f)
            spawnCooldown = (0.98f - difficultyFactor * 0.44f).coerceIn(0.48f, 1.05f)
        }

        // Advance coins & check pickups
        val coinIter = coins.iterator()
        while (coinIter.hasNext()) {
            val c = coinIter.next()
            c.z -= deltaZ
            if (!c.collected && kotlin.math.abs(c.z - PLAYER_Z) < 0.055f) {
                val laneDist = kotlin.math.abs(c.lane - currentLaneX)
                val heightDist = kotlin.math.abs(c.heightOffset - jumpHeight)
                if (laneDist < 0.48f && heightDist < 0.55f) {
                    c.collected = true
                    val earned = (1 * coinEventMultiplier).toInt().coerceAtLeast(1)
                    coinsCollected += earned
                    scoreFloat += (15 * combo * scoreEventMultiplier)
                    bumpCombo()
                    callbacks.onCoin(combo)
                    if (canvasWidth > 0f) {
                        val pos = project(c.lane, c.z, c.heightOffset * 0.25f, canvasWidth, canvasHeight)
                        spawnBurst(pos.x, pos.y, CoinGold, 8)
                        popups.add(FloatingPopup("+${15 * combo}", pos.x, pos.y - 20f, CoinGold))
                    }
                }
            }
            if (c.z < -0.05f || c.collected) {
                coinIter.remove()
            }
        }

        // Advance obstacles & check collisions / near-misses
        val obsIter = obstacles.iterator()
        while (obsIter.hasNext()) {
            val o = obsIter.next()
            val objSpeedMult = if (o.type == ObstacleType.HOVER_VEHICLE) 1.18f else 1.0f
            o.z -= deltaZ * objSpeedMult
            o.phase += dt

            if (o.type == ObstacleType.MOVING_BARRIER) {
                o.lane = (o.baseLane + sin(o.phase * o.moveSpeed) * o.moveRange).coerceIn(0f, 2f)
            }

            val zDist = kotlin.math.abs(o.z - PLAYER_Z)
            val laneDist = kotlin.math.abs(o.lane - currentLaneX)

            if (zDist < 0.044f && laneDist < 0.43f) {
                if (o.type == ObstacleType.BOOST_PLATFORM) {
                    if (!o.boostTriggered) {
                        o.boostTriggered = true
                        isJumping = true
                        slideTimer = 0f
                        jumpVelocity = 5.4f
                        jumpsCount++
                        scoreFloat += 40f * combo * scoreEventMultiplier
                        bumpCombo()
                        callbacks.onBoost()
                        if (canvasWidth > 0f) {
                            val pos = project(o.lane, o.z, 0.1f, canvasWidth, canvasHeight)
                            spawnBurst(pos.x, pos.y, AcidLime, 12)
                            popups.add(FloatingPopup("BOOST! +${40 * combo}", pos.x, pos.y - 30f, AcidLime))
                        }
                    }
                } else {
                    val avoided = when (o.type) {
                        ObstacleType.ROADBLOCK -> jumpHeight > 0.36f
                        ObstacleType.ROTATING_BLADE -> jumpHeight > 0.38f
                        ObstacleType.MOVING_BARRIER -> jumpHeight > 0.36f
                        ObstacleType.LASER_GATE -> isSliding || jumpHeight > 0.78f
                        ObstacleType.HOVER_VEHICLE -> false // Too tall to jump or slide!
                        ObstacleType.BOOST_PLATFORM -> true
                    }
                    if (!avoided) {
                        triggerCrash(canvasWidth, canvasHeight, onGameOver)
                        return
                    }
                }
            }

            // Near-miss check just as obstacle passes player
            if (!o.nearMissAwarded && o.type != ObstacleType.BOOST_PLATFORM && o.z < PLAYER_Z - 0.045f && o.z > PLAYER_Z - 0.10f) {
                val tightAdjacent = laneDist in 0.43f..1.05f
                val tightJumpOrSlide = laneDist < 0.43f && (jumpHeight > 0.30f || isSliding)
                if (tightAdjacent || tightJumpOrSlide) {
                    o.nearMissAwarded = true
                    nearMisses++
                    val bonus = 50 * combo
                    scoreFloat += bonus * scoreEventMultiplier
                    bumpCombo()
                    screenShake = 8f
                    callbacks.onNearMiss()
                    if (canvasWidth > 0f) {
                        val pos = project(currentLaneX, PLAYER_Z, 0.18f, canvasWidth, canvasHeight)
                        spawnBurst(pos.x, pos.y, ElectricCyan, 10)
                        popups.add(FloatingPopup("NEAR MISS +$bonus", pos.x, pos.y - 52f, ElectricCyan))
                    }
                }
            }

            if (o.z < -0.10f) {
                obsIter.remove()
            }
        }
    }

    private fun bumpCombo() {
        combo = (combo + 1).coerceAtMost(10)
        if (combo > maxCombo) maxCombo = combo
        comboTimer = 3.4f
    }

    private fun triggerCrash(
        canvasWidth: Float,
        canvasHeight: Float,
        onGameOver: (RunResultData) -> Unit
    ) {
        isCrashed = true
        screenShake = 26f
        crashFlashAlpha = 0.75f
        callbacks.onCrash()
        if (canvasWidth > 0f) {
            val pos = project(currentLaneX, PLAYER_Z, jumpHeight * 0.25f, canvasWidth, canvasHeight)
            spawnBurst(pos.x, pos.y - 24f, SolarRed, 28)
            spawnBurst(pos.x, pos.y - 24f, CyberOrange, 16)
        }
        onGameOver(
            RunResultData(
                score = scoreFloat.toInt(),
                distanceMeters = distanceFloat.toInt(),
                coinsCollected = coinsCollected,
                maxCombo = maxCombo,
                nearMisses = nearMisses,
                jumps = jumpsCount,
                slides = slidesCount
            )
        )
    }

    private fun spawnWave() {
        val diff = ((speed - 0.50f) / 0.68f).coerceIn(0f, 1f)
        val pattern = rng.nextInt(100)

        when {
            // Boost ramp + coin arc!
            pattern < 12 -> {
                val lane = rng.nextInt(3)
                obstacles.add(ObstacleEntity(nextId++, ObstacleType.BOOST_PLATFORM, lane.toFloat(), lane, 0f, 0f, 1.02f))
                for (i in 1..4) {
                    coins.add(CoinEntity(nextId++, lane.toFloat(), 0.96f - i * 0.045f, heightOffset = 0.65f))
                }
                // Optional hazard on another lane
                val otherLane = (lane + 1 + rng.nextInt(2)) % 3
                obstacles.add(ObstacleEntity(nextId++, ObstacleType.HOVER_VEHICLE, otherLane.toFloat(), otherLane, 0f, 0f, 1.02f))
            }
            // Moving patrolling barrier (introduced early too for excitement!)
            pattern < 26 -> {
                val baseLane = if (rng.nextBoolean()) 0 else 1
                obstacles.add(
                    ObstacleEntity(
                        id = nextId++,
                        type = ObstacleType.MOVING_BARRIER,
                        lane = baseLane.toFloat(),
                        baseLane = baseLane,
                        moveRange = 0.9f,
                        moveSpeed = 2.6f + diff * 1.4f,
                        z = 1.02f
                    )
                )
                val coinLane = (baseLane + 2) % 3
                spawnCoinLine(coinLane, 1.0f, 3, 0f)
            }
            // Dual-lane combo: one Tall Vehicle + one Jumpable/Slideable obstacle, leaving 1+ safe paths!
            pattern < 56 -> {
                val lanes = listOf(0, 1, 2).shuffled(rng)
                val safeLane = lanes[0]
                val tallLane = lanes[1]
                val thirdLane = lanes[2]

                obstacles.add(ObstacleEntity(nextId++, ObstacleType.HOVER_VEHICLE, tallLane.toFloat(), tallLane, 0f, 0f, 1.02f))
                val thirdType = when (rng.nextInt(3)) {
                    0 -> ObstacleType.ROADBLOCK
                    1 -> ObstacleType.LASER_GATE
                    else -> ObstacleType.ROTATING_BLADE
                }
                obstacles.add(ObstacleEntity(nextId++, thirdType, thirdLane.toFloat(), thirdLane, 0f, 0f, 1.02f))

                if (rng.nextFloat() < 0.7f) {
                    spawnCoinLine(safeLane, 1.02f, 4, 0f)
                } else {
                    val coinH = if (thirdType == ObstacleType.LASER_GATE) 0f else 0.58f
                    spawnCoinLine(thirdLane, 1.02f, 3, coinH)
                }
            }
            // Triple-lane puzzle (all lanes have obstacles, at least 1 is jumpable or slideable!)
            diff > 0.25f && pattern < 78 -> {
                val lanes = listOf(0, 1, 2).shuffled(rng)
                obstacles.add(ObstacleEntity(nextId++, ObstacleType.HOVER_VEHICLE, lanes[0].toFloat(), lanes[0], 0f, 0f, 1.02f))
                obstacles.add(ObstacleEntity(nextId++, ObstacleType.LASER_GATE, lanes[1].toFloat(), lanes[1], 0f, 0f, 1.02f))
                val thirdType = if (rng.nextBoolean()) ObstacleType.ROADBLOCK else ObstacleType.ROTATING_BLADE
                obstacles.add(ObstacleEntity(nextId++, thirdType, lanes[2].toFloat(), lanes[2], 0f, 0f, 1.02f))
                // Reward coins for jumping over or sliding under!
                spawnCoinLine(lanes[1], 1.02f, 3, 0f)
            }
            // Single obstacle + juicy coin trail
            else -> {
                val lane = rng.nextInt(3)
                val type = when (rng.nextInt(4)) {
                    0 -> ObstacleType.ROADBLOCK
                    1 -> ObstacleType.LASER_GATE
                    2 -> ObstacleType.ROTATING_BLADE
                    else -> ObstacleType.HOVER_VEHICLE
                }
                obstacles.add(ObstacleEntity(nextId++, type, lane.toFloat(), lane, 0f, 0f, 1.02f))
                val coinLane = (lane + 1 + rng.nextInt(2)) % 3
                spawnCoinLine(coinLane, 1.02f, 4, 0f)
            }
        }
    }

    private fun spawnCoinLine(lane: Int, startZ: Float, count: Int, heightOffset: Float) {
        for (i in 0 until count) {
            coins.add(
                CoinEntity(
                    id = nextId++,
                    lane = lane.toFloat(),
                    z = startZ + i * 0.055f,
                    heightOffset = heightOffset
                )
            )
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val spd = 80f + rng.nextFloat() * 220f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    radius = 3f + rng.nextFloat() * 4.5f,
                    color = color,
                    life = 0.45f,
                    maxLife = 0.45f
                )
            )
        }
    }

    private fun updateParticlesAndPopups(dt: Float) {
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += 260f * dt
            p.life -= dt
            if (p.life <= 0f) pIter.remove()
        }

        val popIter = popups.iterator()
        while (popIter.hasNext()) {
            val pop = popIter.next()
            pop.y -= 55f * dt
            pop.life -= dt
            if (pop.life <= 0f) popIter.remove()
        }
    }

    fun hudSnapshot(): HudSnapshot = HudSnapshot(
        score = scoreFloat.toInt(),
        distanceMeters = distanceFloat.toInt(),
        coins = coinsCollected,
        combo = combo,
        comboProgress = if (combo > 1) (comboTimer / 3.4f).coerceIn(0f, 1f) else 0f,
        nearMisses = nearMisses,
        speedFactor = speed / 0.50f
    )

    data class ProjectedPoint(val x: Float, val y: Float, val scale: Float, val roadHalfWidth: Float)

    companion object {
        const val PLAYER_Z = 0.14f

        fun project(
            laneX: Float, // 0f..2f (1f is center)
            z: Float,     // 1f = horizon, 0f = bottom
            heightOffset: Float,
            canvasWidth: Float,
            canvasHeight: Float
        ): ProjectedPoint {
            val horizonY = canvasHeight * 0.29f
            val bottomY = canvasHeight * 0.98f
            val clampedZ = z.coerceIn(-0.15f, 1.15f)
            // Perspective depth curve: 0 at horizon, 1 at bottom
            val depth = (1f - clampedZ).coerceAtLeast(0.01f)
            val perspective = depth * depth * 0.72f + depth * 0.28f

            val screenY = horizonY + (bottomY - horizonY) * perspective
            val roadHalfWidth = canvasWidth * (0.09f + 0.42f * perspective)
            val laneNorm = (laneX - 1f) * 0.64f // -0.64, 0, +0.64 of road half-width
            val screenX = canvasWidth * 0.5f + laneNorm * roadHalfWidth
            val scale = 0.22f + 0.98f * perspective
            val yWithHeight = screenY - heightOffset * canvasHeight * 0.42f * scale

            return ProjectedPoint(screenX, yWithHeight, scale, roadHalfWidth)
        }
    }
}
