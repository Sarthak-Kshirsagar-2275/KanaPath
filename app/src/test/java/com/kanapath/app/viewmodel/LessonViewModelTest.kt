package com.kanapath.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.kanapath.app.data.model.ChoiceCardOption
import com.kanapath.app.data.model.Exercise
import com.kanapath.app.data.model.MatchPair
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun wrongAnswerRequeuesWithoutRegressingProgressBar() {
        val vm = LessonViewModel()
        val mc1 = Exercise.MultipleChoice(
            id = "mc1",
            prompt = "Test 1",
            targetDisplay = "a",
            promptAudio = null,
            options = listOf(
                ChoiceCardOption("a", "あ", "あ", "a", "✨"),
                ChoiceCardOption("i", "い", "い", "i", "✨")
            ),
            correctId = "a",
            solutionText = "あ"
        )
        val mc2 = mc1.copy(id = "mc2", prompt = "Test 2")

        vm.startSession(lessonId = "u1_l1", lessonTitle = "Test", exercises = listOf(mc1, mc2))
        assertEquals(0f, vm.uiState.value.progressFraction, 0.001f)

        var lostHearts = 0
        val mistakes = mutableSetOf<String>()

        // Answer mc1 wrong
        vm.selectChoice("i")
        vm.checkAnswer(
            onLoseHeart = { lostHearts++ },
            onRecordMistake = { mistakes.add(it) },
            onClearMistake = { mistakes.remove(it) },
            onCharacterTraced = {}
        )
        assertEquals(1, lostHearts)
        assertTrue("mc1" in mistakes)
        assertEquals(3, vm.uiState.value.queue.size)
        assertEquals(0f, vm.uiState.value.progressFraction, 0.001f)

        // Advance to mc2 and answer correctly
        vm.advanceToNext()
        vm.selectChoice("a")
        vm.checkAnswer(
            onLoseHeart = { lostHearts++ },
            onRecordMistake = { mistakes.add(it) },
            onClearMistake = { mistakes.remove(it) },
            onCharacterTraced = {}
        )
        val progressAfterMc2 = vm.uiState.value.progressFraction
        assertEquals(0.5f, progressAfterMc2, 0.001f)

        // Retry mc1 correctly -> progress reaches 100%
        vm.advanceToNext()
        assertTrue(vm.uiState.value.currentItem?.isReviewRetry == true)
        vm.selectChoice("a")
        vm.checkAnswer(
            onLoseHeart = { lostHearts++ },
            onRecordMistake = { mistakes.add(it) },
            onClearMistake = { mistakes.remove(it) },
            onCharacterTraced = {}
        )
        assertFalse("mc1" in mistakes)
        vm.advanceToNext()
        assertTrue(vm.uiState.value.isCompleted)
    }

    @Test
    fun tracingRequiresAllExpectedStrokesAndPracticeModePreservesHearts() {
        val vm = LessonViewModel()
        val trace = Exercise.CharacterTracing(
            id = "t1",
            character = "あ",
            romaji = "a",
            strokes = 3,
            strokeHint = "3 strokes"
        )
        val pairs = Exercise.PairMatching(
            id = "p1",
            pairs = listOf(
                MatchPair("1", "あ", "a"),
                MatchPair("2", "い", "i")
            ),
            rightShuffledIds = listOf("2", "1")
        )

        vm.startSession(lessonId = null, lessonTitle = "Practice", exercises = listOf(trace, pairs))
        assertFalse(vm.uiState.value.canCheck)
        vm.updateTracedStrokes(2)
        assertFalse(vm.uiState.value.canCheck)
        assertEquals(1, vm.uiState.value.remainingTracingStrokes)
        vm.updateTracedStrokes(3)
        assertTrue(vm.uiState.value.canCheck)

        var lostHearts = 0
        val mistakes = mutableSetOf<String>()
        vm.checkAnswer(
            onLoseHeart = { lostHearts++ },
            onRecordMistake = { mistakes.add(it) },
            onClearMistake = { mistakes.remove(it) },
            onCharacterTraced = {}
        )
        vm.advanceToNext()

        // Mismatch in PairMatching during practice mode does NOT lose hearts,
        // and completing the pairs does NOT clear the recorded mistake.
        vm.tapLeftPair("1", onLoseHeart = { lostHearts++ }, onRecordMistake = { mistakes.add(it) })
        vm.tapRightPair("2", onLoseHeart = { lostHearts++ }, onRecordMistake = { mistakes.add(it) })
        assertEquals(0, lostHearts)
        assertTrue("p1" in mistakes)

        testDispatcher.scheduler.advanceTimeBy(500)
        vm.tapLeftPair("1", onLoseHeart = { lostHearts++ }, onRecordMistake = { mistakes.add(it) })
        vm.tapRightPair("1", onLoseHeart = { lostHearts++ }, onRecordMistake = { mistakes.add(it) })
        vm.tapLeftPair("2", onLoseHeart = { lostHearts++ }, onRecordMistake = { mistakes.add(it) })
        vm.tapRightPair("2", onLoseHeart = { lostHearts++ }, onRecordMistake = { mistakes.add(it) })
        vm.checkAnswer(
            onLoseHeart = { lostHearts++ },
            onRecordMistake = { mistakes.add(it) },
            onClearMistake = { mistakes.remove(it) },
            onCharacterTraced = {}
        )
        assertTrue("p1" in mistakes)
    }

    @Test
    fun savedStateHandleRestoresMidLessonProgressAfterProcessDeath() {
        val handle = SavedStateHandle()
        val vm1 = LessonViewModel(handle)
        val ex1 = com.kanapath.app.data.repository.JapaneseCurriculumRepository.allExercisesById.getValue("u1_l1_e1")
        val ex2 = com.kanapath.app.data.repository.JapaneseCurriculumRepository.allExercisesById.getValue("u1_l1_e2")
        vm1.startSession(lessonId = "u1_l1", lessonTitle = "Hiragana Vowels", exercises = listOf(ex1, ex2), xpReward = 20)
        vm1.advanceToNext()
        assertEquals(1, vm1.uiState.value.currentIndex)

        // Simulate process death & ViewModel recreation with the same SavedStateHandle
        val vm2 = LessonViewModel(handle)
        assertEquals("u1_l1", vm2.uiState.value.lessonId)
        assertEquals(1, vm2.uiState.value.currentIndex)
        assertEquals(2, vm2.uiState.value.queue.size)
        assertEquals(0.5f, vm2.uiState.value.progressFraction, 0.001f)
    }
}
