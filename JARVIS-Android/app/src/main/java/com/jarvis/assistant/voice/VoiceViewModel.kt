package com.jarvis.assistant.voice

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.repository.JarvisRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class VoiceViewModel(
    private val repository: JarvisRepository,
    private val context: Context
) : ViewModel() {

    private val _voiceState = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    private val _transcript = MutableStateFlow("")
    val transcript: StateFlow<String> = _transcript.asStateFlow()

    private val _spokenText = MutableStateFlow("")
    val spokenText: StateFlow<String> = _spokenText.asStateFlow()

    private val _responseText = MutableStateFlow("")
    val responseText: StateFlow<String> = _responseText.asStateFlow()

    private val _provider = MutableStateFlow<String>("cloudflare")
    val provider: StateFlow<String> = _provider.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    fun setProvider(provider: String) {
        _provider.value = provider
    }

    fun onStartListening() {
        _voiceState.value = VoiceState.Listening
        _isListening.value = true
        _transcript.value = ""
    }

    fun onStopListening(transcript: String) {
        _isListening.value = false
        _transcript.value = transcript
        if (transcript.isNotEmpty()) {
            _voiceState.value = VoiceState.Processing
            processVoiceInput(transcript)
        } else {
            _voiceState.value = VoiceState.Idle
        }
    }

    private suspend fun processVoiceInput(text: String) {
        viewModelScope.launch {
            val response = repository.streamChat(
                messages = listOf(
                    com.jarvis.assistant.data.local.room.entities.ChatMessageEntity(
                        id = 0L, conversationId = 0L, role = "user", content = text, timestamp = System.currentTimeMillis()
                    )
                ),
                provider = _provider.value
            )
            _responseText.value = response
            _voiceState.value = VoiceState.Speaking
            _spokenText.value = response
            _isSpeaking.value = true
        }
    }

    fun onSpeechComplete() {
        _isSpeaking.value = false
        _voiceState.value = VoiceState.Idle
        _responseText.value = ""
        _spokenText.value = ""
    }

    fun onError(message: String) {
        _voiceState.value = VoiceState.Error(message)
        _isListening.value = false
        _isSpeaking.value = false
    }

    fun wakeWordDetected() {
        _voiceState.value = VoiceState.Listening
        _isListening.value = true
    }
}

sealed class VoiceState {
    object Idle : VoiceState()
    object Listening : VoiceState()
    object Processing : VoiceState()
    object Speaking : VoiceState()
    data class Error(val message: String) : VoiceState()
    object Offline : VoiceState()
}
