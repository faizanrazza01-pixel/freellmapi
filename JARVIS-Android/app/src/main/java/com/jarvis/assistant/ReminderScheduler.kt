package com.jarvis.assistant

import android.content.Context
import android.content.Intent
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class ReminderScheduler {
    companion object {
        fun scheduleReminder(
            context: Context,
            triggerAtMillis: Long,
            reminderId: Long,
            title: String = "Reminder",
            content: String = ""
        ) {
            val request = buildReminderWorkRequest(
                triggerAtMillis,
                reminderId,
                title,
                content
            )

            WorkManager.getInstance(context).enqueueUniqueWork(
                "reminder_$reminderId",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val reminderId = inputData.getLong("reminder_id", -1)
        val title = inputData.getString("reminder_title") ?: "Reminder"
        val content = inputData.getString("reminder_content") ?: ""

        val intent = Intent().apply {
            putExtra("reminder_id", reminderId)
            putExtra("reminder_title", title)
            putExtra("reminder_content", content)
        }

        com.jarvis.assistant.service.ReminderReceiver()
            .onReceive(applicationContext, intent)

        return Result.success()
    }
}

private fun buildReminderWorkRequest(
    triggerAtMillis: Long,
    reminderId: Long,
    title: String,
    content: String
): OneTimeWorkRequest {
    val initialDelay =
        (triggerAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)

    val inputData = Data.Builder()
        .putLong("reminder_id", reminderId)
        .putString("reminder_title", title)
        .putString("reminder_content", content)
        .build()

    return OneTimeWorkRequestBuilder<ReminderWorker>()
        .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
        .setInputData(inputData)
        .build()
}
