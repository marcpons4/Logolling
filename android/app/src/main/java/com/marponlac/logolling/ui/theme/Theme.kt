package com.marponlac.logolling.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val coloresLogolling = darkColorScheme(
    primary = Primario,
    onPrimary = Texto,
    secondary = Secundario,
    onSecondary = Texto,
    tertiary = Acento,
    onTertiary = Fondo,
    background = Fondo,
    onBackground = Texto,
    surface = Fondo,
    onSurface = Texto,
    surfaceTint = Fondo,
    outline = Texto
)

@Composable
fun LogollingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = coloresLogolling,
        typography = Typography,
        content = content
    )
}
