package com.jarvis.assistant.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ai.picovoice.porcupine.Porcupine
import ai.picovoice.porcupine.PorcupineException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

/**
 * Wake-word detection service using Porcupine (Picovoice) for real on-device detection.
 * Runs as a foreground service with microphone access for background/off-screen detection.
 * Handles runtime permissions, service lifecycle, and battery optimization.
 *
 * REQUIRES: Valid Porcupine access key and .ppn keyword model from Picovoice Console.
 * See https://console.picovoice.ai/ to obtain credentials.
 */
class WakeWordService : Service() {

    companion object {
        private const val TAG = "WakeWordService"
        private const val CHANNEL_ID = "jarvis_wake_word"
        private const val NOTIFICATION_ID = 1
        private const val WAKE_WORD_MODEL = "hey_jarvis.ppn"
        // Access key must be provided via secure storage (JarvisApp.getApiKey)
        // Get your key from https://console.picovoice.ai/
        const val ACCESS_KEY_PREF_KEY = "porcupine_access_key"
        const val ACTION_WAKE_WORD_DETECTED = "com.jarvis.assistant.WAKE_WORD_DETECTED"
    }

    // State flows for UI observation
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _wakeWordDetected = MutableStateFlow(false)
    val wakeWordDetected: StateFlow<Boolean> = _wakeWordDetected.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var porcupine: Porcupine? = null
    private var audioRecord: AudioRecord? = null
    private var wakeLock: android.os.PowerManager.WakeLock? = null
    private var coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
    private var processingJob: Job? = null

    private val wakeWordPhrase = "Hey JARVIS"

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "WakeWordService onCreate")
        createNotificationChannel()
        acquireWakeLock()
        startForeground(NOTIFICATION_ID, createNotification())
        initializePorcupine()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "WakeWordService onStartCommand")
        if (intent?.action == ACTION_WAKE_WORD_DETECTED) {
            handleWakeWordDetected()
        } else {
            startListening()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d(TAG, "WakeWordService onDestroy")
        stopListening()
        releasePorcupine()
        releaseWakeLock()
        coroutineScope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Wake Word Detection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Microphone access for wake word detection"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, com.jarvis.assistant.ui.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("JARVIS")
            .setContentText("Listening for \"$wakeWordPhrase\"...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(PowerManager::class.java)
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "WakeWordService::WakeLock"
        ).apply {
            setReferenceCounted(false)
            acquire()
        }
        Log.d(TAG, "Wake lock acquired")
    }

    private fun releaseWakeLock() {
        wakeLock?.run {
            if (isHeld) release()
            Log.d(TAG, "Wake lock released")
        }
        wakeLock = null
    }

    private fun initializePorcupine() {
        coroutineScope.launch {
            try {
                // Get access key from secure storage
                val accessKey = getApiKeyFromSecureStorage() ?: return@launch

                // Copy keyword model from assets to internal storage
                val modelFile = copyModelFromAssets(WAKE_WORD_MODEL)
                if (modelFile == null) {
                    _lastError.value = "Failed to copy wake word model"
                    Log.e(TAG, "Failed to copy model file")
                    return@launch
                }

                porcupine = Porcupine.Builder()
                    .setAccessKey(accessKey)
                    .setKeywordPath(modelFile.absolutePath)
                    .build(this@WakeWordService)

                Log.d(TAG, "Porcupine initialized successfully")
                _lastError.value = null
            } catch (e: PorcupineException) {
                val error = "Porcupine init failed: ${e.message}"
                _lastError.value = error
                Log.e(TAG, error, e)
                stopSelf()
            } catch (e: Exception) {
                val error = "Initialization error: ${e.message}"
                _lastError.value = error
                Log.e(TAG, error, e)
                stopSelf()
            }
        }
    }

    private fun copyModelFromAssets(modelName: String): File? {
        return try {
            val inputStream: InputStream = assets.open(modelName)
            val outputFile = File(filesDir, modelName)
            val outputStream = FileOutputStream(outputFile)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            outputFile
        } catch (e: IOException) {
            Log.e(TAG, "Failed to copy model $modelName", e)
            null
        }
    }

    private fun startListening() {
        if (_isListening.value || porcupine == null) {
            Log.w(TAG, "Already listening or Porcupine not initialized")
            return
        }

        val sampleRate = porcupine?.sampleRate ?: 16000
        val frameLength = porcupine?.frameLength ?: 512

        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        if (bufferSize == AudioRecord.ERROR || bufferSize == AudioRecord.ERROR_BAD_VALUE) {
            _lastError.value = "Invalid audio buffer size"
            Log.e(TAG, "Invalid buffer size for sampleRate=$sampleRate")
            return
        }

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize.coerceAtLeast(frameLength * 2)
        )

        try {
            audioRecord?.startRecording()
            _isListening.value = true
            _lastError.value = null
            Log.d(TAG, "Started listening at ${sampleRate}Hz, frameLength=$frameLength")

            processingJob = coroutineScope.launch {
                processAudioFrame(frameLength)
            }
        } catch (e: Exception) {
            _lastError.value = "Failed to start recording: ${e.message}"
            Log.e(TAG, "Failed to start recording", e)
            stopListening()
        }
    }

    private fun processAudioFrame(frameLength: Int) {
        val pcmBuffer = ShortArray(frameLength)
        val readBuffer = ShortArray(frameLength)

        // Loop while listening AND Porcupine is initialized
        // Using && ensures we stop when user stops listening OR Porcupine is ready
        while (_isListening.value && porcupine != null) {
            try {
                val readCount = audioRecord?.read(readBuffer, 0, frameLength) ?: -1

                if (readCount == frameLength) {
                    System.arraycopy(readBuffer, 0, pcmBuffer, 0, frameLength)

                    val keywordIndex = porcupine?.process(pcmBuffer) ?: -1

                    if (keywordIndex >= 0) {
                        Log.d(TAG, "Wake word detected! keywordIndex=$keywordIndex")
                        handleWakeWordDetected()
                    }
                } else if (readCount < 0) {
                    Log.w(TAG, "AudioRecord read error: $readCount")
                    _lastError.value = "Audio read error: $readCount"
                    break
                }
            } catch (e: Exception) {
                Log.e(TAG, "Processing error", e)
                _lastError.value = "Processing error: ${e.message}"
                break
            }
        }
    }

    private fun handleWakeWordDetected() {
        _wakeWordDetected.value = true

        // Broadcast wake word detected for UI/VoiceActivity
        val intent = Intent(ACTION_WAKE_WORD_DETECTED)
        sendBroadcast(intent)

        // Notify UI via notification update
        updateNotification("Wake word detected!")

        // Reset detection flag after brief moment
        coroutineScope.launch {
            kotlinx.coroutines.delay(500)
            _wakeWordDetected.value = false
            updateNotification("Listening for \"$wakeWordPhrase\"...")
        }
    }

    private fun updateNotification(text: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("JARVIS")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
    }

    fun stopListening() {
        if (!_isListening.value) return

        _isListening.value = false
        processingJob?.cancel()
        processingJob = null

        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping audio record", e)
        }
        audioRecord = null

        Log.d(TAG, "Stopped listening")
    }

    private fun releasePorcupine() {
        porcupine?.delete()
        porcupine = null
        Log.d(TAG, "Porcupine released")
    }

    /**
     * Check if microphone permission is granted
     */
    fun isPermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Check if service can run (permissions + initialization)
     */
    fun canStartListening(): Boolean {
        return isPermissionGranted() && porcupine != null
    }

    /**
     * Retrieve Porcupine access key from secure storage (EncryptedSharedPreferences).
     * Returns null if not configured.
     */
    private fun getApiKeyFromSecureStorage(): String? {
        return try {
            val app = applicationContext as? com.jarvis.assistant.JarvisApp
            app?.getApiKey(this, ACCESS_KEY_PREF_KEY)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to retrieve access key", e)
            null
        }
    }
}