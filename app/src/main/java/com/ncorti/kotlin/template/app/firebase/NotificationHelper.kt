package com.ncorti.kotlin.template.app.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.content.getSystemService
import com.ncorti.kotlin.template.app.R

object NotificationHelper {

    fun ensureDefaultChannel(context: Context): String {
        val channelId = context.getString(R.string.firebase_notification_channel_id)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = context.getString(R.string.firebase_notification_channel_name)
            val channelDescription =
                context.getString(R.string.firebase_notification_channel_description)

            val notificationManager: NotificationManager? = context.getSystemService()
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = channelDescription
            }
            notificationManager?.createNotificationChannel(channel)
        }

        return channelId
    }
}
