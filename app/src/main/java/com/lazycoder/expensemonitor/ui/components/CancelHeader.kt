package com.lazycoder.expensemonitor.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed

/** "Cancel" + a genuinely centered title (via Box alignment, not just Row spacing, so it
 * stays centered regardless of how wide the actions on the right are) + optional trailing
 * actions — the header style used across the EMI screens (Add Loan, Add Chit Fund, Loan
 * Detail, Chit Fund Detail) instead of a back-arrow TopAppBar. */
@Composable
fun CancelHeader(
    title: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        TextButton(onClick = onCancel,  modifier = Modifier.align(Alignment.CenterStart)) {
            Text("Cancel")
        }
        // Reserves clearance on both sides so a long title truncates with an ellipsis
        // instead of visually overlapping "Cancel" or the trailing action icons — the
        // 96.dp reserve comfortably covers this app's widest case (two 48dp IconButtons).
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 96.dp)
        )
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}
