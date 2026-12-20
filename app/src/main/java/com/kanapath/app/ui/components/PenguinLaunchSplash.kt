package com.kanapath.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.PiplupBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Branded launch animation featuring Piplup bouncing, waddling, and flapping
 * its flippers before smoothly revealing the main app.
 */
@Composable
fun PenguinLaunchSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mascotScale = remember { Animatable(0.35f) }
    val mascotOffsetY = remember { Animatable(32f) }
    val mascotTilt = remember { Animatable(0f) }
    val wingFlap = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val sparkleProgress = remember { Animatable(0f) }
    var isCheering by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // 1. Springy pop-in & hop
        launch {
            mascotScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            mascotOffsetY.animateTo(-14f, tween(220, easing = FastOutSlowInEasing))
            mascotOffsetY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }

        // 2. Cute waddle & double flipper flap
        launch {
            delay(160)
            isCheering = true
            mascotTilt.animateTo(-9f, tween(110))
            mascotTilt.animateTo(9f, tween(130))
            mascotTilt.animateTo(-5f, tween(110))
            mascotTilt.animateTo(0f, tween(100))
        }
        launch {
            delay(140)
            repeat(2) {
                wingFlap.animateTo(34f, tween(110))
                wingFlap.animateTo(0f, tween(110))
            }
        }
        launch {
            delay(200)
            sparkleProgress.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        }

        // 3. Wordmark fade-in
        launch {
            delay(240)
            titleAlpha.animateTo(1f, tween(280))
        }

        // 4. Hold briefly, then dismiss
        delay(1220)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PiplupBlue)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                // Floating sparkles around the penguin
                val sp = sparkleProgress.value
                if (sp > 0.01f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val alpha = (1f - (sp - 0.5f).coerceAtLeast(0f) * 2f).coerceIn(0f, 1f)
                        val spread = sp * 22.dp.toPx()
                        val dots = listOf(
                            Offset(size.width * 0.22f - spread * 0.4f, size.height * 0.25f - spread * 0.5f),
                            Offset(size.width * 0.78f + spread * 0.4f, size.height * 0.22f - spread * 0.4f),
                            Offset(size.width * 0.16f - spread * 0.5f, size.height * 0.62f),
                            Offset(size.width * 0.84f + spread * 0.5f, size.height * 0.60f)
                        )
                        dots.forEachIndexed { idx, center ->
                            drawCircle(
                                color = (if (idx % 2 == 0) BeakGold else Color.White).copy(alpha = alpha),
                                radius = (if (idx % 2 == 0) 6.dp else 4.5.dp).toPx(),
                                center = center
                            )
                        }
                    }
                }

                // Ground shadow that shrinks when the penguin hops
                val shadowScale = (1f - (-mascotOffsetY.value / 40f).coerceIn(0f, 0.35f)) * mascotScale.value
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-12).dp)
                        .width(84.dp)
                        .height(14.dp)
                        .scale(shadowScale)
                ) {
                    drawOval(color = Color.Black.copy(alpha = 0.18f))
                }

                PiplupMascot(
                    size = 132.dp,
                    mood = if (isCheering) PiplupMood.CHEERING else PiplupMood.HAPPY,
                    wingFlapOffset = wingFlap.value,
                    modifier = Modifier
                        .offset(y = mascotOffsetY.value.dp)
                        .graphicsLayer {
                            scaleX = mascotScale.value
                            scaleY = mascotScale.value
                            rotationZ = mascotTilt.value
                        }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(titleAlpha.value)
            ) {
                Text(
                    text = "KanaPath",
                    style = MaterialTheme.typography.displayLarge,
                    fontSize = 34.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "かなパス",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}
