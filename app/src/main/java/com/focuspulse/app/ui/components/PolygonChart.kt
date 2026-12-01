package com.focuspulse.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun PolygonChart(
    values: List<Float>,
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return
    val grid = MaterialTheme.colorScheme.surfaceVariant
    val line = MaterialTheme.colorScheme.primary
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(16.dp)
    ) {
        val n = values.size
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = min(cx, cy) * 0.85f
        val angleStep = (2 * PI / n).toFloat()
        val start = -PI.toFloat() / 2f

        for (ring in 1..3) {
            val r = radius * ring / 3f
            val path = Path()
            for (i in 0 until n) {
                val a = start + angleStep * i
                val x = cx + r * cos(a)
                val y = cy + r * sin(a)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, grid, style = Stroke(width = 2f))
        }

        val path = Path()
        for (i in 0 until n) {
            val v = values[i].coerceIn(0f, 1f)
            val a = start + angleStep * i
            val x = cx + radius * v * cos(a)
            val y = cy + radius * v * sin(a)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, fill)
        drawPath(path, line, style = Stroke(width = 4f))

        for (i in 0 until n) {
            val v = values[i].coerceIn(0f, 1f)
            val a = start + angleStep * i
            val x = cx + radius * v * cos(a)
            val y = cy + radius * v * sin(a)
            drawCircle(Color.White, radius = 5f, center = Offset(x, y))
        }
    }
}
