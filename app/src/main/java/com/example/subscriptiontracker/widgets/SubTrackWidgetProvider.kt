package com.example.subscriptiontracker.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import com.example.subscriptiontracker.MainActivity
import com.example.subscriptiontracker.R
import com.example.subscriptiontracker.data.SubscriptionRepository
import com.example.subscriptiontracker.data.monthlyEquivalent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

class SubTrackWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, appWidgetId))
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, appWidgetId))
    }

    companion object {
        fun updateAll(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, SubTrackWidgetProvider::class.java))
            if (ids.isEmpty()) return
            ids.forEach { id ->
                appWidgetManager.updateAppWidget(id, buildRemoteViews(context, id))
            }
        }

        fun requestPin(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val appWidgetManager = AppWidgetManager.getInstance(context)
            if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, SubTrackWidgetProvider::class.java)
            return appWidgetManager.requestPinAppWidget(provider, null, null)
        }

        private fun buildRemoteViews(context: Context, appWidgetId: Int): RemoteViews {
            val repository = SubscriptionRepository(context.applicationContext)
            val subscriptions = repository.loadSubscriptions()
            val currency = repository.loadCurrency()
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val minHeight = appWidgetManager
                .getAppWidgetOptions(appWidgetId)
                .getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 150)
            val layout = if (minHeight < 145) R.layout.widget_subtrack_compact else R.layout.widget_subtrack
            val next = subscriptions
                .filter { !it.renewalDate.isBefore(LocalDate.now()) }
                .minByOrNull { it.renewalDate }
            val monthlyTotal = subscriptions.sumOf { it.monthlyEquivalent() }

            return RemoteViews(context.packageName, layout).apply {
                setTextViewText(R.id.widget_monthly_total, "$currency${"%.0f".format(monthlyTotal)}/mo")
                setTextViewText(R.id.widget_active_count, "${subscriptions.size} Subs")
                if (next == null) {
                    setTextViewText(R.id.widget_next_name, "No renewals")
                    setTextViewText(R.id.widget_next_detail, "Add a reminder")
                    setTextViewText(R.id.widget_days_left, "--")
                    setProgressBar(R.id.widget_progress, 100, 0, false)
                } else {
                    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), next.renewalDate).coerceAtLeast(0)
                    val progress = (100 - (daysLeft.coerceAtMost(30) / 30f * 100)).roundToInt().coerceIn(8, 100)
                    setTextViewText(R.id.widget_next_name, next.serviceName)
                    setTextViewText(R.id.widget_days_left, daysLeft.toString().padStart(2, '0'))
                    setTextViewText(
                        R.id.widget_next_detail,
                        "${next.renewalDate.format(DateTimeFormatter.ofPattern("MMM d"))} · $currency${"%.2f".format(next.price)}",
                    )
                    setProgressBar(R.id.widget_progress, 100, progress, false)
                }

                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(MainActivity.EXTRA_OPEN_HOME_FROM_WIDGET, true)
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    42,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
        }
    }
}
