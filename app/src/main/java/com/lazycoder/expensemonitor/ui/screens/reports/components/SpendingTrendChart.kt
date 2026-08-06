package com.lazycoder.expensemonitor.ui.screens.reports.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.screens.reports.TrendBucket

/** Custom Canvas bar chart — no charting library dependency. Bucket unit (day/month) is
 * decided by the caller via TrendBucket's already-formatted label; this only scales bar
 * heights against the tallest bucket in the period. Tapping a bar reports its index back
 * via onBucketClick, reusing the same left-edge math the draw loop already computes. */
@Composable
fun SpendingTrendChart(
    buckets: List<TrendBucket>,
    modifier: Modifier = Modifier,
    onBucketClick: (Int) -> Unit = {}
) {
    val maxAmount = buckets.maxOfOrNull { it.amount } ?: 0.0
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .pointerInput(buckets) {
                    if (buckets.isEmpty()) return@pointerInput
                    detectTapGestures { offset ->
                        val barCount = buckets.size
                        val spacing = size.width / barCount * 0.25f
                        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
                        val slot = barWidth + spacing
                        val index = (offset.x / slot).toInt().coerceIn(0, barCount - 1)
                        onBucketClick(index)
                    }
                }
        ) {
            if (buckets.isEmpty()) return@Canvas
            val barCount = buckets.size
            val spacing = size.width / barCount * 0.25f
            val barWidth = (size.width - spacing * (barCount - 1)) / barCount
            val cornerRadius = CornerRadius(4.dp.toPx())

            buckets.forEachIndexed { index, bucket ->
                val left = index * (barWidth + spacing)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = cornerRadius
                )
                val fraction = if (maxAmount > 0) (bucket.amount / maxAmount).toFloat() else 0f
                val barHeight = size.height * fraction
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = cornerRadius
                    )
                }
            }
        }
        // Per-bar labels only fit cleanly for Week (7) / Year (12) bucket counts — a
        // Month view's 28-31 daily bars would overlap into an unreadable smear.
        if (buckets.isNotEmpty() && buckets.size <= 12) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                buckets.forEach { bucket ->
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
