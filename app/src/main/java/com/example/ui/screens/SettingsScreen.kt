package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerSnapshot
import com.example.ui.components.NeonScreenHeader
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.SolarRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    snapshot: PlayerSnapshot,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSaveName: (String) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var nameInput by remember(snapshot.profile.playerName) {
        mutableStateOf(snapshot.profile.playerName)
    }
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        NeonScreenHeader(
            title = "SETTINGS",
            coins = snapshot.profile.coins,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Runner Callsign Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NeonSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("RUNNER CALLSIGN", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 14) nameInput = it },
                            singleLine = true,
                            label = { Text("Display Name") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_name_input")
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { onSaveName(nameInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = NeonVoid
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("settings_save_name")
                        ) {
                            Text("SAVE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Audio & Feedback Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NeonSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AUDIO & HAPTICS", style = MaterialTheme.typography.titleMedium, color = HotPink)
                    SettingToggleRow(
                        icon = Icons.Default.VolumeUp,
                        label = "Sound Effects",
                        description = "Coins, jumps, near-misses & collisions",
                        checked = snapshot.profile.soundEnabled,
                        accent = ElectricCyan,
                        testTag = "toggle_sound",
                        onCheckedChange = onToggleSound
                    )
                    SettingToggleRow(
                        icon = Icons.Default.MusicNote,
                        label = "Synthwave Music",
                        description = "128 BPM electronic arcade soundtrack",
                        checked = snapshot.profile.musicEnabled,
                        accent = HotPink,
                        testTag = "toggle_music",
                        onCheckedChange = onToggleMusic
                    )
                    SettingToggleRow(
                        icon = Icons.Default.Vibration,
                        label = "Haptic Vibration",
                        description = "Tactile pulse on actions & impacts",
                        checked = snapshot.profile.hapticsEnabled,
                        accent = NeonPurple,
                        testTag = "toggle_haptics",
                        onCheckedChange = onToggleHaptics
                    )
                }
            }

            // How To Play Quick Guide
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NeonSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CONTROLS & MECHANICS", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                    Text("• Swipe Left / Right: Switch between 3 neon lanes", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("• Swipe Up: Jump over roadblocks & plasma saws", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("• Swipe Down: Slide under laser gates (or fast-slam from air)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("• Hover Ramps: Ride green/cyan ramps for air boost & coin arcs", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("• Near Miss: Dodge close to hazards for +50x combo bonus!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }

            // Reset Local Progress
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SolarRed.copy(alpha = 0.18f),
                    contentColor = SolarRed
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, SolarRed.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESET LOCAL PROGRESS", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = NeonSurface,
            title = { Text("Reset Local Progress?", color = TextPrimary) },
            text = {
                Text(
                    "This clears your local coins, unlocked runners, missions, and local leaderboard scores on this device.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) {
                    Text("RESET", color = SolarRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("CANCEL", color = ElectricCyan)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    label: String,
    description: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
