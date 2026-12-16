package com.kanapath.app.data.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

enum class LessonIconType {
    STAR,
    BOOK,
    HEADPHONES,
    TROPHY,
    RESTAURANT,
    PERSON
}

data class GuidebookTip(
    val title: String,
    val explanation: String,
    val exampleJp: String,
    val exampleRomaji: String,
    val exampleEn: String
)

data class GuidebookPhrase(
    val japanese: String,
    val romaji: String,
    val english: String
)

data class CurriculumUnit(
    val id: Int,
    val unitLabel: String,
    val title: String,
    val jpSubtitle: String,
    val bannerColor: Color,
    val shadowColor: Color,
    val tips: List<GuidebookTip>,
    val phrases: List<GuidebookPhrase>,
    val lessons: List<Lesson>
)

data class Lesson(
    val id: String,
    val unitId: Int,
    val orderIndex: Int,
    val title: String,
    val jpSubtitle: String,
    val iconType: LessonIconType,
    val xpReward: Int = 20,
    val exercises: List<Exercise>
)

data class ChoiceCardOption(
    val id: String,
    val japanese: String,
    val furigana: String,
    val romaji: String,
    val emoji: String
)

data class WordTile(
    val id: String,
    val text: String,
    val romaji: String? = null,
    val speakText: String? = null
)

data class MatchPair(
    val id: String,
    val japanese: String,
    val meaning: String
)

data class DialogueLine(
    val speaker: String,
    val japanese: String,
    val reading: String,
    val romaji: String,
    val english: String
)

data class SrsEntry(
    val intervalDays: Int,
    val nextReviewEpochDay: Long,
    val repetitions: Int
)

sealed interface Exercise {
    val id: String
    val prompt: String

    /** Introduces a new character, word, or greeting with audio playback. */
    data class AudioFlashcard(
        override val id: String,
        override val prompt: String = "New word",
        val japanese: String,
        val reading: String,
        val romaji: String,
        val meaning: String,
        val audioText: String,
        val note: String? = null,
        val emoji: String = "✨"
    ) : Exercise

    /** Explains a key grammar point (e.g. topic particle は pronounced "wa"). */
    data class GrammarTip(
        override val id: String,
        override val prompt: String = "Quick tip",
        val headline: String,
        val explanation: String,
        val highlightSymbol: String,
        val exampleJp: String,
        val exampleRomaji: String,
        val exampleEn: String
    ) : Exercise

    /** Multiple-choice recognition (audio or English -> Japanese, or Japanese -> English). */
    data class MultipleChoice(
        override val id: String,
        override val prompt: String,
        val targetDisplay: String,
        val promptAudio: String?,
        val options: List<ChoiceCardOption>,
        val correctId: String,
        val solutionText: String,
        val hideOptionSubtext: Boolean = false
    ) : Exercise

    /** Sentence building with tappable word bank (supports both EN->JP and reverse JP->EN). */
    data class WordBank(
        override val id: String,
        override val prompt: String,
        val sourceText: String,
        val sourceSubtext: String? = null,
        val audioText: String?,
        val bankWords: List<WordTile>,
        val correctOrderIds: List<String>,
        val solutionText: String,
        val isReverseTranslation: Boolean = false
    ) : Exercise

    /** Tap matching Japanese and meaning pairs. */
    data class PairMatching(
        override val id: String,
        override val prompt: String = "Tap the matching pairs",
        val pairs: List<MatchPair>,
        val rightShuffledIds: List<String>
    ) : Exercise

    /** Finger-tracing drill for Hiragana or Kanji. */
    data class CharacterTracing(
        override val id: String,
        override val prompt: String = "Trace this character",
        val character: String,
        val romaji: String,
        val strokes: Int,
        val strokeHint: String
    ) : Exercise

    /** Short multi-line Japanese dialogue with audio playback and comprehension question. */
    data class DialogueReading(
        override val id: String,
        override val prompt: String = "Read the dialogue",
        val title: String,
        val lines: List<DialogueLine>,
        val question: String,
        val options: List<ChoiceCardOption>,
        val correctId: String,
        val solutionText: String
    ) : Exercise
}

data class UserProgress(
    val completedLessonIds: Set<String> = emptySet(),
    val unlockedLessonId: String = "u1_l1",
    val totalXp: Int = 0,
    val dailyXpGoal: Int = DEFAULT_DAILY_XP_GOAL,
    val dailyXpEarned: Int = 0,
    val dailyXpDate: String? = null,
    val hearts: Int = MAX_HEARTS,
    val streak: Int = 0,
    val lastCompletedDate: String? = null,
    val charMastery: Map<String, Int> = emptyMap(),
    val mistakeExerciseIds: Set<String> = emptySet(),
    val srsSchedule: Map<String, SrsEntry> = emptyMap(),
    val isDarkTheme: Boolean = false,
    val soundEnabled: Boolean = true,
    val hasSeenOnboarding: Boolean = false
) {
    fun toJsonString(): String {
        val root = JSONObject()
        root.put("version", 3)
        root.put("completedLessonIds", JSONArray(completedLessonIds.toList()))
        root.put("unlockedLessonId", unlockedLessonId)
        root.put("totalXp", totalXp)
        root.put("dailyXpGoal", dailyXpGoal)
        root.put("dailyXpEarned", dailyXpEarned)
        if (dailyXpDate != null) {
            root.put("dailyXpDate", dailyXpDate)
        }
        root.put("hearts", hearts)
        root.put("streak", streak)
        if (lastCompletedDate != null) {
            root.put("lastCompletedDate", lastCompletedDate)
        }
        val masteryObj = JSONObject()
        charMastery.forEach { (k, v) -> masteryObj.put(k, v) }
        root.put("charMastery", masteryObj)
        root.put("mistakeExerciseIds", JSONArray(mistakeExerciseIds.toList()))
        val srsObj = JSONObject()
        srsSchedule.forEach { (k, entry) ->
            srsObj.put(
                k,
                JSONObject().apply {
                    put("intervalDays", entry.intervalDays)
                    put("nextReviewEpochDay", entry.nextReviewEpochDay)
                    put("repetitions", entry.repetitions)
                }
            )
        }
        root.put("srsSchedule", srsObj)
        root.put("isDarkTheme", isDarkTheme)
        root.put("soundEnabled", soundEnabled)
        root.put("hasSeenOnboarding", hasSeenOnboarding)
        return root.toString(2)
    }

    companion object {
        const val MAX_HEARTS = 5
        const val DEFAULT_DAILY_XP_GOAL = 50

        fun fromJsonString(raw: String): Result<UserProgress> = runCatching {
            val root = JSONObject(raw)
            val completed = mutableSetOf<String>()
            val completedArr = root.optJSONArray("completedLessonIds")
            if (completedArr != null) {
                for (i in 0 until completedArr.length()) {
                    val item = completedArr.optString(i, "").trim()
                    if (item.isNotEmpty()) completed.add(item)
                }
            }

            val mistakes = mutableSetOf<String>()
            val mistakesArr = root.optJSONArray("mistakeExerciseIds")
            if (mistakesArr != null) {
                for (i in 0 until mistakesArr.length()) {
                    val item = mistakesArr.optString(i, "").trim()
                    if (item.isNotEmpty()) mistakes.add(item)
                }
            }

            val mastery = mutableMapOf<String, Int>()
            val masteryObj = root.optJSONObject("charMastery")
            if (masteryObj != null) {
                val keys = masteryObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    mastery[key] = masteryObj.optInt(key, 0).coerceIn(0, 100)
                }
            }

            val srs = mutableMapOf<String, SrsEntry>()
            val srsObj = root.optJSONObject("srsSchedule")
            if (srsObj != null) {
                val keys = srsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val item = srsObj.optJSONObject(key) ?: continue
                    srs[key] = SrsEntry(
                        intervalDays = item.optInt("intervalDays", 0).coerceAtLeast(0),
                        nextReviewEpochDay = item.optLong("nextReviewEpochDay", 0L),
                        repetitions = item.optInt("repetitions", 0).coerceAtLeast(0)
                    )
                }
            }

            UserProgress(
                completedLessonIds = completed,
                unlockedLessonId = root.optString("unlockedLessonId", "u1_l1").ifBlank { "u1_l1" },
                totalXp = root.optInt("totalXp", 0).coerceAtLeast(0),
                dailyXpGoal = root.optInt("dailyXpGoal", DEFAULT_DAILY_XP_GOAL).coerceIn(20, 200),
                dailyXpEarned = root.optInt("dailyXpEarned", 0).coerceAtLeast(0),
                dailyXpDate = root.optString("dailyXpDate", "").ifBlank { null },
                hearts = root.optInt("hearts", MAX_HEARTS).coerceIn(0, MAX_HEARTS),
                streak = root.optInt("streak", 0).coerceAtLeast(0),
                lastCompletedDate = root.optString("lastCompletedDate", "").ifBlank { null },
                charMastery = mastery,
                mistakeExerciseIds = mistakes,
                srsSchedule = srs,
                isDarkTheme = root.optBoolean("isDarkTheme", false),
                soundEnabled = root.optBoolean("soundEnabled", true),
                hasSeenOnboarding = root.optBoolean("hasSeenOnboarding", false)
            )
        }
    }
}
