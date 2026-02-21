package com.example.flashrecall.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// We implement strict Light Theme for the "Warm Minimalist" look,
// even if system is dark, unless we want to support a specific dark mode later.
// The reference images are all light.

private val LightColorScheme =
        lightColorScheme(
                primary = OrangeAccent,
                onPrimary = SurfaceCream,
                primaryContainer = OrangeLight,
                onPrimaryContainer = OrangeAccent,
                secondary = TextSecondary,
                onSecondary = SurfaceCream,
                background = CreamBackground,
                onBackground = TextPrimary,
                surface = CreamBackground, // Use Cream as default surface to avoid stark white
                onSurface = TextPrimary,
                surfaceVariant = SurfaceCream, // Cards are white on cream
                onSurfaceVariant = TextSecondary,
        )

@Composable
fun FlashRecallTheme(
        darkTheme: Boolean = isSystemInDarkTheme(),
        // Dynamic color is available on Android 12+
        // We default to FALSE to enforce our strict design system colors
        dynamicColor: Boolean = false,
        content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    // If you strictly want light mode, ignore darkTheme param for now.
    // Or implement a dark version of Cream/Orange later.

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb() // Match background
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
