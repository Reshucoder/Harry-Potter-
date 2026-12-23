package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AppDestination
import com.example.domain.ArenaSceneState
import com.example.domain.DuelAnimState
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.domain.SceneDisplayMode
import com.example.gl3d.AlderwyckGlView
import com.example.ui.components.GothicCard
import com.example.ui.components.HouseCrestBadge
import com.example.ui.state.AppUiState
import com.example.ui.theme.AgedPewter
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CandleGold
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.HearthAmber
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.SmokedBasalt

@Composable
fun GreatHallScreen(
    uiState: AppUiState,
    onOpenQuest: (Int) -> Unit,
    onLaunchSkirmish: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    val profile = uiState.profile
    val activeChapterIndex = uiState.quests
        .firstOrNull { it.unlocked && !it.completed }?.chapterIndex
        ?: GameCatalog.chapters.last().chapterIndex
    val activeChapter = GameCatalog.chapters.find { it.chapterIndex == activeChapterIndex }
        ?: GameCatalog.chapters.first()
    val allCleared = uiState.quests.isNotEmpty() && uiState.quests.all { it.completed }

    var hallYaw by remember { mutableFloatStateOf(0f) }
    var hallPitch by remember { mutableFloatStateOf(16f) }
    val hallScene = ArenaSceneState(
        mode = SceneDisplayMode.HALL_PREVIEW,
        orbitYawDeg = hallYaw,
        orbitPitchDeg = hallPitch,
        playerHouseRgb = uiState.houseId.rgb,
        playerAnim = DuelAnimState.IDLE,
        activeSpellRgb = uiState.houseId.rgb
    )

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianDeep,
                            ObsidianBg,
                            ObsidianDeep
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Wizard Profile Banner
                GothicCard(borderColor = uiState.houseId.primaryColor.copy(alpha = 0.7f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HouseCrestBadge(houseId = uiState.houseId, size = 48.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.wizardName ?: "Apprentice",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CandleGoldBright
                                )
                                Text(
                                    text = "${uiState.houseId.displayName}  ·  Lv. ${profile?.level ?: 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AgedPewter
                                )
                            }
                            // Starcoins pill
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = ObsidianDeep.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, CandleGold.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MonetizationOn,
                                        contentDescription = "Starcoins",
                                        tint = CandleGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${profile?.starCoins ?: 0}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CandleGoldBright
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val xpProgress = ((profile?.xp ?: 0).toFloat() / uiState.xpToNextLevel.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Term Mastery",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgedPewter
                            )
                            Text(
                                text = "${profile?.xp ?: 0} / ${uiState.xpToNextLevel} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = CandleGold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CandleGold,
                            trackColor = BrassHairline.copy(alpha = 0.35f)
                        )
                    }
                }

                // Interactive 360° 3D Great Hall Window showing your live animated wizard!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("hall_3d_stage")
                ) {
                    AlderwyckGlView(
                        sceneState = hallScene,
                        modifier = Modifier.fillMaxSize(),
                        onOrbitDrag = { dx, dy ->
                            hallYaw -= dx * 0.42f
                            hallPitch = (hallPitch + dy * 0.25f).coerceIn(6f, 42f)
                        }
                    )
                    Surface(
                        color = ObsidianDeep.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "Drag to orbit your 3D wizard in the Great Hall",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentIvory.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Active Story Quest Hero Card
                GothicCard(borderColor = CandleGold.copy(alpha = 0.55f)) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    if (activeChapter.opponent.useCreaturePortrait) R.drawable.img_dark_creature
                                    else R.drawable.img_rival_duelist
                                ),
                                contentDescription = activeChapter.opponent.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(ObsidianDeep.copy(alpha = 0.15f), SmokedBasalt.copy(alpha = 0.96f))
                                        )
                                    )
                            )
                            Surface(
                                color = HearthAmber.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = if (allCleared) "CHAPTER FINALE REPLAY" else "CHAPTER ${activeChapter.chapterIndex}  ·  ${activeChapter.location.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ObsidianDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = activeChapter.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CandleGoldBright
                                )
                                Text(
                                    text = "vs. ${activeChapter.opponent.name} (${activeChapter.opponent.title})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ParchmentIvory.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = activeChapter.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AgedPewter
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onOpenQuest(activeChapter.chapterIndex) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("hall_enter_quest_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CandleGold,
                                    contentColor = ObsidianDeep
                                )
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_start_duel).uppercase(),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // Quick Actions Row: Daily Skirmish & Grimoire
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GothicCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("daily_skirmish_card")
                            .clickable { onLaunchSkirmish() },
                        borderColor = HearthAmber.copy(alpha = 0.55f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = HearthAmber,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.btn_daily_skirmish),
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentIvory
                            )
                            Text(
                                text = "3D duel · +26 House Pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgedPewter
                            )
                        }
                    }
                    GothicCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hall_grimoire_card")
                            .clickable { onNavigate(AppDestination.GRIMOIRE) },
                        borderColor = CandleGold.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = CandleGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "3D Grimoire",
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentIvory
                            )
                            Text(
                                text = "Practice & upgrade runes",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgedPewter
                            )
                        }
                    }
                }

                // Live House Cup Mini-Standings
                GothicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hall_cup_card")
                        .clickable { onNavigate(AppDestination.HOUSE_CUP) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = CandleGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "House Cup Race",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CandleGoldBright
                                )
                            }
                            Text(
                                text = "Rank #${uiState.playerRank}",
                                style = MaterialTheme.typography.labelMedium,
                                color = uiState.houseId.primaryColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val maxPts = uiState.standings.maxOfOrNull { it.points }?.coerceAtLeast(1) ?: 150
                        uiState.standings.forEach { row ->
                            val house = runCatching { HouseId.valueOf(row.houseId) }.getOrDefault(HouseId.EMBERCREST)
                            val isPlayerHouse = house == uiState.houseId
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        HouseCrestBadge(houseId = house, size = 18.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = house.displayName + if (isPlayerHouse) " (You)" else "",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isPlayerHouse) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isPlayerHouse) CandleGoldBright else ParchmentIvory
                                        )
                                    }
                                    Text(
                                        text = "${row.points} pts",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isPlayerHouse) CandleGold else AgedPewter
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (row.points.toFloat() / maxPts).coerceIn(0.08f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = house.primaryColor,
                                    trackColor = BrassHairline.copy(alpha = 0.25f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = AgedPewter,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Cast Masterful runes in duels to earn bonus points.",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgedPewter
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
