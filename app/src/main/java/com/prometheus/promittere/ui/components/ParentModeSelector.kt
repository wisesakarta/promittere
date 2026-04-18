package com.prometheus.promittere.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prometheus.promittere.viewmodel.ParentCompletionPolicy

@Composable
fun ParentModeSelector(
    policy: ParentCompletionPolicy,
    onPolicySelected: (ParentCompletionPolicy) -> Unit
) {
    val activeBackground = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ParentModeChip(
            label = "MANUAL",
            selected = policy == ParentCompletionPolicy.MANUAL_ONLY,
            activeBackground = activeBackground,
            onClick = { onPolicySelected(ParentCompletionPolicy.MANUAL_ONLY) }
        )
        ParentModeChip(
            label = "AUTO",
            selected = policy == ParentCompletionPolicy.AUTO_COMPLETE_ALL_CHILDREN,
            activeBackground = activeBackground,
            onClick = { onPolicySelected(ParentCompletionPolicy.AUTO_COMPLETE_ALL_CHILDREN) }
        )
    }
}

@Composable
private fun ParentModeChip(
    label: String,
    selected: Boolean,
    activeBackground: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Text(
        text = if (selected) "[x] $label" else "[ ] $label",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .background(if (selected) activeBackground else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    )
}
