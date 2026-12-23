package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.SpellId
import com.example.gl3d.AlderwyckGlView
import com.example.ui.components.GothicCard
import com.example.ui.components.SpellRuneGlyph
import com.example.ui.components.WandGestureSlate
import com.example.ui.state.ActiveDuelConfig
import com.example.ui.state.DuelPhase
import com.example.ui.state.DuelResultSummary
import com.example.ui.state.DuelViewModel
import com.example.ui.state.HapticCue
import com.example.ui.theme.AgedPewter
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CandleGold
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.HearthAmber
import com.example.ui.theme.ManaBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.SmokedBasalt
import com.example.ui.theme.SpellAegis
import com.example.ui.theme.SpellGlacius
import com.example.ui.theme.SuccessEmerald

@Composable
fun DuelArenaScreen(
    duelViewModel: DuelViewModel,
    config: ActiveDuelConfig,
    allowedSpells: Set<SpellId>,
    quickCastEnabled: Boolean,
    onExitDuel: () -> Unit,
    onRematch: () -> Unit
) {
    val state by duelViewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    BackHandler {
        if (state.phase == DuelPhase.ACTIVE) {
            duelViewModel.togglePause()
        } else {
            onExitDuel()
        }
    }

    // Crisp tactile Android haptic feedback synced to combat events
    LaunchedEffect(state.hapticNonce) {
        if (state.hapticNonce > 0L) {
            val feedbackType = when (state.hapticCue) {
                HapticCue.LIGHT_CAST -> HapticFeedbackConstants.CLOCK_TICK
                HapticCue.HEAVY_IMPACT -> HapticFeedbackConstants.CONTEXT_CLICK
                HapticCue.PARRY_CHIME -> HapticFeedbackConstants.CONFIRM
                HapticCue.DAMAGE_TAKEN -> HapticFeedbackConstants.REJECT
            }
            view.performHapticFeedback(feedbackType)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianDeep)) {
        // FULL-SCREEN LIVE NATIVE OPENGL ES 3D DUEL ARENA
        AlderwyckGlView(
            sceneState = state.sceneState,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle vertical vignette keeping top HUD & lower slate razor-legible without dimming 3D rigs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianDeep.copy(alpha = 0.65f),
                        0.22f to Color.Transparent,
                        0.58f to Color.Transparent,
                        1.0f to ObsidianBg.copy(alpha = 0.88f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Enemy HUD + Pause Button
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SmokedBasalt.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, CandleGold.copy(alpha = 0.5f))
                ) {
                    IconButton(
                        onClick = { duelViewModel.togglePause() },
                        modifier = Modifier.testTag("duel_pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = "Pause duel",
                            tint = CandleGoldBright
                        )
                    }
                }

                GothicCard(
                    modifier = Modifier.weight(1f),
                    backgroundColor = SmokedBasalt.copy(alpha = 0.82f),
                    borderColor = CandleGold.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Opponent portrait inside cast-countdown telegraph ring!
                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { state.opponentTelegraphRatio },
                                modifier = Modifier.size(46.dp),
                                color = if (state.opponentTelegraphRatio > 0.7f) DangerCrimson else HearthAmber,
                                trackColor = BrassHairline.copy(alpha = 0.35f),
                                strokeWidth = 3.dp
                            )
                            Image(
                                painter = painterResource(
                                    if (config.opponent.useCreaturePortrait) R.drawable.img_dark_creature
                                    else R.drawable.img_rival_duelist
                                ),
                                contentDescription = config.opponent.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = config.opponent.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ParchmentIvory
                                )
                                Text(
                                    text = "${state.opponentHp}/${state.opponentMaxHp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AgedPewter
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (state.opponentHp.toFloat() / state.opponentMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = DangerCrimson,
                                trackColor = ObsidianDeep
                            )
                            if (state.opponentStunnedMs > 0L || state.opponentSlowedMs > 0L) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (state.opponentStunnedMs > 0L) {
                                        Text("STUNNED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CandleGoldBright)
                                    }
                                    if (state.opponentSlowedMs > 0L) {
                                        Text("FROST SLOW", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SpellGlacius)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3D Camera Preset Switcher (Duel / Side / Orbit)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SmokedBasalt.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, CandleGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .testTag("camera_preset_button")
                        .clickable { duelViewModel.cycleCameraPreset() }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "Cycle 3D camera angle",
                            tint = CandleGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.sceneState.cameraPreset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = CandleGoldBright
                        )
                    }
                }
            }

            // Middle open space: drag freely to orbit 360° around both 3D duelists!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            duelViewModel.orbitCamera(dragAmount.x, dragAmount.y)
                        }
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "Drag here to orbit 360°",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentIvory.copy(alpha = 0.36f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 8.dp, start = 4.dp)
                )
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.callouts.takeLast(3).forEach { callout ->
                        Surface(
                            color = ObsidianDeep.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, callout.color.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = callout.text,
                                style = MaterialTheme.typography.labelLarge,
                                color = callout.color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (state.comboCount >= 2) {
                    Surface(
                        color = CandleGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, CandleGold),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "${state.comboCount}x COMBO",
                            style = MaterialTheme.typography.labelLarge,
                            color = CandleGoldBright,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom Combat Dock: Player Vitals + Rune Reference Strip + Gesture Slate
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Cast grading feedback badge
                if (state.lastFeedbackText.isNotEmpty()) {
                    Text(
                        text = state.lastFeedbackText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = state.lastFeedbackColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Player HP / Shield / Mana bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("HP ${state.playerHp}/${state.playerMaxHp}", style = MaterialTheme.typography.labelSmall, color = ParchmentIvory)
                                if (state.playerShield > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = SpellAegis, modifier = Modifier.size(12.dp))
                                    Text(" ${state.playerShield}", style = MaterialTheme.typography.labelSmall, color = SpellAegis)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { (state.playerHp.toFloat() / state.playerMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = SuccessEmerald,
                            trackColor = ObsidianDeep
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MANA ${state.playerMana.toInt()}/${state.playerMaxMana.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ManaBlue
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { (state.playerMana / state.playerMaxMana.coerceAtLeast(1f)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = ManaBlue,
                            trackColor = ObsidianDeep
                        )
                    }
                }

                // Rune Reference Strip (also acts as Quick-Cast fallback when enabled in House Cup)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpellId.entries.filter { it in allowedSpells }.forEach { spell ->
                        val affordable = state.playerMana >= spell.manaCost
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SmokedBasalt.copy(alpha = if (affordable) 0.88f else 0.45f),
                            border = BorderStroke(1.dp, if (affordable) spell.color.copy(alpha = 0.65f) else BrassHairline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .testTag("rune_chip_${spell.name.lowercase()}")
                                .clickable(enabled = quickCastEnabled && affordable) {
                                    duelViewModel.quickCastSpell(spell)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SpellRuneGlyph(
                                    spellId = spell,
                                    modifier = Modifier.size(26.dp),
                                    color = if (affordable) spell.color else AgedPewter,
                                    strokeWidthDp = 2.0f
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = spell.displayName.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (affordable) ParchmentIvory else AgedPewter
                                    )
                                    Text(
                                        text = "${spell.manaCost} mp",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (affordable) ManaBlue else AgedPewter
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Draw-to-Cast Gesture Canvas
                Box(modifier = Modifier.fillMaxWidth().height(196.dp)) {
                    WandGestureSlate(
                        modifier = Modifier.fillMaxSize(),
                        accentColor = CandleGold,
                        onStrokeCompleted = { pts ->
                            duelViewModel.submitDrawnStroke(pts, allowedSpells)
                        }
                    )
                    Text(
                        text = if (quickCastEnabled) "DRAW RUNE OR TAP SPELL" else "TRACE A SPELL RUNE TO CAST",
                        style = MaterialTheme.typography.labelSmall,
                        color = AgedPewter.copy(alpha = 0.62f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }

        // Pause Overlay
        AnimatedVisibility(
            visible = state.phase == DuelPhase.PAUSED,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianDeep.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                GothicCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).padding(24.dp),
                    borderColor = CandleGold.copy(alpha = 0.7f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Duel Paused", style = MaterialTheme.typography.headlineMedium, color = CandleGoldBright)
                        Text(
                            text = "Lower your wand briefly or return to the Great Hall.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AgedPewter,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { duelViewModel.togglePause() },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("duel_resume_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CandleGold, contentColor = ObsidianDeep)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Resume Duel", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onExitDuel,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("duel_forfeit_button"),
                            border = BorderStroke(1.dp, BrassHairline)
                        ) {
                            Text("Leave Arena", color = ParchmentIvory)
                        }
                    }
                }
            }
        }

        // Victory / Defeat Result Overlay
        AnimatedVisibility(
            visible = (state.phase == DuelPhase.VICTORY || state.phase == DuelPhase.DEFEAT) && state.result != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            state.result?.let { result ->
                DuelResultOverlay(
                    result = result,
                    onReturnHall = onExitDuel,
                    onRematch = onRematch
                )
            }
        }
    }
}

@Composable
private fun DuelResultOverlay(
    result: DuelResultSummary,
    onReturnHall: () -> Unit,
    onRematch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep.copy(alpha = 0.80f)),
        contentAlignment = Alignment.Center
    ) {
        GothicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .padding(20.dp),
            borderColor = if (result.victory) CandleGold else DangerCrimson
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = if (result.victory) CandleGoldBright else AgedPewter,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = if (result.victory) "VICTORY" else "DEFEATED",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (result.victory) CandleGoldBright else DangerCrimson
                )
                Text(
                    text = if (result.victory) "Your wand holds the chamber!" else "Steady your runes and duel once more.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentIvory.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = ObsidianDeep.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BrassHairline.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ResultStatRow("House Points", "+${result.housePointsEarned}", CandleGoldBright)
                        ResultStatRow("XP Earned", "+${result.xpEarned}", ParchmentIvory)
                        ResultStatRow("Starcoins", "+${result.coinsEarned}", CandleGold)
                        ResultStatRow("Avg Accuracy", "${result.avgAccuracy}%", SuccessEmerald)
                        ResultStatRow("Best Combo", "${result.maxCombo}x", HearthAmber)
                        if (result.unlockedSpellName != null) {
                            ResultStatRow("Spell Unlocked", result.unlockedSpellName, SpellGlacius)
                        }
                        if (result.unlockedRelicName != null) {
                            ResultStatRow("Relic Found", result.unlockedRelicName, CandleGoldBright)
                        }
                    }
                }
                Button(
                    onClick = onReturnHall,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("duel_done_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CandleGold, contentColor = ObsidianDeep)
                ) {
                    Text(stringResource(R.string.btn_continue).uppercase(), style = MaterialTheme.typography.labelLarge)
                }
                if (!result.victory) {
                    OutlinedButton(
                        onClick = onRematch,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("duel_retry_button"),
                        border = BorderStroke(1.dp, CandleGold.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = CandleGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_retry), color = CandleGoldBright)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AgedPewter)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
