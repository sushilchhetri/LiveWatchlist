package com.sushilchhetri.livewatchlist.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sushilchhetri.livewatchlist.R
import com.sushilchhetri.livewatchlist.core.di.DefaultDispatcher
import com.sushilchhetri.livewatchlist.core.di.IoDispatcher
import com.sushilchhetri.livewatchlist.core.security.DeviceIntegrityChecker
import com.sushilchhetri.livewatchlist.domain.usecase.ObserveBackgroundTickerUseCase
import com.sushilchhetri.livewatchlist.domain.usecase.ObserveConnectionStatusUseCase
import com.sushilchhetri.livewatchlist.domain.usecase.ObserveWatchlistUseCase
import com.sushilchhetri.livewatchlist.domain.usecase.SetBackgroundTickerUseCase
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistEvent
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistFilter
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistUiMapper
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistUiState
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.toIndicator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    observeWatchlist: ObserveWatchlistUseCase,
    observeConnectionStatus: ObserveConnectionStatusUseCase,
    observeBackgroundTicker: ObserveBackgroundTickerUseCase,
    private val setBackgroundTicker: SetBackgroundTickerUseCase,
    integrityChecker: DeviceIntegrityChecker,
    uiMapper: WatchlistUiMapper,
    @DefaultDispatcher defaultDispatcher: CoroutineDispatcher,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(WatchlistFilter.ALL)

    private val eventChannel = Channel<WatchlistEvent>(Channel.BUFFERED)
    val events: Flow<WatchlistEvent> = eventChannel.receiveAsFlow()

    private val stocks = observeWatchlist()
        .map(uiMapper::map)
        .flowOn(defaultDispatcher)

    private val deviceCompromised = flow { emit(integrityChecker.isCompromised()) }
        .flowOn(ioDispatcher)

    val uiState: StateFlow<WatchlistUiState> = combine(
        stocks,
        selectedFilter,
        observeConnectionStatus().map { it.toIndicator() },
        observeBackgroundTicker(),
        deviceCompromised,
    ) { stocks, filter, connection, tickerEnabled, compromised ->
        WatchlistUiState(
            spotlight = stocks.take(SPOTLIGHT_COUNT).toImmutableList(),
            stocks = stocks.filter(filter::matches).toImmutableList(),
            filter = filter,
            connection = connection,
            backgroundTickerEnabled = tickerEnabled,
            deviceCompromised = compromised,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = WatchlistUiState(),
    )

    fun onFilterSelected(filter: WatchlistFilter) {
        selectedFilter.value = filter
    }

    fun onBackgroundTickerToggled(enabled: Boolean) {
        viewModelScope.launch {
            setBackgroundTicker(enabled)
            val message = if (enabled) {
                R.string.background_ticker_enabled_message
            } else {
                R.string.background_ticker_disabled_message
            }
            eventChannel.send(WatchlistEvent.ShowMessage(message))
        }
    }

    fun onNotificationPermissionDenied() {
        viewModelScope.launch {
            eventChannel.send(WatchlistEvent.ShowMessage(R.string.background_ticker_permission_denied))
        }
    }

    private companion object {
        const val SPOTLIGHT_COUNT = 2
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
