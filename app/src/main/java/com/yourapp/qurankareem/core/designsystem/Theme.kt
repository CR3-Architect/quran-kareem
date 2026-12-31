package com.yourapp.qurankareem.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.yourapp.qurankareem.core.datastore.AppThemeMode

// "Quiet Emerald Sanctuary" palette
object QuranColors {
    val EmeraldLight = Color(0xFF1B6B4A)
    val EmeraldDark = Color(0xFF6FD39B)
    val GoldLight = Color(0xFFA98245)
    val GoldDark = Color(0xFFCFB074)
    val ParchmentBg = Color(0xFFF6F4EF)
    val ObsidianBg = Color(0xFF0A0D0C)
    val ObsidianSurface = Color(0xFF131916)
    val IslandDeep = Color(0xFF142D22)
}

private val LightColors = lightColorScheme(
    primary = QuranColors.EmeraldLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F1E8),
    onPrimaryContainer = Color(0xFF0B3523),
    secondary = QuranColors.GoldLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5ECE0),
    onSecondaryContainer = Color(0xFF3E2D13),
    background = QuranColors.ParchmentBg,
    onBackground = Color(0xFF151B18),
    surface = Color.White,
    onSurface = Color(0xFF151B18),
    surfaceVariant = Color(0xFFEEEAE2),
    onSurfaceVariant = Color(0xFF616C66),
    outline = Color(0x1F141C18)
)

private val DarkColors = darkColorScheme(
    primary = QuranColors.EmeraldDark,
    onPrimary = Color(0xFF062116),
    primaryContainer = QuranColors.IslandDeep,
    onPrimaryContainer = Color(0xFFB5EED0),
    secondary = QuranColors.GoldDark,
    onSecondary = Color(0xFF281D0A),
    secondaryContainer = Color(0xFF2E261A),
    onSecondaryContainer = Color(0xFFECD5A6),
    background = QuranColors.ObsidianBg,
    onBackground = Color(0xFFF1F4F2),
    surface = QuranColors.ObsidianSurface,
    onSurface = Color(0xFFF1F4F2),
    surfaceVariant = Color(0xFF18201C),
    onSurfaceVariant = Color(0xFF93A099),
    outline = Color(0x1FFFFFFF)
)

@Composable
fun QuranKareemTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        content = content
    )
}
