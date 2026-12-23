package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DuelHistoryEntity
import com.example.data.GameRepository
import com.example.data.HouseStandingEntity
import com.example.data.QuestProgressEntity
import com.example.data.SpellProgressEntity
import com.example.data.WizardProfileEntity
import com.example.domain.DialogueChoice
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.domain.OpponentDefinition
import com.example.domain.QuestChapter
import com.example.domain.SpellId
import com.example.domain.SpellState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveDuelConfig(
    val opponent: OpponentDefinition,
    val chapterIndex: Int?,
    val choiceBonusXp: Int = 0,
    val choiceBonusCoins: Int = 0,
    val choiceBonusHousePoints: Int = 0,
    val baseXpReward: Int = 55,
    val baseCoinReward: Int = 45,
    val baseHouseReward: Int = 25
)

data class AppUiState(
    val isLoading: Boolean = true,
    val profile: WizardProfileEntity? = null,
    val houseId: HouseId = HouseId.EMBERCREST,
    val standings: List<HouseStandingEntity> = emptyList(),
    val spells: List<SpellState> = emptyList(),
    val quests: List<QuestProgressEntity> = emptyList(),
    val recentDuels: List<DuelHistoryEntity> = emptyList(),
    val unlockedRelicIds: Set<String> = emptySet(),
    val playerRank: Int = 1,
    val xpToNextLevel: Int = 100
) {
    val isSorted: Boolean get() = profile?.sortingCompleted == true
    val unlockedSpellSet: Set<SpellId>
        get() = spells.filter { it.unlocked }.map { it.spellId }.toSet().ifEmpty {
            setOf(SpellId.IGNIS_BOLT, SpellId.AEGIS_WARD, SpellId.GLACIUS_LANCE, SpellId.LUMORA_MEND)
        }
}

class AppViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _activeDuel = MutableStateFlow<ActiveDuelConfig?>(null)
    val activeDuel: StateFlow<ActiveDuelConfig?> = _activeDuel

    private val _feedbackBanner = MutableStateFlow<String?>(null)
    val feedbackBanner: StateFlow<String?> = _feedbackBanner

    val uiState: StateFlow<AppUiState> = combine(
        repository.profile,
        repository.houseStandings,
        repository.spells,
        repository.quests,
        repository.recentDuels
    ) { profile, standings, spellEntities, questEntities, history ->
        val house = profile?.let { runCatching { HouseId.valueOf(it.houseId) }.getOrNull() } ?: HouseId.EMBERCREST
        val mappedSpells = SpellId.entries.map { id ->
            val entity = spellEntities.find { it.spellId == id.name }
            SpellState(
                spellId = id,
                unlocked = entity?.unlocked ?: (id.unlockChapter == 0),
                masteryLevel = entity?.masteryLevel ?: 1,
                timesCast = entity?.timesCast ?: 0,
                bestAccuracy = entity?.bestAccuracy ?: 0
            )
        }
        val rank = standings.indexOfFirst { it.houseId == house.name }.let { if (it < 0) 1 else it + 1 }
        val unlockedRelics = questEntities
            .filter { it.completed }
            .mapNotNull { q -> GameCatalog.chapters.find { it.chapterIndex == q.chapterIndex }?.unlocksRelic }
            .toSet()

        AppUiState(
            isLoading = false,
            profile = profile,
            houseId = house,
            standings = standings,
            spells = mappedSpells,
            quests = questEntities,
            recentDuels = history,
            unlockedRelicIds = unlockedRelics,
            playerRank = rank,
            xpToNextLevel = GameCatalog.xpForNextLevel(profile?.level ?: 1)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState(isLoading = true)
    )

    fun completeSorting(wizardName: String, houseId: HouseId) {
        viewModelScope.launch {
            repository.completeSorting(wizardName, houseId)
        }
    }

    fun launchQuestDuel(chapter: QuestChapter, choice: DialogueChoice?) {
        viewModelScope.launch {
            if (choice != null) {
                repository.recordQuestChoice(chapter.chapterIndex, choice.id)
            }
            _activeDuel.value = ActiveDuelConfig(
                opponent = chapter.opponent,
                chapterIndex = chapter.chapterIndex,
                choiceBonusXp = choice?.bonusXp ?: 0,
                choiceBonusCoins = choice?.bonusCoins ?: 0,
                choiceBonusHousePoints = choice?.bonusHousePoints ?: 0,
                baseXpReward = chapter.rewardXp,
                baseCoinReward = chapter.rewardCoins,
                baseHouseReward = chapter.rewardHousePoints
            )
        }
    }

    fun launchDailySkirmish() {
        val currentWins = uiState.value.profile?.duelsWon ?: 0
        val opponent = GameCatalog.skirmishOpponents[currentWins % GameCatalog.skirmishOpponents.size]
        _activeDuel.value = ActiveDuelConfig(
            opponent = opponent,
            chapterIndex = null,
            baseXpReward = 55,
            baseCoinReward = 45,
            baseHouseReward = 26
        )
    }

    fun closeDuel() {
        _activeDuel.value = null
    }

    fun saveDuelOutcome(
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
        viewModelScope.launch {
            repository.resolveDuelOutcome(
                opponentName = opponentName,
                chapterIndex = chapterIndex,
                victory = victory,
                xpReward = xpReward,
                coinReward = coinReward,
                housePointsReward = housePointsReward,
                masterfulCount = masterfulCount,
                avgAccuracy = avgAccuracy,
                maxCombo = maxCombo,
                castCounts = castCounts,
                bestAccuracies = bestAccuracies
            )
        }
    }

    fun upgradeSpell(spellId: SpellId) {
        viewModelScope.launch {
            val ok = repository.upgradeSpell(spellId)
            _feedbackBanner.value = if (ok) {
                "${spellId.displayName} ascended to a higher mastery tier!"
            } else {
                "Not enough Starcoins to upgrade ${spellId.displayName}."
            }
        }
    }

    fun recordPracticeAccuracy(spellId: SpellId, percent: Int) {
        viewModelScope.launch {
            repository.recordPracticeAccuracy(spellId, percent)
        }
    }

    fun toggleQuickCast(enabled: Boolean) {
        viewModelScope.launch {
            repository.setQuickCastEnabled(enabled)
        }
    }

    fun resetTerm() {
        viewModelScope.launch {
            _activeDuel.value = null
            repository.resetTerm()
        }
    }

    fun clearBanner() {
        _feedbackBanner.value = null
    }

    class Factory(private val repository: GameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(repository) as T
        }
    }
}
