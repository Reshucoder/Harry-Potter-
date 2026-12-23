package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wizard_profile")
data class WizardProfileEntity(
    @PrimaryKey val id: Int = 1,
    val wizardName: String,
    val houseId: String,
    val wandLabel: String,
    val level: Int = 1,
    val xp: Int = 0,
    val starCoins: Int = 90,
    val duelsWon: Int = 0,
    val masterfulCasts: Int = 0,
    val longestCombo: Int = 0,
    val sortingCompleted: Boolean = true,
    val quickCastEnabled: Boolean = false
)

@Entity(tableName = "house_standings")
data class HouseStandingEntity(
    @PrimaryKey val houseId: String,
    val points: Int,
    val playerContribution: Int = 0
)

@Entity(tableName = "spell_progress")
data class SpellProgressEntity(
    @PrimaryKey val spellId: String,
    val unlocked: Boolean,
    val masteryLevel: Int = 1,
    val timesCast: Int = 0,
    val bestAccuracy: Int = 0
)

@Entity(tableName = "quest_progress")
data class QuestProgressEntity(
    @PrimaryKey val chapterIndex: Int,
    val unlocked: Boolean,
    val completed: Boolean = false,
    val selectedChoiceId: String? = null,
    val bestGrade: Int = 0
)

@Entity(tableName = "duel_history")
data class DuelHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opponentName: String,
    val victory: Boolean,
    val avgAccuracy: Int,
    val maxCombo: Int,
    val housePointsEarned: Int,
    val timestampMs: Long = System.currentTimeMillis()
)
