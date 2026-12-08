package com.sushilchhetri.livewatchlist.data

import com.sushilchhetri.livewatchlist.domain.model.Instrument


data class MarketConfig(
    val instruments: List<Instrument>,
    val streamBaseUrl: String,
    val uiFrameMillis: Long = 250L,
    val persistIntervalMillis: Long = 5_000L,
    val stopTimeoutMillis: Long = 5_000L,
    val trendBucketMillis: Long = 60_000L,
    val trendCapacity: Int = 60,
)
