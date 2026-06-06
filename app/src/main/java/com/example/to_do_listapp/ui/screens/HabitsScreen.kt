package com.example.to_do_listapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.to_do_listapp.data.Habit
import com.example.to_do_listapp.data.HabitGoalType
import com.example.to_do_listapp.ui.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HabitsScreen(habitViewModel: HabitViewModel, modifier: Modifier = Modifier) {
    val habits by habitViewModel.allHabits.collectAsState()
    val logs by habitViewModel.logsForSelectedDate.collectAsState()
    val selectedDate by habitViewModel.selectedDate.collectAsState()

    val dateFormat = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Date Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Habits for ${dateFormat.format(Date(selectedDate))}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (habits.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), modifier = Modifier.size(80.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("No habits yet!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Create a habit to start tracking.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(habits, key = { it.id }) { habit ->
                    val log = logs.find { it.habitId == habit.id }
                    HabitCard(
                        habit = habit,
                        isCompleted = log?.isCompleted ?: false,
                        isSkipped = log?.isSkipped ?: false,
                        completedAmount = log?.completedAmount ?: 0,
                        onToggle = { habitViewModel.toggleHabitCompletion(habit, log, selectedDate) },
                        onIncrement = { habitViewModel.incrementHabitProgress(habit, log, selectedDate) },
                        onDecrement = { habitViewModel.decrementHabitProgress(habit, log, selectedDate) },
                        onSkip = { habitViewModel.skipHabit(habit, log, selectedDate) },
                        onClick = { /* onClick is handled by DashboardScreen, but we need to pass it up */ }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitCard(
    habit: Habit,
    isCompleted: Boolean,
    isSkipped: Boolean,
    completedAmount: Int,
    onToggle: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onSkip: () -> Unit,
    onClick: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onToggle()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onSkip()
                    false
                }
                else -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.surfaceVariant
                else -> Color.Transparent
            }
            val icon = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Check
                SwipeToDismissBoxValue.EndToStart -> Icons.Default.Remove
                else -> Icons.Default.Check
            }
            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                else -> Alignment.CenterStart
            }
            val iconColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.onPrimaryContainer
                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> Color.Transparent
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
                }
            }
        },
        content = {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isSkipped) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isSkipped) 0.dp else 1.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (habit.goalType == HabitGoalType.BOOLEAN) {
                        Checkbox(
                            checked = isCompleted,
                            onCheckedChange = { onToggle() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = if (isSkipped) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary,
                                uncheckedColor = if (isSkipped) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    } else {
                        Row(modifier = Modifier.padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isSkipped) 0.5f else 1f), CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, "Decrement", modifier = Modifier.size(14.dp))
                            }
                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = if (isSkipped) 0.5f else 1f), CircleShape)
                            ) {
                                Icon(Icons.Default.Add, "Increment", tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = if (isSkipped) 0.5f else 1f), modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Spacer(Modifier.width(2.dp))

                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            habit.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Normal,
                                textDecoration = if (isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None
                            ),
                            color = if (isSkipped) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                        )
                        if (habit.description.isNotBlank()) {
                            Text(
                                habit.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isSkipped) 0.5f else 1f)
                            )
                        }
                    }

                    if (habit.goalType == HabitGoalType.NUMERIC) {
                        Text(
                            "$completedAmount / ${habit.goalAmount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSkipped) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    )
}
