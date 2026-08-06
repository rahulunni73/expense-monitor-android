package com.lazycoder.expensemonitor.ui.screens.reports.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.icons.CategoryIcons
import com.lazycoder.expensemonitor.ui.screens.reports.BreakdownSlice
import kotlin.math.roundToInt

private val SlicePalette = listOf(
    Color(0xFF5C6BC0),
    Color(0xFFEF5350),
    Color(0xFFFFB74D),
    Color(0xFF66BB6A),
    Color(0xFF26C6DA),
    Color(0xFFAB47BC),
    Color(0xFF8D6E63),
    Color(0xFF78909C)
)

/** Custom Canvas donut (drawArc, no charting library) + a legend list below it — no
 * per-category custom colors exist in the data model, so slices cycle a small fixed
 * palette by category order. The arc itself isn't tappable (matching iOS), only the
 * legend rows are, via onCategoryClick. */
@Composable
fun ExpenseBreakdownChart(
    slices: List<BreakdownSlice>,
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit = {}
) {
    Column(modifier = modifier) {
        if (slices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No expenses in this period", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(8.dp)
        ) {
            val strokeWidth = 28.dp.toPx()
            val diameter = minOf(size.width, size.height) - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            var startAngle = -90f
            slices.forEachIndexed { index, slice ->
                val sweep = slice.fraction * 360f
                drawArc(
                    color = SlicePalette[index % SlicePalette.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }

        Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            slices.forEachIndexed { index, slice ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCategoryClick(slice.categoryName) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(SlicePalette[index % SlicePalette.size], CircleShape)
                    )
                    Icon(
                        CategoryIcons.iconFor(slice.icon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = slice.categoryName,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .weight(1f)
                    )
                    Text(
                        text = "${(slice.fraction * 100).roundToInt()}%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
