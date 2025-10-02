// services/MyFirebaseMessagingService.kt
package com.quz.myquizy.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() { // "class" add kiya

    override fun onNewToken(token: String) {
        Log.d("FCM", "New token: $token")
        // Server pe send karein yeh token
        sendRegistrationToServer(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Handle notification here
        remoteMessage.notification?.let { notification ->
            showNotification(
                notification.title ?: "MyApp",
                notification.body ?: "New notification"
            )
        }

        // Data payload handle karein
        remoteMessage.data.isNotEmpty().let {
            Log.d("FCM", "Message data: ${remoteMessage.data}")
            // Custom data handle karein
        }
    }

    private fun showNotification(title: String, body: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Notification channel create karein (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "myapp_channel",
                "MyApp Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "MyApp notification channel"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, "myapp_channel")
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_info) //  Apna icon use karein
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }

    private fun sendRegistrationToServer(token: String) {
        // Yeh token backend pe save karein
        Log.d("FCM", "Send this token to server: $token")
        // Yahan API call karein token save karne ke liye
    }
}