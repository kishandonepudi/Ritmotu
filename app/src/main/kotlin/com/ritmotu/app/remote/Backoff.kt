package com.ritmotu.app.remote

import javax.inject.Inject
import kotlin.random.Random

/** Reconnect delays from ADR-0004: 0.5 s, doubling, ±20% jitter, never over 30 s. Not thread-safe. */
class Backoff(private val jitter: () -> Double) {
    @Inject constructor() : this({ Random.nextDouble(MIN_JITTER, MAX_JITTER) })

    private var attempt = 0

    /** The delay before the next attempt, in milliseconds. */
    fun next(): Long {
        val base = (FIRST_MS shl attempt.coerceAtMost(MAX_SHIFT)).coerceAtMost(CAP_MS)
        attempt++
        return (base * jitter()).toLong().coerceAtMost(CAP_MS)
    }

    /** Back to the first delay, after a session started. */
    fun reset() {
        attempt = 0
    }

    private companion object {
        const val FIRST_MS = 500L
        const val CAP_MS = 30_000L

        /** 500 shl 6 already passes the cap; stops the shift from overflowing. */
        const val MAX_SHIFT = 6
        const val MIN_JITTER = 0.8
        const val MAX_JITTER = 1.2
    }
}
