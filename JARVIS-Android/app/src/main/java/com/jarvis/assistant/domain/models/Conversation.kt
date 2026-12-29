package com.jarvis.assistant.domain.models

data class Conversation(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val archived: Boolean = false
)