package com.sushilchhetri.livewatchlist.domain.usecase

import com.sushilchhetri.livewatchlist.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class ObserveBackgroundTickerUseCase @Inject constructor(
    private val preferences: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<Boolean> = preferences.backgroundTickerEnabled.distinctUntilChanged()
}

class SetBackgroundTickerUseCase @Inject constructor(
    private val preferences: UserPreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = preferences.setBackgroundTickerEnabled(enabled)
}
