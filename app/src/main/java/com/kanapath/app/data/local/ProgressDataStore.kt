package com.kanapath.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kanapath.app.data.model.SrsEntry
import com.kanapath.app.data.model.UserProgress
import com.kanapath.app.domain.srs.SrsScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kanapath_progress"
)

class ProgressDataStore(private val context: Context) {

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val UNLOCKED_LESSON = stringPreferencesKey("unlocked_lesson")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val DAILY_XP_GOAL = intPreferencesKey("daily_xp_goal")
        val DAILY_XP_EARNED = intPreferencesKey("daily_xp_earned")
        val DAILY_XP_DATE = stringPreferencesKey("daily_xp_date")
        val HEARTS = intPreferencesKey("hearts")
        val STREAK = intPreferencesKey("streak")
        val LAST_COMPLETED_DATE = stringPreferencesKey("last_completed_date")
        val CHAR_MASTERY_JSON = stringPreferencesKey("char_mastery_json")
        val MISTAKE_IDS = stringSetPreferencesKey("mistake_ids")
        val SRS_SCHEDULE_JSON = stringPreferencesKey("srs_schedule_json")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    val progressFlow: Flow<UserProgress> = context.progressDataStore.data.map { prefs ->
        val today = LocalDate.now()
        val rawDate = prefs[Keys.LAST_COMPLETED_DATE]
        val savedStreak = prefs[Keys.STREAK] ?: 0
        val effectiveStreak = computeDisplayStreak(savedStreak, rawDate, today)
        val dailyDate = prefs[Keys.DAILY_XP_DATE]
        val savedDailyXp = prefs[Keys.DAILY_XP_EARNED] ?: 0
        val effectiveDailyXp = computeDisplayDailyXp(savedDailyXp, dailyDate, today)

        UserProgress(
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            unlockedLessonId = prefs[Keys.UNLOCKED_LESSON] ?: "u1_l1",
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            dailyXpGoal = prefs[Keys.DAILY_XP_GOAL] ?: UserProgress.DEFAULT_DAILY_XP_GOAL,
            dailyXpEarned = effectiveDailyXp,
            dailyXpDate = dailyDate,
            hearts = prefs[Keys.HEARTS] ?: UserProgress.MAX_HEARTS,
            streak = effectiveStreak,
            lastCompletedDate = rawDate,
            charMastery = decodeMasteryMap(prefs[Keys.CHAR_MASTERY_JSON]),
            mistakeExerciseIds = prefs[Keys.MISTAKE_IDS] ?: emptySet(),
            srsSchedule = decodeSrsMap(prefs[Keys.SRS_SCHEDULE_JSON]),
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false
        )
    }

    suspend fun getSnapshot(): UserProgress = progressFlow.first()

    suspend fun recordLessonCompleted(
        lessonId: String,
        orderedLessonIds: List<String>,
        earnedXp: Int
    ) {
        val today = LocalDate.now()
        context.progressDataStore.edit { prefs ->
            val completed = (prefs[Keys.COMPLETED_LESSONS] ?: emptySet()) + lessonId
            prefs[Keys.COMPLETED_LESSONS] = completed

            val currentUnlocked = prefs[Keys.UNLOCKED_LESSON] ?: "u1_l1"
            val nextUnlocked = resolveUnlockedLessonId(
                currentUnlockedId = currentUnlocked,
                completedLessonIds = completed,
                orderedLessonIds = orderedLessonIds
            )
            prefs[Keys.UNLOCKED_LESSON] = nextUnlocked

            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + earnedXp
            val currentDailyXp = computeDisplayDailyXp(
                savedDailyXp = prefs[Keys.DAILY_XP_EARNED] ?: 0,
                savedDateStr = prefs[Keys.DAILY_XP_DATE],
                today = today
            )
            prefs[Keys.DAILY_XP_EARNED] = currentDailyXp + earnedXp
            prefs[Keys.DAILY_XP_DATE] = today.toString()

            val lastDateStr = prefs[Keys.LAST_COMPLETED_DATE]
            val currentStreak = prefs[Keys.STREAK] ?: 0
            prefs[Keys.STREAK] = computeUpdatedStreak(currentStreak, lastDateStr, today)
            prefs[Keys.LAST_COMPLETED_DATE] = today.toString()
        }
    }

    suspend fun recordPracticeCompleted(earnedXp: Int) {
        val today = LocalDate.now()
        context.progressDataStore.edit { prefs ->
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + earnedXp
            val currentDailyXp = computeDisplayDailyXp(
                savedDailyXp = prefs[Keys.DAILY_XP_EARNED] ?: 0,
                savedDateStr = prefs[Keys.DAILY_XP_DATE],
                today = today
            )
            prefs[Keys.DAILY_XP_EARNED] = currentDailyXp + earnedXp
            prefs[Keys.DAILY_XP_DATE] = today.toString()

            val lastDateStr = prefs[Keys.LAST_COMPLETED_DATE]
            val currentStreak = prefs[Keys.STREAK] ?: 0
            prefs[Keys.STREAK] = computeUpdatedStreak(currentStreak, lastDateStr, today)
            prefs[Keys.LAST_COMPLETED_DATE] = today.toString()
        }
    }

    suspend fun deductHeart() {
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.HEARTS] ?: UserProgress.MAX_HEARTS
            prefs[Keys.HEARTS] = (current - 1).coerceAtLeast(0)
        }
    }

    suspend fun refillHearts() {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.HEARTS] = UserProgress.MAX_HEARTS
        }
    }

    suspend fun recordMistake(exerciseId: String) {
        val todayEpoch = LocalDate.now().toEpochDay()
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.MISTAKE_IDS] ?: emptySet()
            prefs[Keys.MISTAKE_IDS] = current + exerciseId

            val srs = decodeSrsMap(prefs[Keys.SRS_SCHEDULE_JSON]).toMutableMap()
            srs[exerciseId] = SrsScheduler.nextEntry(srs[exerciseId], isCorrect = false, todayEpochDay = todayEpoch)
            prefs[Keys.SRS_SCHEDULE_JSON] = encodeSrsMap(srs)
        }
    }

    suspend fun clearMistake(exerciseId: String) {
        val todayEpoch = LocalDate.now().toEpochDay()
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.MISTAKE_IDS] ?: emptySet()
            if (exerciseId in current) {
                prefs[Keys.MISTAKE_IDS] = current - exerciseId
            }

            val srs = decodeSrsMap(prefs[Keys.SRS_SCHEDULE_JSON]).toMutableMap()
            srs[exerciseId] = SrsScheduler.nextEntry(srs[exerciseId], isCorrect = true, todayEpochDay = todayEpoch)
            prefs[Keys.SRS_SCHEDULE_JSON] = encodeSrsMap(srs)
        }
    }

    suspend fun boostCharacterMastery(glyph: String, delta: Int = 25) {
        context.progressDataStore.edit { prefs ->
            val map = decodeMasteryMap(prefs[Keys.CHAR_MASTERY_JSON]).toMutableMap()
            map[glyph] = ((map[glyph] ?: 0) + delta).coerceAtMost(100)
            prefs[Keys.CHAR_MASTERY_JSON] = encodeMasteryMap(map)
        }
    }

    suspend fun toggleDarkTheme() {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = !(prefs[Keys.IS_DARK_THEME] ?: false)
        }
    }

    suspend fun toggleSoundEnabled() {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = !(prefs[Keys.SOUND_ENABLED] ?: true)
        }
    }

    suspend fun setDailyXpGoal(goal: Int) {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.DAILY_XP_GOAL] = goal.coerceIn(20, 200)
        }
    }

    suspend fun markOnboardingSeen() {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
    }

    suspend fun resetProgress() {
        context.progressDataStore.edit { prefs ->
            val keepDark = prefs[Keys.IS_DARK_THEME] ?: false
            val keepSound = prefs[Keys.SOUND_ENABLED] ?: true
            prefs.clear()
            prefs[Keys.IS_DARK_THEME] = keepDark
            prefs[Keys.SOUND_ENABLED] = keepSound
            prefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
    }

    suspend fun restoreProgress(progress: UserProgress, orderedLessonIds: List<String>) {
        val sanitizedUnlocked = resolveUnlockedLessonId(
            currentUnlockedId = progress.unlockedLessonId,
            completedLessonIds = progress.completedLessonIds,
            orderedLessonIds = orderedLessonIds
        )
        context.progressDataStore.edit { prefs ->
            prefs[Keys.COMPLETED_LESSONS] = progress.completedLessonIds
            prefs[Keys.UNLOCKED_LESSON] = sanitizedUnlocked
            prefs[Keys.TOTAL_XP] = progress.totalXp
            prefs[Keys.DAILY_XP_GOAL] = progress.dailyXpGoal
            prefs[Keys.DAILY_XP_EARNED] = progress.dailyXpEarned
            if (progress.dailyXpDate != null) {
                prefs[Keys.DAILY_XP_DATE] = progress.dailyXpDate
            } else {
                prefs.remove(Keys.DAILY_XP_DATE)
            }
            prefs[Keys.HEARTS] = progress.hearts
            prefs[Keys.STREAK] = progress.streak
            if (progress.lastCompletedDate != null) {
                prefs[Keys.LAST_COMPLETED_DATE] = progress.lastCompletedDate
            } else {
                prefs.remove(Keys.LAST_COMPLETED_DATE)
            }
            prefs[Keys.CHAR_MASTERY_JSON] = encodeMasteryMap(progress.charMastery)
            prefs[Keys.MISTAKE_IDS] = progress.mistakeExerciseIds
            prefs[Keys.SRS_SCHEDULE_JSON] = encodeSrsMap(progress.srsSchedule)
            prefs[Keys.IS_DARK_THEME] = progress.isDarkTheme
            prefs[Keys.SOUND_ENABLED] = progress.soundEnabled
            prefs[Keys.HAS_SEEN_ONBOARDING] = progress.hasSeenOnboarding
        }
    }

    private fun decodeMasteryMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optInt(key, 0).coerceIn(0, 100)
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeMasteryMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeSrsMap(raw: String?): Map<String, SrsEntry> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, SrsEntry>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val entry = obj.optJSONObject(key) ?: continue
                result[key] = SrsEntry(
                    intervalDays = entry.optInt("intervalDays", 0).coerceAtLeast(0),
                    nextReviewEpochDay = entry.optLong("nextReviewEpochDay", 0L),
                    repetitions = entry.optInt("repetitions", 0).coerceAtLeast(0)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeSrsMap(map: Map<String, SrsEntry>): String {
        val obj = JSONObject()
        map.forEach { (k, entry) ->
            obj.put(
                k,
                JSONObject().apply {
                    put("intervalDays", entry.intervalDays)
                    put("nextReviewEpochDay", entry.nextReviewEpochDay)
                    put("repetitions", entry.repetitions)
                }
            )
        }
        return obj.toString()
    }

    companion object {
        internal fun computeDisplayStreak(
            savedStreak: Int,
            lastDateStr: String?,
            today: LocalDate = LocalDate.now()
        ): Int {
            if (lastDateStr.isNullOrBlank() || savedStreak <= 0) return 0
            val lastDate = runCatching { LocalDate.parse(lastDateStr) }.getOrNull() ?: return 0
            val daysBetween = ChronoUnit.DAYS.between(lastDate, today)
            return if (daysBetween <= 1L) savedStreak else 0
        }

        internal fun computeUpdatedStreak(
            currentStreak: Int,
            lastDateStr: String?,
            today: LocalDate
        ): Int {
            if (lastDateStr.isNullOrBlank()) return 1
            val lastDate = runCatching { LocalDate.parse(lastDateStr) }.getOrNull() ?: return 1
            val daysBetween = ChronoUnit.DAYS.between(lastDate, today)
            return when {
                daysBetween <= 0L -> currentStreak.coerceAtLeast(1)
                daysBetween == 1L -> currentStreak + 1
                else -> 1
            }
        }

        internal fun computeDisplayDailyXp(
            savedDailyXp: Int,
            savedDateStr: String?,
            today: LocalDate = LocalDate.now()
        ): Int {
            if (savedDateStr.isNullOrBlank() || savedDailyXp <= 0) return 0
            val savedDate = runCatching { LocalDate.parse(savedDateStr) }.getOrNull() ?: return 0
            return if (savedDate == today) savedDailyXp else 0
        }

        internal fun resolveUnlockedLessonId(
            currentUnlockedId: String,
            completedLessonIds: Set<String>,
            orderedLessonIds: List<String>
        ): String {
            if (orderedLessonIds.isEmpty()) return currentUnlockedId
            val firstUncompleted = orderedLessonIds.firstOrNull { it !in completedLessonIds }
                ?: orderedLessonIds.last()
            val currentIdx = orderedLessonIds.indexOf(currentUnlockedId)
            val computedIdx = orderedLessonIds.indexOf(firstUncompleted)
            return if (currentIdx >= 0 && currentIdx > computedIdx) currentUnlockedId else firstUncompleted
        }
    }
}
