package com.waautomator.app.domain.service

import android.content.*
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import com.waautomator.app.data.local.*
import com.waautomator.app.data.model.*
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * WhatsApp Service
 * Handles sending messages via WhatsApp
 */
@Singleton
class WhatsAppService @Inject constructor(
    private val context: Context,
    private val messageLogDao: MessageLogDao
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    /**
     * Send message via WhatsApp
     */
    fun sendMessage(phoneNumber: String, message: String): Result<MessageLog> {
        return try {
            val formattedNumber = formatPhoneNumber(phoneNumber)
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?phone=$formattedNumber&text=${Uri.encode(message)}")
                setPackage("com.whatsapp")
            }
            
            // Try WhatsApp Business first
            if (!isAppInstalled("com.whatsapp.w4b")) {
                if (!isAppInstalled("com.whatsapp")) {
                    return Result.failure(Exception("WhatsApp not installed"))
                }
            }
            
            // Start WhatsApp
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            
            // Log the message
            val log = MessageLog(
                contactName = formattedNumber,
                phoneNumber = formattedNumber,
                message = message,
                type = MessageType.BULK,
                status = MessageStatus.SENT
            )
            
            Result.success(log)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Send bulk messages with delay
     */
    fun sendBulkMessages(
        messages: List<Pair<String, String>>, // Pair<phone, message>
        delayBetween: Long = 5000 // 5 seconds delay
    ): List<Result<MessageLog>> = runBlocking {
        messages.mapIndexed { index, (phone, message) ->
            // Add delay between messages (anti-ban)
            if (index > 0) {
                delay(delayBetween)
            }
            
            // Send message
            val result = sendMessage(phone, message)
            
            // Log result
            val log = MessageLog(
                contactName = phone,
                phoneNumber = phone,
                message = message,
                type = MessageType.BULK,
                status = if (result.isSuccess) MessageStatus.SENT else MessageStatus.FAILED,
                errorMessage = result.exceptionOrNull()?.message
            )
            messageLogDao.insert(log)
            
            result
        }
    }
    
    /**
     * Open chat with specific contact
     */
    fun openChat(phoneNumber: String): Intent {
        val formattedNumber = formatPhoneNumber(phoneNumber)
        
        return Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://api.whatsapp.com/send?phone=$formattedNumber")
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    
    /**
     * Check if WhatsApp is installed
     */
    fun isWhatsAppInstalled(): Boolean {
        return isAppInstalled("com.whatsapp") || isAppInstalled("com.whatsapp.w4b")
    }
    
    /**
     * Get default SMS app
     */
    fun isDefaultSmsApp(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            context.packageName == Telephony.Sms.getDefaultSmsPackage(context)
        } else {
            true
        }
    }
    
    /**
     * Format phone number
     */
    private fun formatPhoneNumber(phone: String): String {
        return phone.replace(Regex("[^0-9+]"), "")
            .let { num ->
                if (num.startsWith("+")) num
                else if (num.startsWith("0")) "+${num.substring(1)}"
                else num
            }
    }
    
    private fun isAppInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
    }
}

/**
 * Auto Reply Service
 * Handles automatic responses
 */
@Singleton
class AutoReplyService @Inject constructor(
    private val context: Context,
    private val autoReplyDao: AutoReplyDao,
    private val whatsAppService: WhatsAppService
) {
    /**
     * Process incoming message and send auto reply
     */
    suspend fun processAndReply(phoneNumber: String, receivedMessage: String) {
        val replies = autoReplyDao.getActiveReplies()
        
        for (reply in replies) {
            if (matchesKeyword(receivedMessage, reply)) {
                // Send auto reply
                whatsAppService.sendMessage(phoneNumber, reply.response)
                break
            }
        }
    }
    
    private fun matchesKeyword(message: String, reply: AutoReply): Boolean {
        val msgLower = if (reply.caseSensitive) message else message.lowercase()
        val keyLower = if (reply.caseSensitive) reply.keyword else reply.keyword.lowercase()
        
        return if (reply.useRegex) {
            try {
                Regex(keyLower).containsMatchIn(msgLower)
            } catch (e: Exception) {
                msgLower.contains(keyLower)
            }
        } else {
            msgLower.contains(keyLower)
        }
    }
}

/**
 * Scheduler Service
 * Handles scheduled messages
 */
@Singleton
class SchedulerService @Inject constructor(
    private val context: Context,
    private val scheduledMessageDao: ScheduledMessageDao,
    private val whatsAppService: WhatsAppService
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
    
    /**
     * Schedule a message
     */
    fun scheduleMessage(message: ScheduledMessage) {
        val intent = Intent(context, ScheduledMessageReceiver::class.java).apply {
            putExtra("message_id", message.id)
            putExtra("phone", message.phoneNumber)
            putExtra("text", message.message)
        }
        
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            message.id.toInt(),
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                android.app.AlarmManager.RTC_WAKEUP,
                message.scheduledTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                android.app.AlarmManager.RTC_WAKEUP,
                message.scheduledTime,
                pendingIntent
            )
        }
    }
    
    /**
     * Cancel scheduled message
     */
    fun cancelSchedule(messageId: Long) {
        val intent = Intent(context, ScheduledMessageReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            messageId.toInt(),
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
    
    /**
     * Check for due messages
     */
    suspend fun checkDueMessages() {
        val messages = scheduledMessageDao.getDueMessages(System.currentTimeMillis())
        
        for (message in messages) {
            whatsAppService.sendMessage(message.phoneNumber, message.message)
            
            // Update status
            scheduledMessageDao.update(
                message.copy(status = MessageStatus.SENT)
            )
            
            // Reschedule if recurring
            if (message.repeatType != RepeatType.ONCE) {
                // Calculate next occurrence and reschedule
            }
        }
    }
}

/**
 * Broadcast Receiver for scheduled messages
 */
class ScheduledMessageReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // Handle scheduled message
    }
}
