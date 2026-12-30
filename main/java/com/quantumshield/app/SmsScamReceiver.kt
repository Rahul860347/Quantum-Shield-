package com.quantumshield.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat

class SmsScamReceiver : BroadcastReceiver() {

    private val highRiskKeywords = listOf(
        ".apk", "wedding", "challan", "e-challan", "bijli", "electricity",
        "*401#", "*21#", "*67#", "anydesk", "teamviewer", "rustdesk",
        "digital arrest", "cbi", "customs", "kyc", "account block",
        "pan update", "bit.ly", "tinyurl", "lottery", "prepaid task"
    )

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val fullBody = messages.joinToString(" ") { it.messageBody.lowercase() }
        val sender = messages.firstOrNull()?.originatingAddress ?: "Unknown"

        val matched = highRiskKeywords.filter { fullBody.contains(it) }
        if (matched.isNotEmpty()) {
            val channelId = "quantum_shield_alerts"
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(
                    NotificationChannel(channelId, "Quantum Alerts", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val notif = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("SCAM ALERT from $sender")
                .setContentText("Flags: ${matched.joinToString(", ")}")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            manager.notify(System.currentTimeMillis().toInt(), notif)
        }
    }
}
