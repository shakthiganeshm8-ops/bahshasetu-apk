package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * Subtle geometric Rangoli mandala pattern drawn on Compose Canvas to frame Indian cultural headers.
 */
@Composable
fun RangoliMandalaAccent(
    modifier: Modifier = Modifier,
    petalColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
    ringColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = minOf(size.width, size.height) * 0.44f
        if (radius <= 2f) return@Canvas

        drawCircle(
            color = ringColor,
            radius = radius,
            center = center,
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = petalColor,
            radius = radius * 0.72f,
            center = center,
            style = Stroke(width = 2f)
        )

        val petalCount = 12
        for (i in 0 until petalCount) {
            rotate(degrees = (360f / petalCount) * i, pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y - radius * 0.2f)
                    quadraticTo(
                        center.x + radius * 0.22f,
                        center.y - radius * 0.62f,
                        center.x,
                        center.y - radius * 0.94f
                    )
                    quadraticTo(
                        center.x - radius * 0.22f,
                        center.y - radius * 0.62f,
                        center.x,
                        center.y - radius * 0.2f
                    )
                }
                drawPath(path = path, color = petalColor, style = Stroke(width = 2.2f))
            }
        }
        drawCircle(color = ringColor, radius = radius * 0.14f, center = center)
    }
}

/**
 * Festive Indian marigold & mango-leaf Toran garland divider.
 */
@Composable
fun ToranGarlandDivider(
    modifier: Modifier = Modifier,
) {
    val marigold = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    val leaf = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
    val gold = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val scallopWidth = 36f
        val count = (size.width / scallopWidth).toInt().coerceAtLeast(4)
        val step = size.width / count
        for (i in 0 until count) {
            val startX = i * step
            val midX = startX + step / 2f
            val endX = startX + step
            val arch = Path().apply {
                moveTo(startX, 2f)
                quadraticTo(midX, size.height, endX, 2f)
            }
            drawPath(path = arch, color = leaf, style = Stroke(width = 2.5f))
            drawCircle(
                color = if (i % 2 == 0) marigold else gold,
                radius = 4.2f,
                center = Offset(midX, size.height * 0.55f)
            )
        }
    }
}
