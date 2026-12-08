package com.sushilchhetri.livewatchlist.core.security

import android.os.Build
import android.os.Debug
import com.sushilchhetri.livewatchlist.BuildConfig
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class DeviceIntegrityChecker @Inject constructor() {

    fun isCompromised(): Boolean =
        hasTestKeys() || hasSuBinary() || isDebuggerAttachedInRelease()

    private fun hasTestKeys(): Boolean = Build.TAGS?.contains("test-keys") == true

    private fun hasSuBinary(): Boolean = SU_PATHS.any { File(it).exists() }

    private fun isDebuggerAttachedInRelease(): Boolean =
        !BuildConfig.DEBUG && (Debug.isDebuggerConnected() || Debug.waitingForDebugger())

    private companion object {
        val SU_PATHS = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/su",
            "/system/app/Superuser.apk",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/data/adb/magisk",
        )
    }
}
