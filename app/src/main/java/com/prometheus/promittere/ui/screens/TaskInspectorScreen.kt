package com.prometheus.promittere.ui.screens

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.prometheus.promittere.data.TaskStatus
import com.prometheus.promittere.ui.theme.PromittereTokens
import com.prometheus.promittere.viewmodel.MainViewModel
import com.prometheus.promittere.model.Task
import kotlinx.coroutines.flow.collect

@Composable
fun TaskInspectorScreen(
    navController: NavController,
    factory: ViewModelProvider.Factory,
    taskId: String?
) {
    val viewModel: MainViewModel = viewModel(factory = factory)
    var targetTask by remember { mutableStateOf(findTaskDeeply(viewModel.tasks.value, taskId)) }
    
    LaunchedEffect(viewModel.tasks) {
        viewModel.tasks.collect {
            targetTask = findTaskDeeply(it, taskId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(PromittereTokens.SpacingMedium)
    ) {
        // --- HEADER ---
        val dashedEffect = remember { PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f) }
        val edgeColor = MaterialTheme.colorScheme.outline
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "[inspector]", style = MaterialTheme.typography.labelSmall)
            Text(
                text = "[close]",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { navController.popBackStack() }
                )
            )
        }
        
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
            drawLine(
                color = MaterialTheme.colorScheme.outline,
                start = Offset(0f, 0f),
                end = Offset(this.size.width, 0f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
        }

        Spacer(modifier = Modifier.height(PromittereTokens.SpacingLarge))

        if (targetTask != null) {
            val task = targetTask!!
            Text(
                text = task.title.lowercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = "id: ${task.id.take(8)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(PromittereTokens.SpacingLarge))

            Text(
                text = "state taxonomy", 
                style = MaterialTheme.typography.labelSmall, 
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Column(modifier = Modifier.fillMaxWidth()) {
                TaskStatus.values().forEach { status ->
                    StatusSelector(
                        status = status,
                        isSelected = task.status == status,
                        onClick = { viewModel.updateTaskStatus(task.id, status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(PromittereTokens.SpacingLarge))

            Text(
                text = "applied tags // tbd", 
                style = MaterialTheme.typography.labelSmall, 
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SolumTag(name = "sys_core", color = MaterialTheme.colorScheme.primaryContainer)
                SolumTag(name = "priority_a", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            Text(text = "err_task_not_found", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

fun findTaskDeeply(tasks: List<com.prometheus.promittere.model.Task>, id: String?): com.prometheus.promittere.model.Task? {
    if (id == null) return null
    for (t in tasks) {
        if (t.id == id) return t
        val found = findTaskDeeply(t.subTasks, id)
        if (found != null) return found
    }
    return null
}

@Composable
fun StatusSelector(
    status: TaskStatus,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PromittereTokens.ActiveScale else 1.0f,
        animationSpec = spring(
            dampingRatio = PromittereTokens.SpringDamping, 
            stiffness = PromittereTokens.SpringStiffness
        ),
        label = "status_scale"
    )

    val currentStatusColor = when {
        isSelected && status == TaskStatus.InProgress -> MaterialTheme.colorScheme.primaryContainer
        isSelected && status == TaskStatus.Blocked -> MaterialTheme.colorScheme.error
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.secondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "[${status.name.lowercase()}]",
            style = MaterialTheme.typography.labelSmall,
            color = currentStatusColor
        )
        
        if (isSelected) {
            Text(
                text = "•",
                style = MaterialTheme.typography.labelSmall,
                color = currentStatusColor
            )
        }
    }
    
    val dividerColor = MaterialTheme.colorScheme.outline
    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = dividerColor,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        )
    }
}

@Composable
fun SolumTag(name: String, color: Color) {
    Text(
        text = "■ $name",
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier.padding(end = 8.dp)
    )
}
