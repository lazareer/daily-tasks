package com.lazareer.ai.dailytasks.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.domain.model.Task
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun TaskItem(
    task: Task,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority indicator
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 24.dp)
                    .background(
                        color = getPriorityColor(task.priority),
                        shape = MaterialTheme.shapes.small
                    )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Checkbox for completion status
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { /* TODO: Implement task update logic */ }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Task title
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                color = if (task.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// Helper function to map priority to a color
@Composable
private fun getPriorityColor(priority: Int): Color {
    return when (priority) {
        0 -> Color.Green // Low
        1 -> Color.Yellow // Medium
        2 -> Color.Red // High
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
                isCompleted = false,
                priority = 0,
                description = null,
                startDate = LocalDate(2023, 1, 1),
                endDate = null
            ),
        )
        TaskItem(
            task = Task(
                id = "1",
                title = "Sample Task",
                isCompleted = true,
                priority = 1,
                description = null,
                startDate = LocalDate(2023, 1, 1),
                endDate = null
            ),
        )
        TaskItem(
            task = Task(
                id = "1",
                title = "Sample Task",
                isCompleted = true,
                priority = 2,
                description = null,
                startDate = LocalDate(2023, 1, 1),
                endDate = null
            ),
        )
    }

}