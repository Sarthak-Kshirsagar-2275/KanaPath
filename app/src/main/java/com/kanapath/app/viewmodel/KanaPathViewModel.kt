package com.kanapath.app.viewmodel

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.audio.TtsAvailability
import com.kanapath.app.data.local.ProgressDataStore
import com.kanapath.app.data.model.CurriculumUnit
import com.kanapath.app.data.model.UserProgress
import com.kanapath.app.data.repository.JapaneseCurriculumRepository
import com.kanapath.app.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KanaPathViewModel(
    private val progressDataStore: ProgressDataStore,
    val audioManager: JapaneseAudioManager
) : ViewModel() {

    val units: List<CurriculumUnit> = JapaneseCurriculumRepository.units
    private val orderedLessonIds: List<String> = JapaneseCurriculumRepository.allLessons.map { it.id }

    private val _isProgressLoaded = MutableStateFlow(false)
    val isProgressLoaded: StateFlow<Boolean> = _isProgressLoaded.asStateFlow()

    val progress: StateFlow<UserProgress> = progressDataStore.progressFlow
        .onEach { userProgress ->
            audioManager.soundEnabled = userProgress.soundEnabled
            _isProgressLoaded.value = true
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserProgress()
        )

    val ttsAvailability: StateFlow<TtsAvailability> = audioManager.ttsAvailability

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun onLessonCompleted(lessonId: String?, earnedXp: Int) {
        viewModelScope.launch {
            if (lessonId != null) {
                progressDataStore.recordLessonCompleted(
                    lessonId = lessonId,
                    orderedLessonIds = orderedLessonIds,
                    earnedXp = earnedXp
                )
            } else {
                progressDataStore.recordPracticeCompleted(earnedXp = earnedXp)
            }
        }
    }

    fun deductHeart() {
        viewModelScope.launch {
            progressDataStore.deductHeart()
        }
    }

    fun refillHearts() {
        viewModelScope.launch {
            progressDataStore.refillHearts()
        }
    }

    fun recordMistake(exerciseId: String) {
        viewModelScope.launch {
            progressDataStore.recordMistake(exerciseId)
        }
    }

    fun clearMistake(exerciseId: String) {
        viewModelScope.launch {
            progressDataStore.clearMistake(exerciseId)
        }
    }

    fun boostCharacterMastery(glyph: String, delta: Int = 25) {
        viewModelScope.launch {
            progressDataStore.boostCharacterMastery(glyph, delta)
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            progressDataStore.toggleDarkTheme()
        }
    }

    fun toggleSoundEnabled() {
        viewModelScope.launch {
            progressDataStore.toggleSoundEnabled()
        }
    }

    fun setDailyXpGoal(goal: Int) {
        viewModelScope.launch {
            progressDataStore.setDailyXpGoal(goal)
            _statusMessage.value = "Daily goal set to $goal XP."
        }
    }

    fun markOnboardingSeen() {
        viewModelScope.launch {
            progressDataStore.markOnboardingSeen()
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            progressDataStore.resetProgress()
            _statusMessage.value = "Progress reset."
        }
    }

    fun exportProgress(uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val snapshot = progressDataStore.getSnapshot()
                    val json = snapshot.toJsonString()
                    contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("Could not open destination file")
                }
            }
            _statusMessage.value = if (result.isSuccess) {
                "Progress backup saved."
            } else {
                "Couldn't save your backup. Please try again."
            }
        }
    }

    fun importProgress(uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Could not open backup file")
                    val parsed = UserProgress.fromJsonString(raw).getOrThrow()
                    progressDataStore.restoreProgress(parsed, orderedLessonIds)
                }
            }
            _statusMessage.value = if (result.isSuccess) {
                "Progress restored!"
            } else {
                "That file isn't a valid progress backup."
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KanaPathViewModel(
                progressDataStore = container.progressDataStore,
                audioManager = container.audioManager
            ) as T
        }
    }
}
