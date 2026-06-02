package com.example.subscriptiontracker.core.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class AppPalette(
    val background: Color,
    val surface: Color,
    val surfaceLow: Color,
    val surfaceContainer: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val primary: Color,
    val primaryStrong: Color,
    val secondary: Color,
    val secondaryStrong: Color,
)

object AppThemeState {
    var themeName by mutableStateOf("Midnight")
}

private val midnightPalette = AppPalette(
    background = Color(0xFF0F1115),
    surface = Color(0xFF15121B),
    surfaceLow = Color(0xFF1D1A23),
    surfaceContainer = Color(0xFF211E27),
    surfaceHigh = Color(0xFF2C2832),
    surfaceHighest = Color(0xFF37333D),
    textPrimary = Color(0xFFE7E0ED),
    textSecondary = Color(0xFFCBC3D7),
    outline = Color(0xFF494454),
    primary = Color(0xFFD0BCFF),
    primaryStrong = Color(0xFFA078FF),
    secondary = Color(0xFFADC6FF),
    secondaryStrong = Color(0xFF0566D9),
)

private fun currentPalette(): AppPalette {
    return when (AppThemeState.themeName) {
        "Graphite" -> midnightPalette.copy(
            background = Color(0xFF101214),
            surface = Color(0xFF151719),
            surfaceLow = Color(0xFF1C1F22),
            surfaceContainer = Color(0xFF23272B),
            surfaceHigh = Color(0xFF2D3237),
            surfaceHighest = Color(0xFF383F45),
            primary = Color(0xFFBFC7D5),
            primaryStrong = Color(0xFF7E8DA1),
            secondary = Color(0xFFD5C7A3),
            secondaryStrong = Color(0xFF9B8556),
        )
        "Forest" -> midnightPalette.copy(
            background = Color(0xFF0E1411),
            surface = Color(0xFF121A16),
            surfaceLow = Color(0xFF1A241F),
            surfaceContainer = Color(0xFF202C26),
            surfaceHigh = Color(0xFF2A3931),
            surfaceHighest = Color(0xFF35473D),
            primary = Color(0xFFB7D8C2),
            primaryStrong = Color(0xFF7BA487),
            secondary = Color(0xFFC8C49B),
            secondaryStrong = Color(0xFF918C5D),
        )
        "Ocean" -> midnightPalette.copy(
            background = Color(0xFF0B141A),
            surface = Color(0xFF101A21),
            surfaceLow = Color(0xFF172530),
            surfaceContainer = Color(0xFF1D2D39),
            surfaceHigh = Color(0xFF283B49),
            surfaceHighest = Color(0xFF344B5C),
            primary = Color(0xFFB4D6E6),
            primaryStrong = Color(0xFF719CB2),
            secondary = Color(0xFFB8C8E8),
            secondaryStrong = Color(0xFF6F83AD),
        )
        "Plum" -> midnightPalette.copy(
            background = Color(0xFF15111A),
            surface = Color(0xFF1B1622),
            surfaceLow = Color(0xFF241D2C),
            surfaceContainer = Color(0xFF2B2435),
            surfaceHigh = Color(0xFF382F44),
            surfaceHighest = Color(0xFF463B54),
            primary = Color(0xFFD8C1DD),
            primaryStrong = Color(0xFF9B7BA3),
            secondary = Color(0xFFE1BDBD),
            secondaryStrong = Color(0xFFA87575),
        )
        else -> midnightPalette
    }
}

val AppBackground: Color get() = currentPalette().background
val AppSurface: Color get() = currentPalette().surface
val AppSurfaceLow: Color get() = currentPalette().surfaceLow
val AppSurfaceContainer: Color get() = currentPalette().surfaceContainer
val AppSurfaceHigh: Color get() = currentPalette().surfaceHigh
val AppSurfaceHighest: Color get() = currentPalette().surfaceHighest
val AppTextPrimary: Color get() = currentPalette().textPrimary
val AppTextSecondary: Color get() = currentPalette().textSecondary
val AppOutline: Color get() = currentPalette().outline
val AppPurple: Color get() = currentPalette().primary
val AppPurpleStrong: Color get() = currentPalette().primaryStrong
val AppBlue: Color get() = currentPalette().secondary
val AppBlueStrong: Color get() = currentPalette().secondaryStrong
val AppOrange = Color(0xFFFFB869)
val AppRed = Color(0xFFFFB4AB)
val AppGreen = Color(0xFF1DB954)
