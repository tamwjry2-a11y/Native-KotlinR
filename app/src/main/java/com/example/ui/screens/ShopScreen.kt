package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.RunnerCharacter
import com.example.data.TrailSkin
import com.example.data.local.PlayerSnapshot
import com.example.ui.components.CharacterAnimState
import com.example.ui.components.NeonScreenHeader
import com.example.ui.components.drawRunnerCharacter
import com.example.ui.components.formatNumber
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CoinGold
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
import kotlinx.coroutines.isActive

@Composable
fun ShopScreen(
    snapshot: PlayerSnapshot,
    onSelectOrBuyCharacter: (RunnerCharacter) -> Unit,
    onSelectOrBuySkin: (TrailSkin) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var previewCharId by remember(snapshot.profile.selectedCharacterId) {
        mutableStateOf(snapshot.profile.selectedCharacterId)
    }
    val previewChar = GameCatalog.characterById(previewCharId)
    val equippedSkin = GameCatalog.skinById(snapshot.profile.selectedSkinId)

    var animTime by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (last != 0L) animTime += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        NeonScreenHeader(
            title = "NEON SHOP",
            coins = snapshot.profile.coins,
            onBack = onBack
        )

        // Live animated preview stage
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(165.dp),
            shape = RoundedCornerShape(22.dp),
            color = NeonSurface,
            border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                previewChar.primaryColor.copy(alpha = 0.7f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(
                    modifier = Modifier
                        .size(125.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NeonVoid.copy(alpha = 0.7f))
                ) {
                    drawRunnerCharacter(
                        character = previewChar,
                        centerX = size.width * 0.5f,
                        groundY = size.height * 0.85f,
                        scale = 1.15f,
                        animTime = animTime,
                        animState = CharacterAnimState.RUN,
                        trailSkin = equippedSkin
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = previewChar.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = previewChar.primaryColor
                    )
                    Text(
                        text = previewChar.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = previewChar.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = previewChar.primaryColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = previewChar.perkLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = previewChar.primaryColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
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
                text = { Text("RUNNERS (${GameCatalog.characters.size})", fontFamily = OrbitronFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("shop_tab_runners")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("TRAIL SKINS (${GameCatalog.trailSkins.size})", fontFamily = OrbitronFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("shop_tab_skins")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(GameCatalog.characters, key = { it.id }) { char ->
                    val unlocked = snapshot.unlockedCharacters.contains(char.id)
                    val equipped = snapshot.profile.selectedCharacterId == char.id
                    val affordable = snapshot.profile.coins >= char.price

                    CharacterShopCard(
                        character = char,
                        unlocked = unlocked,
                        equipped = equipped,
                        affordable = affordable,
                        animTime = animTime,
                        onPreview = { previewCharId = char.id },
                        onAction = {
                            previewCharId = char.id
                            onSelectOrBuyCharacter(char)
                        }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(GameCatalog.trailSkins, key = { it.id }) { skin ->
                    val unlocked = snapshot.unlockedSkins.contains(skin.id)
                    val equipped = snapshot.profile.selectedSkinId == skin.id
                    val levelMet = snapshot.level >= skin.unlockLevel
                    val affordable = snapshot.profile.coins >= skin.price

                    SkinShopCard(
                        skin = skin,
                        unlocked = unlocked,
                        equipped = equipped,
                        levelMet = levelMet,
                        affordable = affordable,
                        onAction = { onSelectOrBuySkin(skin) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterShopCard(
    character: RunnerCharacter,
    unlocked: Boolean,
    equipped: Boolean,
    affordable: Boolean,
    animTime: Float,
    onPreview: () -> Unit,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
        shape = RoundedCornerShape(18.dp),
        color = NeonSurface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (equipped) 2.dp else 1.dp,
            color = if (equipped) AcidLime else character.primaryColor.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonVoid)
            ) {
                drawRunnerCharacter(
                    character = character,
                    centerX = size.width * 0.5f,
                    groundY = size.height * 0.86f,
                    scale = 0.68f,
                    animTime = animTime,
                    animState = CharacterAnimState.IDLE
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = character.primaryColor
                )
                Text(
                    text = "${character.title} • ${character.perkLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAction,
                enabled = unlocked || affordable,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> AcidLime
                        unlocked -> ElectricCyan
                        affordable -> CoinGold
                        else -> NeonCardBorder
                    },
                    contentColor = NeonVoid,
                    disabledContainerColor = NeonCardBorder.copy(alpha = 0.55f),
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .testTag("shop_action_${character.id}")
                    .height(48.dp)
            ) {
                when {
                    equipped -> {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("EQUIPPED", fontFamily = OrbitronFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    unlocked -> {
                        Text("EQUIP", fontFamily = OrbitronFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(formatNumber(character.price), fontFamily = OrbitronFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinShopCard(
    skin: TrailSkin,
    unlocked: Boolean,
    equipped: Boolean,
    levelMet: Boolean,
    affordable: Boolean,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NeonSurface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (equipped) 2.dp else 1.dp,
            color = if (equipped) AcidLime else skin.primaryColor.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = skin.name, style = MaterialTheme.typography.titleLarge, color = skin.primaryColor)
                Text(text = skin.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (!unlocked && !levelMet) {
                    Text(
                        text = "Requires Player Level ${skin.unlockLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HotPink
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAction,
                enabled = unlocked || (levelMet && affordable),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> AcidLime
                        unlocked -> ElectricCyan
                        levelMet && affordable -> CoinGold
                        else -> NeonCardBorder
                    },
                    contentColor = NeonVoid
                ),
                modifier = Modifier
                    .testTag("skin_action_${skin.id}")
                    .height(48.dp)
            ) {
                when {
                    equipped -> Text("EQUIPPED", fontFamily = OrbitronFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    unlocked -> Text("EQUIP", fontFamily = OrbitronFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    !levelMet -> {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("LVL ${skin.unlockLevel}", fontFamily = OrbitronFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(formatNumber(skin.price), fontFamily = OrbitronFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
