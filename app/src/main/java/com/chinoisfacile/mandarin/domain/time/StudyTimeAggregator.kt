package com.chinoisfacile.mandarin.domain.time

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class StudyTimePeriod {
    TODAY,
    WEEK,
    MONTH,
    YEAR,
    ALL_TIME,
}

@Immutable
data class DailyStudyTime(
    val date: String,
    val durationSeconds: Long,
)

@Immutable
data class StudyTimeSummary(
    val period: StudyTimePeriod,
    val totalSeconds: Long,
    val averagePerDaySeconds: Long?,
    val activeDaysCount: Int,
)

object StudyTimeAggregator {

    fun summarize(
        entries: List<DailyStudyTime>,
        period: StudyTimePeriod,
        today: LocalDate = LocalDate.now(),
    ): StudyTimeSummary {
        val totalsByDate = parseAndAggregateByDate(entries)
        if (totalsByDate.isEmpty()) {
            return StudyTimeSummary(
                period = period,
                totalSeconds = 0L,
                averagePerDaySeconds = if (period == StudyTimePeriod.TODAY) null else 0L,
                activeDaysCount = 0,
            )
        }

        val rangeStart: LocalDate? = when (period) {
            StudyTimePeriod.TODAY -> today
            StudyTimePeriod.WEEK -> today.minusDays(6L)
            StudyTimePeriod.MONTH -> today.withDayOfMonth(1)
            StudyTimePeriod.YEAR -> today.withDayOfYear(1)
            StudyTimePeriod.ALL_TIME -> null
        }

        val filteredEntries = totalsByDate.entries.filter { (date, _) ->
            when {
                rangeStart != null -> !date.isBefore(rangeStart) && !date.isAfter(today)
                else -> true
            }
        }

        val totalSeconds = filteredEntries.sumOf { it.value }
        val activeDaysCount = filteredEntries.count { it.value > 0L }

        val averagePerDaySeconds: Long? = when (period) {
            StudyTimePeriod.TODAY -> null
            StudyTimePeriod.WEEK -> totalSeconds / 7L
            StudyTimePeriod.MONTH -> totalSeconds / today.dayOfMonth.coerceAtLeast(1).toLong()
            StudyTimePeriod.YEAR -> totalSeconds / today.dayOfYear.coerceAtLeast(1).toLong()
            StudyTimePeriod.ALL_TIME -> {
                val earliest = filteredEntries.minOfOrNull { it.key }
                if (earliest == null || totalSeconds <= 0L) {
                    0L
                } else {
                    val effectiveEnd = maxOf(today, earliest)
                    val spanDays = (ChronoUnit.DAYS.between(earliest, effectiveEnd) + 1L)
                        .coerceAtLeast(1L)
                    totalSeconds / spanDays
                }
            }
        }

        return StudyTimeSummary(
            period = period,
            totalSeconds = totalSeconds,
            averagePerDaySeconds = averagePerDaySeconds,
            activeDaysCount = activeDaysCount,
        )
    }

    fun totalAllTimeSeconds(entries: List<DailyStudyTime>): Long {
        return parseAndAggregateByDate(entries).values.sum()
    }

    fun formatDuration(seconds: Long): String {
        if (seconds <= 0L) return "0m"
        if (seconds < 60L) return "< 1m"
        val totalMinutes = seconds / 60L
        if (totalMinutes < 60L) return "${totalMinutes}m"
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return if (minutes == 0L) {
            "${hours}h"
        } else {
            "${hours}h ${minutes}m"
        }
    }

    private fun parseAndAggregateByDate(entries: List<DailyStudyTime>): Map<LocalDate, Long> {
        if (entries.isEmpty()) return emptyMap()
        val totals = LinkedHashMap<LocalDate, Long>()
        for (entry in entries) {
            if (entry.durationSeconds <= 0L) continue
            val parsedDate = runCatching { LocalDate.parse(entry.date.trim()) }.getOrNull() ?: continue
            totals[parsedDate] = (totals[parsedDate] ?: 0L) + entry.durationSeconds
        }
        return totals
    }
}
