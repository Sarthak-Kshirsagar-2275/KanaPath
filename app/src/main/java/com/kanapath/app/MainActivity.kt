package com.kanapath.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kanapath.app.data.model.Exercise
import com.kanapath.app.data.repository.JapaneseCurriculumRepository
import com.kanapath.app.ui.components.DuoButton
import com.kanapath.app.ui.components.PenguinLaunchSplash
import com.kanapath.app.ui.components.PiplupMascot
import com.kanapath.app.ui.components.PiplupMood
import com.kanapath.app.ui.screens.CharactersScreen
import com.kanapath.app.ui.screens.HomeScreen
import com.kanapath.app.ui.screens.LessonScreen
import com.kanapath.app.ui.screens.PracticeScreen
import com.kanapath.app.ui.theme.KanaPathTheme
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.viewmodel.KanaPathViewModel
import com.kanapath.app.viewmodel.LessonViewModel

enum class BottomTab(val label: String) {
    LEARN("Learn"),
    CHARACTERS("Characters"),
    PRACTICE("Practice")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            val container = (application as KanaPathApplication).appContainer
            val appViewModel: KanaPathViewModel = viewModel(
                factory = KanaPathViewModel.Factory(container)
            )
            val lessonViewModel: LessonViewModel = viewModel()
            val progress by appViewModel.progress.collectAsStateWithLifecycle()

            LaunchedEffect(progress.isDarkTheme) {
                val style = if (progress.isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            KanaPathTheme(darkTheme = progress.isDarkTheme) {
                KanaPathRootApp(
                    appViewModel = appViewModel,
                    lessonViewModel = lessonViewModel
                )
            }
        }
    }
}

@Composable
fun KanaPathRootApp(
    appViewModel: KanaPathViewModel,
    lessonViewModel: LessonViewModel
) {
    val colors = LocalPenguinColors.current
    val progress by appViewModel.progress.collectAsStateWithLifecycle()
    val isProgressLoaded by appViewModel.isProgressLoaded.collectAsStateWithLifecycle()
    val ttsAvailability by appViewModel.ttsAvailability.collectAsStateWithLifecycle()
    val statusMessage by appViewModel.statusMessage.collectAsStateWithLifecycle()
    val lessonUiState by lessonViewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(BottomTab.LEARN) }
    var inLesson by rememberSaveable { mutableStateOf(false) }
    var activeSavedLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingRefillLessonId by remember { mutableStateOf<String?>(null) }
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    // Recover gracefully if Android reclaimed the ViewModel while inLesson was true
    LaunchedEffect(inLesson, lessonUiState.queue.isEmpty()) {
        if (inLesson && lessonUiState.queue.isEmpty()) {
            val savedId = activeSavedLessonId
            val recoveredLesson = savedId?.let { JapaneseCurriculumRepository.getLessonById(it) }
            if (recoveredLesson != null) {
                lessonViewModel.startSession(
                    lessonId = recoveredLesson.id,
                    lessonTitle = recoveredLesson.title,
                    exercises = recoveredLesson.exercises,
                    xpReward = recoveredLesson.xpReward
                )
            } else {
                inLesson = false
                activeSavedLessonId = null
            }
        }
    }

    // Re-check offline Japanese voice pack when returning from Android Settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                appViewModel.audioManager.refreshVoiceAvailability()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Storage Access Framework launchers for local JSON backup & restore
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            appViewModel.exportProgress(uri, context.contentResolver)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            appViewModel.importProgress(uri, context.contentResolver)
        }
    }

    fun launchLessonSession(
        lessonId: String?,
        title: String,
        exercises: List<Exercise>,
        xpReward: Int
    ) {
        if (exercises.isEmpty()) return
        if (lessonId != null && progress.hearts <= 0) {
            pendingRefillLessonId = lessonId
            return
        }
        activeSavedLessonId = lessonId
        lessonViewModel.startSession(
            lessonId = lessonId,
            lessonTitle = title,
            exercises = exercises,
            xpReward = xpReward
        )
        inLesson = true
    }

    if (inLesson) {
        LessonScreen(
            lessonViewModel = lessonViewModel,
            hearts = progress.hearts,
            ttsAvailability = ttsAvailability,
            audioManager = appViewModel.audioManager,
            onLoseHeart = appViewModel::deductHeart,
            onRefillHearts = appViewModel::refillHearts,
            onRecordMistake = appViewModel::recordMistake,
            onClearMistake = appViewModel::clearMistake,
            onCharTraced = { glyph -> appViewModel.boostCharacterMastery(glyph, 25) },
            onExitLesson = {
                lessonViewModel.clearSession()
                activeSavedLessonId = null
                inLesson = false
            },
            onLessonComplete = { lessonId, earnedXp ->
                appViewModel.onLessonCompleted(lessonId, earnedXp)
                lessonViewModel.clearSession()
                activeSavedLessonId = null
                inLesson = false
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = colors.accessibleBlueText
                    ) {
                        NavigationBarItem(
                            selected = currentTab == BottomTab.LEARN,
                            onClick = { currentTab = BottomTab.LEARN },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = "Learn") },
                            label = { Text("Learn", fontWeight = FontWeight.ExtraBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.accessibleBlueText,
                                selectedTextColor = colors.accessibleBlueText,
                                indicatorColor = colors.selectedBackground
                            )
                        )
                        NavigationBarItem(
                            selected = currentTab == BottomTab.CHARACTERS,
                            onClick = { currentTab = BottomTab.CHARACTERS },
                            icon = { Icon(Icons.Rounded.Translate, contentDescription = "Characters") },
                            label = { Text("Characters", fontWeight = FontWeight.ExtraBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.accessibleBlueText,
                                selectedTextColor = colors.accessibleBlueText,
                                indicatorColor = colors.selectedBackground
                            )
                        )
                        NavigationBarItem(
                            selected = currentTab == BottomTab.PRACTICE,
                            onClick = { currentTab = BottomTab.PRACTICE },
                            icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = "Practice") },
                            label = { Text("Practice", fontWeight = FontWeight.ExtraBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.accessibleBlueText,
                                selectedTextColor = colors.accessibleBlueText,
                                indicatorColor = colors.selectedBackground
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (isWideScreen) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight().statusBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.background
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        NavigationRailItem(
                            selected = currentTab == BottomTab.LEARN,
                            onClick = { currentTab = BottomTab.LEARN },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = "Learn") },
                            label = { Text("Learn", fontWeight = FontWeight.ExtraBold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.accessibleBlueText,
                                selectedTextColor = colors.accessibleBlueText,
                                indicatorColor = colors.selectedBackground
                            )
                        )
                        NavigationRailItem(
                            selected = currentTab == BottomTab.CHARACTERS,
                            onClick = { currentTab = BottomTab.CHARACTERS },
                            icon = { Icon(Icons.Rounded.Translate, contentDescription = "Characters") },
                            label = { Text("Characters", fontWeight = FontWeight.ExtraBold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.accessibleBlueText,
                                selectedTextColor = colors.accessibleBlueText,
                                indicatorColor = colors.selectedBackground
                            )
                        )
                        NavigationRailItem(
                            selected = currentTab == BottomTab.PRACTICE,
                            onClick = { currentTab = BottomTab.PRACTICE },
                            icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = "Practice") },
                            label = { Text("Practice", fontWeight = FontWeight.ExtraBold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.accessibleBlueText,
                                selectedTextColor = colors.accessibleBlueText,
                                indicatorColor = colors.selectedBackground
                            )
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        BottomTab.LEARN -> HomeScreen(
                            units = appViewModel.units,
                            streak = progress.streak,
                            xp = progress.totalXp,
                            dailyXpEarned = progress.dailyXpEarned,
                            dailyXpGoal = progress.dailyXpGoal,
                            hearts = progress.hearts,
                            completedLessonIds = progress.completedLessonIds,
                            unlockedLessonId = progress.unlockedLessonId,
                            isDarkTheme = progress.isDarkTheme,
                            soundEnabled = progress.soundEnabled,
                            ttsAvailability = ttsAvailability,
                            statusMessage = statusMessage,
                            audioManager = appViewModel.audioManager,
                            onToggleTheme = appViewModel::toggleDarkTheme,
                            onToggleSound = appViewModel::toggleSoundEnabled,
                            onSetDailyXpGoal = appViewModel::setDailyXpGoal,
                            onRefillHearts = appViewModel::refillHearts,
                            onResetProgress = appViewModel::resetProgress,
                            onExportProgress = { exportLauncher.launch("kanapath-progress.json") },
                            onImportProgress = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            onClearStatusMessage = appViewModel::clearStatusMessage,
                            onStartLesson = { lesson ->
                                launchLessonSession(
                                    lessonId = lesson.id,
                                    title = lesson.title,
                                    exercises = lesson.exercises,
                                    xpReward = lesson.xpReward
                                )
                            }
                        )

                        BottomTab.CHARACTERS -> CharactersScreen(
                            charMastery = progress.charMastery,
                            audioManager = appViewModel.audioManager,
                            onBoostMastery = { glyph -> appViewModel.boostCharacterMastery(glyph, 25) },
                            onStartCharacterDrill = { scriptTab ->
                                val label = when (scriptTab) {
                                    1 -> "Katakana Practice"
                                    2 -> "Kanji Practice"
                                    else -> "Hiragana Practice"
                                }
                                launchLessonSession(
                                    lessonId = null,
                                    title = label,
                                    exercises = JapaneseCurriculumRepository.getCharacterDrillExercises(
                                        scriptTab = scriptTab,
                                        charMastery = progress.charMastery
                                    ),
                                    xpReward = 15
                                )
                            }
                        )

                        BottomTab.PRACTICE -> {
                            val dueIds = remember(progress.srsSchedule) {
                                com.kanapath.app.domain.srs.SrsScheduler.getDueIds(progress.srsSchedule)
                            }
                            PracticeScreen(
                                dueSrsCount = dueIds.size,
                                mistakeCount = progress.mistakeExerciseIds.size,
                                masteredChars = progress.charMastery.values.count { it >= 100 },
                                streak = progress.streak,
                                dailyXpEarned = progress.dailyXpEarned,
                                dailyXpGoal = progress.dailyXpGoal,
                                hearts = progress.hearts,
                                audioManager = appViewModel.audioManager,
                                onRefillHearts = appViewModel::refillHearts,
                                onStartDueSrsReview = {
                                    launchLessonSession(
                                        lessonId = null,
                                        title = "Spaced Repetition",
                                        exercises = JapaneseCurriculumRepository.getDueSrsExercises(dueIds),
                                        xpReward = 20
                                    )
                                },
                                onStartMistakesReview = {
                                    launchLessonSession(
                                        lessonId = null,
                                        title = "Mistakes Review",
                                        exercises = JapaneseCurriculumRepository.getExercisesForMistakes(progress.mistakeExerciseIds),
                                        xpReward = 15
                                    )
                                },
                                onStartMixedReview = {
                                    launchLessonSession(
                                        lessonId = null,
                                        title = "Mixed Review",
                                        exercises = JapaneseCurriculumRepository.getMixedReviewExercises(),
                                        xpReward = 20
                                    )
                                },
                                onStartListeningDrill = {
                                    launchLessonSession(
                                        lessonId = null,
                                        title = "Listening Practice",
                                        exercises = JapaneseCurriculumRepository.getListeningExercises(),
                                        xpReward = 15
                                    )
                                },
                                onStartSpeedMatch = {
                                    launchLessonSession(
                                        lessonId = null,
                                        title = "Quick Match",
                                        exercises = JapaneseCurriculumRepository.getSpeedMatchExercises(),
                                        xpReward = 20
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingRefillLessonId?.let { lessonId ->
        val lesson = JapaneseCurriculumRepository.getLessonById(lessonId)
        AlertDialog(
            onDismissRequest = { pendingRefillLessonId = null },
            title = { Text("Out of Hearts", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text("Refill your hearts or run a quick practice session before continuing \"${lesson?.title ?: "this lesson"}\".")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        appViewModel.refillHearts()
                        pendingRefillLessonId = null
                        if (lesson != null) {
                            activeSavedLessonId = lesson.id
                            lessonViewModel.startSession(
                                lessonId = lesson.id,
                                lessonTitle = lesson.title,
                                exercises = lesson.exercises,
                                xpReward = lesson.xpReward
                            )
                            inLesson = true
                        }
                    }
                ) {
                    Text("Refill & Start", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingRefillLessonId = null
                        currentTab = BottomTab.PRACTICE
                    }
                ) {
                    Text("Go to Practice")
                }
            }
        )
    }

    if (!showLaunchSplash && isProgressLoaded && !progress.hasSeenOnboarding) {
        OnboardingWelcomeDialog(
            onGetStarted = {
                appViewModel.audioManager.playTap()
                appViewModel.markOnboardingSeen()
            }
        )
    }

    AnimatedVisibility(
        visible = showLaunchSplash,
        exit = fadeOut(tween(260)) + scaleOut(targetScale = 1.06f, animationSpec = tween(260))
    ) {
        PenguinLaunchSplash(onFinished = { showLaunchSplash = false })
    }
}

@Composable
private fun OnboardingWelcomeDialog(onGetStarted: () -> Unit) {
    val colors = LocalPenguinColors.current
    Dialog(onDismissRequest = onGetStarted) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PiplupMascot(size = 84.dp, mood = PiplupMood.CHEERING)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Welcome to KanaPath!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Start reading, writing, and speaking Japanese offline in minutes a day.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.subtleText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))

            OnboardingFeatureRow(
                icon = Icons.Rounded.AutoStories,
                title = "Guided Path",
                subtitle = "Step-by-step Hiragana, phrases, and grammar tips."
            )
            Spacer(modifier = Modifier.height(10.dp))
            OnboardingFeatureRow(
                icon = Icons.Rounded.TouchApp,
                title = "Trace & Master",
                subtitle = "Practice stroke order across Hiragana, Katakana, and Kanji."
            )
            Spacer(modifier = Modifier.height(10.dp))
            OnboardingFeatureRow(
                icon = Icons.Rounded.GraphicEq,
                title = "Audio & Romaji Toggle",
                subtitle = "Hear native Japanese TTS and hide romaji when ready."
            )

            Spacer(modifier = Modifier.height(22.dp))
            DuoButton(
                text = "LET'S START",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = LocalPenguinColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.recessedBackground)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accessibleBlueText,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.subtleText)
        }
    }
}
