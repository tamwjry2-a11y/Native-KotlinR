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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyEvent
import com.example.data.GameCatalog
import com.example.data.local.RunRecordEntity
import com.example.ui.components.GlowingArcadeButton
import com.example.ui.components.NeonScreenHeader
import com.example.ui.components.formatNumber
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LeaderboardScreen(
    coins: Int,
    weeklyRuns: List<RunRecordEntity>,
    allTimeRuns: List<RunRecordEntity>,
    dailyEvent: DailyEvent,
    onPlayNow: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val activeList = if (selectedTab == 0) weeklyRuns else allTimeRuns

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        NeonScreenHeader(
            title = "HALL OF FAME",
            coins = coins,
            onBack = onBack
        )

        // Honest Local Leaderboard + Daily Challenge banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = NeonSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, dailyEvent.accentColor.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "LOCAL DEVICE LEADERBOARD",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Today's Challenge: ${dailyEvent.title} — ${dailyEvent.subtitle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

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
                text = { Text("THIS WEEK", fontFamily = OrbitronFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("leaderboard_tab_weekly")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("ALL TIME", fontFamily = OrbitronFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("leaderboard_tab_alltime")
            )
        }

        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = CoinGold.copy(alpha = 0.7f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "NO RUNS RECORDED YET",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hit the neon grid to set your first local high score!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    GlowingArcadeButton(
                        text = "START RUN",
                        icon = Icons.Default.PlayArrow,
                        onClick = onPlayNow,
                        testTag = "leaderboard_play_button",
                        modifier = Modifier.width(220.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(activeList, key = { _, item -> item.id }) { idx, record ->
                    LeaderboardRow(rank = idx + 1, record = record)
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, record: RunRecordEntity) {
    val character = GameCatalog.characterById(record.characterId)
    val rankColor = when (rank) {
        1 -> CoinGold
        2 -> Color(0xFFD8E4FF)
        3 -> CyberOrange
        else -> TextMuted
    }
    val dateStr = remember(record.timestampMillis) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(record.timestampMillis))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NeonSurface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (rank == 1) 1.6.dp else 1.dp,
            color = if (rank == 1) CoinGold else NeonCardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = rankColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${record.playerName} • ${character.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = character.primaryColor
                )
                Text(
                    text = "${record.distanceMeters}m • ${record.coinsCollected} coins • x${record.maxCombo} • $dateStr",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Text(
                text = formatNumber(record.score),
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = if (rank == 1) CoinGold else ElectricCyan
            )
        }
    }
}
