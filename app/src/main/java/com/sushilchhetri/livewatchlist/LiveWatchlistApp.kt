package com.sushilchhetri.livewatchlist

import android.app.Application
import com.sushilchhetri.livewatchlist.service.LiveTickerServiceCoordinator
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class LiveWatchlistApp : Application() {

    @Inject lateinit var liveTickerCoordinator: LiveTickerServiceCoordinator

    override fun onCreate() {
        super.onCreate()
        liveTickerCoordinator.start()
    }
}
