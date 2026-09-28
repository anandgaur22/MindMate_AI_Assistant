package com.anandgaur.mindmateassistant

import android.app.Application
import android.util.Log
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceAvailability
import com.anandgaur.mindmateassistant.reminder.ReminderReceiver
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MindMateApplication : Application() {

    @Inject lateinit var onDeviceAvailability: OnDeviceAvailability
    @Inject lateinit var appScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()

        initAppCheck()
        ReminderReceiver.ensureChannel(this)
        // Warm up the on-device model availability probe (and prefetch Nano if downloadable).
        appScope.launch { runCatching { onDeviceAvailability.refresh() } }
    }

    /**
     * Firebase AI Logic (Gemini) requires a Firebase App Check token, otherwise requests fail.
     *
     * Debug builds use the Debug provider, which prints a debug token to Logcat like:
     *   `D DebugAppCheckProvider: Enter this debug secret into the allow list in the Firebase
     *    Console for your project: XXXXXXXX-XXXX-...`
     * Copy that token into: Firebase Console → App Check → Apps → (your app) → "Manage debug
     * tokens" → Add token. After that the debug-token error goes away.
     *
     * Release builds use Play Integrity (no manual token; the app must be from Play/an internal
     * track and App Check registered for the AI Logic API in the console).
     */
    private fun initAppCheck() {
        runCatching {
            val appCheck = FirebaseAppCheck.getInstance()
            if (BuildConfig.DEBUG) {
                appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
            } else {
                appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                )
            }
        }.onFailure { Log.w("MindMate", "App Check init failed: ${it.message}") }
    }
}
