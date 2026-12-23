package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AstraquillDark
import com.example.ui.theme.AstraquillSapphire
import com.example.ui.theme.EmbercrestCrimson
import com.example.ui.theme.EmbercrestDark
import com.example.ui.theme.OakhavenDark
import com.example.ui.theme.OakhavenOchre
import com.example.ui.theme.SpellAegis
import com.example.ui.theme.SpellGlacius
import com.example.ui.theme.SpellIgnis
import com.example.ui.theme.SpellLumora
import com.example.ui.theme.SpellTempest
import com.example.ui.theme.SpellUmbra
import com.example.ui.theme.ThornwickDark
import com.example.ui.theme.ThornwickEmerald

enum class HouseId(
    val displayName: String,
    val motto: String,
    val trait: String,
    val primaryColor: Color,
    val darkColor: Color,
    val rgb: FloatArray,
    val emblemName: String
) {
    EMBERCREST(
        displayName = "Embercrest",
        motto = "Forged in bold fire, unbowed by night.",
        trait = "Valor & Audacity",
        primaryColor = EmbercrestCrimson,
        darkColor = EmbercrestDark,
        rgb = floatArrayOf(0.76f, 0.23f, 0.25f),
        emblemName = "Phoenix"
    ),
    ASTRAQUILL(
        displayName = "Astraquill",
        motto = "Where starlight reads the quiet mind.",
        trait = "Wit & Lore",
        primaryColor = AstraquillSapphire,
        darkColor = AstraquillDark,
        rgb = floatArrayOf(0.24f, 0.45f, 0.72f),
        emblemName = "Owl"
    ),
    THORNWICK(
        displayName = "Thornwick",
        motto = "Through shadow and thorn, we endure and ascend.",
        trait = "Ambition & Cunning",
        primaryColor = ThornwickEmerald,
        darkColor = ThornwickDark,
        rgb = floatArrayOf(0.18f, 0.56f, 0.40f),
        emblemName = "Wyvern"
    ),
    OAKHAVEN(
        displayName = "Oakhaven",
        motto = "Deep roots outlast the fiercest gale.",
        trait = "Loyalty & Craft",
        primaryColor = OakhavenOchre,
        darkColor = OakhavenDark,
        rgb = floatArrayOf(0.80f, 0.57f, 0.22f),
        emblemName = "Stag"
    )
}

enum class SpellId(
    val displayName: String,
    val gestureLabel: String,
    val element: String,
    val description: String,
    val color: Color,
    val rgb: FloatArray,
    val manaCost: Int,
    val basePower: Int,
    val unlockChapter: Int,
    val baseUpgradeCost: Int
) {
    IGNIS_BOLT(
        displayName = "Ignis Bolt",
        gestureLabel = "Lightning Z",
        element = "Flame",
        description = "Hurls a searing ember bolt that pierces guard.",
        color = SpellIgnis,
        rgb = floatArrayOf(1.0f, 0.48f, 0.18f),
        manaCost = 20,
        basePower = 24,
        unlockChapter = 0,
        baseUpgradeCost = 60
    ),
    AEGIS_WARD(
        displayName = "Aegis Ward",
        gestureLabel = "Circle Loop",
        element = "Ward",
        description = "Raises a golden dome. Time it right to parry & stun!",
        color = SpellAegis,
        rgb = floatArrayOf(0.95f, 0.78f, 0.36f),
        manaCost = 18,
        basePower = 30,
        unlockChapter = 0,
        baseUpgradeCost = 60
    ),
    GLACIUS_LANCE(
        displayName = "Glacius Lance",
        gestureLabel = "Down Chevron",
        element = "Frost",
        description = "Shards of winter ice that deal damage and slow casts.",
        color = SpellGlacius,
        rgb = floatArrayOf(0.36f, 0.78f, 0.92f),
        manaCost = 24,
        basePower = 20,
        unlockChapter = 0,
        baseUpgradeCost = 70
    ),
    LUMORA_MEND(
        displayName = "Lumora Mend",
        gestureLabel = "Up Caret",
        element = "Light",
        description = "Bathes the caster in restorative starlight.",
        color = SpellLumora,
        rgb = floatArrayOf(0.42f, 0.92f, 0.72f),
        manaCost = 28,
        basePower = 28,
        unlockChapter = 0,
        baseUpgradeCost = 75
    ),
    TEMPEST_ARC(
        displayName = "Tempest Arc",
        gestureLabel = "S-Wave",
        element = "Storm",
        description = "Chains crackling storm energy across the chamber.",
        color = SpellTempest,
        rgb = floatArrayOf(0.42f, 0.66f, 1.0f),
        manaCost = 34,
        basePower = 40,
        unlockChapter = 2,
        baseUpgradeCost = 100
    ),
    UMBRA_BANISH(
        displayName = "Umbra Banish",
        gestureLabel = "Diamond",
        element = "Arcane",
        description = "Unleashes an ancient star-lance finisher.",
        color = SpellUmbra,
        rgb = floatArrayOf(0.68f, 0.54f, 0.98f),
        manaCost = 44,
        basePower = 56,
        unlockChapter = 4,
        baseUpgradeCost = 130
    )
}

enum class CastQuality(val label: String, val multiplier: Float, val houseBonus: Int) {
    FIZZLE("Fizzle", 0f, 0),
    CAST("Cast", 0.90f, 1),
    POTENT("Potent", 1.18f, 2),
    MASTERFUL("Masterful!", 1.45f, 4)
}

enum class DuelAnimState {
    IDLE,
    WINDUP,
    CAST_OFFENSIVE,
    CAST_SHIELD,
    CAST_HEAL,
    HIT_RECOIL,
    STUNNED,
    PARRY_REFLECT,
    VICTORY,
    DEFEAT
}

enum class CharacterRigType {
    WIZARD,
    GARGOYLE_BOSS
}

enum class SceneDisplayMode {
    DUEL_ARENA,
    HALL_PREVIEW,
    GRIMOIRE_SHOWCASE
}

enum class CameraPreset(val label: String) {
    OVER_SHOULDER("Duel"),
    SIDE_STAGE("Side"),
    ORBIT_360("Orbit")
}

data class Point2D(val x: Float, val y: Float)

data class RecognizedSpell(
    val spellId: SpellId?,
    val score: Float,
    val quality: CastQuality
)

data class SortingOption(
    val text: String,
    val houseWeights: Map<HouseId, Int>
)

data class SortingQuestion(
    val id: Int,
    val prompt: String,
    val options: List<SortingOption>
)

data class DialogueChoice(
    val id: String,
    val text: String,
    val reaction: String,
    val bonusXp: Int,
    val bonusHousePoints: Int,
    val bonusCoins: Int
)

data class OpponentDefinition(
    val id: String,
    val name: String,
    val title: String,
    val houseId: HouseId,
    val rigType: CharacterRigType,
    val maxHp: Int,
    val attackDamage: Int,
    val castIntervalMs: Long,
    val cloakTintRgb: FloatArray,
    val trimTintRgb: FloatArray,
    val eyeGlowRgb: FloatArray,
    val arenaAmbientRgb: FloatArray,
    val signatureSpell: SpellId,
    val useCreaturePortrait: Boolean
)

data class QuestChapter(
    val chapterIndex: Int,
    val title: String,
    val location: String,
    val summary: String,
    val narrativeText: String,
    val choices: List<DialogueChoice>,
    val opponent: OpponentDefinition,
    val rewardXp: Int,
    val rewardCoins: Int,
    val rewardHousePoints: Int,
    val unlocksSpell: SpellId? = null,
    val unlocksRelic: String? = null
)

data class FloatingCallout(
    val id: Long,
    val text: String,
    val color: Color,
    val isPlayerSide: Boolean,
    val createdAtMs: Long
)

data class ProjectileSnapshot(
    val id: Long,
    val fromPlayer: Boolean,
    val spellId: SpellId,
    val progress: Float, // 0f -> 1f
    val arcHeight: Float
)

data class ArenaSceneState(
    val mode: SceneDisplayMode = SceneDisplayMode.HALL_PREVIEW,
    val cameraPreset: CameraPreset = CameraPreset.OVER_SHOULDER,
    val orbitYawDeg: Float = 0f,
    val orbitPitchDeg: Float = 14f,
    val playerPosX: Float = -1.25f,
    val opponentPosX: Float = 0f,
    val playerHouseRgb: FloatArray = HouseId.EMBERCREST.rgb,
    val playerAnim: DuelAnimState = DuelAnimState.IDLE,
    val playerAnimTimeSec: Float = 0f,
    val playerShieldAlpha: Float = 0f,
    val playerHealGlow: Float = 0f,
    val opponentRigType: CharacterRigType = CharacterRigType.WIZARD,
    val opponentCloakRgb: FloatArray = floatArrayOf(0.18f, 0.20f, 0.28f),
    val opponentTrimRgb: FloatArray = floatArrayOf(0.76f, 0.62f, 0.30f),
    val opponentEyeRgb: FloatArray = floatArrayOf(0.95f, 0.72f, 0.32f),
    val opponentAnim: DuelAnimState = DuelAnimState.IDLE,
    val opponentAnimTimeSec: Float = 0f,
    val opponentTelegraphRatio: Float = 0f,
    val opponentStunned: Boolean = false,
    val opponentSlowed: Boolean = false,
    val arenaAmbientRgb: FloatArray = floatArrayOf(0.11f, 0.09f, 0.14f),
    val activeSpellRgb: FloatArray = SpellId.IGNIS_BOLT.rgb,
    val projectiles: List<ProjectileSnapshot> = emptyList(),
    val flashRgb: FloatArray = floatArrayOf(1f, 0.6f, 0.2f),
    val flashIntensity: Float = 0f,
    val cameraShake: Float = 0f,
    val cameraZoom: Float = 0f,
    val introProgress: Float = 1f,
    val showcaseOrbitAngle: Float = 0f
)

data class SpellState(
    val spellId: SpellId,
    val unlocked: Boolean,
    val masteryLevel: Int,
    val timesCast: Int,
    val bestAccuracy: Int
) {
    val effectivePower: Int
        get() = (spellId.basePower * (1f + (masteryLevel - 1) * 0.22f)).toInt()

    val upgradeCost: Int
        get() = spellId.baseUpgradeCost * masteryLevel

    val canUpgrade: Boolean
        get() = unlocked && masteryLevel < 5
}

data class RelicItem(
    val id: String,
    val name: String,
    val description: String,
    val bonusLabel: String
)

enum class AppDestination {
    GREAT_HALL,
    QUESTS,
    GRIMOIRE,
    HOUSE_CUP
}
