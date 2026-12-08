package com.sushilchhetri.livewatchlist.domain

import com.sushilchhetri.livewatchlist.BTC
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection
import com.sushilchhetri.livewatchlist.domain.model.WatchlistItem
import com.sushilchhetri.livewatchlist.quote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class WatchlistItemTest {

    private val placeholder = WatchlistItem.placeholder(BTC)

    @Test
    fun `first quote sets data without flashing`() {
        val item = placeholder.advanceTo(quote(last = "100"))

        assertEquals(PriceDirection.UNCHANGED, item.direction)
        assertEquals(0L, item.priceTick)
    }

    @Test
    fun `price increase flashes up and bumps tick`() {
        val item = placeholder.advanceTo(quote(last = "100")).advanceTo(quote(last = "101"))

        assertEquals(PriceDirection.UP, item.direction)
        assertEquals(1L, item.priceTick)
    }

    @Test
    fun `repeated moves in the same direction still bump tick`() {
        val item = placeholder
            .advanceTo(quote(last = "100"))
            .advanceTo(quote(last = "99"))
            .advanceTo(quote(last = "98"))

        assertEquals(PriceDirection.DOWN, item.direction)
        assertEquals(2L, item.priceTick)
    }

    @Test
    fun `equal price keeps direction and tick`() {
        val up = placeholder.advanceTo(quote(last = "100")).advanceTo(quote(last = "101"))
        val same = up.advanceTo(quote(last = "101.00", high = "120"))

        assertEquals(PriceDirection.UP, same.direction)
        assertEquals(1L, same.priceTick)
    }

    @Test
    fun `identical quote returns same instance`() {
        val item = placeholder.advanceTo(quote(last = "100"))

        assertSame(item, item.advanceTo(quote(last = "100")))
    }
}
