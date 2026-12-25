package com.jarvis.assistant.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Boot receiver that restarts the wake-word service after system reboot.
 * Triggered by android.intent.action.BOOT_COMPLETED.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val serviceIntent = Intent(context, WakeWordService::class.java)
        androidx.core.content.ContextCompat.startForegroundService(context, serviceIntent)
    }
}