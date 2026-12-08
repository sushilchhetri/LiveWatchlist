package com.sushilchhetri.livewatchlist.data.remote.stream

import javax.inject.Inject
import kotlin.math.min
import kotlin.random.Random

class BackoffPolicy(
    private val baseDelayMillis: Long = 1_000L,
    private val maxDelayMillis: Long = 30_000L,
    private val random: Random = Random.Default,
) {
    @Inject constructor() : this(1_000L, 30_000L, Random.Default)

    fun delayFor(attempt: Int): Long {
        require(attempt >= 1) { "attempt starts at 1" }
        val exponential = baseDelayMillis shl min(attempt - 1, MAX_SHIFT)
        val capped = min(exponential, maxDelayMillis)
        return (capped * (0.5 + random.nextDouble() * 0.5)).toLong()
    }

    private companion object {
        const val MAX_SHIFT = 16
    }
}
