package com.jarvis.assistant

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import java.nio.charset.Charset

/**
 * Persistent startup diagnostics recorder for JARVIS Android.
 *
 * Records lifecycle events, navigation state, exceptions and relevant errors,
 * then exports the report to the public Downloads folder as
 * "JARVIS-startup-log.txt" using Android-compatible MediaStore APIs.
 */
object StartupDiagnostics {

    private const val TAG = "StartupDiagnostics"
    private const val FILE_NAME = "JARVIS-startup-log.txt"

    enum class EventType {
        APPLICATION_ON_CREATE,
        ACTIVITY_ON_CREATE,
        ACTIVITY_ON_START,
        ACTIVITY_ON_RESUME,
        ACTIVITY_ON_PAUSE,
        ACTIVITY_ON_STOP,
        PERMISSION_CHECK,
        PERMISSION_REQUEST,
        NAVIGATION_TRANSITION,
        EXCEPTION_CAUGHT,
        SET_CONTENT,
        WAKE_WORD_SERVICE_START,
        WAKE_WORD_SERVICE_STOP
    }

    data class Event(
        val eventType: EventType,
        val timestamp: Long,
        val message: String? = null,
        val exception: String? = null,
        val navigationDestination: String? = null
    )

    private val events = mutableListOf<Event>()

    /** Record a single startup/lifecycle event (thread-safe). */
    fun recordEvent(eventType: EventType, message: String? = null, exception: String? = null, navigationDestination: String? = null) {
        synchronized(events) {
            events.add(Event(eventType, System.currentTimeMillis(), message, exception, navigationDestination))
        }
    }

    /** Returns all recorded events (thread-safe). */
    fun getEvents(): List<Event> = synchronized(events) { events.toList() }

    private fun formatEvent(event: Event): String {
        return listOf(
            event.eventType.name,
            event.timestamp.toString(),
            event.message ?: "",
            event.exception ?: "",
            event.navigationDestination ?: ""
        ).joinToString("|")
    }

    /** Export the recorded events to the public Downloads folder as "JARVIS-startup-log.txt". */
    fun exportReportToDownloads(context: Context) {
        val logText = synchronized(events) { events.joinToString("\n") { formatEvent(it) } }
        val contentResolver = context.contentResolver

        // MediaStore public Downloads URI is available on API 29+. Guard for minSdk 24.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val cv = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                }
                val fileUri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: return
                val out = contentResolver.openOutputStream(fileUri) ?: return
                out.use {
                    it.write(logText.toByteArray(Charset.defaultCharset()))
                }
                Log.d(TAG, "Diagnostic report exported to Downloads via MediaStore: $fileUri")
                return
            } catch (e: Exception) {
                Log.e(TAG, "MediaStore export failed, falling back", e)
            }
        }

        // Fallback: app's external files dir (no permission needed for this app's own dir).
        try {
            val destFile = java.io.File(context.getExternalFilesDir(null), FILE_NAME)
            destFile.parentFile?.mkdirs()
            destFile.writeText(logText)
            Log.d(TAG, "Diagnostic report fallback written to: ${destFile.absolutePath}")
        } catch (e2: Exception) {
            Log.e(TAG, "All export methods failed", e2)
        }
    }
}
