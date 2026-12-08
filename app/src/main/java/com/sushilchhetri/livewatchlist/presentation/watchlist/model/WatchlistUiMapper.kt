package com.sushilchhetri.livewatchlist.presentation.watchlist.model

import com.sushilchhetri.livewatchlist.core.format.MarketFormatter
import com.sushilchhetri.livewatchlist.domain.model.ConnectionStatus
import com.sushilchhetri.livewatchlist.domain.model.PriceTrend
import com.sushilchhetri.livewatchlist.domain.model.Quote
import com.sushilchhetri.livewatchlist.domain.model.WatchlistItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import javax.inject.Inject


class WatchlistUiMapper @Inject constructor(
    private val formatter: MarketFormatter,
) {
    private val cache = HashMap<String, Pair<WatchlistItem, StockUiModel>>()

    fun map(items: List<WatchlistItem>): ImmutableList<StockUiModel> =
        items.map { item ->
            val symbol = item.instrument.symbol
            cache[symbol]?.takeIf { (cachedItem, _) -> cachedItem == item }?.second
                ?: toUiModel(item).also { cache[symbol] = item to it }
        }.toImmutableList()

    private fun toUiModel(item: WatchlistItem): StockUiModel {
        val instrument = item.instrument
        val quote = item.quote
            ?: return StockUiModel.loading(instrument.symbol, instrument.baseAsset, instrument.displayName)

        return StockUiModel(
            symbol = instrument.symbol,
            ticker = instrument.baseAsset,
            name = instrument.displayName,
            isLoaded = true,
            priceText = formatter.price(quote.lastPrice),
            changeText = formatter.signedPercent(quote.changePercent),
            highText = formatter.price(quote.highPrice),
            lowText = formatter.price(quote.lowPrice),
            volumeText = formatter.compact(quote.quoteVolume),
            sentiment = quote.sentiment(),
            direction = item.direction,
            tick = item.priceTick,
            trend = quote.trend.normalised(),
        )
    }

    private fun Quote.sentiment(): Sentiment = when (changePercent.signum()) {
        1 -> Sentiment.POSITIVE
        -1 -> Sentiment.NEGATIVE
        else -> Sentiment.FLAT
    }

    private fun PriceTrend.normalised(): ImmutableList<Float> {
        if (closes.size < 2) return persistentListOf()
        val min = closes.min()
        val range = closes.max() - min
        return closes.map { close ->
            if (range == 0.0) 0.5f else ((close - min) / range).toFloat()
        }.toImmutableList()
    }
}

internal fun ConnectionStatus.toIndicator(): ConnectionIndicator = when (this) {
    ConnectionStatus.Live -> ConnectionIndicator.LIVE
    ConnectionStatus.Connecting -> ConnectionIndicator.CONNECTING
    is ConnectionStatus.Reconnecting -> ConnectionIndicator.RECONNECTING
    ConnectionStatus.Offline -> ConnectionIndicator.OFFLINE
}
