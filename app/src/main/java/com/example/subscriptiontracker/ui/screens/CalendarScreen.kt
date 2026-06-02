package com.example.subscriptiontracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.subscriptiontracker.ui.components.EmptyPreviewCard
import com.example.subscriptiontracker.ui.components.GlassCard
import com.example.subscriptiontracker.ui.components.ServiceIcon
import com.example.subscriptiontracker.ui.components.StatTile
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    subscriptions: List<Subscription>,
    currency: String,
    strings: AppStrings,
    onOpenSettings: () -> Unit,
) {
    var visibleMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val selectedRenewals = subscriptions.filter { it.renewalDate == selectedDate }
    val monthRenewals = subscriptions.filter { YearMonth.from(it.renewalDate) == visibleMonth }
    val monthTotal = monthRenewals.sumOf { it.monthlyEquivalent() }

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 200.dp, end = 24.dp, bottom = 220.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                CalendarGrid(
                    visibleMonth = visibleMonth,
                    selectedDate = selectedDate,
                    renewalDates = subscriptions.map { it.renewalDate }.toSet(),
                    onDateSelected = { selectedDate = it },
                )
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Renewing ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d", java.util.Locale.ENGLISH))}",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "$currency${"%.2f".format(selectedRenewals.sumOf { it.price })} ${strings.t("Total")}",
                        color = AppPurple,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (selectedRenewals.isEmpty()) {
                item { EmptyPreviewCard(strings.t("No renewals on this date.")) }
            } else {
                items(selectedRenewals) { subscription ->
                    RenewalDetail(subscription, currency, strings)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    StatTile(Icons.Filled.EventRepeat, AppPurple, strings.t("This Month"), monthRenewals.size.toString(), Modifier.weight(1f))
                    StatTile(Icons.Filled.Paid, AppOrange, strings.t("Monthly Value"), "$currency${"%.0f".format(monthTotal)}", Modifier.weight(1f))
                }
            }
        }
        FixedCalendarHeader(
            visibleMonth = visibleMonth,
            onPreviousMonth = {
                visibleMonth = visibleMonth.minusMonths(1)
                selectedDate = visibleMonth.atDay(1)
            },
            onNextMonth = {
                visibleMonth = visibleMonth.plusMonths(1)
                selectedDate = visibleMonth.atDay(1)
            },
        )
        TopBar(title = strings.calendar, onNotificationClick = onOpenSettings)
    }
}

@Composable
private fun FixedCalendarHeader(
    visibleMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground.copy(alpha = 0.96f))
            .padding(start = 24.dp, top = 126.dp, end = 24.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            visibleMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.ENGLISH)),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundIcon(Icons.Filled.ChevronLeft, onPreviousMonth)
            RoundIcon(Icons.Filled.ChevronRight, onNextMonth)
        }
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, onClick: () -> Unit) {
    Surface(shape = CircleShape, color = Color.Transparent, onClick = onClick) {
        GlassCard(modifier = Modifier.size(40.dp), radius = 999) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun CalendarGrid(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    renewalDates: Set<LocalDate>,
    onDateSelected: (LocalDate) -> Unit,
) {
    val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
    val cells = buildCalendarCells(visibleMonth)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            if (date != null) {
                                CalendarDay(
                                    date = date,
                                    selected = date == selectedDate,
                                    hasRenewal = date in renewalDates,
                                    onClick = { onDateSelected(date) },
                                )
                            } else {
                                Box(modifier = Modifier.size(44.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(date: LocalDate, selected: Boolean, hasRenewal: Boolean, onClick: () -> Unit) {
    val isToday = date == LocalDate.now()
    Surface(
        modifier = Modifier.padding(vertical = 4.dp).size(44.dp),
        shape = CircleShape,
        color = if (selected) AppPurple else Color.Transparent,
        border = if (isToday && !selected) BorderStroke(1.5.dp, AppPurple) else null,
        onClick = onClick,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = date.dayOfMonth.toString(),
                color = if (selected) Color(0xFF3C0091) else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
            if (hasRenewal) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else AppBlue),
                )
            }
        }
    }
}

@Composable
private fun RenewalDetail(subscription: Subscription, currency: String, strings: AppStrings) {
    GlassCard {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ServiceIcon(subscription.serviceName, subscription.colorHex)
            Column(modifier = Modifier.weight(1f)) {
                Text(subscription.serviceName, fontWeight = FontWeight.Bold)
                Text(subscription.billingCycle.label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$currency${"%.2f".format(subscription.price)}", fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(999.dp), color = AppBlue.copy(alpha = 0.15f)) {
                    Text(strings.t("ACTIVE"), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = AppBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun buildCalendarCells(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val leadingBlanks = first.dayOfWeek.value - 1
    val cells = buildList {
        repeat(leadingBlanks) { add(null) }
        for (day in 1..month.lengthOfMonth()) add(month.atDay(day))
    }
    val trailingBlanks = (7 - cells.size % 7) % 7
    return cells + List(trailingBlanks) { null }
}
