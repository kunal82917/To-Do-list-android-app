package com.example.to_do_listapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_do_listapp.data.Task
import com.example.to_do_listapp.data.Habit
import com.example.to_do_listapp.ui.components.TaskCard
import com.example.to_do_listapp.ui.viewmodel.TaskViewModel
import com.example.to_do_listapp.ui.viewmodel.HabitViewModel

@Composable
fun EisenhowerMatrixScreen(
    viewModel: TaskViewModel,
    habitViewModel: HabitViewModel,
    onEditTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val allHabits by habitViewModel.allHabits.collectAsState()

    val urgentImportant = allTasks.filter { it.isUrgent && it.isImportant && !it.isCompleted }
    val notUrgentImportant = allTasks.filter { !it.isUrgent && it.isImportant && !it.isCompleted }
    val urgentNotImportant = allTasks.filter { it.isUrgent && !it.isImportant && !it.isCompleted }
    val notUrgentNotImportant = allTasks.filter { !it.isUrgent && !it.isImportant && !it.isCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(8.dp)
    ) {
        Row(modifier = Modifier.weight(1f)) {
            MatrixQuadrant(
                title = "Urgent & Important",
                color = Color(0xFFEF4444),
                tasks = urgentImportant,
                viewModel = viewModel,
                onEditTask = onEditTask,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            MatrixQuadrant(
                title = "Not Urgent & Important",
                color = Color(0xFF3B82F6),
                tasks = notUrgentImportant,
                habits = allHabits,
                viewModel = viewModel,
                onEditTask = onEditTask,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
        Row(modifier = Modifier.weight(1f)) {
            MatrixQuadrant(
                title = "Urgent & Unimportant",
                color = Color(0xFFF59E0B),
                tasks = urgentNotImportant,
                viewModel = viewModel,
                onEditTask = onEditTask,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            MatrixQuadrant(
                title = "Not Urgent & Unimportant",
                color = Color(0xFF6B7280),
                tasks = notUrgentNotImportant,
                viewModel = viewModel,
                onEditTask = onEditTask,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
fun MatrixQuadrant(
    title: String,
    color: Color,
    tasks: List<Task>,
    habits: List<Habit> = emptyList(),
    viewModel: TaskViewModel,
    onEditTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    val totalSize = tasks.size + habits.size
                    Text(
                        text = "$totalSize",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 0.5.dp)

            // Tasks List
            if (tasks.isEmpty() && habits.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tasks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(habits, key = { "habit_${it.id}" }) { habit ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(habit.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Spacer(Modifier.height(2.dp))
                                Text("Habit", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    items(tasks, key = { "task_${it.id}" }) { task ->
                        Card(
                            onClick = { onEditTask(task) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(task) }
                                )
                                Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                                    Text(
                                        task.title, 
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None
                                        ), 
                                        fontWeight = FontWeight.SemiBold, 
                                        maxLines = 2
                                    )
                                    if (task.dueDate != null) {
                                        Spacer(Modifier.height(2.dp))
                                        Text("Due: ${java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(java.util.Date(task.dueDate))}", 
                                             style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
