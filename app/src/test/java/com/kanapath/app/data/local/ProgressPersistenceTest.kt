package com.kanapath.app.data.local

import com.kanapath.app.data.model.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProgressPersistenceTest {

    @Test
    fun userProgressJsonRoundTripAndV1Compatibility() {
        val original = UserProgress(
            completedLessonIds = setOf("u1_l1", "u1_l2"),
            unlockedLessonId = "u1_l3",
            totalXp = 45,
            dailyXpGoal = 50,
            dailyXpEarned = 20,
            dailyXpDate = "2026-12-16",
            hearts = 4,
            streak = 3,
            lastCompletedDate = "2026-12-16",
            charMastery = mapOf("あ" to 75, "か" to 100),
            mistakeExerciseIds = setOf("u1_l2_e6"),
            isDarkTheme = true,
            soundEnabled = false,
            hasSeenOnboarding = true
        )
        val json = original.toJsonString()
        val decoded = UserProgress.fromJsonString(json).getOrThrow()
        assertEquals(original, decoded)

        val v1Json = """
            {
              "version": 1,
              "completedLessonIds": ["u1_l1"],
              "unlockedLessonId": "u1_l2",
              "totalXp": 20,
              "hearts": 5,
              "streak": 1,
              "lastCompletedDate": "2026-12-15",
              "charMastery": {"あ": 50},
              "mistakeExerciseIds": [],
              "isDarkTheme": false
            }
        """.trimIndent()
        val v1Decoded = UserProgress.fromJsonString(v1Json).getOrThrow()
        assertTrue(v1Decoded.soundEnabled)
        assertEquals(UserProgress.DEFAULT_DAILY_XP_GOAL, v1Decoded.dailyXpGoal)
        assertEquals("u1_l2", v1Decoded.unlockedLessonId)
    }

    @Test
    fun streakAndDailyXpCalculationsHandleConsecutiveAndMissedDays() {
        val today = LocalDate.of(2026, 12, 16)
        assertEquals(4, ProgressDataStore.computeDisplayStreak(4, "2026-12-15", today))
        assertEquals(4, ProgressDataStore.computeDisplayStreak(4, "2026-12-16", today))
        assertEquals(0, ProgressDataStore.computeDisplayStreak(4, "2026-12-14", today))

        assertEquals(1, ProgressDataStore.computeUpdatedStreak(0, null, today))
        assertEquals(5, ProgressDataStore.computeUpdatedStreak(4, "2026-12-15", today))
        assertEquals(4, ProgressDataStore.computeUpdatedStreak(4, "2026-12-16", today))
        assertEquals(1, ProgressDataStore.computeUpdatedStreak(4, "2026-12-10", today))

        assertEquals(30, ProgressDataStore.computeDisplayDailyXp(30, "2026-12-16", today))
        assertEquals(0, ProgressDataStore.computeDisplayDailyXp(30, "2026-12-15", today))
    }

    @Test
    fun resolveUnlockedLessonNeverRegressesOnReplay() {
        val ordered = listOf("u1_l1", "u1_l2", "u1_l3")
        val resolved = ProgressDataStore.resolveUnlockedLessonId(
            currentUnlockedId = "u1_l3",
            completedLessonIds = setOf("u1_l1", "u1_l2"),
            orderedLessonIds = ordered
        )
        assertEquals("u1_l3", resolved)

        val allDone = ProgressDataStore.resolveUnlockedLessonId(
            currentUnlockedId = "u1_l3",
            completedLessonIds = setOf("u1_l1", "u1_l2", "u1_l3"),
            orderedLessonIds = ordered
        )
        assertEquals("u1_l3", allDone)
    }
}
