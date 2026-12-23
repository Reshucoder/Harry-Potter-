package com.example.data

import androidx.room.withTransaction
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.domain.SpellId
import kotlinx.coroutines.flow.Flow
import kotlin.math.max

class GameRepository(
    private val database: AlderwyckDatabase
) {
    private val dao = database.gameDao()

    val profile: Flow<WizardProfileEntity?> = dao.observeProfile()
    val houseStandings: Flow<List<HouseStandingEntity>> = dao.observeHouseStandings()
    val spells: Flow<List<SpellProgressEntity>> = dao.observeSpells()
    val quests: Flow<List<QuestProgressEntity>> = dao.observeQuests()
    val recentDuels: Flow<List<DuelHistoryEntity>> = dao.observeRecentDuels()

    suspend fun completeSorting(wizardName: String, houseId: HouseId) {
        val cleanName = wizardName.trim().take(20).ifBlank { "Apprentice" }
        val wandLabel = GameCatalog.wandsByHouse[houseId] ?: "Blackthorn & Ember, 11\""

        database.withTransaction {
            dao.clearProfile()
            dao.clearStandings()
            dao.clearSpells()
            dao.clearQuests()
            dao.clearHistory()

            dao.upsertProfile(
                WizardProfileEntity(
                    id = 1,
                    wizardName = cleanName,
                    houseId = houseId.name,
                    wandLabel = wandLabel,
                    level = 1,
                    xp = 0,
                    starCoins = 95,
                    sortingCompleted = true
                )
            )

            // Seed lively competitive House Cup baseline with player's +25 sorting bonus
            val baseStandings = HouseId.entries.map { id ->
                val initialBase = when (id) {
                    HouseId.EMBERCREST -> 115
                    HouseId.ASTRAQUILL -> 122
                    HouseId.THORNWICK -> 128
                    HouseId.OAKHAVEN -> 110
                }
                val bonus = if (id == houseId) 25 else 0
                HouseStandingEntity(
                    houseId = id.name,
                    points = initialBase + bonus,
                    playerContribution = bonus
                )
            }
            dao.upsertHouseStandings(baseStandings)

            dao.upsertSpells(
                SpellId.entries.map { spell ->
                    SpellProgressEntity(
                        spellId = spell.name,
                        unlocked = spell.unlockChapter == 0,
                        masteryLevel = 1
                    )
                }
            )

            dao.upsertQuests(
                GameCatalog.chapters.map { ch ->
                    QuestProgressEntity(
                        chapterIndex = ch.chapterIndex,
                        unlocked = ch.chapterIndex == 1
                    )
                }
            )
        }
    }

    suspend fun recordQuestChoice(chapterIndex: Int, choiceId: String) {
        val current = dao.getQuestsOnce().find { it.chapterIndex == chapterIndex } ?: return
        if (current.selectedChoiceId == null) {
            dao.upsertQuest(current.copy(selectedChoiceId = choiceId))
        }
    }

    suspend fun setQuickCastEnabled(enabled: Boolean) {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(quickCastEnabled = enabled))
    }

    suspend fun upgradeSpell(spellId: SpellId): Boolean {
        return database.withTransaction {
            val profile = dao.getProfileOnce() ?: return@withTransaction false
            val spell = dao.getSpellsOnce().find { it.spellId == spellId.name } ?: return@withTransaction false
            if (!spell.unlocked || spell.masteryLevel >= 5) return@withTransaction false
            val cost = spellId.baseUpgradeCost * spell.masteryLevel
            if (profile.starCoins < cost) return@withTransaction false

            dao.upsertProfile(profile.copy(starCoins = profile.starCoins - cost))
            dao.upsertSpell(spell.copy(masteryLevel = spell.masteryLevel + 1))
            true
        }
    }

    suspend fun recordPracticeAccuracy(spellId: SpellId, accuracyPercent: Int) {
        val spell = dao.getSpellsOnce().find { it.spellId == spellId.name } ?: return
        if (accuracyPercent > spell.bestAccuracy) {
            dao.upsertSpell(spell.copy(bestAccuracy = accuracyPercent))
        }
    }

    suspend fun resolveDuelOutcome(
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
    ) {
        database.withTransaction {
            val profile = dao.getProfileOnce() ?: return@withTransaction
            val playerHouse = runCatching { HouseId.valueOf(profile.houseId) }.getOrDefault(HouseId.EMBERCREST)

            val earnedXp = if (victory) xpReward else (xpReward / 5).coerceAtLeast(10)
            val earnedCoins = if (victory) coinReward else 10
            val earnedHousePts = if (victory) housePointsReward else 4

            var newLevel = profile.level
            var newXp = profile.xp + earnedXp
            while (newXp >= GameCatalog.xpForNextLevel(newLevel)) {
                newXp -= GameCatalog.xpForNextLevel(newLevel)
                newLevel++
            }

            dao.upsertProfile(
                profile.copy(
                    level = newLevel,
                    xp = newXp,
                    starCoins = profile.starCoins + earnedCoins,
                    duelsWon = profile.duelsWon + if (victory) 1 else 0,
                    masterfulCasts = profile.masterfulCasts + masterfulCount,
                    longestCombo = max(profile.longestCombo, maxCombo)
                )
            )

            // Update House Cup standings with competitive rival house pacing
            val standings = dao.getHouseStandingsOnce().map { row ->
                val rowHouse = runCatching { HouseId.valueOf(row.houseId) }.getOrNull()
                if (rowHouse == playerHouse) {
                    row.copy(
                        points = row.points + earnedHousePts,
                        playerContribution = row.playerContribution + earnedHousePts
                    )
                } else {
                    val rivalTick = if (victory) {
                        ((rowHouse?.ordinal ?: 0) + maxCombo) % 14 + 8
                    } else {
                        ((rowHouse?.ordinal ?: 0) % 5) + 4
                    }
                    row.copy(points = row.points + rivalTick)
                }
            }
            dao.upsertHouseStandings(standings)

            // Update per-spell stats and unlock milestone spells
            val spellsNow = dao.getSpellsOnce().map { s ->
                val id = runCatching { SpellId.valueOf(s.spellId) }.getOrNull()
                val addCount = id?.let { castCounts[it] } ?: 0
                val bestAcc = id?.let { bestAccuracies[it] } ?: 0
                val shouldUnlock = victory && chapterIndex != null && id != null && id.unlockChapter in 1..chapterIndex
                s.copy(
                    unlocked = s.unlocked || shouldUnlock,
                    timesCast = s.timesCast + addCount,
                    bestAccuracy = max(s.bestAccuracy, bestAcc)
                )
            }
            dao.upsertSpells(spellsNow)

            // Advance chapter progression on victory
            if (victory && chapterIndex != null) {
                val grade = when {
                    avgAccuracy >= 85 -> 3
                    avgAccuracy >= 70 -> 2
                    else -> 1
                }
                val questsNow = dao.getQuestsOnce().map { q ->
                    when (q.chapterIndex) {
                        chapterIndex -> q.copy(completed = true, bestGrade = max(q.bestGrade, grade))
                        chapterIndex + 1 -> q.copy(unlocked = true)
                        else -> q
                    }
                }
                dao.upsertQuests(questsNow)
            }

            dao.insertDuelHistory(
                DuelHistoryEntity(
                    opponentName = opponentName,
                    victory = victory,
                    avgAccuracy = avgAccuracy,
                    maxCombo = maxCombo,
                    housePointsEarned = earnedHousePts
                )
            )
        }
    }

    suspend fun resetTerm() {
        database.withTransaction {
            dao.clearProfile()
            dao.clearStandings()
            dao.clearSpells()
            dao.clearQuests()
            dao.clearHistory()
        }
    }
}
