package com.sushilchhetri.livewatchlist.service

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.sushilchhetri.livewatchlist.domain.usecase.ObserveBackgroundTickerUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveTickerServiceCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val observeBackgroundTicker: ObserveBackgroundTickerUseCase,
) {

    fun start() {
        val processOwner = ProcessLifecycleOwner.get()
        processOwner.lifecycleScope.launch {
            processOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                observeBackgroundTicker().collect { enabled ->
                    if (enabled) startService() else stopService()
                }
            }
        }
    }

    private fun startService() {
        try {
            ContextCompat.startForegroundService(context, LiveTickerService.startIntent(context))
        } catch (notAllowed: IllegalStateException) {
        }
    }

    private fun stopService() {
        context.stopService(LiveTickerService.startIntent(context))
    }
}
