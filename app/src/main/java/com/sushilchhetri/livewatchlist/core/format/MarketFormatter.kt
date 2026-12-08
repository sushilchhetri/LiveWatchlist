package com.sushilchhetri.livewatchlist.core.format

import java.math.BigDecimal
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class MarketFormatter @Inject constructor() {

    fun price(value: BigDecimal): String {
        val magnitude = value.abs()
        val decimals = when {
            magnitude >= TEN -> 2
            magnitude >= BigDecimal.ONE -> 4
            else -> 5
        }
        return String.format(Locale.US, "%,.${decimals}f", value)
    }

    fun signedPercent(value: BigDecimal): String = String.format(Locale.US, "%+.2f%%", value)

    fun compact(value: BigDecimal): String {
        val (scaled, suffix) = when {
            value >= BILLION -> value.divide(BILLION) to "B"
            value >= MILLION -> value.divide(MILLION) to "M"
            value >= THOUSAND -> value.divide(THOUSAND) to "K"
            else -> value to ""
        }
        return String.format(Locale.US, "%.2f%s", scaled, suffix)
    }

    private companion object {
        val TEN: BigDecimal = BigDecimal.TEN
        val THOUSAND = BigDecimal(1_000)
        val MILLION = BigDecimal(1_000_000)
        val BILLION = BigDecimal(1_000_000_000)
    }
}
