package com.kanapath.app.domain.tracing

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeValidatorTest {

    @Test
    fun rejectsEmptyOrTooFewStrokes() {
        assertFalse(StrokeValidator.validate(emptyList(), targetStrokes = 1).isValid)

        val oneStroke = listOf(listOf(NormalizedPoint(0.2f, 0.5f), NormalizedPoint(0.8f, 0.5f)))
        assertFalse(StrokeValidator.validate(oneStroke, targetStrokes = 3).isValid)
    }

    @Test
    fun rejectsTinyCornerDotsAndClumpedTaps() {
        val tinyStroke = listOf(
            listOf(NormalizedPoint(0.5f, 0.5f), NormalizedPoint(0.54f, 0.52f))
        )
        assertFalse(StrokeValidator.validate(tinyStroke, targetStrokes = 1).isValid)

        val offCenterStroke = listOf(
            listOf(NormalizedPoint(0.02f, 0.05f), NormalizedPoint(0.10f, 0.35f))
        )
        assertFalse(StrokeValidator.validate(offCenterStroke, targetStrokes = 1).isValid)

        val clumpedStrokes = listOf(
            listOf(NormalizedPoint(0.45f, 0.45f), NormalizedPoint(0.55f, 0.55f)),
            listOf(NormalizedPoint(0.46f, 0.45f), NormalizedPoint(0.54f, 0.54f))
        )
        assertFalse(StrokeValidator.validate(clumpedStrokes, targetStrokes = 2).isValid)
    }

    @Test
    fun acceptsWellFormedCenteredCharacterStrokes() {
        val validThreeStroke = listOf(
            listOf(NormalizedPoint(0.25f, 0.28f), NormalizedPoint(0.75f, 0.28f)),
            listOf(NormalizedPoint(0.50f, 0.20f), NormalizedPoint(0.48f, 0.78f)),
            listOf(NormalizedPoint(0.32f, 0.52f), NormalizedPoint(0.68f, 0.68f))
        )
        assertTrue(StrokeValidator.validate(validThreeStroke, targetStrokes = 3).isValid)
    }
}
