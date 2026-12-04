package com.rezekoard.habitquest.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PeriodSummaryTest {
    private val monday = LocalDate.of(2026, 10, 19)
    private val habit = Habit(1, "Lari", "Olahraga", 3, "km", startedOn = monday,
        plans = listOf(HabitPlan(monday, 3, "km", 21)))

    @Test fun summaryUsesScheduledDatesAndRetainsArchivedActivity() {
        val archived = habit.copy(isArchived = true, plans = habit.plans + HabitPlan(monday.plusDays(2), 3, "km", 0))
        val records = listOf(DailyHabitProgress(1, monday, 3, 3), DailyHabitProgress(1, monday.plusDays(2), 3, 1))
        val result = summarizePeriod(listOf(archived), records, monday, monday.plusDays(6), monday.plusDays(6))
        assertEquals(PeriodSummary(1, 2, 2, 20), result)
        assertEquals(50, result.percent)
    }

    @Test fun currentWeekComparesEqualElapsedDays() {
        val today = monday.plusDays(8) // Tuesday of next week.
        val records = listOf(DailyHabitProgress(1, monday, 3, 3), DailyHabitProgress(1, monday.plusDays(7), 3, 3))
        val result = comparePeriods(listOf(habit), records, today, monthly = false, offset = 0)
        assertEquals(1, result.current.scheduled)
        assertEquals(1, result.previous.scheduled)
        assertEquals(0, result.difference)
    }

    @Test fun monthComparisonClampsToPreviousMonthAndSkipsFutureDates() {
        val start = LocalDate.of(2026, 1, 1)
        val daily = habit.copy(startedOn = start, plans = listOf(HabitPlan(start, 3, "km", 127)))
        val result = comparePeriods(listOf(daily), emptyList(), LocalDate.of(2026, 3, 31), monthly = true, offset = 0)
        assertEquals(31, result.current.scheduled)
        assertEquals(28, result.previous.scheduled)
        val running = comparePeriods(listOf(daily), emptyList(), LocalDate.of(2026, 3, 5), monthly = true, offset = 0)
        assertEquals(5, running.current.scheduled)
        assertEquals(5, running.previous.scheduled)
        val completedFebruary = comparePeriods(listOf(daily), emptyList(), LocalDate.of(2026, 3, 5), monthly = true, offset = 1)
        assertEquals(28, completedFebruary.current.scheduled)
        assertEquals(31, completedFebruary.previous.scheduled)
    }

    @Test fun emptyPeriodsHaveNoMisleadingComparison() {
        val result = comparePeriods(emptyList(), emptyList(), monday, monthly = false, offset = 1)
        assertEquals(0, result.current.percent)
        assertNull(result.difference)
    }

    private val daily = habit.copy(id = 2, startedOn = LocalDate.of(2026, 11, 2), plans = listOf(HabitPlan(LocalDate.of(2026, 11, 2), 3, "km", 127)))

    @Test fun weekHasOneSlicePerDayAndFutureDaysStayEmpty() {
        val start = LocalDate.of(2026, 11, 16)
        val today = start.plusDays(2)
        val slices = slicePeriod(listOf(daily), listOf(DailyHabitProgress(2, start, 3, 3), DailyHabitProgress(2, start.plusDays(1), 3, 1)), start, start.plusDays(6), monthly = false, today = today)
        assertEquals(7, slices.size)
        assertEquals(listOf(1 to 1, 0 to 1, 0 to 1, 0 to 0, 0 to 0, 0 to 0, 0 to 0), slices.map { it.summary.completed to it.summary.scheduled })
    }

    @Test fun monthSlicesFollowCalendarWeeksWithoutLeavingTheMonth() {
        val start = LocalDate.of(2026, 11, 1) // A Sunday, so the first slice is a single day.
        val end = LocalDate.of(2026, 11, 30)
        val slices = slicePeriod(listOf(daily), emptyList(), start, end, monthly = true, today = end)
        assertEquals(listOf(1 to 1, 2 to 8, 9 to 15, 16 to 22, 23 to 29, 30 to 30), slices.map { it.start.dayOfMonth to it.end.dayOfMonth })
        assertEquals(listOf(0, 7, 7, 7, 7, 1), slices.map { it.summary.scheduled })
    }

    @Test fun slicesAddUpToTheWholePeriod() {
        val start = LocalDate.of(2026, 11, 1)
        val end = LocalDate.of(2026, 11, 30)
        val today = LocalDate.of(2026, 11, 18)
        val habits = listOf(daily, habit)
        val records = (2..18).filter { it % 3 != 0 }.map { DailyHabitProgress(2, start.withDayOfMonth(it), 3, 3) } +
            listOf(DailyHabitProgress(1, start.withDayOfMonth(4), 3, 3), DailyHabitProgress(1, start.withDayOfMonth(6), 3, 2), DailyHabitProgress(2, LocalDate.of(2026, 10, 31), 3, 3))
        val whole = summarizePeriod(habits, records, start, end, today)
        val slices = slicePeriod(habits, records, start, end, monthly = true, today = today).map { it.summary }
        assertEquals(whole, PeriodSummary(slices.sumOf { it.completed }, slices.sumOf { it.scheduled }, slices.sumOf { it.activeDays }, slices.sumOf { it.xp }))
        assertTrue(whole.completed > 0)
    }
}
