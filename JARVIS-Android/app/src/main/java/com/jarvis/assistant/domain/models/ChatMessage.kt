package com.jarvis.assistant.domain.models

data class ChatMessage(
    val id: Long,
    val conversationId: Long,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val timestamp: Long,
    val model: String? = null,
    val tokensUsed: Long = 0
)

data class Memory(
    val id: Long,
    val content: String,
    val category: String, // "preference" | "fact" | "project" | "note" | "instruction"
    val createdAt: Long,
    val updatedAt: Long
)

data class Reminder(
    val id: Long,
    val title: String,
    val scheduledAt: Long,
    val repeat: String, // "none" | "daily" | "weekly"
    val completed: Boolean = false,
    val createdAt: Long
)

enum class RepeatRule { NONE, DAILY, WEEKLY, CUSTOM }