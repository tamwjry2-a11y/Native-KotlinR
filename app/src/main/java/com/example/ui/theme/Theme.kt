package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NeonDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = NeonVoid,
    primaryContainer = ElectricBlue,
    onPrimaryContainer = TextPrimary,
    secondary = HotPink,
    onSecondary = Color.White,
    secondaryContainer = NeonPurple,
    onSecondaryContainer = TextPrimary,
    tertiary = CyberOrange,
    onTertiary = NeonVoid,
    background = NeonVoid,
    onBackground = TextPrimary,
    surface = NeonSurface,
    onSurface = TextPrimary,
    surfaceVariant = NeonSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = NeonCardBorder,
    error = SolarRed,
    onError = Color.White
)

val NeonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NeonRushTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeonDarkColorScheme,
        typography = NeonTypography,
        shapes = NeonShapes,
        content = content
    )
}
