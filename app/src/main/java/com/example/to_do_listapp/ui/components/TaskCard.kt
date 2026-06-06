package com.example.to_do_listapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.to_do_listapp.data.Task
import com.example.to_do_listapp.data.TaskPriority
import com.example.to_do_listapp.ui.theme.PriorityHigh
import com.example.to_do_listapp.ui.theme.PriorityLow
import com.example.to_do_listapp.ui.theme.PriorityMedium
import java.text.SimpleDateFormat
import java.util.*

fun getColorForLabel(label: String): Color = when (label) {
    "red" -> Color(0xFFEF4444)
    "green" -> Color(0xFF10B981)
    "blue" -> Color(0xFF3B82F6)
    "orange" -> Color(0xFFF59E0B)
    "pink" -> Color(0xFFEC4899)
    "cyan" -> Color(0xFF06B6D4)
    else -> Color(0xFF6366F1)
}

@Composable
fun TaskCard(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (task.priority) {
        TaskPriority.HIGH -> PriorityHigh
        TaskPriority.MEDIUM -> PriorityMedium
        TaskPriority.LOW -> PriorityLow
    }
    val labelColor = getColorForLabel(task.colorLabel)
    val cardAlpha = if (task.isCompleted) 0.6f else 1.0f
    val subtasksList = task.subtasks.split("|").filter { it.isNotBlank() }

    ElevatedCard(
        modifier = modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = cardAlpha)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Color + Priority stripe
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(4.dp).height(20.dp).clip(RoundedCornerShape(2.dp)).background(labelColor))
                Spacer(Modifier.height(2.dp))
                Box(Modifier.width(4.dp).height(20.dp).clip(RoundedCornerShape(2.dp)).background(priorityColor))
            }

            Spacer(Modifier.width(12.dp))

            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )

            Spacer(Modifier.width(8.dp))

            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (task.description.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(task.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (subtasksList.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text("${subtasksList.size} subtask(s)", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                }

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Category
                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text(task.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    // Due Date
                    task.dueDate?.let { dueDate ->
                        Text(formatDate(dueDate), style = MaterialTheme.typography.labelSmall,
                            color = if (dueDate < System.currentTimeMillis() && !task.isCompleted) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    // Reminder
                    if (task.isReminderSet && task.reminderTime != null && !task.isCompleted) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Default.Notifications, "Reminder", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                            Text(formatTime(task.reminderTime), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    // Repeat
                    if (task.repeatDays > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Default.Repeat, "Repeat", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                            Text("Every ${task.repeatDays} day(s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete task", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = Calendar.getInstance()
    val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    return when {
        isSameDay(cal, today) -> "Today"
        isSameDay(cal, tomorrow) -> "Tomorrow"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))

private fun isSameDay(c1: Calendar, c2: Calendar): Boolean =
    c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
