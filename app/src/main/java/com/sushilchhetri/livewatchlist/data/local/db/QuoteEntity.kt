package com.sushilchhetri.livewatchlist.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val symbol: String,
    val lastPrice: String,
    val openPrice: String,
    val highPrice: String,
    val lowPrice: String,
    val quoteVolume: String,
    val trendCloses: String,
    val trendBucketStartMillis: Long,
    val updatedAtMillis: Long,
)
