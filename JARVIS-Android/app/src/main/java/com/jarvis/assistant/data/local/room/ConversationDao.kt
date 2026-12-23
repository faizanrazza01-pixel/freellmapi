package com.jarvis.assistant.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jarvis.assistant.data.local.room.entities.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {

    @Query("SELECT * FROM conversations ORDER BY createdAt DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Update
    suspend fun updateConversation(conversation: ConversationEntity): Int

    @Delete
    suspend fun deleteConversation(conversation: ConversationEntity): Int

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteConversationById(id: Long): Int

    @Query("SELECT * FROM conversations WHERE archived = true ORDER BY createdAt DESC")
    fun getArchivedConversations(): Flow<List<ConversationEntity>>
}
