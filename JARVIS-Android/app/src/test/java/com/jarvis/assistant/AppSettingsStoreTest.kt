package com.jarvis.assistant

import com.jarvis.assistant.data.local.datastore.AppSettingsStore
import org.junit.Test
import org.junit.Assert.*

/**
 * Tests for AppSettingsStore defaults.
 */
class AppSettingsStoreTest {

    @Test
    fun defaultProviderValue() {
        assertEquals("cloudflare", AppSettingsStore.DEFAULT_PROVIDER)
    }

    @Test
    fun defaultModelValue() {
        assertEquals("auto", AppSettingsStore.DEFAULT_MODEL)
    }

    @Test
    fun defaultWakePhraseValue() {
        assertEquals("Hey JARVIS", AppSettingsStore.DEFAULT_WAKE_PHRASE)
    }

    @Test
    fun defaultVoiceSpeedValue() {
        assertEquals(1L, AppSettingsStore.DEFAULT_VOICE_SPEED)
    }
}
