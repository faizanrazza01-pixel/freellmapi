package com.jarvis.assistant

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class JarvisApp : Application() {
    override fun onCreate() {
        super.onCreate()
        com.jarvis.assistant.service.NotificationHelper.createNotificationChannels(this)
        initializeSecureStorage()
        com.jarvis.assistant.StartupDiagnostics.recordEvent(
            com.jarvis.assistant.StartupDiagnostics.EventType.APPLICATION_ON_CREATE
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
