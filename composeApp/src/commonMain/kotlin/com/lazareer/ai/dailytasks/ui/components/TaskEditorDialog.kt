package com.lazareer.ai.dailytasks.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorDialog(
    taskToEdit: Task? = null,
    onDismiss: () -> Unit,
    onConfirm: (Task) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(1) } // Default to medium priority
    // For simplicity, we'll default the start date to today. A date picker is a future improvement.
    var startDate by remember { mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault())) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(taskToEdit) {
        if (taskToEdit != null) {
            title = taskToEdit.title
            description = taskToEdit.description ?: ""
            priority = taskToEdit.priority
            startDate = taskToEdit.startDate
        } else {
            title = ""
            description = ""
            priority = 1
            startDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        )
        // THIS IS THE KEY CHANGE: Using the official DatePickerDialog composable
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            startDate = Instant.fromEpochMilliseconds(millis)
                                .toLocalDateTime(TimeZone.UTC).date
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            // The content of the dialog is just the DatePicker
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (taskToEdit == null) "Add New Task" else "Edit Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    isError = title.isBlank(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") }
                )
                Text("Priority", style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (0..2).forEach { prio ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = priority == prio,
                                onClick = { priority = prio }
                            )
                            Text(
                                text = when (prio) {
                                    0 -> "Low"
                                    1 -> "Med"
                                    else -> "High"
                                }
                            )
                        }
                    }
                }
                // Button to show the date picker
                Spacer(modifier = Modifier.height(8.dp))
                Text("Start Date", style = MaterialTheme.typography.labelMedium)
                Button(onClick = { showDatePicker = true }) {
                    Text(startDate.toString())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val confirmedTask = taskToEdit?.copy( // If editing, create a copy
                        title = title,
                        description = description.ifBlank { null },
                        priority = priority,
                        startDate = startDate
                    )
                        ?: Task( // If adding, create a new object (ID and status will be set by backend)
                            id = "new", // Placeholder ID
                            title = title,
                            description = description.ifBlank { null },
                            priority = priority,
                            startDate = startDate,
                            status = TaskStatus.IN_PROGRESS,
                            endDate = null
                        )
                    onConfirm(confirmedTask)
                },
                enabled = title.isNotBlank()
            ) {
                Text(if (taskToEdit == null) "Add" else "Safe Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}