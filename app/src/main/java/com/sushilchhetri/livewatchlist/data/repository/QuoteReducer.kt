package com.sushilchhetri.livewatchlist.data.repository

import com.sushilchhetri.livewatchlist.data.MarketConfig
import com.sushilchhetri.livewatchlist.data.remote.stream.MarketTick
import com.sushilchhetri.livewatchlist.domain.model.PriceTrend
import com.sushilchhetri.livewatchlist.domain.model.Quote
import java.math.BigDecimal

internal class QuoteReducer(private val config: MarketConfig) {

    fun reduce(book: Map<String, Quote>, tick: MarketTick): Map<String, Quote> {
        val current = book[tick.symbol]
        val updated = when (tick) {
            is MarketTick.Trade -> applyTrade(current, tick)
            is MarketTick.DayStats -> applyDayStats(current, tick)
        }
        return if (updated === current) book else book + (tick.symbol to updated)
    }

    fun mergeSnapshot(book: Map<String, Quote>, snapshot: Quote): Map<String, Quote> {
        val current = book[snapshot.symbol]
        val merged = if (current == null || snapshot.updatedAtMillis >= current.updatedAtMillis) {
            snapshot
        } else {
            current.copy(
                openPrice = snapshot.openPrice,
                highPrice = snapshot.highPrice.max(current.lastPrice),
                lowPrice = snapshot.lowPrice.min(current.lastPrice),
                quoteVolume = snapshot.quoteVolume,
                trend = snapshot.trend.record(
                    price = current.lastPrice.toDouble(),
                    atMillis = current.updatedAtMillis,
                    bucketMillis = config.trendBucketMillis,
                    capacity = config.trendCapacity,
                ),
            )
        }
        return book + (snapshot.symbol to merged)
    }

    private fun applyTrade(current: Quote?, trade: MarketTick.Trade): Quote {
        if (current == null) {
            return Quote(
                symbol = trade.symbol,
                lastPrice = trade.price,
                openPrice = trade.price,
                highPrice = trade.price,
                lowPrice = trade.price,
                quoteVolume = BigDecimal.ZERO,
                trend = PriceTrend.EMPTY.recordTrade(trade),
                updatedAtMillis = trade.tradeTimeMillis,
            )
        }
        if (trade.tradeTimeMillis < current.updatedAtMillis) return current // stale / out of order

        return current.copy(
            lastPrice = trade.price,
            highPrice = current.highPrice.max(trade.price),
            lowPrice = current.lowPrice.min(trade.price),
            trend = current.trend.recordTrade(trade),
            updatedAtMillis = trade.tradeTimeMillis,
        )
    }

    private fun applyDayStats(current: Quote?, stats: MarketTick.DayStats): Quote =
        current?.copy(
            openPrice = stats.open,
            highPrice = stats.high,
            lowPrice = stats.low,
            quoteVolume = stats.quoteVolume,
        ) ?: Quote(
            symbol = stats.symbol,
            lastPrice = stats.close,
            openPrice = stats.open,
            highPrice = stats.high,
            lowPrice = stats.low,
            quoteVolume = stats.quoteVolume,
            trend = PriceTrend.EMPTY,
            updatedAtMillis = stats.eventTimeMillis,
        )

    private fun PriceTrend.recordTrade(trade: MarketTick.Trade): PriceTrend = record(
        price = trade.price.toDouble(),
        atMillis = trade.tradeTimeMillis,
        bucketMillis = config.trendBucketMillis,
        capacity = config.trendCapacity,
    )
}
