package com.prometheus.promittere.model

import com.prometheus.promittere.data.TaskStatus
import java.util.UUID

data class Tag(
    val id: String,
    val name: String,
    val colorCode: String
)

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val status: TaskStatus = TaskStatus.Backlog,
    val tags: List<Tag> = emptyList(),
    val subTasks: List<Task> = emptyList(),
    val isExpanded: Boolean = false
) {
    val isCompleted: Boolean get() = status == TaskStatus.Completed
}
