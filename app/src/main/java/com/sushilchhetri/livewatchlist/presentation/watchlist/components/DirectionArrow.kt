package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.domain.model.PriceDirection

@Composable
fun DirectionArrow(
    direction: PriceDirection,
    upColor: Color,
    downColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 9.dp,
) {
    val rotation = animateFloatAsState(
        targetValue = if (direction == PriceDirection.DOWN) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "arrowRotation",
    )
    val color = animateColorAsState(
        targetValue = when (direction) {
            PriceDirection.UP -> upColor
            PriceDirection.DOWN -> downColor
            PriceDirection.UNCHANGED -> Color.Transparent
        },
        label = "arrowColor",
    )

    Spacer(
        modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation.value }
            .drawBehind {
                val triangle = Path().apply {
                    moveTo(this@drawBehind.size.width / 2f, 0f)
                    lineTo(this@drawBehind.size.width, this@drawBehind.size.height)
                    lineTo(0f, this@drawBehind.size.height)
                    close()
                }
                drawPath(triangle, color = color.value)
            },
    )
}
