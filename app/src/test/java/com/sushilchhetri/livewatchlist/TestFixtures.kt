package com.sushilchhetri.livewatchlist

import com.sushilchhetri.livewatchlist.data.MarketConfig
import com.sushilchhetri.livewatchlist.domain.model.Instrument
import com.sushilchhetri.livewatchlist.domain.model.PriceTrend
import com.sushilchhetri.livewatchlist.domain.model.Quote
import java.math.BigDecimal

val BTC = Instrument(symbol = "BTCUSDT", baseAsset = "BTC", displayName = "Bitcoin")
val ETH = Instrument(symbol = "ETHUSDT", baseAsset = "ETH", displayName = "Ethereum")

val testConfig = MarketConfig(
    instruments = listOf(BTC, ETH),
    streamBaseUrl = "wss://example.test/stream",
    trendBucketMillis = 60_000L,
    trendCapacity = 3,
)

fun quote(
    symbol: String = BTC.symbol,
    last: String = "100",
    open: String = "100",
    high: String = "110",
    low: String = "90",
    updatedAt: Long = 1_000L,
    trend: PriceTrend = PriceTrend.EMPTY,
) = Quote(
    symbol = symbol,
    lastPrice = BigDecimal(last),
    openPrice = BigDecimal(open),
    highPrice = BigDecimal(high),
    lowPrice = BigDecimal(low),
    quoteVolume = BigDecimal("1000"),
    trend = trend,
    updatedAtMillis = updatedAt,
)
