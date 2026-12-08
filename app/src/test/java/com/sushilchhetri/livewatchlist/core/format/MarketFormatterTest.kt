package com.sushilchhetri.livewatchlist.core.format

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class MarketFormatterTest {

    private val formatter = MarketFormatter()

    @Test
    fun `price precision adapts to magnitude`() {
        assertEquals("97,123.46", formatter.price(BigDecimal("97123.456")))
        assertEquals("2.3457", formatter.price(BigDecimal("2.34567")))
        assertEquals("0.12346", formatter.price(BigDecimal("0.123456")))
    }

    @Test
    fun `percent is always signed`() {
        assertEquals("+1.25%", formatter.signedPercent(BigDecimal("1.25")))
        assertEquals("-0.50%", formatter.signedPercent(BigDecimal("-0.5")))
    }

    @Test
    fun `volume is compacted`() {
        assertEquals("1.50B", formatter.compact(BigDecimal("1500000000")))
        assertEquals("2.25M", formatter.compact(BigDecimal("2250000")))
        assertEquals("999.00", formatter.compact(BigDecimal("999")))
    }
}
