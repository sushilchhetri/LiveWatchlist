package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.ConnectionIndicator

private val Amber = Color(0xFFF59E0B)

@Composable
fun ConnectionPill(
    indicator: ConnectionIndicator,
    modifier: Modifier = Modifier,
) {
    val marketColors = LiveWatchlistTheme.marketColors
    val dotColor = animateColorAsState(
        targetValue = when (indicator) {
            ConnectionIndicator.LIVE -> marketColors.gain
            ConnectionIndicator.CONNECTING, ConnectionIndicator.RECONNECTING -> Amber
            ConnectionIndicator.OFFLINE -> marketColors.loss
        },
        label = "connectionDot",
    )
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_400, easing = FastOutSlowInEasing)),
        label = "pulseProgress",
    )
    val pulsing = indicator != ConnectionIndicator.OFFLINE

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Spacer(
            Modifier
                .size(8.dp)
                .drawBehind {
                    val radius = size.minDimension / 2f
                    if (pulsing) {
                        val progress = pulse.value
                        drawCircle(
                            color = dotColor.value,
                            radius = radius * (1f + progress * 1.6f),
                            alpha = (1f - progress) * 0.45f,
                        )
                    }
                    drawCircle(color = dotColor.value, radius = radius)
                },
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(indicator.label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
