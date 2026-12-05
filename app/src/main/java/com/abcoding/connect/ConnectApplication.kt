package com.abcoding.connect

import android.app.Application
import com.abcoding.liquidglass.forceBackdropBlur
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber


@HiltAndroidApp
class ConnectApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            // The library treats every emulator as a software renderer and drops the
            // bar to its flat fill — no blur, no lens — so the glass never shows during
            // development. Host-GPU emulators run it fine. No effect on real devices:
            // Android 12+ already qualifies, and below that the API floor still refuses.
            forceBackdropBlur = true
        }
    }
}