package com.rezekoard.habitquest.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DayPlanTest {
    private val today = LocalDate.of(2026, 11, 18) // Wednesday
    private val monday = today.minusDays(2)
    private val tuesday = today.minusDays(1)
    private val start = LocalDate.of(2026, 11, 2)
    private val mondayWednesday = 0b0000101

    private val daily = Habit(1, "Baca", "Belajar", 15, "halaman", progress = 6, startedOn = start,
        plans = listOf(HabitPlan(start, 10, "halaman", 127), HabitPlan(today, 15, "halaman", 127)))
    private val workout = Habit(2, "Workout", "Olahraga", 30, "menit", startedOn = start,
        plans = listOf(HabitPlan(start, 30, "menit", mondayWednesday)))
    private val archivedToday = Habit(3, "Gitar", "Kreativitas", 20, "menit", startedOn = start, isArchived = true,
        plans = listOf(HabitPlan(start, 20, "menit", 127), HabitPlan(today, 20, "menit", 0)))
    private val habits = listOf(daily, workout, archivedToday)

    @Test fun todayKeepsLiveProgressAndHidesArchivedHabits() {
        val shown = habitsOn(habits, emptyList(), today, today)
        assertEquals(listOf(1L, 2L), shown.map { it.id })
        assertEquals(6, shown.first().progress)
    }

    @Test fun earlierDateUsesThatDatesPlanAndRecord() {
        val shown = habitsOn(habits, listOf(DailyHabitProgress(1, today, 15, 6), DailyHabitProgress(2, monday, 25, 25)), monday, today)
        assertEquals(listOf(1L, 2L, 3L), shown.map { it.id })
        assertEquals(10 to 0, shown[0].target to shown[0].progress)
        assertTrue(shown[1].isComplete)
        assertEquals(25, shown[1].target)
    }

    @Test fun unscheduledHabitAppearsOnlyWhenItWasWorkedOn() {
        assertFalse(habitsOn(habits, listOf(DailyHabitProgress(2, tuesday, 30, 0)), tuesday, today).any { it.id == 2L })
        assertTrue(habitsOn(habits, listOf(DailyHabitProgress(2, tuesday, 30, 5)), tuesday, today).any { it.id == 2L })
    }

    @Test fun futureDatesAndDatesBeforeTheHabitStartedAreEmpty() {
        assertTrue(habitsOn(habits, emptyList(), today.plusDays(1), today).isEmpty())
        assertTrue(habitsOn(habits, emptyList(), start.minusDays(1), today).isEmpty())
    }
}
