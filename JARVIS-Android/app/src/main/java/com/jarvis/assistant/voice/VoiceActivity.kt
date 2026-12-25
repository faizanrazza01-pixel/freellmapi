package com.jarvis.assistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.R
import com.jarvis.assistant.ui.components.JarvisOrb
import com.jarvis.assistant.ui.theme.JarvisTheme
import com.jarvis.assistant.ui.theme.OrbMode
import com.jarvis.assistant.ui.theme.OrbSize
import com.jarvis.assistant.ui.theme.OrbState

/**
 * Voice activity for hands-free AI interaction.
 * Listens for wake word or manual trigger, converts speech to text, gets AI response, speaks it.
 */
class VoiceActivity : ComponentActivity() {

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isListening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VoiceScreen(
                context = this,
                onSpeakClicked = { startListening("en-IN") },
                onStopSpeaking = { stopListening() }
            )
        }
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = java.util.Locale("en", "IN")
            }
        }
    }

    private fun startListening(language: String) {
        if (isListening) return
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdBv: Float) {}
            override fun onBufferReceived(buffer: ByteArray) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                isListening = false
                runOnUiThread { Toast.makeText(this@VoiceActivity, "Speech error: $error", Toast.LENGTH_SHORT).show() }
            }
            override fun onResults(results: Bundle) {
                isListening = false
                val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (matches != null && matches.isNotEmpty()) {
                    val text = matches.first()
                    processVoiceInput(text)
                }
            }
            override fun onPartialResults(partialResults: Bundle) {}
            override fun onEvent(eventType: Int, params: Bundle) {}
        }
        speechRecognizer?.setRecognitionListener(listener)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        speechRecognizer?.startListening(intent)
        isListening = true
    }

    private fun stopListening() {
        isListening = false
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    private fun processVoiceInput(text: String) {
        stopListening()
        // TODO: Connect to AI backend for response, then speak it
        val response = "I heard: $text"
        speak(response)
    }

    private fun speak(text: String) {
        textToSpeech?.let { tts ->
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null)
        }
    }

    override fun onDestroy() {
        textToSpeech?.shutdown()
        textToSpeech = null
        stopListening()
        super.onDestroy()
    }
}

@Composable
fun VoiceScreen(
    modifier: Modifier = Modifier,
    context: Context,
    onSpeakClicked: () -> Unit,
    onStopSpeaking: () -> Unit,
) {
    val (isListening, setIsListening) = remember { mutableStateOf(false) }
    val (transcript, setTranscript) = remember { mutableStateOf("") }
    val (response, setResponse) = remember { mutableStateOf("") }
    val (isSpeaking, setIsSpeaking) = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        JarvisOrb(
            state = if (isListening) OrbState.LISTENING else if (isSpeaking) OrbState.SPEAKING else OrbState.IDLE,
            mode = OrbMode.MODE_B,
            size = OrbSize.LARGE,
            modifier = Modifier
                .size(160.dp)
                .clickable(onClick = { onSpeakClicked() })
        )

        if (transcript.isNotEmpty()) {
            androidx.compose.material3.Text(
                text = "You: $transcript",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = JarvisTheme.ACCENT_CYAN,
                modifier = Modifier.padding(top = 24.dp),
            )
        }

        if (response.isNotEmpty()) {
            androidx.compose.material3.Text(
                text = "JARVIS: $response",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = JarvisTheme.ACCENT_PURPLE,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        androidx.compose.material3.Button(
            onClick = { onSpeakClicked() },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp),
        ) {
            androidx.compose.material3.Text(
                text = if (isListening) "Listening..." else "Tap to Speak",
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                color = Color.White,
            )
        }
    }
}