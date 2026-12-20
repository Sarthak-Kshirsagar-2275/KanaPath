package com.kanapath.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class PiplupMood {
    HAPPY,
    CHEERING,
    ENCOURAGING,
    THINKING
}

/**
 * Custom vector Piplup-inspired blue penguin mascot drawn with Jetpack Compose Canvas.
 */
@Composable
fun PiplupMascot(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    mood: PiplupMood = PiplupMood.HAPPY,
    wingFlapOffset: Float = 0f
) {
    val headSkyBlue = Color(0xFF7AD3F6)
    val capeCobalt = Color(0xFF2A58B5)
    val torsoBlue = Color(0xFF58B9EE)
    val faceWhite = Color(0xFFFFFFFF)
    val beakYellow = Color(0xFFFFCB2F)
    val beakShadow = Color(0xFFE09F18)
    val eyeInk = Color(0xFF1A2233)
    val blushPink = Color(0xFFFF9BB3)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Feet (bright yellow webbed feet)
        drawOval(
            color = beakYellow,
            topLeft = Offset(w * 0.28f, h * 0.84f),
            size = Size(w * 0.19f, h * 0.12f)
        )
        drawOval(
            color = beakYellow,
            topLeft = Offset(w * 0.53f, h * 0.84f),
            size = Size(w * 0.19f, h * 0.12f)
        )

        // Flippers (wings raised if cheering, plus optional flap animation offset)
        val leftWingAngle = when (mood) {
            PiplupMood.CHEERING -> -42f
            PiplupMood.ENCOURAGING -> -20f
            else -> 18f
        } - wingFlapOffset
        val rightWingAngle = when (mood) {
            PiplupMood.CHEERING -> 42f
            PiplupMood.ENCOURAGING -> 20f
            else -> -18f
        } + wingFlapOffset

        rotate(degrees = leftWingAngle, pivot = Offset(w * 0.25f, h * 0.63f)) {
            drawOval(
                color = torsoBlue,
                topLeft = Offset(w * 0.10f, h * 0.56f),
                size = Size(w * 0.22f, h * 0.13f)
            )
        }
        rotate(degrees = rightWingAngle, pivot = Offset(w * 0.75f, h * 0.63f)) {
            drawOval(
                color = torsoBlue,
                topLeft = Offset(w * 0.68f, h * 0.56f),
                size = Size(w * 0.22f, h * 0.13f)
            )
        }

        // Round penguin body
        drawOval(
            color = torsoBlue,
            topLeft = Offset(w * 0.24f, h * 0.50f),
            size = Size(w * 0.52f, h * 0.40f)
        )

        // Signature cobalt royal cape collar around neck
        val capePath = Path().apply {
            moveTo(w * 0.25f, h * 0.52f)
            quadraticTo(w * 0.50f, h * 0.66f, w * 0.75f, h * 0.52f)
            lineTo(w * 0.72f, h * 0.63f)
            quadraticTo(w * 0.50f, h * 0.72f, w * 0.28f, h * 0.63f)
            close()
        }
        drawPath(path = capePath, color = capeCobalt)

        // Two signature white belly buttons
        drawCircle(
            color = faceWhite,
            radius = w * 0.045f,
            center = Offset(w * 0.42f, h * 0.72f)
        )
        drawCircle(
            color = faceWhite,
            radius = w * 0.045f,
            center = Offset(w * 0.58f, h * 0.72f)
        )

        // Large sky-blue head
        drawCircle(
            color = headSkyBlue,
            radius = w * 0.30f,
            center = Offset(w * 0.50f, h * 0.34f)
        )

        // Iconic Piplup cobalt crown with center forehead bridge
        val crownPath = Path().apply {
            moveTo(w * 0.22f, h * 0.26f)
            quadraticTo(w * 0.34f, h * 0.04f, w * 0.50f, h * 0.10f)
            quadraticTo(w * 0.66f, h * 0.04f, w * 0.78f, h * 0.26f)
            quadraticTo(w * 0.66f, h * 0.19f, w * 0.55f, h * 0.23f)
            lineTo(w * 0.50f, h * 0.35f)
            lineTo(w * 0.45f, h * 0.23f)
            quadraticTo(w * 0.34f, h * 0.19f, w * 0.22f, h * 0.26f)
            close()
        }
        drawPath(path = crownPath, color = capeCobalt)

        // Little top feather tuft
        drawOval(
            color = capeCobalt,
            topLeft = Offset(w * 0.44f, h * 0.02f),
            size = Size(w * 0.12f, h * 0.10f)
        )

        // White mask around eyes (left & right connected cheeks)
        drawOval(
            color = faceWhite,
            topLeft = Offset(w * 0.24f, h * 0.24f),
            size = Size(w * 0.25f, h * 0.28f)
        )
        drawOval(
            color = faceWhite,
            topLeft = Offset(w * 0.51f, h * 0.24f),
            size = Size(w * 0.25f, h * 0.28f)
        )
        drawOval(
            color = faceWhite,
            topLeft = Offset(w * 0.34f, h * 0.36f),
            size = Size(w * 0.32f, h * 0.19f)
        )

        // Subtle rosy cheeks
        drawCircle(
            color = blushPink.copy(alpha = 0.45f),
            radius = w * 0.045f,
            center = Offset(w * 0.30f, h * 0.43f)
        )
        drawCircle(
            color = blushPink.copy(alpha = 0.45f),
            radius = w * 0.045f,
            center = Offset(w * 0.70f, h * 0.43f)
        )

        // Eyes (expressive by mood)
        if (mood == PiplupMood.CHEERING) {
            val leftEye = Path().apply {
                moveTo(w * 0.31f, h * 0.37f)
                quadraticTo(w * 0.365f, h * 0.29f, w * 0.42f, h * 0.37f)
            }
            val rightEye = Path().apply {
                moveTo(w * 0.58f, h * 0.37f)
                quadraticTo(w * 0.635f, h * 0.29f, w * 0.69f, h * 0.37f)
            }
            val stroke = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            drawPath(leftEye, eyeInk, style = stroke)
            drawPath(rightEye, eyeInk, style = stroke)
        } else {
            // Left oval eye
            drawOval(
                color = eyeInk,
                topLeft = Offset(w * 0.32f, h * 0.30f),
                size = Size(w * 0.085f, h * 0.115f)
            )
            // Right oval eye
            drawOval(
                color = eyeInk,
                topLeft = Offset(w * 0.595f, h * 0.30f),
                size = Size(w * 0.085f, h * 0.115f)
            )
            // Sparkly white catchlights
            drawCircle(
                color = faceWhite,
                radius = w * 0.022f,
                center = Offset(w * 0.375f, h * 0.335f)
            )
            drawCircle(
                color = faceWhite,
                radius = w * 0.022f,
                center = Offset(w * 0.65f, h * 0.335f)
            )
        }

        // Cute yellow diamond beak
        val beakPath = Path().apply {
            moveTo(w * 0.50f, h * 0.37f)
            lineTo(w * 0.59f, h * 0.43f)
            lineTo(w * 0.50f, h * 0.495f)
            lineTo(w * 0.41f, h * 0.43f)
            close()
        }
        drawPath(path = beakPath, color = beakYellow)

        // Beak lower accent
        val lowerBeak = Path().apply {
            moveTo(w * 0.43f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.495f)
            lineTo(w * 0.57f, h * 0.44f)
            close()
        }
        drawPath(path = lowerBeak, color = beakShadow)
    }
}
