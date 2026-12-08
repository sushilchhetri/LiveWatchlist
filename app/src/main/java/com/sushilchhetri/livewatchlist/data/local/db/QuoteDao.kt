package com.sushilchhetri.livewatchlist.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface QuoteDao {

    @Query("SELECT * FROM quotes")
    suspend fun getAll(): List<QuoteEntity>

    @Upsert
    suspend fun upsertAll(quotes: List<QuoteEntity>)
}
