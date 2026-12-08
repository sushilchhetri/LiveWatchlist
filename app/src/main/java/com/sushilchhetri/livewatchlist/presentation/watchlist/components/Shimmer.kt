package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

@Composable
fun ShimmerBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8),
    base: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    val sweep = rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1_300, easing = LinearEasing)),
        label = "shimmerSweep",
    )
    val highlight = Color.White.copy(alpha = 0.55f)

    Spacer(
        modifier
            .clip(shape)
            .drawBehind {
                drawRect(base)
                val center = size.width * sweep.value
                drawRect(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, highlight, Color.Transparent),
                        startX = center - size.width / 2f,
                        endX = center + size.width / 2f,
                    ),
                )
            },
    )
}
