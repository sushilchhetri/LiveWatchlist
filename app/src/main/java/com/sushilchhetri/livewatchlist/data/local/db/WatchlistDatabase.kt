package com.sushilchhetri.livewatchlist.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [QuoteEntity::class], version = 1, exportSchema = true)
abstract class WatchlistDatabase : RoomDatabase() {

    abstract fun quoteDao(): QuoteDao

    companion object {
        const val NAME = "watchlist.db"
    }
}
