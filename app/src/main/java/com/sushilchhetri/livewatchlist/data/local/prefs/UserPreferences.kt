package com.sushilchhetri.livewatchlist.data.local.prefs

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val backgroundTickerEnabled: Boolean = false,
)
