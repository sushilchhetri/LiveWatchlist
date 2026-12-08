package com.sushilchhetri.livewatchlist.domain.usecase

import com.sushilchhetri.livewatchlist.domain.model.WatchlistItem
import com.sushilchhetri.livewatchlist.domain.repository.WatchlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.scan
import javax.inject.Inject


class ObserveWatchlistUseCase @Inject constructor(
    private val repository: WatchlistRepository,
) {
    operator fun invoke(): Flow<List<WatchlistItem>> {
        val placeholders = repository.instruments.map(WatchlistItem::placeholder)
        return repository.observeQuotes().scan(placeholders) { previous, quotes ->
            previous.map { item -> item.advanceTo(quotes[item.instrument.symbol]) }
        }
    }
}
