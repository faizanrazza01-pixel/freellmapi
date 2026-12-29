package com.jarvis.assistant

import android.app.Application
import android.content.Context

class JarvisInitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.jarvis.assistant.service.NotificationHelper.createNotificationChannels(this)
        // WorkManager auto-initializes; no manual initialize needed
    }
}