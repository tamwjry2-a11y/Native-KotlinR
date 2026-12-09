package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DailyEvent
import com.example.data.RunnerCharacter
import com.example.data.TrailSkin
import com.example.data.local.PlayerSnapshot
import com.example.ui.components.AnimatedNeonLogo
import com.example.ui.components.BestScorePill
import com.example.ui.components.CharacterAnimState
import com.example.ui.components.CoinBadge
import com.example.ui.components.GlowingArcadeButton
import com.example.ui.components.LevelBadge
import com.example.ui.components.drawRunnerCharacter
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun HomeScreen(
    snapshot: PlayerSnapshot,
    character: RunnerCharacter,
    trailSkin: TrailSkin,
    dailyEvent: DailyEvent,
    claimableMissionsCount: Int,
    onPlay: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSettings: () -> Unit,
    onCharacterTapped: () -> Unit
) {
    var animTime by remember { mutableFloatStateOf(0f) }
    var characterHop by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var last = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (last != 0L) {
                    animTime += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                last = now
            }
        }
    }

    LaunchedEffect(characterHop) {
        if (characterHop) {
            delay(420)
            characterHop = false
        }
    }

    val hopOffset by animateFloatAsState(
        targetValue = if (characterHop) 54f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "hop"
    )

    val gridScroll by rememberInfiniteTransition(label = "bg").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "grid"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonVoid)
    ) {
        // Futuristic city artwork backdrop
        Image(
            painter = painterResource(id = R.drawable.img_city_backdrop),
            contentDescription = "Neon city skyline",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.48f)
        )

        // Atmospheric cyber gradient + animated perspective floor
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NeonVoid.copy(alpha = 0.72f),
                        Color.Transparent,
                        NeonVoid.copy(alpha = 0.88f),
                        NeonVoid
                    )
                )
            )
            // Holo pedestal grid at character feet
            val pedY = size.height * 0.62f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(character.primaryColor.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.5f, pedY),
                    radius = size.width * 0.36f
                ),
                topLeft = Offset(size.width * 0.14f, pedY - 30f),
                size = Size(size.width * 0.72f, 60f)
            )
            // Floating cyber embers
            for (i in 0..10) {
                val px = ((i * 97 + 13) % 100) / 100f * size.width
                val py = ((1f - ((gridScroll + i * 0.11f) % 1f)) * size.height)
                drawCircle(
                    color = if (i % 2 == 0) ElectricCyan.copy(alpha = 0.45f) else HotPink.copy(alpha = 0.45f),
                    radius = 3f,
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Row: Profile + Level, Coins
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LevelBadge(
                    level = snapshot.level,
                    xpIntoLevel = snapshot.xpIntoLevel,
                    xpForNext = snapshot.xpForNextLevel,
                    playerName = snapshot.profile.playerName
                )
                CoinBadge(coins = snapshot.profile.coins)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Best Score & Daily Event Row
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BestScorePill(bestScore = snapshot.profile.bestScore)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = dailyEvent.accentColor.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, dailyEvent.accentColor.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = dailyEvent.accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = dailyEvent.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = dailyEvent.accentColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated NEON RUSH Logo
            AnimatedNeonLogo(modifier = Modifier.fillMaxWidth())

            // Center Animated Character Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable {
                        characterHop = true
                        onCharacterTapped()
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_character_stage")
                ) {
                    val groundY = size.height * 0.74f
                    // Glowing ring platform
                    drawOval(
                        color = character.primaryColor.copy(alpha = 0.65f),
                        topLeft = Offset(size.width * 0.5f - 95f, groundY - 16f),
                        size = Size(190f, 34f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f)
                    )
                    drawRunnerCharacter(
                        character = character,
                        centerX = size.width * 0.5f,
                        groundY = groundY,
                        scale = (size.height / 240f).coerceIn(1.25f, 1.95f),
                        animTime = animTime,
                        animState = if (characterHop) CharacterAnimState.JUMP else CharacterAnimState.IDLE,
                        jumpOffsetPx = hopOffset,
                        trailSkin = trailSkin
                    )
                }

                // Selected character label pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                    shape = RoundedCornerShape(50),
                    color = NeonSurface.copy(alpha = 0.88f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        character.primaryColor.copy(alpha = 0.65f)
                    )
                ) {
                    Text(
                        text = "${character.name}  •  ${character.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = character.primaryColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Prominent Glowing PLAY Button
            GlowingArcadeButton(
                text = "PLAY NOW",
                icon = Icons.Default.PlayArrow,
                onClick = onPlay,
                testTag = "play_button",
                gradientColors = listOf(ElectricCyan, Color(0xFF3BF7FF), ElectricBlue),
                glowColor = ElectricCyan,
                pulseScale = true,
                height = 64.dp,
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 5-Button Arcade Navigation Bar: Shop, Missions, Rewards, Leaderboard, Settings
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeNavTile(
                    label = "SHOP",
                    icon = Icons.Default.ShoppingBag,
                    accent = HotPink,
                    badgeCount = 0,
                    testTag = "nav_shop",
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f)
                )
                HomeNavTile(
                    label = "MISSIONS",
                    icon = Icons.Default.Flag,
                    accent = ElectricCyan,
                    badgeCount = claimableMissionsCount,
                    testTag = "nav_missions",
                    onClick = onOpenMissions,
                    modifier = Modifier.weight(1f)
                )
                HomeNavTile(
                    label = "REWARDS",
                    icon = Icons.Default.CardGiftcard,
                    accent = CoinGold,
                    badgeCount = if (snapshot.canClaimDailyReward) 1 else 0,
                    testTag = "nav_rewards",
                    onClick = onOpenDailyRewards,
                    modifier = Modifier.weight(1f)
                )
                HomeNavTile(
                    label = "RANKS",
                    icon = Icons.Default.EmojiEvents,
                    accent = NeonPurple,
                    badgeCount = 0,
                    testTag = "nav_leaderboard",
                    onClick = onOpenLeaderboard,
                    modifier = Modifier.weight(1f)
                )
                HomeNavTile(
                    label = "CONFIG",
                    icon = Icons.Default.Settings,
                    accent = CyberOrange,
                    badgeCount = 0,
                    testTag = "nav_settings",
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun HomeNavTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .testTag(testTag)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(16.dp),
            color = NeonSurface.copy(alpha = 0.90f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp,
                    color = TextPrimary,
                    maxLines = 1
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(HotPink)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "!" else "$badgeCount",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
