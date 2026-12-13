package com.lazycoder.expensemonitor.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.domain.SpendingBar
import java.text.SimpleDateFormat
import java.util.Locale

/** Everyday spending by day or by month. Tapping or sliding over the bars picks one, and
 * the amount above describes it, so the bars need no labels of their own. */
@Composable
fun SpendingBarsCard(
    dayBars: List<SpendingBar>,
    daysInMonth: Int,
    monthBars: List<SpendingBar>,
    amountText: (Double) -> String,
    onOpenEntries: (bar: SpendingBar, isDay: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDay by rememberSaveable { mutableStateOf(true) }
    val bars = if (isDay) dayBars else monthBars
    // Starts on today or this month, also after midnight adds a bar.
    var selected by remember(isDay, bars.size) { mutableIntStateOf(bars.lastIndex) }
    val bar = bars.getOrNull(selected) ?: return

    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Everyday spending",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(modifier = Modifier.selectableGroup()) {
                    ModeButton("Day", selected = isDay, onClick = { isDay = true })
                    ModeButton("Month", selected = !isDay, onClick = { isDay = false })
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClickLabel = "Open entries") { onOpenEntries(bar, isDay) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(amountText(bar.amount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    bar.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SpendingBars(
                bars = bars,
                // The rest of the month keeps its place, so the bars don't change width every day.
                slots = if (isDay) maxOf(daysInMonth, bars.size) else bars.size,
                selected = selected,
                onSelect = { selected = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(140.dp)
                    .semantics { contentDescription = "Everyday spending. ${bar.label}, ${amountText(bar.amount)}" }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val monthName = SimpleDateFormat("MMM", Locale.US)
                AxisLabel(if (isDay) "1 ${monthName.format(bars.first().start)}" else monthName.format(bars.first().start))
                AxisLabel(if (isDay) "$daysInMonth ${monthName.format(bars.first().start)}" else monthName.format(bars.last().start))
            }
        }
    }
}

@Composable
private fun AxisLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) colors.primary.copy(alpha = 0.16f) else colors.surface.copy(alpha = 0f))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onSurface else colors.onSurfaceVariant
        )
    }
}

@Composable
private fun SpendingBars(
    bars: List<SpendingBar>,
    slots: Int,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val empty = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    val highest = bars.maxOf { it.amount }

    Canvas(
        modifier = modifier
            .pointerInput(bars.size, slots) {
                detectTapGestures { onSelect(slotAt(it.x, size.width, slots).coerceAtMost(bars.lastIndex)) }
            }
            .pointerInput(bars.size, slots) {
                detectHorizontalDragGestures { change, _ ->
                    onSelect(slotAt(change.position.x, size.width, slots).coerceAtMost(bars.lastIndex))
                }
            }
    ) {
        val slotWidth = size.width / slots
        val barWidth = minOf(slotWidth * 0.7f, 28.dp.toPx())
        val stub = 3.dp.toPx()
        val corner = CornerRadius(minOf(barWidth / 2, 6.dp.toPx()))

        repeat(slots) { index ->
            val amount = bars.getOrNull(index)?.amount ?: 0.0
            val height = if (amount > 0) maxOf(size.height * (amount / highest).toFloat(), stub) else stub
            drawRoundRect(
                color = when {
                    index == selected -> accent
                    amount > 0 -> accent.copy(alpha = 0.3f)
                    else -> empty
                },
                topLeft = Offset(slotWidth * index + (slotWidth - barWidth) / 2, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = corner
            )
        }
    }
}

private fun slotAt(x: Float, width: Int, slots: Int): Int = (x / width * slots).toInt().coerceIn(0, slots - 1)
