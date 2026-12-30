package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = IceBlue,
    onPrimary = Color(0xFF061626),
    primaryContainer = Color(0xFF0E3A5E),
    onPrimaryContainer = IceBlueBright,
    secondary = IndigoGlow,
    onSecondary = Color(0xFF111536),
    secondaryContainer = Color(0xFF232B5E),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = EmeraldOk,
    onTertiary = Color(0xFF05291E),
    background = ObsidianVoid,
    onBackground = DarkInk,
    surface = ObsidianSurface,
    onSurface = DarkInk,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = Color(0xFF050A14),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardHigh,
    outline = ObsidianBorder,
    outlineVariant = Color(0x18FFFFFF),
    error = RoseAlert,
    onError = Color(0xFF3A0712)
)

private val LightColorScheme = lightColorScheme(
    primary = SapphireDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF1FF),
    onPrimaryContainer = Color(0xFF063250),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightCardHigh,
    onSurfaceVariant = LightInkMuted,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightCardHigh,
    outline = LightBorder,
    outlineVariant = Color(0x140F172A),
    error = Color(0xFFE11D48),
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MyApplicationTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    accentOverride: Color? = null,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val base = if (isDark) DarkColorScheme else LightColorScheme
    val scheme = if (accentOverride != null) {
        base.copy(primary = accentOverride)
    } else {
        base
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
