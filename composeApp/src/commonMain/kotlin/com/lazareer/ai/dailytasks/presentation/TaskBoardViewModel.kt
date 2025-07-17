package com.lazareer.ai.dailytasks.presentation

import com.benasher44.uuid.uuid4
import com.lazareer.ai.dailytasks.domain.error.TaskError
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.usecase.AddTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.DeleteTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.EditTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.GetTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.error_task_add
import daily_tasks_ai.composeapp.generated.resources.error_task_delete
import daily_tasks_ai.composeapp.generated.resources.error_task_update
import daily_tasks_ai.composeapp.generated.resources.error_tasks_load
import daily_tasks_ai.composeapp.generated.resources.task_add_success
import daily_tasks_ai.composeapp.generated.resources.task_delete_success
import daily_tasks_ai.composeapp.generated.resources.task_update_success
import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.jetbrains.compose.resources.StringResource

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

    private fun showErrorMessage(error: Throwable, fallbackResource: StringResource) {
        val messageResource = (error as? TaskError)?.toStringResource() ?: fallbackResource
        showMessage(messageResource)
    }

    private fun loadTasksForCurrentRange() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            getTasksUseCase(currentViewStartDate, currentViewEndDate)
                .onSuccess { tasksMap ->
                    _state.update { it.copy(isLoading = false, groupedTasks = tasksMap) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false) }
                    showMessage(Res.string.error_tasks_load)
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
            TaskAction.EDIT -> {
                requestTaskEdit(task)
            }

            TaskAction.DELETE -> deleteTask(task.id)
        }
    }

    private fun updateStatus(task: Task, newStatus: TaskStatus, contextDate: LocalDate) {
        viewModelScope.launch {
            updateTaskStatusUseCase(task, newStatus, contextDate)
                .onSuccess {
                    loadTasksForCurrentRange()
                    showMessage(Res.string.task_update_success)
                }
                .onFailure { error ->
                    showErrorMessage(error = error, fallbackResource = Res.string.error_task_update)
                }
        }
    }

    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
                .onSuccess {
                    // On successful deletion, refresh the task board
                    loadTasksForCurrentRange()
                    showMessage(Res.string.task_delete_success)
                }
                .onFailure { error ->
                    showErrorMessage(error = error, fallbackResource = Res.string.error_task_delete)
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
        val isEditing = _state.value.taskInEditor != null

        viewModelScope.launch {
            val result = if (isEditing) {
                // EDIT MODE
                editTaskUseCase(task)
            } else {
                // ADD MODE
                addTaskUseCase(task.title, task.description, task.priority, task.startDate)
            }

            handleSaveResult(result, isEditing)
        }
    }

    private fun handleSaveResult(result: Result<*>, isEditing: Boolean) {
        result.onSuccess {
            _state.update { it.copy(isEditorDialogVisible = false) }
            loadTasksForCurrentRange()

            val successMessage = if (isEditing) {
                Res.string.task_update_success
            } else {
                Res.string.task_add_success
            }
            showMessage(successMessage)

        }.onFailure { error ->
            _state.update { it.copy(isEditorDialogVisible = false) }

            val errorMessage = if (isEditing) {
                Res.string.error_task_update
            } else {
                Res.string.error_task_add
            }
            showErrorMessage(error, fallbackResource = errorMessage)
        }
    }

    fun onMessageShown(messageId: String) {
        _state.update { currentState ->
            val messages = currentState.userMessages.filterNot { it.id == messageId }
            currentState.copy(userMessages = messages)
        }
    }

    private fun showMessage(resource: StringResource) {
        val message = UserMessage(id = uuid4().toString(), message = resource)
        _state.update {
            it.copy(userMessages = it.userMessages + message)
        }
    }
}