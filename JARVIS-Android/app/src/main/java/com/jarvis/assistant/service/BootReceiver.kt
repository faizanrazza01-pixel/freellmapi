package com.jarvis.assistant.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

/**
 * Boot receiver that restarts the wake-word service after system reboot.
 * Triggered by android.intent.action.BOOT_COMPLETED.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Re-start the wake-word foreground service
        val intent = Intent(context, com.jarvis.assistant.service.WakeWordService::class.java)
        android.content.ContextCompat.startForegroundService(context, intent)
    }
}