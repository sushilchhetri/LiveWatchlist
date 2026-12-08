package com.sushilchhetri.livewatchlist.data.remote.stream

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class BinanceStreamParserTest {

    private val parser = BinanceStreamParser(Json { ignoreUnknownKeys = true })

    @Test
    fun `parses aggTrade frame`() {
        val frame = """
            {"stream":"btcusdt@aggTrade","data":{"e":"aggTrade","E":1,"s":"BTCUSDT","a":9,
             "p":"97123.45000000","q":"0.01","f":1,"l":1,"T":1700000000000,"m":true,"M":true}}
        """.trimIndent()

        val tick = parser.parse(frame) as MarketTick.Trade

        assertEquals("BTCUSDT", tick.symbol)
        assertEquals(BigDecimal("97123.45000000"), tick.price)
        assertEquals(1_700_000_000_000L, tick.tradeTimeMillis)
    }

    @Test
    fun `parses miniTicker frame`() {
        val frame = """
            {"stream":"ethusdt@miniTicker","data":{"e":"24hrMiniTicker","E":42,"s":"ETHUSDT",
             "c":"3500.1","o":"3400","h":"3600","l":"3300","v":"10","q":"35000"}}
        """.trimIndent()

        val tick = parser.parse(frame) as MarketTick.DayStats

        assertEquals("ETHUSDT", tick.symbol)
        assertEquals(BigDecimal("3400"), tick.open)
        assertEquals(42L, tick.eventTimeMillis)
    }

    @Test
    fun `malformed frames are dropped`() {
        assertNull(parser.parse("not json"))
        assertNull(parser.parse("""{"stream":"btcusdt@aggTrade","data":{"s":"BTCUSDT","p":"abc","T":1}}"""))
        assertNull(parser.parse("""{"stream":"btcusdt@depth","data":{}}"""))
    }
}
