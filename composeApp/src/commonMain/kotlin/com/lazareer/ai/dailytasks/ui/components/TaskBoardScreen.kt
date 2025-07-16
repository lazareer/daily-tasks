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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.presentation.TaskBoardViewModel

@Composable
fun TaskBoardScreen(viewModel: TaskBoardViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { viewModel.loadPreviousWeek() }) {
                    Text("Poprzedni")
                }
                // We can add a title here, e.g., current month and year
                Text("Task Board", style = MaterialTheme.typography.headlineSmall)
                Button(onClick = { viewModel.loadNextWeek() }) {
                    Text("Następny")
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
                state.error != null -> {
                    Text(
                        text = "Wystąpił błąd: ${state.error}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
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