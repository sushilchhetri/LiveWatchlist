package com.sushilchhetri.livewatchlist.service

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import androidx.core.app.ServiceCompat
import androidx.core.content.getSystemService
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.sushilchhetri.livewatchlist.domain.usecase.ObserveWatchlistUseCase
import com.sushilchhetri.livewatchlist.domain.usecase.SetBackgroundTickerUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LiveTickerService : LifecycleService() {

    @Inject lateinit var observeWatchlist: ObserveWatchlistUseCase
    @Inject lateinit var setBackgroundTicker: SetBackgroundTickerUseCase
    @Inject lateinit var notificationFactory: LiveTickerNotificationFactory

    private var tickerJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        if (intent?.action == ACTION_STOP) {
            lifecycleScope.launch {
                setBackgroundTicker(false)
                stopSelf()
            }
            return START_NOT_STICKY
        }

        notificationFactory.ensureChannel()
        ServiceCompat.startForeground(
            this,
            LiveTickerNotificationFactory.NOTIFICATION_ID,
            notificationFactory.build(emptyList()),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        if (tickerJob == null) tickerJob = startTicker()

        // Not sticky: restarting a foreground service from the background is restricted on
        // Android 12+, so the coordinator restarts it the next time the app is opened.
        return START_NOT_STICKY
    }

    @OptIn(FlowPreview::class)
    private fun startTicker(): Job = lifecycleScope.launch {
        val notificationManager = getSystemService<NotificationManager>() ?: return@launch
        observeWatchlist()
            .sample(NOTIFICATION_REFRESH_MILLIS) // notifications are rate-limited by the OS anyway
            .collect { items ->
                notificationManager.notify(
                    LiveTickerNotificationFactory.NOTIFICATION_ID,
                    notificationFactory.build(items),
                )
            }
    }

    /** Android 15+: data-sync services have a daily time budget; stop cleanly when it runs out. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        stopSelf()
    }

    companion object {
        private const val ACTION_STOP = "com.sushilchhetri.livewatchlist.action.STOP_TICKER"
        private const val NOTIFICATION_REFRESH_MILLIS = 2_000L

        fun startIntent(context: Context) = Intent(context, LiveTickerService::class.java)

        fun stopIntent(context: Context) =
            Intent(context, LiveTickerService::class.java).setAction(ACTION_STOP)
    }
}
