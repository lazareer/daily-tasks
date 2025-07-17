package com.lazareer.ai.dailytasks.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.presentation.TaskBoardViewModel
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.button_next
import daily_tasks_ai.composeapp.generated.resources.button_previous
import daily_tasks_ai.composeapp.generated.resources.label_error
import daily_tasks_ai.composeapp.generated.resources.label_task_board
import org.jetbrains.compose.resources.stringResource

@Composable
fun TaskBoardScreen(viewModel: TaskBoardViewModel) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    state.userMessages.firstOrNull()?.let { userMessage ->
        // We are in a @Composable context here, so we CAN call stringResource
        val messageText = stringResource(userMessage.message)

        // We launch an effect that is keyed to the message's unique ID.
        // This ensures the effect runs exactly once for each new message.
        LaunchedEffect(userMessage.id) {
            snackbarHostState.showSnackbar(message = messageText)
            viewModel.onMessageShown(userMessage.id)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { viewModel.loadPreviousWeek() }) {
                    Text(stringResource(Res.string.button_previous))
                }
                // We can add a title here, e.g., current month and year
                Text(stringResource(Res.string.label_task_board), style = MaterialTheme.typography.headlineSmall)
                Button(onClick = { viewModel.loadNextWeek() }) {
                    Text(stringResource(Res.string.button_next))
                }
            }
        },
        floatingActionButton = { // Add FloatingActionButton
            FloatingActionButton(onClick = { viewModel.requestTaskCreation() }) {
                Icon(Icons.Filled.Add, contentDescription = "Add new task")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }
//                state.error != null -> {
//                    Text(
//                        text = stringResource(Res.string.label_error, state.error!!),
//                        color = MaterialTheme.colorScheme.error
//                    )
//                }
                else -> {
                    // This is our main week view for desktop/tablet
                    val sortedDates = state.groupedTasks.keys.sorted()
                    LazyRow(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        items(items = sortedDates, key = { it.toString() }) { date ->
                            val tasksForDay = state.groupedTasks[date].orEmpty()
                            DayColumn(
                                date = date,
                                tasks = tasksForDay,
                                modifier = Modifier.fillParentMaxHeight().width(250.dp), // Fixed width for each day column
                                onTaskAction = viewModel::onTaskAction
                            )
                        }
                    }
                }
            }
        }
        if (state.isEditorDialogVisible) {
            TaskEditorDialog(
                taskToEdit = state.taskInEditor,
                onDismiss = { viewModel.cancelEditing() },
                onConfirm = { task->
                    viewModel.confirmSaveTask(task)
                }
            )
        }
    }
}