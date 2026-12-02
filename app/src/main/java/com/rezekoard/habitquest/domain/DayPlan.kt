package com.rezekoard.habitquest.domain

import java.time.LocalDate

/**
 * Habits to show for [date], each carrying the target and progress of that date.
 * Today hides archived habits; an earlier date keeps them if they were scheduled or worked on then.
 */
fun habitsOn(habits: List<Habit>, records: List<DailyHabitProgress>, date: LocalDate, today: LocalDate): List<Habit> {
    if (date > today) return emptyList()
    if (date == today) return habits.filter { !it.isArchived && it.isScheduledOn(date) }
    val byHabit = records.filter { it.date == date }.associateBy { it.habitId }
    return habits.mapNotNull { habit ->
        val record = byHabit[habit.id]
        if (!habit.isScheduledOn(date) && (record?.amount ?: 0) == 0) null
        else habit.copy(target = record?.target ?: habit.planOn(date).target, progress = record?.amount ?: 0)
    }
}
