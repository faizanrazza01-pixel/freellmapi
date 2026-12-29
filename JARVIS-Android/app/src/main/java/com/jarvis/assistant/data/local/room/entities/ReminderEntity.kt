package com.jarvis.assistant.data.local.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val scheduledAt: Long,
    val repeat: String = "none", // "none" | "daily" | "weekly"
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
