package com.sushilchhetri.livewatchlist.domain.model


data class PriceTrend(
    val closes: List<Double>,
    val lastBucketStartMillis: Long,
) {

    fun record(price: Double, atMillis: Long, bucketMillis: Long, capacity: Int): PriceTrend {
        val bucketStart = atMillis - atMillis % bucketMillis
        return when {
            closes.isEmpty() || bucketStart > lastBucketStartMillis ->
                PriceTrend((closes + price).takeLast(capacity), bucketStart)

            bucketStart == lastBucketStartMillis ->
                copy(closes = closes.dropLast(1) + price)

            else -> this // Late event for an already closed bucket: ignore.
        }
    }

    companion object {
        val EMPTY = PriceTrend(closes = emptyList(), lastBucketStartMillis = 0L)
    }
}
