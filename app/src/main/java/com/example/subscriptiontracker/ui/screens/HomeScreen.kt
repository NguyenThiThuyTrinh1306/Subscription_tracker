package com.example.subscriptiontracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.core.theme.AppPurpleStrong
import com.example.subscriptiontracker.data.Subscription
import com.example.subscriptiontracker.data.SubscriptionCategory
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t
import com.example.subscriptiontracker.ui.components.BrandGradient
import com.example.subscriptiontracker.ui.components.GlassCard
import com.example.subscriptiontracker.ui.components.GradientText
import com.example.subscriptiontracker.ui.components.MonthlySpendingCard
import com.example.subscriptiontracker.ui.components.SectionHeader
import com.example.subscriptiontracker.ui.components.SubscriptionRow
import com.example.subscriptiontracker.ui.components.TrialEndingCard
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    subscriptions: List<Subscription>,
    currency: String,
    strings: AppStrings,
    onAddClick: () -> Unit,
    onViewCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditSubscription: (Long) -> Unit,
    onDeleteSubscription: (Long) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf<SubscriptionCategory?>(null) }
    val filteredSubscriptions = selectedCategory?.let { category ->
        subscriptions.filter { it.category == category }
    } ?: subscriptions
    val upcoming = filteredSubscriptions.sortedBy { it.renewalDate }
    val trials = filteredSubscriptions.filter { it.isTrial }
    var selectedSubscription by remember { mutableStateOf<Subscription?>(null) }
    var pendingDeleteSubscription by remember { mutableStateOf<Subscription?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 126.dp, end = 24.dp, bottom = 220.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Text(
                    text = strings.reminderHeadline,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            item { MonthlySpendingCard(subscriptions, currency = currency, strings = strings) }
            item { QuickAddReminderButton(strings = strings, onClick = onAddClick) }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilterChip(strings.all, selected = selectedCategory == null) { selectedCategory = null }
                    SubscriptionCategory.entries.take(4).forEach { category ->
                        FilterChip(category.label, selected = selectedCategory == category) {
                            selectedCategory = category
                        }
                    }
                }
            }
            if (trials.isNotEmpty()) {
                item { SectionHeader(strings.freeTrials, "${trials.size} ${strings.active}") }
                items(trials) { trial -> TrialEndingCard(trial) }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.upcoming,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.viewAll,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onViewCalendar)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (upcoming.isEmpty()) {
                item {
                    EmptyHomeState(strings = strings, onAddClick = onAddClick)
                }
            } else {
                items(upcoming) { subscription ->
                    SubscriptionRow(subscription = subscription, displayCurrency = currency, onClick = { selectedSubscription = subscription })
                }
            }
        }

        TopBar(onNotificationClick = onOpenSettings)

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 178.dp),
            containerColor = Color.Transparent,
            contentColor = Color(0xFF23005C),
            shape = CircleShape,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(BrandGradient),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add reminder")
            }
        }

        selectedSubscription?.let { subscription ->
            SubscriptionDetailSheet(
                subscription = subscription,
                currency = currency,
                strings = strings,
                onDismiss = { selectedSubscription = null },
                onEdit = {
                    selectedSubscription = null
                    onEditSubscription(subscription.id)
                },
                onDelete = {
                    pendingDeleteSubscription = subscription
                    selectedSubscription = null
                },
            )
        }
        pendingDeleteSubscription?.let { subscription ->
            AlertDialog(
                onDismissRequest = { pendingDeleteSubscription = null },
                title = { Text("${strings.t("Delete")} ${subscription.serviceName}?") },
                text = { Text(strings.t("This removes the subscription from your tracker and calendar.")) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteSubscription(subscription.id)
                            pendingDeleteSubscription = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text(strings.t("Delete"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteSubscription = null }) {
                        Text(strings.t("Cancel"))
                    }
                },
                containerColor = AppBackground,
            )
        }
    }
}

@Composable
private fun QuickAddReminderButton(strings: AppStrings, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(BrandGradient)
                .padding(horizontal = 18.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color(0xFF23005C))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.addReminder,
                        color = Color(0xFF23005C),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.createRenewalAlert,
                        color = Color(0xFF23005C).copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Text(
                text = strings.newLabel,
                color = Color(0xFF23005C),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun TopBar(
    showBack: Boolean = false,
    title: String = "SubTrack",
    action: @Composable (() -> Unit)? = null,
    onNotificationClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (showBack) {
                    action?.invoke()
                } else {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        color = AppPurpleStrong,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("A", color = Color(0xFF340080), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                GradientText(title)
            }
            if (!showBack) {
                IconButton(onClick = onNotificationClick) {
                    Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = AppPurple)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionDetailSheet(
    subscription: Subscription,
    currency: String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text(subscription.serviceName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(subscription.category.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("$currency${"%.2f".format(subscription.price)}", fontWeight = FontWeight.Bold)
            }
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailLine(strings.t("Billing cycle"), subscription.billingCycle.label)
                    DetailLine(strings.t("Renewal date"), subscription.renewalDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.ENGLISH)))
                    DetailLine(strings.t("Reminder"), subscription.reminderTimings.joinToString { it.label })
                    DetailLine(strings.t("Trial"), if (subscription.isTrial) strings.t("Yes") else strings.t("No"))
                }
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Text(strings.t("Edit"), modifier = Modifier.padding(start = 8.dp))
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Text(strings.t("Delete"), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean = false, onClick: () -> Unit) {
    if (selected) {
        Surface(shape = RoundedCornerShape(999.dp), color = AppPurple, onClick = onClick) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                color = Color(0xFF3C0091),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    } else {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.Transparent,
            onClick = onClick,
        ) {
            GlassCard(radius = 999) {
                Text(
                    text = text,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun EmptyHomeState(strings: AppStrings, onAddClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.04f),
        onClick = onAddClick,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = strings.t("No subscriptions yet"),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = strings.t("Tap here or use the add button to create your first real subscription."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
