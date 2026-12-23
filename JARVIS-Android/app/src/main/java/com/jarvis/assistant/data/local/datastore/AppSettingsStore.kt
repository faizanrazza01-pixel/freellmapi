package com.jarvis.assistant.data.local.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Centralized app settings stored in DataStore (Preferences).
 */
object AppSettingsStore {

    private val PREFS_NAME = "jarvis_settings"

    private val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    private val AI_PROVIDER = stringPreferencesKey("ai_provider")
    private val AI_MODEL = stringPreferencesKey("ai_model")
    private val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
    private val WAKE_WORD_ENABLED = booleanPreferencesKey("wake_word_enabled")
    private val WAKE_WORD_PHRASE = stringPreferencesKey("wake_word_phrase")
    private val VOICE_SPEED = longPreferencesKey("voice_speed")
    private val ORB_MODE = longPreferencesKey("orb_mode")
    private val ORB_SIZE = longPreferencesKey("orb_size")
    private val GLOW_INTENSITY = longPreferencesKey("glow_intensity")
    private val DARK_THEME = booleanPreferencesKey("dark_theme")
    private val HINDI_LANGUAGE = booleanPreferencesKey("hindi_language")
    private val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
    private val CLOUD_BACKUP = booleanPreferencesKey("cloud_backup")
    private val PROACTIVE_SUGGESTIONS = booleanPreferencesKey("proactive_suggestions")

    const val DEFAULT_PROVIDER = "cloudflare"
    const val DEFAULT_MODEL = "auto"
    const val DEFAULT_WAKE_PHRASE = "Hey JARVIS"
    const val DEFAULT_VOICE_SPEED = 1.0

    val settingsFlow: Flow<Preferences> = getDataStore().data

    private fun getDataStore() = androidx.datastore.preferences.preferencesDataStore(name = PREFS_NAME)
}