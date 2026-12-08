package com.sushilchhetri.livewatchlist.data.remote.stream

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BackoffPolicyTest {

    private val policy = BackoffPolicy(baseDelayMillis = 1_000L, maxDelayMillis = 30_000L, random = Random(7))

    @Test
    fun `delay grows exponentially within jitter bounds`() {
        listOf(1 to 1_000L, 2 to 2_000L, 3 to 4_000L, 4 to 8_000L).forEach { (attempt, ceiling) ->
            val delay = policy.delayFor(attempt)
            assertTrue("attempt $attempt → $delay", delay in (ceiling / 2)..ceiling)
        }
    }

    @Test
    fun `delay is capped`() {
        repeat(50) { assertTrue(policy.delayFor(attempt = 100) <= 30_000L) }
    }
}
