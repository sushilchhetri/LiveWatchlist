package com.sushilchhetri.livewatchlist.data.repository

import com.sushilchhetri.livewatchlist.core.di.ApplicationScope
import com.sushilchhetri.livewatchlist.core.network.NetworkMonitor
import com.sushilchhetri.livewatchlist.data.MarketConfig
import com.sushilchhetri.livewatchlist.data.local.db.QuoteDao
import com.sushilchhetri.livewatchlist.data.mapper.toDomain
import com.sushilchhetri.livewatchlist.data.mapper.toEntity
import com.sushilchhetri.livewatchlist.data.remote.rest.MarketRestDataSource
import com.sushilchhetri.livewatchlist.data.remote.stream.MarketStreamDataSource
import com.sushilchhetri.livewatchlist.data.remote.stream.StreamEvent
import com.sushilchhetri.livewatchlist.data.util.suspendRunCatching
import com.sushilchhetri.livewatchlist.domain.model.ConnectionStatus
import com.sushilchhetri.livewatchlist.domain.model.Instrument
import com.sushilchhetri.livewatchlist.domain.model.Quote
import com.sushilchhetri.livewatchlist.domain.repository.WatchlistRepository
import dagger.Lazy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@Singleton
class DefaultWatchlistRepository @Inject constructor(
    private val config: MarketConfig,
    private val restDataSource: MarketRestDataSource,
    private val streamDataSource: MarketStreamDataSource,
    private val quoteDao: Lazy<QuoteDao>,
    private val networkMonitor: NetworkMonitor,
    @ApplicationScope appScope: CoroutineScope,
) : WatchlistRepository {

    private val reducer = QuoteReducer(config)
    private val symbols = config.instruments.map(Instrument::symbol)

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Connecting)
    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    override val instruments: List<Instrument> = config.instruments

    private val sharedQuotes: SharedFlow<Map<String, Quote>> = channelFlow {
        val book = MutableStateFlow(loadCachedQuotes())

        launch { refreshSnapshot(book) }
        launch { streamInto(book) }
        launch { persistPeriodically(book) }

        book.sample(config.uiFrameMillis).collect(::send)
    }
        .onCompletion { _connectionStatus.value = ConnectionStatus.Connecting }
        .shareIn(
            scope = appScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = config.stopTimeoutMillis),
            replay = 1,
        )

    override fun observeQuotes(): Flow<Map<String, Quote>> = sharedQuotes

    private suspend fun loadCachedQuotes(): Map<String, Quote> =
        suspendRunCatching { quoteDao.get().getAll() }
            .getOrDefault(emptyList())
            .associate { entity -> entity.symbol to entity.toDomain() }

    private suspend fun refreshSnapshot(book: MutableStateFlow<Map<String, Quote>>) {
        // Best effort: the cache and the live stream cover a failed snapshot.
        suspendRunCatching { restDataSource.fetchSnapshot(symbols) }
            .onSuccess { snapshot ->
                book.update { current -> snapshot.fold(current, reducer::mergeSnapshot) }
            }
    }

    private suspend fun streamInto(book: MutableStateFlow<Map<String, Quote>>) {
        networkMonitor.isOnline
            .flatMapLatest { online ->
                if (online) {
                    streamDataSource.stream(symbols)
                } else {
                    emptyFlow<StreamEvent>().onStart { _connectionStatus.value = ConnectionStatus.Offline }
                }
            }
            .collect { event ->
                when (event) {
                    StreamEvent.Connecting -> _connectionStatus.value = ConnectionStatus.Connecting
                    StreamEvent.Connected -> _connectionStatus.value = ConnectionStatus.Live
                    is StreamEvent.Reconnecting -> _connectionStatus.value =
                        ConnectionStatus.Reconnecting(event.attempt, event.delayMillis)

                    is StreamEvent.Tick -> book.update { current -> reducer.reduce(current, event.tick) }
                }
            }
    }

    private suspend fun persistPeriodically(book: StateFlow<Map<String, Quote>>) {
        book.sample(config.persistIntervalMillis).collect { quotes ->
            if (quotes.isEmpty()) return@collect
            suspendRunCatching { quoteDao.get().upsertAll(quotes.values.map(Quote::toEntity)) }
        }
    }
}
