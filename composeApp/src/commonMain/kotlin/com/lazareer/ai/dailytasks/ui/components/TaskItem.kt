package com.lazareer.ai.dailytasks.ui.components

// -> The missing imports are here
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.presentation.TaskAction
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.button_mark_completed
import daily_tasks_ai.composeapp.generated.resources.button_mark_abandoned
import daily_tasks_ai.composeapp.generated.resources.button_edit
import daily_tasks_ai.composeapp.generated.resources.button_delete
import daily_tasks_ai.composeapp.generated.resources.restore_task
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun TaskItem(
    task: Task,
    onAction: (TaskAction) -> Unit,
    modifier: Modifier = Modifier
) {
    // State to manage the visibility of the dropdown menu
    var isMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority indicator
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 24.dp)
                    .background(getPriorityColor(task.priority), shape = MaterialTheme.shapes.small)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Task title
            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (task.status.isTerminal()) TextDecoration.LineThrough else null,
                color = when (task.status) {
                    TaskStatus.ABANDONED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    TaskStatus.COMPLETED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )

            // Menu button and the dropdown itself
            Box {
                IconButton(onClick = { isMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Task options"
                    )
                }

                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false }
                ) {
                    when (task.status) {
                        TaskStatus.IN_PROGRESS -> {
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.button_mark_completed)) },
                                onClick = {
                                    onAction(TaskAction.MARK_COMPLETED)
                                    isMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.button_mark_abandoned)) },
                                onClick = {
                                    onAction(TaskAction.MARK_ABANDONED)
                                    isMenuExpanded = false
                                }
                            )
                        }
                        TaskStatus.COMPLETED, TaskStatus.ABANDONED -> {
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.restore_task)) },
                                onClick = {
                                    onAction(TaskAction.RESTORE)
                                    isMenuExpanded = false
                                }
                            )
                        }
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.button_edit)) },
                        onClick = {
                            onAction(TaskAction.EDIT)
                            isMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.button_delete), color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            onAction(TaskAction.DELETE)
                            isMenuExpanded = false
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun getPriorityColor(priority: Int): Color {
    return when (priority) {
        0 -> Color.Green
        1 -> Color.Yellow
        2 -> Color.Red
        else -> Color.Gray
    }
}

@Preview
@Composable
private fun TaskItemPreview() {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp, alignment = Alignment.Top)
    ) {
        TaskItem(
            task = Task(
                id = "1",
                title = "Sample Task",
                status = TaskStatus.IN_PROGRESS,
                priority = 0,
                description = null,
                startDate = LocalDate(2023, 1, 1),
                endDate = null,
                lastModified = Clock.System.now().toString(),
            ),
            onAction = { },
        )
        TaskItem(
            task = Task(
                id = "1",
                title = "Sample Task",
                status = TaskStatus.COMPLETED,
                priority = 1,
                description = null,
                startDate = LocalDate(2023, 1, 1),
                endDate = null,
                lastModified = Clock.System.now().toString(),
            ),
            onAction = { },
        )
        TaskItem(
            task = Task(
                id = "1",
                title = "Sample Task",
                status = TaskStatus.ABANDONED,
                priority = 2,
                description = null,
                startDate = LocalDate(2023, 1, 1),
                endDate = null,
                lastModified = Clock.System.now().toString(),
            ),
            onAction = { },
        )
    }

}