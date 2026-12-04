package com.rezekoard.habitquest.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class FreeDaysTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private fun at(month: Int, day: Int, hour: Int = 8, minute: Int = 0): Instant = LocalDateTime.of(2026, month, day, hour, minute).atZone(zone).toInstant()
    private val start = at(10, 5)
    private val now = at(11, 18, 17, 30)
    // The example written in the PRD.
    private val relapses = listOf(
        Relapse(3, at(11, 5, 23, 30), setOf(RelapseTrigger.LATE_NIGHT, RelapseTrigger.SOCIAL_MEDIA)),
        Relapse(1, at(10, 11, 23, 15), setOf(RelapseTrigger.LATE_NIGHT, RelapseTrigger.BORED)),
        Relapse(2, at(10, 20, 22, 40), setOf(RelapseTrigger.LATE_NIGHT, RelapseTrigger.STRESS)),
    )

    @Test fun summaryMatchesTheDocumentedExample() {
        val summary = summarizeFreeDays(start, relapses, now, zone)
        assertEquals(listOf(12, 18, 16, 40, 3), listOf(summary.days, summary.hours, summary.recordDays, summary.totalDays, summary.relapses))
        assertEquals(14, summary.nextTarget)
        assertEquals(Triple(1, PlantStage.LEAF, 20), Triple(summary.blooms, summary.growing, summary.daysToNextBloom))
        assertEquals(listOf(6, 8, 16), freeStretches(start, relapses).map { it.days })
        assertEquals(10, averageFreeDays(freeStretches(start, relapses)))
        assertTrue(isWidening(freeStretches(start, relapses)))
    }

    @Test fun recordingARelapseTodayRestartsTheCountButKeepsTotalRecordAndBlooms() {
        val before = summarizeFreeDays(start, relapses, now, zone)
        val after = summarizeFreeDays(start, relapses + Relapse(4, now), now, zone)
        assertEquals(0, after.days)
        assertEquals(4, after.relapses)
        assertEquals(listOf(before.totalDays, before.recordDays, before.blooms), listOf(after.totalDays, after.recordDays, after.blooms))
        // Two relapses on one date are both counted, but the date is lost only once.
        val sameDate = relapses + Relapse(5, at(11, 5, 12))
        assertEquals(4, summarizeFreeDays(start, sameDate, now, zone).relapses)
        assertEquals(40, summarizeFreeDays(start, sameDate, now, zone).totalDays)
    }

    @Test fun aRelapseAddedForAnEarlierDateLowersTheTotalAndRemovingItRestoresIt() {
        val corrected = relapses + Relapse(4, at(11, 10))
        val summary = summarizeFreeDays(start, corrected, now, zone)
        assertEquals(39, summary.totalDays)
        assertEquals(8, summary.days)
        assertEquals(40, summarizeFreeDays(start, corrected - corrected.last(), now, zone).totalDays)
    }

    @Test fun newCounterStartsAtZeroAndTheRunningStretchCanBeTheRecord() {
        val firstEvening = summarizeFreeDays(start, emptyList(), at(10, 5, 13), zone)
        assertEquals(listOf(0, 5, 0, 0), listOf(firstEvening.days, firstEvening.hours, firstEvening.recordDays, firstEvening.totalDays))
        assertEquals(1, firstEvening.nextTarget)
        // The first day to count is the one after the start, once it has passed.
        assertEquals(0, summarizeFreeDays(start, emptyList(), at(10, 6, 23, 59), zone).totalDays)
        assertEquals(1, summarizeFreeDays(start, emptyList(), at(10, 7, 0, 1), zone).totalDays)
        assertEquals(20, summarizeFreeDays(start, emptyList(), at(10, 25, 9), zone).recordDays)
    }

    @Test fun aDeviceClockSetBackNeverShowsNegativeTime() {
        val summary = summarizeFreeDays(start, relapses, at(10, 1), zone)
        assertEquals(listOf(0, 0, 0), listOf(summary.days, summary.hours, summary.totalDays))
        assertEquals(0f, summary.progress)
    }

    @Test fun targetsFollowTheDocumentedSteps() {
        assertEquals(listOf(1, 3, 7, 14, 30, 60, 90, 120, 120, 150), listOf(0, 1, 3, 12, 14, 30, 89, 90, 119, 120).map(::nextFreeDayTarget))
    }

    @Test fun calendarAgreesWithTheTotal() {
        val startDate = LocalDate.of(2026, 10, 5)
        val today = LocalDate.of(2026, 11, 18)
        val dates = relapses.map { it.at.atZone(zone).toLocalDate() }.toSet()
        val statuses = generateSequence(LocalDate.of(2026, 10, 1)) { it.plusDays(1) }.takeWhile { it <= LocalDate.of(2026, 11, 30) }.map { freeDayStatus(it, startDate, today, dates) }.toList()
        assertEquals(40, statuses.count { it == FreeDayStatus.FREE })
        assertEquals(3, statuses.count { it == FreeDayStatus.RELAPSE })
        assertEquals(FreeDayStatus.OUTSIDE, freeDayStatus(startDate, startDate, today, dates))
        assertEquals(FreeDayStatus.TODAY, freeDayStatus(today, startDate, today, dates))
        assertEquals(FreeDayStatus.RELAPSE, freeDayStatus(today, startDate, today, dates + today))
    }

    @Test fun patternsNeedThreeRelapses() {
        assertNull(relapsePattern(relapses.take(2), zone))
        assertFalse(isWidening(freeStretches(start, relapses.take(2))))
        assertNull(averageFreeDays(emptyList()))
        val pattern = checkNotNull(relapsePattern(relapses, zone))
        assertEquals(DayPart.LATE to true, pattern.part to pattern.always)
        assertEquals(RelapseTrigger.LATE_NIGHT to 3, pattern.triggers.first())
        assertEquals(RelapseTrigger.LATE_NIGHT, pattern.mainTrigger)
    }

    @Test fun spreadOutRelapsesHaveNoFalsePattern() {
        val mixed = listOf(Relapse(1, at(10, 6, 9)), Relapse(2, at(10, 8, 16), setOf(RelapseTrigger.BORED)), Relapse(3, at(10, 9, 23), setOf(RelapseTrigger.OTHER)), Relapse(4, at(10, 12, 23), setOf(RelapseTrigger.OTHER)))
        val pattern = checkNotNull(relapsePattern(mixed, zone))
        assertNull(pattern.part)
        assertFalse(pattern.always)
        assertNull("'Lainnya' says nothing about what to change", pattern.mainTrigger)
        assertFalse(isWidening(freeStretches(start, listOf(Relapse(1, at(10, 20)), Relapse(2, at(10, 22)), Relapse(3, at(10, 23))))))
    }
}
