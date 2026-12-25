package com.jarvis.assistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import com.jarvis.assistant.ui.theme.JarvisTheme

sealed class SettingsState {
    object Loading : SettingsState()
    data class Success(
        val provider: String,
        val model: String,
        val offlineMode: Boolean,
        val wakeWordEnabled: Boolean,
        val wakeWordPhrase: String,
        val voiceEnabled: Boolean,
        val voiceSpeed: Double,
        val voiceLanguage: String,
        val orbMode: String,
        val orbSize: String,
        val glowIntensity: Double,
        val darkTheme: Boolean,
        val memoryEnabled: Boolean,
        val cloudBackup: Boolean,
        val proactiveSuggestions: Boolean,
    ) : SettingsState()
}

/**
 * Settings dashboard screen with all JARVIS configuration.
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settings: SettingsState.Success,
    onProviderChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onWakeWordToggle: (Boolean) -> Unit,
    onWakeWordPhraseChange: (String) -> Unit,
    onVoiceToggle: (Boolean) -> Unit,
    onVoiceSpeedChange: (Double) -> Unit,
    onVoiceLanguageChange: (String) -> Unit,
    onOrbModeChange: (String) -> Unit,
    onOrbSizeChange: (String) -> Unit,
    onGlowIntensityChange: (Double) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onMemoryToggle: (Boolean) -> Unit,
    onCloudBackupToggle: (Boolean) -> Unit,
    onProactiveToggle: (Boolean) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = JarvisTheme.TEXT_PRIMARY,
        )

        // AI Provider
        SectionHeader("AI Provider")
        ProviderSelectionRow(
            selectedProvider = settings.provider,
            onProviderChange = onProviderChange,
            availableProviders = listOf("cloudflare", "anthropic", "openai", "gemini", "ollama"),
        )

        // Model
        SectionHeader("Model")
        ModelSelectionRow(
            selectedModel = settings.model,
            onModelChange = onModelChange,
            availableModels = listOf("auto", "gpt-3.5-turbo", "claude-3", "gemini-pro"),
        )

        // Offline mode
        SectionHeader("Connection")
        ToggleRow(
            label = "Offline Mode",
            description = "Work without network; use local models",
            value = settings.offlineMode,
            onValueChange = {},
        )
        OfflineModeRow(settings.offlineMode)

        // Wake word
        SectionHeader("Wake Word")
        ToggleRow(
            label = "Wake Word Detection",
            description = "Listen when screen off",
            value = settings.wakeWordEnabled,
            onValueChange = onWakeWordToggle,
        )
        if (settings.wakeWordEnabled) {
            WakeWordPhraseRow(
                phrase = settings.wakeWordPhrase,
                onPhraseChange = onWakeWordPhraseChange,
            )
        }

        // Voice
        SectionHeader("Voice")
        ToggleRow(
            label = "Voice Input",
            value = settings.voiceEnabled,
            onValueChange = onVoiceToggle,
        )
        ToggleRow(
            label = "Voice Output (TTS)",
            value = settings.voiceEnabled,
            onValueChange = onVoiceToggle,
        )
        VoiceSpeedRow(
            speed = settings.voiceSpeed,
            onSpeedChange = onVoiceSpeedChange,
        )
        VoiceLanguageRow(
            language = settings.voiceLanguage,
            onLanguageChange = onVoiceLanguageChange,
        )

        // Orb
        SectionHeader("Orb")
        OrbModeRow(
            mode = settings.orbMode,
            onModeChange = onOrbModeChange,
        )
        OrbSizeRow(
            size = settings.orbSize,
            onSizeChange = onOrbSizeChange,
        )
        GlowIntensityRow(
            intensity = settings.glowIntensity,
            onIntensityChange = onGlowIntensityChange,
        )

        // Theme
        SectionHeader("Appearance")
        ToggleRow(
            label = "Dark Theme",
            value = settings.darkTheme,
            onValueChange = onDarkThemeChange,
        )

        // Memory
        SectionHeader("Memory")
        ToggleRow(
            label = "Memory Enabled",
            value = settings.memoryEnabled,
            onValueChange = onMemoryToggle,
        )
        ToggleRow(
            label = "Cloud Backup",
            value = settings.cloudBackup,
            onValueChange = onCloudBackupToggle,
        )

        // Proactive
        SectionHeader("Proactive Intelligence")
        ToggleRow(
            label = "Proactive Suggestions",
            value = settings.proactiveSuggestions,
            onValueChange = onProactiveToggle,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = JarvisTheme.ACCENT_CYAN,
    )
}

@Composable
private fun ProviderSelectionRow(
    selectedProvider: String,
    onProviderChange: (String) -> Unit,
    availableProviders: List<String>,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        availableProviders.forEach { provider ->
            val isSelected = provider == selectedProvider
            Button(
                onClick = { onProviderChange(provider) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (isSelected) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = provider)
            }
        }
    }
}

@Composable
private fun ModelSelectionRow(
    selectedModel: String,
    onModelChange: (String) -> Unit,
    availableModels: List<String>,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        availableModels.forEach { model ->
            val isSelected = model == selectedModel
            Button(
                onClick = { onModelChange(model) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (isSelected) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = model)
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    description: String? = null,
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(text = label, color = JarvisTheme.TEXT_PRIMARY)
            if (description != null) {
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = JarvisTheme.TEXT_SECONDARY)
            }
        }
        Switch(
            checked = value,
            onCheckedChange = onValueChange,
        )
    }
}

@Composable
private fun OfflineModeRow(offlineMode: Boolean) {
    // Simple toggle row for offline mode
    ToggleRow(
        label = "Offline Mode",
        description = "Use local model when network unavailable",
        value = offlineMode,
        onValueChange = { /* handled via separate toggle */ },
    )
}

@Composable
private fun WakeWordPhraseRow(
    phrase: String,
    onPhraseChange: (String) -> Unit,
) {
    var text by remember { mutableStateOf(phrase) }
    TextField(
        value = text,
        onValueChange = { onPhraseChange(it); text = it },
        label = { Text("Wake word phrase, e.g. 'Hey JARVIS'") },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun VoiceSpeedRow(
    speed: Double,
    onSpeedChange: (Double) -> Unit,
) {
    Text(text = "Voice Speed: $speed")
    // Slider
    val speeds = listOf(0.5, 0.75, 1.0, 1.25, 1.5)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        speeds.forEach { s ->
            Button(
                onClick = { onSpeedChange(s) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (s == speed) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (s == speed) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = "$s")
            }
        }
    }
}

@Composable
private fun VoiceLanguageRow(
    language: String,
    onLanguageChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("en-IN", "hi-IN").forEach { lang ->
            val isSelected = lang == language
            Button(
                onClick = { onLanguageChange(lang) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (isSelected) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = lang)
            }
        }
    }
}

@Composable
private fun OrbModeRow(
    mode: String,
    onModeChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("MODE_A", "MODE_B").forEach { m ->
            val isSelected = m == mode
            Button(
                onClick = { onModeChange(m) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (isSelected) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = m)
            }
        }
    }
}

@Composable
private fun OrbSizeRow(
    size: String,
    onSizeChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("SMALL", "MEDIUM", "LARGE").forEach { s ->
            val isSelected = s == size
            Button(
                onClick = { onSizeChange(s) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (isSelected) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = s)
            }
        }
    }
}

@Composable
private fun GlowIntensityRow(
    intensity: Double,
    onIntensityChange: (Double) -> Unit,
) {
    Text(text = "Glow Intensity: $intensity")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0.5, 1.0, 1.5).forEach { i ->
            Button(
                onClick = { onIntensityChange(i.toDouble()) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (i.toDouble() == intensity) JarvisTheme.ACCENT_BLUE else MaterialTheme.colorScheme.surface,
                    contentColor = if (i.toDouble() == intensity) Color.White else JarvisTheme.TEXT_PRIMARY,
                ),
            ) {
                Text(text = "$i")
            }
        }
    }
}