package com.jarvis.assistant.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import com.jarvis.assistant.data.local.room.JarvisDatabase
import com.jarvis.assistant.data.local.room.entities.*
import com.jarvis.assistant.data.local.datastore.PreferencesDataStore
import com.jarvis.assistant.data.local.room.entities.*
import com.jarvis.assistant.domain.models.ChatMessage
import com.jarvis.assistant.domain.models.Conversation
import com.jarvis.assistant.domain.models.Memory
import com.jarvis.assistant.domain.models.Reminder
import com.jarvis.assistant.integration.ApiService
import kotlinx.coroutines.flow.Flow

class JarvisRepository(
    private val database: JarvisDatabase,
    private val dataStore: Preferences,
    private val apiService: ApiService,
    private val context: Context
) {

    // Conversation management
    fun getConversations(): Flow<List<ConversationEntity>> =
        database.conversationDao().getAllConversations()

    fun getArchivedConversations(): Flow<List<ConversationEntity>> =
        database.conversationDao().getArchivedConversations()

    suspend fun insertConversation(conversation: ConversationEntity): Long =
        database.conversationDao().insertConversation(conversation)

    suspend fun updateConversation(conversation: ConversationEntity): Int =
        database.conversationDao().updateConversation(conversation)

    suspend fun deleteConversation(conversation: ConversationEntity): Int =
        database.conversationDao().deleteConversation(conversation)

    suspend fun deleteConversationById(id: Long): Int =
        database.conversationDao().deleteConversationById(id)

    // Chat message management
    fun getMessages(conversationId: Long): Flow<List<ChatMessageEntity>> =
        database.chatMessageDao().getMessages(conversationId)

    suspend fun insertMessage(message: ChatMessageEntity): Long =
        database.chatMessageDao().insertMessage(message)

    suspend fun updateMessage(message: ChatMessageEntity): Int =
        database.chatMessageDao().updateMessage(message)

    suspend fun deleteMessage(message: ChatMessageEntity): Int =
        database.chatMessageDao().deleteMessage(message)

    suspend fun deleteConversationMessages(conversationId: Long): Int =
        database.chatMessageDao().deleteConversation(conversationId)

    // Memory management
    fun getAllMemories(): Flow<List<MemoryEntity>> =
        database.memoryDao().getAllMemories()

    suspend fun insertMemory(memory: MemoryEntity): Long =
        database.memoryDao().insertMemory(memory)

    suspend fun updateMemory(memory: MemoryEntity): Int =
        database.memoryDao().updateMemory(memory)

    suspend fun deleteMemory(memory: MemoryEntity): Int =
        database.memoryDao().deleteMemory(memory)

    fun getMemoriesByCategory(category: String): Flow<List<MemoryEntity>> =
        database.memoryDao().getMemoriesByCategory(category)

    // Reminder management
    fun getAllReminders(): Flow<List<ReminderEntity>> =
        database.reminderDao().getAllReminders()

    fun getUpcomingReminders(): Flow<List<ReminderEntity>> =
        database.reminderDao().getUpcomingReminders()

    fun getPendingReminders(): Flow<List<ReminderEntity>> =
        database.reminderDao().getPendingReminders()

    suspend fun insertReminder(reminder: ReminderEntity): Long =
        database.reminderDao().insertReminder(reminder)

    suspend fun updateReminder(reminder: ReminderEntity): Int =
        database.reminderDao().updateReminder(reminder)

    suspend fun deleteReminder(reminder: ReminderEntity): Int =
        database.reminderDao().deleteReminder(reminder)

    // AI chat functionality via FreeLLMAPI backend
    suspend fun streamChat(messages: List<ChatMessageEntity>, provider: String): String {
        return apiService.streamChat(messages, provider)
    }

    suspend fun testConnection(provider: String): Boolean {
        return apiService.testConnection(provider)
    }
}
