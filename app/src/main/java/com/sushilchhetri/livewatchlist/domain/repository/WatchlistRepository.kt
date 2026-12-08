package com.sushilchhetri.livewatchlist.domain.repository

import com.sushilchhetri.livewatchlist.domain.model.ConnectionStatus
import com.sushilchhetri.livewatchlist.domain.model.Instrument
import com.sushilchhetri.livewatchlist.domain.model.Quote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WatchlistRepository {

    val instruments: List<Instrument>
    val connectionStatus: StateFlow<ConnectionStatus>
    fun observeQuotes(): Flow<Map<String, Quote>>
}
