package com.kanapath.app.data.repository

import com.kanapath.app.data.model.Exercise
import com.kanapath.app.domain.tracing.CharacterTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JapaneseCurriculumRepositoryTest {

    @Test
    fun allLessonAndExerciseIdsAreUnique() {
        assertEquals(12, JapaneseCurriculumRepository.units.size)
        val lessons = JapaneseCurriculumRepository.allLessons
        assertEquals(27, lessons.size)
        val lessonIds = lessons.map { it.id }
        assertEquals("Lesson IDs must be unique", lessonIds.size, lessonIds.toSet().size)

        val exerciseIds = lessons.flatMap { it.exercises }.map { it.id }
        assertEquals("Exercise IDs must be unique", exerciseIds.size, exerciseIds.toSet().size)
    }

    @Test
    fun allExercisesHaveValidAnswerReferences() {
        JapaneseCurriculumRepository.allLessons.flatMap { it.exercises }.forEach { ex ->
            when (ex) {
                is Exercise.MultipleChoice -> {
                    val optionIds = ex.options.map { it.id }.toSet()
                    assertTrue("Missing correctId ${ex.correctId} in ${ex.id}", ex.correctId in optionIds)
                }
                is Exercise.WordBank -> {
                    val tileIds = ex.bankWords.map { it.id }.toSet()
                    assertTrue("Empty correctOrderIds in ${ex.id}", ex.correctOrderIds.isNotEmpty())
                    ex.correctOrderIds.forEach { id ->
                        assertTrue("Missing tile $id in ${ex.id}", id in tileIds)
                    }
                }
                is Exercise.PairMatching -> {
                    val pairIds = ex.pairs.map { it.id }.toSet()
                    assertEquals("Mismatched rightShuffledIds in ${ex.id}", pairIds, ex.rightShuffledIds.toSet())
                    assertEquals("Duplicate rightShuffledIds in ${ex.id}", ex.pairs.size, ex.rightShuffledIds.size)
                }
                is Exercise.CharacterTracing -> {
                    assertTrue("Stroke count must be positive in ${ex.id}", ex.strokes > 0)
                    val template = CharacterTemplates.getTemplate(ex.character)
                    assertNotNull("Missing KanjiVG template for ${ex.character} in ${ex.id}", template)
                    assertEquals(
                        "Stroke count mismatch for ${ex.character} in ${ex.id}",
                        template!!.size,
                        ex.strokes
                    )
                }
                is Exercise.AudioFlashcard, is Exercise.GrammarTip -> Unit
                is Exercise.DialogueReading -> {
                    val optionIds = ex.options.map { it.id }.toSet()
                    assertTrue("Dialogue lines must not be empty in ${ex.id}", ex.lines.isNotEmpty())
                    assertTrue("Missing correctId ${ex.correctId} in ${ex.id}", ex.correctId in optionIds)
                }
            }
        }
    }

    @Test
    fun characterDrillsAdaptToEachScriptTab() {
        val hiraganaDrill = JapaneseCurriculumRepository.getCharacterDrillExercises(scriptTab = 0)
        val katakanaDrill = JapaneseCurriculumRepository.getCharacterDrillExercises(scriptTab = 1)
        val kanjiDrill = JapaneseCurriculumRepository.getCharacterDrillExercises(scriptTab = 2)

        assertTrue(hiraganaDrill.isNotEmpty())
        assertTrue(katakanaDrill.isNotEmpty())
        assertTrue(kanjiDrill.isNotEmpty())

        val katakanaChars = JapaneseCurriculumRepository.katakanaGrid.flatten().filterNotNull().map { it.glyph }.toSet()
        val firstKatakanaTrace = katakanaDrill.filterIsInstance<Exercise.CharacterTracing>().first()
        assertTrue(firstKatakanaTrace.character in katakanaChars)

        val kanjiChars = JapaneseCurriculumRepository.starterKanjiGrid.flatten().filterNotNull().map { it.glyph }.toSet()
        val firstKanjiTrace = kanjiDrill.filterIsInstance<Exercise.CharacterTracing>().first()
        assertTrue(firstKanjiTrace.character in kanjiChars)
    }

    @Test
    fun mistakesReviewReturnsOnlyActualMistakes() {
        assertTrue(JapaneseCurriculumRepository.getExercisesForMistakes(emptySet()).isEmpty())

        val valid = JapaneseCurriculumRepository.getExercisesForMistakes(setOf("u1_l3_e4", "nonexistent"))
        assertEquals(1, valid.size)
        assertEquals("u1_l3_e4", valid.first().id)
        assertFalse(JapaneseCurriculumRepository.getMixedReviewExercises().isEmpty())
    }
}
