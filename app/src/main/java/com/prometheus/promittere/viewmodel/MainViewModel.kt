package com.prometheus.promittere.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prometheus.promittere.data.DailyCompletionDao
import com.prometheus.promittere.data.DailyCompletionEntity
import com.prometheus.promittere.data.TaskDao
import com.prometheus.promittere.data.TaskEventDao
import com.prometheus.promittere.data.TaskEventEntity
import com.prometheus.promittere.data.TaskEntity
import com.prometheus.promittere.data.TaskStatus
import com.prometheus.promittere.data.TaskWithTags
import com.prometheus.promittere.logic.HeatmapLogic
import com.prometheus.promittere.model.Tag
import com.prometheus.promittere.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class ParentCompletionPolicy {
    MANUAL_ONLY,
    AUTO_COMPLETE_ALL_CHILDREN
}

class MainViewModel(
    private val taskDao: TaskDao,
    private val dailyCompletionDao: DailyCompletionDao,
    private val taskEventDao: TaskEventDao,
    initialParentCompletionPolicy: ParentCompletionPolicy,
    private val onParentCompletionPolicyChanged: (ParentCompletionPolicy) -> Unit
) : ViewModel() {
    private val _tasksState = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasksState.asStateFlow()

    private val _historyState = MutableStateFlow<List<DailyCompletionEntity>>(emptyList())
    val history: StateFlow<List<DailyCompletionEntity>> = _historyState.asStateFlow()

    private val _parentCompletionPolicy = mutableStateOf(initialParentCompletionPolicy)
    val parentCompletionPolicy: ParentCompletionPolicy get() = _parentCompletionPolicy.value

    val completedCount: Int get() = HeatmapLogic.flattenTasks(tasks.value).count { it.isCompleted }
    val totalCount: Int get() = HeatmapLogic.flattenTasks(tasks.value).size

    init {
        viewModelScope.launch {
            taskDao.getAllTasksWithTagsFlow().map { entities ->
                mapEntitiesToNestedTasks(entities)
            }.collect { nestedTasks ->
                _tasksState.value = nestedTasks
            }
        }

        viewModelScope.launch {
            dailyCompletionDao.getAllHistoryFlow().collect { historyEntities ->
                _historyState.value = historyEntities
            }
        }
        
        viewModelScope.launch {
            val entities = taskDao.getAllTasksWithTagsFlow().first()
            if (entities.isEmpty()) {
                seedData()
            }
        }
    }

    private fun mapEntitiesToNestedTasks(entitiesWithTags: List<TaskWithTags>): List<Task> {
        val rootTasks = entitiesWithTags.filter { it.task.parentId == null }.map { wrapper ->
            Task(
                id = wrapper.task.id,
                title = wrapper.task.title,
                status = wrapper.task.status,
                tags = wrapper.tags.map { Tag(it.id, it.name, it.colorCode) },
                subTasks = entitiesWithTags.filter { it.task.parentId == wrapper.task.id }.map { sub ->
                    Task(
                        id = sub.task.id, 
                        title = sub.task.title, 
                        status = sub.task.status,
                        tags = sub.tags.map { Tag(it.id, it.name, it.colorCode) }
                    )
                }
            )
        }
        return rootTasks
    }

    private suspend fun seedData() {
        val root = TaskEntity(title = "CS50x: WEEK 0 - SCRATCH")
        taskDao.insertTask(root)
        taskDao.insertTask(TaskEntity(title = "Nonton Lecture", parentId = root.id))
        taskDao.insertTask(TaskEntity(title = "Pset 0", parentId = root.id))
        taskDao.insertTask(TaskEntity(title = "SICPS: CHAPTER 1.1", status = TaskStatus.Completed))
        taskDao.insertTask(TaskEntity(title = "PROMITTERE: PULSE HEATMAP"))
        
        val today = LocalDate.now()
        for (i in 1..20) {
            if (i % 3 == 0) {
                val date = today.minusDays(i.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
                dailyCompletionDao.insertOrUpdate(DailyCompletionEntity(date, (1..5).random()))
            }
        }
    }

    fun toggleTask(taskId: String) {
        viewModelScope.launch {
            val allTasks = tasks.value
            val rootTask = allTasks.find { it.id == taskId }
            val parentOfSubTask = allTasks.find { parent -> parent.subTasks.any { it.id == taskId } }
            val currentTask = rootTask ?: parentOfSubTask?.subTasks?.find { it.id == taskId }

            if (currentTask == null) return@launch

            when (parentCompletionPolicy) {
                ParentCompletionPolicy.MANUAL_ONLY -> {
                    applyTaskCompletion(taskId = taskId, newStatus = !currentTask.isCompleted)
                }

                ParentCompletionPolicy.AUTO_COMPLETE_ALL_CHILDREN -> {
                    val parentTaskDirect = rootTask
                    if (parentTaskDirect != null && parentTaskDirect.subTasks.isNotEmpty()) {
                        val targetStatus = !parentTaskDirect.isCompleted

                        parentTaskDirect.subTasks.forEach { subTask ->
                            if (subTask.isCompleted != targetStatus) {
                                applyTaskCompletion(
                                    taskId = subTask.id,
                                    newStatus = targetStatus
                                )
                            }
                        }
                        if (parentTaskDirect.isCompleted != targetStatus) {
                            applyTaskCompletion(
                                taskId = parentTaskDirect.id,
                                newStatus = targetStatus
                            )
                        }
                    } else {
                        val newStatus = !currentTask.isCompleted
                        applyTaskCompletion(taskId = taskId, newStatus = newStatus)

                        val parentTask = parentOfSubTask
                        if (parentTask != null) {
                            val shouldParentBeCompleted = parentTask.subTasks.all { sub ->
                                if (sub.id == taskId) newStatus else sub.isCompleted
                            }
                            if (parentTask.isCompleted != shouldParentBeCompleted) {
                                applyTaskCompletion(
                                    taskId = parentTask.id,
                                    newStatus = shouldParentBeCompleted
                                )
                            }
                        }
                    }
                }
            }
            syncTodayCompletionLedger()
        }
    }

    private suspend fun applyTaskCompletion(taskId: String, newStatus: Boolean) {
        val targetStatus = if (newStatus) TaskStatus.Completed else TaskStatus.Backlog
        taskDao.updateTaskStatus(taskId, targetStatus)
        taskEventDao.insert(
            TaskEventEntity(
                taskId = taskId,
                eventType = "TOGGLE",
                metadata = "completed=$newStatus"
            )
        )
    }

    fun updateTaskStatus(taskId: String, status: TaskStatus) {
        viewModelScope.launch {
            taskDao.updateTaskStatus(taskId, status)
            taskEventDao.insert(
                TaskEventEntity(
                    taskId = taskId,
                    eventType = "STATUS_UPDATE",
                    metadata = "status=${status.name}"
                )
            )
            syncTodayCompletionLedger()
        }
    }

    private suspend fun syncTodayCompletionLedger() {
        val entities = taskDao.getAllTasksWithTagsFlow().first()
        val snapshotTasks = mapEntitiesToNestedTasks(entities)
        val flattenedTasks = HeatmapLogic.flattenTasks(snapshotTasks)
        val completedCount = flattenedTasks.count { it.isCompleted }
        
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        if (completedCount > 0) {
            dailyCompletionDao.insertOrUpdate(DailyCompletionEntity(todayStr, completedCount))
        } else {
            dailyCompletionDao.deleteByDate(todayStr)
        }
    }

    fun toggleParentCompletionPolicy() {
        val updatedPolicy = when (_parentCompletionPolicy.value) {
            ParentCompletionPolicy.MANUAL_ONLY -> ParentCompletionPolicy.AUTO_COMPLETE_ALL_CHILDREN
            ParentCompletionPolicy.AUTO_COMPLETE_ALL_CHILDREN -> ParentCompletionPolicy.MANUAL_ONLY
        }
        _parentCompletionPolicy.value = updatedPolicy
        onParentCompletionPolicyChanged(updatedPolicy)
    }

    fun setParentCompletionPolicy(policy: ParentCompletionPolicy) {
        if (_parentCompletionPolicy.value == policy) return
        _parentCompletionPolicy.value = policy
        onParentCompletionPolicyChanged(policy)
    }

    fun addTask(title: String, parentId: String? = null) {
        viewModelScope.launch {
            if (title.isNotBlank()) {
                val createdTask = TaskEntity(title = title, parentId = parentId)
                taskDao.insertTask(createdTask)
                taskEventDao.insert(
                    TaskEventEntity(
                        taskId = createdTask.id,
                        eventType = "CREATE",
                        metadata = if (parentId != null) "parentId=$parentId" else "root=true"
                    )
                )
                syncTodayCompletionLedger()
            }
        }
    }
}
