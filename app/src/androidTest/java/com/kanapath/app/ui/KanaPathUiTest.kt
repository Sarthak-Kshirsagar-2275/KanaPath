package com.kanapath.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.audio.TtsAvailability
import com.kanapath.app.data.repository.JapaneseCurriculumRepository
import com.kanapath.app.ui.screens.CharactersScreen
import com.kanapath.app.ui.screens.HomeScreen
import com.kanapath.app.ui.screens.PracticeScreen
import com.kanapath.app.ui.theme.KanaPathTheme
import org.junit.Rule
import org.junit.Test

class KanaPathUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createAudioManager(): JapaneseAudioManager {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        return JapaneseAudioManager(ctx)
    }

    @Test
    fun homeScreenDisplaysUnitsAndDailyGoal() {
        val audio = createAudioManager()
        composeRule.setContent {
            KanaPathTheme {
                HomeScreen(
                    units = JapaneseCurriculumRepository.units,
                    streak = 2,
                    xp = 40,
                    dailyXpEarned = 20,
                    dailyXpGoal = 50,
                    hearts = 5,
                    completedLessonIds = setOf("u1_l1"),
                    unlockedLessonId = "u1_l2",
                    isDarkTheme = false,
                    soundEnabled = true,
                    ttsAvailability = TtsAvailability.READY,
                    statusMessage = null,
                    audioManager = audio,
                    onToggleTheme = {},
                    onToggleSound = {},
                    onSetDailyXpGoal = {},
                    onRefillHearts = {},
                    onResetProgress = {},
                    onExportProgress = {},
                    onImportProgress = {},
                    onClearStatusMessage = {},
                    onStartLesson = {}
                )
            }
        }
        composeRule.onNodeWithText("20 / 50 XP").assertIsDisplayed()
        composeRule.onNodeWithText("Hiragana & Greetings").assertIsDisplayed()
    }

    @Test
    fun charactersScreenSwitchesTabsAndUpdatesCta() {
        val audio = createAudioManager()
        composeRule.setContent {
            KanaPathTheme {
                CharactersScreen(
                    charMastery = emptyMap(),
                    audioManager = audio,
                    onBoostMastery = {},
                    onStartCharacterDrill = {}
                )
            }
        }
        composeRule.onNodeWithText("PRACTICE HIRAGANA").assertIsDisplayed()
        composeRule.onNodeWithText("Katakana").performClick()
        composeRule.onNodeWithText("PRACTICE KATAKANA").assertIsDisplayed()
    }

    @Test
    fun practiceScreenShowsAllCaughtUpWhenZeroMistakes() {
        val audio = createAudioManager()
        composeRule.setContent {
            KanaPathTheme {
                PracticeScreen(
                    dueSrsCount = 2,
                    mistakeCount = 0,
                    masteredChars = 5,
                    streak = 3,
                    dailyXpEarned = 30,
                    dailyXpGoal = 50,
                    hearts = 5,
                    audioManager = audio,
                    onRefillHearts = {},
                    onStartDueSrsReview = {},
                    onStartMistakesReview = {},
                    onStartMixedReview = {},
                    onStartListeningDrill = {},
                    onStartSpeedMatch = {}
                )
            }
        }
        composeRule.onNodeWithText("Clear").assertIsDisplayed()
        composeRule.onNodeWithText("Mixed Review").assertIsDisplayed()
    }
}
