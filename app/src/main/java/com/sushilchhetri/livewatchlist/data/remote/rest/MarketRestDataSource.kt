package com.sushilchhetri.livewatchlist.data.remote.rest

import com.sushilchhetri.livewatchlist.data.MarketConfig
import com.sushilchhetri.livewatchlist.data.mapper.toQuote
import com.sushilchhetri.livewatchlist.data.mapper.toTrend
import com.sushilchhetri.livewatchlist.domain.model.PriceTrend
import com.sushilchhetri.livewatchlist.domain.model.Quote
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import javax.inject.Inject

interface MarketRestDataSource {
    suspend fun fetchSnapshot(symbols: List<String>): List<Quote>
}

class BinanceRestDataSource @Inject constructor(
    private val api: BinanceRestApi,
    private val config: MarketConfig,
) : MarketRestDataSource {

    override suspend fun fetchSnapshot(symbols: List<String>): List<Quote> = coroutineScope {
        val tickersDeferred = async { api.ticker24h(symbols.toJsonArrayParam()) }
        val trendsDeferred = symbols.map { symbol ->
            async { symbol to fetchTrend(symbol) }
        }

        val trends = trendsDeferred.awaitAll().toMap()
        tickersDeferred.await().map { dto ->
            dto.toQuote(trend = trends[dto.symbol] ?: PriceTrend.EMPTY)
        }
    }

    private suspend fun fetchTrend(symbol: String): PriceTrend =
        api.klines(symbol = symbol, interval = KLINE_INTERVAL, limit = config.trendCapacity).toTrend()

    private fun List<String>.toJsonArrayParam(): String =
        JsonArray(map { symbol -> JsonPrimitive(symbol) }).toString()

    private companion object {
        const val KLINE_INTERVAL = "1m"
    }
}
