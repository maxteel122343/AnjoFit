package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

object NotificationHelper {
    const val CHANNEL_GYMS = "anjofit_gyms"
    const val CHANNEL_MEETUPS = "anjofit_meetups"
    const val CHANNEL_PREMIUM = "anjofit_premium"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            manager.createNotificationChannels(
                listOf(
                    NotificationChannel(CHANNEL_GYMS, "Academias Parceiras", NotificationManager.IMPORTANCE_DEFAULT),
                    NotificationChannel(CHANNEL_MEETUPS, "Encontros e Lembretes", NotificationManager.IMPORTANCE_HIGH),
                    NotificationChannel(CHANNEL_PREMIUM, "Premium e Presentes", NotificationManager.IMPORTANCE_DEFAULT)
                )
            )
        }
    }

    fun showLocalNotification(
        context: Context,
        id: Int,
        channelId: String,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }
}
