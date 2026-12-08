package com.sushilchhetri.livewatchlist.data.remote.rest.dto

import kotlinx.serialization.Serializable

@Serializable
data class Ticker24hDto(
    val symbol: String,
    val lastPrice: String,
    val openPrice: String,
    val highPrice: String,
    val lowPrice: String,
    val quoteVolume: String,
    val closeTime: Long,
)
