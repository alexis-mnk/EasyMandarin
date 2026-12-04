package com.chinoisfacile.mandarin.domain.time

import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudyTimeTrackerTest {

    @Test
    fun foregroundAndBackground_accumulatesSubSecondRemaindersAndIgnoresBackwardClockJump() = runTest {
        var fakeElapsedMs = 10_000L
        val fakeDate = LocalDate.of(2026, 12, 10)
        val persisted = mutableListOf<Pair<String, Long>>()

        val tracker = StudyTimeTracker(
            onPersistDuration = { date, seconds -> persisted += date to seconds },
            scope = backgroundScope,
            elapsedRealtimeMs = { fakeElapsedMs },
            todayDateProvider = { fakeDate },
            flushIntervalMs = 30_000L,
        )

        tracker.onForeground()
        fakeElapsedMs += 1_400L // 1.4s -> flushes 1s, keeps 400ms remainder
        tracker.flushNow()
        assertEquals(listOf("2026-12-10" to 1L), persisted)

        fakeElapsedMs += 1_700L // 1.7s + 0.4s = 2.1s -> flushes 2s, keeps 100ms
        tracker.onBackground()
        runCurrent()
        assertEquals(listOf("2026-12-10" to 1L, "2026-12-10" to 2L), persisted)

        // Clock jump backward while foregrounded should never produce negative seconds
        tracker.onForeground()
        fakeElapsedMs = 5_000L
        tracker.flushNow()
        assertEquals(2, persisted.size)

        fakeElapsedMs += 2_900L // 2.9s + 0.1s remainder = 3s
        tracker.onBackground()
        runCurrent()
        assertEquals(
            listOf("2026-12-10" to 1L, "2026-12-10" to 2L, "2026-12-10" to 3L),
            persisted,
        )
    }

    @Test
    fun periodicTicker_flushesEveryIntervalAndResetClearsBuffer() = runTest {
        var fakeElapsedMs = 0L
        val fakeDate = LocalDate.of(2026, 12, 10)
        val persisted = mutableListOf<Pair<String, Long>>()

        val tracker = StudyTimeTracker(
            onPersistDuration = { date, seconds -> persisted += date to seconds },
            scope = backgroundScope,
            elapsedRealtimeMs = { fakeElapsedMs },
            todayDateProvider = { fakeDate },
            flushIntervalMs = 30_000L,
        )

        tracker.onForeground()
        fakeElapsedMs += 30_000L
        advanceTimeBy(30_000L)
        runCurrent()
        assertEquals(listOf("2026-12-10" to 30L), persisted)

        fakeElapsedMs += 12_000L
        tracker.resetPendingBuffer()
        tracker.onBackground()
        runCurrent()
        assertEquals(1, persisted.size)
    }
}
