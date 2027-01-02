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

val AfriGold = Color(0xFFF59E0B)
val AfriCoral = Color(0xFFFB7185)
val AfriCyan = Color(0xFF38BDF8)
val AfriEmerald = Color(0xFF10B981)
val StudioVoid = Color(0xFF0A1020)
val StudioSurface = Color(0xFF111A30)
val StudioCard = Color(0xFF182440)
val StudioCardHigh = Color(0xFF213054)

private val DarkPalette = darkColorScheme(
    primary = AfriGold,
    onPrimary = Color(0xFF1A1002),
    primaryContainer = Color(0xFF3D2806),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = AfriCyan,
    onSecondary = Color(0xFF042233),
    secondaryContainer = Color(0xFF0C3450),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = AfriEmerald,
    onTertiary = Color(0xFF022C22),
    background = StudioVoid,
    onBackground = Color(0xFFF8FAFC),
    surface = StudioSurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = StudioCard,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF070B16),
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioCard,
    surfaceContainerHigh = StudioCardHigh,
    outline = Color(0x28FFFFFF),
    outlineVariant = Color(0x16FFFFFF),
    error = AfriCoral,
    onError = Color(0xFF3B0812)
)

private val LightPalette = lightColorScheme(
    primary = Color(0xFFD97706),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = Color(0xFFF4F6FB),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE7ECF5),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFE7ECF5),
    outline = Color(0x1F0F172A),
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
fun AfriPostTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkPalette else LightPalette,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
