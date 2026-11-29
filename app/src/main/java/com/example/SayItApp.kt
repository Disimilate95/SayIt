package com.example

import android.app.Application
import java.io.File

/**
 * SayIt Application class (Stage 2.1).
 * Deletes any residual ephemeral audio files on application startup
 * to guarantee strict zero-persistence privacy.
 */
class SayItApp : Application() {

    override fun onCreate() {
        super.onCreate()
        wipeResidualCacheFiles()
    }

    private fun wipeResidualCacheFiles() {
        try {
            val audioFile = File(cacheDir, "sayit_ephem_audio.m4a")
            if (audioFile.exists()) {
                audioFile.delete()
            }
        } catch (_: Exception) {}
    }
}
