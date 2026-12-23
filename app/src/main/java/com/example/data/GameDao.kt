package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM wizard_profile WHERE id = 1")
    fun observeProfile(): Flow<WizardProfileEntity?>

    @Query("SELECT * FROM wizard_profile WHERE id = 1")
    suspend fun getProfileOnce(): WizardProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: WizardProfileEntity)

    @Query("SELECT * FROM house_standings ORDER BY points DESC")
    fun observeHouseStandings(): Flow<List<HouseStandingEntity>>

    @Query("SELECT * FROM house_standings")
    suspend fun getHouseStandingsOnce(): List<HouseStandingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHouseStandings(standings: List<HouseStandingEntity>)

    @Query("SELECT * FROM spell_progress")
    fun observeSpells(): Flow<List<SpellProgressEntity>>

    @Query("SELECT * FROM spell_progress")
    suspend fun getSpellsOnce(): List<SpellProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpell(spell: SpellProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpells(spells: List<SpellProgressEntity>)

    @Query("SELECT * FROM quest_progress ORDER BY chapterIndex ASC")
    fun observeQuests(): Flow<List<QuestProgressEntity>>

    @Query("SELECT * FROM quest_progress ORDER BY chapterIndex ASC")
    suspend fun getQuestsOnce(): List<QuestProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuest(quest: QuestProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuests(quests: List<QuestProgressEntity>)

    @Query("SELECT * FROM duel_history ORDER BY timestampMs DESC LIMIT 20")
    fun observeRecentDuels(): Flow<List<DuelHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuelHistory(entry: DuelHistoryEntity)

    @Query("DELETE FROM wizard_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM house_standings")
    suspend fun clearStandings()

    @Query("DELETE FROM spell_progress")
    suspend fun clearSpells()

    @Query("DELETE FROM quest_progress")
    suspend fun clearQuests()

    @Query("DELETE FROM duel_history")
    suspend fun clearHistory()
}
