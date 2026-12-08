package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.Sentiment
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.StockUiModel

private val RowShape = RoundedCornerShape(22.dp)
@Composable
fun StockRow(
    stock: StockUiModel,
    modifier: Modifier = Modifier,
) {
    val marketColors = LiveWatchlistTheme.marketColors
    val flash = rememberFlashProgress(stock.tick)
    val flashColor = if (stock.direction == PriceDirection.DOWN) marketColors.loss else marketColors.gain
    val trendColor = when (stock.sentiment) {
        Sentiment.NEGATIVE -> marketColors.loss
        else -> marketColors.gain
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RowShape)
            .background(MaterialTheme.colorScheme.surface)
            .priceFlash(progress = flash, color = flashColor)
            .border(1.dp, MaterialTheme.colorScheme.outline, RowShape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) {
                if (stock.isLoaded) {
                    contentDescription = "${stock.name}, ${stock.priceText}, ${stock.changeText}"
                }
            },
    ) {
        AssetAvatar(ticker = stock.ticker)
        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                text = stock.ticker,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stock.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (stock.isLoaded) {
            Sparkline(
                points = stock.trend,
                color = trendColor,
                modifier = Modifier.size(width = 68.dp, height = 34.dp),
            )
        } else {
            ShimmerBlock(Modifier.size(width = 68.dp, height = 28.dp))
        }
        Spacer(Modifier.width(12.dp))

        PriceColumn(stock = stock, flash = flash, flashColor = flashColor)
    }
}

@Composable
private fun PriceColumn(
    stock: StockUiModel,
    flash: () -> Float,
    flashColor: Color,
) {
    val marketColors = LiveWatchlistTheme.marketColors
    val baseTextColor = MaterialTheme.colorScheme.onSurface

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.widthIn(min = 104.dp),
    ) {
        if (!stock.isLoaded) {
            ShimmerBlock(Modifier.size(width = 88.dp, height = 18.dp))
            ShimmerBlock(Modifier.size(width = 56.dp, height = 16.dp))
            return@Column
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            DirectionArrow(
                direction = stock.direction,
                upColor = marketColors.gain,
                downColor = marketColors.loss,
            )
            Spacer(Modifier.width(5.dp))
            // ColorProducer is evaluated at draw time: the price tints with the flash for free.
            BasicText(
                text = stock.priceText,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                color = { lerp(baseTextColor, flashColor, flash()) },
            )
        }
        ChangeBadge(text = stock.changeText, sentiment = stock.sentiment)
    }
}
