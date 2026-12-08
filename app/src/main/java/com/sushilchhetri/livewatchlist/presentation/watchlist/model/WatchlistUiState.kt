package com.sushilchhetri.livewatchlist.presentation.watchlist.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.sushilchhetri.livewatchlist.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class WatchlistUiState(
    val spotlight: ImmutableList<StockUiModel> = persistentListOf(),
    val stocks: ImmutableList<StockUiModel> = persistentListOf(),
    val filter: WatchlistFilter = WatchlistFilter.ALL,
    val connection: ConnectionIndicator = ConnectionIndicator.CONNECTING,
    val backgroundTickerEnabled: Boolean = false,
    val deviceCompromised: Boolean = false,
)

enum class WatchlistFilter(@StringRes val label: Int) {
    ALL(R.string.watchlist_filter_all),
    GAINERS(R.string.watchlist_filter_gainers),
    LOSERS(R.string.watchlist_filter_losers);

    fun matches(stock: StockUiModel): Boolean = when (this) {
        ALL -> true
        GAINERS -> stock.sentiment == Sentiment.POSITIVE
        LOSERS -> stock.sentiment == Sentiment.NEGATIVE
    }
}

enum class ConnectionIndicator(@StringRes val label: Int) {
    LIVE(R.string.connection_live),
    CONNECTING(R.string.connection_connecting),
    RECONNECTING(R.string.connection_reconnecting),
    OFFLINE(R.string.connection_offline),
}

sealed interface WatchlistEvent {
    data class ShowMessage(@StringRes val message: Int) : WatchlistEvent
}
