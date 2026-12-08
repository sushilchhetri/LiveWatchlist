package com.sushilchhetri.livewatchlist.data.remote.stream

import com.sushilchhetri.livewatchlist.data.mapper.toTick
import com.sushilchhetri.livewatchlist.data.remote.stream.dto.AggTradeDto
import com.sushilchhetri.livewatchlist.data.remote.stream.dto.MiniTickerDto
import com.sushilchhetri.livewatchlist.data.remote.stream.dto.StreamEnvelopeDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject

class BinanceStreamParser @Inject constructor(
    private val json: Json,
) {

    fun parse(frame: String): MarketTick? = try {
        val envelope = json.decodeFromString(StreamEnvelopeDto.serializer(), frame)
        when (envelope.stream.substringAfter('@')) {
            STREAM_AGG_TRADE -> json.decodeFromJsonElement(AggTradeDto.serializer(), envelope.data).toTick()
            STREAM_MINI_TICKER -> json.decodeFromJsonElement(MiniTickerDto.serializer(), envelope.data).toTick()
            else -> null
        }
    } catch (malformed: SerializationException) {
        null
    } catch (malformed: IllegalArgumentException) {
        null // Includes NumberFormatException from BigDecimal parsing.
    }

    companion object {
        const val STREAM_AGG_TRADE = "aggTrade"
        const val STREAM_MINI_TICKER = "miniTicker"
    }
}
