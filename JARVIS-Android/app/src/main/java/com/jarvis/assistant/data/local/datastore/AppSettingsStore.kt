package com.jarvis.assistant.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow

/**
 * Centralized app settings stored in DataStore (Preferences).
 */
object AppSettingsStore {

    private val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    private val AI_PROVIDER = stringPreferencesKey("ai_provider")
    private val AI_MODEL = stringPreferencesKey("ai_model")
    private val WAKE_PHRASE = stringPreferencesKey("wake_phrase")
    private val VOICE_SPEED = longPreferencesKey("voice_speed")

    const val DEFAULT_WAKE_PHRASE = "Hey JARVIS"
    const val DEFAULT_VOICE_SPEED = 1L

    private val Context.jarvisDataStore by preferencesDataStore(name = "jarvis_settings")

    fun settingsFlow(context: Context): Flow<Preferences> =
        context.jarvisDataStore.data

    /**
     * Convenience properties for easy access
     */
    val isFirstLaunch: Boolean
        get() = context.jarvisDataStore.data[IS_FIRST_LAUNCH] ?: true

    val aiProvider: String
        get() = context.jarvisDataStore.data[AI_PROVIDER] ?: "cloudflare"

    val aiModel: String
        get() = context.jarvisDataStore.data[AI_MODEL] ?: "auto"

    val wakePhrase: String
        get() = context.jarvisDataStore.data[WAKE_PHRASE] ?: DEFAULT_WAKE_PHRASE

    val voiceSpeed: Long
        get() = context.jarvisDataStore.data[VOICE_SPEED] ?: DEFAULT_VOICE_SPEED
}