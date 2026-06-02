package com.example.subscriptiontracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppBlue
import com.example.subscriptiontracker.core.theme.AppOrange
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.data.Subscription
import com.example.subscriptiontracker.data.monthlyEquivalent
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t
import com.example.subscriptiontracker.ui.components.BrandGradient
import com.example.subscriptiontracker.ui.components.CategoryDonut
import com.example.subscriptiontracker.ui.components.GlassCard
import com.example.subscriptiontracker.ui.components.LabelText
import com.example.subscriptiontracker.ui.components.ServiceIcon
import com.example.subscriptiontracker.ui.components.StatTile
import java.time.format.DateTimeFormatter

@Composable
fun StatisticsScreen(
    subscriptions: List<Subscription>,
    currency: String,
    strings: AppStrings,
    isPremium: Boolean,
    onUpgradeClick: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val monthlyTotal = subscriptions.sumOf { it.monthlyEquivalent() }
    val mostExpensive = subscriptions.maxByOrNull { it.monthlyEquivalent() }
    val categoryTotals = subscriptions
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.monthlyEquivalent() } }
        .toList()
        .sortedByDescending { it.second }
    val colors = listOf(AppPurple, AppBlue, AppOrange)

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isPremium) Modifier else Modifier.blur(8.dp)),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, top = 218.dp, end = 24.dp, bottom = 220.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        StatTile(
                            icon = Icons.Filled.CalendarMonth,
                            iconTint = AppBlue,
                            label = strings.t("Yearly Total"),
                            value = "$currency${"%,.0f".format(monthlyTotal * 12)}",
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            icon = Icons.Filled.Stars,
                            iconTint = AppOrange,
                            label = strings.t("Top Expense"),
                            value = mostExpensive?.serviceName ?: "None",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                item {
                    GlassCard {
                        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(strings.t("Spending by Category"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Icon(Icons.Filled.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
                                CategoryDonut(activeCount = subscriptions.size)
                                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (categoryTotals.isEmpty()) {
                                        Text(
                                            strings.t("No spending data yet."),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    } else {
                                        categoryTotals.take(3).forEachIndexed { index, item ->
                                            LegendRow(colors[index % colors.size], item.first.label, "$currency${"%.2f".format(item.second)}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Text(strings.t("Recent Activity"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                if (subscriptions.isEmpty()) {
                    item {
                        Text(strings.t("Add subscriptions to generate insights."), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(subscriptions.sortedByDescending { it.renewalDate }.take(5)) { subscription ->
                        ActivityRow(subscription, currency, strings)
                    }
                }
            }
            FixedStatsHeader(monthlyTotal = monthlyTotal, activeCount = subscriptions.size, currency = currency, strings = strings)
            TopBar(title = strings.stats, onNotificationClick = onOpenSettings)
        }

        if (!isPremium) {
            LockedStatsOverlay(strings = strings, onUpgradeClick = onUpgradeClick)
        }
    }
}

@Composable
private fun LockedStatsOverlay(strings: AppStrings, onUpgradeClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground.copy(alpha = 0.70f))
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(modifier = Modifier.widthIn(max = 360.dp), radius = 28) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    strings.t("Unlock spending insights"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    strings.t("See category breakdowns, yearly projections, and your most expensive subscriptions."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onUpgradeClick,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(BrandGradient, androidx.compose.foundation.shape.RoundedCornerShape(27.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(strings.t("Upgrade"), color = Color(0xFF23005C), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FixedStatsHeader(monthlyTotal: Double, activeCount: Int, currency: String, strings: AppStrings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground.copy(alpha = 0.96f))
            .padding(start = 24.dp, top = 126.dp, end = 24.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LabelText(strings.t("Monthly Spending"))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "$currency${"%.2f".format(monthlyTotal)}",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Text("$activeCount ${strings.t("active")}", color = AppPurple, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.background(color, androidx.compose.foundation.shape.CircleShape).padding(5.dp))
            Text(label)
        }
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ActivityRow(subscription: Subscription, currency: String, strings: AppStrings) {
    GlassCard {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ServiceIcon(subscription.serviceName, subscription.colorHex)
            Column(modifier = Modifier.weight(1f)) {
                Text(subscription.serviceName, fontWeight = FontWeight.Bold)
                Text(
                    "${subscription.category.label} • ${subscription.renewalDate.format(DateTimeFormatter.ofPattern("MMM d", java.util.Locale.ENGLISH))}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("-$currency${"%.2f".format(subscription.price)}", fontWeight = FontWeight.Bold)
                Text(strings.t("ACTIVE"), color = AppBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}
