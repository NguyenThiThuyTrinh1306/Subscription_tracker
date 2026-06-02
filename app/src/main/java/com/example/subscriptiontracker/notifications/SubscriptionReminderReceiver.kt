package com.example.subscriptiontracker.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.AlarmManager
import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.subscriptiontracker.MainActivity
import com.example.subscriptiontracker.R

class SubscriptionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        createChannel(context)

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Subscription reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "A subscription renewal is coming up."
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, System.currentTimeMillis().toInt())

        when (intent.action) {
            ACTION_STOP -> {
                NotificationManagerCompat.from(context).cancel(notificationId)
                return
            }
            ACTION_SNOOZE -> {
                NotificationManagerCompat.from(context).cancel(notificationId)
                scheduleSnooze(context, title, body)
                return
            }
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = Intent(context, SubscriptionReminderReceiver::class.java).apply {
            action = ACTION_STOP
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + STOP_REQUEST_OFFSET,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(context, SubscriptionReminderReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + SNOOZE_REQUEST_OFFSET,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_subtrack)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_stat_subtrack, "Dừng", stopPendingIntent)
            .addAction(R.drawable.ic_stat_subtrack, "Báo lại 10 phút", snoozePendingIntent)
            .setAutoCancel(true)
            .build()

        context.postNotificationSafely(notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    private fun Context.postNotificationSafely(notificationId: Int, notification: android.app.Notification) {
        if (!canPostNotifications()) return
        runCatching {
            NotificationManagerCompat.from(this).notify(notificationId, notification)
        }
    }

    private fun Context.canPostNotifications(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    private fun scheduleSnooze(context: Context, title: String, body: String) {
        val notificationId = System.currentTimeMillis().toInt()
        val intent = Intent(context, SubscriptionReminderReceiver::class.java)
            .putExtra(EXTRA_TITLE, title)
            .putExtra(EXTRA_BODY, body)
            .putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + SNOOZE_DELAY_MILLIS,
            pendingIntent,
        )
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Subscription reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Renewal and trial-ending reminders"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val ACTION_SHOW = "com.example.subscriptiontracker.action.SHOW_REMINDER"
        private const val ACTION_STOP = "com.example.subscriptiontracker.action.STOP_REMINDER"
        private const val ACTION_SNOOZE = "com.example.subscriptiontracker.action.SNOOZE_REMINDER"
        private const val CHANNEL_ID = "subscription_reminders"
        private const val SNOOZE_DELAY_MILLIS = 10 * 60 * 1000L
        private const val STOP_REQUEST_OFFSET = 10_000
        private const val SNOOZE_REQUEST_OFFSET = 20_000
    }
}
