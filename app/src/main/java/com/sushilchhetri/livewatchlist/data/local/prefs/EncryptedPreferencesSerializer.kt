package com.sushilchhetri.livewatchlist.data.local.prefs

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.sushilchhetri.livewatchlist.core.security.KeystoreCipher
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException
import javax.inject.Inject

class EncryptedPreferencesSerializer @Inject constructor(
    private val cipher: KeystoreCipher,
    private val json: Json,
) : Serializer<UserPreferences> {

    override val defaultValue: UserPreferences = UserPreferences()

    override suspend fun readFrom(input: InputStream): UserPreferences {
        val encrypted = input.readBytes()
        if (encrypted.isEmpty()) return defaultValue
        return try {
            val plaintext = cipher.decrypt(encrypted).decodeToString()
            json.decodeFromString(UserPreferences.serializer(), plaintext)
        } catch (error: GeneralSecurityException) {
            throw CorruptionException("Preferences could not be decrypted", error)
        } catch (error: SerializationException) {
            throw CorruptionException("Preferences could not be parsed", error)
        }
    }

    override suspend fun writeTo(t: UserPreferences, output: OutputStream) {
        val plaintext = json.encodeToString(UserPreferences.serializer(), t)
        output.write(cipher.encrypt(plaintext.encodeToByteArray()))
    }
}
