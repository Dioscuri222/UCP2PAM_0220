package com.example.ucp2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** Skema warna utama TernakKU yang konsisten di seluruh perangkat (non-dynamic). */
private val TernakColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = TextOnDark,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyDeep,
    secondary = NavyAccent,
    onSecondary = TextOnDark,
    background = IceBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    error = DangerRed,
    onError = TextOnDark
)

/**
 * Tema Compose utama aplikasi TernakKU.
 * Mematikan dynamic color agar identitas Classic Deep Blue tetap konsisten saat demo.
 */
@Composable
fun UCP2Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TernakColorScheme,
        typography = Typography,
        content = content
    )
}
