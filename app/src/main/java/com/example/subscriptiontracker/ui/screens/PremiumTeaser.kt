package com.example.subscriptiontracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppBlue
import com.example.subscriptiontracker.core.theme.AppOrange
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.core.theme.AppSurfaceHigh
import com.example.subscriptiontracker.core.theme.AppSurfaceLow
import com.example.subscriptiontracker.ui.components.BrandGradient
import com.example.subscriptiontracker.ui.components.GlassCard
import com.example.subscriptiontracker.ui.components.PremiumFeature
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t

@Composable
fun PremiumTeaser(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = AppPurple.copy(alpha = 0.16f),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "SubTrack Premium",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = {}, modifier = Modifier.padding(top = 12.dp)) {
                Text("View plans")
            }
        }
    }
}

@Composable
fun PremiumUpgradeScreen(
    strings: AppStrings,
    isPremium: Boolean,
    onClose: () -> Unit,
    onPurchaseComplete: () -> Unit,
) {
    var selectedPlan by remember { mutableStateOf("yearly") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground).statusBarsPadding(),
        contentPadding = PaddingValues(start = 24.dp, top = 18.dp, end = 24.dp, bottom = 34.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.background(AppSurfaceHigh, CircleShape),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (isPremium) strings.t("Premium is active") else strings.t("Save more with Premium"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    if (isPremium) strings.t("All premium features are unlocked on this device.") else strings.t("Unlimited tracking, advanced reminders, widgets, and analytics."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
        item {
            PlanCard(
                "Yearly Plan",
                "$39.99 / year",
                "Save 40%",
                selected = selectedPlan == "yearly",
                onClick = { selectedPlan = "yearly" },
                compact = true,
            )
        }
        item {
            PlanCard(
                "Monthly Plan",
                "$4.99 / month",
                null,
                selected = selectedPlan == "monthly",
                onClick = { selectedPlan = "monthly" },
                compact = true,
            )
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), radius = 24) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PremiumFeature(Icons.Filled.AllInclusive, AppPurple, "Unlimited subscriptions", "Track every recurring cost.")
                    PremiumFeature(Icons.Filled.NotificationsActive, AppOrange, "Advanced reminders", "Smart alerts before charges.")
                    PremiumFeature(Icons.Filled.Widgets, AppBlue, "Home screen widgets", "See upcoming payments quickly.")
                }
            }
        }
        item {
            Text(
                text = strings.t("Cancel anytime"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        item {
            Button(
                onClick = {
                    if (!isPremium) onPurchaseComplete()
                },
                enabled = !isPremium,
                modifier = Modifier
                .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(BrandGradient, RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isPremium) strings.t("Premium Active") else "${strings.t("Continue with")} ${if (selectedPlan == "yearly") strings.t("Yearly") else strings.t("Monthly")}",
                        color = Color(0xFF23005C),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.t("Terms"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                Box(modifier = Modifier.size(4.dp).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), CircleShape))
                Text(strings.t("Privacy"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            }
        }
        item {
            Text(
                text = strings.t("Subscription renews automatically unless canceled at least 24 hours before the end of the current period. Manage or cancel anytime in Google Play."),
                modifier = Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.74f),
                style = MaterialTheme.typography.labelSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    compact: Boolean = false,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) AppPurple else Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(28.dp),
            ),
        shape = RoundedCornerShape(28.dp),
        color = if (selected) AppPurple.copy(alpha = 0.06f) else AppSurfaceLow,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(if (compact) 16.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .border(2.dp, if (selected) AppPurple else MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) Box(modifier = Modifier.size(12.dp).background(AppPurple, CircleShape))
                }
                Column {
                    Text(title, fontWeight = FontWeight.Bold)
                    Text(price, color = if (selected) AppPurple else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (badge != null) {
                Surface(shape = RoundedCornerShape(999.dp), color = AppPurple) {
                    Text(badge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color(0xFF3C0091), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
