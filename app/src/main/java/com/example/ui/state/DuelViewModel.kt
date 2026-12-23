package com.example.ui.state

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.ArenaSceneState
import com.example.domain.CameraPreset
import com.example.domain.CastQuality
import com.example.domain.DuelAnimState
import com.example.domain.FloatingCallout
import com.example.domain.HouseId
import com.example.domain.Point2D
import com.example.domain.ProjectileSnapshot
import com.example.domain.SceneDisplayMode
import com.example.domain.SpellGestureRecognizer
import com.example.domain.SpellId
import com.example.domain.SpellState
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.SpellAegis
import com.example.ui.theme.SpellGlacius
import com.example.ui.theme.SpellLumora
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

enum class DuelPhase {
    ACTIVE,
    PAUSED,
    VICTORY,
    DEFEAT
}

enum class HapticCue {
    LIGHT_CAST,
    HEAVY_IMPACT,
    PARRY_CHIME,
    DAMAGE_TAKEN
}

data class DuelResultSummary(
    val victory: Boolean,
    val xpEarned: Int,
    val coinsEarned: Int,
    val housePointsEarned: Int,
    val masterfulCount: Int,
    val avgAccuracy: Int,
    val maxCombo: Int,
    val unlockedSpellName: String?,
    val unlockedRelicName: String?
)

data class DuelUiState(
    val phase: DuelPhase = DuelPhase.ACTIVE,
    val config: ActiveDuelConfig? = null,
    val playerHp: Int = 120,
    val playerMaxHp: Int = 120,
    val playerMana: Float = 80f,
    val playerMaxMana: Float = 100f,
    val playerShield: Int = 0,
    val shieldRemainingMs: Long = 0L,
    val opponentHp: Int = 110,
    val opponentMaxHp: Int = 110,
    val opponentTelegraphRatio: Float = 0f,
    val opponentStunnedMs: Long = 0L,
    val opponentSlowedMs: Long = 0L,
    val comboCount: Int = 0,
    val maxCombo: Int = 0,
    val lastFeedbackText: String = "",
    val lastFeedbackColor: Color = CandleGoldBright,
    val lastAccuracy: Int = 0,
    val callouts: List<FloatingCallout> = emptyList(),
    val sceneState: ArenaSceneState = ArenaSceneState(mode = SceneDisplayMode.DUEL_ARENA),
    val result: DuelResultSummary? = null,
    val hapticNonce: Long = 0L,
    val hapticCue: HapticCue = HapticCue.LIGHT_CAST
)

class DuelViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DuelUiState())
    val uiState: StateFlow<DuelUiState> = _uiState

    private var tickJob: Job? = null
    private var spellsMap: Map<SpellId, SpellState> = emptyMap()
    private var playerHouse: HouseId = HouseId.EMBERCREST
    private var relicPowerMult: Float = 1f
    private var relicMendMult: Float = 1f
    private var outcomeSaved = false

    private var nextId = 1L
    private var enemyTimerMs = 0L
    private var playerAnim = DuelAnimState.IDLE
    private var playerAnimTime = 0f
    private var oppAnim = DuelAnimState.IDLE
    private var oppAnimTime = 0f
    private var shieldMs = 0L
    private var healGlow = 0f
    private var stunMs = 0L
    private var slowMs = 0L
    private var flashIntensity = 0f
    private var flashRgb = floatArrayOf(1f, 0.7f, 0.25f)
    private var activeSpellRgb = SpellId.IGNIS_BOLT.rgb
    private var cameraShake = 0f
    private var cameraZoom = 0f
    private var introProgress = 0f
    private var cameraPreset = CameraPreset.OVER_SHOULDER
    private var orbitYawDeg = 0f
    private var orbitPitchDeg = 15f
    private var totalBattleSec = 0f

    private var projectiles = mutableListOf<ActiveProjectile>()
    private val castCounts = mutableMapOf<SpellId, Int>()
    private val bestAccuracies = mutableMapOf<SpellId, Int>()
    private val allAccuracies = mutableListOf<Int>()
    private var masterfulCount = 0

    private var onSaveOutcome: ((
        opponentName: String,
        chapterIndex: Int?,
        victory: Boolean,
        xpReward: Int,
        coinReward: Int,
        housePointsReward: Int,
        masterfulCount: Int,
        avgAccuracy: Int,
        maxCombo: Int,
        castCounts: Map<SpellId, Int>,
        bestAccuracies: Map<SpellId, Int>
    ) -> Unit)? = null

    private data class ActiveProjectile(
        val id: Long,
        val fromPlayer: Boolean,
        val spellId: SpellId,
        val power: Int,
        val isSlowing: Boolean,
        var progress: Float,
        val speedPerSec: Float
    )

    fun startDuel(
        config: ActiveDuelConfig,
        houseId: HouseId,
        playerLevel: Int,
        spells: List<SpellState>,
        unlockedRelics: Set<String>,
        saveCallback: (
            opponentName: String,
            chapterIndex: Int?,
            victory: Boolean,
            xpReward: Int,
            coinReward: Int,
            housePointsReward: Int,
            masterfulCount: Int,
            avgAccuracy: Int,
            maxCombo: Int,
            castCounts: Map<SpellId, Int>,
            bestAccuracies: Map<SpellId, Int>
        ) -> Unit
    ) {
        tickJob?.cancel()
        onSaveOutcome = saveCallback
        playerHouse = houseId
        spellsMap = spells.associateBy { it.spellId }
        outcomeSaved = false

        relicPowerMult = if (unlockedRelics.contains("clockwork_sigil")) 1.08f else 1f
        relicMendMult = if (unlockedRelics.contains("moon_orchid")) 1.10f else 1f
        val maxHp = 115 + (playerLevel - 1) * 14 + if (unlockedRelics.contains("vault_ember")) 15 else 0
        val maxMana = 100f + if (unlockedRelics.contains("brass_lantern")) 12f else 0f

        enemyTimerMs = 0L
        playerAnim = DuelAnimState.IDLE
        playerAnimTime = 0f
        oppAnim = DuelAnimState.IDLE
        oppAnimTime = 0f
        shieldMs = 0L
        healGlow = 0f
        stunMs = 0L
        slowMs = 0L
        flashIntensity = 0f
        cameraShake = 0f
        cameraZoom = 0f
        introProgress = 0f
        cameraPreset = CameraPreset.OVER_SHOULDER
        orbitYawDeg = 0f
        orbitPitchDeg = 15f
        totalBattleSec = 0f
        projectiles.clear()
        castCounts.clear()
        bestAccuracies.clear()
        allAccuracies.clear()
        masterfulCount = 0

        _uiState.value = DuelUiState(
            phase = DuelPhase.ACTIVE,
            config = config,
            playerHp = maxHp,
            playerMaxHp = maxHp,
            playerMana = maxMana * 0.85f,
            playerMaxMana = maxMana,
            opponentHp = config.opponent.maxHp,
            opponentMaxHp = config.opponent.maxHp,
            sceneState = buildSceneState(config)
        )

        startLoop()
    }

    private fun startLoop() {
        tickJob = viewModelScope.launch {
            val dtMs = 50L
            val dtSec = dtMs / 1000f
            while (true) {
                delay(dtMs)
                val current = _uiState.value
                val config = current.config ?: break
                if (current.phase == DuelPhase.PAUSED) continue

                playerAnimTime += dtSec
                oppAnimTime += dtSec
                totalBattleSec += dtSec
                introProgress = (introProgress + dtSec * 1.15f).coerceAtMost(1f)
                healGlow = (healGlow - dtSec * 1.6f).coerceAtLeast(0f)
                flashIntensity = (flashIntensity - dtSec * 2.4f).coerceAtLeast(0f)
                cameraShake = (cameraShake - dtSec * 3.0f).coerceAtLeast(0f)
                cameraZoom = (cameraZoom - dtSec * 1.8f).coerceAtLeast(0f)

                if (current.phase != DuelPhase.ACTIVE) {
                    _uiState.value = current.copy(sceneState = buildSceneState(config))
                    continue
                }

                // Auto-return rigs to IDLE after one-shot animations finish
                if (playerAnim !in setOf(DuelAnimState.IDLE, DuelAnimState.VICTORY, DuelAnimState.DEFEAT) && playerAnimTime > 0.75f) {
                    playerAnim = DuelAnimState.IDLE
                    playerAnimTime = 0f
                }
                if (oppAnim !in setOf(DuelAnimState.IDLE, DuelAnimState.WINDUP, DuelAnimState.STUNNED, DuelAnimState.VICTORY, DuelAnimState.DEFEAT) && oppAnimTime > 0.70f) {
                    oppAnim = DuelAnimState.IDLE
                    oppAnimTime = 0f
                }

                var newHp = current.playerHp
                var newOppHp = current.opponentHp
                var newShield = current.playerShield
                var newCombo = current.comboCount
                var newMana = (current.playerMana + dtSec * 13.5f).coerceAtMost(current.playerMaxMana)
                var newCallouts = current.callouts.filter { System.currentTimeMillis() - it.createdAtMs < 1300L }
                var hapticCue = current.hapticCue
                var hapticNonce = current.hapticNonce

                if (shieldMs > 0L) {
                    shieldMs = (shieldMs - dtMs).coerceAtLeast(0L)
                    if (shieldMs == 0L) newShield = 0
                }
                if (slowMs > 0L) slowMs = (slowMs - dtMs).coerceAtLeast(0L)
                if (stunMs > 0L) {
                    stunMs = (stunMs - dtMs).coerceAtLeast(0L)
                    if (stunMs == 0L && oppAnim == DuelAnimState.STUNNED) {
                        oppAnim = DuelAnimState.IDLE
                        oppAnimTime = 0f
                    }
                } else {
                    val speedFactor = if (slowMs > 0L) 0.56f else 1f
                    enemyTimerMs += (dtMs * speedFactor).toLong()
                    val ratio = (enemyTimerMs.toFloat() / config.opponent.castIntervalMs).coerceIn(0f, 1f)
                    if (ratio > 0.65f && oppAnim == DuelAnimState.IDLE) {
                        oppAnim = DuelAnimState.WINDUP
                        oppAnimTime = 0f
                    }
                    if (enemyTimerMs >= config.opponent.castIntervalMs) {
                        enemyTimerMs = 0L
                        oppAnim = DuelAnimState.CAST_OFFENSIVE
                        oppAnimTime = 0f
                        projectiles.add(
                            ActiveProjectile(
                                id = nextId++,
                                fromPlayer = false,
                                spellId = config.opponent.signatureSpell,
                                power = config.opponent.attackDamage,
                                isSlowing = false,
                                progress = 0f,
                                speedPerSec = 1.45f
                            )
                        )
                    }
                }

                // Advance active 3D projectiles and resolve impacts
                val iter = projectiles.iterator()
                while (iter.hasNext()) {
                    val p = iter.next()
                    p.progress += p.speedPerSec * dtSec
                    if (p.progress >= 1f) {
                        iter.remove()
                        flashRgb = p.spellId.rgb
                        flashIntensity = 1.25f

                        if (p.fromPlayer) {
                            newOppHp = (newOppHp - p.power).coerceAtLeast(0)
                            oppAnim = if (stunMs > 0L) DuelAnimState.STUNNED else DuelAnimState.HIT_RECOIL
                            oppAnimTime = 0f
                            cameraShake = 0.72f
                            if (p.isSlowing) slowMs = 4500L
                            newCallouts = newCallouts + FloatingCallout(
                                id = nextId++,
                                text = "-${p.power}" + if (p.isSlowing) " FROST" else "",
                                color = if (p.isSlowing) SpellGlacius else p.spellId.color,
                                isPlayerSide = false,
                                createdAtMs = System.currentTimeMillis()
                            )
                            hapticCue = HapticCue.HEAVY_IMPACT
                            hapticNonce++
                        } else {
                            // Check active Aegis Ward shield & Perfect Parry window!
                            if (shieldMs > 0L && newShield > 0) {
                                val isParry = shieldMs > 1800L
                                if (isParry) {
                                    // Perfect Parry! Stun enemy + reflect damage + refund mana
                                    val reflectDmg = (p.power * 0.9f).roundToInt()
                                    newOppHp = (newOppHp - reflectDmg).coerceAtLeast(0)
                                    stunMs = 2600L
                                    playerAnim = DuelAnimState.PARRY_REFLECT
                                    playerAnimTime = 0f
                                    oppAnim = DuelAnimState.STUNNED
                                    oppAnimTime = 0f
                                    newMana = (newMana + 24f).coerceAtMost(current.playerMaxMana)
                                    cameraShake = 0.95f
                                    flashRgb = SpellId.AEGIS_WARD.rgb
                                    newCallouts = newCallouts + FloatingCallout(
                                        id = nextId++,
                                        text = "PARRY! -$reflectDmg",
                                        color = CandleGoldBright,
                                        isPlayerSide = false,
                                        createdAtMs = System.currentTimeMillis()
                                    )
                                    hapticCue = HapticCue.PARRY_CHIME
                                    hapticNonce++
                                } else {
                                    val blocked = p.power.coerceAtMost(newShield)
                                    newShield -= blocked
                                    val rem = p.power - blocked
                                    newHp = (newHp - rem).coerceAtLeast(0)
                                    newCallouts = newCallouts + FloatingCallout(
                                        id = nextId++,
                                        text = if (rem > 0) "BLOCKED -$rem" else "WARDED!",
                                        color = SpellAegis,
                                        isPlayerSide = true,
                                        createdAtMs = System.currentTimeMillis()
                                    )
                                    hapticCue = HapticCue.LIGHT_CAST
                                    hapticNonce++
                                }
                                if (newShield <= 0) shieldMs = 0L
                            } else {
                                newHp = (newHp - p.power).coerceAtLeast(0)
                                playerAnim = DuelAnimState.HIT_RECOIL
                                playerAnimTime = 0f
                                newCombo = 0
                                cameraShake = 0.90f
                                newCallouts = newCallouts + FloatingCallout(
                                    id = nextId++,
                                    text = "-${p.power}",
                                    color = DangerCrimson,
                                    isPlayerSide = true,
                                    createdAtMs = System.currentTimeMillis()
                                )
                                hapticCue = HapticCue.DAMAGE_TAKEN
                                hapticNonce++
                            }
                        }
                    }
                }

                // Check win / loss
                val newPhase = when {
                    newOppHp <= 0 -> DuelPhase.VICTORY
                    newHp <= 0 -> DuelPhase.DEFEAT
                    else -> DuelPhase.ACTIVE
                }

                var resultSummary = current.result
                if (newPhase != DuelPhase.ACTIVE && !outcomeSaved) {
                    outcomeSaved = true
                    val victory = newPhase == DuelPhase.VICTORY
                    if (victory) {
                        playerAnim = DuelAnimState.VICTORY
                        oppAnim = DuelAnimState.DEFEAT
                    } else {
                        playerAnim = DuelAnimState.DEFEAT
                        oppAnim = DuelAnimState.VICTORY
                    }
                    playerAnimTime = 0f
                    oppAnimTime = 0f
                    projectiles.clear()

                    val avgAcc = if (allAccuracies.isEmpty()) 75 else allAccuracies.average().roundToInt()
                    val xpTot = if (victory) config.baseXpReward + config.choiceBonusXp + masterfulCount * 6 else (config.baseXpReward / 5).coerceAtLeast(10)
                    val coinTot = if (victory) config.baseCoinReward + config.choiceBonusCoins + current.maxCombo * 4 else 10
                    val houseTot = if (victory) config.baseHouseReward + config.choiceBonusHousePoints + masterfulCount * 3 else 4

                    val unlockedSpell = if (victory && config.chapterIndex != null) {
                        SpellId.entries.find { it.unlockChapter == config.chapterIndex }?.displayName
                    } else null
                    val unlockedRelic = if (victory && config.chapterIndex != null) {
                        val relKey = com.example.domain.GameCatalog.chapters
                            .find { it.chapterIndex == config.chapterIndex }?.unlocksRelic
                        relKey?.let { com.example.domain.GameCatalog.relics[it]?.name }
                    } else null

                    resultSummary = DuelResultSummary(
                        victory = victory,
                        xpEarned = xpTot,
                        coinsEarned = coinTot,
                        housePointsEarned = houseTot,
                        masterfulCount = masterfulCount,
                        avgAccuracy = avgAcc,
                        maxCombo = current.maxCombo,
                        unlockedSpellName = unlockedSpell,
                        unlockedRelicName = unlockedRelic
                    )

                    onSaveOutcome?.invoke(
                        config.opponent.name,
                        config.chapterIndex,
                        victory,
                        xpTot,
                        coinTot,
                        houseTot,
                        masterfulCount,
                        avgAcc,
                        current.maxCombo,
                        castCounts.toMap(),
                        bestAccuracies.toMap()
                    )
                }

                _uiState.value = current.copy(
                    phase = newPhase,
                    playerHp = newHp,
                    playerMana = newMana,
                    playerShield = newShield,
                    shieldRemainingMs = shieldMs,
                    opponentHp = newOppHp,
                    opponentTelegraphRatio = (enemyTimerMs.toFloat() / config.opponent.castIntervalMs).coerceIn(0f, 1f),
                    opponentStunnedMs = stunMs,
                    opponentSlowedMs = slowMs,
                    comboCount = newCombo,
                    callouts = newCallouts,
                    sceneState = buildSceneState(config),
                    result = resultSummary,
                    hapticCue = hapticCue,
                    hapticNonce = hapticNonce
                )
            }
        }
    }

    fun submitDrawnStroke(points: List<Point2D>, allowedSpells: Set<SpellId>) {
        val current = _uiState.value
        if (current.phase != DuelPhase.ACTIVE) return
        val recognized = SpellGestureRecognizer.recognize(points, allowedSpells)
        val pct = (recognized.score * 100f).roundToInt()

        if (recognized.spellId == null || recognized.quality == CastQuality.FIZZLE) {
            _uiState.value = current.copy(
                lastFeedbackText = "Fizzle ($pct%) — trace rune clearly",
                lastFeedbackColor = DangerCrimson,
                lastAccuracy = pct,
                comboCount = 0
            )
            return
        }

        executeSpell(recognized.spellId, recognized.quality, pct)
    }

    fun quickCastSpell(spellId: SpellId) {
        val current = _uiState.value
        if (current.phase != DuelPhase.ACTIVE) return
        executeSpell(spellId, CastQuality.CAST, 72)
    }

    private fun executeSpell(spellId: SpellId, quality: CastQuality, accuracyPct: Int) {
        val current = _uiState.value
        if (current.playerMana < spellId.manaCost) {
            _uiState.value = current.copy(
                lastFeedbackText = "Need ${spellId.manaCost} Mana for ${spellId.displayName}",
                lastFeedbackColor = SpellGlacius
            )
            return
        }

        val state = spellsMap[spellId]
        val masteryPower = state?.effectivePower ?: spellId.basePower
        val newCombo = current.comboCount + 1
        val comboMult = 1f + ((newCombo - 1).coerceAtMost(6) * 0.08f)
        val computedPower = (masteryPower * quality.multiplier * comboMult * relicPowerMult).roundToInt()

        castCounts[spellId] = (castCounts[spellId] ?: 0) + 1
        bestAccuracies[spellId] = max(bestAccuracies[spellId] ?: 0, accuracyPct)
        allAccuracies.add(accuracyPct)
        if (quality == CastQuality.MASTERFUL) masterfulCount++

        activeSpellRgb = spellId.rgb
        flashRgb = spellId.rgb
        flashIntensity = 0.85f
        cameraZoom = 0.8f

        var newHp = current.playerHp
        var newShield = current.playerShield
        var newCallouts = current.callouts

        when (spellId) {
            SpellId.AEGIS_WARD -> {
                playerAnim = DuelAnimState.CAST_SHIELD
                playerAnimTime = 0f
                newShield = computedPower + 12
                shieldMs = 3000L
                newCallouts = newCallouts + FloatingCallout(
                    id = nextId++,
                    text = "WARD +$newShield",
                    color = SpellAegis,
                    isPlayerSide = true,
                    createdAtMs = System.currentTimeMillis()
                )
            }
            SpellId.LUMORA_MEND -> {
                playerAnim = DuelAnimState.CAST_HEAL
                playerAnimTime = 0f
                val healAmt = (computedPower * relicMendMult).roundToInt()
                newHp = (newHp + healAmt).coerceAtMost(current.playerMaxHp)
                healGlow = 1f
                newCallouts = newCallouts + FloatingCallout(
                    id = nextId++,
                    text = "+$healAmt HP",
                    color = SpellLumora,
                    isPlayerSide = true,
                    createdAtMs = System.currentTimeMillis()
                )
            }
            SpellId.IGNIS_BOLT, SpellId.GLACIUS_LANCE, SpellId.TEMPEST_ARC, SpellId.UMBRA_BANISH -> {
                playerAnim = DuelAnimState.CAST_OFFENSIVE
                playerAnimTime = 0f
                projectiles.add(
                    ActiveProjectile(
                        id = nextId++,
                        fromPlayer = true,
                        spellId = spellId,
                        power = computedPower,
                        isSlowing = spellId == SpellId.GLACIUS_LANCE,
                        progress = 0f,
                        speedPerSec = if (spellId == SpellId.UMBRA_BANISH) 2.2f else 1.85f
                    )
                )
            }
        }

        val labelColor = if (quality == CastQuality.MASTERFUL) CandleGoldBright else SuccessEmerald
        _uiState.value = current.copy(
            playerHp = newHp,
            playerMana = (current.playerMana - spellId.manaCost).coerceAtLeast(0f),
            playerShield = newShield,
            shieldRemainingMs = shieldMs,
            comboCount = newCombo,
            maxCombo = max(current.maxCombo, newCombo),
            lastFeedbackText = "${spellId.displayName} · ${quality.label} ($accuracyPct%)",
            lastFeedbackColor = labelColor,
            lastAccuracy = accuracyPct,
            callouts = newCallouts,
            hapticCue = if (quality == CastQuality.MASTERFUL) HapticCue.PARRY_CHIME else HapticCue.LIGHT_CAST,
            hapticNonce = current.hapticNonce + 1
        )
    }

    fun cycleCameraPreset() {
        val presets = CameraPreset.entries
        cameraPreset = presets[(cameraPreset.ordinal + 1) % presets.size]
        if (cameraPreset != CameraPreset.ORBIT_360) {
            orbitYawDeg = 0f
            orbitPitchDeg = if (cameraPreset == CameraPreset.SIDE_STAGE) 16f else 15f
        }
        val cfg = _uiState.value.config ?: return
        _uiState.value = _uiState.value.copy(sceneState = buildSceneState(cfg))
    }

    fun orbitCamera(dx: Float, dy: Float) {
        orbitYawDeg -= dx * 0.35f
        orbitPitchDeg = (orbitPitchDeg + dy * 0.22f).coerceIn(6f, 52f)
        val cfg = _uiState.value.config ?: return
        _uiState.value = _uiState.value.copy(sceneState = buildSceneState(cfg))
    }

    fun togglePause() {
        val current = _uiState.value
        if (current.phase == DuelPhase.ACTIVE) {
            _uiState.value = current.copy(phase = DuelPhase.PAUSED)
        } else if (current.phase == DuelPhase.PAUSED) {
            _uiState.value = current.copy(phase = DuelPhase.ACTIVE)
        }
    }

    private fun buildSceneState(config: ActiveDuelConfig): ArenaSceneState {
        val oppX = kotlin.math.sin(totalBattleSec * 0.62f) * 0.55f
        val pX = -0.85f + kotlin.math.cos(totalBattleSec * 0.48f) * 0.35f
        return ArenaSceneState(
            mode = SceneDisplayMode.DUEL_ARENA,
            cameraPreset = cameraPreset,
            orbitYawDeg = orbitYawDeg,
            orbitPitchDeg = orbitPitchDeg,
            playerPosX = pX,
            opponentPosX = oppX,
            playerHouseRgb = playerHouse.rgb,
            playerAnim = playerAnim,
            playerAnimTimeSec = playerAnimTime,
            playerShieldAlpha = (shieldMs / 2500f).coerceIn(0f, 1f),
            playerHealGlow = healGlow,
            opponentRigType = config.opponent.rigType,
            opponentCloakRgb = config.opponent.cloakTintRgb,
            opponentTrimRgb = config.opponent.trimTintRgb,
            opponentEyeRgb = config.opponent.eyeGlowRgb,
            opponentAnim = oppAnim,
            opponentAnimTimeSec = oppAnimTime,
            opponentTelegraphRatio = (enemyTimerMs.toFloat() / config.opponent.castIntervalMs).coerceIn(0f, 1f),
            opponentStunned = stunMs > 0L,
            opponentSlowed = slowMs > 0L,
            arenaAmbientRgb = config.opponent.arenaAmbientRgb,
            activeSpellRgb = activeSpellRgb,
            projectiles = projectiles.map {
                ProjectileSnapshot(
                    id = it.id,
                    fromPlayer = it.fromPlayer,
                    spellId = it.spellId,
                    progress = it.progress,
                    arcHeight = if (it.fromPlayer) 0.45f else 0.25f
                )
            },
            flashRgb = flashRgb,
            flashIntensity = flashIntensity,
            cameraShake = cameraShake,
            cameraZoom = cameraZoom,
            introProgress = introProgress
        )
    }

    override fun onCleared() {
        tickJob?.cancel()
        super.onCleared()
    }
}
