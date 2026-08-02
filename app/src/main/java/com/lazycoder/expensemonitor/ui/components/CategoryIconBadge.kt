package com.lazycoder.expensemonitor.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.icons.CategoryIcons

/** A category icon inside a themed circular badge (secondaryContainer fill, tinted
 * glyph) — the "round icon with border" look already used by EmiItemRow/DebtRow, now
 * shared everywhere a bare category Icon was rendered without one. */
@Composable
fun CategoryIconBadge(icon: String, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier.size(size)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                CategoryIcons.iconFor(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
