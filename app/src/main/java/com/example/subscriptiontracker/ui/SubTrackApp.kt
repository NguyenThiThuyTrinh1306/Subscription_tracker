package com.example.subscriptiontracker.ui

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.subscriptiontracker.core.theme.AppBackground
import com.example.subscriptiontracker.core.theme.AppSurfaceContainer
import com.example.subscriptiontracker.core.theme.AppThemeState
import com.example.subscriptiontracker.data.SubscriptionRepository
import com.example.subscriptiontracker.notifications.ReminderScheduler
import com.example.subscriptiontracker.ui.screens.AddSubscriptionScreen
import com.example.subscriptiontracker.ui.screens.CalendarScreen
import com.example.subscriptiontracker.ui.screens.HomeScreen
import com.example.subscriptiontracker.ui.screens.LanguageScreen
import com.example.subscriptiontracker.ui.screens.NotificationPermissionScreen
import com.example.subscriptiontracker.ui.screens.OnboardingScreen
import com.example.subscriptiontracker.ui.screens.PremiumUpgradeScreen
import com.example.subscriptiontracker.ui.screens.SettingsScreen
import com.example.subscriptiontracker.ui.screens.SplashScreen
import com.example.subscriptiontracker.ui.screens.StatisticsScreen
import com.example.subscriptiontracker.ui.screens.ThemeScreen
import com.example.subscriptiontracker.ui.screens.WidgetPreviewScreen
import com.example.subscriptiontracker.widgets.SubTrackWidgetProvider
import kotlinx.coroutines.delay
import com.example.subscriptiontracker.ui.stringsFor

private enum class AppRoute(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Filled.Home),
    Statistics("statistics", "Stats", Icons.Filled.Analytics),
    Calendar("calendar", "Calendar", Icons.Filled.CalendarToday),
    Settings("settings", "Settings", Icons.Filled.Settings),
}

private const val FREE_SUBSCRIPTION_LIMIT = 5

@Composable
fun SubTrackApp(widgetHomeSignal: Int = 0) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val repository = remember { SubscriptionRepository(context.applicationContext) }
    val reminderScheduler = remember { ReminderScheduler(context.applicationContext) }
    var subscriptions by remember { mutableStateOf(repository.loadSubscriptions()) }
    var currency by remember { mutableStateOf(repository.loadCurrency()) }
    var language by remember { mutableStateOf(repository.loadLanguage()) }
    var notificationPreference by remember { mutableStateOf(repository.loadNotificationPreference()) }
    var themeName by remember { mutableStateOf(repository.loadThemeName()) }
    var unlockedThemes by remember { mutableStateOf(repository.loadUnlockedThemes()) }
    var isPremium by remember { mutableStateOf(repository.isPremium()) }
    var isThemeRewardUnlocked by remember { mutableStateOf(repository.isThemeRewardUnlocked()) }
    var premiumReturnRoute by remember { mutableStateOf(AppRoute.Home.route) }
    var isPremiumClosing by remember { mutableStateOf(false) }
    val destinationAfterSplash = "onboarding"
    val navItems = AppRoute.entries
    val mainRoutes = navItems.map { it.route }.toSet()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = currentRoute in navItems.map { it.route } && !isPremiumClosing
    val text = stringsFor(language)

    fun openPremium() {
        premiumReturnRoute = navController.currentBackStackEntry?.destination?.route
            ?: currentRoute
            ?: AppRoute.Home.route
        navController.navigate("premium") {
            launchSingleTop = true
        }
    }

    fun closePremium() {
        isPremiumClosing = true
        val returnRoute = premiumReturnRoute
        val previousRoute = navController.previousBackStackEntry?.destination?.route
        if (returnRoute in mainRoutes && previousRoute != returnRoute) {
            navController.navigate(returnRoute) {
                popUpTo("premium") { inclusive = true }
                launchSingleTop = true
                restoreState = true
            }
        } else if (!navController.popBackStack()) {
            navController.navigate(AppRoute.Home.route) {
                launchSingleTop = true
            }
        }
        premiumReturnRoute = AppRoute.Home.route
    }

    LaunchedEffect(subscriptions) {
        reminderScheduler.scheduleAll(subscriptions)
        SubTrackWidgetProvider.updateAll(context.applicationContext)
    }

    LaunchedEffect(currency) {
        SubTrackWidgetProvider.updateAll(context.applicationContext)
    }

    LaunchedEffect(isPremiumClosing) {
        if (isPremiumClosing) {
            delay(360)
            isPremiumClosing = false
        }
    }

    SideEffect {
        AppThemeState.themeName = themeName
    }

    LaunchedEffect(widgetHomeSignal) {
        if (widgetHomeSignal > 0) {
            val returnedToHome = navController.popBackStack(AppRoute.Home.route, inclusive = false)
            if (!returnedToHome) {
                navController.navigate(AppRoute.Home.route) {
                    launchSingleTop = true
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                fadeIn(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                        initialOffset = { it / 8 },
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                        targetOffset = { -it / 10 },
                    )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                        initialOffset = { it / 8 },
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                        targetOffset = { -it / 10 },
                    )
            },
        ) {
            composable("splash") {
                SplashScreen(
                    onFinished = {
                        navController.navigate(destinationAfterSplash) {
                            popUpTo("splash") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable("onboarding") {
                OnboardingScreen(strings = text, onGetStarted = {
                    navController.navigate("language_setup")
                })
            }
            composable("language_setup") {
                LanguageScreen(
                    selectedLanguage = language,
                    strings = text,
                    onLanguageConfirm = {
                        language = it
                        repository.saveLanguage(it)
                    },
                    onBack = { navController.popBackStack() },
                    onConfirmComplete = { navController.navigate("notification_permission") },
                )
            }
            composable("notification_permission") {
                NotificationPermissionScreen(
                    strings = text,
                    onAllow = {
                        repository.setOnboardingComplete()
                        navController.navigate(AppRoute.Home.route) {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    onSkip = {
                        repository.setOnboardingComplete()
                        navController.navigate(AppRoute.Home.route) {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                )
            }
            composable(AppRoute.Home.route) {
                HomeScreen(
                    subscriptions = subscriptions,
                    currency = currency,
                    strings = text,
                    onAddClick = {
                        if (!isPremium && subscriptions.size >= FREE_SUBSCRIPTION_LIMIT) {
                            openPremium()
                        } else {
                            navController.navigate("add")
                        }
                    },
                    onViewCalendar = { navController.navigate(AppRoute.Calendar.route) },
                    onOpenSettings = { navController.navigate(AppRoute.Settings.route) },
                    onEditSubscription = { id -> navController.navigate("edit/$id") },
                    onDeleteSubscription = { id ->
                        subscriptions = repository.deleteSubscription(id)
                    },
                )
            }
            composable(AppRoute.Statistics.route) {
                StatisticsScreen(
                    subscriptions = subscriptions,
                    currency = currency,
                    strings = text,
                    isPremium = isPremium,
                    onUpgradeClick = { openPremium() },
                    onOpenSettings = { navController.navigate(AppRoute.Settings.route) },
                )
            }
            composable(AppRoute.Calendar.route) {
                CalendarScreen(
                    subscriptions = subscriptions,
                    currency = currency,
                    strings = text,
                    onOpenSettings = { navController.navigate(AppRoute.Settings.route) },
                )
            }
            composable(AppRoute.Settings.route) {
                SettingsScreen(
                    currency = currency,
                    isPremium = isPremium,
                    notificationStatus = notificationPermissionStatus(context, language),
                    notificationPreference = notificationPreference,
                    language = language,
                    strings = text,
                    themeName = themeName,
                    onCurrencyChange = {
                        currency = it
                        repository.saveCurrency(it)
                    },
                    onNotificationPreferenceChange = {
                        notificationPreference = it
                        repository.saveNotificationPreference(it)
                    },
                    onPremiumClick = { openPremium() },
                    onThemeClick = { navController.navigate("themes") },
                    onWidgetClick = { navController.navigate("widget_preview") },
                    onLanguageClick = { navController.navigate("language") },
                )
            }
            composable("widget_preview") {
                WidgetPreviewScreen(
                    subscriptions = subscriptions,
                    currency = currency,
                    strings = text,
                    onAddWidget = {
                        val requested = SubTrackWidgetProvider.requestPin(context)
                        if (!requested) {
                            Toast.makeText(
                                context,
                                "Launcher không hỗ trợ add widget từ app. Hãy long-press Home screen > Widgets > SubTrack.",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("themes") {
                ThemeScreen(
                    strings = text,
                    selectedTheme = themeName,
                    unlockedThemes = unlockedThemes,
                    isPremium = isPremium,
                    onThemeChange = {
                        themeName = it
                        repository.saveThemeName(it)
                    },
                    onThemeRewardEarned = { unlockedTheme ->
                        themeName = unlockedTheme
                        repository.saveThemeName(unlockedTheme)
                        repository.setThemeRewardUnlocked(true)
                        isThemeRewardUnlocked = true
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("language") {
                LanguageScreen(
                    selectedLanguage = language,
                    strings = text,
                    onLanguageConfirm = {
                        language = it
                        repository.saveLanguage(it)
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("premium") {
                PremiumUpgradeScreen(
                    strings = text,
                    isPremium = isPremium,
                    onClose = { closePremium() },
                    onPurchaseComplete = {
                        repository.setPremium(true)
                        isPremium = true
                        closePremium()
                    },
                )
            }
            composable("add") {
                AddSubscriptionScreen(
                    onBack = { navController.popBackStack() },
                    currency = currency,
                    strings = text,
                    isPremium = isPremium,
                    onPremiumRequired = { openPremium() },
                    onSave = { subscription ->
                        requestNotificationPermissionIfNeeded(context)
                        subscriptions = repository.addSubscription(subscription)
                        navController.popBackStack()
                    },
                )
            }
            composable(
                route = "edit/{subscriptionId}",
                arguments = listOf(navArgument("subscriptionId") { type = NavType.LongType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("subscriptionId") ?: 0L
                val existing = subscriptions.firstOrNull { it.id == id }
                if (existing != null) {
                    AddSubscriptionScreen(
                        onBack = { navController.popBackStack() },
                        currency = currency,
                        strings = text,
                        existingSubscription = existing,
                        isPremium = isPremium,
                        onPremiumRequired = { openPremium() },
                        onSave = { subscription ->
                            requestNotificationPermissionIfNeeded(context)
                            subscriptions = repository.updateSubscription(subscription)
                            navController.popBackStack()
                        },
                    )
                }
            }
        }

        if (showBottomBar) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(AppBackground)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppSurfaceContainer.copy(alpha = 0.96f), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute == item.route) return@NavigationBarItem
                                navController.navigate(item.route) {
                                    popUpTo(AppRoute.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = navLabel(item.route, text)) },
                            label = { Text(navLabel(item.route, text), style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        }
    }
}

private fun navLabel(route: String, text: AppStrings): String {
    return when (route) {
        AppRoute.Home.route -> text.home
        AppRoute.Statistics.route -> text.stats
        AppRoute.Calendar.route -> text.calendar
        AppRoute.Settings.route -> text.settings
        else -> route
    }
}

private fun notificationPermissionStatus(context: android.content.Context, language: String = "English"): String {
    val text = stringsFor(language)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return text.allowed
    return if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
        text.allowed
    } else {
        text.notificationNeeded
    }
}

private fun requestNotificationPermissionIfNeeded(context: android.content.Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) return

    val activity = context as? Activity ?: return
    ActivityCompat.requestPermissions(
        activity,
        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
        1001,
    )
}
