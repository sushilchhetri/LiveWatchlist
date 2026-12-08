package com.sushilchhetri.livewatchlist.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.sushilchhetri.livewatchlist.R
import com.sushilchhetri.livewatchlist.core.format.MarketFormatter
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection
import com.sushilchhetri.livewatchlist.domain.model.WatchlistItem
import com.sushilchhetri.livewatchlist.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveTickerNotificationFactory @Inject constructor(
    @ApplicationContext private val context: Context,
    private val formatter: MarketFormatter,
) {

    fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PRIVATE
        }
        context.getSystemService<NotificationManager>()?.createNotificationChannel(channel)
    }

    fun build(items: List<WatchlistItem>): Notification {
        val lines = items.mapNotNull { item ->
            val quote = item.quote ?: return@mapNotNull null
            val arrow = when (item.direction) {
                PriceDirection.UP -> "▲"
                PriceDirection.DOWN -> "▼"
                PriceDirection.UNCHANGED -> "•"
            }
            "${item.instrument.baseAsset}  $${formatter.price(quote.lastPrice)}  $arrow " +
                formatter.signedPercent(quote.changePercent)
        }
        val summary = lines.firstOrNull() ?: context.getString(R.string.notification_waiting)
        val style = NotificationCompat.InboxStyle().also { inbox -> lines.take(MAX_LINES).forEach(inbox::addLine) }

        return baseBuilder()
            .setContentText(summary)
            .setStyle(style)
            .build()
    }

    private fun baseBuilder(): NotificationCompat.Builder =
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ticker)
            .setColor(ContextCompat.getColor(context, R.color.brand_burgundy))
            .setContentTitle(context.getString(R.string.notification_title))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion())
            .setContentIntent(openAppIntent())
            .addAction(0, context.getString(R.string.notification_action_stop), stopIntent())

    /** What the lock screen shows instead: no prices. */
    private fun publicVersion(): Notification =
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ticker)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_public_text))
            .build()

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        REQUEST_OPEN,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun stopIntent(): PendingIntent = PendingIntent.getService(
        context,
        REQUEST_STOP,
        LiveTickerService.stopIntent(context),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val CHANNEL_ID = "live_ticker"
        const val NOTIFICATION_ID = 1001
        private const val MAX_LINES = 6
        private const val REQUEST_OPEN = 1
        private const val REQUEST_STOP = 2
    }
}
