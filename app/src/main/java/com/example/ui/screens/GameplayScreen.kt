package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyEvent
import com.example.data.RunnerCharacter
import com.example.data.TrailSkin
import com.example.game.CoinEntity
import com.example.game.GameAudioCallbacks
import com.example.game.HudSnapshot
import com.example.game.NeonRunnerEngine
import com.example.game.ObstacleEntity
import com.example.game.ObstacleType
import com.example.game.RunResultData
import com.example.ui.components.CharacterAnimState
import com.example.ui.components.GlowingArcadeButton
import com.example.ui.components.drawRunnerCharacter
import com.example.ui.components.formatNumber
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.SolarRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameplayScreen(
    character: RunnerCharacter,
    trailSkin: TrailSkin,
    dailyEvent: DailyEvent,
    isPaused: Boolean,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    audioCallbacks: GameAudioCallbacks,
    onTogglePause: (Boolean) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onRestart: () -> Unit,
    onQuitHome: () -> Unit,
    onGameOver: (RunResultData) -> Unit
) {
    BackHandler {
        onTogglePause(!isPaused)
    }

    val engine = remember(character.id, trailSkin.id, dailyEvent.title) {
        NeonRunnerEngine(
            coinEventMultiplier = dailyEvent.coinMultiplier,
            scoreEventMultiplier = dailyEvent.scoreMultiplier,
            trailPrimary = trailSkin.primaryColor,
            trailSecondary = trailSkin.secondaryColor,
            callbacks = audioCallbacks
        )
    }

    var frameTick by remember { mutableIntStateOf(0) }
    var hud by remember { mutableStateOf(HudSnapshot()) }
    var canvasW by remember { mutableFloatStateOf(0f) }
    var canvasH by remember { mutableFloatStateOf(0f) }
    var showSwipeHint by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(3200)
        showSwipeHint = false
    }

    // 60 FPS frame loop
    LaunchedEffect(isPaused, engine) {
        if (isPaused) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    engine.step(dt, canvasW, canvasH, onGameOver)
                    hud = engine.hudSnapshot()
                    frameTick++
                }
                lastNanos = frameNanos
            }
        }
    }

    val swipeThresholdPx = with(LocalDensity.current) { 26.dp.toPx() }
    val popupPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 42f
        }
    }
    val signPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonVoid)
            .onSizeChanged {
                canvasW = it.width.toFloat()
                canvasH = it.height.toFloat()
            }
            .pointerInput(isPaused, engine) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var anchor = down.position
                    var triggeredThisStroke = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        if (!isPaused && !triggeredThisStroke) {
                            val dx = change.position.x - anchor.x
                            val dy = change.position.y - anchor.y
                            if (abs(dx) > swipeThresholdPx || abs(dy) > swipeThresholdPx) {
                                if (abs(dx) > abs(dy)) {
                                    if (dx > 0) engine.swipeRight() else engine.swipeLeft()
                                } else {
                                    if (dy < 0) engine.swipeUp() else engine.swipeDown()
                                }
                                triggeredThisStroke = true
                                anchor = change.position
                                change.consume()
                            }
                        }
                    }
                }
            }
    ) {
        // Main 2.5D Perspective Neon Runner Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick to bind draw pass to 60 FPS loop
            val tick = frameTick
            val shakeX = if (engine.screenShake > 0.1f) {
                sin(tick * 2.3f) * engine.screenShake
            } else 0f
            val shakeY = if (engine.screenShake > 0.1f) {
                cos(tick * 3.1f) * engine.screenShake * 0.7f
            } else 0f

            translate(left = shakeX, top = shakeY) {
                drawSkyAndCityBackdrop(engine, size.width, size.height, signPaint)
                drawPerspectiveHighway(engine, size.width, size.height)

                // Depth-sort coins & obstacles far-to-near so nearer objects draw in front
                val renderables = ArrayList<Pair<Float, Any>>(engine.obstacles.size + engine.coins.size)
                engine.obstacles.forEach { renderables.add(it.z to it) }
                engine.coins.forEach { renderables.add(it.z to it) }
                renderables.sortByDescending { it.first }

                for ((_, item) in renderables) {
                    when (item) {
                        is ObstacleEntity -> drawObstacle(item, engine.worldTime, size.width, size.height)
                        is CoinEntity -> drawCoin(item, engine.worldTime, size.width, size.height)
                    }
                }

                // Draw Runner Character
                val playerProj = NeonRunnerEngine.project(
                    laneX = engine.currentLaneX,
                    z = NeonRunnerEngine.PLAYER_Z,
                    heightOffset = 0f,
                    canvasWidth = size.width,
                    canvasHeight = size.height
                )
                val jumpPx = engine.jumpHeight * size.height * 0.18f
                val animState = when {
                    engine.isCrashed -> CharacterAnimState.CRASH
                    engine.isJumping -> CharacterAnimState.JUMP
                    engine.isSliding -> CharacterAnimState.SLIDE
                    else -> CharacterAnimState.RUN
                }
                drawRunnerCharacter(
                    character = character,
                    centerX = playerProj.x,
                    groundY = playerProj.y,
                    scale = playerProj.scale * 1.15f,
                    animTime = engine.worldTime,
                    animState = animState,
                    jumpOffsetPx = jumpPx,
                    trailSkin = trailSkin
                )

                // Particles
                for (p in engine.particles) {
                    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.radius * (0.4f + 0.6f * alpha),
                        center = Offset(p.x, p.y)
                    )
                }

                // Speed lines on high velocity
                if (engine.speed > 0.68f && !engine.isCrashed) {
                    val intensity = ((engine.speed - 0.68f) / 0.50f).coerceIn(0f, 1f)
                    drawSpeedLines(engine.worldTime, intensity, size.width, size.height)
                }

                // Floating score / near-miss popups
                for (pop in engine.popups) {
                    val alpha = (pop.life / pop.maxLife).coerceIn(0f, 1f)
                    popupPaint.color = pop.color.copy(alpha = alpha).toArgb()
                    popupPaint.setShadowLayer(10f, 0f, 0f, Color.Black.toArgb())
                    drawContext.canvas.nativeCanvas.drawText(pop.text, pop.x, pop.y, popupPaint)
                }

                // Crash flash overlay
                if (engine.crashFlashAlpha > 0.01f) {
                    drawRect(color = SolarRed.copy(alpha = engine.crashFlashAlpha * 0.45f))
                }
            }
        }

        // Clean Non-Blocking In-Game HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left: Score + Combo Multiplier
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NeonVoid.copy(alpha = 0.72f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = formatNumber(hud.score),
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${hud.distanceMeters}m",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ElectricCyan
                            )
                            if (hud.combo > 1) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "x${hud.combo} COMBO",
                                    fontFamily = OrbitronFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = HotPink
                                )
                            }
                        }
                        if (hud.combo > 1) {
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { hud.comboProgress },
                                modifier = Modifier
                                    .width(105.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = HotPink,
                                trackColor = NeonSurface
                            )
                        }
                    }
                }

                // Right: Coins + Pause Button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NeonVoid.copy(alpha = 0.72f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CoinGold.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = CoinGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${hud.coins}",
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CoinGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(
                        onClick = { onTogglePause(true) },
                        modifier = Modifier
                            .testTag("pause_button")
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NeonVoid.copy(alpha = 0.76f))
                            .border(1.2.dp, ElectricCyan.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = "Pause Game",
                            tint = ElectricCyan
                        )
                    }
                }
            }
        }

        // First-moments swipe guide overlay
        AnimatedVisibility(
            visible = showSwipeHint && !isPaused,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = NeonVoid.copy(alpha = 0.78f),
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "SWIPE  ←  →  ↑ JUMP  ↓ SLIDE",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp,
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                )
            }
        }

        // Pause Modal Overlay
        AnimatedVisibility(
            visible = isPaused && !engine.isCrashed,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NeonVoid.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NeonSurface,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "SYSTEM PAUSED",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${formatNumber(hud.score)} PTS  •  ${hud.distanceMeters}m",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        GlowingArcadeButton(
                            text = "RESUME",
                            icon = Icons.Default.PlayArrow,
                            onClick = { onTogglePause(false) },
                            testTag = "resume_button",
                            modifier = Modifier.fillMaxWidth(),
                            gradientColors = listOf(ElectricCyan, ElectricBlue),
                            glowColor = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GlowingArcadeButton(
                            text = "RESTART",
                            icon = Icons.Default.Refresh,
                            onClick = onRestart,
                            testTag = "pause_restart_button",
                            modifier = Modifier.fillMaxWidth(),
                            gradientColors = listOf(HotPink, NeonPurple),
                            glowColor = HotPink,
                            height = 50.dp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick audio toggles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = "SFX",
                                    tint = ElectricCyan
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(checked = soundEnabled, onCheckedChange = { onToggleSound() })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                                    contentDescription = "Music",
                                    tint = HotPink
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(checked = musicEnabled, onCheckedChange = { onToggleMusic() })
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        GlowingArcadeButton(
                            text = "MAIN MENU",
                            icon = Icons.Default.Home,
                            onClick = onQuitHome,
                            testTag = "pause_home_button",
                            modifier = Modifier.fillMaxWidth(),
                            gradientColors = listOf(NeonCardBorder, Color(0xFF3E4E8C)),
                            glowColor = NeonPurple,
                            height = 48.dp
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSkyAndCityBackdrop(
    engine: NeonRunnerEngine,
    w: Float,
    h: Float,
    signPaint: Paint
) {
    val horizonY = h * 0.29f
    // Deep cyber night gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(NeonVoid, NeonDeepIndigo, Color(0xFF1D1042)),
            startY = 0f,
            endY = horizonY
        ),
        size = Size(w, horizonY + 12f)
    )

    // Twinkling stars
    for (i in 0..24) {
        val sx = ((i * 197 + 43) % 100) / 100f * w
        val sy = ((i * 89 + 17) % 100) / 100f * (horizonY * 0.72f)
        val alpha = 0.35f + 0.55f * sin(engine.worldTime * 2.4f + i).let { (it + 1f) * 0.5f }
        drawCircle(Color.White.copy(alpha = alpha), radius = if (i % 3 == 0) 2.5f else 1.5f, center = Offset(sx, sy))
    }

    // Synthwave Horizon Sun / Portal
    val sunCenter = Offset(w * 0.5f, horizonY - h * 0.04f)
    val sunRadius = w * 0.22f
    drawCircle(
        brush = Brush.verticalGradient(
            listOf(CyberOrange, HotPink, NeonPurple.copy(alpha = 0.2f))
        ),
        radius = sunRadius,
        center = sunCenter
    )
    // Horizontal synth slices through sun
    for (slice in 1..4) {
        val sliceY = sunCenter.y + slice * (sunRadius * 0.19f)
        drawRect(
            color = NeonDeepIndigo,
            topLeft = Offset(sunCenter.x - sunRadius, sliceY),
            size = Size(sunRadius * 2f, 4f + slice * 1.4f)
        )
    }

    // Parallax city skyline along left & right edges
    val sortedBuildings = engine.buildings.sortedByDescending { it.z }
    for (b in sortedBuildings) {
        val zClamped = b.z.coerceIn(0.01f, 1.05f)
        val depth = (1f - zClamped).coerceAtLeast(0.02f)
        val p = depth * depth * 0.72f + depth * 0.28f
        val roadHalfW = w * (0.09f + 0.42f * p)
        val baseY = horizonY + (h * 0.98f - horizonY) * p

        val bWidth = w * b.widthNorm * (0.4f + 1.1f * p)
        val bHeight = h * b.heightNorm * (0.45f + 0.9f * p)
        val xLeft = if (b.side < 0) {
            w * 0.5f - roadHalfW - bWidth - 8f * p
        } else {
            w * 0.5f + roadHalfW + 8f * p
        }

        val topY = baseY - bHeight
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF141B3E), NeonVoid)),
            topLeft = Offset(xLeft, topY),
            size = Size(bWidth, bHeight)
        )
        // Neon roof edge & vertical strip
        drawRect(
            color = b.color.copy(alpha = 0.7f),
            topLeft = Offset(xLeft, topY),
            size = Size(bWidth, 4f)
        )
        val stripX = if (b.side < 0) xLeft + bWidth - 5f else xLeft + 2f
        drawRect(
            color = b.accentColor.copy(alpha = 0.65f),
            topLeft = Offset(stripX, topY + 6f),
            size = Size(3f, bHeight * 0.85f)
        )

        // Animated holographic billboard
        if (b.hasBillboard && bWidth > 32f && zClamped in 0.12f..0.85f) {
            val pulse = 0.7f + 0.3f * sin(engine.worldTime * 5f + b.z * 10f)
            val signW = bWidth * 0.82f
            val signH = signW * 0.45f
            val signX = xLeft + (bWidth - signW) * 0.5f
            val signY = topY + bHeight * 0.22f
            drawRoundRect(
                color = b.color.copy(alpha = 0.22f * pulse),
                topLeft = Offset(signX, signY),
                size = Size(signW, signH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = b.color.copy(alpha = 0.9f * pulse),
                topLeft = Offset(signX, signY),
                size = Size(signW, signH),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
            if (signW > 46f) {
                signPaint.color = b.accentColor.copy(alpha = 0.9f).toArgb()
                signPaint.textSize = (signH * 0.55f).coerceIn(12f, 28f)
                drawContext.canvas.nativeCanvas.drawText(
                    b.signLabel,
                    signX + signW * 0.5f,
                    signY + signH * 0.68f,
                    signPaint
                )
            }
        }
    }
}

private fun DrawScope.drawPerspectiveHighway(engine: NeonRunnerEngine, w: Float, h: Float) {
    val horizonY = h * 0.29f
    val bottomY = h * 0.98f

    // Ground outside road
    drawRect(
        color = Color(0xFF060816),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    val topLeftProj = NeonRunnerEngine.project(-0.56f, 1f, 0f, w, h)
    val topRightProj = NeonRunnerEngine.project(2.56f, 1f, 0f, w, h)
    val botLeftProj = NeonRunnerEngine.project(-0.56f, 0f, 0f, w, h)
    val botRightProj = NeonRunnerEngine.project(2.56f, 0f, 0f, w, h)

    // Road deck trapezoid
    val roadPath = Path().apply {
        moveTo(topLeftProj.x, horizonY)
        lineTo(topRightProj.x, horizonY)
        lineTo(botRightProj.x, bottomY + 30f)
        lineTo(botLeftProj.x, bottomY + 30f)
        close()
    }
    drawPath(
        path = roadPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF19143A), Color(0xFF0C1230), Color(0xFF080B1D)),
            startY = horizonY,
            endY = bottomY
        )
    )

    // Scrolling perspective cross-grid lines
    val gridCount = 14
    for (i in 0 until gridCount) {
        val rawZ = ((i.toFloat() / gridCount) - (engine.trackScroll / gridCount) + 1f) % 1f
        val left = NeonRunnerEngine.project(-0.54f, rawZ, 0f, w, h)
        val right = NeonRunnerEngine.project(2.54f, rawZ, 0f, w, h)
        val alpha = (1f - rawZ) * 0.42f
        drawLine(
            color = NeonPurple.copy(alpha = alpha),
            start = Offset(left.x, left.y),
            end = Offset(right.x, right.y),
            strokeWidth = (1f - rawZ) * 2.5f + 0.8f
        )
    }

    // Glowing neon road borders
    drawLine(
        color = HotPink,
        start = Offset(topLeftProj.x, horizonY),
        end = Offset(botLeftProj.x, bottomY + 20f),
        strokeWidth = 6f
    )
    drawLine(
        color = HotPink,
        start = Offset(topRightProj.x, horizonY),
        end = Offset(botRightProj.x, bottomY + 20f),
        strokeWidth = 6f
    )

    // 3-Lane glowing dividers (between lane 0|1 and lane 1|2)
    for (divLane in listOf(0.5f, 1.5f)) {
        val pTop = NeonRunnerEngine.project(divLane, 1f, 0f, w, h)
        val pBot = NeonRunnerEngine.project(divLane, 0f, 0f, w, h)
        drawLine(
            color = ElectricCyan.copy(alpha = 0.55f),
            start = Offset(pTop.x, horizonY),
            end = Offset(pBot.x, bottomY + 20f),
            strokeWidth = 3f
        )
    }

    // Horizon neon laser bar
    drawLine(
        brush = Brush.horizontalGradient(listOf(HotPink, ElectricCyan, HotPink)),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 4f
    )
}

private fun DrawScope.drawCoin(
    coin: CoinEntity,
    worldTime: Float,
    w: Float,
    h: Float
) {
    val proj = NeonRunnerEngine.project(coin.lane, coin.z, coin.heightOffset * 0.25f, w, h)
    val radius = 17f * proj.scale
    val spinWidth = (0.35f + 0.65f * abs(cos(worldTime * 5.5f + coin.id))).coerceIn(0.25f, 1f)

    // Outer glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(CoinGold.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(proj.x, proj.y - radius),
            radius = radius * 1.8f
        ),
        radius = radius * 1.8f,
        center = Offset(proj.x, proj.y - radius)
    )
    // Spinning 3D coin ellipse
    drawOval(
        brush = Brush.linearGradient(listOf(Color(0xFFFFF59D), CoinGold, CyberOrange)),
        topLeft = Offset(proj.x - radius * spinWidth, proj.y - radius * 2f),
        size = Size(radius * 2f * spinWidth, radius * 2f)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.8f),
        topLeft = Offset(proj.x - radius * spinWidth, proj.y - radius * 2f),
        size = Size(radius * 2f * spinWidth, radius * 2f),
        style = Stroke(width = 2.2f * proj.scale)
    )
}

private fun DrawScope.drawObstacle(
    obs: ObstacleEntity,
    worldTime: Float,
    w: Float,
    h: Float
) {
    val proj = NeonRunnerEngine.project(obs.lane, obs.z, 0f, w, h)
    val s = proj.scale
    val laneW = proj.roadHalfWidth * 0.54f

    when (obs.type) {
        ObstacleType.ROADBLOCK -> {
            val boxH = 38f * s
            val boxW = laneW * 1.65f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(CyberOrange, SolarRed)),
                topLeft = Offset(proj.x - boxW / 2f, proj.y - boxH),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(8f * s, 8f * s)
            )
            // Hazard chevrons
            drawRoundRect(
                color = Color(0xFFFFEE58),
                topLeft = Offset(proj.x - boxW / 2f + 4f * s, proj.y - boxH + 6f * s),
                size = Size(boxW - 8f * s, 9f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(proj.x - boxW / 2f, proj.y - boxH),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(8f * s, 8f * s),
                style = Stroke(width = 2.4f * s)
            )
        }

        ObstacleType.LASER_GATE -> {
            val gateH = 95f * s
            val gateW = laneW * 1.72f
            val pylonW = 10f * s
            // Twin pylons
            drawRect(
                color = Color(0xFF1F2A56),
                topLeft = Offset(proj.x - gateW / 2f, proj.y - gateH),
                size = Size(pylonW, gateH)
            )
            drawRect(
                color = Color(0xFF1F2A56),
                topLeft = Offset(proj.x + gateW / 2f - pylonW, proj.y - gateH),
                size = Size(pylonW, gateH)
            )
            // Elevated pulsing laser bars (player slides underneath!)
            val pulse = 0.75f + 0.25f * sin(worldTime * 14f)
            for (barOffset in listOf(0.56f, 0.78f, 0.94f)) {
                val barY = proj.y - gateH * barOffset
                drawLine(
                    color = HotPink.copy(alpha = 0.45f * pulse),
                    start = Offset(proj.x - gateW / 2f + pylonW, barY),
                    end = Offset(proj.x + gateW / 2f - pylonW, barY),
                    strokeWidth = 14f * s
                )
                drawLine(
                    color = Color.White,
                    start = Offset(proj.x - gateW / 2f + pylonW, barY),
                    end = Offset(proj.x + gateW / 2f - pylonW, barY),
                    strokeWidth = 4.5f * s
                )
            }
        }

        ObstacleType.HOVER_VEHICLE -> {
            val vehW = laneW * 1.65f
            val vehH = 104f * s
            val hoverBob = sin(worldTime * 7f + obs.id) * 4f * s
            val topY = proj.y - vehH + hoverBob

            // Under-glow hover thrusters
            drawOval(
                color = ElectricCyan.copy(alpha = 0.45f),
                topLeft = Offset(proj.x - vehW * 0.42f, proj.y - 10f * s),
                size = Size(vehW * 0.84f, 16f * s)
            )
            // Sleek cyber-tram chassis
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF28357A), Color(0xFF12183B))),
                topLeft = Offset(proj.x - vehW / 2f, topY),
                size = Size(vehW, vehH - 12f * s),
                cornerRadius = CornerRadius(14f * s, 14f * s)
            )
            drawRoundRect(
                color = NeonPurple,
                topLeft = Offset(proj.x - vehW / 2f, topY),
                size = Size(vehW, vehH - 12f * s),
                cornerRadius = CornerRadius(14f * s, 14f * s),
                style = Stroke(width = 3f * s)
            )
            // Glowing windshield
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(ElectricCyan, HotPink)),
                topLeft = Offset(proj.x - vehW * 0.36f, topY + 14f * s),
                size = Size(vehW * 0.72f, vehH * 0.28f),
                cornerRadius = CornerRadius(8f * s, 8f * s)
            )
            // Dual bright headlights
            drawCircle(Color(0xFFFFF59D), 8f * s, Offset(proj.x - vehW * 0.30f, topY + vehH * 0.66f))
            drawCircle(Color(0xFFFFF59D), 8f * s, Offset(proj.x + vehW * 0.30f, topY + vehH * 0.66f))
        }

        ObstacleType.MOVING_BARRIER -> {
            val droneW = laneW * 1.50f
            val droneH = 44f * s
            val bob = sin(worldTime * 8f) * 5f * s
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(HotPink, NeonPurple, HotPink)),
                topLeft = Offset(proj.x - droneW / 2f, proj.y - droneH - 6f * s + bob),
                size = Size(droneW, droneH),
                cornerRadius = CornerRadius(12f * s, 12f * s)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(proj.x - droneW / 2f, proj.y - droneH - 6f * s + bob),
                size = Size(droneW, droneH),
                cornerRadius = CornerRadius(12f * s, 12f * s),
                style = Stroke(width = 2.5f * s)
            )
            // Direction indicator arrows
            drawCircle(ElectricCyan, 6f * s, Offset(proj.x, proj.y - droneH * 0.5f - 6f * s + bob))
        }

        ObstacleType.ROTATING_BLADE -> {
            val radius = 34f * s
            val center = Offset(proj.x, proj.y - radius - 4f * s)
            rotate(degrees = worldTime * 360f, pivot = center) {
                for (i in 0..3) {
                    rotate(degrees = i * 45f, pivot = center) {
                        drawRoundRect(
                            color = SolarRed,
                            topLeft = Offset(center.x - radius, center.y - 6f * s),
                            size = Size(radius * 2f, 12f * s),
                            cornerRadius = CornerRadius(4f * s, 4f * s)
                        )
                    }
                }
            }
            drawCircle(Color(0xFF141838), radius * 0.42f, center)
            drawCircle(ElectricCyan, radius * 0.42f, center, style = Stroke(width = 3f * s))
        }

        ObstacleType.BOOST_PLATFORM -> {
            val rampW = laneW * 1.65f
            val rampH = 22f * s
            val rampPath = Path().apply {
                moveTo(proj.x - rampW / 2f, proj.y)
                lineTo(proj.x + rampW / 2f, proj.y)
                lineTo(proj.x + rampW * 0.36f, proj.y - rampH)
                lineTo(proj.x - rampW * 0.36f, proj.y - rampH)
                close()
            }
            drawPath(
                rampPath,
                brush = Brush.verticalGradient(listOf(AcidLime, ElectricCyan))
            )
            drawPath(rampPath, Color.White, style = Stroke(width = 2.5f * s))
        }
    }
}

private fun DrawScope.drawSpeedLines(
    worldTime: Float,
    intensity: Float,
    w: Float,
    h: Float
) {
    val horizon = Offset(w * 0.5f, h * 0.29f)
    for (i in 0..13) {
        val angle = (i / 14f) * 2f * PI.toFloat()
        val pulse = ((worldTime * 3.5f + i * 0.37f) % 1f)
        val innerR = w * (0.45f + pulse * 0.25f)
        val outerR = innerR + w * 0.22f
        val start = Offset(horizon.x + cos(angle) * innerR, horizon.y + sin(angle) * innerR * 1.35f)
        val end = Offset(horizon.x + cos(angle) * outerR, horizon.y + sin(angle) * outerR * 1.35f)
        drawLine(
            color = ElectricCyan.copy(alpha = 0.24f * intensity * (1f - pulse)),
            start = start,
            end = end,
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
}
