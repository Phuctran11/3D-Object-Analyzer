package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FrostedGlassColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    primaryContainer = GlassSurfaceElevated,
    onPrimaryContainer = ElectricBlueLight,
    secondary = CyanPrimary,
    onSecondary = SlateDark950,
    secondaryContainer = GlassSurfaceSubtle,
    onSecondaryContainer = CyanGlow,
    tertiary = EmeraldPulse,
    onTertiary = SlateDark950,
    background = SlateDark950,
    onBackground = TextPrimary,
    surface = SlateDark900.copy(alpha = 0.85f),
    onSurface = TextPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FrostedGlassColorScheme,
        typography = Typography,
        content = content
    )
}
