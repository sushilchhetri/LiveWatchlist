package com.sushilchhetri.livewatchlist.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme = lightColorScheme(
    primary = Burgundy,
    onPrimary = Paper,
    primaryContainer = Blush,
    onPrimaryContainer = BurgundyDark,
    secondary = Raspberry,
    onSecondary = Paper,
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Hairline,
    onSurfaceVariant = InkMuted,
    outline = Hairline,
    outlineVariant = Hairline,
)

private val DarkColorScheme = darkColorScheme(
    primary = RoseLight,
    onPrimary = BurgundyDeep,
    primaryContainer = BurgundyDark,
    onPrimaryContainer = Blush,
    secondary = Raspberry,
    onSecondary = Paper,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightInkMuted,
    outline = NightHairline,
    outlineVariant = NightHairline,
)

@Composable
fun LiveWatchlistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMarketColors provides if (darkTheme) DarkMarketColors else LightMarketColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content,
        )
    }
}

object LiveWatchlistTheme {
    val marketColors: MarketColors
        @Composable get() = LocalMarketColors.current
}
