package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyRewardDay
import com.example.data.GameCatalog
import com.example.data.local.PlayerSnapshot
import com.example.ui.components.GlowingArcadeButton
import com.example.ui.components.NeonScreenHeader
import com.example.ui.components.formatNumber
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DailyRewardsScreen(
    snapshot: PlayerSnapshot,
    onClaimDailyReward: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val canClaim = snapshot.canClaimDailyReward
    val activeDay = snapshot.nextDailyRewardDay

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        NeonScreenHeader(
            title = "DAILY REWARDS",
            coins = snapshot.profile.coins,
            onBack = onBack
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = NeonSurface,
            border = androidx.compose.foundation.BorderStroke(1.2.dp, CoinGold.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "7-DAY LOGIN STREAK",
                        style = MaterialTheme.typography.titleLarge,
                        color = CoinGold
                    )
                    Text(
                        text = if (canClaim) "Day $activeDay reward is ready to claim!" else "Today's reward claimed! Come back tomorrow.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(GameCatalog.dailyRewards, key = { it.day }) { reward ->
                val isClaimed = if (canClaim) reward.day < activeDay else reward.day <= activeDay
                val isReadyToday = canClaim && reward.day == activeDay
                RewardDayCard(
                    reward = reward,
                    isClaimed = isClaimed,
                    isReadyToday = isReadyToday
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (canClaim) {
                GlowingArcadeButton(
                    text = "CLAIM DAY $activeDay REWARD",
                    icon = Icons.Default.CardGiftcard,
                    onClick = onClaimDailyReward,
                    testTag = "claim_daily_reward_button",
                    gradientColors = listOf(CoinGold, CyberOrange),
                    glowColor = CoinGold,
                    pulseScale = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NeonSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AcidLime.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AcidLime)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TODAY'S BONUS CLAIMED",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AcidLime
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardDayCard(
    reward: DailyRewardDay,
    isClaimed: Boolean,
    isReadyToday: Boolean
) {
    val isJackpot = reward.day == 7
    val borderColor = when {
        isReadyToday -> CoinGold
        isClaimed -> AcidLime.copy(alpha = 0.5f)
        isJackpot -> HotPink
        else -> NeonCardBorder
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isReadyToday) CoinGold.copy(alpha = 0.14f) else NeonSurface,
        border = androidx.compose.foundation.BorderStroke(if (isReadyToday) 2.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DAY ${reward.day}",
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isJackpot) HotPink else ElectricCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Icon(
                imageVector = if (isClaimed) Icons.Default.CheckCircle else Icons.Default.MonetizationOn,
                contentDescription = null,
                tint = if (isClaimed) AcidLime else CoinGold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${formatNumber(reward.coins)} COINS",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "+${reward.xp} XP",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = reward.bonusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isJackpot) HotPink else TextSecondary,
                maxLines = 1
            )
        }
    }
}
