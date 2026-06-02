package com.example.subscriptiontracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.subscriptiontracker.core.theme.AppBlue
import com.example.subscriptiontracker.core.theme.AppBlueStrong
import com.example.subscriptiontracker.core.theme.AppGreen
import com.example.subscriptiontracker.core.theme.AppOrange
import com.example.subscriptiontracker.core.theme.AppOutline
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.core.theme.AppPurpleStrong
import com.example.subscriptiontracker.core.theme.AppRed
import com.example.subscriptiontracker.core.theme.AppSurface
import com.example.subscriptiontracker.core.theme.AppSurfaceHigh
import com.example.subscriptiontracker.core.theme.AppSurfaceHighest
import com.example.subscriptiontracker.core.theme.AppSurfaceLow
import com.example.subscriptiontracker.data.Subscription
import com.example.subscriptiontracker.data.SubscriptionCategory
import com.example.subscriptiontracker.data.monthlyEquivalent
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

val BrandGradient: Brush get() = Brush.linearGradient(listOf(AppPurpleStrong, AppBlueStrong))

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Int = 28,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(radius.dp)),
        shape = RoundedCornerShape(radius.dp),
        color = AppSurfaceLow.copy(alpha = 0.86f),
        content = content,
    )
}

@Composable
fun GradientText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = AppPurple,
    )
}

@Composable
fun LabelText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
    )
}

@Composable
fun MonthlySpendingCard(subscriptions: List<Subscription>, currency: String = "$", modifier: Modifier = Modifier, strings: AppStrings? = null) {
    val monthlyTotal = subscriptions.sumOf { it.monthlyEquivalent() }
    val yearlyTotal = monthlyTotal * 12

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Brush.linearGradient(listOf(AppPurpleStrong, AppPurple, AppBlueStrong)))
            .padding(24.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(116.dp)
                .background(Color.White.copy(alpha = 0.10f), CircleShape),
        )
        Column {
            Text(
                text = strings?.t("Total Monthly Spending") ?: "Total Monthly Spending",
                color = Color(0xFF340080).copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$currency${monthlyTotal.roundToInt()}",
                    color = Color(0xFF23005C),
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = strings?.t("/month") ?: "/month",
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
                    color = Color(0xFF23005C).copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                ) {
                    Text(
                        text = "$currency${yearlyTotal.roundToInt()}${strings?.t("/year") ?: "/year"}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        color = Color(0xFF23005C),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(shape = CircleShape, color = AppSurfaceHighest) {
                    Text(
                        text = subscriptions.size.toString(),
                        modifier = Modifier.padding(7.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun SubscriptionRow(subscription: Subscription, modifier: Modifier = Modifier, displayCurrency: String? = null, onClick: (() -> Unit)? = null) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ServiceIcon(subscription.serviceName, subscription.colorHex)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subscription.serviceName,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subscription.renewalDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.ENGLISH)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${displayCurrency ?: subscription.currency}${"%.2f".format(subscription.price)}",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                )
                StatusPill(days = subscription.daysUntilRenewal)
            }
        }
    }
    if (onClick == null) {
        GlassCard(modifier = modifier.fillMaxWidth(), content = content)
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            onClick = onClick,
        ) {
            GlassCard(content = content)
        }
    }
}

@Composable
fun ServiceIcon(name: String, colorHex: String, modifier: Modifier = Modifier) {
    val color = runCatching { Color(android.graphics.Color.parseColor(colorHex)) }.getOrDefault(AppPurple)
    val icon = when {
        name.contains("spotify", ignoreCase = true) -> Icons.Filled.MusicNote
        name.contains("netflix", ignoreCase = true) || name.contains("hbo", ignoreCase = true) -> Icons.Filled.Movie
        name.contains("adobe", ignoreCase = true) -> Icons.Filled.Brush
        name.contains("cloud", ignoreCase = true) || name.contains("icloud", ignoreCase = true) -> Icons.Filled.Cloud
        else -> Icons.Filled.Subscriptions
    }

    Box(
        modifier = modifier
            .size(50.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.20f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = color)
    }
}

@Composable
fun StatusPill(days: Long, modifier: Modifier = Modifier) {
    val color = when {
        days <= 2 -> AppRed
        days <= 7 -> AppOrange
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier.padding(top = 4.dp),
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.16f),
    ) {
        Text(
            text = when {
                days <= 0 -> "TODAY"
                days == 1L -> "1 DAY LEFT"
                else -> "$days DAYS LEFT"
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SectionHeader(title: String, trailing: String? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun StatTile(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint)
            Column {
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                Text(value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CategoryDonut(activeCount: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(158.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 26.dp.toPx(), cap = StrokeCap.Butt)
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            val topLeft = Offset(stroke.width / 2, stroke.width / 2)
            drawArc(AppPurple, -90f, 162f, false, topLeft, arcSize, style = stroke)
            drawArc(AppBlue, 72f, 108f, false, topLeft, arcSize, style = stroke)
            drawArc(AppOrange, 180f, 90f, false, topLeft, arcSize, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Text("$activeCount Active", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PremiumFeature(icon: ImageVector, tint: Color, title: String, body: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint)
        }
        Column {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun TrialEndingCard(subscription: Subscription, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(AppPurple.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = AppPurple)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(subscription.serviceName, fontWeight = FontWeight.Bold)
                Text("Trial countdown", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
            StatusPill(subscription.daysUntilTrialEnds ?: subscription.daysUntilRenewal)
        }
    }
}

@Composable
fun EmptyPreviewCard(text: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = text,
            modifier = Modifier.padding(24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

val FeatureIcons = listOf(
    Icons.Filled.Subscriptions,
    Icons.Filled.Widgets,
    Icons.Filled.Notifications,
    Icons.Filled.Analytics,
    Icons.Filled.Stars,
    Icons.Filled.CalendarMonth,
)
