package com.jarvis.assistant.domain.repository

import androidx.datastore.preferences.core.Preferences
import com.jarvis.assistant.data.local.room.JarvisDatabase
import com.jarvis.assistant.domain.models.Conversation
import com.jarvis.assistant.domain.models.ChatMessage
import com.jarvis.assistant.domain.models.Memory
import com.jarvis.assistant.domain.models.Reminder
import com.jarvis.assistant.integration.ApiService
import kotlinx.coroutines.flow.Flow

abstract class Repository(
    private val roomDatabase: JarvisDatabase,
    private val dataStore: Preferences,
    private val apiService: ApiService
) {
    // Extension property to access dataStore preferences conveniently
    val preferences: Preferences get() = dataStore
} {
    // Conversation management
    abstract fun getConversations(): Flow<List<Conversation>>
    abstract fun insertConversation(conversation: Conversation)
    abstract fun updateConversation(conversation: Conversation)
    abstract fun deleteConversation(conversation: Conversation)
    abstract fun getArchivedConversations(): Flow<List<Conversation>>

    // Chat message management
    abstract fun getMessages(conversationId: Long): Flow<List<ChatMessage>>
    abstract fun insertMessage(message: ChatMessage)
    abstract fun deleteMessage(message: ChatMessage)

    // Memory management
    abstract fun getAllMemories(): Flow<List<Memory>>
    abstract fun insertMemory(memory: Memory)
    abstract fun deleteMemory(memory: Memory)
    abstract fun getMemoriesByCategory(category: String): Flow<List<Memory>>

    // Reminder management
    abstract fun getAllReminders(): Flow<List<Reminder>>
    abstract fun insertReminder(reminder: Reminder)
    abstract fun updateReminder(reminder: Reminder)
    abstract fun deleteReminder(reminder: Reminder)
    abstract fun getUpcomingReminders(): Flow<List<Reminder>>
    abstract fun getPendingReminders(): Flow<List<Reminder>>

    // AI chat functionality
    abstract fun getStreamingResponse(messages: List<ChatMessage>, provider: String): String
    abstract fun testConnection(provider: String): Boolean
}