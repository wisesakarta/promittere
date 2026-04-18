package com.prometheus.promittere.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class TaskStatus {
    Backlog,
    InProgress,
    Blocked,
    Completed
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val status: TaskStatus = TaskStatus.Backlog,
    val parentId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
