package io.fluin.stoic.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Slate and column gold from the stoic.fluin.io site and icon.
private val Dark = darkColorScheme(
    primary = Color(0xFFE8D79F),
    onPrimary = Color(0xFF3A2E0B),
    primaryContainer = Color(0xFF574516),
    onPrimaryContainer = Color(0xFFF6E7B8),
    secondary = Color(0xFFCBC3AE),
    onSecondary = Color(0xFF332F23),
    secondaryContainer = Color(0xFF334155),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF0B1120),
    surfaceContainerLow = Color(0xFF131C31),
    surfaceContainer = Color(0xFF172036),
    surfaceContainerHigh = Color(0xFF1E293B),
    surfaceContainerHighest = Color(0xFF273449),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF334155),
)

private val Light = lightColorScheme(
    primary = Color(0xFF7A5F1F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6E7B8),
    onPrimaryContainer = Color(0xFF2A1F00),
    secondary = Color(0xFF475569),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF0369A1),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF082F49),
    background = Color(0xFFFAF6EC),
    onBackground = Color(0xFF1C1B17),
    surface = Color(0xFFFAF6EC),
    onSurface = Color(0xFF1C1B17),
    surfaceVariant = Color(0xFFEDE5D3),
    onSurfaceVariant = Color(0xFF5B5446),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5EFE1),
    surfaceContainer = Color(0xFFF1EADB),
    surfaceContainerHigh = Color(0xFFEBE3D2),
    surfaceContainerHighest = Color(0xFFE5DCC9),
    outline = Color(0xFF8A8170),
    outlineVariant = Color(0xFFD6CCB6),
)

@Composable
fun StoicTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
