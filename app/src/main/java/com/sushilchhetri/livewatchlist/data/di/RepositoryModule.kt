package com.sushilchhetri.livewatchlist.data.di

import com.sushilchhetri.livewatchlist.core.network.ConnectivityNetworkMonitor
import com.sushilchhetri.livewatchlist.core.network.NetworkMonitor
import com.sushilchhetri.livewatchlist.data.remote.rest.BinanceRestDataSource
import com.sushilchhetri.livewatchlist.data.remote.rest.MarketRestDataSource
import com.sushilchhetri.livewatchlist.data.remote.stream.BinanceStreamDataSource
import com.sushilchhetri.livewatchlist.data.remote.stream.MarketStreamDataSource
import com.sushilchhetri.livewatchlist.data.repository.DataStoreUserPreferencesRepository
import com.sushilchhetri.livewatchlist.data.repository.DefaultWatchlistRepository
import com.sushilchhetri.livewatchlist.domain.repository.UserPreferencesRepository
import com.sushilchhetri.livewatchlist.domain.repository.WatchlistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindWatchlistRepository(impl: DefaultWatchlistRepository): WatchlistRepository

    @Binds
    abstract fun bindUserPreferencesRepository(
        impl: DataStoreUserPreferencesRepository,
    ): UserPreferencesRepository

    @Binds
    abstract fun bindMarketRestDataSource(impl: BinanceRestDataSource): MarketRestDataSource

    @Binds
    abstract fun bindMarketStreamDataSource(impl: BinanceStreamDataSource): MarketStreamDataSource

    @Binds
    abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor
}
