package com.waautomator.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Auto Reply Rule
 * Defines automatic responses to incoming messages
 */
@Entity(tableName = "auto_replies")
data class AutoReply(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val keyword: String,              // Trigger keyword
    val response: String,            // Auto response message
    val isActive: Boolean = true,
    val useRegex: Boolean = false,  // Use regex matching
    val caseSensitive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Bulk Message
 * For sending messages to multiple contacts
 */
@Entity(tableName = "bulk_messages")
data class BulkMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val message: String,
    val contactList: String,         // Comma-separated phone numbers
    val scheduledTime: Long? = null, // Scheduled for later
    val status: MessageStatus = MessageStatus.DRAFT,
    val sentCount: Int = 0,
    val failedCount: Int = 0,
    val totalCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val sentAt: Long? = null
)

/**
 * Quick Reply
 * Canned responses for quick sending
 */
@Entity(tableName = "quick_replies")
data class QuickReply(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val shortcut: String,           // Short code to trigger
    val message: String,
    val category: String? = null,
    val useCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Chat Bot
 * AI-powered chat automation
 */
@Entity(tableName = "chat_bots")
data class ChatBot(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val greeting: String,           // Initial greeting
    val isActive: Boolean = true,
    val responses: String,          // JSON of responses
    val useAI: Boolean = false,   // Use AI for responses
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Contact Label
 * For organizing contacts
 */
@Entity(tableName = "labels")
data class Label(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: String = "#FF5722",
    val contactCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Scheduled Message
 * Messages scheduled for future sending
 */
@Entity(tableName = "scheduled_messages")
data class ScheduledMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val contactName: String,
    val phoneNumber: String,
    val message: String,
    val scheduledTime: Long,
    val repeatType: RepeatType = RepeatType.ONCE,
    val isActive: Boolean = true,
    val status: MessageStatus = MessageStatus.SCHEDULED,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Message Log
 * Track all sent messages
 */
@Entity(tableName = "message_logs")
data class MessageLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val contactName: String,
    val phoneNumber: String,
    val message: String,
    val type: MessageType,
    val status: MessageStatus,
    val sentAt: Long = System.currentTimeMillis(),
    val errorMessage: String? = null
)

/**
 * App Settings
 */
@Entity(tableName = "settings")
data class AppSettings(
    @PrimaryKey
    val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class MessageStatus {
    DRAFT,
    SCHEDULED,
    SENDING,
    SENT,
    FAILED,
    CANCELLED
}

enum class MessageType {
    AUTO_REPLY,
    BULK,
    QUICK_REPLY,
    SCHEDULED,
    BROADCAST,
    CHAT_BOT
}

enum class RepeatType {
    ONCE,
    DAILY,
    WEEKLY,
    MONTHLY
}
