package com.urbansetu.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val UrbanColorScheme = lightColorScheme(
    primary = UrbanNavy,
    onPrimary = UrbanCard,
    secondary = UrbanTeal,
    onSecondary = UrbanCard,
    tertiary = UrbanMint,
    onTertiary = UrbanCard,
    background = UrbanSurface,
    onBackground = UrbanTextPrimary,
    surface = UrbanCard,
    onSurface = UrbanTextPrimary,
    surfaceVariant = UrbanCardSubtle,
    onSurfaceVariant = UrbanTextSecondary,
    outline = UrbanBorder
)

@Composable
fun UrbanSetuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UrbanColorScheme,
        typography = UrbanTypography,
        content = content
    )
}
