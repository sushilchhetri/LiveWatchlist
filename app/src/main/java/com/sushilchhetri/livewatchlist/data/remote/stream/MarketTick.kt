package com.sushilchhetri.livewatchlist.data.remote.stream

import java.math.BigDecimal

sealed interface MarketTick {
    val symbol: String

    data class Trade(
        override val symbol: String,
        val price: BigDecimal,
        val tradeTimeMillis: Long,
    ) : MarketTick

    data class DayStats(
        override val symbol: String,
        val close: BigDecimal,
        val open: BigDecimal,
        val high: BigDecimal,
        val low: BigDecimal,
        val quoteVolume: BigDecimal,
        val eventTimeMillis: Long,
    ) : MarketTick
}

sealed interface StreamEvent {
    data object Connecting : StreamEvent
    data object Connected : StreamEvent
    data class Reconnecting(val attempt: Int, val delayMillis: Long) : StreamEvent
    data class Tick(val tick: MarketTick) : StreamEvent
}
