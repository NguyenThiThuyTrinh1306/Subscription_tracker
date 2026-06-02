package com.example.subscriptiontracker.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private fun darkScheme() = darkColorScheme(
    primary = AppPurple,
    secondary = AppBlue,
    tertiary = AppOrange,
    background = AppBackground,
    surface = AppSurfaceContainer,
    surfaceVariant = AppSurfaceHigh,
    primaryContainer = AppPurpleStrong,
    secondaryContainer = AppBlueStrong,
    onPrimary = Color(0xFF3C0091),
    onPrimaryContainer = Color(0xFF340080),
    onSecondary = Color(0xFF002E6A),
    onBackground = AppTextPrimary,
    onSurface = AppTextPrimary,
    onSurfaceVariant = AppTextSecondary,
    error = AppRed,
)

private val LightScheme = lightColorScheme(
    primary = AppPurple,
    secondary = AppBlue,
    tertiary = AppGreen,
)

@Composable
fun SubTrackTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkScheme() else LightScheme,
        typography = SubTrackTypography,
    ) {
        Surface(
            color = AppBackground,
            contentColor = AppTextPrimary,
            content = content,
        )
    }
}
