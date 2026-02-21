package com.example.flashrecall.ui.util

import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies blur effect only on Android 12 (S) and above. On older versions, it applies a fallback
 * alpha/dimming effect if provided.
 */
fun Modifier.conditionalBlur(radius: Dp): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (radius > 0.dp) {
            this.blur(radius)
        } else {
            this
        }
    } else {
        this // Fallback handled by alpha in CleanupScreen
    }
}
