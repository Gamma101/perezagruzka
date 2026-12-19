package com.perezagruzka.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PerezagruzkaColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    primaryContainer = Mint,
    onPrimaryContainer = Ink,
    secondary = Forest,
    onSecondary = Color.White,
    secondaryContainer = Mint,
    onSecondaryContainer = Ink,
    background = Cream,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = Cream,
    onSurfaceVariant = MutedInk,
    surfaceContainer = Ivory,
    outline = MutedInk,
    outlineVariant = Border,
)

private val PerezagruzkaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PerezagruzkaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PerezagruzkaColors,
        typography = PerezagruzkaTypography,
        shapes = PerezagruzkaShapes,
        content = content,
    )
}
