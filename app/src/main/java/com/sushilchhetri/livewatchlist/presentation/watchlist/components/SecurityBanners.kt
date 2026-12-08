package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.R
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme

@Composable
fun IntegrityWarningBanner(modifier: Modifier = Modifier) {
    val colors = LiveWatchlistTheme.marketColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.lossContainer, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = colors.loss)
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.security_integrity_warning),
            style = MaterialTheme.typography.bodySmall,
            color = colors.loss,
        )
    }
}

@Composable
fun SecureFooter(modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.security_encrypted_badge),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
