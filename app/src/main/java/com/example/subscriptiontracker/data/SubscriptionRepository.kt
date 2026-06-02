package com.example.subscriptiontracker.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class SubscriptionRepository(context: Context) {
    private val preferences = context.getSharedPreferences("subtrack_store", Context.MODE_PRIVATE)

    fun loadSubscriptions(): List<Subscription> {
        val raw = preferences.getString(KEY_SUBSCRIPTIONS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    add(array.getJSONObject(index).toSubscription())
                }
            }.sortedBy { it.renewalDate }
        }.getOrElse { emptyList() }
    }

    fun addSubscription(subscription: Subscription): List<Subscription> {
        val existing = loadSubscriptions()
        val next = subscription.copy(
            id = (existing.maxOfOrNull { it.id } ?: 0L) + 1L,
        )
        saveSubscriptions(existing + next)
        return loadSubscriptions()
    }

    fun updateSubscription(subscription: Subscription): List<Subscription> {
        saveSubscriptions(loadSubscriptions().map { existing ->
            if (existing.id == subscription.id) subscription else existing
        })
        return loadSubscriptions()
    }

    fun deleteSubscription(id: Long): List<Subscription> {
        saveSubscriptions(loadSubscriptions().filterNot { it.id == id })
        return loadSubscriptions()
    }

    fun isOnboardingComplete(): Boolean {
        return preferences.getBoolean(KEY_ONBOARDING_COMPLETE, false)
    }

    fun setOnboardingComplete() {
        preferences.edit().putBoolean(KEY_ONBOARDING_COMPLETE, true).apply()
    }

    fun loadCurrency(): String {
        return preferences.getString(KEY_CURRENCY, "$") ?: "$"
    }

    fun saveCurrency(currency: String) {
        preferences.edit().putString(KEY_CURRENCY, currency).apply()
    }

    fun loadLanguage(): String {
        return preferences.getString(KEY_LANGUAGE, "English") ?: "English"
    }

    fun saveLanguage(language: String) {
        preferences.edit().putString(KEY_LANGUAGE, language).apply()
    }

    fun loadNotificationPreference(): String {
        return preferences.getString(KEY_NOTIFICATION_PREFERENCE, "1 day before") ?: "1 day before"
    }

    fun saveNotificationPreference(preference: String) {
        preferences.edit().putString(KEY_NOTIFICATION_PREFERENCE, preference).apply()
    }

    fun loadThemeName(): String {
        return preferences.getString(KEY_THEME_NAME, "Midnight") ?: "Midnight"
    }

    fun saveThemeName(themeName: String) {
        preferences.edit().putString(KEY_THEME_NAME, themeName).apply()
    }

    fun loadUnlockedThemes(): Set<String> {
        return preferences.getStringSet(KEY_UNLOCKED_THEMES, setOf("Midnight")) ?: setOf("Midnight")
    }

    fun unlockTheme(themeName: String): Set<String> {
        val next = loadUnlockedThemes() + themeName
        preferences.edit().putStringSet(KEY_UNLOCKED_THEMES, next).apply()
        return next
    }

    fun isPremium(): Boolean {
        return preferences.getBoolean(KEY_PREMIUM, false)
    }

    fun setPremium(isPremium: Boolean) {
        preferences.edit().putBoolean(KEY_PREMIUM, isPremium).apply()
    }

    fun isThemeRewardUnlocked(): Boolean {
        return preferences.getBoolean(KEY_THEME_REWARD_UNLOCKED, false)
    }

    fun setThemeRewardUnlocked(isUnlocked: Boolean) {
        preferences.edit().putBoolean(KEY_THEME_REWARD_UNLOCKED, isUnlocked).apply()
    }

    private fun saveSubscriptions(subscriptions: List<Subscription>) {
        val array = JSONArray()
        subscriptions.forEach { array.put(it.toJson()) }
        preferences.edit().putString(KEY_SUBSCRIPTIONS, array.toString()).apply()
    }

    private fun Subscription.toJson(): JSONObject {
        return JSONObject()
            .put("id", id)
            .put("serviceName", serviceName)
            .put("price", price)
            .put("currency", currency)
            .put("billingCycle", billingCycle.name)
            .put("renewalDate", renewalDate.toString())
            .put("category", category.name)
            .put("notes", notes)
            .put("isTrial", isTrial)
            .put("trialEndDate", trialEndDate?.toString())
            .put("colorHex", colorHex)
            .put("reminderTimings", JSONArray(reminderTimings.map { it.name }))
    }

    private fun JSONObject.toSubscription(): Subscription {
        val reminders = optJSONArray("reminderTimings")
        return Subscription(
            id = optLong("id"),
            serviceName = optString("serviceName"),
            price = optDouble("price"),
            currency = optString("currency", "$"),
            billingCycle = enumValueOrDefault(optString("billingCycle"), BillingCycle.Monthly),
            renewalDate = LocalDate.parse(optString("renewalDate")),
            category = enumValueOrDefault(optString("category"), SubscriptionCategory.Other),
            notes = optString("notes"),
            isTrial = optBoolean("isTrial"),
            trialEndDate = optString("trialEndDate").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
            colorHex = optString("colorHex", "#D0BCFF"),
            reminderTimings = if (reminders == null) {
                listOf(ReminderTiming.OneDay)
            } else {
                buildList {
                    for (index in 0 until reminders.length()) {
                        add(enumValueOrDefault(reminders.optString(index), ReminderTiming.OneDay))
                    }
                }.distinct()
            },
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T {
        return enumValues<T>().firstOrNull { it.name == name } ?: default
    }

    private companion object {
        const val KEY_SUBSCRIPTIONS = "subscriptions"
        const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        const val KEY_CURRENCY = "currency"
        const val KEY_LANGUAGE = "language"
        const val KEY_NOTIFICATION_PREFERENCE = "notification_preference"
        const val KEY_THEME_NAME = "theme_name"
        const val KEY_UNLOCKED_THEMES = "unlocked_themes"
        const val KEY_PREMIUM = "premium"
        const val KEY_THEME_REWARD_UNLOCKED = "theme_reward_unlocked"
    }
}
