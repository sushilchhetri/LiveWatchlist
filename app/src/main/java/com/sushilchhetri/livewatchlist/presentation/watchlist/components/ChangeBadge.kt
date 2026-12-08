package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.Sentiment

@Composable
fun ChangeBadge(
    text: String,
    sentiment: Sentiment,
    modifier: Modifier = Modifier,
    containerOverride: Color? = null,
    contentOverride: Color? = null,
) {
    val colors = LiveWatchlistTheme.marketColors
    val (container, content) = when (sentiment) {
        Sentiment.POSITIVE -> colors.gainContainer to colors.gain
        Sentiment.NEGATIVE -> colors.lossContainer to colors.loss
        Sentiment.FLAT -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val animatedContainer = animateColorAsState(containerOverride ?: container, label = "badgeContainer")
    val animatedContent = animateColorAsState(contentOverride ?: content, label = "badgeContent")

    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = animatedContent.value,
        modifier = modifier
            .background(animatedContainer.value, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
