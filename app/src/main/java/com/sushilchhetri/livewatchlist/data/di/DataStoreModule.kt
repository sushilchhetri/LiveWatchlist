package com.sushilchhetri.livewatchlist.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.sushilchhetri.livewatchlist.core.di.ApplicationScope
import com.sushilchhetri.livewatchlist.core.di.IoDispatcher
import com.sushilchhetri.livewatchlist.data.local.prefs.EncryptedPreferencesSerializer
import com.sushilchhetri.livewatchlist.data.local.prefs.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    private const val PREFERENCES_FILE = "user_preferences.enc"

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(
        @ApplicationContext context: Context,
        serializer: EncryptedPreferencesSerializer,
        @ApplicationScope appScope: CoroutineScope,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): DataStore<UserPreferences> = DataStoreFactory.create(
        serializer = serializer,
        // Unreadable / tampered file: reset to defaults rather than crash.
        corruptionHandler = ReplaceFileCorruptionHandler { serializer.defaultValue },
        scope = CoroutineScope(appScope.coroutineContext + ioDispatcher),
        produceFile = { context.dataStoreFile(PREFERENCES_FILE) },
    )
}
