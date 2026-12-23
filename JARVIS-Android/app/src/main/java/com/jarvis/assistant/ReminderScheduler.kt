package com.jarvis.assistant

import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkRequest
import androidx.work.WorkResult
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Schedules reminders using WorkManager.
 * Requires the WorkManager initialization in Application.
 */
class ReminderScheduler {

    companion object {
        private const val TAG = "ReminderScheduler"

        fun scheduleReminder(context: Context, triggerAtMillis: Long, reminderId: Long) {
            val request = reminderWorkRequest(context, triggerAtMillis, reminderId)
            WorkManager.getInstance(context).enqueueUniqueWork(
                "reminder_$reminderId",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}

/**
 * Worker that runs at a specific time and fires the reminder.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): WorkResult {
        // Fire reminder notification
        val reminderId = params.inputData.getLong("reminder_id", -1)
        val title = params.inputData.getString("reminder_title") ?: "Reminder"
        val content = params.inputData.getString("reminder_content") ?: ""

        val intent = Intent().apply {
            putExtra("reminder_id", reminderId)
            putExtra("reminder_title", title)
            putExtra("reminder_content", content)
        }

        val receiver = Class.forName("com.jarvis.assistant.service.ReminderReceiver").getDeclaredConstructor().newInstance()
        receiver.javaClass.getMethod("onReceive", Context::class.java, Intent::class.java).invoke(receiver, context, intent)

        return WorkResult.success()
    }
}

// Extension to build reminder request
object ReminderWorkerKt {
    fun reminderWorkRequest(context: Context, triggerAtMillis: Long, reminderId: Long): WorkRequest {
        val initialDelay = (triggerAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(
                androidx.work.WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .setNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        return request
    }
}