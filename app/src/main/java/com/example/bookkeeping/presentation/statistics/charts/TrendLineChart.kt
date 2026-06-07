package com.example.bookkeeping.presentation.statistics.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * 趋势折线图组件
 */
@Composable
fun TrendLineChart(
    data: List<TrendData>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.Blue,
    showDots: Boolean = true,
    dotColor: Color = Color.Blue
) {
    if (data.isEmpty()) return

    Canvas(
        modifier = modifier
    ) {
        val maxValue = data.maxOf { it.value }
        val minValue = data.minOf { it.value }
        val range = maxValue - minValue

        val width = size.width
        val height = size.height
        val padding = 16f

        val xStep = (width - padding * 2) / (data.size - 1).coerceAtLeast(1)
        val yScale = if (range > 0) (height - padding * 2) / range else 0f

        val path = Path()

        data.forEachIndexed { index, trendData ->
            val x = padding + index * xStep
            val y = height - padding - (trendData.value - minValue) * yScale

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }

            if (showDots) {
                drawCircle(
                    color = dotColor,
                    radius = 6f,
                    center = Offset(x, y)
                )
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 4f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * 趋势数据
 */
data class TrendData(
    val label: String,
    val value: Float
)
