package com.example.subscriptiontracker.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppBlue
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.core.theme.AppSurface
import com.example.subscriptiontracker.core.theme.AppSurfaceLow
import com.example.subscriptiontracker.data.Subscription
import com.example.subscriptiontracker.data.monthlyEquivalent
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t
import com.example.subscriptiontracker.ui.components.BrandGradient
import com.example.subscriptiontracker.ui.components.GlassCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SettingsScreen(
    currency: String,
    isPremium: Boolean,
    notificationStatus: String,
    notificationPreference: String,
    language: String,
    strings: AppStrings,
    themeName: String,
    onCurrencyChange: (String) -> Unit,
    onNotificationPreferenceChange: (String) -> Unit,
    onPremiumClick: () -> Unit,
    onThemeClick: () -> Unit,
    onWidgetClick: () -> Unit,
    onLanguageClick: () -> Unit,
) {
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 126.dp, end = 24.dp, bottom = 220.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SubscriptionBanner(
                    isPremium = isPremium,
                    onClick = onPremiumClick,
                )
            }
            item {
                CurrencyRow(title = strings.currency, currency = currency, onCurrencyChange = onCurrencyChange)
            }
            item {
                SettingsRow(
                    Icons.Filled.Notifications,
                    strings.notificationReminders,
                    "$notificationPreference · $notificationStatus",
                    onClick = { showNotificationDialog = true },
                )
            }
            item {
                SettingsRow(
                    Icons.Filled.Backup,
                    strings.backupExport,
                    if (isPremium) "Export and import data" else "Tap to upgrade",
                    onClick = if (isPremium) ({ showBackupDialog = true }) else onPremiumClick,
                )
            }
            item {
                SettingsRow(
                    Icons.Filled.Widgets,
                    strings.homeWidgets,
                    "Add to home screen",
                    onClick = onWidgetClick,
                )
            }
            item {
                SettingsRow(
                    Icons.Filled.Palette,
                    strings.themes,
                    themeName,
                    onClick = onThemeClick,
                )
            }
            item { SettingsRow(Icons.Filled.Language, strings.language, language, onClick = onLanguageClick) }
        }
        TopBar(title = strings.settings)

        if (showNotificationDialog) {
            ChoiceDialog(
                title = strings.notificationReminders,
                body = "Choose the default reminder timing for new subscriptions.",
                options = listOf("Same day", "1 day before", "3 days before", "7 days before"),
                selectedOption = notificationPreference,
                onSelect = {
                    onNotificationPreferenceChange(it)
                    showNotificationDialog = false
                },
                onDismiss = { showNotificationDialog = false },
            )
        }

        if (showBackupDialog) {
            InfoDialog(
                title = strings.backupExport,
                body = "Your subscriptions are stored locally. Export creates a JSON backup for restoring later; import will replace local data after confirmation.",
                primary = "Export JSON",
                secondary = "Import JSON",
                onDismiss = { showBackupDialog = false },
            )
        }

    }
}

@Composable
fun WidgetPreviewScreen(
    subscriptions: List<Subscription>,
    currency: String,
    strings: AppStrings,
    onAddWidget: () -> Unit,
    onBack: () -> Unit,
) {
    val next = subscriptions
        .filter { !it.renewalDate.isBefore(LocalDate.now()) }
        .minByOrNull { it.renewalDate }
    val monthlyTotal = subscriptions.sumOf { it.monthlyEquivalent() }
    val upcoming = subscriptions
        .filter { !it.renewalDate.isBefore(LocalDate.now()) }
        .sortedBy { it.renewalDate }
        .take(3)
    var transparency by remember { mutableStateOf(0.72f) }
    var liveActivities by remember { mutableStateOf(true) }
    val animatedTransparency by animateFloatAsState(
        targetValue = transparency,
        animationSpec = tween(durationMillis = 180),
        label = "widgetTransparency",
    )

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 96.dp, end = 24.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        strings.t("Widget Preview"),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        strings.t("Bring SubTrack to your Home Screen."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            item {
                PhoneWidgetMockup(
                    next = next,
                    currency = currency,
                    monthlyTotal = monthlyTotal,
                    activeCount = subscriptions.size,
                    transparency = animatedTransparency,
                    liveActivities = liveActivities,
                )
            }
            item {
                Text(strings.t("Widget Settings"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            item {
                GlassCard(radius = 28) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.t("Transparency"), fontWeight = FontWeight.Bold)
                            Text(strings.t("Glassmorphic intensity"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Slider(
                            value = transparency,
                            onValueChange = { transparency = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            item {
                GlassCard(radius = 28) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.t("Live Activities"), fontWeight = FontWeight.Bold)
                            Text(strings.t("Update countdown in real-time"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = liveActivities, onCheckedChange = { liveActivities = it })
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(AppBackground)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(34.dp), shape = CircleShape, color = AppPurple) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("A", color = Color(0xFF340080), fontWeight = FontWeight.Bold)
                    }
                }
                Text("SubTrack", color = AppPurple, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onBack) {
                Text(strings.t("Back"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(AppBackground)
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                onClick = onAddWidget,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().background(BrandGradient, RoundedCornerShape(28.dp)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Widgets, contentDescription = null, tint = Color(0xFF23005C))
                    Text(strings.t("Apply Widgets"), modifier = Modifier.padding(start = 8.dp), color = Color(0xFF23005C), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PhoneWidgetMockup(
    next: Subscription?,
    currency: String,
    monthlyTotal: Double,
    activeCount: Int,
    transparency: Float,
    liveActivities: Boolean,
) {
    val daysLeft = next?.daysUntilRenewal?.coerceAtLeast(0) ?: 0
    val infiniteTransition = rememberInfiniteTransition(label = "widgetLivePreview")
    val liveProgress by infiniteTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "widgetProgress",
    )
    val baseProgress = if (next == null) 0f else 0.72f
    val progress = if (liveActivities) liveProgress else baseProgress
    val shellColor = lerp(Color(0xFF17121F), Color(0xFF3B255F), transparency)
    val glassColor = Color.White.copy(alpha = 0.10f + transparency * 0.20f)
    val metricColor = Color.White.copy(alpha = 0.08f + transparency * 0.16f)
    val strokeColor = Color.White.copy(alpha = 0.08f + transparency * 0.14f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(610.dp)
            .clip(RoundedCornerShape(56.dp))
            .background(shellColor)
            .border(7.dp, strokeColor, RoundedCornerShape(56.dp))
            .padding(28.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("9:41", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("⌁  ▴  ▪", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(modifier = Modifier.height(64.dp))
            Text("Tuesday", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Text("October 14", color = AppPurple, style = MaterialTheme.typography.headlineSmall)
            Box(modifier = Modifier.height(70.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = glassColor,
                tonalElevation = 0.dp,
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("NEXT RENEWAL", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(999.dp), color = AppPurple.copy(alpha = 0.16f + transparency * 0.20f)) {
                            Text(
                                if (liveActivities) next?.serviceName ?: "None" else "Static",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                color = AppPurple,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(daysLeft.toString().padStart(2, '0'), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                        Text(" Days Left", modifier = Modifier.padding(bottom = 7.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.10f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(8.dp)
                                .background(BrandGradient),
                        )
                    }
                }
            }
            Box(modifier = Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                WidgetMetricTile("Monthly", "$currency${"%.2f".format(monthlyTotal)}", metricColor, Modifier.weight(1f))
                WidgetMetricTile("Active", "$activeCount Subs", metricColor, Modifier.weight(1f))
            }
            Box(modifier = Modifier.height(48.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("✉", "▣", "◉", "▱").forEachIndexed { index, label ->
                    Surface(shape = RoundedCornerShape(18.dp), color = if (index == 1) AppPurple else Color.White.copy(alpha = 0.13f)) {
                        Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                            Text(label, color = if (index == 1) Color(0xFF340080) else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetMetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = color) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WidgetSmallPreview(next: Subscription?, currency: String, monthlyTotal: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Brush.linearGradient(listOf(AppSurfaceLow, AppSurface)))
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("SubTrack", fontWeight = FontWeight.Bold)
            Text("$currency${"%.0f".format(monthlyTotal)}/mo", color = AppPurple, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(next?.serviceName ?: "No renewals", fontWeight = FontWeight.Bold)
            Text(
                next?.let { "${it.renewalDate.format(DateTimeFormatter.ofPattern("MMM d"))} · $currency${"%.2f".format(it.price)}" } ?: "Add a reminder",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun WidgetMediumPreview(upcoming: List<Subscription>, currency: String, monthlyTotal: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Brush.linearGradient(listOf(AppSurfaceLow, AppSurface)))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("SubTrack", fontWeight = FontWeight.Bold)
            Text("$currency${"%.0f".format(monthlyTotal)}/mo", color = AppPurple, fontWeight = FontWeight.Bold)
        }
        if (upcoming.isEmpty()) {
            Text("No upcoming renewals", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            upcoming.forEach { subscription ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(subscription.serviceName, fontWeight = FontWeight.SemiBold)
                        Text(subscription.renewalDate.format(DateTimeFormatter.ofPattern("MMM d")), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("$currency${"%.2f".format(subscription.price)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    body: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                options.forEach { option ->
                    SettingsRow(
                        icon = Icons.Filled.Check,
                        title = option,
                        value = if (option == selectedOption) "Selected" else "Tap to select",
                        trailingIcon = if (option == selectedOption) Icons.Filled.Check else null,
                        onClick = { onSelect(option) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        containerColor = AppSurfaceLow,
    )
}

@Composable
private fun ThemeChoiceDialog(
    title: String,
    body: String,
    options: List<String>,
    selectedOption: String,
    isUnlocked: (String) -> Boolean,
    onSelectUnlocked: (String) -> Unit,
    onSelectLocked: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                options.forEach { option ->
                    val unlocked = isUnlocked(option)
                    SettingsRow(
                        icon = Icons.Filled.Palette,
                        title = option,
                        value = when {
                            option == selectedOption -> "Using now"
                            unlocked -> "Unlocked"
                            else -> "Watch reward to use"
                        },
                        trailingIcon = if (option == selectedOption) Icons.Filled.Check else null,
                        onClick = {
                            if (unlocked) onSelectUnlocked(option) else onSelectLocked(option)
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        containerColor = AppSurfaceLow,
    )
}

@Composable
private fun InfoDialog(
    title: String,
    body: String,
    primary: String,
    secondary: String,
    onPrimaryClick: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(shape = RoundedCornerShape(18.dp), color = AppSurface, onClick = onPrimaryClick ?: onDismiss) {
                    Text(primary, modifier = Modifier.fillMaxWidth().padding(16.dp), fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(18.dp), color = AppSurface, onClick = onDismiss) {
                    Text(secondary, modifier = Modifier.fillMaxWidth().padding(16.dp), fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        containerColor = AppSurfaceLow,
    )
}

@Composable
fun LanguageScreen(
    selectedLanguage: String,
    strings: AppStrings,
    onLanguageConfirm: (String) -> Unit,
    onBack: () -> Unit,
    onConfirmComplete: (() -> Unit)? = null,
) {
    val languages = listOf(
        Triple("English", "English", "EN"),
        Triple("Tiếng Việt", "Vietnamese", "VI"),
        Triple("Deutsch", "German", "DE"),
        Triple("Français", "French", "FR"),
        Triple("Español", "Spanish", "ES"),
        Triple("日本語", "Japanese", "JA"),
        Triple("한국어", "Korean", "KO"),
    )
    var pendingLanguage by remember(selectedLanguage) { mutableStateOf(selectedLanguage) }
    val pendingStrings = stringsForPendingLanguage(pendingLanguage)

    fun confirmLanguage() {
        onLanguageConfirm(pendingLanguage)
        onConfirmComplete?.invoke()
    }

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 126.dp, end = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            languages.forEach { (name, subtitle, code) ->
                item {
                    LanguageOptionRow(
                        name = name,
                        subtitle = subtitle,
                        code = code,
                        selected = pendingLanguage == name,
                        onClick = { pendingLanguage = name },
                    )
                }
            }
        }

        LanguageTopBar(
            title = pendingStrings.language,
            backText = pendingStrings.back,
            onBack = onBack,
            onConfirm = {
                confirmLanguage()
                if (onConfirmComplete == null) {
                    onBack()
                }
            },
            canConfirm = pendingLanguage.isNotBlank(),
            showBackText = onConfirmComplete == null,
        )
    }
}

@Composable
private fun LanguageTopBar(
    title: String,
    backText: String,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    canConfirm: Boolean,
    showBackText: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground)
            .padding(start = 20.dp, top = 52.dp, end = 16.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBackText) {
            TextButton(onClick = onBack) {
                Text(backText)
            }
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall,
        )
        IconButton(onClick = onConfirm, enabled = canConfirm) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = if (canConfirm) AppPurple else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            )
        }
    }
}

private fun stringsForPendingLanguage(language: String): AppStrings {
    return com.example.subscriptiontracker.ui.stringsFor(language)
}

@Composable
private fun LanguageOptionRow(
    name: String,
    subtitle: String,
    code: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) AppPurple.copy(alpha = 0.13f) else AppSurfaceLow,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) AppPurple.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.08f),
        ),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) AppPurple else AppSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text(code, color = if (selected) Color(0xFF340080) else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (selected) AppPurple else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(AppPurple),
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeScreen(
    strings: AppStrings,
    selectedTheme: String,
    unlockedThemes: Set<String>,
    isPremium: Boolean,
    onThemeChange: (String) -> Unit,
    onThemeRewardEarned: (String) -> Unit,
    onBack: () -> Unit,
) {
    val themes = remember { themeOptions() }
    var previewTheme by remember(selectedTheme) {
        mutableStateOf(themes.firstOrNull { it.name == selectedTheme } ?: themes.first())
    }
    var pendingRewardTheme by remember { mutableStateOf<ThemeOption?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 126.dp, end = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = strings.t("Tap a theme to preview it, then use Set to apply."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                ThemePreviewCard(previewTheme)
            }
            themes.forEach { theme ->
                item {
                    val selected = selectedTheme == theme.name
                    val canSetDirectly = isPremium || selected
                    ThemeItem(
                        theme = theme,
                        selected = selected,
                        previewing = previewTheme.name == theme.name,
                        unlocked = canSetDirectly,
                        onPreview = { previewTheme = theme },
                        onSet = {
                            if (canSetDirectly) {
                                onThemeChange(theme.name)
                            } else {
                                pendingRewardTheme = theme
                            }
                        },
                    )
                }
            }
        }
        TopBar(showBack = true, title = strings.t("Themes"), action = {
            TextButton(onClick = onBack) {
                Text(strings.t("Back"))
            }
        })

        pendingRewardTheme?.let { theme ->
            AlertDialog(
                onDismissRequest = { pendingRewardTheme = null },
                title = { Text("Unlock ${theme.name}") },
                text = { Text("Watch a rewarded ad to unlock and set the ${theme.name} theme.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pendingRewardTheme = null
                            onThemeRewardEarned(theme.name)
                        },
                    ) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text(strings.t("Watch reward"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingRewardTheme = null }) {
                        Text(strings.t("Cancel"))
                    }
                },
                containerColor = AppSurfaceLow,
            )
        }
    }
}

@Composable
private fun ThemePreviewCard(theme: ThemeOption) {
    GlassCard(radius = 28) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(theme.colors)),
            ) {
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(theme.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(theme.description, color = Color.White.copy(alpha = 0.76f), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                theme.colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(color),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeItem(
    theme: ThemeOption,
    selected: Boolean,
    previewing: Boolean,
    unlocked: Boolean,
    onPreview: () -> Unit,
    onSet: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = AppSurfaceLow,
        onClick = onPreview,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(theme.colors)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(theme.name, fontWeight = FontWeight.Bold)
                Text(
                    when {
                        selected -> "Using now"
                        previewing -> "Previewing"
                        unlocked -> "No ad needed"
                        else -> "Reward required"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (selected) AppSurface else AppPurple,
                onClick = onSet,
                enabled = !selected,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!unlocked) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF340080))
                    }
                    Text(
                        text = when {
                            selected -> "Set"
                            unlocked -> "Set"
                            else -> "Set"
                        },
                        color = Color(0xFF340080),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionBanner(isPremium: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        onClick = onClick,
        enabled = !isPremium,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(AppPurple, AppBlue)))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Stars, contentDescription = null, tint = Color(0xFF24005C))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPremium) "Subscription active" else "Subscription",
                    color = Color(0xFF21004F),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isPremium) "All premium features unlocked" else "Unlimited tracking and widgets",
                    color = Color(0xFF21004F).copy(alpha = 0.74f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (isPremium) "Active" else "Upgrade",
                color = Color(0xFF21004F),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun CurrencyRow(title: String, currency: String, onCurrencyChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AppSurfaceLow,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(
                    "Used for new subscriptions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = AppSurface,
                    onClick = { expanded = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(currency, color = AppPurple, fontWeight = FontWeight.Bold)
                        Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = AppPurple, modifier = Modifier.size(18.dp))
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("$", "₫", "€", "¥").forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                onCurrencyChange(item)
                                expanded = false
                            },
                            trailingIcon = if (item == currency) {
                                { Icon(Icons.Filled.Check, contentDescription = null, tint = AppPurple) }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String,
    showSwitch: Boolean = false,
    switchChecked: Boolean = true,
    onSwitchChange: ((Boolean) -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AppSurfaceLow,
        onClick = onClick ?: {},
        enabled = onClick != null,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = AppBlue)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, fontWeight = FontWeight.SemiBold)
                    Text(
                        value,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (showSwitch) {
                Switch(checked = switchChecked, onCheckedChange = onSwitchChange ?: {})
            } else if (trailingIcon != null) {
                Icon(trailingIcon, contentDescription = null, tint = AppPurple)
            }
        }
    }
}

private data class ThemeOption(
    val name: String,
    val description: String,
    val colors: List<Color>,
)

private fun themeOptions(): List<ThemeOption> {
    return listOf(
        ThemeOption(
            name = "Midnight",
            description = "Muted purple with cool blue.",
            colors = listOf(Color(0xFF0F1115), Color(0xFFA078FF), Color(0xFF5B78B8)),
        ),
        ThemeOption(
            name = "Graphite",
            description = "Neutral charcoal with warm brass.",
            colors = listOf(Color(0xFF101214), Color(0xFF7E8DA1), Color(0xFF9B8556)),
        ),
        ThemeOption(
            name = "Forest",
            description = "Deep green with moss accents.",
            colors = listOf(Color(0xFF0E1411), Color(0xFF7BA487), Color(0xFF918C5D)),
        ),
        ThemeOption(
            name = "Ocean",
            description = "Muted blue for calm tracking.",
            colors = listOf(Color(0xFF0B141A), Color(0xFF719CB2), Color(0xFF6F83AD)),
        ),
        ThemeOption(
            name = "Plum",
            description = "Soft violet with dusty rose.",
            colors = listOf(Color(0xFF15111A), Color(0xFF9B7BA3), Color(0xFFA87575)),
        ),
    )
}
