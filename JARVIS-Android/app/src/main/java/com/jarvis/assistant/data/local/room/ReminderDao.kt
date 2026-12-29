package com.jarvis.assistant.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jarvis.assistant.data.local.room.entities.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders ORDER BY scheduledAt ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity): Int

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity): Int

    @Query("SELECT * FROM reminders WHERE scheduledAt > 0 ORDER BY scheduledAt ASC")
    fun getUpcomingReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE completed = false AND scheduledAt > 0 ORDER BY scheduledAt ASC")
    fun getPendingReminders(): Flow<List<ReminderEntity>>
}
