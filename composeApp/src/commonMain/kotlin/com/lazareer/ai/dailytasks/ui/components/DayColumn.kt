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
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.empty
import daily_tasks_ai.composeapp.generated.resources.label_friday
import daily_tasks_ai.composeapp.generated.resources.label_monday
import daily_tasks_ai.composeapp.generated.resources.label_no_tasks
import daily_tasks_ai.composeapp.generated.resources.label_saturday
import daily_tasks_ai.composeapp.generated.resources.label_sunday
import daily_tasks_ai.composeapp.generated.resources.label_thursday
import daily_tasks_ai.composeapp.generated.resources.label_tuesday
import daily_tasks_ai.composeapp.generated.resources.label_wednesday
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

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
                    Text(stringResource(Res.string.label_no_tasks), style = MaterialTheme.typography.bodySmall)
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

@Composable
private fun DayOfWeek.shortName(): String {
    return stringResource(when (this) {
        DayOfWeek.MONDAY -> Res.string.label_monday
        DayOfWeek.TUESDAY -> Res.string.label_tuesday
        DayOfWeek.WEDNESDAY -> Res.string.label_wednesday
        DayOfWeek.THURSDAY -> Res.string.label_thursday
        DayOfWeek.FRIDAY -> Res.string.label_friday
        DayOfWeek.SATURDAY -> Res.string.label_saturday
        DayOfWeek.SUNDAY -> Res.string.label_sunday
        else -> Res.string.empty // Should not happen with standard DayOfWeek
    })
}