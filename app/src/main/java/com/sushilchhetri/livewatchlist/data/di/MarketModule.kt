package com.sushilchhetri.livewatchlist.data.di

import com.sushilchhetri.livewatchlist.BuildConfig
import com.sushilchhetri.livewatchlist.data.MarketConfig
import com.sushilchhetri.livewatchlist.domain.model.Instrument
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MarketModule {

    @Provides
    @Singleton
    fun provideMarketConfig(): MarketConfig = MarketConfig(
        instruments = listOf(
            Instrument(symbol = "BTCUSDT", baseAsset = "BTC", displayName = "Bitcoin"),
            Instrument(symbol = "ETHUSDT", baseAsset = "ETH", displayName = "Ethereum"),
            Instrument(symbol = "BNBUSDT", baseAsset = "BNB", displayName = "BNB"),
            Instrument(symbol = "SOLUSDT", baseAsset = "SOL", displayName = "Solana"),
            Instrument(symbol = "XRPUSDT", baseAsset = "XRP", displayName = "XRP"),
            Instrument(symbol = "ADAUSDT", baseAsset = "ADA", displayName = "Cardano"),
            Instrument(symbol = "DOGEUSDT", baseAsset = "DOGE", displayName = "Dogecoin"),
            Instrument(symbol = "AVAXUSDT", baseAsset = "AVAX", displayName = "Avalanche"),
            Instrument(symbol = "LINKUSDT", baseAsset = "LINK", displayName = "Chainlink"),
            Instrument(symbol = "DOTUSDT", baseAsset = "DOT", displayName = "Polkadot"),
        ),
        streamBaseUrl = BuildConfig.STREAM_BASE_URL,
    )
}
