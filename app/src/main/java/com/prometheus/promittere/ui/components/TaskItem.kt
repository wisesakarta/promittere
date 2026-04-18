package com.prometheus.promittere.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.prometheus.promittere.model.Task
import com.prometheus.promittere.data.TaskStatus
import com.prometheus.promittere.ui.theme.PromittereTokens

@Composable
fun TaskItem(task: Task, onStatusToggle: (String) -> Unit, onNavigateToInspector: (String) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isExpanded by rememberSaveable(task.id) { mutableStateOf(true) }
    val subTaskCount = task.subTasks.size
    val subTaskCompletedCount = task.subTasks.count { it.isCompleted }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PromittereTokens.ActiveScale else 1f,
        animationSpec = spring(
            dampingRatio = PromittereTokens.SpringDamping, 
            stiffness = PromittereTokens.SpringStiffness
        ),
        label = "activeScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(vertical = PromittereTokens.SpacingSmall)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onNavigateToInspector(task.id) }
                )
        ) {
            val statusGlyph = when(task.status) {
                TaskStatus.Backlog -> "[ ]"
                TaskStatus.InProgress -> "[>]"
                TaskStatus.Blocked -> "[!]"
                TaskStatus.Completed -> "[x]"
            }
            val statusColor = if (task.status == TaskStatus.InProgress) MaterialTheme.colorScheme.primaryContainer else if (task.isCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onBackground
            
            Text(
                text = statusGlyph,
                style = MaterialTheme.typography.bodyLarge,
                color = statusColor,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onStatusToggle(task.id) }
                    )
                    .padding(vertical = PromittereTokens.SpacingSmall)
                    .padding(end = PromittereTokens.SpacingSmall)
            )
            
            Text(
                text = task.title.lowercase(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (task.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = PromittereTokens.SpacingSmall)
            )

            if (subTaskCount > 0) {
                Text(
                    text = "$subTaskCompletedCount/$subTaskCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = if (isExpanded) "▾" else "▸",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { isExpanded = !isExpanded }
                        )
                        .padding(horizontal = 4.dp)
                )
            }
        }
        
        if (task.subTasks.isNotEmpty() && isExpanded) {
            Column(modifier = Modifier.padding(start = PromittereTokens.SpacingLarge)) {
                task.subTasks.forEachIndexed { index, sub ->
                    val isLast = index == task.subTasks.size - 1
                    val subStatusGlyph = if (sub.isCompleted) "[x]" else "[ ]"
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onNavigateToInspector(sub.id) }
                            )
                    ) {
                        // --- Tree Connector Logic ---
                        val lineColor = MaterialTheme.colorScheme.outline
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(24.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 1.dp.toPx()
                                val verticalEnd = if (isLast) this.size.height / 2 else this.size.height
                                
                                // Vertical Line
                                drawLine(
                                    color = lineColor,
                                    start = androidx.compose.ui.geometry.Offset(this.size.width / 2, 0f),
                                    end = androidx.compose.ui.geometry.Offset(this.size.width / 2, verticalEnd),
                                    strokeWidth = strokeWidth
                                )
                                
                                // Horizontal Arm
                                drawLine(
                                    color = lineColor,
                                    start = androidx.compose.ui.geometry.Offset(this.size.width / 2, this.size.height / 2),
                                    end = androidx.compose.ui.geometry.Offset(this.size.width, this.size.height / 2),
                                    strokeWidth = strokeWidth
                                )
                            }
                        }

                        Text(
                            text = subStatusGlyph,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sub.isCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onStatusToggle(sub.id) }
                                )
                                .padding(end = 4.dp)
                        )
                        Text(
                            text = sub.title.lowercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sub.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
