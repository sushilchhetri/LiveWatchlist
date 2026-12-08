package com.sushilchhetri.livewatchlist.data.remote.rest

import com.sushilchhetri.livewatchlist.data.remote.rest.dto.Ticker24hDto
import kotlinx.serialization.json.JsonArray
import retrofit2.http.GET
import retrofit2.http.Query

interface BinanceRestApi {

    @GET("api/v3/ticker/24hr")
    suspend fun ticker24h(@Query("symbols") symbolsJson: String): List<Ticker24hDto>

    @GET("api/v3/uiKlines")
    suspend fun klines(
        @Query("symbol") symbol: String,
        @Query("interval") interval: String,
        @Query("limit") limit: Int,
    ): List<JsonArray>
}
