package com.lazycoder.expensemonitor.ui.screens.budget.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed

/** A dome-shaped (top-half) semicircle gauge — same `drawArc`-based custom-charting
 * approach as Phase 5's ExpenseBreakdownChart donut, just a half circle instead of a
 * full one. Draws only the arc itself; the caller composes center/end-label text
 * around it, same split as the Reports charts. */
@Composable
fun BudgetGaugeArc(fraction: Float, isOverBudget: Boolean, modifier: Modifier = Modifier) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val fillColor = if (isOverBudget) ExpenseRed else MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f)
    ) {
        val strokeWidth = 20.dp.toPx()
        val diameter = size.width - strokeWidth
        val topLeft = Offset(strokeWidth / 2f, size.height - diameter / 2f - strokeWidth / 2f)
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = trackColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        val clampedFraction = fraction.coerceIn(0f, 1f)
        if (clampedFraction > 0f) {
            drawArc(
                color = fillColor,
                startAngle = 180f,
                sweepAngle = 180f * clampedFraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}
