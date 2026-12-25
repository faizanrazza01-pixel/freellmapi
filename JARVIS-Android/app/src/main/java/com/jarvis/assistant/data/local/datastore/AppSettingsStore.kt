package com.jarvis.assistant.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow

object AppSettingsStore {
    private val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    private val AI_PROVIDER = stringPreferencesKey("ai_provider")
    private val AI_MODEL = stringPreferencesKey("ai_model")
    private val WAKE_PHRASE = stringPreferencesKey("wake_phrase")
    private val VOICE_SPEED = longPreferencesKey("voice_speed")

    const val DEFAULT_PROVIDER = "cloudflare"
    const val DEFAULT_MODEL = "auto"
    const val DEFAULT_WAKE_PHRASE = "Hey JARVIS"
    const val DEFAULT_VOICE_SPEED = 1L

    private val Context.jarvisDataStore by preferencesDataStore(name = "jarvis_settings")

    fun settingsFlow(context: Context): Flow<Preferences> =
        context.jarvisDataStore.data
}
