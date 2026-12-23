package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.ui.components.GothicCard
import com.example.ui.components.HouseCrestBadge
import com.example.ui.state.AppUiState
import com.example.ui.theme.AgedPewter
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CandleGold
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.SmokedBasalt
import com.example.ui.theme.SuccessEmerald

@Composable
fun HouseCupScreen(
    uiState: AppUiState,
    onToggleQuickCast: (Boolean) -> Unit,
    onResetTerm: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }
    val profile = uiState.profile
    val maxPts = uiState.standings.maxOfOrNull { it.points }?.coerceAtLeast(1) ?: 150

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ObsidianDeep, ObsidianBg))),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CandleGold, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("The House Cup", style = MaterialTheme.typography.headlineLarge, color = CandleGoldBright)
                    Text("Season standings & wizard chronicle", style = MaterialTheme.typography.bodyMedium, color = AgedPewter)
                }
            }

            // Full 4-House Standings Banners
            GothicCard(borderColor = CandleGold.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.standings.forEachIndexed { idx, row ->
                        val house = runCatching { HouseId.valueOf(row.houseId) }.getOrDefault(HouseId.EMBERCREST)
                        val mine = house == uiState.houseId
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (idx == 0) CandleGoldBright else AgedPewter,
                                    modifier = Modifier.width(34.dp)
                                )
                                HouseCrestBadge(houseId = house, size = 34.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = house.displayName + if (mine) " (Your House)" else "",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (mine) CandleGoldBright else ParchmentIvory
                                    )
                                    Text(
                                        text = if (mine) "Your contribution: +${row.playerContribution} pts" else house.trait,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AgedPewter
                                    )
                                }
                                Text(
                                    text = "${row.points}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = house.primaryColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (row.points.toFloat() / maxPts).coerceIn(0.08f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = house.primaryColor,
                                trackColor = BrassHairline.copy(alpha = 0.25f)
                            )
                        }
                    }
                }
            }

            // Wizard Profile & Dueling Stats
            GothicCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = profile?.wizardName ?: "Apprentice",
                        style = MaterialTheme.typography.titleLarge,
                        color = CandleGoldBright
                    )
                    Text(
                        text = "Wand: ${profile?.wandLabel ?: "Unassigned"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentIvory.copy(alpha = 0.9f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatChip("Duels Won", "${profile?.duelsWon ?: 0}", Modifier.weight(1f))
                        StatChip("Masterful", "${profile?.masterfulCasts ?: 0}", Modifier.weight(1f))
                        StatChip("Best Combo", "${profile?.longestCombo ?: 0}x", Modifier.weight(1f))
                    }
                }
            }

            // Earned Relics
            GothicCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CandleGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Relics (${uiState.unlockedRelicIds.size}/${GameCatalog.relics.size})", style = MaterialTheme.typography.titleMedium, color = CandleGoldBright)
                    }
                    if (uiState.unlockedRelicIds.isEmpty()) {
                        Text(
                            text = "Complete story chapters to earn permanent academy relics.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgedPewter
                        )
                    } else {
                        uiState.unlockedRelicIds.forEach { relId ->
                            val relic = GameCatalog.relics[relId] ?: return@forEach
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianDeep.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, BrassHairline.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(relic.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = ParchmentIvory)
                                        Text(relic.description, style = MaterialTheme.typography.labelSmall, color = AgedPewter)
                                    }
                                    Text(relic.bonusLabel, style = MaterialTheme.typography.labelSmall, color = SuccessEmerald)
                                }
                            }
                        }
                    }
                }
            }

            // Recent Duels History
            if (uiState.recentDuels.isNotEmpty()) {
                GothicCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Recent Duels", style = MaterialTheme.typography.titleMedium, color = CandleGoldBright)
                        uiState.recentDuels.take(5).forEach { duel ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${if (duel.victory) "W" else "L"}  ·  vs. ${duel.opponentName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (duel.victory) SuccessEmerald else DangerCrimson
                                )
                                Text(
                                    text = "${duel.avgAccuracy}% · +${duel.housePointsEarned} pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AgedPewter
                                )
                            }
                        }
                    }
                }
            }

            // Accessibility Quick-Cast Toggle & Re-Sort
            GothicCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Accessible Tap-to-Cast", style = MaterialTheme.typography.titleMedium, color = ParchmentIvory)
                            Text("Allow tapping rune chips in addition to drawing gestures.", style = MaterialTheme.typography.labelSmall, color = AgedPewter)
                        }
                        Switch(
                            checked = profile?.quickCastEnabled == true,
                            onCheckedChange = onToggleQuickCast,
                            modifier = Modifier.testTag("quick_cast_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianDeep, checkedTrackColor = CandleGold)
                        )
                    }
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_term_button"),
                        border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = DangerCrimson, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_resort), color = DangerCrimson)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = SmokedBasalt,
            title = { Text("Begin a New Term?", color = CandleGoldBright) },
            text = {
                Text(
                    "This clears your local wizard progress, house points, spells, and quest history and returns to the Sorting Ceremony.",
                    color = ParchmentIvory
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetTerm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson, contentColor = ParchmentIvory),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset & Re-Sort")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmReset = false }) {
                    Text("Cancel", color = AgedPewter)
                }
            }
        )
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ObsidianDeep.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, BrassHairline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = CandleGoldBright)
            Text(label, style = MaterialTheme.typography.labelSmall, color = AgedPewter)
        }
    }
}
