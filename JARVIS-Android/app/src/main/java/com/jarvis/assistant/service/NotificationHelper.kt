package com.jarvis.assistant.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationHelper {
    private const val CHANNEL_ID = "jarvis_notifications"
    private const val CHANNEL_ID_WAKWORD = "jarvis_wake_word"
    private const val CHANNEL_ID_REMINDERS = "jarvis_reminders"
    private const val CHANNEL_ID_GENERAL = "jarvis_general"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val wakeWordChannel = NotificationChannel(
                CHANNEL_ID_WAKWORD,
                "Wake Word Detection",
                android.app.NotificationManager.IMPORTANCE_LOW
            )
            val reminderChannel = NotificationChannel(
                CHANNEL_ID_REMINDERS,
                "Reminders",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            )
            val generalChannel = NotificationChannel(
                CHANNEL_ID_GENERAL,
                "General Notifications",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            )

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(wakeWordChannel)
            manager.createNotificationChannel(reminderChannel)
            manager.createNotificationChannel(generalChannel)
        }
    }

    fun createWakeWordNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = androidx.core.app.NotificationCompat.Builder(context, CHANNEL_ID_WAKWORD)
            .setContentTitle("JARVIS")
            .setContentText("Listening for wake word...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        manager.notify(1, notification)
    }
}