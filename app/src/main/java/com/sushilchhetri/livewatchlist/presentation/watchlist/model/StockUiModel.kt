package com.sushilchhetri.livewatchlist.presentation.watchlist.model

import androidx.compose.runtime.Immutable
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class StockUiModel(
    val symbol: String,
    val ticker: String,
    val name: String,
    val isLoaded: Boolean,
    val priceText: String,
    val changeText: String,
    val highText: String,
    val lowText: String,
    val volumeText: String,
    val sentiment: Sentiment,
    val direction: PriceDirection,
    val tick: Long,
    val trend: ImmutableList<Float>,
) {
    companion object {
        fun loading(symbol: String, ticker: String, name: String) = StockUiModel(
            symbol = symbol,
            ticker = ticker,
            name = name,
            isLoaded = false,
            priceText = "",
            changeText = "",
            highText = "",
            lowText = "",
            volumeText = "",
            sentiment = Sentiment.FLAT,
            direction = PriceDirection.UNCHANGED,
            tick = 0L,
            trend = persistentListOf(),
        )
    }
}

enum class Sentiment { POSITIVE, NEGATIVE, FLAT }
