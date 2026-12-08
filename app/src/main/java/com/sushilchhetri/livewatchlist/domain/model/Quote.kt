package com.sushilchhetri.livewatchlist.domain.model

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class Quote(
    val symbol: String,
    val lastPrice: BigDecimal,
    val openPrice: BigDecimal,
    val highPrice: BigDecimal,
    val lowPrice: BigDecimal,
    val quoteVolume: BigDecimal,
    val trend: PriceTrend,
    val updatedAtMillis: Long,
) {
    val changePercent: BigDecimal
        get() = if (openPrice.signum() == 0) {
            BigDecimal.ZERO
        } else {
            lastPrice.subtract(openPrice)
                .divide(openPrice, MathContext.DECIMAL64)
                .movePointRight(2)
                .setScale(2, RoundingMode.HALF_UP)
        }
}
