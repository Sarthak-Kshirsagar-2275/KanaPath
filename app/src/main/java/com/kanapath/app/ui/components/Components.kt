package com.kanapath.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanapath.app.audio.TtsAvailability
import com.kanapath.app.domain.tracing.CharacterTemplates
import com.kanapath.app.domain.tracing.NormalizedPoint
import com.kanapath.app.domain.tracing.StrokeValidationResult
import com.kanapath.app.domain.tracing.StrokeValidator
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.CardinalRed
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.ui.theme.PiplupBlueShadow
import com.kanapath.app.ui.theme.PiplupCobalt
import kotlin.math.hypot

@Composable
fun DuoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = PiplupBlue,
    shadowColor: Color = PiplupBlueShadow,
    contentColor: Color = Color.White,
    borderColor: Color? = null,
    lipHeight: Dp = 4.dp,
    cornerRadius: Dp = 16.dp
) {
    val colors = LocalPenguinColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val resolvedContainer = if (enabled) containerColor else colors.disabledContainer
    val resolvedShadow = if (enabled) shadowColor else colors.disabledShadow
    val resolvedContent = if (enabled) contentColor else colors.disabledContent

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "penguin_button_press"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .semantics { role = Role.Button }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(resolvedShadow)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lipHeight)
                .offset(y = pressOffset)
                .clip(shape)
                .background(resolvedContainer)
                .then(
                    if (borderColor != null && enabled) {
                        Modifier.border(BorderStroke(2.dp, borderColor), shape)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = resolvedContent
            )
        }
    }
}

@Composable
fun DuoCard3D(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LocalPenguinColors.current.cardBackground,
    borderColor: Color = LocalPenguinColors.current.cardBorder,
    shadowColor: Color = borderColor,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    lipHeight: Dp = 4.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "penguin_card_press"
    )

    LaunchedEffect(isPressed) {
        if (isPressed && enabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(
        modifier = modifier
            .semantics { role = Role.Button }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .padding(bottom = lipHeight)
                .offset(y = pressOffset)
                .clip(shape)
                .background(containerColor)
                .border(BorderStroke(2.dp, borderColor), shape)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

/**
 * Clean, consumer-friendly notice shown when the device needs to download
 * the Japanese voice pack or lacks a system TTS engine.
 */
@Composable
fun VoicePackNoticeBanner(
    ttsAvailability: TtsAvailability,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPenguinColors.current
    val isMissingPack = ttsAvailability == TtsAvailability.VOICE_PACK_MISSING
    val message = if (isMissingPack) {
        "Download the Japanese voice pack in Settings to hear native pronunciation."
    } else {
        "Text-to-speech isn't available on this device. Install Google Speech Services to enable audio."
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.selectedBackground)
            .border(1.5.dp, PiplupBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = null,
                tint = colors.accessibleBlueText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenSettings)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.accessibleBlueText
            )
        }
    }
}

@Composable
fun TracingCanvasPad(
    character: String,
    targetStrokes: Int,
    strokeHint: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onStrokesChanged: (Int) -> Unit = {},
    onValidationChanged: (StrokeValidationResult) -> Unit = {}
) {
    val colors = LocalPenguinColors.current
    val haptic = LocalHapticFeedback.current
    val completedStrokes = remember(character) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(character) { mutableStateOf<List<Offset>>(emptyList()) }
    var showGuide by remember(character) { mutableStateOf(true) }
    var canvasSize by remember(character) { mutableStateOf(IntSize.Zero) }
    var isPreviewPlaying by remember(character) { mutableStateOf(false) }
    val previewProgress = remember(character) { Animatable(0f) }

    val validationResult = remember(completedStrokes.size, canvasSize, targetStrokes, character) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) {
            StrokeValidationResult(false)
        } else {
            val normalized = completedStrokes.map { stroke ->
                stroke.map { pt ->
                    NormalizedPoint(
                        x = (pt.x / canvasSize.width.toFloat()).coerceIn(0f, 1f),
                        y = (pt.y / canvasSize.height.toFloat()).coerceIn(0f, 1f)
                    )
                }
            }
            StrokeValidator.validate(normalized, targetStrokes, character)
        }
    }

    LaunchedEffect(validationResult) {
        onValidationChanged(validationResult)
    }

    LaunchedEffect(isPreviewPlaying, character, targetStrokes) {
        if (isPreviewPlaying) {
            previewProgress.snapTo(0f)
            previewProgress.animateTo(
                targetValue = targetStrokes.toFloat(),
                animationSpec = tween(durationMillis = (targetStrokes * 700).coerceIn(800, 3500))
            )
            isPreviewPlaying = false
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strokeHint,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.subtleText,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            val strokesDone = validationResult.isValid
            Text(
                text = "${completedStrokes.size}/$targetStrokes strokes",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (strokesDone) colors.accessibleGoldText else colors.accessibleBlueText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .onSizeChanged { canvasSize = it }
                .clip(RoundedCornerShape(24.dp))
                .background(colors.recessedBackground)
                .border(
                    width = 2.dp,
                    color = if (validationResult.isValid) BeakGold else colors.cardBorder,
                    shape = RoundedCornerShape(24.dp)
                )
                .pointerInput(character, enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            isPreviewPlaying = false
                            currentStroke = listOf(startOffset)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            currentStroke = currentStroke + change.position
                        },
                        onDragEnd = {
                            val totalLength = currentStroke.zipWithNext { a, b ->
                                hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble())
                            }.sum()
                            if (currentStroke.size >= 2 && totalLength >= 18.0) {
                                completedStrokes.add(currentStroke)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStrokesChanged(completedStrokes.size)
                            }
                            currentStroke = emptyList()
                        },
                        onDragCancel = {
                            currentStroke = emptyList()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (showGuide) {
                Text(
                    text = character,
                    fontSize = 152.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.subtleText.copy(alpha = 0.22f)
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f)
                val gridColor = colors.cardBorder

                drawLine(
                    color = gridColor,
                    start = Offset(size.width / 2f, 16f),
                    end = Offset(size.width / 2f, size.height - 16f),
                    strokeWidth = 3f,
                    pathEffect = dashEffect
                )
                drawLine(
                    color = gridColor,
                    start = Offset(16f, size.height / 2f),
                    end = Offset(size.width - 16f, size.height / 2f),
                    strokeWidth = 3f,
                    pathEffect = dashEffect
                )

                fun drawPointsPath(points: List<Offset>, color: Color) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(
                            width = 24f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                completedStrokes.forEachIndexed { idx, pts ->
                    val inkColor = if (idx == completedStrokes.lastIndex) PiplupBlue else PiplupCobalt
                    drawPointsPath(pts, inkColor)
                }
                drawPointsPath(currentStroke, PiplupBlue)

                if (isPreviewPlaying && targetStrokes > 0) {
                    val template = CharacterTemplates.getTemplate(character)
                    if (template != null && template.isNotEmpty()) {
                        val strokeIdx = previewProgress.value.toInt().coerceIn(0, template.lastIndex)
                        val t = (previewProgress.value - strokeIdx).coerceIn(0f, 1f)

                        for (completedIdx in 0 until strokeIdx) {
                            val pts = template[completedIdx].map {
                                Offset(it.x * size.width, it.y * size.height)
                            }
                            drawPointsPath(pts, BeakGold.copy(alpha = 0.4f))
                        }

                        val activeTemplate = template[strokeIdx]
                        if (activeTemplate.size >= 2) {
                            val totalSegs = activeTemplate.size - 1
                            val scaled = t * totalSegs
                            val segIdx = scaled.toInt().coerceIn(0, totalSegs - 1)
                            val segT = (scaled - segIdx).coerceIn(0f, 1f)

                            val partialOffsets = mutableListOf<Offset>()
                            for (i in 0..segIdx) {
                                val p = activeTemplate[i]
                                partialOffsets.add(Offset(p.x * size.width, p.y * size.height))
                            }
                            val p0 = activeTemplate[segIdx]
                            val p1 = activeTemplate[segIdx + 1]
                            val tip = Offset(
                                (p0.x + (p1.x - p0.x) * segT) * size.width,
                                (p0.y + (p1.y - p0.y) * segT) * size.height
                            )
                            partialOffsets.add(tip)
                            drawPointsPath(partialOffsets, BeakGold.copy(alpha = 0.7f))
                            drawCircle(
                                color = BeakGold,
                                radius = 14f,
                                center = tip
                            )
                        }
                    } else {
                        val strokeIdx = previewProgress.value.toInt().coerceIn(0, targetStrokes - 1)
                        val t = (previewProgress.value - strokeIdx).coerceIn(0f, 1f)
                        val yFrac = (0.28f + (strokeIdx.toFloat() / targetStrokes.toFloat()) * 0.44f).coerceIn(0.24f, 0.76f)
                        val startX = size.width * 0.26f
                        val endX = size.width * 0.74f
                        val curX = startX + (endX - startX) * t
                        val curY = size.height * yFrac

                        drawLine(
                            color = BeakGold.copy(alpha = 0.55f),
                            start = Offset(startX, curY),
                            end = Offset(curX, curY),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = BeakGold,
                            radius = 12f,
                            center = Offset(curX, curY)
                        )
                    }
                }
            }
        }

        if (completedStrokes.isNotEmpty() && !validationResult.isValid && validationResult.feedbackMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = validationResult.feedbackMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.accessibleRedText,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.widthIn(max = 280.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val canEditStrokes = enabled && completedStrokes.isNotEmpty()
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DuoCard3D(
                    onClick = { showGuide = !showGuide },
                    lipHeight = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (showGuide) "Hide" else "Guide",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.accessibleBlueText
                    )
                }

                DuoCard3D(
                    onClick = { isPreviewPlaying = !isPreviewPlaying },
                    lipHeight = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (isPreviewPlaying) "Stop" else "Order",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.accessibleGoldText
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DuoCard3D(
                    onClick = {
                        if (completedStrokes.isNotEmpty()) {
                            completedStrokes.removeAt(completedStrokes.lastIndex)
                            onStrokesChanged(completedStrokes.size)
                        }
                    },
                    enabled = canEditStrokes,
                    containerColor = if (canEditStrokes) colors.cardBackground else colors.recessedBackground,
                    lipHeight = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Undo",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (canEditStrokes) MaterialTheme.colorScheme.onSurface else colors.disabledContent
                    )
                }

                DuoCard3D(
                    onClick = {
                        completedStrokes.clear()
                        currentStroke = emptyList()
                        onStrokesChanged(0)
                    },
                    enabled = canEditStrokes,
                    containerColor = if (canEditStrokes) colors.cardBackground else colors.recessedBackground,
                    lipHeight = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (canEditStrokes) colors.accessibleRedText else colors.disabledContent
                    )
                }
            }
        }
    }
}
