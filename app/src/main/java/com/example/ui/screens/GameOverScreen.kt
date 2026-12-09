package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RunSummary
import com.example.ui.components.GlowingArcadeButton
import com.example.ui.components.formatNumber
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.SolarRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameOverScreen(
    summary: RunSummary,
    bestScore: Int,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onShareScore: () -> Unit
) {
    BackHandler { onHome() }

    var startCount by remember { mutableStateOf(false) }
    LaunchedEffect(summary) {
        startCount = true
    }

    val animatedScore by animateIntAsState(
        targetValue = if (startCount) summary.score else 0,
        animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
        label = "score_count"
    )
    val animatedCoins by animateIntAsState(
        targetValue = if (startCount) summary.coinsCollected else 0,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "coin_count"
    )

    val recordPulse by rememberInfiniteTransition(label = "record").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "rec_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1F0924), NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "RUN COMPLETE",
                style = MaterialTheme.typography.headlineLarge,
                color = SolarRed,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedVisibility(
                visible = summary.isNewRecord,
                enter = fadeIn() + scaleIn()
            ) {
                Surface(
                    modifier = Modifier
                        .scale(recordPulse)
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(50),
                    color = CoinGold.copy(alpha = 0.18f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CoinGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NEW PERSONAL RECORD!",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CoinGold
                        )
                    }
                }
            }

            // Hero Score Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = NeonSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.6.dp,
                    if (summary.isNewRecord) CoinGold else ElectricCyan.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FINAL SCORE",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatNumber(animatedScore),
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        color = if (summary.isNewRecord) CoinGold else ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "BEST SCORE: ${formatNumber(bestScore)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = HotPink
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Stats 2x2 grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniTile(
                            label = "COINS",
                            value = "+${formatNumber(animatedCoins)}",
                            accent = CoinGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniTile(
                            label = "DISTANCE",
                            value = "${summary.distanceMeters}m",
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniTile(
                            label = "MAX COMBO",
                            value = "x${summary.maxCombo}",
                            accent = HotPink,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniTile(
                            label = "NEAR MISSES",
                            value = "${summary.nearMisses}",
                            accent = AcidLime,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // XP & Progression Callouts
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NeonSurface.copy(alpha = 0.85f),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "XP EARNED",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "+${summary.xpEarned} XP",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = AcidLime
                        )
                    }
                    if (summary.leveledUpTo != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "LEVEL UP! REACHED LEVEL ${summary.leveledUpTo}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoinGold
                        )
                    }
                    if (summary.completedMissionsCount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${summary.completedMissionsCount} Daily Mission(s) ready to claim!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan
                        )
                    }
                    for (ach in summary.newlyUnlockedAchievements) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Achievement Unlocked: ${ach.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoinGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(18.dp))

            GlowingArcadeButton(
                text = "SHARE SCORE CARD",
                icon = Icons.Default.Share,
                onClick = onShareScore,
                testTag = "share_score_button",
                gradientColors = listOf(HotPink, NeonPurple),
                glowColor = HotPink,
                height = 52.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlowingArcadeButton(
                    text = "HOME",
                    icon = Icons.Default.Home,
                    onClick = onHome,
                    testTag = "gameover_home_button",
                    gradientColors = listOf(NeonCardBorder, Color(0xFF3E4E8C)),
                    glowColor = NeonPurple,
                    height = 56.dp,
                    modifier = Modifier.weight(1f)
                )
                GlowingArcadeButton(
                    text = "RETRY",
                    icon = Icons.Default.Refresh,
                    onClick = onRetry,
                    testTag = "retry_button",
                    gradientColors = listOf(ElectricCyan, ElectricBlue),
                    glowColor = ElectricCyan,
                    pulseScale = true,
                    height = 56.dp,
                    modifier = Modifier.weight(1.3f)
                )
            }
        }
    }
}

@Composable
private fun StatMiniTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NeonVoid.copy(alpha = 0.72f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent
            )
        }
    }
}
