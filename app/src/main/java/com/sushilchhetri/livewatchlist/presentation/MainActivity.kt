package com.sushilchhetri.livewatchlist.presentation

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sushilchhetri.livewatchlist.BuildConfig
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme
import com.sushilchhetri.livewatchlist.presentation.watchlist.WatchlistRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        hardenWindow()
        setContent {
            LiveWatchlistTheme {
                WatchlistRoute()
            }
        }
    }


    private fun hardenWindow() {
        if (BuildConfig.SECURE_SCREEN) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.setHideOverlayWindows(true)
        }
        window.decorView.filterTouchesWhenObscured = true
    }
}
