package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ArenaSceneState
import com.example.domain.DuelAnimState
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.domain.SceneDisplayMode
import com.example.gl3d.AlderwyckGlView
import com.example.ui.components.CandleEmberOverlay
import com.example.ui.components.GothicCard
import com.example.ui.components.HouseCrestBadge
import com.example.ui.theme.AgedPewter
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CandleGold
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.SmokedBasalt

private enum class OnboardingStep {
    TITLE,
    NAME_INPUT,
    QUIZ,
    REVEAL
}

@Composable
fun TitleAndSortingScreen(
    onSortingFinished: (wizardName: String, houseId: HouseId) -> Unit
) {
    var step by remember { mutableStateOf(OnboardingStep.TITLE) }
    var wizardName by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var questionIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var revealedHouse by remember { mutableStateOf(HouseId.EMBERCREST) }

    BackHandler(enabled = step != OnboardingStep.TITLE) {
        when (step) {
            OnboardingStep.NAME_INPUT -> step = OnboardingStep.TITLE
            OnboardingStep.QUIZ -> {
                if (questionIndex > 0) questionIndex-- else step = OnboardingStep.NAME_INPUT
            }
            OnboardingStep.REVEAL -> step = OnboardingStep.QUIZ
            OnboardingStep.TITLE -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        // Atmospheric Gothic backdrop matching step
        Image(
            painter = painterResource(
                id = if (step == OnboardingStep.TITLE) R.drawable.img_castle_hall else R.drawable.img_sorting_chamber
            ),
            contentDescription = stringResource(
                if (step == OnboardingStep.TITLE) R.string.cd_hall_backdrop else R.string.cd_sorting_backdrop
            ),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianDeep.copy(alpha = 0.42f),
                            ObsidianDeep.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )
        CandleEmberOverlay()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
                label = "onboarding_step"
            ) { current ->
                when (current) {
                    OnboardingStep.TITLE -> TitleSplashContent(
                        onBegin = { step = OnboardingStep.NAME_INPUT }
                    )
                    OnboardingStep.NAME_INPUT -> NameInputContent(
                        name = wizardName,
                        error = nameError,
                        onNameChange = {
                            wizardName = it
                            if (nameError != null) nameError = null
                        },
                        onBack = { step = OnboardingStep.TITLE },
                        onContinue = {
                            val trimmed = wizardName.trim()
                            if (trimmed.length < 2) {
                                nameError = "Enter at least 2 characters for the roll book."
                            } else {
                                step = OnboardingStep.QUIZ
                            }
                        }
                    )
                    OnboardingStep.QUIZ -> {
                        val q = GameCatalog.sortingQuestions[questionIndex]
                        SortingQuestionContent(
                            questionNumber = questionIndex + 1,
                            totalQuestions = GameCatalog.sortingQuestions.size,
                            prompt = q.prompt,
                            options = q.options.map { it.text },
                            onBack = {
                                if (questionIndex > 0) questionIndex-- else step = OnboardingStep.NAME_INPUT
                            },
                            onSelectOption = { optIdx ->
                                answers[q.id] = optIdx
                                if (questionIndex < GameCatalog.sortingQuestions.lastIndex) {
                                    questionIndex++
                                } else {
                                    revealedHouse = GameCatalog.computeSortedHouse(answers)
                                    step = OnboardingStep.REVEAL
                                }
                            }
                        )
                    }
                    OnboardingStep.REVEAL -> HouseRevealContent(
                        wizardName = wizardName.trim().ifBlank { "Apprentice" },
                        houseId = revealedHouse,
                        onEnterHall = {
                            onSortingFinished(wizardName.trim().ifBlank { "Apprentice" }, revealedHouse)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleSplashContent(onBegin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = CandleGold,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = CandleGoldBright,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.titleMedium,
                color = ParchmentIvory.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            GothicCard(
                backgroundColor = SmokedBasalt.copy(alpha = 0.72f),
                borderColor = CandleGold.copy(alpha = 0.35f)
            ) {
                Text(
                    text = "Native 3D Duels  ·  Draw-to-Cast Runes  ·  House Cup",
                    style = MaterialTheme.typography.labelMedium,
                    color = AgedPewter,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onBegin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("begin_term_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CandleGold,
                    contentColor = ObsidianDeep
                )
            ) {
                Text(
                    text = stringResource(R.string.btn_begin_term).uppercase(),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Saved privately on device · Offline ready",
                style = MaterialTheme.typography.labelSmall,
                color = AgedPewter.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun NameInputContent(
    name: String,
    error: String?,
    onNameChange: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    GothicCard(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp),
        borderColor = CandleGold.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("name_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.btn_back),
                        tint = CandleGold
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "The Sorting Roll",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CandleGoldBright
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Inscribe your name before the brass astrolabe weighs your spirit and chooses your house.",
                style = MaterialTheme.typography.bodyMedium,
                color = AgedPewter
            )
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 20) onNameChange(it) },
                label = { Text("Wizard Name") },
                singleLine = true,
                isError = error != null,
                supportingText = if (error != null) {
                    { Text(error, color = DangerCrimson) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CandleGold,
                    unfocusedBorderColor = BrassHairline,
                    focusedLabelColor = CandleGoldBright,
                    unfocusedLabelColor = AgedPewter,
                    focusedTextColor = ParchmentIvory,
                    unfocusedTextColor = ParchmentIvory,
                    cursorColor = CandleGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wizard_name_input")
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("name_continue_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CandleGold,
                    contentColor = ObsidianDeep
                )
            ) {
                Text(
                    text = "Proceed to Sorting",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun SortingQuestionContent(
    questionNumber: Int,
    totalQuestions: Int,
    prompt: String,
    options: List<String>,
    onBack: () -> Unit,
    onSelectOption: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GothicCard(borderColor = CandleGold.copy(alpha = 0.42f)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = CandleGold
                        )
                    }
                    Text(
                        text = "Sorting Trial $questionNumber of $totalQuestions",
                        style = MaterialTheme.typography.labelMedium,
                        color = CandleGold
                    )
                    Spacer(modifier = Modifier.width(48.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { questionNumber.toFloat() / totalQuestions },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = CandleGold,
                    trackColor = BrassHairline.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.titleLarge,
                    color = ParchmentIvory
                )
            }
        }

        options.forEachIndexed { idx, label ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sorting_option_$idx")
                    .clickable { onSelectOption(idx) },
                shape = RoundedCornerShape(12.dp),
                color = SmokedBasalt.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, BrassHairline.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CandleGold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A' + idx).toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = CandleGoldBright
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ParchmentIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun HouseRevealContent(
    wizardName: String,
    houseId: HouseId,
    onEnterHall: () -> Unit
) {
    val wandLabel = GameCatalog.wandsByHouse[houseId].orEmpty()
    val showcaseScene = remember(houseId) {
        ArenaSceneState(
            mode = SceneDisplayMode.GRIMOIRE_SHOWCASE,
            playerHouseRgb = houseId.rgb,
            playerAnim = DuelAnimState.VICTORY,
            activeSpellRgb = floatArrayOf(1.0f, 0.78f, 0.32f),
            arenaAmbientRgb = floatArrayOf(
                houseId.rgb[0] * 0.22f,
                houseId.rgb[1] * 0.22f,
                houseId.rgb[2] * 0.22f
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "THE ASTROLABE SPEAKS",
            style = MaterialTheme.typography.labelLarge,
            color = CandleGold
        )

        // Live 3D Wizard Rig dressed in the newly sorted House colors!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianDeep)
        ) {
            AlderwyckGlView(
                sceneState = showcaseScene,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                HouseCrestBadge(houseId = houseId, size = 54.dp)
            }
        }

        GothicCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = houseId.primaryColor.copy(alpha = 0.85f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = houseId.displayName.uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    color = CandleGoldBright
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = houseId.trait,
                    style = MaterialTheme.typography.labelLarge,
                    color = houseId.primaryColor
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "\"${houseId.motto}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentIvory.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BrassHairline.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ASSIGNED WAND FOR ${wizardName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AgedPewter
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = wandLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CandleGoldBright,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "+25 House Cup Points awarded to ${houseId.displayName}!",
                    style = MaterialTheme.typography.labelMedium,
                    color = CandleGold
                )
            }
        }

        Button(
            onClick = onEnterHall,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("enter_hall_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CandleGold,
                contentColor = ObsidianDeep
            )
        ) {
            Text(
                text = stringResource(R.string.btn_enter_hall).uppercase(),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
