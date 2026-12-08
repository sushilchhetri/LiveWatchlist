package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private const val FLASH_DURATION_MILLIS = 650


@Composable
fun rememberFlashProgress(tick: Long): () -> Float {
    val progress = remember { Animatable(0f) }
    val initialTick = remember { tick }

    LaunchedEffect(tick) {
        if (tick == initialTick) return@LaunchedEffect
        progress.snapTo(1f)
        progress.animateTo(0f, tween(FLASH_DURATION_MILLIS, easing = LinearOutSlowInEasing))
    }
    return remember(progress) { { progress.value } }
}

fun Modifier.priceFlash(progress: () -> Float, color: Color): Modifier = drawWithCache {
    val wash = Brush.horizontalGradient(
        0f to color.copy(alpha = 0.04f),
        1f to color.copy(alpha = 0.30f),
    )
    onDrawBehind {
        val intensity = progress()
        if (intensity > 0f) drawRect(brush = wash, alpha = intensity)
    }
}
