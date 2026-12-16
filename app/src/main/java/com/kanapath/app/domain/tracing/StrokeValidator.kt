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
 * Validates drawn character strokes in normalized [0..1] canvas coordinates:
 * 1. Rejects empty, incomplete, tiny, or off-center strokes.
 * 2. When a character template exists in [CharacterTemplates], compares each stroke's
 *    resampled polyline shape, position, and direction against the template.
 */
object StrokeValidator {

    private const val RESAMPLE_POINTS = 16
    private const val MAX_MEAN_STROKE_DISTANCE = 0.18f
    private const val MAX_ENDPOINT_DISTANCE = 0.28f

    fun validate(
        normalizedStrokes: List<List<NormalizedPoint>>,
        targetStrokes: Int,
        character: String = ""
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

        val template = if (character.isNotBlank()) CharacterTemplates.getTemplate(character) else null
        if (template != null) {
            if (normalizedStrokes.size > template.size) {
                return StrokeValidationResult(
                    false,
                    "Too many strokes (${normalizedStrokes.size}/${template.size}). Tap Undo or Clear."
                )
            }
            for (i in template.indices) {
                val userStroke = normalizedStrokes.getOrNull(i) ?: return StrokeValidationResult(
                    false,
                    "Draw stroke ${i + 1}."
                )
                val expectedStroke = template[i]
                val resampledUser = resample(userStroke, RESAMPLE_POINTS)
                val resampledTemplate = resample(expectedStroke, RESAMPLE_POINTS)

                val meanDist = meanPointDistance(resampledUser, resampledTemplate)
                val startDist = pointDistance(resampledUser.first(), resampledTemplate.first())
                val endDist = pointDistance(resampledUser.last(), resampledTemplate.last())

                if (meanDist > MAX_MEAN_STROKE_DISTANCE ||
                    startDist > MAX_ENDPOINT_DISTANCE ||
                    endDist > MAX_ENDPOINT_DISTANCE
                ) {
                    return StrokeValidationResult(
                        false,
                        "Stroke ${i + 1} doesn't match the guide — tap Order to preview."
                    )
                }
            }
        }

        return StrokeValidationResult(isValid = true)
    }

    internal fun resample(points: List<NormalizedPoint>, targetCount: Int): List<NormalizedPoint> {
        if (points.size <= 1 || targetCount <= 1) return points
        val totalLen = strokePathLength(points)
        if (totalLen <= 1e-5f) return List(targetCount) { points.first() }

        val step = totalLen / (targetCount - 1)
        val result = ArrayList<NormalizedPoint>(targetCount)
        result.add(points.first())

        var accumulated = 0f
        var prev = points.first()
        var idx = 1
        while (idx < points.size) {
            val cur = points[idx]
            val segLen = pointDistance(prev, cur)
            if (accumulated + segLen >= step) {
                val t = ((step - accumulated) / segLen).coerceIn(0f, 1f)
                val nx = prev.x + t * (cur.x - prev.x)
                val ny = prev.y + t * (cur.y - prev.y)
                val interp = NormalizedPoint(nx, ny)
                result.add(interp)
                prev = interp
                accumulated = 0f
            } else {
                accumulated += segLen
                prev = cur
                idx++
            }
        }
        while (result.size < targetCount) {
            result.add(points.last())
        }
        return result.take(targetCount)
    }

    private fun meanPointDistance(a: List<NormalizedPoint>, b: List<NormalizedPoint>): Float {
        val count = min(a.size, b.size)
        if (count == 0) return Float.MAX_VALUE
        var sum = 0f
        for (i in 0 until count) {
            sum += pointDistance(a[i], b[i])
        }
        return sum / count
    }

    private fun pointDistance(a: NormalizedPoint, b: NormalizedPoint): Float =
        hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()

    private fun strokePathLength(points: List<NormalizedPoint>): Float {
        if (points.size < 2) return 0f
        var sum = 0f
        for (i in 1 until points.size) {
            sum += pointDistance(points[i - 1], points[i])
        }
        return sum
    }

    private fun maxPairwiseDistance(points: List<NormalizedPoint>): Float {
        var best = 0f
        for (i in points.indices) {
            for (j in i + 1 until points.size) {
                val d = pointDistance(points[i], points[j])
                best = max(best, min(2f, d))
            }
        }
        return best
    }
}
