package com.sushilchhetri.livewatchlist.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val backgroundTickerEnabled: Flow<Boolean>
    suspend fun setBackgroundTickerEnabled(enabled: Boolean)
}
