package com.kanapath.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.audio.TtsAvailability
import com.kanapath.app.data.model.Exercise
import com.kanapath.app.ui.components.DuoButton
import com.kanapath.app.ui.components.DuoCard3D
import com.kanapath.app.ui.components.KanaVisualBadge
import com.kanapath.app.ui.components.PiplupMascot
import com.kanapath.app.ui.components.PiplupMood
import com.kanapath.app.ui.components.TracingCanvasPad
import com.kanapath.app.ui.components.VoicePackNoticeBanner
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.CardinalRed
import com.kanapath.app.ui.theme.CardinalRedShadow
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.ui.theme.PiplupBlueShadow
import com.kanapath.app.ui.theme.PiplupCobalt
import com.kanapath.app.viewmodel.LessonEffect
import com.kanapath.app.viewmodel.LessonViewModel

@Composable
fun LessonScreen(
    lessonViewModel: LessonViewModel,
    hearts: Int,
    ttsAvailability: TtsAvailability,
    audioManager: JapaneseAudioManager,
    onLoseHeart: () -> Unit,
    onRefillHearts: () -> Unit,
    onRecordMistake: (String) -> Unit,
    onClearMistake: (String) -> Unit,
    onCharTraced: (String) -> Unit,
    onExitLesson: () -> Unit,
    onLessonComplete: (lessonId: String?, xpEarned: Int) -> Unit
) {
    val uiState by lessonViewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalPenguinColors.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var showExitConfirm by remember { mutableStateOf(false) }

    fun requestExit() {
        val hasProgress = uiState.currentIndex > 0 || uiState.mistakeCount > 0 || uiState.uniqueCompletedCount > 0
        if (uiState.isCompleted || (!uiState.isPracticeMode && hearts <= 0) || !hasProgress) {
            onExitLesson()
        } else {
            showExitConfirm = true
        }
    }

    BackHandler {
        if (uiState.isCompleted) {
            onLessonComplete(uiState.lessonId, uiState.xpReward)
        } else {
            requestExit()
        }
    }

    // Consume one-shot sound/haptic effects without replaying on rotation
    LaunchedEffect(lessonViewModel) {
        lessonViewModel.effects.collect { effect ->
            when (effect) {
                LessonEffect.PlayCorrect -> audioManager.playCorrect()
                LessonEffect.PlayWrong -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    audioManager.playWrong()
                }
                LessonEffect.PlayComplete -> audioManager.playComplete()
            }
        }
    }

    if (uiState.isCompleted) {
        LessonCompleteView(
            lessonTitle = uiState.lessonTitle,
            xpEarned = uiState.xpReward,
            accuracyPercent = uiState.accuracyPercent,
            onContinue = { onLessonComplete(uiState.lessonId, uiState.xpReward) }
        )
        return
    }

    if (!uiState.isPracticeMode && hearts <= 0) {
        OutOfHeartsView(
            onRefill = {
                audioManager.playTap()
                onRefillHearts()
            },
            onExit = onExitLesson
        )
        return
    }

    val currentItem = uiState.currentItem ?: return
    val exercise = currentItem.exercise

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progressFraction,
        animationSpec = tween(durationMillis = 360),
        label = "lesson_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()) {
            // Top Bar: Close, Progress Bar, Hearts or Practice Pill
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = ::requestExit) {
                    Icon(Icons.Rounded.Close, contentDescription = "Exit lesson", tint = colors.subtleText)
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(999.dp)),
                    color = PiplupBlue,
                    trackColor = colors.cardBorder,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (uiState.isPracticeMode) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.selectedBackground)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.FitnessCenter,
                            contentDescription = "Practice mode",
                            tint = colors.accessibleBlueText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "FREE",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.accessibleBlueText
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "Hearts", tint = colors.accessibleRedText, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = hearts.toString(), style = MaterialTheme.typography.titleMedium, color = colors.accessibleRedText)
                    }
                }
            }

            if (ttsAvailability == TtsAvailability.VOICE_PACK_MISSING || ttsAvailability == TtsAvailability.UNAVAILABLE) {
                VoicePackNoticeBanner(
                    ttsAvailability = ttsAvailability,
                    onOpenSettings = { audioManager.openVoicePackSettings(context) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                if (currentItem.isReviewRetry) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.selectedBackground)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "REVIEW",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = colors.accessibleBlueText
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = exercise.prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (
                        (exercise is Exercise.MultipleChoice && !exercise.hideOptionSubtext) ||
                        exercise is Exercise.WordBank ||
                        exercise is Exercise.DialogueReading
                    ) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (uiState.showRomaji) colors.selectedBackground else colors.recessedBackground)
                                .border(
                                    1.dp,
                                    if (uiState.showRomaji) PiplupBlue.copy(alpha = 0.5f) else colors.cardBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .semantics {
                                    role = Role.Switch
                                    stateDescription = if (uiState.showRomaji) "Romaji shown" else "Romaji hidden"
                                }
                                .clickable { lessonViewModel.toggleRomaji() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Romaji",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.showRomaji) colors.accessibleBlueText else colors.subtleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (exercise) {
                    is Exercise.AudioFlashcard -> AudioFlashcardView(
                        exercise = exercise,
                        audioManager = audioManager
                    )

                    is Exercise.GrammarTip -> GrammarTipView(
                        exercise = exercise,
                        audioManager = audioManager
                    )

                    is Exercise.MultipleChoice -> MultipleChoiceExerciseView(
                        exercise = exercise,
                        selectedOptionId = uiState.selectedChoiceId,
                        showRomaji = uiState.showRomaji,
                        locked = uiState.feedback != null,
                        audioManager = audioManager,
                        onSelectOption = lessonViewModel::selectChoice
                    )

                    is Exercise.WordBank -> WordBankExerciseView(
                        exercise = exercise,
                        placedChipIds = uiState.placedChipIds,
                        showRomaji = uiState.showRomaji,
                        locked = uiState.feedback != null,
                        audioManager = audioManager,
                        onAddChip = lessonViewModel::addWordTile,
                        onRemoveChip = lessonViewModel::removeWordTile
                    )

                    is Exercise.PairMatching -> PairMatchingExerciseView(
                        exercise = exercise,
                        matchedIds = uiState.matchedPairIds,
                        selectedLeftId = uiState.selectedLeftPairId,
                        selectedRightId = uiState.selectedRightPairId,
                        mismatchIds = uiState.mismatchPairIds,
                        audioManager = audioManager,
                        onTapLeft = { id ->
                            lessonViewModel.tapLeftPair(id, onLoseHeart, onRecordMistake)
                        },
                        onTapRight = { id ->
                            lessonViewModel.tapRightPair(id, onLoseHeart, onRecordMistake)
                        }
                    )

                    is Exercise.CharacterTracing -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PiplupBlue)
                                    .clickable { audioManager.speakJapanese(exercise.character) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${exercise.character} · ${exercise.romaji}",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        TracingCanvasPad(
                            character = exercise.character,
                            targetStrokes = exercise.strokes,
                            strokeHint = exercise.strokeHint,
                            enabled = uiState.feedback == null,
                            onStrokesChanged = { count ->
                                lessonViewModel.updateTracedStrokes(count, uiState.isTracingValid)
                            },
                            onValidationChanged = { result ->
                                lessonViewModel.updateTracedStrokes(uiState.tracedStrokes, result.isValid)
                            }
                        )
                    }

                    is Exercise.DialogueReading -> DialogueReadingView(
                        exercise = exercise,
                        selectedOptionId = uiState.selectedChoiceId,
                        showRomaji = uiState.showRomaji,
                        locked = uiState.feedback != null,
                        audioManager = audioManager,
                        onSelectOption = lessonViewModel::selectChoice
                    )
                }
            }

            // Bottom Action Button
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                val ctaLabel = when (exercise) {
                    is Exercise.AudioFlashcard, is Exercise.GrammarTip -> "GOT IT"
                    is Exercise.PairMatching -> if (uiState.canCheck) "CONTINUE" else "MATCH ALL PAIRS"
                    is Exercise.CharacterTracing -> {
                        val rem = uiState.remainingTracingStrokes
                        if (rem > 0) {
                            if (rem == 1) "DRAW 1 MORE STROKE" else "DRAW $rem MORE STROKES"
                        } else {
                            "CHECK"
                        }
                    }
                    else -> "CHECK"
                }
                DuoButton(
                    text = ctaLabel,
                    enabled = uiState.canCheck && uiState.feedback == null,
                    onClick = {
                        lessonViewModel.checkAnswer(
                            onLoseHeart = onLoseHeart,
                            onRecordMistake = onRecordMistake,
                            onClearMistake = onClearMistake,
                            onCharacterTraced = onCharTraced
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Slide-up Feedback Banner (Penguin Blue for Correct, Soft Red for Incorrect)
        AnimatedVisibility(
            visible = uiState.feedback != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val state = uiState.feedback ?: return@AnimatedVisibility
            val bannerBg = if (state.isCorrect) colors.successBannerBackground else colors.errorBannerBackground
            val buttonBg = if (state.isCorrect) PiplupBlue else CardinalRed
            val textAccent = if (state.isCorrect) colors.accessibleBlueText else colors.accessibleRedText
            val shadowColor = if (state.isCorrect) PiplupBlueShadow else CardinalRedShadow

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerBg)
            ) {
                HorizontalDivider(color = buttonBg.copy(alpha = 0.35f), thickness = 1.5.dp)
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                            contentDescription = null,
                            tint = textAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (state.isCorrect) "Nice job!" else "Correct answer:",
                            style = MaterialTheme.typography.titleLarge,
                            color = textAccent
                        )
                    }
                    if (!state.isCorrect) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.solutionMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textAccent
                        )
                        if (state.queuedForReview) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "We'll bring this back at the end of the lesson.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = textAccent.copy(alpha = 0.9f)
                            )
                        }
                    } else if (state.solutionMessage.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.solutionMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    DuoButton(
                        text = "CONTINUE",
                        containerColor = buttonBg,
                        shadowColor = shadowColor,
                        onClick = lessonViewModel::advanceToNext,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Leave this session?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Your progress in the current session will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExitLesson()
                    }
                ) {
                    Text("Leave", color = colors.accessibleRedText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Keep Going") }
            }
        )
    }
}

@Composable
private fun AudioFlashcardView(
    exercise: Exercise.AudioFlashcard,
    audioManager: JapaneseAudioManager
) {
    val colors = LocalPenguinColors.current

    LaunchedEffect(exercise.id) {
        audioManager.speakJapanese(exercise.audioText)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.cardBackground)
                .border(2.dp, PiplupBlue, RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KanaVisualBadge(key = exercise.emoji, size = 64.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = exercise.japanese,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${exercise.reading} · ${exercise.romaji}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.accessibleBlueText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = exercise.meaning,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DuoCard3D(
                    onClick = { audioManager.speakJapanese(exercise.audioText, slow = false) },
                    lipHeight = 3.dp,
                    containerColor = PiplupBlue,
                    borderColor = PiplupBlue,
                    shadowColor = PiplupBlueShadow,
                    contentColor = Color.White,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Listen", fontWeight = FontWeight.ExtraBold)
                    }
                }

                DuoCard3D(
                    onClick = { audioManager.speakJapanese(exercise.audioText, slow = true) },
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Slow", tint = colors.accessibleBlueText, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Slow", fontWeight = FontWeight.Bold, color = colors.accessibleBlueText)
                    }
                }
            }
        }

        if (!exercise.note.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.selectedBackground)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PiplupMascot(size = 44.dp, mood = PiplupMood.HAPPY)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = exercise.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun GrammarTipView(
    exercise: Exercise.GrammarTip,
    audioManager: JapaneseAudioManager
) {
    val colors = LocalPenguinColors.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.selectedBackground)
                .border(2.dp, PiplupBlue.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PiplupMascot(size = 58.dp, mood = PiplupMood.THINKING)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PiplupCobalt)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = exercise.highlightSymbol,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = exercise.headline, style = MaterialTheme.typography.titleLarge)
            }
        }

        Text(
            text = exercise.explanation,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        DuoCard3D(
            onClick = { audioManager.speakJapanese(exercise.exampleJp) },
            borderColor = PiplupBlue,
            shadowColor = PiplupBlueShadow,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PiplupBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = exercise.exampleJp, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = exercise.exampleRomaji,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PiplupBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = exercise.exampleEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.subtleText
                    )
                }
            }
        }
    }
}

@Composable
private fun MultipleChoiceExerciseView(
    exercise: Exercise.MultipleChoice,
    selectedOptionId: String?,
    showRomaji: Boolean,
    locked: Boolean,
    audioManager: JapaneseAudioManager,
    onSelectOption: (String) -> Unit
) {
    val colors = LocalPenguinColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (exercise.promptAudio != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PiplupBlue)
                    .clickable { audioManager.speakJapanese(exercise.promptAudio) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(text = "“${exercise.targetDisplay}”", style = MaterialTheme.typography.titleLarge)
    }
    Spacer(modifier = Modifier.height(18.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        exercise.options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowOptions.forEach { option ->
                    val isSelected = selectedOptionId == option.id
                    DuoCard3D(
                        onClick = {
                            if (!locked) {
                                if (exercise.hideOptionSubtext && exercise.promptAudio != null) {
                                    audioManager.playTap()
                                } else {
                                    audioManager.speakJapanese(option.furigana)
                                }
                                onSelectOption(option.id)
                            }
                        },
                        enabled = !locked,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        containerColor = if (isSelected) colors.selectedBackground else colors.cardBackground,
                        borderColor = if (isSelected) PiplupBlue else colors.cardBorder,
                        shadowColor = if (isSelected) PiplupBlueShadow else colors.cardShadow
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            KanaVisualBadge(key = option.emoji, size = 40.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = option.japanese,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            if (showRomaji && !exercise.hideOptionSubtext) {
                                Text(
                                    text = "${option.furigana} · ${option.romaji}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.subtleText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordBankExerciseView(
    exercise: Exercise.WordBank,
    placedChipIds: List<String>,
    showRomaji: Boolean,
    locked: Boolean,
    audioManager: JapaneseAudioManager,
    onAddChip: (String) -> Unit,
    onRemoveChip: (String) -> Unit
) {
    val colors = LocalPenguinColors.current
    val chipsById = remember(exercise) { exercise.bankWords.associateBy { it.id } }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (exercise.audioText != null) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PiplupBlue)
                    .clickable { audioManager.speakJapanese(exercise.audioText) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = exercise.sourceText, style = MaterialTheme.typography.titleMedium)
            if (showRomaji && !exercise.sourceSubtext.isNullOrBlank()) {
                Text(
                    text = exercise.sourceSubtext,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.subtleText
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))
    FlowRow(
        modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        placedChipIds.forEach { chipId ->
            val chip = chipsById[chipId] ?: return@forEach
            DuoCard3D(
                onClick = {
                    if (!locked) {
                        audioManager.playTap()
                        onRemoveChip(chip.id)
                    }
                },
                enabled = !locked,
                lipHeight = 3.dp,
                shape = RoundedCornerShape(12.dp),
                borderColor = PiplupBlue,
                shadowColor = PiplupBlueShadow,
                containerColor = colors.selectedBackground,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = chip.text, style = MaterialTheme.typography.titleMedium)
                    if (showRomaji && !chip.romaji.isNullOrBlank()) {
                        Text(text = chip.romaji, fontSize = 11.sp, color = colors.subtleText)
                    }
                }
            }
        }
    }
    HorizontalDivider(color = colors.cardBorder, thickness = 2.dp)
    Spacer(modifier = Modifier.height(22.dp))

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        exercise.bankWords.forEach { chip ->
            if (chip.id in placedChipIds) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.recessedBackground)
                        .border(2.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(text = chip.text, color = Color.Transparent, style = MaterialTheme.typography.titleMedium)
                }
            } else {
                DuoCard3D(
                    onClick = {
                        if (!locked) {
                            if (chip.speakText != null) {
                                audioManager.speakJapanese(chip.speakText)
                            } else {
                                audioManager.playTap()
                            }
                            onAddChip(chip.id)
                        }
                    },
                    enabled = !locked,
                    lipHeight = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = chip.text, style = MaterialTheme.typography.titleMedium)
                        if (showRomaji && !chip.romaji.isNullOrBlank()) {
                            Text(text = chip.romaji, fontSize = 11.sp, color = colors.subtleText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PairMatchingExerciseView(
    exercise: Exercise.PairMatching,
    matchedIds: Set<String>,
    selectedLeftId: String?,
    selectedRightId: String?,
    mismatchIds: Pair<String, String>?,
    audioManager: JapaneseAudioManager,
    onTapLeft: (String) -> Unit,
    onTapRight: (String) -> Unit
) {
    val colors = LocalPenguinColors.current
    val pairsById = remember(exercise) { exercise.pairs.associateBy { it.id } }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            exercise.pairs.forEach { pair ->
                val isMatched = pair.id in matchedIds
                val isSelected = selectedLeftId == pair.id
                val isWrong = mismatchIds?.first == pair.id
                DuoCard3D(
                    onClick = {
                        if (!isMatched) {
                            audioManager.speakJapanese(pair.japanese)
                            onTapLeft(pair.id)
                        }
                    },
                    enabled = !isMatched,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 64.dp).alpha(if (isMatched) 0.35f else 1f),
                    containerColor = when {
                        isWrong -> colors.errorBannerBackground
                        isSelected -> colors.selectedBackground
                        isMatched -> colors.successBannerBackground
                        else -> colors.cardBackground
                    },
                    borderColor = when {
                        isWrong -> CardinalRed
                        isSelected -> PiplupCobalt
                        isMatched -> PiplupBlue
                        else -> colors.cardBorder
                    },
                    shadowColor = when {
                        isWrong -> CardinalRedShadow
                        isSelected -> PiplupBlueShadow
                        isMatched -> PiplupBlueShadow
                        else -> colors.cardShadow
                    }
                ) {
                    Text(
                        text = pair.japanese,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            exercise.rightShuffledIds.forEach { id ->
                val pair = pairsById[id] ?: return@forEach
                val isMatched = pair.id in matchedIds
                val isSelected = selectedRightId == pair.id
                val isWrong = mismatchIds?.second == pair.id
                DuoCard3D(
                    onClick = {
                        if (!isMatched) {
                            audioManager.playTap()
                            onTapRight(pair.id)
                        }
                    },
                    enabled = !isMatched,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 64.dp).alpha(if (isMatched) 0.35f else 1f),
                    containerColor = when {
                        isWrong -> colors.errorBannerBackground
                        isSelected -> colors.selectedBackground
                        isMatched -> colors.successBannerBackground
                        else -> colors.cardBackground
                    },
                    borderColor = when {
                        isWrong -> CardinalRed
                        isSelected -> PiplupCobalt
                        isMatched -> PiplupBlue
                        else -> colors.cardBorder
                    },
                    shadowColor = when {
                        isWrong -> CardinalRedShadow
                        isSelected -> PiplupBlueShadow
                        isMatched -> PiplupBlueShadow
                        else -> colors.cardShadow
                    }
                ) {
                    Text(
                        text = pair.meaning,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogueReadingView(
    exercise: Exercise.DialogueReading,
    selectedOptionId: String?,
    showRomaji: Boolean,
    locked: Boolean,
    audioManager: JapaneseAudioManager,
    onSelectOption: (String) -> Unit
) {
    val colors = LocalPenguinColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = exercise.title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.accessibleBlueText
        )

        exercise.lines.forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.recessedBackground)
                    .border(1.5.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                    .clickable { audioManager.speakJapanese(line.reading) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PiplupBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to ${line.speaker}",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = line.speaker,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.accessibleBlueText
                    )
                    Text(text = line.japanese, style = MaterialTheme.typography.titleMedium)
                    if (showRomaji) {
                        Text(
                            text = "${line.romaji} · ${line.english}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.subtleText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(text = exercise.question, style = MaterialTheme.typography.titleLarge)

        exercise.options.forEach { option ->
            val isSelected = selectedOptionId == option.id
            DuoCard3D(
                onClick = {
                    if (!locked) {
                        audioManager.playTap()
                        onSelectOption(option.id)
                    }
                },
                enabled = !locked,
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (isSelected) colors.selectedBackground else colors.cardBackground,
                borderColor = if (isSelected) PiplupBlue else colors.cardBorder,
                shadowColor = if (isSelected) PiplupBlueShadow else colors.cardShadow
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KanaVisualBadge(key = option.emoji, size = 36.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = option.japanese, style = MaterialTheme.typography.titleMedium)
                        if (showRomaji && option.romaji.isNotBlank()) {
                            Text(
                                text = option.romaji,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.subtleText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCompleteView(
    lessonTitle: String,
    xpEarned: Int,
    accuracyPercent: Int,
    onContinue: () -> Unit
) {
    val colors = LocalPenguinColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PiplupMascot(size = 124.dp, mood = PiplupMood.CHEERING)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Lesson Complete!",
            style = MaterialTheme.typography.displayLarge,
            color = colors.accessibleBlueText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = lessonTitle,
            style = MaterialTheme.typography.titleMedium,
            color = colors.subtleText
        )
        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DuoCard3D(
                onClick = {},
                enabled = false,
                borderColor = BeakGold,
                shadowColor = BeakGold,
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "TOTAL XP", style = MaterialTheme.typography.bodyMedium, color = colors.subtleText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.accessibleGoldText, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "+$xpEarned", style = MaterialTheme.typography.titleLarge, color = colors.accessibleGoldText)
                    }
                }
            }

            DuoCard3D(
                onClick = {},
                enabled = false,
                borderColor = PiplupBlue,
                shadowColor = PiplupBlue,
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "ACCURACY", style = MaterialTheme.typography.bodyMedium, color = colors.subtleText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$accuracyPercent%",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.accessibleBlueText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
        DuoButton(
            text = "CONTINUE",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun OutOfHeartsView(
    onRefill: () -> Unit,
    onExit: () -> Unit
) {
    val colors = LocalPenguinColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PiplupMascot(size = 110.dp, mood = PiplupMood.ENCOURAGING)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Out of Hearts",
            style = MaterialTheme.typography.displayLarge,
            color = colors.accessibleRedText
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Refill your hearts to keep going with this lesson.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.subtleText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        DuoButton(
            text = "REFILL HEARTS",
            onClick = onRefill,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        DuoButton(
            text = "EXIT LESSON",
            containerColor = colors.cardBackground,
            shadowColor = colors.cardShadow,
            contentColor = colors.subtleText,
            borderColor = colors.cardBorder,
            onClick = onExit,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
