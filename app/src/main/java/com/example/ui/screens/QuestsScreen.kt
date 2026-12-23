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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DialogueChoice
import com.example.domain.GameCatalog
import com.example.domain.QuestChapter
import com.example.ui.components.GothicCard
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
import com.example.ui.theme.SuccessEmerald

@Composable
fun QuestsScreen(
    uiState: AppUiState,
    selectedChapterForDialogue: QuestChapter?,
    onSelectChapter: (QuestChapter?) -> Unit,
    onStartChapterDuel: (QuestChapter, DialogueChoice?) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ObsidianDeep, ObsidianBg))
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Academy Chronicles",
                style = MaterialTheme.typography.headlineLarge,
                color = CandleGoldBright
            )
            Text(
                text = "Choose your approach, then duel 3D rivals & castle guardians.",
                style = MaterialTheme.typography.bodyMedium,
                color = AgedPewter
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(GameCatalog.chapters, key = { it.chapterIndex }) { chapter ->
                    val progress = uiState.quests.find { it.chapterIndex == chapter.chapterIndex }
                    val unlocked = progress?.unlocked ?: (chapter.chapterIndex == 1)
                    val completed = progress?.completed ?: false
                    val grade = progress?.bestGrade ?: 0

                    GothicCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (unlocked) 1f else 0.52f)
                            .testTag("quest_chapter_${chapter.chapterIndex}")
                            .clickable(enabled = unlocked) { onSelectChapter(chapter) },
                        borderColor = when {
                            completed -> SuccessEmerald.copy(alpha = 0.65f)
                            unlocked -> CandleGold.copy(alpha = 0.60f)
                            else -> BrassHairline.copy(alpha = 0.35f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                Image(
                                    painter = painterResource(
                                        if (chapter.opponent.useCreaturePortrait) R.drawable.img_dark_creature
                                        else R.drawable.img_rival_duelist
                                    ),
                                    contentDescription = chapter.opponent.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (!unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(ObsidianDeep.copy(alpha = 0.72f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = AgedPewter)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "CH. ${chapter.chapterIndex} · ${chapter.location.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HearthAmber
                                    )
                                    if (completed) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = SuccessEmerald,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CandleGoldBright
                                )
                                Text(
                                    text = "vs. ${chapter.opponent.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ParchmentIvory.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "+${chapter.rewardHousePoints} Pts · +${chapter.rewardCoins} Coins",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CandleGold
                                    )
                                    if (chapter.unlocksSpell != null) {
                                        Text(
                                            text = "Unlocks ${chapter.unlocksSpell.displayName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = chapter.unlocksSpell.color
                                        )
                                    }
                                }
                                if (completed && grade > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row {
                                        repeat(3) { idx ->
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = if (idx < grade) CandleGold else BrassHairline,
                                                modifier = Modifier.size(14.dp)
                                            )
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

    if (selectedChapterForDialogue != null) {
        QuestDialogueDialog(
            chapter = selectedChapterForDialogue,
            onDismiss = { onSelectChapter(null) },
            onPickChoice = { choice ->
                onSelectChapter(null)
                onStartChapterDuel(selectedChapterForDialogue, choice)
            }
        )
    }
}

@Composable
private fun QuestDialogueDialog(
    chapter: QuestChapter,
    onDismiss: () -> Unit,
    onPickChoice: (DialogueChoice) -> Unit
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHAPTER ${chapter.chapterIndex}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HearthAmber
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = CandleGoldBright
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = AgedPewter)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Image(
                        painter = painterResource(
                            if (chapter.opponent.useCreaturePortrait) R.drawable.img_dark_creature
                            else R.drawable.img_rival_duelist
                        ),
                        contentDescription = chapter.opponent.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text(
                    text = chapter.narrativeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentIvory
                )
                Text(
                    text = "Choose your stance before casting:",
                    style = MaterialTheme.typography.labelMedium,
                    color = CandleGold
                )
                chapter.choices.forEachIndexed { idx, choice ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quest_choice_$idx")
                            .clickable { onPickChoice(choice) },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianDeep.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, CandleGold.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = CandleGoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = choice.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ParchmentIvory
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+${choice.bonusHousePoints} House Pts  ·  +${choice.bonusXp} XP  ·  +${choice.bonusCoins} Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = CandleGold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
