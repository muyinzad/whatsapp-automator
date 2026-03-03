package com.waautomator.app.data.local

import androidx.room.*
import com.waautomator.app.data.model.*

@Dao
interface AutoReplyDao {
    @Query("SELECT * FROM auto_replies ORDER BY createdAt DESC")
    suspend fun getAllReplies(): List<AutoReply>
    
    @Query("SELECT * FROM auto_replies WHERE isActive = 1")
    suspend fun getActiveReplies(): List<AutoReply>
    
    @Query("SELECT * FROM auto_replies WHERE keyword LIKE '%' || :keyword || '%'")
    suspend fun findReply(keyword: String): AutoReply?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reply: AutoReply): Long
    
    @Update
    suspend fun update(reply: AutoReply)
    
    @Delete
    suspend fun delete(reply: AutoReply)
}

@Dao
interface BulkMessageDao {
    @Query("SELECT * FROM bulk_messages ORDER BY createdAt DESC")
    suspend fun getAllMessages(): List<BulkMessage>
    
    @Query("SELECT * FROM bulk_messages WHERE status = :status")
    suspend fun getMessagesByStatus(status: MessageStatus): List<BulkMessage>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: BulkMessage): Long
    
    @Update
    suspend fun update(message: BulkMessage)
    
    @Delete
    suspend fun delete(message: BulkMessage)
}

@Dao
interface QuickReplyDao {
    @Query("SELECT * FROM quick_replies ORDER BY useCount DESC")
    suspend fun getAllReplies(): List<QuickReply>
    
    @Query("SELECT * FROM quick_replies WHERE shortcut = :shortcut")
    suspend fun findByShortcut(shortcut: String): QuickReply?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reply: QuickReply): Long
    
    @Update
    suspend fun update(reply: QuickReply)
    
    @Delete
    suspend fun delete(reply: QuickReply)
}

@Dao
interface ChatBotDao {
    @Query("SELECT * FROM chat_bots ORDER BY createdAt DESC")
    suspend fun getAllBots(): List<ChatBot>
    
    @Query("SELECT * FROM chat_bots WHERE isActive = 1")
    suspend fun getActiveBots(): List<ChatBot>
    
    @Query("SELECT * FROM chat_bots WHERE id = :id")
    suspend fun getBotById(id: Long): ChatBot?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bot: ChatBot): Long
    
    @Update
    suspend fun update(bot: ChatBot)
    
    @Delete
    suspend fun delete(bot: ChatBot)
}

@Dao
interface ScheduledMessageDao {
    @Query("SELECT * FROM scheduled_messages WHERE isActive = 1 ORDER BY scheduledTime ASC")
    suspend fun getScheduledMessages(): List<ScheduledMessage>
    
    @Query("SELECT * FROM scheduled_messages WHERE scheduledTime <= :time AND isActive = 1")
    suspend fun getDueMessages(time: Long): List<ScheduledMessage>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ScheduledMessage): Long
    
    @Update
    suspend fun update(message: ScheduledMessage)
    
    @Delete
    suspend fun delete(message: ScheduledMessage)
}

@Dao
interface MessageLogDao {
    @Query("SELECT * FROM message_logs ORDER BY sentAt DESC LIMIT 100")
    suspend fun getRecentLogs(): List<MessageLog>
    
    @Query("SELECT * FROM message_logs WHERE type = :type ORDER BY sentAt DESC")
    suspend fun getLogsByType(type: MessageType): List<MessageLog>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: MessageLog): Long
    
    @Query("DELETE FROM message_logs WHERE sentAt < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE `key` = :key")
    suspend fun getSetting(key: String): AppSettings?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: AppSettings)
    
    @Query("DELETE FROM settings WHERE `key` = :key")
    suspend fun deleteSetting(key: String)
}

@Database(
    entities = [
        AutoReply::class,
        BulkMessage::class,
        QuickReply::class,
        ChatBot::class,
        ScheduledMessage::class,
        MessageLog::class,
        AppSettings::class,
        Label::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WhatsAppAutomatorDB : RoomDatabase() {
    abstract fun autoReplyDao(): AutoReplyDao
    abstract fun bulkMessageDao(): BulkMessageDao
    abstract fun quickReplyDao(): QuickReplyDao
    abstract fun chatBotDao(): ChatBotDao
    abstract fun scheduledMessageDao(): ScheduledMessageDao
    abstract fun messageLogDao(): MessageLogDao
    abstract fun settingsDao(): SettingsDao
}
