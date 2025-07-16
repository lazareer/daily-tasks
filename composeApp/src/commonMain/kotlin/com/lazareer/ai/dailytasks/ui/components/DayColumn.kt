package com.lazareer.ai.dailytasks.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.presentation.TaskAction
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Composable
fun DayColumn(
    date: LocalDate,
    tasks: List<Task>,
    onTaskAction: (Task, TaskAction, contextDate: LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxHeight().padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with day of the week and date
        Text(
            text = "${date.dayOfWeek.shortName()} ${date.dayOfMonth}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // List of tasks for the day
        LazyColumn(
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (tasks.isEmpty()) {
                item {
                    Text("Brak zadań", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                items(tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onAction = { action -> onTaskAction(task, action, date) }
                    )
                }
            }
        }
    }
}

private fun DayOfWeek.shortName(): String {
    return when (this) {
        DayOfWeek.MONDAY -> "Mon"
        DayOfWeek.TUESDAY -> "Tue"
        DayOfWeek.WEDNESDAY -> "Wed"
        DayOfWeek.THURSDAY -> "Thu"
        DayOfWeek.FRIDAY -> "Fri"
        DayOfWeek.SATURDAY -> "Sat"
        DayOfWeek.SUNDAY -> "Sun"
        else -> "" // Should not happen with standard DayOfWeek
    }
}