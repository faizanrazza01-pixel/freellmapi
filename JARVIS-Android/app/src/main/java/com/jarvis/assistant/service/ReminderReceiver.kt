package com.jarvis.assistant.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.jarvis.assistant.data.local.room.entities.ReminderEntity

/**
 * Broadcast receiver for reminder notifications.
 * Triggered by WorkManager when a reminder is due.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra("reminder_id", 0)
        val title = intent.getStringExtra("reminder_title") ?: "Reminder"
        val content = intent.getStringExtra("reminder_content") ?: ""

        // Show notification
        val manager = NotificationManagerCompat.from(context)
        val notification = androidx.core.app.NotificationCompat.Builder(context, "jarvis_reminders")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Reminder: $title")
            .setContentText(content)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        manager.notify(reminderId.toInt(), notification)
    }
}