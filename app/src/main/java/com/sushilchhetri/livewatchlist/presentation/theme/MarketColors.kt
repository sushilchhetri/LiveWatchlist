package com.sushilchhetri.livewatchlist.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class MarketColors(
    val gain: Color,
    val gainContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val heroGradient: Brush,
    val softGradient: Brush,
    val canvasGradient: Brush,
    val onHero: Color,
    val onSoft: Color,
)

internal val LightMarketColors = MarketColors(
    gain = Gain,
    gainContainer = GainSoft,
    loss = Loss,
    lossContainer = LossSoft,
    heroGradient = Brush.linearGradient(listOf(BurgundyDeep, Burgundy, Raspberry)),
    softGradient = Brush.linearGradient(listOf(Blush, BlushStrong)),
    canvasGradient = Brush.verticalGradient(listOf(Blush, Cream, Cream)),
    onHero = Color.White,
    onSoft = BurgundyDark,
)

internal val DarkMarketColors = MarketColors(
    gain = GainNight,
    gainContainer = GainSoftNight,
    loss = LossNight,
    lossContainer = LossSoftNight,
    heroGradient = Brush.linearGradient(listOf(BurgundyDeep, BurgundyDark, Burgundy)),
    softGradient = Brush.linearGradient(listOf(NightSurfaceHigh, Color(0xFF3A2330))),
    canvasGradient = Brush.verticalGradient(listOf(Color(0xFF2A1520), NightBackground, NightBackground)),
    onHero = Color.White,
    onSoft = RoseLight,
)

val LocalMarketColors = staticCompositionLocalOf { LightMarketColors }
