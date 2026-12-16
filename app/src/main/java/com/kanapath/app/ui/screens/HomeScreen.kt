package com.kanapath.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.audio.TtsAvailability
import com.kanapath.app.data.model.CurriculumUnit
import com.kanapath.app.data.model.Lesson
import com.kanapath.app.data.model.LessonIconType
import com.kanapath.app.data.model.UserProgress
import com.kanapath.app.ui.components.DuoCard3D
import com.kanapath.app.ui.components.PiplupMascot
import com.kanapath.app.ui.components.PiplupMood
import com.kanapath.app.ui.components.VoicePackNoticeBanner
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.BeakGoldShadow
import com.kanapath.app.ui.theme.CardinalRed
import com.kanapath.app.ui.theme.FlameOrange
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import kotlinx.coroutines.launch
import kotlin.math.sin

enum class NodeStatus { COMPLETED, ACTIVE, LOCKED }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    units: List<CurriculumUnit>,
    streak: Int,
    xp: Int,
    dailyXpEarned: Int,
    dailyXpGoal: Int,
    hearts: Int,
    completedLessonIds: Set<String>,
    unlockedLessonId: String,
    isDarkTheme: Boolean,
    soundEnabled: Boolean,
    ttsAvailability: TtsAvailability,
    statusMessage: String?,
    audioManager: JapaneseAudioManager,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onSetDailyXpGoal: (Int) -> Unit,
    onRefillHearts: () -> Unit,
    onResetProgress: () -> Unit,
    onExportProgress: () -> Unit,
    onImportProgress: () -> Unit,
    onClearStatusMessage: () -> Unit,
    onStartLesson: (Lesson) -> Unit
) {
    val colors = LocalPenguinColors.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var guidebookUnit by remember { mutableStateOf<CurriculumUnit?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showImportConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatusMessage()
        }
    }

    val totalLessons = remember(units) { units.sumOf { it.lessons.size } }
    val allLessonsCompleted = totalLessons > 0 && completedLessonIds.size >= totalLessons

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Top Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PiplupMascot(size = 34.dp, mood = PiplupMood.HAPPY)
                    StatBadge(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = streak.toString(),
                        tint = FlameOrange,
                        label = "$streak day streak"
                    )
                    StatBadge(
                        icon = Icons.Rounded.Star,
                        value = xp.toString(),
                        tint = colors.accessibleBlueText,
                        label = "$xp total XP"
                    )
                    StatBadge(
                        icon = Icons.Rounded.Favorite,
                        value = hearts.toString(),
                        tint = colors.accessibleRedText,
                        label = "$hearts hearts",
                        onClick = if (hearts < UserProgress.MAX_HEARTS) {
                            {
                                audioManager.playTap()
                                onRefillHearts()
                                scope.launch { snackbarHostState.showSnackbar("Hearts refilled to ${UserProgress.MAX_HEARTS}!") }
                            }
                        } else null
                    )

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings and backup",
                                tint = colors.subtleText
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (isDarkTheme) "Light Appearance" else "Dark Appearance") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = null,
                                        tint = colors.accessibleBlueText
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleTheme()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (soundEnabled) "Mute Audio & SFX" else "Enable Audio & SFX") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                        contentDescription = null,
                                        tint = colors.accessibleBlueText
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleSound()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Daily XP Goal ($dailyXpGoal XP)") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Flag, contentDescription = null, tint = colors.accessibleBlueText)
                                },
                                onClick = {
                                    menuExpanded = false
                                    showGoalDialog = true
                                }
                            )
                            HorizontalDivider(color = colors.cardBorder)
                            DropdownMenuItem(
                                text = { Text("Export Progress") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Upload, contentDescription = null, tint = colors.accessibleBlueText)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onExportProgress()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Import Progress") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Download, contentDescription = null, tint = colors.accessibleBlueText)
                                },
                                onClick = {
                                    menuExpanded = false
                                    if (xp > 0 || completedLessonIds.isNotEmpty()) {
                                        showImportConfirm = true
                                    } else {
                                        onImportProgress()
                                    }
                                }
                            )
                            if (xp > 0 || completedLessonIds.isNotEmpty()) {
                                HorizontalDivider(color = colors.cardBorder)
                                DropdownMenuItem(
                                    text = { Text("Reset Progress", color = colors.accessibleRedText) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.accessibleRedText)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showResetConfirm = true
                                    }
                                )
                            }
                        }
                    }
                }

                DailyGoalBar(
                    earned = dailyXpEarned,
                    goal = dailyXpGoal,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                )
                HorizontalDivider(color = colors.cardBorder, thickness = 1.5.dp)
            }

            if (ttsAvailability == TtsAvailability.VOICE_PACK_MISSING || ttsAvailability == TtsAvailability.UNAVAILABLE) {
                VoicePackNoticeBanner(
                    ttsAvailability = ttsAvailability,
                    onOpenSettings = { audioManager.openVoicePackSettings(context) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // Winding Learning Path across all Units (centered on tablets/landscape)
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                var globalIndex = 0
                units.forEach { unit ->
                    val unitDone = unit.lessons.count { it.id in completedLessonIds }
                    item(key = "unit_header_${unit.id}") {
                        UnitHeaderBanner(
                            unit = unit,
                            completedCount = unitDone,
                            totalCount = unit.lessons.size,
                            onOpenGuidebook = {
                                audioManager.playTap()
                                guidebookUnit = unit
                            }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                    }

                    itemsIndexed(unit.lessons, key = { _, lesson -> lesson.id }) { idxInUnit, lesson ->
                        val currentGlobalIdx = globalIndex
                        val offsetDp = (sin(currentGlobalIdx * 0.95) * 48.0).dp
                        val nextOffsetDp = if (idxInUnit < unit.lessons.lastIndex) {
                            (sin((currentGlobalIdx + 1) * 0.95) * 48.0).dp
                        } else null
                        globalIndex++

                        val status = when {
                            lesson.id in completedLessonIds -> NodeStatus.COMPLETED
                            lesson.id == unlockedLessonId -> NodeStatus.ACTIVE
                            else -> NodeStatus.LOCKED
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Friendly Piplup mascot standing alongside the middle lesson of each unit
                                if (idxInUnit == 1) {
                                    val mascotOnLeft = offsetDp.value >= 0f
                                    PiplupMascot(
                                        size = 64.dp,
                                        mood = if (status == NodeStatus.COMPLETED) PiplupMood.CHEERING else PiplupMood.HAPPY,
                                        modifier = Modifier
                                            .align(if (mascotOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                                            .padding(horizontal = 8.dp)
                                    )
                                }

                                WindingPathNode(
                                    lesson = lesson,
                                    status = status,
                                    activeColor = unit.bannerColor,
                                    activeShadow = unit.shadowColor,
                                    modifier = Modifier.offset(x = offsetDp),
                                    onClick = {
                                        if (status == NodeStatus.LOCKED) {
                                            audioManager.playWrong()
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Complete the previous lesson to unlock ${lesson.title}.")
                                            }
                                        } else {
                                            audioManager.playTap()
                                            onStartLesson(lesson)
                                        }
                                    }
                                )
                            }

                            if (nextOffsetDp != null) {
                                PathConnector(
                                    startOffset = offsetDp,
                                    endOffset = nextOffsetDp,
                                    color = if (status == NodeStatus.COMPLETED) unit.bannerColor.copy(alpha = 0.7f) else colors.cardBorder
                                )
                            }
                        }
                    }

                    item(key = "unit_spacer_${unit.id}") { Spacer(modifier = Modifier.height(22.dp)) }
                }

                if (allLessonsCompleted) {
                    item(key = "course_complete_card") {
                        DuoCard3D(
                            onClick = {},
                            enabled = false,
                            borderColor = BeakGold,
                            shadowColor = BeakGoldShadow,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PiplupMascot(size = 56.dp, mood = PiplupMood.CHEERING)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "All Units Complete!",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.accessibleGoldText
                                    )
                                    Text(
                                        text = "Replay any gold node or sharpen your skills in Characters & Practice.",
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
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
        )
    }

    guidebookUnit?.let { unit ->
        UnitGuidebookModalSheet(
            unit = unit,
            audioManager = audioManager,
            onDismiss = { guidebookUnit = null }
        )
    }

    if (showGoalDialog) {
        val options = listOf(
            20 to "Casual (20 XP / day)",
            50 to "Regular (50 XP / day)",
            100 to "Intense (100 XP / day)"
        )
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("Daily XP Goal", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { (goal, label) ->
                        val selected = dailyXpGoal == goal
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) colors.selectedBackground else colors.recessedBackground)
                                .border(
                                    1.5.dp,
                                    if (selected) PiplupBlue else colors.cardBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSetDailyXpGoal(goal)
                                    showGoalDialog = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (selected) colors.accessibleBlueText else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accessibleBlueText)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("Close") }
            }
        )
    }

    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            title = { Text("Import Progress?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Importing a backup file will replace your current XP, streak, and lesson progress.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showImportConfirm = false
                        onImportProgress()
                    }
                ) {
                    Text("Choose File", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Progress?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("This clears your completed lessons, XP, streak, and character mastery on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    }
                ) {
                    Text("Reset", color = colors.accessibleRedText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DailyGoalBar(
    earned: Int,
    goal: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalPenguinColors.current
    val safeGoal = goal.coerceAtLeast(1)
    val fraction = (earned.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val goalMet = earned >= safeGoal

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (goalMet) "Daily goal met!" else "Daily goal",
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (goalMet) colors.accessibleGoldText else colors.subtleText
        )
        Spacer(modifier = Modifier.width(10.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(999.dp)),
            color = if (goalMet) BeakGold else PiplupBlue,
            trackColor = colors.cardBorder,
            strokeCap = StrokeCap.Round
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$earned / $safeGoal XP",
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (goalMet) colors.accessibleGoldText else colors.accessibleBlueText
        )
    }
}

@Composable
private fun PathConnector(
    startOffset: Dp,
    endOffset: Dp,
    color: Color
) {
    Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
        val centerX = size.width / 2f
        val startX = centerX + startOffset.toPx()
        val endX = centerX + endOffset.toPx()
        val midY = size.height / 2f
        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(startX, midY, endX, midY, endX, size.height)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        )
    }
}

@Composable
private fun StatBadge(
    icon: ImageVector,
    value: String,
    tint: Color,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .semantics { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = tint)
    }
}

@Composable
private fun UnitHeaderBanner(
    unit: CurriculumUnit,
    completedCount: Int,
    totalCount: Int,
    onOpenGuidebook: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(unit.shadowColor)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(unit.bannerColor)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${unit.unitLabel.uppercase()} · $completedCount/$totalCount",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = unit.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = unit.jpSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(unit.shadowColor.copy(alpha = 0.7f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .semantics { role = Role.Button }
                    .clickable(onClick = onOpenGuidebook)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AutoStories, contentDescription = "Guidebook", tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "GUIDE", style = MaterialTheme.typography.labelLarge, fontSize = 12.sp, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitGuidebookModalSheet(
    unit: CurriculumUnit,
    audioManager: JapaneseAudioManager,
    onDismiss: () -> Unit
) {
    val colors = LocalPenguinColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PiplupMascot(size = 48.dp, mood = PiplupMood.THINKING)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${unit.unitLabel} Guidebook",
                            style = MaterialTheme.typography.bodyMedium,
                            color = unit.bannerColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(text = unit.title, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Grammar Tips", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(unit.tips) { _, tip ->
                DuoCard3D(
                    onClick = { audioManager.speakJapanese(tip.exampleJp) },
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = tip.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = tip.explanation, style = MaterialTheme.typography.bodyMedium, color = colors.subtleText)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = colors.accessibleBlueText, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = tip.exampleJp, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "${tip.exampleRomaji} · ${tip.exampleEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.subtleText
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Key Phrases", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(unit.phrases) { _, phrase ->
                DuoCard3D(
                    onClick = { audioManager.speakJapanese(phrase.japanese) },
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = phrase.japanese, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${phrase.romaji} · ${phrase.english}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.subtleText
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = colors.accessibleBlueText)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun WindingPathNode(
    lesson: Lesson,
    status: NodeStatus,
    activeColor: Color,
    activeShadow: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalPenguinColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val faceColor = when (status) {
        NodeStatus.COMPLETED -> BeakGold
        NodeStatus.ACTIVE -> activeColor
        NodeStatus.LOCKED -> colors.disabledContainer
    }
    val shadowColor = when (status) {
        NodeStatus.COMPLETED -> BeakGoldShadow
        NodeStatus.ACTIVE -> activeShadow
        NodeStatus.LOCKED -> colors.disabledShadow
    }
    val iconTint = if (status == NodeStatus.LOCKED) colors.disabledContent else Color.White

    val pulseScale: Float
    val pulseAlpha: Float
    if (status == NodeStatus.ACTIVE) {
        val infiniteTransition = rememberInfiniteTransition(label = "node_pulse")
        pulseScale = infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.24f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "pulse_scale"
        ).value
        pulseAlpha = infiniteTransition.animateFloat(
            initialValue = 0.65f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "pulse_alpha"
        ).value
    } else {
        pulseScale = 1f
        pulseAlpha = 0f
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (status == NodeStatus.ACTIVE) {
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cardBackground)
                    .border(2.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(text = "START", style = MaterialTheme.typography.labelLarge, color = activeColor)
            }
        }

        Box(
            modifier = Modifier
                .size(96.dp)
                .semantics { role = Role.Button }
                .clickable(interactionSource = interactionSource, indication = null) {
                    if (status != NodeStatus.LOCKED) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            if (status == NodeStatus.ACTIVE) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .scale(pulseScale)
                        .border(4.dp, activeColor.copy(alpha = pulseAlpha), CircleShape)
                )
            }
            Box(modifier = Modifier.size(72.dp).offset(y = 6.dp).clip(CircleShape).background(shadowColor))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = if (isPressed) 5.dp else 0.dp)
                    .clip(CircleShape)
                    .background(faceColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (status) {
                        NodeStatus.COMPLETED -> Icons.Rounded.Check
                        NodeStatus.LOCKED -> Icons.Rounded.Lock
                        NodeStatus.ACTIVE -> lessonIconVector(lesson.iconType)
                    },
                    contentDescription = lesson.title,
                    tint = iconTint,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = lesson.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (status == NodeStatus.LOCKED) colors.subtleText else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

private fun lessonIconVector(type: LessonIconType): ImageVector = when (type) {
    LessonIconType.STAR -> Icons.Rounded.Star
    LessonIconType.BOOK -> Icons.Rounded.AutoStories
    LessonIconType.HEADPHONES -> Icons.Rounded.Headphones
    LessonIconType.TROPHY -> Icons.Rounded.EmojiEvents
    LessonIconType.RESTAURANT -> Icons.Rounded.Restaurant
    LessonIconType.PERSON -> Icons.Rounded.Person
}
