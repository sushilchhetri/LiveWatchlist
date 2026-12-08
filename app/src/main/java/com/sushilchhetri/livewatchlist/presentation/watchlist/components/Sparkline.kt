package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList

@Composable
fun Sparkline(
    points: ImmutableList<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: androidx.compose.ui.unit.Dp = 1.8.dp,
    fillAlpha: Float = 0.28f,
) {
    Spacer(
        modifier.drawWithCache {
            val strokePx = strokeWidth.toPx()
            val dotRadius = strokePx * 1.6f
            val padding = dotRadius * 2
            val line = buildLinePath(points, size, padding)
            val fill = Path().apply {
                addPath(line)
                lineTo(size.width - padding, size.height)
                lineTo(0f, size.height)
                close()
            }
            val fillBrush = Brush.verticalGradient(
                listOf(color.copy(alpha = fillAlpha), Color.Transparent),
            )
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val end = points.lastOrNull()?.let { endPoint(points.size, it, size, padding) }

            onDrawBehind {
                if (points.size < 2) return@onDrawBehind
                drawPath(fill, brush = fillBrush)
                drawPath(line, color = color, style = stroke)
                if (end != null) {
                    drawCircle(color = color.copy(alpha = 0.25f), radius = dotRadius * 2, center = end)
                    drawCircle(color = color, radius = dotRadius, center = end)
                }
            }
        },
    )
}

private fun yFor(value: Float, size: Size, padding: Float): Float =
    padding + (1f - value) * (size.height - padding * 2)

private fun endPoint(count: Int, value: Float, size: Size, padding: Float) =
    Offset(x = size.width - padding, y = yFor(value, size, padding)).takeIf { count >= 2 }

private fun buildLinePath(points: List<Float>, size: Size, padding: Float): Path {
    val path = Path()
    if (points.size < 2) return path
    val stepX = (size.width - padding) / (points.size - 1)

    path.moveTo(0f, yFor(points.first(), size, padding))
    for (index in 1 until points.size) {
        val previousX = (index - 1) * stepX
        val previousY = yFor(points[index - 1], size, padding)
        val x = index * stepX
        val y = yFor(points[index], size, padding)
        val midX = (previousX + x) / 2f
        path.cubicTo(midX, previousY, midX, y, x, y) // smooth, monotone-looking curve
    }
    return path
}
