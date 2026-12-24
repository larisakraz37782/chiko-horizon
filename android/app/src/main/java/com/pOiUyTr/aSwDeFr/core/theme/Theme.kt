package com.pOiUyTr.aSwDeFr.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ChikoColorScheme = darkColorScheme(
    primary = Sun,
    onPrimary = Dusk,
    primaryContainer = Amber,
    onPrimaryContainer = Sand,
    secondary = Ember,
    onSecondary = Dusk,
    tertiary = Meadow,
    onTertiary = Dusk,
    background = Dusk,
    onBackground = Sand,
    surface = Sand,
    onSurface = Dusk,
    surfaceVariant = DuskSoft,
    onSurfaceVariant = SandDim,
    outline = Clay,
    outlineVariant = SlateText,
    error = Ember,
    onError = Dusk
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChikoColorScheme,
        typography = AppTypography,
        content = content
    )
}
