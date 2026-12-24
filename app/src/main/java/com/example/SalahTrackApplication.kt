package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.data.remote.configureAppCheck
import com.example.security.StartupCrashGuard

class SalahTrackApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Install handler and read ApplicationExitInfo BEFORE ContentProviders and onCreate()
        StartupCrashGuard.install(this)
        StartupCrashGuard.captureHistoricalExitReasons(this)
        StartupCrashGuard.markLaunchStarted(this)
    }

    override fun onCreate() {
        super.onCreate()
        runCatching {
            configureAppCheck(this, null)
        }.onFailure { err ->
            Log.w("SalahTrackApp", "Non-fatal App Check init skip in Application", err)
        }
    }
}
