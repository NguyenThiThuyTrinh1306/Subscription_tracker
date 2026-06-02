package com.example.subscriptiontracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.subscriptiontracker.data.Subscription
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private var lastScheduledSignature: String? = null

    fun scheduleAll(subscriptions: List<Subscription>) {
        val signature = subscriptions.joinToString("|") { subscription ->
            "${subscription.id}:${subscription.renewalDate}:${subscription.price}:${subscription.currency}:${subscription.isTrial}:${subscription.reminderTimings.joinToString(",") { it.name }}"
        }
        if (signature == lastScheduledSignature) return
        lastScheduledSignature = signature
        subscriptions.forEach(::scheduleSubscription)
    }

    private fun scheduleSubscription(subscription: Subscription) {
        subscription.reminderTimings.forEach { timing ->
            val reminderDate = subscription.renewalDate.minusDays(timing.daysBefore)
            if (reminderDate.isBefore(LocalDate.now())) return@forEach

            val triggerAtMillis = reminderDate.toReminderTriggerMillis()

            val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), subscription.renewalDate).coerceAtLeast(0)
            val whenText = when (daysLeft) {
                0L -> "today"
                1L -> "tomorrow"
                else -> "in $daysLeft days"
            }
            val renewalDate = subscription.renewalDate.format(DateTimeFormatter.ofPattern("MMM d"))
            val title = if (subscription.isTrial) "Trial ending" else "Renewal reminder"
            val body = if (subscription.isTrial) {
                "${subscription.serviceName} trial ends $whenText · $renewalDate"
            } else {
                "${subscription.serviceName} renews $whenText · ${subscription.currency}${"%.2f".format(subscription.price)}"
            }

            val requestCode = "${subscription.id}_${timing.name}".hashCode()
            val intent = Intent(context, SubscriptionReminderReceiver::class.java)
                .setAction(SubscriptionReminderReceiver.ACTION_SHOW)
                .putExtra(SubscriptionReminderReceiver.EXTRA_TITLE, title)
                .putExtra(SubscriptionReminderReceiver.EXTRA_BODY, body)
                .putExtra(SubscriptionReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            alarmManager.cancel(pendingIntent)
            scheduleAlarm(triggerAtMillis, pendingIntent)
        }
    }

    private fun scheduleAlarm(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms() -> {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
            else -> {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }

    private fun LocalDate.toReminderTriggerMillis(): Long {
        val now = LocalDateTime.now()
        var trigger = atTime(DEFAULT_REMINDER_HOUR, 0)
        if (!trigger.isAfter(now)) {
            trigger = now.plus(MIN_FUTURE_DELAY)
        }
        return trigger
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    private companion object {
        const val DEFAULT_REMINDER_HOUR = 9
        val MIN_FUTURE_DELAY: Duration = Duration.ofMinutes(1)
    }
}
