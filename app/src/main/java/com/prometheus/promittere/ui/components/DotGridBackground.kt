package com.prometheus.promittere.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.prometheus.promittere.ui.theme.PromittereTokens
import kotlin.random.Random

@Composable
fun DotGridBackground() {
    val dotColor = MaterialTheme.colorScheme.onBackground.copy(alpha = PromittereTokens.GridDotAlpha)
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Step 1: Subtle Noise Texture (Emil Logic for "Physical" feel)
        // We simulate noise by drawing millions of tiny points or a shader, 
        // but for simplicity and performance, we'll draw a sparse random grain.
        val random = Random(42)
        for (i in 0..1500) {
            drawCircle(
                color = Color.Black.copy(alpha = 0.02f),
                radius = 1f,
                center = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
            )
        }

        // Step 2: Solum Grid dots
        val spacing = PromittereTokens.GridDotSpacing.toPx()
        val columns = (size.width / spacing).toInt()
        val rows = (size.height / spacing).toInt()
        
        for (i in 0..columns) {
            for (j in 0..rows) {
                drawCircle(
                    color = dotColor,
                    radius = PromittereTokens.GridDotRadius,
                    center = Offset(i * spacing, j * spacing)
                )
            }
        }
    }
}
