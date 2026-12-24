package com.jarvis.assistant.voice

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Wrapper around Android TextToSpeech for spoken responses.
 * Supports Hindi (hi-IN) and English (en-IN) language selection.
 */
class Jtts(
    private val context: Context
) : TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context, this)

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _initSuccess = MutableStateFlow(false)
    val initSuccess: StateFlow<Boolean> = _initSuccess.asStateFlow()

    private var utteranceId = "jarvis_utterance"

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
        })
    }

    override fun onInit(status: Int) {
        _initSuccess.value = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, language: String = "en-IN", speed: Float = 1.0f) {
        val locale = Locale.forLanguageTag(language)
        val availability = tts.isLanguageAvailable(locale)

        val selectedLocale = if (
            availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            Locale("en", "IN")
        } else {
            locale
        }

        tts.setLanguage(selectedLocale)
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
