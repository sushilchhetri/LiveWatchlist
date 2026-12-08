package com.sushilchhetri.livewatchlist.domain

import com.sushilchhetri.livewatchlist.domain.model.PriceTrend
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceTrendTest {

    private val bucket = 60_000L

    @Test
    fun `same bucket overwrites the live close`() {
        val trend = PriceTrend.EMPTY
            .record(1.0, atMillis = 0L, bucketMillis = bucket, capacity = 5)
            .record(2.0, atMillis = 30_000L, bucketMillis = bucket, capacity = 5)

        assertEquals(listOf(2.0), trend.closes)
    }

    @Test
    fun `new bucket appends and respects capacity`() {
        val trend = (0 until 5).fold(PriceTrend.EMPTY) { acc, minute ->
            acc.record(minute.toDouble(), atMillis = minute * bucket, bucketMillis = bucket, capacity = 3)
        }

        assertEquals(listOf(2.0, 3.0, 4.0), trend.closes)
        assertEquals(4 * bucket, trend.lastBucketStartMillis)
    }

    @Test
    fun `late event for a closed bucket is ignored`() {
        val trend = PriceTrend.EMPTY.record(5.0, atMillis = 2 * bucket, bucketMillis = bucket, capacity = 3)

        assertEquals(trend, trend.record(1.0, atMillis = bucket, bucketMillis = bucket, capacity = 3))
    }
}
