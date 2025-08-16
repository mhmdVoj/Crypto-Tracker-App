package com.mhmdvoj.cryptotrackerapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp


@Composable
fun SparklineChart(
    prices: List<Double>,
    modifier: Modifier = Modifier,
    lineColor: Color
) {
    if (prices.isEmpty()) return

    val minPrice = prices.minOrNull() ?: 0.0
    val maxPrice = prices.maxOrNull() ?: 1.0

    Canvas(modifier = modifier.height(40.dp)) {
        val width = size.width
        val height = size.height
        val path = Path()

        val xStep = width / (prices.size - 1)

        path.moveTo(
            0f,
            (height - (prices.first() - minPrice) / (maxPrice - minPrice) * height).toFloat()
        )

        prices.forEachIndexed { index, price ->
            val x = index * xStep
            val y = (height - (price - minPrice) / (maxPrice - minPrice) * height).toFloat()
            path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx())
        )
    }

}