package com.sushilchhetri.livewatchlist.data.repository

import com.sushilchhetri.livewatchlist.BTC
import com.sushilchhetri.livewatchlist.data.remote.stream.MarketTick
import com.sushilchhetri.livewatchlist.quote
import com.sushilchhetri.livewatchlist.testConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.math.BigDecimal

class QuoteReducerTest {

    private val reducer = QuoteReducer(testConfig)

    @Test
    fun `trade updates last price and widens high`() {
        val book = mapOf(BTC.symbol to quote(last = "100", high = "110"))

        val result = reducer.reduce(book, trade(price = "120", at = 2_000L))

        val updated = result.getValue(BTC.symbol)
        assertEquals(BigDecimal("120"), updated.lastPrice)
        assertEquals(BigDecimal("120"), updated.highPrice)
        assertEquals(2_000L, updated.updatedAtMillis)
    }

    @Test
    fun `out of order trade is ignored`() {
        val book = mapOf(BTC.symbol to quote(last = "100", updatedAt = 5_000L))

        val result = reducer.reduce(book, trade(price = "50", at = 4_000L))

        assertSame(book, result)
    }

    @Test
    fun `first trade for unknown symbol creates a quote`() {
        val result = reducer.reduce(emptyMap(), trade(price = "42", at = 1L))

        assertEquals(BigDecimal("42"), result.getValue(BTC.symbol).lastPrice)
    }

    @Test
    fun `day stats refresh range but never overwrite the trade price`() {
        val book = mapOf(BTC.symbol to quote(last = "100"))
        val stats = MarketTick.DayStats(
            symbol = BTC.symbol,
            close = BigDecimal("99"),
            open = BigDecimal("95"),
            high = BigDecimal("130"),
            low = BigDecimal("80"),
            quoteVolume = BigDecimal("5000"),
            eventTimeMillis = 3_000L,
        )

        val updated = reducer.reduce(book, stats).getValue(BTC.symbol)

        assertEquals(BigDecimal("100"), updated.lastPrice)
        assertEquals(BigDecimal("95"), updated.openPrice)
        assertEquals(BigDecimal("130"), updated.highPrice)
        assertEquals(BigDecimal("80"), updated.lowPrice)
    }

    @Test
    fun `stale snapshot keeps the fresher live price`() {
        val book = mapOf(BTC.symbol to quote(last = "105", updatedAt = 10_000L))
        val snapshot = quote(last = "100", open = "90", updatedAt = 9_000L)

        val merged = reducer.mergeSnapshot(book, snapshot).getValue(BTC.symbol)

        assertEquals(BigDecimal("105"), merged.lastPrice)
        assertEquals(BigDecimal("90"), merged.openPrice)
    }

    @Test
    fun `fresh snapshot replaces the cached quote`() {
        val book = mapOf(BTC.symbol to quote(last = "105", updatedAt = 1_000L))
        val snapshot = quote(last = "100", updatedAt = 9_000L)

        assertEquals(snapshot, reducer.mergeSnapshot(book, snapshot).getValue(BTC.symbol))
    }

    private fun trade(price: String, at: Long) =
        MarketTick.Trade(symbol = BTC.symbol, price = BigDecimal(price), tradeTimeMillis = at)
}
