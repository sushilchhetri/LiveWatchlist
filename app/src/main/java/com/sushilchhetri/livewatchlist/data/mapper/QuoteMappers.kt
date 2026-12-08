package com.sushilchhetri.livewatchlist.data.mapper

import com.sushilchhetri.livewatchlist.data.local.db.QuoteEntity
import com.sushilchhetri.livewatchlist.data.remote.rest.dto.Ticker24hDto
import com.sushilchhetri.livewatchlist.data.remote.stream.MarketTick
import com.sushilchhetri.livewatchlist.data.remote.stream.dto.AggTradeDto
import com.sushilchhetri.livewatchlist.data.remote.stream.dto.MiniTickerDto
import com.sushilchhetri.livewatchlist.domain.model.PriceTrend
import com.sushilchhetri.livewatchlist.domain.model.Quote
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.math.BigDecimal


internal fun Ticker24hDto.toQuote(trend: PriceTrend) = Quote(
    symbol = symbol,
    lastPrice = BigDecimal(lastPrice),
    openPrice = BigDecimal(openPrice),
    highPrice = BigDecimal(highPrice),
    lowPrice = BigDecimal(lowPrice),
    quoteVolume = BigDecimal(quoteVolume),
    trend = trend,
    updatedAtMillis = closeTime,
)

private const val KLINE_OPEN_TIME = 0
private const val KLINE_CLOSE = 4

internal fun List<JsonArray>.toTrend(): PriceTrend {
    if (isEmpty()) return PriceTrend.EMPTY
    return PriceTrend(
        closes = map { candle -> candle[KLINE_CLOSE].jsonPrimitive.content.toDouble() },
        lastBucketStartMillis = last()[KLINE_OPEN_TIME].jsonPrimitive.long,
    )
}


internal fun AggTradeDto.toTick() = MarketTick.Trade(
    symbol = symbol,
    price = BigDecimal(price),
    tradeTimeMillis = tradeTime,
)

internal fun MiniTickerDto.toTick() = MarketTick.DayStats(
    symbol = symbol,
    close = BigDecimal(close),
    open = BigDecimal(open),
    high = BigDecimal(high),
    low = BigDecimal(low),
    quoteVolume = BigDecimal(quoteVolume),
    eventTimeMillis = eventTime,
)


private const val TREND_SEPARATOR = ","

internal fun Quote.toEntity() = QuoteEntity(
    symbol = symbol,
    lastPrice = lastPrice.toPlainString(),
    openPrice = openPrice.toPlainString(),
    highPrice = highPrice.toPlainString(),
    lowPrice = lowPrice.toPlainString(),
    quoteVolume = quoteVolume.toPlainString(),
    trendCloses = trend.closes.joinToString(TREND_SEPARATOR),
    trendBucketStartMillis = trend.lastBucketStartMillis,
    updatedAtMillis = updatedAtMillis,
)

internal fun QuoteEntity.toDomain() = Quote(
    symbol = symbol,
    lastPrice = BigDecimal(lastPrice),
    openPrice = BigDecimal(openPrice),
    highPrice = BigDecimal(highPrice),
    lowPrice = BigDecimal(lowPrice),
    quoteVolume = BigDecimal(quoteVolume),
    trend = PriceTrend(
        closes = trendCloses.split(TREND_SEPARATOR).mapNotNull(String::toDoubleOrNull),
        lastBucketStartMillis = trendBucketStartMillis,
    ),
    updatedAtMillis = updatedAtMillis,
)
