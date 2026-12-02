package com.rezekoard.habitquest.domain

import java.time.LocalDate

/** Each habit grows one plant. Only completed days count, so a missed day never shrinks it. */
enum class PlantStage(val label: String, val fromDays: Int) {
    SPROUT("Tunas", 0), LEAF("Daun", 7), BUD("Kuncup", 14), BLOOM("Mekar", 30),
}

fun plantStage(completedDays: Int): PlantStage = PlantStage.entries.last { completedDays.coerceAtLeast(0) >= it.fromDays }

fun completedDays(habit: Habit, records: List<DailyHabitProgress>, today: LocalDate): Int = records
    .filter { it.habitId == habit.id && it.isComplete && it.date >= habit.startedOn && it.date <= today }
    .distinctBy { it.date }.size
