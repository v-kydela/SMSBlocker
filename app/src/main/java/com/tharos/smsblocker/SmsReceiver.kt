package com.tharos.smsblocker

import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.provider.BlockedNumberContract
import android.provider.Telephony
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val isDefaultApp = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName

        // Prevent duplicate notifications and processing:
        // If we are the default app, we only handle SMS_DELIVER_ACTION.
        // If we are NOT the default app, we handle SMS_RECEIVED_ACTION.
        val shouldProcess = if (isDefaultApp) {
            action == Telephony.Sms.Intents.SMS_DELIVER_ACTION
        } else {
            action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION
        }

        if (shouldProcess) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            if (messages.isNullOrEmpty()) return

            // Combine multi-part SMS messages into a single body
            val firstMessage = messages[0]
            val sender = firstMessage.displayOriginatingAddress ?: return
            val body = messages.joinToString("") { it.displayMessageBody ?: "" }
            val timestamp = firstMessage.timestampMillis
            
            Log.d("SmsReceiver", "Intercepted SMS from $sender: $body")
            
            val keywords = getBlockerKeywords(context)
            val isSpam = isSpamByKeyword(body, keywords)

            if (isSpam) {
                Log.d("SmsReceiver", "Spam keyword detected! Saving to spam folder.")
                blockSender(context, sender, body)
                
                if (isDefaultApp) {
                    saveToTelephony(context, sender, body, timestamp, isSpam = true)
                }
                
                // Notify the user that a message was blocked so they can find it in the spam folder
                showBlockedNotification(context, sender)
            } else {
                if (isDefaultApp) {
                    // If we are the default app and it's NOT spam, 
                    // we MUST manually save it to the system provider as a single combined message.
                    saveToTelephony(context, firstMessage.originatingAddress ?: sender, body, timestamp, isSpam = false)
                }
                // Suppress push notification for carrier 7726 spam report confirmation SMS
                if (is7726Shortcode(sender)) {
                    Log.d("SmsReceiver", "Suppressed push notification for 7726 carrier response")
                } else {
                    showNotification(context, sender, body, timestamp)
                }
            }
            notifyDatabaseChange(context)
        }
    }

    private fun notifyDatabaseChange(context: Context) {
        try {
            context.contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
            context.contentResolver.notifyChange("content://mms-sms/conversations/".toUri(), null)
        } catch (e: Exception) {
            Log.e("SmsReceiver", "Error notifying database change", e)
        }
    }

    private fun saveToTelephony(context: Context, sender: String, body: String, timestamp: Long, isSpam: Boolean) {
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, sender)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, timestamp)
                put(Telephony.Sms.READ, if (isSpam) 1 else 0)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
            }
            val uri = context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
            
            if (isSpam && uri != null) {
                // Try to mark the thread as spam immediately so it doesn't appear in the main inbox
                val threadId = context.contentResolver.query(uri, arrayOf("thread_id"), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
                
                if (threadId != null) {
                    val threadValues = ContentValues().apply {
                        put("type", 4) // SPAM
                        put("archived", 1)
                    }
                    val threadUri = "content://mms-sms/conversations/$threadId".toUri()
                    context.contentResolver.update(threadUri, threadValues, null, null)
                    
                    // Record timestamp for auto-deletion after 7 days (handled in MainActivity)
                    context.getSharedPreferences("spam_timestamps", Context.MODE_PRIVATE).edit {
                        putLong(threadId, System.currentTimeMillis())
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SmsReceiver", "Error saving message to provider", e)
        }
    }

    private fun blockSender(context: Context, phoneNumber: String, messageBody: String? = null) {
        reportSpamToCarrier(context, phoneNumber, messageBody)
        try {
            val values = ContentValues().apply {
                put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, phoneNumber)
            }
            context.contentResolver.insert(BlockedNumberContract.BlockedNumbers.CONTENT_URI, values)
            Log.i("SmsReceiver", "Successfully blocked $phoneNumber via system.")
        } catch (e: Exception) {
            Log.e("SmsReceiver", "Could not block number. App might not be the default SMS/Dialer app.", e)
        }
    }
}
