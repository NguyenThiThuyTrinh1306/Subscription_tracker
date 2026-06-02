package com.example.subscriptiontracker.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class BillingCycle(val label: String) {
    Weekly("Weekly"),
    Monthly("Monthly"),
    Quarterly("Quarterly"),
    Yearly("Yearly"),
    Custom("Custom"),
}

enum class SubscriptionCategory(val label: String) {
    Entertainment("Entertainment"),
    Productivity("Productivity"),
    CloudStorage("Cloud Storage"),
    Shopping("Shopping"),
    Other("Other"),
}

enum class ReminderTiming(val label: String, val daysBefore: Long) {
    SameDay("Same day", 0),
    OneDay("1 day before", 1),
    ThreeDays("3 days before", 3),
    SevenDays("7 days before", 7),
}

data class Subscription(
    val id: Long,
    val serviceName: String,
    val price: Double,
    val currency: String = "$",
    val billingCycle: BillingCycle,
    val renewalDate: LocalDate,
    val category: SubscriptionCategory,
    val notes: String = "",
    val isTrial: Boolean = false,
    val trialEndDate: LocalDate? = null,
    val colorHex: String = "#8B5CF6",
    val reminderTimings: List<ReminderTiming> = listOf(ReminderTiming.OneDay),
) {
    val daysUntilRenewal: Long
        get() = ChronoUnit.DAYS.between(LocalDate.now(), renewalDate)

    val daysUntilTrialEnds: Long?
        get() = trialEndDate?.let { ChronoUnit.DAYS.between(LocalDate.now(), it) }
}

fun Subscription.monthlyEquivalent(): Double {
    return when (billingCycle) {
        BillingCycle.Weekly -> price * 52 / 12
        BillingCycle.Monthly -> price
        BillingCycle.Quarterly -> price / 3
        BillingCycle.Yearly -> price / 12
        BillingCycle.Custom -> price
    }
}
