package com.example.subscriptiontracker.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppBlue
import com.example.subscriptiontracker.core.theme.AppGreen
import com.example.subscriptiontracker.core.theme.AppPurple
import com.example.subscriptiontracker.core.theme.AppPurpleStrong
import com.example.subscriptiontracker.ui.components.BrandGradient
import com.example.subscriptiontracker.ui.components.GlassCard
import com.example.subscriptiontracker.ui.AppStrings
import com.example.subscriptiontracker.ui.t

@Composable
fun OnboardingScreen(strings: AppStrings, onGetStarted: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val ctaMotion = rememberInfiniteTransition(label = "onboarding_cta_motion")
    val ctaScale by ctaMotion.animateFloat(
        initialValue = 1f,
        targetValue = 1.018f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cta_scale",
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 168.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            StaggeredEntry(visible = visible, delayMillis = 80) {
                HeroIconCluster()
            }

            Spacer(modifier = Modifier.height(24.dp))

            StaggeredEntry(visible = visible, delayMillis = 180) {
                Text(
                    text = strings.t("Track all your subscriptions in one place"),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            StaggeredEntry(visible = visible, delayMillis = 280) {
                Text(
                    text = strings.t("Track renewals, catch free trials before they charge, and see your monthly spend in one calm dashboard."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            StaggeredEntry(visible = visible, delayMillis = 380) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ValuePoint(Icons.Filled.NotificationsActive, "Renewal reminders before you get charged")
                    ValuePoint(Icons.Filled.Psychology, "Free trial countdowns you can act on")
                    ValuePoint(Icons.Filled.Savings, "Monthly spending totals that stay visible")
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(AppBackground)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StaggeredEntry(visible = visible, delayMillis = 500) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = ctaScale
                            scaleY = ctaScale
                        },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BrandGradient, RoundedCornerShape(28.dp)),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.t("Get Started"), color = Color(0xFF23005C), fontWeight = FontWeight.Bold)
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF23005C),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.t("Joined by 10,000+ trackers"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun NotificationPermissionScreen(
    strings: AppStrings,
    onAllow: () -> Unit,
    onSkip: () -> Unit,
) {
    val context = LocalContext.current
    var showPermissionFallback by remember { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                permissionGranted = true
            } else {
                showPermissionFallback = true
            }
        },
    )
    var visible by remember { mutableStateOf(false) }
    val ctaMotion = rememberInfiniteTransition(label = "notification_cta_motion")
    val ctaScale by ctaMotion.animateFloat(
        initialValue = 1f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "notification_cta_scale",
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        StaggeredEntry(visible = visible, delayMillis = 80) {
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(RoundedCornerShape(38.dp))
                    .background(BrandGradient)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(38.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color(0xFF23005C), modifier = Modifier.size(54.dp))
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        StaggeredEntry(visible = visible, delayMillis = 180) {
            Text(
                text = strings.t("Turn on renewal reminders"),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        StaggeredEntry(visible = visible, delayMillis = 260) {
            Text(
                text = strings.t("SubTrack can remind you before trials end and subscriptions renew, even when the app is closed."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        StaggeredEntry(visible = visible, delayMillis = 340) {
            GlassCard {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    NotificationPreview("Netflix renews tomorrow", "$9.99 charge reminder")
                    NotificationPreview("Canva trial ends soon", "Cancel or keep before it renews")
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        StaggeredEntry(visible = visible, delayMillis = 460) {
            Button(
                onClick = {
                    if (permissionGranted) {
                        onAllow()
                    } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        permissionGranted = true
                    } else {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS,
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            onAllow()
                        } else {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .graphicsLayer {
                        scaleX = ctaScale
                        scaleY = ctaScale
                    },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BrandGradient, RoundedCornerShape(28.dp)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = Color(0xFF23005C))
                    Text(
                        if (permissionGranted) strings.t("Continue") else strings.t("Allow Notifications"),
                        modifier = Modifier.padding(start = 8.dp),
                        color = Color(0xFF23005C),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (!permissionGranted) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onSkip) {
                Text(strings.t("Not now"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showPermissionFallback) {
        AlertDialog(
            onDismissRequest = { showPermissionFallback = false },
            title = { Text(strings.t("Notification permission needed")) },
            text = {
                Text(
                    strings.t("SubTrack needs notification permission to remind you before renewals. You can allow it now or skip and enable it later in Settings."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionFallback = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                ) {
                    Text(strings.t("Allow"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPermissionFallback = false
                        onSkip()
                    },
                ) {
                    Text(strings.t("Not now"))
                }
            },
            containerColor = AppBackground,
        )
    }
}

@Composable
private fun NotificationPreview(title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AppPurple.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = AppPurple, modifier = Modifier.size(21.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun HeroIconCluster() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassBrandIcon(Icons.Filled.Movie, Color(0xFFE50914), Modifier.align(Alignment.TopStart).padding(start = 34.dp), delayMillis = 0)
        GlassBrandIcon(Icons.Filled.MusicNote, AppGreen, Modifier.align(Alignment.TopEnd).padding(top = 22.dp, end = 42.dp), delayMillis = 220)
        GlassBrandIcon(Icons.Filled.Psychology, AppPurple, Modifier.align(Alignment.BottomStart).padding(start = 64.dp, bottom = 8.dp), small = true, delayMillis = 420)
        GlassBrandIcon(Icons.Filled.SmartDisplay, Color(0xFFFF0033), Modifier.align(Alignment.BottomEnd).padding(end = 70.dp), small = true, delayMillis = 640)
    }
}

@Composable
private fun ValuePoint(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = AppPurple, modifier = Modifier.size(20.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun GlassBrandIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    delayMillis: Int = 0,
) {
    val size = if (small) 66.dp else 82.dp
    val motion = rememberInfiniteTransition(label = "floating_icon_motion")
    val translateY by motion.animateFloat(
        initialValue = 0f,
        targetValue = if (small) -14f else -18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "icon_translate_y",
    )
    val rotation by motion.animateFloat(
        initialValue = if (small) -2f else 2f,
        targetValue = if (small) 3f else -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "icon_rotation",
    )

    GlassCard(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = translateY
                rotationZ = rotation
            },
        radius = if (small) 22 else 26,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(if (small) 28.dp else 34.dp))
        }
    }
}

@Composable
private fun StaggeredEntry(
    visible: Boolean,
    delayMillis: Int,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 520, delayMillis = delayMillis)) +
            slideInVertically(
                animationSpec = tween(durationMillis = 520, delayMillis = delayMillis, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 5 },
            ),
    ) {
        content()
    }
}
