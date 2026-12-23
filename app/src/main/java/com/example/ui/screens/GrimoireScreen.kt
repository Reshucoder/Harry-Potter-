package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ArenaSceneState
import com.example.domain.CastQuality
import com.example.domain.DuelAnimState
import com.example.domain.SceneDisplayMode
import com.example.domain.SpellGestureRecognizer
import com.example.domain.SpellId
import com.example.gl3d.AlderwyckGlView
import com.example.ui.components.GothicCard
import com.example.ui.components.SpellRuneGlyph
import com.example.ui.components.WandGestureSlate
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
import kotlin.math.roundToInt

@Composable
fun GrimoireScreen(
    uiState: AppUiState,
    onUpgradeSpell: (SpellId) -> Unit,
    onRecordPractice: (SpellId, Int) -> Unit
) {
    var selectedSpell by remember { mutableStateOf(SpellId.IGNIS_BOLT) }
    var practiceSpell by remember { mutableStateOf<SpellId?>(null) }
    var showcaseYaw by remember { mutableFloatStateOf(0f) }
    var showcasePitch by remember { mutableFloatStateOf(16f) }

    val showcaseAnim = when (selectedSpell) {
        SpellId.AEGIS_WARD -> DuelAnimState.CAST_SHIELD
        SpellId.LUMORA_MEND -> DuelAnimState.CAST_HEAL
        else -> DuelAnimState.CAST_OFFENSIVE
    }
    val showcaseScene = ArenaSceneState(
        mode = SceneDisplayMode.GRIMOIRE_SHOWCASE,
        orbitYawDeg = showcaseYaw,
        orbitPitchDeg = showcasePitch,
        playerHouseRgb = uiState.houseId.rgb,
        playerAnim = showcaseAnim,
        playerAnimTimeSec = 0.15f,
        activeSpellRgb = selectedSpell.rgb,
        arenaAmbientRgb = floatArrayOf(
            selectedSpell.rgb[0] * 0.12f,
            selectedSpell.rgb[1] * 0.12f,
            selectedSpell.rgb[2] * 0.16f
        )
    )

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
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Grimoire", style = MaterialTheme.typography.headlineLarge, color = CandleGoldBright)
                    Text("Tap a spell to preview its 3D cast & practice", style = MaterialTheme.typography.bodyMedium, color = AgedPewter)
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SmokedBasalt,
                    border = BorderStroke(1.dp, CandleGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CandleGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${uiState.profile?.starCoins ?: 0}", style = MaterialTheme.typography.labelMedium, color = CandleGoldBright)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Live Interactive 3D Rotating Character Showcase
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianDeep)
            ) {
                AlderwyckGlView(
                    sceneState = showcaseScene,
                    modifier = Modifier.fillMaxSize(),
                    onOrbitDrag = { dx, dy ->
                        showcaseYaw -= dx * 0.55f
                        showcasePitch = (showcasePitch + dy * 0.25f).coerceIn(5f, 48f)
                    }
                )
                Text(
                    text = "Drag to rotate 3D",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentIvory.copy(alpha = 0.5f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                )
                Surface(
                    color = ObsidianDeep.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpellRuneGlyph(spellId = selectedSpell, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(selectedSpell.displayName, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CandleGoldBright)
                            Text("Gesture: ${selectedSpell.gestureLabel}", style = MaterialTheme.typography.labelSmall, color = AgedPewter)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.spells, key = { it.spellId.name }) { spellState ->
                    val spell = spellState.spellId
                    val isSelected = selectedSpell == spell
                    val canAfford = (uiState.profile?.starCoins ?: 0) >= spellState.upgradeCost

                    GothicCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (spellState.unlocked) 1f else 0.55f)
                            .testTag("grimoire_spell_${spell.name.lowercase()}")
                            .clickable { selectedSpell = spell },
                        borderColor = when {
                            isSelected -> spell.color
                            spellState.unlocked -> BrassHairline.copy(alpha = 0.75f)
                            else -> BrassHairline.copy(alpha = 0.3f)
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ObsidianDeep.copy(alpha = 0.8f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (spellState.unlocked) {
                                        SpellRuneGlyph(spellId = spell, modifier = Modifier.size(38.dp))
                                    } else {
                                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = AgedPewter)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = spell.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CandleGoldBright
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = spell.color.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (spellState.unlocked) "Tier ${spellState.masteryLevel}/5" else "Ch. ${spell.unlockChapter}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = spell.color,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(spell.description, style = MaterialTheme.typography.bodySmall, color = AgedPewter)
                                    Text(
                                        text = "Power ${spellState.effectivePower} · ${spell.manaCost} Mana · Best ${spellState.bestAccuracy}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ParchmentIvory.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            if (spellState.unlocked) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { practiceSpell = spell },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("practice_${spell.name.lowercase()}"),
                                        border = BorderStroke(1.dp, spell.color.copy(alpha = 0.7f))
                                    ) {
                                        Icon(Icons.Filled.Draw, contentDescription = null, tint = spell.color, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(stringResource(R.string.btn_practice_rune), color = ParchmentIvory, style = MaterialTheme.typography.labelMedium)
                                    }
                                    if (spellState.canUpgrade) {
                                        Button(
                                            onClick = { onUpgradeSpell(spell) },
                                            enabled = canAfford,
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("upgrade_${spell.name.lowercase()}"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CandleGold,
                                                contentColor = ObsidianDeep,
                                                disabledContainerColor = BrassHairline.copy(alpha = 0.35f),
                                                disabledContentColor = AgedPewter
                                            )
                                        ) {
                                            Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${spellState.upgradeCost}g", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    if (practiceSpell != null) {
        PracticeSlateDialog(
            spellId = practiceSpell!!,
            onDismiss = { practiceSpell = null },
            onPracticeScored = { pct -> onRecordPractice(practiceSpell!!, pct) }
        )
    }
}

@Composable
private fun PracticeSlateDialog(
    spellId: SpellId,
    onDismiss: () -> Unit,
    onPracticeScored: (Int) -> Unit
) {
    var feedback by remember { mutableStateOf("Trace the glowing guide starting at the bright dot.") }
    var feedbackColor by remember { mutableStateOf(AgedPewter) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SmokedBasalt,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(spellId.displayName, style = MaterialTheme.typography.titleLarge, color = CandleGoldBright)
                    Text("Gesture: ${spellId.gestureLabel}", style = MaterialTheme.typography.labelSmall, color = spellId.color)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = AgedPewter)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WandGestureSlate(
                    modifier = Modifier.fillMaxWidth().height(230.dp),
                    hintSpell = spellId,
                    accentColor = spellId.color,
                    onStrokeCompleted = { pts ->
                        val res = SpellGestureRecognizer.recognize(pts, setOf(spellId), forcedSpell = spellId)
                        val pct = (res.score * 100f).roundToInt()
                        if (res.quality != CastQuality.FIZZLE) {
                            onPracticeScored(pct)
                            feedback = "${res.quality.label} — $pct% accuracy!"
                            feedbackColor = if (res.quality == CastQuality.MASTERFUL) CandleGoldBright else SuccessEmerald
                        } else {
                            feedback = "Try again ($pct%) — follow the rune smoothly."
                            feedbackColor = DangerCrimson
                        }
                    }
                )
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = feedbackColor
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CandleGold, contentColor = ObsidianDeep)
            ) {
                Text("Done")
            }
        }
    )
}
