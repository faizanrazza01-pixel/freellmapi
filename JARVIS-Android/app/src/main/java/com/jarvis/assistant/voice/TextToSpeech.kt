package com.jarvis.assistant.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.os.LocaleCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Wrapper around Android TextToSpeech for spoken responses.
 * Supports Hindi (hi-IN) and English (en-IN) language selection.
 */
class Jtts private constructor(
    private val context: Context
) : TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context, this)

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _initSuccess = MutableStateFlow(false)
    val initSuccess: StateFlow<Boolean> = _initSuccess.asStateFlow()

    private var utteranceId = "jarvis_utterance"

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
            }
        })
    }

    override fun onInit(status: Int) {
        _initSuccess.value = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, language: String = "en-IN", speed: Float = 1.0f) {
        if (!tts.isLanguageAvailable(LocaleCompat.toLocale(android.util.Locale.forLanguageTag(language)))
            .let { it != TextToSpeech.LANG_MISSING_DATA && it != TextToSpeech.LANG_NOT_SUPPORTED }) {
            // Fall back to default
        }
        tts.setLanguage(LocaleCompat.toLocale(android.util.Locale.forLanguageTag(language)))
        tts.setSpeechRate(speed)

        val params = Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        _isSpeaking.value = true
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stop() {
        tts.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts.shutdown()
    }
}

fun Context.createTextToSpeech(): Jtts = Jtts(this)
