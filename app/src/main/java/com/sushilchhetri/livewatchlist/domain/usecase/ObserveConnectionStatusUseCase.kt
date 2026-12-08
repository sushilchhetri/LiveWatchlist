package com.sushilchhetri.livewatchlist.domain.usecase

import com.sushilchhetri.livewatchlist.domain.model.ConnectionStatus
import com.sushilchhetri.livewatchlist.domain.repository.WatchlistRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveConnectionStatusUseCase @Inject constructor(
    private val repository: WatchlistRepository,
) {
    operator fun invoke(): StateFlow<ConnectionStatus> = repository.connectionStatus
}
