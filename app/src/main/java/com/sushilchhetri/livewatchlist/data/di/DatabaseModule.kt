package com.sushilchhetri.livewatchlist.data.di

import android.content.Context
import androidx.room.Room
import com.sushilchhetri.livewatchlist.core.security.DatabasePassphraseProvider
import com.sushilchhetri.livewatchlist.data.local.db.QuoteDao
import com.sushilchhetri.livewatchlist.data.local.db.WatchlistDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        passphraseProvider: DatabasePassphraseProvider,
    ): WatchlistDatabase {
        System.loadLibrary("sqlcipher")
        val passphrase = passphraseProvider.getOrCreatePassphrase(
            // The DB is only a cache: if its key is gone, start fresh instead of failing.
            onKeyReset = { context.deleteDatabase(WatchlistDatabase.NAME) },
        )
        return Room.databaseBuilder(context, WatchlistDatabase::class.java, WatchlistDatabase.NAME)
            .openHelperFactory(SupportOpenHelperFactory(passphrase))
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun provideQuoteDao(database: WatchlistDatabase): QuoteDao = database.quoteDao()
}
