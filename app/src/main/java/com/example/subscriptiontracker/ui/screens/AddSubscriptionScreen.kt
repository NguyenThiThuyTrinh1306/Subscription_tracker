package com.example.subscriptiontracker.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.core.theme.AppSurface
import com.example.subscriptiontracker.core.theme.AppSurfaceHighest
import com.example.subscriptiontracker.data.BillingCycle
import com.example.subscriptiontracker.data.ReminderTiming
import com.example.subscriptiontracker.data.Subscription
import com.example.subscriptiontracker.data.SubscriptionCategory
import com.example.subscriptiontracker.ui.components.BrandGradient
import com.example.subscriptiontracker.ui.components.GlassCard
import com.example.subscriptiontracker.ui.components.LabelText
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun AddSubscriptionScreen(
    onBack: () -> Unit,
    currency: String,
    strings: AppStrings,
    existingSubscription: Subscription? = null,
    isPremium: Boolean,
    onPremiumRequired: () -> Unit,
    onSave: (Subscription) -> Unit,
) {
    var serviceName by remember { mutableStateOf(existingSubscription?.serviceName.orEmpty()) }
    var price by remember { mutableStateOf(existingSubscription?.price?.let { "%.2f".format(it) }.orEmpty()) }
    var cycle by remember { mutableStateOf(existingSubscription?.billingCycle ?: BillingCycle.Monthly) }
    var category by remember { mutableStateOf(existingSubscription?.category ?: SubscriptionCategory.Entertainment) }
    var selectedDate by remember { mutableStateOf(existingSubscription?.renewalDate ?: LocalDate.now().plusMonths(1)) }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }
    var selectedReminders by remember { mutableStateOf(existingSubscription?.reminderTimings?.toSet() ?: setOf(ReminderTiming.SameDay)) }
    var isTrial by remember { mutableStateOf(existingSubscription?.isTrial ?: false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showValidationErrors by remember { mutableStateOf(false) }
    var calendarExpanded by remember { mutableStateOf(false) }
    val parsedPrice = price.toDoubleOrNull()
    val serviceNameHasError = showValidationErrors && serviceName.isBlank()
    val priceHasError = showValidationErrors && (parsedPrice == null || parsedPrice <= 0.0)

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 122.dp, end = 24.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                GlassCard {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (existingSubscription == null) strings.t("New Subscription") else strings.t("Edit Subscription"),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                if (existingSubscription == null) strings.t("Track your recurring expenses with precision.") else strings.t("Update renewal, price, and reminders."),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(AppSurface)
                                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(26.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Category, contentDescription = null, tint = AppPurple, modifier = Modifier.size(38.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(AppPurple),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = Color(0xFF3C0091), modifier = Modifier.size(14.dp))
                            }
                        }
                        LabeledField(strings.t("Service Name")) {
                            DarkTextField(
                                value = serviceName,
                                onValueChange = {
                                    serviceName = it
                                    if (errorMessage != null) errorMessage = null
                                },
                                placeholder = "e.g. Netflix, Spotify, Notion",
                                isError = serviceNameHasError,
                                supportingText = if (serviceNameHasError) strings.t("Service name is required.") else null,
                            )
                        }
                        LabeledField(strings.t("Amount")) {
                            DarkTextField(
                                value = price,
                                onValueChange = {
                                    price = it
                                    if (errorMessage != null) errorMessage = null
                                },
                                placeholder = "0.00",
                                prefix = currency,
                                keyboardType = KeyboardType.Decimal,
                                isError = priceHasError,
                                supportingText = if (priceHasError) strings.t("Enter a valid amount.") else null,
                            )
                        }
                        LabeledField(strings.t("Cycle")) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                BillingCycle.entries.filterNot { it == BillingCycle.Custom }.forEach { item ->
                                    SelectChip(item.label, selected = cycle == item) { cycle = item }
                                }
                            }
                        }
                        LabeledField(strings.t("Category")) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SubscriptionCategory.entries.forEach { item ->
                                    SelectChip(item.label, selected = category == item) { category = item }
                                }
                            }
                        }
                        LabeledField(strings.t("Renewal Date")) {
                            RenewalDatePicker(
                                visibleMonth = visibleMonth,
                                selectedDate = selectedDate,
                                expanded = calendarExpanded,
                                onToggleExpanded = { calendarExpanded = !calendarExpanded },
                                onPreviousMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                                onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
                                onDateSelected = {
                                    selectedDate = it
                                    calendarExpanded = false
                                },
                            )
                        }
                        LabeledField(strings.t("Trial")) {
                            SelectChip(strings.t("Free trial countdown"), selected = isTrial) { isTrial = !isTrial }
                        }
                        LabeledField(strings.t("Reminders")) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ReminderTiming.entries.forEach { item ->
                                    val locked = !isPremium && item.isPremiumReminder()
                                    ReminderRow(
                                        text = item.label,
                                        checked = item in selectedReminders,
                                        locked = locked,
                                        onLockedClick = onPremiumRequired,
                                        onCheckedChange = { checked ->
                                            selectedReminders = when {
                                                checked && isPremium -> selectedReminders + item
                                                checked -> setOf(item)
                                                else -> selectedReminders - item
                                            }
                                        },
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                showValidationErrors = true
                                when {
                                    serviceName.isBlank() -> errorMessage = strings.t("Service name is required.")
                                    parsedPrice == null || parsedPrice <= 0.0 -> errorMessage = strings.t("Enter a valid amount.")
                                    selectedReminders.isEmpty() -> errorMessage = strings.t("Choose at least one reminder.")
                                    !isPremium && selectedReminders.any { it.isPremiumReminder() } -> onPremiumRequired()
                                    !isPremium && selectedReminders.size > 1 -> onPremiumRequired()
                                    else -> {
                                        errorMessage = null
                                        showValidationErrors = false
                                        onSave(
                                            Subscription(
                                                id = existingSubscription?.id ?: 0,
                                                serviceName = serviceName.trim(),
                                                price = parsedPrice,
                                                currency = currency,
                                                billingCycle = cycle,
                                                renewalDate = selectedDate,
                                                category = category,
                                                isTrial = isTrial,
                                                trialEndDate = if (isTrial) selectedDate else null,
                                                colorHex = category.defaultColorHex(),
                                                reminderTimings = selectedReminders.sortedBy { it.daysBefore },
                                            ),
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().background(BrandGradient, RoundedCornerShape(28.dp)),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (existingSubscription == null) strings.t("Save Subscription") else strings.t("Update Subscription"),
                                    color = Color(0xFF23005C),
                                    fontWeight = FontWeight.Bold,
                                )
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF23005C), modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                        errorMessage?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppBackground)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppPurple)
            }
            Text("SubTrack", color = AppPurple, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LabeledField(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabelText(label)
        content()
    }
}

@Composable
private fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    prefix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(placeholder) },
        prefix = prefix?.let { { Text(it) } },
        isError = isError,
        supportingText = supportingText?.let {
            {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AppSurface,
            unfocusedContainerColor = AppSurface,
            focusedBorderColor = AppPurple,
            unfocusedBorderColor = Color.White.copy(alpha = 0.06f),
            errorContainerColor = AppSurface,
            errorBorderColor = MaterialTheme.colorScheme.error,
            errorLabelColor = MaterialTheme.colorScheme.error,
            errorCursorColor = MaterialTheme.colorScheme.error,
        ),
    )
}

@Composable
private fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) AppPurple else AppSurfaceHighest,
        onClick = onClick,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            color = if (selected) Color(0xFF340080) else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun RenewalDatePicker(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    GlassCard(radius = 24) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AppSurface,
                onClick = onToggleExpanded,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            selectedDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.ENGLISH)),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text("Tap to choose another renewal date", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!expanded) return@GlassCard
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    visibleMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.ENGLISH)),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Row {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onNextMonth) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Next month", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            val days = buildCalendarCells(visibleMonth)
            FlowRow(maxItemsInEachRow = 7, horizontalArrangement = Arrangement.SpaceEvenly, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Text(day, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                days.forEach { date ->
                    if (date == null) {
                        Box(modifier = Modifier.size(36.dp))
                    } else {
                        val selected = date == selectedDate
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = if (selected) AppPurple.copy(alpha = 0.20f) else Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(
                                if (selected) 1.dp else 0.dp,
                                if (selected) AppPurple.copy(alpha = 0.55f) else Color.Transparent,
                            ),
                            onClick = { onDateSelected(date) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    date.dayOfMonth.toString(),
                                    color = if (selected) AppPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildCalendarCells(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val leadingBlanks = first.dayOfWeek.value - 1
    return buildList {
        repeat(leadingBlanks) { add(null) }
        for (day in 1..month.lengthOfMonth()) add(month.atDay(day))
    }
}

private fun SubscriptionCategory.defaultColorHex(): String {
    return when (this) {
        SubscriptionCategory.Entertainment -> "#D0BCFF"
        SubscriptionCategory.Productivity -> "#ADC6FF"
        SubscriptionCategory.CloudStorage -> "#0566D9"
        SubscriptionCategory.Shopping -> "#FFB869"
        SubscriptionCategory.Other -> "#A078FF"
    }
}

@Composable
private fun ReminderRow(
    text: String,
    checked: Boolean,
    locked: Boolean,
    onLockedClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
        onClick = { if (locked) onLockedClick() else onCheckedChange(!checked) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = if (checked) AppPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text)
            }
            Checkbox(
                checked = checked,
                onCheckedChange = { if (locked) onLockedClick() else onCheckedChange(it) },
                enabled = !locked,
            )
        }
    }
}

private fun ReminderTiming.isPremiumReminder(): Boolean {
    return this == ReminderTiming.ThreeDays || this == ReminderTiming.SevenDays
}
