package com.chinoisfacile.mandarin.domain.time

import android.os.SystemClock
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Tracks active foreground study time using a monotonic clock ([SystemClock.elapsedRealtime])
 * and periodically flushes accumulated seconds to persistent storage.
 */
class StudyTimeTracker(
    private val onPersistDuration: suspend (dateIso: String, deltaSeconds: Long) -> Unit,
    private val scope: CoroutineScope,
    private val elapsedRealtimeMs: () -> Long = { SystemClock.elapsedRealtime() },
    private val todayDateProvider: () -> LocalDate = { LocalDate.now() },
    private val flushIntervalMs: Long = DEFAULT_FLUSH_INTERVAL_MS,
) {
    private val lock = Any()
    private var isForeground: Boolean = false
    private var sessionStartElapsedMs: Long? = null
    private var remainderMs: Long = 0L
    private var tickerJob: Job? = null

    fun onForeground() {
        val nowElapsed = elapsedRealtimeMs()
        synchronized(lock) {
            if (isForeground) return
            isForeground = true
            sessionStartElapsedMs = nowElapsed
            tickerJob?.cancel()
            tickerJob = scope.launch {
                while (isActive) {
                    delay(flushIntervalMs)
                    flushNow()
                }
            }
        }
    }

    fun onBackground() {
        val drained = synchronized(lock) {
            if (!isForeground) return
            tickerJob?.cancel()
            tickerJob = null
            val pending = drainLocked(elapsedRealtimeMs())
            isForeground = false
            sessionStartElapsedMs = null
            pending
        }
        if (drained != null) {
            scope.launch {
                persistSafely(drained.first, drained.second)
            }
        }
    }

    suspend fun flushNow() {
        val drained = synchronized(lock) {
            if (!isForeground) return
            drainLocked(elapsedRealtimeMs())
        } ?: return
        persistSafely(drained.first, drained.second)
    }

    fun resetPendingBuffer() {
        val nowElapsed = elapsedRealtimeMs()
        synchronized(lock) {
            remainderMs = 0L
            sessionStartElapsedMs = if (isForeground) nowElapsed else null
        }
    }

    private fun drainLocked(nowElapsedMs: Long): Pair<String, Long>? {
        val startElapsed = sessionStartElapsedMs ?: run {
            sessionStartElapsedMs = nowElapsedMs
            return null
        }
        val rawDelta = nowElapsedMs - startElapsed
        val deltaMs = when {
            rawDelta <= 0L -> 0L
            rawDelta > MAX_SINGLE_DELTA_MS -> MAX_SINGLE_DELTA_MS
            else -> rawDelta
        }
        sessionStartElapsedMs = nowElapsedMs

        val totalMs = deltaMs + remainderMs
        val wholeSeconds = totalMs / 1_000L
        remainderMs = totalMs % 1_000L
        if (wholeSeconds <= 0L) return null

        val dateIso = todayDateProvider().toString()
        return dateIso to wholeSeconds
    }

    private suspend fun persistSafely(dateIso: String, deltaSeconds: Long) {
        try {
            onPersistDuration(dateIso, deltaSeconds)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            // Avoid crashing lifecycle transitions if persistence fails transiently.
        }
    }

    companion object {
        const val DEFAULT_FLUSH_INTERVAL_MS = 30_000L
        private const val MAX_SINGLE_DELTA_MS = 12L * 3_600L * 1_000L
    }
}
