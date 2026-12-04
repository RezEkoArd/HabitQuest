package com.rezekoard.habitquest.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** A private count of days without PMO. It stands apart from habits and never affects XP, levels, or badges. */
data class FreeDayCounter(
    val alias: String, val startedAt: Instant,
    val locked: Boolean = true, val onToday: Boolean = true, val hideCount: Boolean = false, val inBackup: Boolean = false,
)

enum class RelapseTrigger(val label: String) {
    LATE_NIGHT("Larut malam"), ALONE("Sendirian"), BORED("Bosan"), STRESS("Stres"),
    SOCIAL_MEDIA("Media sosial"), SAD("Sedih"), OTHER("Lainnya"),
}

data class Relapse(val id: Long, val at: Instant, val triggers: Set<RelapseTrigger> = emptySet(), val note: String = "")

/** Time free of relapse that [endedBy] closed. */
data class FreeStretch(val from: Instant, val endedBy: Relapse) {
    val duration: Duration get() = Duration.between(from, endedBy.at)
    val days: Int get() = duration.toDays().toInt()
}

data class FreeDaySummary(val since: Instant, val elapsed: Duration, val recordDays: Int, val totalDays: Int, val relapses: Int) {
    val days: Int get() = elapsed.toDays().toInt()
    /** Hours past the last full day. */
    val hours: Int get() = (elapsed.toHours() % 24).toInt()
    val nextTarget: Int get() = nextFreeDayTarget(days)
    val progress: Float get() = (elapsed.toMinutes().toFloat() / (nextTarget * 24 * 60)).coerceIn(0f, 1f)
    val blooms: Int get() = totalDays / PlantStage.BLOOM.fromDays
    val growing: PlantStage get() = plantStage(totalDays % PlantStage.BLOOM.fromDays)
    val daysToNextBloom: Int get() = PlantStage.BLOOM.fromDays - totalDays % PlantStage.BLOOM.fromDays
}

fun nextFreeDayTarget(days: Int): Int = listOf(1, 3, 7, 14, 30, 60, 90).firstOrNull { it > days } ?: ((days / 30 + 1) * 30)

fun freeStretches(startedAt: Instant, relapses: List<Relapse>): List<FreeStretch> {
    var from = startedAt
    return relapses.sortedBy { it.at }.map { relapse -> FreeStretch(from, relapse).also { from = relapse.at } }
}

enum class FreeDayStatus(val label: String) { FREE("Bebas"), RELAPSE("Relapse"), TODAY("Hari ini"), OUTSIDE("Tidak dihitung") }

/**
 * A date is free once it has fully passed without a relapse. The start date is incomplete, so counting begins the day after.
 * Because today never counts yet, recording a relapse today cannot lower the total.
 */
fun freeDayStatus(date: LocalDate, startDate: LocalDate, today: LocalDate, relapseDates: Set<LocalDate>): FreeDayStatus = when {
    date in relapseDates -> FreeDayStatus.RELAPSE
    date == today -> FreeDayStatus.TODAY
    date > startDate && date < today -> FreeDayStatus.FREE
    else -> FreeDayStatus.OUTSIDE
}

fun summarizeFreeDays(startedAt: Instant, relapses: List<Relapse>, now: Instant, zone: ZoneId): FreeDaySummary {
    val stretches = freeStretches(startedAt, relapses)
    val since = stretches.lastOrNull()?.endedBy?.at ?: startedAt
    val elapsed = Duration.between(since, now).coerceAtLeast(Duration.ZERO)
    val startDate = startedAt.atZone(zone).toLocalDate()
    val today = now.atZone(zone).toLocalDate()
    val passed = (ChronoUnit.DAYS.between(startDate, today) - 1).coerceAtLeast(0).toInt()
    val relapseDates = relapses.map { it.at.atZone(zone).toLocalDate() }.filter { it > startDate && it < today }.distinct().size
    return FreeDaySummary(
        since, elapsed, recordDays = maxOf(stretches.maxOfOrNull { it.days } ?: 0, elapsed.toDays().toInt()),
        totalDays = passed - relapseDates, relapses = relapses.size,
    )
}

/** Average of the stretches that have ended; the running one is still growing. */
fun averageFreeDays(stretches: List<FreeStretch>): Int? =
    if (stretches.isEmpty()) null else (stretches.sumOf { it.duration.toMinutes() } / stretches.size / (24 * 60)).toInt()

/** Conclusions need at least this many relapses, so one bad week is not read as a pattern. */
const val PATTERN_MINIMUM = 3

fun isWidening(stretches: List<FreeStretch>): Boolean =
    stretches.size >= PATTERN_MINIMUM && stretches.takeLast(PATTERN_MINIMUM).zipWithNext().all { (earlier, later) -> later.duration > earlier.duration }

enum class DayPart(val label: String, val hours: String) {
    MORNING("pagi", "04.00–11.00"), NOON("siang", "11.00–15.00"), AFTERNOON("sore", "15.00–18.00"), EVENING("malam", "18.00–22.00"), LATE("larut malam", "22.00–04.00"),
}

fun dayPart(hour: Int): DayPart = when (hour) {
    in 4..10 -> DayPart.MORNING; in 11..14 -> DayPart.NOON; in 15..17 -> DayPart.AFTERNOON; in 18..21 -> DayPart.EVENING; else -> DayPart.LATE
}

/** [part] is where most relapses fall, or null when they are spread out. [always] means every one of them. */
data class RelapsePattern(val part: DayPart?, val always: Boolean, val triggers: List<Pair<RelapseTrigger, Int>>) {
    /** Most frequent trigger, once it has come back at least once. */
    val mainTrigger: RelapseTrigger? get() = triggers.firstOrNull { it.first != RelapseTrigger.OTHER && it.second > 1 }?.first
}

fun relapsePattern(relapses: List<Relapse>, zone: ZoneId): RelapsePattern? {
    if (relapses.size < PATTERN_MINIMUM) return null
    val top = relapses.groupingBy { dayPart(it.at.atZone(zone).hour) }.eachCount().maxBy { it.value }
    val triggers = relapses.flatMap { it.triggers }.groupingBy { it }.eachCount().toList().sortedWith(compareByDescending<Pair<RelapseTrigger, Int>> { it.second }.thenBy { it.first })
    return RelapsePattern(top.key.takeIf { top.value * 2 > relapses.size }, top.value == relapses.size, triggers)
}
