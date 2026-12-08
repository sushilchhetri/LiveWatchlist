package com.sushilchhetri.livewatchlist.data.repository

import androidx.datastore.core.DataStore
import com.sushilchhetri.livewatchlist.data.local.prefs.UserPreferences
import com.sushilchhetri.livewatchlist.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<UserPreferences>,
) : UserPreferencesRepository {

    override val backgroundTickerEnabled: Flow<Boolean> =
        dataStore.data.map { preferences -> preferences.backgroundTickerEnabled }

    override suspend fun setBackgroundTickerEnabled(enabled: Boolean) {
        dataStore.updateData { current -> current.copy(backgroundTickerEnabled = enabled) }
    }
}
