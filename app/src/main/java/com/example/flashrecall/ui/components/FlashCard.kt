package com.example.flashrecall.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp

// Single source of truth for card corner radius
private val CardCornerRadius = 24.dp

@Composable
fun FlashCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
        val shape = RoundedCornerShape(CardCornerRadius)
        Surface(
                modifier = modifier.shadow(elevation = 8.dp, shape = shape, clip = false),
                shape = shape,
                color = com.example.flashrecall.ui.theme.SurfaceCream
        ) { Box(modifier = Modifier.fillMaxSize().clip(shape)) { content() } }
}
