package com.kanapath.app.domain.srs

import com.kanapath.app.data.model.SrsEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class SrsSchedulerTest {

    @Test
    fun correctAnswersAdvanceIntervalsAndMistakesResetToToday() {
        val day0 = 20_000L
        val e1 = SrsScheduler.nextEntry(null, isCorrect = true, todayEpochDay = day0)
        assertEquals(1, e1.intervalDays)
        assertEquals(day0 + 1, e1.nextReviewEpochDay)
        assertEquals(1, e1.repetitions)

        val e2 = SrsScheduler.nextEntry(e1, isCorrect = true, todayEpochDay = day0 + 1)
        assertEquals(3, e2.intervalDays)
        assertEquals(day0 + 4, e2.nextReviewEpochDay)
        assertEquals(2, e2.repetitions)

        val reset = SrsScheduler.nextEntry(e2, isCorrect = false, todayEpochDay = day0 + 4)
        assertEquals(0, reset.intervalDays)
        assertEquals(day0 + 4, reset.nextReviewEpochDay)
        assertEquals(0, reset.repetitions)
    }

    @Test
    fun getDueIdsReturnsOnlyDueEntriesSortedOldestFirst() {
        val today = 20_010L
        val schedule = mapOf(
            "ex_future" to SrsEntry(3, today + 2, 2),
            "ex_today" to SrsEntry(1, today, 1),
            "ex_overdue" to SrsEntry(1, today - 2, 1)
        )
        assertEquals(listOf("ex_overdue", "ex_today"), SrsScheduler.getDueIds(schedule, today))
    }
}
