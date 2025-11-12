package com.ncorti.kotlin.template.app.firebase

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ncorti.kotlin.template.app.R
import kotlin.random.Random

class DemoFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val channelId = NotificationHelper.ensureDefaultChannel(this)

        val title = message.notification?.title
            ?: message.data[KEY_TITLE]
            ?: getString(R.string.firebase_default_notification_title)

        val body = message.notification?.body
            ?: message.data[KEY_BODY]
            ?: message.data[KEY_MESSAGE]
            ?: getString(R.string.firebase_default_notification_body)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Notification permission not granted; dropping push message.")
            return
        }

        Log.d(TAG, "Message received from ${message.from}: $message")

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        with(NotificationManagerCompat.from(this)) {
            notify(Random.nextInt(0, Int.MAX_VALUE), notification)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i(TAG, "FCM token refreshed: $token")
    }

    private companion object {
        private const val TAG = "DemoFirebaseMessaging"
        private const val KEY_TITLE = "title"
        private const val KEY_BODY = "body"
        private const val KEY_MESSAGE = "message"
    }
}