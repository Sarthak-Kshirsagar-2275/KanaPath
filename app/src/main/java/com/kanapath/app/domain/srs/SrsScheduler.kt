package com.kanapath.app.domain.srs

import com.kanapath.app.data.model.SrsEntry
import java.time.LocalDate

/**
 * Leitner-style spaced repetition scheduler:
 * Correct answers advance through intervals 1d -> 3d -> 7d -> 14d -> 30d.
 * Incorrect answers reset repetitions to 0 and schedule immediate review (today).
 */
object SrsScheduler {

    private val intervals = intArrayOf(1, 3, 7, 14, 30)

    fun nextEntry(
        current: SrsEntry?,
        isCorrect: Boolean,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): SrsEntry {
        if (!isCorrect) {
            return SrsEntry(
                intervalDays = 0,
                nextReviewEpochDay = todayEpochDay,
                repetitions = 0
            )
        }
        val nextReps = (current?.repetitions ?: 0) + 1
        val nextInterval = intervals[(nextReps - 1).coerceIn(0, intervals.lastIndex)]
        return SrsEntry(
            intervalDays = nextInterval,
            nextReviewEpochDay = todayEpochDay + nextInterval,
            repetitions = nextReps
        )
    }

    fun getDueIds(
        schedule: Map<String, SrsEntry>,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): List<String> = schedule.entries
        .filter { it.value.nextReviewEpochDay <= todayEpochDay }
        .sortedBy { it.value.nextReviewEpochDay }
        .map { it.key }
}
