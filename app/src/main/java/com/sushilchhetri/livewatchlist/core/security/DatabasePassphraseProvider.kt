package com.sushilchhetri.livewatchlist.core.security

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabasePassphraseProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val keystoreCipher: KeystoreCipher,
) {

    private val wrappedKeyFile: File
        get() = File(context.noBackupFilesDir, WRAPPED_KEY_FILE)

    @Synchronized
    fun getOrCreatePassphrase(onKeyReset: () -> Unit): ByteArray {
        val file = wrappedKeyFile
        if (file.exists()) {
            try {
                return keystoreCipher.decrypt(file.readBytes())
            } catch (error: GeneralSecurityException) {
                file.delete()
                onKeyReset()
            }
        }
        val passphrase = ByteArray(PASSPHRASE_BYTES).also(SecureRandom()::nextBytes)
        file.writeBytes(keystoreCipher.encrypt(passphrase))
        return passphrase
    }

    private companion object {
        const val WRAPPED_KEY_FILE = "db_passphrase.bin"
        const val PASSPHRASE_BYTES = 32
    }
}
