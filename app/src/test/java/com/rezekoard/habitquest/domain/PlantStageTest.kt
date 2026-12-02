package com.rezekoard.habitquest.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PlantStageTest {
    private val today = LocalDate.of(2026, 11, 18)
    private val habit = Habit(1, "Baca", "Belajar", 15, "halaman", startedOn = today.minusDays(40))

    @Test fun stageChangesExactlyAtItsThreshold() {
        assertEquals(PlantStage.SPROUT, plantStage(0))
        assertEquals(PlantStage.SPROUT, plantStage(6))
        assertEquals(PlantStage.LEAF, plantStage(7))
        assertEquals(PlantStage.LEAF, plantStage(13))
        assertEquals(PlantStage.BUD, plantStage(14))
        assertEquals(PlantStage.BUD, plantStage(29))
        assertEquals(PlantStage.BLOOM, plantStage(30))
        assertEquals(PlantStage.BLOOM, plantStage(400))
    }

    @Test fun bloomMatchesTheThirtyDayBadge() {
        val records = (0..29).map { DailyHabitProgress(1, today.minusDays(it.toLong()), 15, 15) }
        assertEquals(PlantStage.BLOOM, plantStage(completedDays(habit, records, today)))
        assertTrue(achievementsFor(summarizeProfile(listOf(habit), records, today)).first { it.id == "month" }.isUnlocked)
    }

    @Test fun onlyCompletedDaysOfThisHabitCountAndMissedDaysDoNotShrinkThePlant() {
        val completed = (20..27).map { DailyHabitProgress(1, today.minusDays(it.toLong()), 15, 15) }
        val ignored = listOf(
            DailyHabitProgress(1, today, 15, 14),
            DailyHabitProgress(1, today.minusDays(1), 15, 0),
            DailyHabitProgress(2, today, 15, 15),
            DailyHabitProgress(1, today.plusDays(1), 15, 15),
            DailyHabitProgress(1, habit.startedOn.minusDays(1), 15, 15),
            completed.first(),
        )
        assertEquals(8, completedDays(habit, completed + ignored, today))
    }
}
