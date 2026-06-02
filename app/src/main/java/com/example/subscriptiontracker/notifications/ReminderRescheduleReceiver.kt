package com.example.subscriptiontracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.subscriptiontracker.data.SubscriptionRepository

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val appContext = context.applicationContext
        val repository = SubscriptionRepository(appContext)
        ReminderScheduler(appContext).scheduleAll(repository.loadSubscriptions())
    }

    private companion object {
        val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
    }
}
