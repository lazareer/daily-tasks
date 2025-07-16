package com.lazareer.ai.dailytasks.presentation

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.usecase.AddTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.DeleteTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.EditTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.GetTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.*

class TaskBoardViewModel(
    private val addTaskUseCase: AddTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val editTaskUseCase: EditTaskUseCase,
    private val getTasksUseCase: GetTasksUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(TaskBoardState())
    val state = _state.asStateFlow()

    // We need to keep track of the currently displayed week/date range
    private var currentViewStartDate: LocalDate
    private var currentViewEndDate: LocalDate

    init {
        // Default to the current week on initial load
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val dayOfWeek = today.dayOfWeek
        // Calculate Monday of the current week (assuming week starts on Monday)
        currentViewStartDate = today.minus(dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        currentViewEndDate = currentViewStartDate.plus(6, DateTimeUnit.DAY)

        loadTasksForCurrentRange()
    }

    private fun loadTasksForCurrentRange() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getTasksUseCase(currentViewStartDate, currentViewEndDate)
                .onSuccess { tasksMap ->
                    _state.update { it.copy(isLoading = false, groupedTasks = tasksMap) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message ?: "Unknown error") }
                }
        }
    }

    // Public function to be called by the UI to refresh data
    fun refreshTasks() {
        loadTasksForCurrentRange()
    }

    // Example functions for UI to navigate between weeks
    fun loadNextWeek() {
        currentViewStartDate = currentViewStartDate.plus(1, DateTimeUnit.WEEK)
        currentViewEndDate = currentViewEndDate.plus(1, DateTimeUnit.WEEK)
        loadTasksForCurrentRange()
    }

    fun loadPreviousWeek() {
        currentViewStartDate = currentViewStartDate.minus(1, DateTimeUnit.WEEK)
        currentViewEndDate = currentViewEndDate.minus(1, DateTimeUnit.WEEK)
        loadTasksForCurrentRange()
    }

    fun onTaskAction(task: Task, action: TaskAction, contextDate: LocalDate) {
        when (action) {
            TaskAction.MARK_COMPLETED -> updateStatus(task, TaskStatus.COMPLETED, contextDate)
            TaskAction.MARK_ABANDONED -> updateStatus(task, TaskStatus.ABANDONED, contextDate)
            TaskAction.RESTORE -> updateStatus(task, TaskStatus.IN_PROGRESS, contextDate)
            TaskAction.EDIT -> { requestTaskEdit(task) }
            TaskAction.DELETE -> deleteTask(task.id)
        }
    }

    private fun updateStatus(task: Task, newStatus: TaskStatus, contextDate: LocalDate) {
        viewModelScope.launch {
            updateTaskStatusUseCase(task, newStatus, contextDate)
                .onSuccess { loadTasksForCurrentRange() }
                .onFailure { /* error handling */ }
        }
    }

    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
                .onSuccess {
                    // On successful deletion, refresh the task board
                    loadTasksForCurrentRange()
                }
                .onFailure { error ->
                    _state.update { it.copy(error = error.message ?: "Failed to delete task") }
                }
        }
    }

    fun requestTaskCreation() {
        _state.update { it.copy(isEditorDialogVisible = true, taskInEditor = null) }
    }

    fun requestTaskEdit(task: Task) {
        _state.update { it.copy(isEditorDialogVisible = true, taskInEditor = task) }
    }

    fun cancelEditing() {
        _state.update { it.copy(isEditorDialogVisible = false) }
    }

    fun confirmSaveTask(task: Task) {
        viewModelScope.launch {
            val result = if (_state.value.taskInEditor == null) {
                // ADD MODE
                addTaskUseCase(task.title, task.description, task.priority, task.startDate)
            } else {
                // EDIT MODE
                editTaskUseCase(task)
            }

            result.onSuccess {
                _state.update { it.copy(isEditorDialogVisible = false) }
                loadTasksForCurrentRange()
            }.onFailure { error ->
                _state.update { it.copy(isEditorDialogVisible = false, error = error.message ?: "Save failed") }
            }
        }
    }
}