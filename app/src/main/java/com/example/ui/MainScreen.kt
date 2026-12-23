package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.AppDestination
import com.example.domain.GameCatalog
import com.example.domain.QuestChapter
import com.example.ui.screens.DuelArenaScreen
import com.example.ui.screens.GreatHallScreen
import com.example.ui.screens.GrimoireScreen
import com.example.ui.screens.HouseCupScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.TitleAndSortingScreen
import com.example.ui.state.AppViewModel
import com.example.ui.state.DuelViewModel
import com.example.ui.theme.AgedPewter
import com.example.ui.theme.CandleGold
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SmokedBasalt

private data class NavTab(
    val dest: AppDestination,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val appTabs = listOf(
    NavTab(AppDestination.GREAT_HALL, "Hall", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavTab(AppDestination.QUESTS, "Quests", Icons.Filled.Explore, Icons.Outlined.Explore),
    NavTab(AppDestination.GRIMOIRE, "Grimoire", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavTab(AppDestination.HOUSE_CUP, "House Cup", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents)
)

@Composable
fun AlderwyckApp(appViewModel: AppViewModel) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val activeDuel by appViewModel.activeDuel.collectAsStateWithLifecycle()
    val feedback by appViewModel.feedbackBanner.collectAsStateWithLifecycle()

    val duelViewModel: DuelViewModel = viewModel()
    var currentDest by remember { mutableStateOf(AppDestination.GREAT_HALL) }
    var selectedChapter by remember { mutableStateOf<QuestChapter?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            snackbarHostState.showSnackbar(feedback!!)
            appViewModel.clearBanner()
        }
    }

    LaunchedEffect(activeDuel) {
        val duel = activeDuel
        if (duel != null) {
            duelViewModel.startDuel(
                config = duel,
                houseId = uiState.houseId,
                playerLevel = uiState.profile?.level ?: 1,
                spells = uiState.spells,
                unlockedRelics = uiState.unlockedRelicIds,
                saveCallback = appViewModel::saveDuelOutcome
            )
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize().background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CandleGold)
        }
        return
    }

    if (!uiState.isSorted) {
        TitleAndSortingScreen(
            onSortingFinished = { name, house ->
                appViewModel.completeSorting(name, house)
                currentDest = AppDestination.GREAT_HALL
            }
        )
        return
    }

    val duelConfig = activeDuel
    if (duelConfig != null) {
        DuelArenaScreen(
            duelViewModel = duelViewModel,
            config = duelConfig,
            allowedSpells = uiState.unlockedSpellSet,
            quickCastEnabled = uiState.profile?.quickCastEnabled == true,
            onExitDuel = { appViewModel.closeDuel() },
            onRematch = {
                duelViewModel.startDuel(
                    config = duelConfig,
                    houseId = uiState.houseId,
                    playerLevel = uiState.profile?.level ?: 1,
                    spells = uiState.spells,
                    unlockedRelics = uiState.unlockedRelicIds,
                    saveCallback = appViewModel::saveDuelOutcome
                )
            }
        )
        return
    }

    // Back handler on non-home tabs returns smoothly to Great Hall
    BackHandler(enabled = currentDest != AppDestination.GREAT_HALL) {
        currentDest = AppDestination.GREAT_HALL
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ObsidianDeep,
                        contentColor = CandleGold,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        appTabs.forEach { tab ->
                            val selected = currentDest == tab.dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDest = tab.dest },
                                modifier = Modifier.testTag("nav_${tab.dest.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianDeep,
                                    selectedTextColor = CandleGoldBright,
                                    indicatorColor = CandleGold,
                                    unselectedIconColor = AgedPewter,
                                    unselectedTextColor = AgedPewter
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = ObsidianDeep,
                        contentColor = CandleGold,
                        modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        appTabs.forEach { tab ->
                            val selected = currentDest == tab.dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDest = tab.dest },
                                modifier = Modifier.testTag("nav_${tab.dest.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianDeep,
                                    selectedTextColor = CandleGoldBright,
                                    indicatorColor = CandleGold,
                                    unselectedIconColor = AgedPewter,
                                    unselectedTextColor = AgedPewter
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentDest) {
                        AppDestination.GREAT_HALL -> GreatHallScreen(
                            uiState = uiState,
                            onOpenQuest = { chIdx ->
                                selectedChapter = GameCatalog.chapters.find { it.chapterIndex == chIdx }
                                currentDest = AppDestination.QUESTS
                            },
                            onLaunchSkirmish = { appViewModel.launchDailySkirmish() },
                            onNavigate = { currentDest = it }
                        )
                        AppDestination.QUESTS -> QuestsScreen(
                            uiState = uiState,
                            selectedChapterForDialogue = selectedChapter,
                            onSelectChapter = { selectedChapter = it },
                            onStartChapterDuel = { ch, choice ->
                                appViewModel.launchQuestDuel(ch, choice)
                            }
                        )
                        AppDestination.GRIMOIRE -> GrimoireScreen(
                            uiState = uiState,
                            onUpgradeSpell = appViewModel::upgradeSpell,
                            onRecordPractice = appViewModel::recordPracticeAccuracy
                        )
                        AppDestination.HOUSE_CUP -> HouseCupScreen(
                            uiState = uiState,
                            onToggleQuickCast = appViewModel::toggleQuickCast,
                            onResetTerm = appViewModel::resetTerm
                        )
                    }
                }
            }
        }
    }
}
