package com.lazareer.ai.dailytasks.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.button_add
import daily_tasks_ai.composeapp.generated.resources.label_add_new_task
import daily_tasks_ai.composeapp.generated.resources.button_cancel
import daily_tasks_ai.composeapp.generated.resources.label_description
import daily_tasks_ai.composeapp.generated.resources.label_edit_task
import daily_tasks_ai.composeapp.generated.resources.button_ok
import daily_tasks_ai.composeapp.generated.resources.label_priority_high
import daily_tasks_ai.composeapp.generated.resources.label_priority_low
import daily_tasks_ai.composeapp.generated.resources.label_priority_medium
import daily_tasks_ai.composeapp.generated.resources.button_save_changes
import daily_tasks_ai.composeapp.generated.resources.label_start_date
import daily_tasks_ai.composeapp.generated.resources.label_title
import daily_tasks_ai.composeapp.generated.resources.label_priority
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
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
                    Text(stringResource(Res.string.button_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(Res.string.button_cancel))
                }
            }
        ) {
            // The content of the dialog is just the DatePicker
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (taskToEdit == null) Res.string.label_add_new_task else Res.string.label_edit_task)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(Res.string.label_title)) },
                    isError = title.isBlank(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(Res.string.label_description)) }
                )
                Text(stringResource(Res.string.label_priority), style = MaterialTheme.typography.labelMedium)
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
                                text = stringResource(
                                    when (prio) {
                                        0 -> Res.string.label_priority_low
                                        1 -> Res.string.label_priority_medium
                                        else -> Res.string.label_priority_high
                                    }
                                )
                            )
                        }
                    }
                }
                // Button to show the date picker
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(Res.string.label_start_date), style = MaterialTheme.typography.labelMedium)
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
                            endDate = null,
                            lastModified = Clock.System.now().toString()
                        )
                    onConfirm(confirmedTask)
                },
                enabled = title.isNotBlank()
            ) {
                Text(stringResource(if (taskToEdit == null) Res.string.button_add else Res.string.button_save_changes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.button_cancel))
            }
        }
    )
}