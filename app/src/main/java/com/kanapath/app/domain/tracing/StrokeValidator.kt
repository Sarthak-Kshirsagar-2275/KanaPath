package com.kanapath.app.domain.tracing

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class NormalizedPoint(val x: Float, val y: Float)

data class StrokeValidationResult(
    val isValid: Boolean,
    val feedbackMessage: String? = null
)

/**
 * Validates drawn character strokes in normalized [0..1] canvas coordinates
 * to reject accidental taps, tiny corner scribbles, or repeated dots in one spot.
 */
object StrokeValidator {

    fun validate(
        normalizedStrokes: List<List<NormalizedPoint>>,
        targetStrokes: Int
    ): StrokeValidationResult {
        if (normalizedStrokes.isEmpty()) {
            return StrokeValidationResult(false, "Trace the character inside the guide box.")
        }
        if (normalizedStrokes.size < targetStrokes) {
            val remaining = targetStrokes - normalizedStrokes.size
            val noun = if (remaining == 1) "stroke" else "strokes"
            return StrokeValidationResult(false, "Draw $remaining more $noun.")
        }

        val validLengthStrokes = normalizedStrokes.filter { strokePathLength(it) >= 0.08f }
        if (validLengthStrokes.size < targetStrokes) {
            return StrokeValidationResult(false, "Make each stroke longer and clearer.")
        }

        val allPoints = validLengthStrokes.flatten()
        val minX = allPoints.minOf { it.x }
        val maxX = allPoints.maxOf { it.x }
        val minY = allPoints.minOf { it.y }
        val maxY = allPoints.maxOf { it.y }
        val spanX = maxX - minX
        val spanY = maxY - minY
        val diagonalSpan = hypot(spanX.toDouble(), spanY.toDouble()).toFloat()

        if (diagonalSpan < 0.24f || (spanX < 0.14f && spanY < 0.14f)) {
            return StrokeValidationResult(false, "Draw larger to fill the guide box.")
        }

        val centerX = (minX + maxX) / 2f
        val centerY = (minY + maxY) / 2f
        if (centerX !in 0.15f..0.85f || centerY !in 0.15f..0.85f) {
            return StrokeValidationResult(false, "Center your character on the crosshairs.")
        }

        if (targetStrokes >= 2) {
            val centroids = validLengthStrokes.map { pts ->
                NormalizedPoint(
                    x = pts.map { it.x }.average().toFloat(),
                    y = pts.map { it.y }.average().toFloat()
                )
            }
            val maxCentroidDist = maxPairwiseDistance(centroids)
            val totalLength = validLengthStrokes.sumOf { strokePathLength(it).toDouble() }.toFloat()
            if (maxCentroidDist < 0.07f && totalLength < 0.55f) {
                return StrokeValidationResult(false, "Spread your strokes across the character.")
            }
        }

        return StrokeValidationResult(isValid = true)
    }

    private fun strokePathLength(points: List<NormalizedPoint>): Float {
        if (points.size < 2) return 0f
        var sum = 0f
        for (i in 1 until points.size) {
            val dx = points[i].x - points[i - 1].x
            val dy = points[i].y - points[i - 1].y
            sum += hypot(dx.toDouble(), dy.toDouble()).toFloat()
        }
        return sum
    }

    private fun maxPairwiseDistance(points: List<NormalizedPoint>): Float {
        var best = 0f
        for (i in points.indices) {
            for (j in i + 1 until points.size) {
                val d = hypot(
                    (points[j].x - points[i].x).toDouble(),
                    (points[j].y - points[i].y).toDouble()
                ).toFloat()
                best = max(best, min(2f, d))
            }
        }
        return best
    }
}
