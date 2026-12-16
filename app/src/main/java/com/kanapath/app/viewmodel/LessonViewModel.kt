package com.kanapath.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kanapath.app.data.model.Exercise
import com.kanapath.app.data.repository.JapaneseCurriculumRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonQueueItem(
    val exercise: Exercise,
    val isReviewRetry: Boolean = false
)

data class FeedbackBannerState(
    val isCorrect: Boolean,
    val solutionMessage: String,
    val queuedForReview: Boolean = false
)

sealed interface LessonEffect {
    data object PlayCorrect : LessonEffect
    data object PlayWrong : LessonEffect
    data object PlayComplete : LessonEffect
}

data class LessonUiState(
    val lessonId: String? = null,
    val lessonTitle: String = "",
    val xpReward: Int = 20,
    val isPracticeMode: Boolean = false,
    val queue: List<LessonQueueItem> = emptyList(),
    val currentIndex: Int = 0,
    val initialCount: Int = 0,
    val uniqueCompletedCount: Int = 0,
    val mistakeCount: Int = 0,
    val showRomaji: Boolean = true,
    val selectedChoiceId: String? = null,
    val placedChipIds: List<String> = emptyList(),
    val matchedPairIds: Set<String> = emptySet(),
    val selectedLeftPairId: String? = null,
    val selectedRightPairId: String? = null,
    val mismatchPairIds: Pair<String, String>? = null,
    val hadMistakeInCurrentExercise: Boolean = false,
    val tracedStrokes: Int = 0,
    val isTracingValid: Boolean = false,
    val feedback: FeedbackBannerState? = null,
    val isCompleted: Boolean = false
) {
    val currentItem: LessonQueueItem?
        get() = queue.getOrNull(currentIndex)

    val currentExercise: Exercise?
        get() = currentItem?.exercise

    val progressFraction: Float
        get() = if (initialCount <= 0) 0f else {
            (uniqueCompletedCount.toFloat() / initialCount.toFloat()).coerceIn(0f, 1f)
        }

    val accuracyPercent: Int
        get() {
            val attempts = initialCount + mistakeCount
            if (attempts <= 0) return 100
            return ((initialCount.toFloat() / attempts.toFloat()) * 100f)
                .toInt()
                .coerceIn(1, 100)
        }

    val remainingTracingStrokes: Int
        get() {
            val ex = currentExercise as? Exercise.CharacterTracing ?: return 0
            return (ex.strokes - tracedStrokes).coerceAtLeast(0)
        }

    val canCheck: Boolean
        get() = when (val ex = currentExercise) {
            is Exercise.AudioFlashcard -> true
            is Exercise.GrammarTip -> true
            is Exercise.MultipleChoice -> selectedChoiceId != null
            is Exercise.WordBank -> placedChipIds.isNotEmpty()
            is Exercise.PairMatching -> matchedPairIds.size == ex.pairs.size
            is Exercise.CharacterTracing -> tracedStrokes >= ex.strokes && isTracingValid
            is Exercise.DialogueReading -> selectedChoiceId != null
            null -> false
        }
}

/**
 * Manages an active lesson session with spaced-repetition review queue logic:
 * missed exercises deduct 1 heart (in curriculum lessons), trigger error haptic/audio
 * via one-shot effects, and are re-queued at the end of the session until answered correctly.
 */
class LessonViewModel(
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreStateFromSavedHandle())
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LessonEffect>(Channel.BUFFERED)
    val effects: Flow<LessonEffect> = _effects.receiveAsFlow()

    private var mismatchClearJob: Job? = null

    private fun persistState(state: LessonUiState) {
        if (state.queue.isEmpty()) {
            clearSavedState()
            return
        }
        savedStateHandle[KEY_LESSON_ID] = state.lessonId
        savedStateHandle[KEY_LESSON_TITLE] = state.lessonTitle
        savedStateHandle[KEY_XP_REWARD] = state.xpReward
        savedStateHandle[KEY_QUEUE_IDS] = ArrayList(state.queue.map { it.exercise.id })
        savedStateHandle[KEY_QUEUE_RETRIES] = state.queue.map { it.isReviewRetry }.toBooleanArray()
        savedStateHandle[KEY_CURRENT_INDEX] = state.currentIndex
        savedStateHandle[KEY_INITIAL_COUNT] = state.initialCount
        savedStateHandle[KEY_UNIQUE_COMPLETED] = state.uniqueCompletedCount
        savedStateHandle[KEY_MISTAKE_COUNT] = state.mistakeCount
        savedStateHandle[KEY_SHOW_ROMAJI] = state.showRomaji
        savedStateHandle[KEY_IS_COMPLETED] = state.isCompleted
    }

    private fun clearSavedState() {
        listOf(
            KEY_LESSON_ID,
            KEY_LESSON_TITLE,
            KEY_XP_REWARD,
            KEY_QUEUE_IDS,
            KEY_QUEUE_RETRIES,
            KEY_CURRENT_INDEX,
            KEY_INITIAL_COUNT,
            KEY_UNIQUE_COMPLETED,
            KEY_MISTAKE_COUNT,
            KEY_SHOW_ROMAJI,
            KEY_IS_COMPLETED
        ).forEach { savedStateHandle.remove<Any?>(it) }
    }

    private fun restoreStateFromSavedHandle(): LessonUiState {
        val ids = savedStateHandle.get<ArrayList<String>>(KEY_QUEUE_IDS) ?: return LessonUiState()
        val retries = savedStateHandle.get<BooleanArray>(KEY_QUEUE_RETRIES) ?: BooleanArray(ids.size)
        val restoredQueue = ids.mapIndexedNotNull { idx, id ->
            val ex = JapaneseCurriculumRepository.allExercisesById[id] ?: return@mapIndexedNotNull null
            LessonQueueItem(ex, isReviewRetry = retries.getOrElse(idx) { false })
        }
        if (restoredQueue.isEmpty()) return LessonUiState()
        val lessonId = savedStateHandle.get<String?>(KEY_LESSON_ID)
        return LessonUiState(
            lessonId = lessonId,
            lessonTitle = savedStateHandle.get<String>(KEY_LESSON_TITLE).orEmpty(),
            xpReward = savedStateHandle.get<Int>(KEY_XP_REWARD) ?: 20,
            isPracticeMode = lessonId == null,
            queue = restoredQueue,
            currentIndex = (savedStateHandle.get<Int>(KEY_CURRENT_INDEX) ?: 0)
                .coerceIn(0, restoredQueue.lastIndex),
            initialCount = (savedStateHandle.get<Int>(KEY_INITIAL_COUNT) ?: restoredQueue.size)
                .coerceAtLeast(1),
            uniqueCompletedCount = savedStateHandle.get<Int>(KEY_UNIQUE_COMPLETED) ?: 0,
            mistakeCount = savedStateHandle.get<Int>(KEY_MISTAKE_COUNT) ?: 0,
            showRomaji = savedStateHandle.get<Boolean>(KEY_SHOW_ROMAJI) ?: true,
            isCompleted = savedStateHandle.get<Boolean>(KEY_IS_COMPLETED) ?: false
        )
    }

    fun startSession(
        lessonId: String?,
        lessonTitle: String,
        exercises: List<Exercise>,
        xpReward: Int = 20
    ) {
        mismatchClearJob?.cancel()
        val items = exercises.map { LessonQueueItem(it, isReviewRetry = false) }
        val newState = LessonUiState(
            lessonId = lessonId,
            lessonTitle = lessonTitle,
            xpReward = xpReward,
            isPracticeMode = lessonId == null,
            queue = items,
            currentIndex = 0,
            initialCount = items.size,
            uniqueCompletedCount = 0
        )
        _uiState.value = newState
        persistState(newState)
    }

    fun clearSession() {
        mismatchClearJob?.cancel()
        _uiState.value = LessonUiState()
        clearSavedState()
    }

    fun toggleRomaji() {
        _uiState.update { state ->
            state.copy(showRomaji = !state.showRomaji).also(::persistState)
        }
    }

    fun selectChoice(choiceId: String) {
        _uiState.update { state ->
            if (state.feedback != null) state else state.copy(selectedChoiceId = choiceId)
        }
    }

    fun addWordTile(tileId: String) {
        _uiState.update { state ->
            if (state.feedback != null || tileId in state.placedChipIds) state
            else state.copy(placedChipIds = state.placedChipIds + tileId)
        }
    }

    fun removeWordTile(tileId: String) {
        _uiState.update { state ->
            if (state.feedback != null) state
            else state.copy(placedChipIds = state.placedChipIds - tileId)
        }
    }

    fun updateTracedStrokes(strokeCount: Int, isValid: Boolean = true) {
        _uiState.update { state ->
            if (state.feedback != null) state
            else state.copy(tracedStrokes = strokeCount, isTracingValid = isValid)
        }
    }

    fun tapLeftPair(
        leftId: String,
        onLoseHeart: () -> Unit,
        onRecordMistake: (String) -> Unit
    ) {
        val state = _uiState.value
        val exercise = state.currentExercise as? Exercise.PairMatching ?: return
        if (leftId in state.matchedPairIds || state.mismatchPairIds != null) return

        val rightId = state.selectedRightPairId
        if (rightId == null) {
            _uiState.update { it.copy(selectedLeftPairId = leftId) }
        } else {
            evaluatePairMatch(exercise.id, leftId, rightId, state.isPracticeMode, onLoseHeart, onRecordMistake)
        }
    }

    fun tapRightPair(
        rightId: String,
        onLoseHeart: () -> Unit,
        onRecordMistake: (String) -> Unit
    ) {
        val state = _uiState.value
        val exercise = state.currentExercise as? Exercise.PairMatching ?: return
        if (rightId in state.matchedPairIds || state.mismatchPairIds != null) return

        val leftId = state.selectedLeftPairId
        if (leftId == null) {
            _uiState.update { it.copy(selectedRightPairId = rightId) }
        } else {
            evaluatePairMatch(exercise.id, leftId, rightId, state.isPracticeMode, onLoseHeart, onRecordMistake)
        }
    }

    private fun evaluatePairMatch(
        exerciseId: String,
        leftId: String,
        rightId: String,
        isPracticeMode: Boolean,
        onLoseHeart: () -> Unit,
        onRecordMistake: (String) -> Unit
    ) {
        if (leftId == rightId) {
            _uiState.update {
                it.copy(
                    matchedPairIds = it.matchedPairIds + leftId,
                    selectedLeftPairId = null,
                    selectedRightPairId = null
                )
            }
            _effects.trySend(LessonEffect.PlayCorrect)
        } else {
            if (!isPracticeMode) {
                onLoseHeart()
            }
            onRecordMistake(exerciseId)
            _uiState.update {
                it.copy(
                    selectedLeftPairId = leftId,
                    selectedRightPairId = rightId,
                    mismatchPairIds = leftId to rightId,
                    hadMistakeInCurrentExercise = true,
                    mistakeCount = it.mistakeCount + 1
                )
            }
            _effects.trySend(LessonEffect.PlayWrong)
            mismatchClearJob?.cancel()
            mismatchClearJob = viewModelScope.launch {
                delay(480)
                _uiState.update {
                    it.copy(
                        mismatchPairIds = null,
                        selectedLeftPairId = null,
                        selectedRightPairId = null
                    )
                }
            }
        }
    }

    fun checkAnswer(
        onLoseHeart: () -> Unit,
        onRecordMistake: (String) -> Unit,
        onClearMistake: (String) -> Unit,
        onCharacterTraced: (String) -> Unit
    ) {
        val state = _uiState.value
        val item = state.currentItem ?: return
        if (state.feedback != null) return

        when (val ex = item.exercise) {
            is Exercise.AudioFlashcard, is Exercise.GrammarTip -> {
                advanceToNext()
            }

            is Exercise.MultipleChoice -> {
                val isCorrect = state.selectedChoiceId == ex.correctId
                applyGradedResult(
                    item = item,
                    isCorrect = isCorrect,
                    solutionMessage = ex.solutionText,
                    isPracticeMode = state.isPracticeMode,
                    onLoseHeart = onLoseHeart,
                    onRecordMistake = onRecordMistake,
                    onClearMistake = onClearMistake
                )
            }

            is Exercise.WordBank -> {
                val isCorrect = state.placedChipIds == ex.correctOrderIds
                applyGradedResult(
                    item = item,
                    isCorrect = isCorrect,
                    solutionMessage = ex.solutionText,
                    isPracticeMode = state.isPracticeMode,
                    onLoseHeart = onLoseHeart,
                    onRecordMistake = onRecordMistake,
                    onClearMistake = onClearMistake
                )
            }

            is Exercise.PairMatching -> {
                val hadMistake = state.hadMistakeInCurrentExercise
                if (!hadMistake) {
                    onClearMistake(ex.id)
                }
                _uiState.update {
                    it.copy(
                        uniqueCompletedCount = if (!item.isReviewRetry) it.uniqueCompletedCount + 1 else it.uniqueCompletedCount,
                        feedback = FeedbackBannerState(
                            isCorrect = true,
                            solutionMessage = if (hadMistake) "All pairs matched! Keep practicing these." else "All pairs matched!",
                            queuedForReview = false
                        )
                    )
                }
                _effects.trySend(LessonEffect.PlayCorrect)
            }

            is Exercise.CharacterTracing -> {
                onCharacterTraced(ex.character)
                applyGradedResult(
                    item = item,
                    isCorrect = true,
                    solutionMessage = "${ex.character} (${ex.romaji}) traced nicely!",
                    isPracticeMode = state.isPracticeMode,
                    onLoseHeart = onLoseHeart,
                    onRecordMistake = onRecordMistake,
                    onClearMistake = onClearMistake
                )
            }

            is Exercise.DialogueReading -> {
                val isCorrect = state.selectedChoiceId == ex.correctId
                applyGradedResult(
                    item = item,
                    isCorrect = isCorrect,
                    solutionMessage = ex.solutionText,
                    isPracticeMode = state.isPracticeMode,
                    onLoseHeart = onLoseHeart,
                    onRecordMistake = onRecordMistake,
                    onClearMistake = onClearMistake
                )
            }
        }
    }

    private fun applyGradedResult(
        item: LessonQueueItem,
        isCorrect: Boolean,
        solutionMessage: String,
        isPracticeMode: Boolean,
        onLoseHeart: () -> Unit,
        onRecordMistake: (String) -> Unit,
        onClearMistake: (String) -> Unit
    ) {
        val exercise = item.exercise
        if (isCorrect) {
            onClearMistake(exercise.id)
            _uiState.update {
                it.copy(
                    uniqueCompletedCount = if (!item.isReviewRetry) it.uniqueCompletedCount + 1 else it.uniqueCompletedCount,
                    feedback = FeedbackBannerState(
                        isCorrect = true,
                        solutionMessage = solutionMessage,
                        queuedForReview = false
                    )
                )
            }
            _effects.trySend(LessonEffect.PlayCorrect)
        } else {
            if (!isPracticeMode) {
                onLoseHeart()
            }
            onRecordMistake(exercise.id)
            // Spaced repetition review queue: re-insert missed exercise at end of lesson
            _uiState.update {
                it.copy(
                    queue = it.queue + LessonQueueItem(exercise = exercise, isReviewRetry = true),
                    mistakeCount = it.mistakeCount + 1,
                    feedback = FeedbackBannerState(
                        isCorrect = false,
                        solutionMessage = solutionMessage,
                        queuedForReview = true
                    )
                ).also(::persistState)
            }
            _effects.trySend(LessonEffect.PlayWrong)
        }
    }

    fun advanceToNext() {
        mismatchClearJob?.cancel()
        var completedNow = false
        _uiState.update { state ->
            val currentItem = state.currentItem
            val currentEx = currentItem?.exercise
            val incrementForCard = if (
                state.feedback == null &&
                currentItem != null &&
                !currentItem.isReviewRetry &&
                (currentEx is Exercise.AudioFlashcard || currentEx is Exercise.GrammarTip)
            ) 1 else 0

            val nextIndex = state.currentIndex + 1
            if (nextIndex >= state.queue.size) {
                completedNow = true
                state.copy(
                    uniqueCompletedCount = state.initialCount,
                    feedback = null,
                    isCompleted = true
                )
            } else {
                state.copy(
                    currentIndex = nextIndex,
                    uniqueCompletedCount = state.uniqueCompletedCount + incrementForCard,
                    selectedChoiceId = null,
                    placedChipIds = emptyList(),
                    matchedPairIds = emptySet(),
                    selectedLeftPairId = null,
                    selectedRightPairId = null,
                    mismatchPairIds = null,
                    hadMistakeInCurrentExercise = false,
                    tracedStrokes = 0,
                    isTracingValid = false,
                    feedback = null
                )
            }.also(::persistState)
        }
        if (completedNow) {
            _effects.trySend(LessonEffect.PlayComplete)
        }
    }

    private companion object {
        const val KEY_LESSON_ID = "lesson_id"
        const val KEY_LESSON_TITLE = "lesson_title"
        const val KEY_XP_REWARD = "xp_reward"
        const val KEY_QUEUE_IDS = "queue_ids"
        const val KEY_QUEUE_RETRIES = "queue_retries"
        const val KEY_CURRENT_INDEX = "current_index"
        const val KEY_INITIAL_COUNT = "initial_count"
        const val KEY_UNIQUE_COMPLETED = "unique_completed"
        const val KEY_MISTAKE_COUNT = "mistake_count"
        const val KEY_SHOW_ROMAJI = "show_romaji"
        const val KEY_IS_COMPLETED = "is_completed"
    }
}
