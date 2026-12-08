package com.sushilchhetri.livewatchlist.data.remote.stream.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class StreamEnvelopeDto(
    val stream: String,
    val data: JsonObject,
)

@Serializable
data class AggTradeDto(
    @SerialName("s") val symbol: String,
    @SerialName("p") val price: String,
    @SerialName("T") val tradeTime: Long,
)

@Serializable
data class MiniTickerDto(
    @SerialName("s") val symbol: String,
    @SerialName("c") val close: String,
    @SerialName("o") val open: String,
    @SerialName("h") val high: String,
    @SerialName("l") val low: String,
    @SerialName("q") val quoteVolume: String,
    @SerialName("E") val eventTime: Long,
)
