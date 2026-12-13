package com.lazycoder.expensemonitor.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.domain.SpendingPace
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** Answers one question: is this month running higher than usual? */
@Composable
fun SpendingPaceCard(pace: SpendingPace, amountText: (Double) -> String, modifier: Modifier = Modifier) {
    val headline = headline(pace, amountText)
    val date = SimpleDateFormat("d MMMM", Locale.ENGLISH).format(Date())

    Card(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                "Everyday spending",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(headline, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "by $date",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            PaceChart(
                pace = pace,
                spentText = amountText(pace.spent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(150.dp)
                    .semantics { contentDescription = "Everyday spending: ${amountText(pace.spent)} so far. $headline." }
            )
            if (pace.usual.isNotEmpty()) {
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LegendItem("This month", MaterialTheme.colorScheme.primary, isDashed = false)
                    LegendItem(
                        "Your usual month",
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        isDashed = true
                    )
                }
            }
        }
    }
}

private fun headline(pace: SpendingPace, amountText: (Double) -> String): String {
    val above = pace.aboveUsual ?: return "${amountText(pace.spent)} so far"
    return when {
        pace.isAboutUsual -> "About the same as usual"
        above > 0 -> "${amountText(above)} more than usual"
        else -> "${amountText(abs(above))} less than usual"
    }
}

@Composable
private fun LegendItem(text: String, color: Color, isDashed: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.width(16.dp).height(3.dp)) {
            val y = size.height / 2
            drawLine(
                color = color,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = if (isDashed) 1.5.dp.toPx() else 3.dp.toPx(),
                pathEffect = if (isDashed) dashes() else null
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

private fun DrawScope.dashes() = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))

@Composable
private fun PaceChart(pace: SpendingPace, spentText: String, modifier: Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val axis = MaterialTheme.colorScheme.outlineVariant
    val strong = MaterialTheme.colorScheme.onSurface
    val textMeasurer = rememberTextMeasurer()
    val dayStyle = MaterialTheme.typography.labelSmall
    val amountStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)

    Canvas(modifier) {
        val amount = textMeasurer.measure(spentText, amountStyle)
        val todayText = textMeasurer.measure("Today", dayStyle)
        val dot = 5.dp.toPx()
        // Room above the highest point for the amount, and under the axis for the days.
        val top = amount.size.height + dot * 2
        val bottom = size.height - todayText.size.height - 6.dp.toPx()
        val highest = maxOf(pace.spent, pace.usual.lastOrNull() ?: 0.0).coerceAtLeast(1.0)

        fun x(day: Int) = dot + (size.width - dot * 2) * (day - 1) / (pace.daysInMonth - 1)
        fun point(day: Int, total: Double) = Offset(x(day), bottom - (bottom - top) * (total / highest).toFloat())
        fun line(totals: List<Double>) = Path().apply {
            totals.forEachIndexed { index, total ->
                val point = point(index + 1, total)
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        // Centred on x, but kept inside the chart.
        fun label(text: TextLayoutResult, color: Color, x: Float, y: Float) = drawText(
            text,
            color = color,
            topLeft = Offset((x - text.size.width / 2f).coerceIn(0f, size.width - text.size.width), y)
        )

        drawLine(axis, Offset(0f, bottom), Offset(size.width, bottom), strokeWidth = 1.dp.toPx())
        drawPath(line(pace.usual), muted, style = Stroke(1.5.dp.toPx(), pathEffect = dashes()))
        drawPath(line(pace.soFar), accent, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        val now = point(pace.today, pace.spent)
        drawCircle(accent, dot, now)
        label(amount, strong, now.x, now.y - dot * 1.6f - amount.size.height)

        val daysTop = bottom + 6.dp.toPx()
        label(todayText, muted, now.x, daysTop)
        // The first and last day give way when today's label would touch them.
        if (pace.today > 4) label(textMeasurer.measure("1", dayStyle), muted, x(1), daysTop)
        if (pace.today < pace.daysInMonth - 4) {
            label(textMeasurer.measure("${pace.daysInMonth}", dayStyle), muted, x(pace.daysInMonth), daysTop)
        }
    }
}
