package com.jarvis.assistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Wrapper around Android SpeechRecognizer for speech-to-text.
 * Falls back gracefully if the system recognizer is unavailable.
 */
class SpeechToText private constructor(
    private val context: Context
) {

    private val recognizer: SpeechRecognizer? = SpeechRecognizer.createSpeechRecognizer(context)
    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdBv: Float) {}
        override fun onBufferReceived(buffer: ByteArray) {}
        override fun onEndOfSpeech() {}
        override fun onError(error: Int) {
            _error.value = SpeechToTextError(error)
        }
        override fun onResults(results: Bundle) {
            val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (matches != null && matches.isNotEmpty()) {
                _finalResult.value = matches.first()
            }
        }
        override fun onPartialResults(partialResults: Bundle) {
            val matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (matches != null && matches.isNotEmpty()) {
                _partialResult.value = matches.first()
            }
        }
        override fun onEvent(eventType: Int, params: Bundle) {}
    }

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _finalResult = MutableStateFlow("")
    val finalResult: StateFlow<String> = _finalResult.asStateFlow()

    private val _partialResult = MutableStateFlow("")
    val partialResult: StateFlow<String> = _partialResult.asStateFlow()

    private val _error = MutableStateFlow<SpeechToTextError?>(null)
    val error: StateFlow<SpeechToTextError?> = _error.asStateFlow()

    init {
        recognizer?.setRecognitionListener(listener)
    }

    fun startListening(language: String = "en-IN") {
        if (!isAvailable()) {
            _error.value = SpeechToTextError.UNRECOGNIZED
            return
        }
        _isListening.value = true
        _finalResult.value = ""
        _partialResult.value = ""
        _error.value = null

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        recognizer?.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        recognizer?.stopListening()
    }

    fun cancel() {
        _isListening.value = false
        recognizer?.cancel()
    }

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun destroy() {
        recognizer?.cancel()
        recognizer?.destroy()
    }
}

/** Errors reported by SpeechToText. */
sealed class SpeechToTextError {
    data class Code(val code: Int) : SpeechToTextError()
    object UNRECOGNIZED : SpeechToTextError()
    object NOT_AVAILABLE : SpeechToTextError()
}

/**
 * Simple factory/extension so ViewModels can hold an instance.
 */
fun Context.createSpeechToText(): SpeechToText = SpeechToText(this)
