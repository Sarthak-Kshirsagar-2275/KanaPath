package com.kanapath.app.domain.tracing

import com.kanapath.app.data.curriculum.CharacterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeValidatorTest {

    @Test
    fun allCatalogCharactersHaveMatchingStrokeCountTemplates() {
        val allItems = CharacterCatalog.hiraganaItems +
            CharacterCatalog.katakanaItems +
            CharacterCatalog.starterKanjiItems

        allItems.forEach { item ->
            val template = CharacterTemplates.getTemplate(item.glyph)
            assertNotNull("Missing template for ${item.glyph}", template)
            assertEquals("Stroke count mismatch for ${item.glyph}", item.strokes, template!!.size)
        }
    }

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
    fun rejectsWrongShapeForHiraganaA() {
        // Reproduces the exact invalid 3-line scribble from screenshot (top bar, right slash, bottom bar)
        val wrongA = listOf(
            listOf(NormalizedPoint(0.30f, 0.33f), NormalizedPoint(0.68f, 0.29f)),
            listOf(NormalizedPoint(0.76f, 0.42f), NormalizedPoint(0.38f, 0.82f)),
            listOf(NormalizedPoint(0.20f, 0.62f), NormalizedPoint(0.82f, 0.68f))
        )
        val result = StrokeValidator.validate(wrongA, targetStrokes = 3, character = "あ")
        assertFalse("Wrong lines for あ must be rejected", result.isValid)
        assertNotNull(result.feedbackMessage)
    }

    @Test
    fun acceptsValidHandTracedHiraganaA() {
        val goodA = listOf(
            listOf(NormalizedPoint(0.30f, 0.31f), NormalizedPoint(0.70f, 0.30f)),
            listOf(
                NormalizedPoint(0.49f, 0.20f),
                NormalizedPoint(0.47f, 0.51f),
                NormalizedPoint(0.49f, 0.78f)
            ),
            listOf(
                NormalizedPoint(0.62f, 0.45f),
                NormalizedPoint(0.40f, 0.67f),
                NormalizedPoint(0.29f, 0.71f),
                NormalizedPoint(0.36f, 0.53f),
                NormalizedPoint(0.59f, 0.49f),
                NormalizedPoint(0.73f, 0.64f),
                NormalizedPoint(0.59f, 0.79f)
            )
        )
        val result = StrokeValidator.validate(goodA, targetStrokes = 3, character = "あ")
        assertTrue("Valid trace for あ should pass: ${result.feedbackMessage}", result.isValid)
    }

    @Test
    fun rejectsReversedStrokeOrder() {
        // Drawing 二 bottom-to-top instead of top-to-bottom
        val reversedNi = listOf(
            listOf(NormalizedPoint(0.22f, 0.68f), NormalizedPoint(0.78f, 0.68f)),
            listOf(NormalizedPoint(0.28f, 0.36f), NormalizedPoint(0.72f, 0.36f))
        )
        assertFalse(StrokeValidator.validate(reversedNi, targetStrokes = 2, character = "二").isValid)
    }
}
