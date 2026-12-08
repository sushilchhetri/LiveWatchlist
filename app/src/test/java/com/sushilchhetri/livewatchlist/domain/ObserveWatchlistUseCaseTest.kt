package com.sushilchhetri.livewatchlist.domain

import app.cash.turbine.test
import com.sushilchhetri.livewatchlist.BTC
import com.sushilchhetri.livewatchlist.ETH
import com.sushilchhetri.livewatchlist.domain.model.ConnectionStatus
import com.sushilchhetri.livewatchlist.domain.model.Instrument
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection
import com.sushilchhetri.livewatchlist.domain.model.Quote
import com.sushilchhetri.livewatchlist.domain.repository.WatchlistRepository
import com.sushilchhetri.livewatchlist.domain.usecase.ObserveWatchlistUseCase
import com.sushilchhetri.livewatchlist.quote
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveWatchlistUseCaseTest {

    private val repository = FakeWatchlistRepository()
    private val useCase = ObserveWatchlistUseCase(repository)

    @Test
    fun `emits placeholders first, then derives price direction per row`() = runTest {
        useCase().test {
            val placeholders = awaitItem()
            assertEquals(listOf(BTC, ETH), placeholders.map { it.instrument })
            assertNull(placeholders.first().quote)

            repository.quotes.emit(mapOf(BTC.symbol to quote(last = "100")))
            assertEquals(PriceDirection.UNCHANGED, awaitItem().first().direction)

            repository.quotes.emit(
                mapOf(
                    BTC.symbol to quote(last = "99"),
                    ETH.symbol to quote(symbol = ETH.symbol, last = "10"),
                ),
            )
            val rows = awaitItem()
            assertEquals(PriceDirection.DOWN, rows[0].direction)
            assertEquals(1L, rows[0].priceTick)
            assertEquals(PriceDirection.UNCHANGED, rows[1].direction)
        }
    }

    private class FakeWatchlistRepository : WatchlistRepository {
        val quotes = MutableSharedFlow<Map<String, Quote>>()
        override val instruments: List<Instrument> = listOf(BTC, ETH)
        override val connectionStatus: StateFlow<ConnectionStatus> = MutableStateFlow(ConnectionStatus.Live)
        override fun observeQuotes() = quotes
    }
}
