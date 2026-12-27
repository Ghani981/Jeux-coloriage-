package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainer,
    onPrimaryContainer = WarmInk,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealContainer,
    onSecondaryContainer = WarmInk,
    tertiary = SunnyTertiary,
    onTertiary = WarmInk,
    tertiaryContainer = SunnyContainer,
    onTertiaryContainer = WarmInk,
    background = CreamPaper,
    onBackground = WarmInk,
    surface = CreamPaper,
    onSurface = WarmInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = WarmMutedInk,
    surfaceContainerLowest = SoftCardSurface,
    surfaceContainerLow = CreamPaper,
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = Color(0xFFFBE9CF),
    surfaceContainerHighest = Color(0xFFF4DFC0),
    outline = SoftBorder,
    outlineVariant = Color(0xFFF2E6D5),
    error = SoftError,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = WarmInk
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun ColoriAnimauxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
