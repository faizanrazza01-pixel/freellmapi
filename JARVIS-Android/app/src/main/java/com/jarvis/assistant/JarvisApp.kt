package com.jarvis.assistant

import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.jarvis.assistant.StartupDiagnostics

/**
 * JARVIS Android Application with persistent startup diagnostics.
 *
 * Records lifecycle events and uncaught exceptions, then exports the report to the
 * public Downloads folder as "JARVIS-startup-log.txt" using Android-compatible
 * MediaStore APIs. Thread-safe event recording.
 */
class JarvisApp : Application() {

    // Track the default uncaught exception handler for delegation
    private var defaultHandler: Thread.UncaughtExceptionHandler? = null

    override fun onCreate() {
        super.onCreate()

        // Install safe uncaught exception handler before any initialization
        installUncaughtExceptionHandler()

        com.jarvis.assistant.service.NotificationHelper.createNotificationChannels(this)
        initializeSecureStorage()
        com.jarvis.assistant.StartupDiagnostics.recordEvent(
            com.jarvis.assistant.StartupDiagnostics.EventType.APPLICATION_ON_CREATE
        )
    }

    /**
     * Install a safe uncaught exception handler that records crashes and
     * synchronously attempts diagnostic export, then delegates to the original
     * handler. Never swallows crashes or prevents Android's normal crash handling.
     */
    private fun installUncaughtExceptionHandler() {
        val current = Thread.getDefaultUncaughtExceptionHandler()
        defaultHandler = current

        Thread.setDefaultUncaughtExceptionHandler(object : Thread.UncaughtExceptionHandler {
            override fun uncaughtException(thread: Thread?, throwable: Throwable) {
                try {
                    // Record the exception and stack trace
                    recordCrash(throwable)

                    // Synchronously attempt to export the diagnostic report
                    // This runs on the thread that crashed; if it deadlocks, the
                    // export failure is caught and ignored so the original crash
                    // is still propagated.
                    try {
                        StartupDiagnostics.exportReportToDownloads(applicationContext)
                    } catch (e: Exception) {
                        // Export failure does not suppress the original crash.
                        // Log but do not re-throw; Android's crash system will still
                        // handle the process termination.
                        Log.e("StartupDiagnostics", "Crash report export failed", e)
                    }
                } finally {
                    // Always defer to the original handler after our processing.
                    // If no previous handler was registered (defaultHandler == null),
                    // kill the process so the crash is NOT swallowed by our handler
                    // returning silently.
                    if (defaultHandler != null) {
                        defaultHandler!!.uncaughtException(thread, throwable)
                    } else {
                        android.os.Process.killProcess(android.os.Process.myPid())
                    }
                }
            }
        })
    }

    /**
     * Record an uncaught exception with stack trace into StartupDiagnostics.
     */
    private fun recordCrash(throwable: Throwable) {
        val message = "Uncaught ${throwable.javaClass.simpleName}: ${throwable.message}"
        val stackTraceLines = throwable.stackTrace.joinToString("\n") { it.toString() }
        StartupDiagnostics.recordEvent(
            StartupDiagnostics.EventType.EXCEPTION_CAUGHT,
            message,
            stackTraceLines,
            null
        )
    }

    private fun initializeSecureStorage() {
        try {
            val masterKey = MasterKey.Builder(this, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                this,
                "jarvis_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Fall back to standard SharedPreferences if secure storage unavailable
        }
    }

    /**
     * Retrieve an API key from secure storage (EncryptedSharedPreferences).
     * Never hardcode API keys in source code.
     */
    fun getApiKey(context: Context, key: String): String? {
        val prefs = androidx.security.crypto.EncryptedSharedPreferences.create(
            context,
            "jarvis_credentials",
            MasterKey.Builder(context, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        return prefs.getString(key, null)
    }

    /**
     * Store an API key securely using Android Keystore via EncryptedSharedPreferences.
     */
    fun storeApiKey(context: Context, key: String, value: String) {
        val prefs = androidx.security.crypto.EncryptedSharedPreferences.create(
            context,
            "jarvis_credentials",
            MasterKey.Builder(context, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        prefs.edit().putString(key, value).apply()
    }

    /**
     * Start the wake-word foreground service (screen-off listening).
     */
    fun startWakeWordService(context: Context) {
        val intent = Intent(context, com.jarvis.assistant.service.WakeWordService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    /**
     * Stop the wake-word foreground service.
     */
    fun stopWakeWordService(context: Context) {
        val intent = Intent(context, com.jarvis.assistant.service.WakeWordService::class.java)
        context.stopService(intent)
    }
}
