package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.R
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.ConnectionIndicator

@Composable
fun WatchlistHeader(
    connection: ConnectionIndicator,
    backgroundTickerEnabled: Boolean,
    onBackgroundTickerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.watchlist_greeting),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.watchlist_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        ConnectionPill(indicator = connection)
        Spacer(Modifier.width(8.dp))
        BackgroundTickerButton(enabled = backgroundTickerEnabled, onClick = onBackgroundTickerClick)
    }
}

@Composable
private fun BackgroundTickerButton(enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container = animateColorAsState(if (enabled) colors.primary else colors.surface, label = "bellBg")
    val content = animateColorAsState(if (enabled) colors.onPrimary else colors.onSurface, label = "bellFg")

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .background(container.value, CircleShape)
            .border(1.dp, if (enabled) Color.Transparent else colors.outline, CircleShape),
    ) {
        Icon(
            imageVector = if (enabled) Icons.Filled.Notifications else Icons.Outlined.Notifications,
            contentDescription = stringResource(
                if (enabled) R.string.background_ticker_disable else R.string.background_ticker_enable,
            ),
            tint = content.value,
        )
    }
}
