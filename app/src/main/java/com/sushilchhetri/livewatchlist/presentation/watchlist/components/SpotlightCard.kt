package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.R
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.StockUiModel

enum class SpotlightStyle { HERO, SOFT }

private val CardShape = RoundedCornerShape(28.dp)
private val HeroGain = Color(0xFF8CF5BE)
private val HeroLoss = Color(0xFFFFA3B1)

@Composable
fun SpotlightCard(
    stock: StockUiModel,
    style: SpotlightStyle,
    modifier: Modifier = Modifier,
) {
    val marketColors = LiveWatchlistTheme.marketColors
    val isHero = style == SpotlightStyle.HERO
    val background = if (isHero) marketColors.heroGradient else marketColors.softGradient
    val content = if (isHero) marketColors.onHero else marketColors.onSoft
    val gain = if (isHero) HeroGain else marketColors.gain
    val loss = if (isHero) HeroLoss else marketColors.loss
    val flash = rememberFlashProgress(stock.tick)
    val flashColor = if (stock.direction == PriceDirection.DOWN) loss else gain

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .width(272.dp)
            .clip(CardShape)
            .background(background)
            .decorativeGlow(content)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AssetAvatar(
                ticker = stock.ticker,
                size = 40.dp,
                container = content.copy(alpha = 0.16f),
                content = content,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stock.name, style = MaterialTheme.typography.titleMedium, color = content)
                Text(
                    text = "${stock.ticker} / ${stringResource(R.string.watchlist_quote_currency)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.7f),
                )
            }
            if (stock.isLoaded) {
                ChangeBadge(
                    text = stock.changeText,
                    sentiment = stock.sentiment,
                    containerOverride = if (isHero) Color.White.copy(alpha = 0.18f) else null,
                    contentOverride = if (isHero) Color.White else null,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (stock.isLoaded) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    text = "$${stock.priceText}",
                    style = MaterialTheme.typography.displaySmall,
                    maxLines = 1,
                    color = { lerp(content, flashColor, flash()) },
                )
                Spacer(Modifier.width(8.dp))
                DirectionArrow(direction = stock.direction, upColor = gain, downColor = loss, size = 11.dp)
            }
            Text(
                text = stringResource(R.string.watchlist_high_low, stock.highText, stock.lowText) +
                    "  ·  ${stringResource(R.string.watchlist_last_24h)} ${stock.volumeText}",
                style = MaterialTheme.typography.bodySmall,
                color = content.copy(alpha = 0.75f),
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Sparkline(
                points = stock.trend,
                color = content,
                fillAlpha = 0.22f,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            )
        } else {
            val shimmerBase = content.copy(alpha = 0.15f)
            ShimmerBlock(Modifier.size(width = 180.dp, height = 34.dp), base = shimmerBase)
            ShimmerBlock(Modifier.size(width = 140.dp, height = 14.dp), base = shimmerBase)
            Spacer(Modifier.height(6.dp))
            ShimmerBlock(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                base = shimmerBase,
            )
        }
    }
}

private fun Modifier.decorativeGlow(tint: Color): Modifier = drawBehind {
    val center = Offset(size.width * 0.95f, size.height * 0.05f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tint.copy(alpha = 0.18f), Color.Transparent),
            center = center,
            radius = size.minDimension * 0.75f,
        ),
        radius = size.minDimension * 0.75f,
        center = center,
    )
}
