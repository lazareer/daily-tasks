package com.lazareer.ai.dailytasks.presentation

import com.benasher44.uuid.uuid4
import com.lazareer.ai.dailytasks.domain.error.TaskError
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.usecase.AddTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.DeleteTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.EditTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.GetTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.SyncTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.error_network
import daily_tasks_ai.composeapp.generated.resources.error_task_add
import daily_tasks_ai.composeapp.generated.resources.error_task_delete
import daily_tasks_ai.composeapp.generated.resources.error_task_update
import daily_tasks_ai.composeapp.generated.resources.task_add_success
import daily_tasks_ai.composeapp.generated.resources.task_delete_success
import daily_tasks_ai.composeapp.generated.resources.task_update_success
import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.jetbrains.compose.resources.StringResource

class TaskBoardViewModel(
    private val addTaskUseCase: AddTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val editTaskUseCase: EditTaskUseCase,
    private val getTasksUseCase: GetTasksUseCase,
    private val syncTasksUseCase: SyncTasksUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(TaskBoardState())
    val state = _state.asStateFlow()

    private val allTasks = MutableStateFlow<List<Task>>(emptyList())
    private val visibleDateRange = MutableStateFlow(calculateCurrentWeekRange())

    init {
        observeAllTasks()
        syncTasks()
    }

    private fun observeAllTasks() {
        viewModelScope.launch {
            getTasksUseCase().combine(visibleDateRange) { tasks, dateRange ->
                val (startDate, endDate) = dateRange
                val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
                val dailyTasksMap = mutableMapOf<LocalDate, List<Task>>()
                var currentDate = startDate

                while (currentDate <= endDate) {
                    val activeTasksForDay = tasks.filter { task ->
                        isTaskVisibleOnDate(task, currentDate, today)
                    }
                    val sortedTasks = activeTasksForDay.sortedWith(
                        compareBy<Task> { it.status.isTerminal() }
                            .thenByDescending { it.priority }
                    )
                    dailyTasksMap[currentDate] = sortedTasks
                    currentDate = currentDate.plus(1, kotlinx.datetime.DateTimeUnit.DAY)
                }
                dailyTasksMap
            }.collect { groupedTasks ->
                _state.update { it.copy(groupedTasks = groupedTasks, isLoading = false) }
            }
        }
    }

    fun syncTasks() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            syncTasksUseCase.invoke()
                .onFailure { error ->
                    // isLoading will be set to false in `observeTasks` after receiving data,
                    // but we also need to set it in case of a synchronization error.
                    _state.update { it.copy(isLoading = false) }
                    showErrorMessage(error, Res.string.error_network)
                }
        }
    }

    private fun showErrorMessage(error: Throwable, fallbackResource: StringResource) {
        val messageResource = (error as? TaskError)?.toStringResource() ?: fallbackResource
        showMessage(messageResource)
    }

    private fun isTaskVisibleOnDate(task: Task, date: LocalDate, today: LocalDate): Boolean {
        // A task is not visible before its start date.
        if (date < task.startDate) {
            return false
        }

        return when (task.status) {
            TaskStatus.IN_PROGRESS -> {
                val isFutureTask = task.startDate > today
                if (isFutureTask) {
                    // A future task is only visible on its start date.
                    date == task.startDate
                } else {
                    // A past or current task is visible up to and including today.
                    date <= today
                }
            }

            TaskStatus.COMPLETED,
            TaskStatus.ABANDONED -> {
                // A terminal task is only visible within its historical active range.
                task.endDate != null && date <= task.endDate
            }
        }
    }

    // Example functions for UI to navigate between weeks
    fun loadNextWeek() {
        val (currentStart, _) = visibleDateRange.value
        val nextWeekStart = currentStart.plus(1, kotlinx.datetime.DateTimeUnit.WEEK)
        visibleDateRange.value =
            nextWeekStart to nextWeekStart.plus(6, kotlinx.datetime.DateTimeUnit.DAY)
    }

    fun loadPreviousWeek() {
        val (currentStart, _) = visibleDateRange.value
        val previousWeekStart = currentStart.minus(1, kotlinx.datetime.DateTimeUnit.WEEK)
        visibleDateRange.value =
            previousWeekStart to previousWeekStart.plus(6, kotlinx.datetime.DateTimeUnit.DAY)
    }

    private fun calculateCurrentWeekRange(): Pair<LocalDate, LocalDate> {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val dayOfWeek = today.dayOfWeek
        val startDate = today.minus(dayOfWeek.isoDayNumber - 1, kotlinx.datetime.DateTimeUnit.DAY)
        val endDate = startDate.plus(6, kotlinx.datetime.DateTimeUnit.DAY)
        return startDate to endDate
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
                .onFailure { error ->
                    showErrorMessage(error = error, fallbackResource = Res.string.error_task_update)
                }
        }
    }

    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
                .onSuccess {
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