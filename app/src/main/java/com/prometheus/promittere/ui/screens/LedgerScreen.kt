package com.prometheus.promittere.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.prometheus.promittere.logic.HeatmapLogic
import com.prometheus.promittere.model.Task
import com.prometheus.promittere.ui.components.*
import com.prometheus.promittere.ui.theme.PromittereTokens
import com.prometheus.promittere.viewmodel.MainViewModel
import com.prometheus.promittere.viewmodel.ParentCompletionPolicy
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun LedgerScreen(navController: NavController, factory: ViewModelProvider.Factory) {
    val mainViewModel: MainViewModel = viewModel(factory = factory)
    val tasks by mainViewModel.tasks.collectAsStateWithLifecycle()
    val history by mainViewModel.history.collectAsStateWithLifecycle()
    
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var selectedHeatmapDate by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedHeatmapCount by rememberSaveable { mutableStateOf(0) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PromittereTokens.SpacingMedium)
                    .padding(PromittereTokens.SpacingSmall)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[settings]",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { showSettings = true }
                    )
                }
                Spacer(modifier = Modifier.height(PromittereTokens.SpacingSmall))

                PulseHeatmap(
                    history = history,
                    onDateOpen = { date, count ->
                        selectedHeatmapDate = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        selectedHeatmapCount = count
                    }
                )
            }
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(PromittereTokens.SpacingMedium)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task, 
                        onStatusToggle = { mainViewModel.toggleTask(it) },
                        onNavigateToInspector = { 
                            android.util.Log.d("PromittereRouter", "Routing triggered for task: ${it}")
                            navController.navigate("inspector/${it}") 
                        }
                    )
                }
                
                item {
                    InlineTaskInput(onAdd = { mainViewModel.addTask(it) })
                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(PromittereTokens.SpacingMedium))
        }

        if (showSettings) {
            SettingsDialog(
                currentPolicy = mainViewModel.parentCompletionPolicy,
                onPolicySelected = { mainViewModel.setParentCompletionPolicy(it) },
                onClose = { showSettings = false }
            )
        }

        if (selectedHeatmapDate != null) {
            val selectedDate = LocalDate.parse(selectedHeatmapDate)
            HeatmapDayDialog(
                date = selectedDate,
                count = selectedHeatmapCount,
                todayTasks = if (selectedDate == LocalDate.now()) tasks else emptyList(),
                onClose = { selectedHeatmapDate = null }
            )
        }
    }
}

@Composable
private fun SettingsDialog(
    currentPolicy: ParentCompletionPolicy,
    onPolicySelected: (ParentCompletionPolicy) -> Unit,
    onClose: () -> Unit
) {
    val dashedEffect = remember { PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f) }
    
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface

    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = Modifier.fillMaxWidth().drawBehind {
                drawRect(
                    color = outlineColor,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = dashedEffect
                    )
                )
            },
            color = surfaceColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PromittereTokens.SpacingMedium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "system_settings", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "[x]",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClose)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "parent completion policy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                ParentModeSelector(
                    policy = currentPolicy,
                    onPolicySelected = onPolicySelected
                )
                Spacer(modifier = Modifier.height(PromittereTokens.SpacingMedium))
                Text(
                    text = "[close]",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClose)
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun HeatmapDayDialog(
    date: LocalDate,
    count: Int,
    todayTasks: List<Task>,
    onClose: () -> Unit
) {
    val formattedDate = date.format(DateTimeFormatter.ofPattern("eee, dd mmm yyyy")).lowercase()
    val statusLabel = if (count > 0) "complete" else "incomplete"
    val flattenedTodayTasks = remember(todayTasks) { HeatmapLogic.flattenTasks(todayTasks) }
    val todayCompleted = flattenedTodayTasks.count { it.isCompleted }
    val todayTotal = flattenedTodayTasks.size
    val pendingToday = flattenedTodayTasks.filterNot { it.isCompleted }.take(6)

    val dashedEffect = remember { PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f) }

    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface

    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = Modifier.fillMaxWidth().drawBehind {
                drawRect(
                    color = outlineColor,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = dashedEffect
                    )
                )
            },
            color = surfaceColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PromittereTokens.SpacingMedium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "day_detail", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "[x]",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClose)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "heatmap status: $statusLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "completion score: $count",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                if (todayTotal > 0) {
                    Text(
                        text = "today tasks: $todayCompleted/$todayTotal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    if (pendingToday.isNotEmpty()) {
                        Text(
                            text = "pending:",
                            style = MaterialTheme.typography.labelSmall,
                            color = PromittereTokens.DarkMuted,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        pendingToday.forEach { task ->
                            Text(
                                text = "- [ ] ${task.title.lowercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
                Text(
                    text = "[close]",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClose)
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }
        }
    }
}
