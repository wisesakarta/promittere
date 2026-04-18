package com.prometheus.promittere.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "task_events")
data class TaskEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: String,
    val eventType: String,
    val metadata: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface TaskEventDao {
    @Insert
    suspend fun insert(event: TaskEventEntity)

    @Update
    suspend fun update(event: TaskEventEntity)

    @Query("SELECT * FROM task_events ORDER BY createdAt DESC")
    fun getAllEventsFlow(): Flow<List<TaskEventEntity>>
}

