package com.example.helloworld.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.helloworld.MainActivity
import com.example.helloworld.R

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "calendar_reminder"
        const val EXTRA_TITLE = "title"
        const val EXTRA_CONTENT = "content"
        const val EXTRA_ID = "id"

        fun pendingIntent(
            ctx: Context,
            eventId: Int,
            title: String,
            content: String
        ): PendingIntent {
            val intent = Intent(ctx, ReminderReceiver::class.java).apply {
                putExtra(EXTRA_ID, eventId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_CONTENT, content)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                        PendingIntent.FLAG_IMMUTABLE else 0)
            return PendingIntent.getBroadcast(ctx, eventId, intent, flags)
        }
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        android.util.Log.e("alarm", "↓↓↓↓ 系统进入 onReceive 了 ↓↓↓↓")

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "日程提醒"
        val content = intent.getStringExtra(EXTRA_CONTENT) ?: "您有一个事件即将开始"
        val id = intent.getIntExtra(EXTRA_ID, 0)

        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 8.0+ 创建渠道
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "日程提醒",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "事件到达时响铃+震动"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000)
            }
            nm.createNotificationChannel(channel)
        }

        // 点击意图
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                    PendingIntent.FLAG_IMMUTABLE else 0)
        val clickPI = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), flags
        )

        // 构建通知（使用系统默认声音+震动）
        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(content)
            .setAutoCancel(true)
            .setContentIntent(clickPI)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE)
            .build()

        nm.notify(id, notification)
        android.util.Log.e("alarm", "通知已弹出  id=$id")
    }
}