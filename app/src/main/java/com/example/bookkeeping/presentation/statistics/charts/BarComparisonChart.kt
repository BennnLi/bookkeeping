package com.example.bookkeeping.presentation.statistics.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

/**
 * 柱状图对比组件
 */
@Composable
fun BarComparisonChart(
    data: List<BarData>,
    modifier: Modifier = Modifier,
    barColor: Color = Color.Blue,
    spacing: Float = 8f
) {
    if (data.isEmpty()) return

    Canvas(
        modifier = modifier
    ) {
        val maxValue = data.maxOf { it.value }
        if (maxValue == 0f) return@Canvas

        val width = size.width
        val height = size.height
        val padding = 16f

        val barWidth = (width - padding * 2 - spacing * (data.size - 1)) / data.size
        val yScale = (height - padding * 2) / maxValue

        data.forEachIndexed { index, barData ->
            val x = padding + index * (barWidth + spacing)
            val barHeight = barData.value * yScale
            val y = height - padding - barHeight

            drawRect(
                color = barData.color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )
        }
    }
}

/**
 * 柱状图数据
 */
data class BarData(
    val label: String,
    val value: Float,
    val color: Color
)
