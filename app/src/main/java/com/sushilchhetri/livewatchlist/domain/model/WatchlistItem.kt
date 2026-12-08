package com.sushilchhetri.livewatchlist.domain.model

data class WatchlistItem(
    val instrument: Instrument,
    val quote: Quote?,
    val direction: PriceDirection,
    val priceTick: Long,
) {

    fun advanceTo(newQuote: Quote?): WatchlistItem {
        if (newQuote == null || newQuote == quote) return this
        val previousPrice = quote?.lastPrice ?: return copy(quote = newQuote)

        return when (newQuote.lastPrice.compareTo(previousPrice)) {
            1 -> copy(quote = newQuote, direction = PriceDirection.UP, priceTick = priceTick + 1)
            -1 -> copy(quote = newQuote, direction = PriceDirection.DOWN, priceTick = priceTick + 1)
            else -> copy(quote = newQuote)
        }
    }

    companion object {
        fun placeholder(instrument: Instrument) = WatchlistItem(
            instrument = instrument,
            quote = null,
            direction = PriceDirection.UNCHANGED,
            priceTick = 0L,
        )
    }
}
