package com.chinoisfacile.mandarin.domain.time

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StudyTimeAggregatorTest {

    private val today = LocalDate.of(2026, 12, 10)

    private val sampleEntries = listOf(
        DailyStudyTime("2026-12-10", 900L), // today: 15m
        DailyStudyTime("2026-12-09", 1_800L), // week: 30m
        DailyStudyTime("2026-12-04", 3_600L), // week boundary (today - 6): 1h
        DailyStudyTime("2026-12-03", 1_200L), // same month, outside 7-day window: 20m
        DailyStudyTime("2026-11-15", 7_200L), // same year, previous month: 2h
        DailyStudyTime("2025-10-01", 3_600L), // previous year: 1h
    )

    @Test
    fun summarize_today_returnsOnlyTodayAndNullAverage() {
        val summary = StudyTimeAggregator.summarize(sampleEntries, StudyTimePeriod.TODAY, today)

        assertEquals(StudyTimePeriod.TODAY, summary.period)
        assertEquals(900L, summary.totalSeconds)
        assertNull(summary.averagePerDaySeconds)
        assertEquals(1, summary.activeDaysCount)
    }

    @Test
    fun summarize_week_includesRollingSevenDaysInclusive() {
        val summary = StudyTimeAggregator.summarize(sampleEntries, StudyTimePeriod.WEEK, today)

        assertEquals(6_300L, summary.totalSeconds) // 900 + 1800 + 3600
        assertEquals(900L, summary.averagePerDaySeconds) // 6300 / 7
        assertEquals(3, summary.activeDaysCount)
    }

    @Test
    fun summarize_month_includesCurrentCalendarMonth() {
        val summary = StudyTimeAggregator.summarize(sampleEntries, StudyTimePeriod.MONTH, today)

        assertEquals(7_500L, summary.totalSeconds) // 6300 + 1200
        assertEquals(750L, summary.averagePerDaySeconds) // 7500 / 10 days elapsed in Dec
        assertEquals(4, summary.activeDaysCount)
    }

    @Test
    fun summarize_year_includesCurrentCalendarYear() {
        val summary = StudyTimeAggregator.summarize(sampleEntries, StudyTimePeriod.YEAR, today)

        assertEquals(14_700L, summary.totalSeconds) // 7500 + 7200
        assertEquals(14_700L / today.dayOfYear.toLong(), summary.averagePerDaySeconds)
        assertEquals(5, summary.activeDaysCount)
    }

    @Test
    fun summarize_allTime_includesAllValidEntriesAndComputesSpanAverage() {
        val summary = StudyTimeAggregator.summarize(sampleEntries, StudyTimePeriod.ALL_TIME, today)

        assertEquals(18_300L, summary.totalSeconds)
        assertEquals(6, summary.activeDaysCount)
        val spanDays = java.time.temporal.ChronoUnit.DAYS.between(
            LocalDate.of(2025, 10, 1),
            today,
        ) + 1L
        assertEquals(18_300L / spanDays, summary.averagePerDaySeconds)
    }

    @Test
    fun summarize_ignoresInvalidAndNonPositiveEntriesAndMergesDuplicates() {
        val dirtyEntries = listOf(
            DailyStudyTime("not-a-date", 500L),
            DailyStudyTime("2026-12-10", -120L),
            DailyStudyTime("2026-12-10", 0L),
            DailyStudyTime("2026-12-10", 300L),
            DailyStudyTime("2026-12-10", 600L),
            DailyStudyTime("2026-12-11", 400L), // future relative to today, still counted in all-time
        )

        val todaySummary = StudyTimeAggregator.summarize(dirtyEntries, StudyTimePeriod.TODAY, today)
        assertEquals(900L, todaySummary.totalSeconds)
        assertEquals(1, todaySummary.activeDaysCount)

        assertEquals(1_300L, StudyTimeAggregator.totalAllTimeSeconds(dirtyEntries))
    }

    @Test
    fun formatDuration_formatsZeroSecondsMinutesAndHoursReadable() {
        assertEquals("0m", StudyTimeAggregator.formatDuration(-5L))
        assertEquals("0m", StudyTimeAggregator.formatDuration(0L))
        assertEquals("< 1m", StudyTimeAggregator.formatDuration(45L))
        assertEquals("1m", StudyTimeAggregator.formatDuration(60L))
        assertEquals("24m", StudyTimeAggregator.formatDuration(24 * 60L + 50L))
        assertEquals("1h", StudyTimeAggregator.formatDuration(3_600L))
        assertEquals("3h 15m", StudyTimeAggregator.formatDuration(3 * 3_600L + 15 * 60L))
        assertEquals("128h 40m", StudyTimeAggregator.formatDuration(128 * 3_600L + 40 * 60L))
    }
}
