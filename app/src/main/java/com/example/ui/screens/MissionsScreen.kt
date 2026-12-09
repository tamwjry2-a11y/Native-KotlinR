package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Achievement
import com.example.data.DailyMission
import com.example.ui.components.NeonScreenHeader
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MissionsScreen(
    coins: Int,
    missions: List<DailyMission>,
    achievements: List<Achievement>,
    onClaimMission: (String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        NeonScreenHeader(
            title = "MISSIONS",
            coins = coins,
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = NeonSurface,
            contentColor = ElectricCyan,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("DAILY MISSIONS", fontFamily = OrbitronFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("missions_tab_daily")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("ACHIEVEMENTS", fontFamily = OrbitronFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("missions_tab_achievements")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(missions, key = { it.id }) { m ->
                    MissionCard(mission = m, onClaim = { onClaimMission(m.id) })
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(achievements, key = { it.id }) { a ->
                    AchievementCard(achievement = a, onClaim = { onClaimAchievement(a.id) })
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: DailyMission,
    onClaim: () -> Unit
) {
    val borderColor = when {
        mission.claimed -> NeonCardBorder
        mission.isCompleted -> AcidLime
        else -> ElectricCyan.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NeonSurface,
        border = androidx.compose.foundation.BorderStroke(1.3.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = if (mission.isCompleted) AcidLime else ElectricCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = mission.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(text = mission.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${mission.rewardCoins} COINS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGold
                    )
                    Text(
                        text = "+${mission.rewardXp} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = { mission.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (mission.isCompleted) AcidLime else ElectricCyan,
                        trackColor = NeonVoid
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${mission.current} / ${mission.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onClaim,
                    enabled = mission.isCompleted && !mission.claimed,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcidLime,
                        contentColor = NeonVoid,
                        disabledContainerColor = NeonCardBorder.copy(alpha = 0.5f),
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .testTag("claim_mission_${mission.id}")
                        .height(48.dp)
                ) {
                    Text(
                        text = when {
                            mission.claimed -> "CLAIMED"
                            mission.isCompleted -> "CLAIM"
                            else -> "ACTIVE"
                        },
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(
    achievement: Achievement,
    onClaim: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NeonSurface,
        border = androidx.compose.foundation.BorderStroke(
            1.3.dp,
            when {
                achievement.claimed -> NeonCardBorder
                achievement.unlocked -> HotPink
                else -> NeonCardBorder.copy(alpha = 0.7f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (achievement.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                contentDescription = null,
                tint = if (achievement.unlocked) CoinGold else TextMuted,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = achievement.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(text = achievement.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${achievement.rewardCoins} COINS  •  +${achievement.rewardXp} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoinGold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onClaim,
                enabled = achievement.unlocked && !achievement.claimed,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HotPink,
                    contentColor = NeonVoid,
                    disabledContainerColor = NeonCardBorder.copy(alpha = 0.5f),
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .testTag("claim_achievement_${achievement.id}")
                    .height(48.dp)
            ) {
                if (achievement.claimed) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("DONE", fontFamily = OrbitronFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (achievement.unlocked) "CLAIM" else "LOCKED",
                        fontFamily = OrbitronFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
