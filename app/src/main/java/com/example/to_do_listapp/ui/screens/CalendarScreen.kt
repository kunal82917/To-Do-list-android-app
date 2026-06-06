package com.example.to_do_listapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_do_listapp.data.Task
import com.example.to_do_listapp.data.Habit
import com.example.to_do_listapp.ui.components.TaskCard
import com.example.to_do_listapp.ui.viewmodel.TaskViewModel
import com.example.to_do_listapp.ui.viewmodel.HabitViewModel
import com.example.to_do_listapp.data.isHabitOnDay
import java.text.SimpleDateFormat
import java.util.*

enum class CalendarViewMode(val displayName: String) {
    MONTH("Month"),
    WEEK("Week"),
    THREE_DAY("3-Day"),
    DAY("Day")
}

@Composable
fun CalendarScreen(
    viewModel: TaskViewModel,
    habitViewModel: HabitViewModel,
    selectedDate: Long,
    onSelectedDateChange: (Long) -> Unit,
    onEditTask: (Task) -> Unit,
    onEditHabit: (Habit) -> Unit,
    onAddTaskForDate: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val allHabits by habitViewModel.allHabits.collectAsState()
    val logs by habitViewModel.logsForSelectedDate.collectAsState()
    
    // Calendar state (current selected month/year)
    var currentMonthCalendar by remember { mutableStateOf(Calendar.getInstance().apply { timeInMillis = selectedDate }) }
    var viewMode by remember { mutableStateOf(CalendarViewMode.MONTH) }

    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val dayOfMonthFormat = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()) }

    // Re-calculate dates based on view mode
    val datesToRender = remember(currentMonthCalendar, selectedDate, viewMode) {
        when (viewMode) {
            CalendarViewMode.MONTH -> getDaysOfMonth(currentMonthCalendar)
            CalendarViewMode.WEEK -> getDaysOfWeek(selectedDate)
            CalendarViewMode.THREE_DAY -> getDaysOfThreeDay(selectedDate)
            CalendarViewMode.DAY -> getDaysOfDay(selectedDate)
        }
    }

    var dragAccumulator by remember { mutableStateOf(0f) }

    fun navigateBackward() {
        if (viewMode == CalendarViewMode.MONTH) {
            val newCal = Calendar.getInstance().apply {
                timeInMillis = currentMonthCalendar.timeInMillis
                add(Calendar.MONTH, -1)
            }
            currentMonthCalendar = newCal
        } else {
            val amountToSubtract = when (viewMode) {
                CalendarViewMode.WEEK -> 7
                CalendarViewMode.THREE_DAY -> 3
                CalendarViewMode.DAY -> 1
                else -> 0
            }
            val newSelected = Calendar.getInstance().apply {
                timeInMillis = selectedDate
                add(Calendar.DAY_OF_YEAR, -amountToSubtract)
            }
            onSelectedDateChange(newSelected.timeInMillis)
            currentMonthCalendar = newSelected
        }
    }

    fun navigateForward() {
        if (viewMode == CalendarViewMode.MONTH) {
            val newCal = Calendar.getInstance().apply {
                timeInMillis = currentMonthCalendar.timeInMillis
                add(Calendar.MONTH, 1)
            }
            currentMonthCalendar = newCal
        } else {
            val amountToAdd = when (viewMode) {
                CalendarViewMode.WEEK -> 7
                CalendarViewMode.THREE_DAY -> 3
                CalendarViewMode.DAY -> 1
                else -> 0
            }
            val newSelected = Calendar.getInstance().apply {
                timeInMillis = selectedDate
                add(Calendar.DAY_OF_YEAR, amountToAdd)
            }
            onSelectedDateChange(newSelected.timeInMillis)
            currentMonthCalendar = newSelected
        }
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxWidth().pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragAccumulator > 50) {
                            navigateBackward()
                        } else if (dragAccumulator < -50) {
                            navigateForward()
                        }
                        dragAccumulator = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumulator += dragAmount
                    }
                )
            }
        ) {
            // Calendar header (Month selection)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val titleText = if (viewMode == CalendarViewMode.MONTH || viewMode == CalendarViewMode.WEEK) {
                    monthYearFormat.format(currentMonthCalendar.time)
                } else {
                    monthYearFormat.format(Date(selectedDate))
                }
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                var expanded by remember { mutableStateOf(false) }
                Box {
                    TextButton(onClick = { expanded = true }) {
                        Text(viewMode.displayName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select View Mode", modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        CalendarViewMode.values().forEach { mode ->
                            DropdownMenuItem(
                                text = { 
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (viewMode == mode) FontWeight.Bold else FontWeight.Normal,
                                        color = if (viewMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    ) 
                                },
                                onClick = {
                                    viewMode = mode
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

        // Calendar Grid
        if (viewMode != CalendarViewMode.DAY) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        if (viewMode == CalendarViewMode.MONTH || viewMode == CalendarViewMode.WEEK) {
                            val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                            daysOfWeek.forEach { day ->
                                Text(
                                    text = day,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        } else if (viewMode == CalendarViewMode.THREE_DAY) {
                            datesToRender.forEach { dateCalendar ->
                                if (dateCalendar != null) {
                                    val dayStr = SimpleDateFormat("EEE", Locale.getDefault()).format(dateCalendar.time)
                                    Text(
                                        text = dayStr,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(8.dp))

                    val columns = if (viewMode == CalendarViewMode.THREE_DAY) 3 else 7
                    val rows = datesToRender.chunked(columns)
                    rows.forEach { rowDates ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowDates.forEach { dateCalendar ->
                                if (dateCalendar == null) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val dayTime = dateCalendar.timeInMillis
                                    val isSelected = isSameDay(dayTime, selectedDate)
                                    val isToday = isSameDay(dayTime, System.currentTimeMillis())
                                    
                                    val dailyTasks = allTasks.filter { task ->
                                        isTaskOnDay(task, dayTime)
                                    }
                                    val dailyHabits = allHabits.filter { habit ->
                                        isHabitOnDay(habit, dayTime)
                                    }
                                    val taskCount = dailyTasks.size + dailyHabits.size

                                    // For 3-Day view, boxes would be too large if aspectRatio(1f) is used, so we limit height
                                    val boxModifier = if (viewMode == CalendarViewMode.THREE_DAY) {
                                        Modifier.weight(1f).height(60.dp)
                                    } else {
                                        Modifier.weight(1f).aspectRatio(1f)
                                    }

                                    Box(
                                        modifier = boxModifier
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                                color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                onSelectedDateChange(dayTime)
                                                currentMonthCalendar = Calendar.getInstance().apply { timeInMillis = dayTime }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dateCalendar.get(Calendar.DAY_OF_MONTH).toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    isToday -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            
                                            if (taskCount > 0) {
                                                Spacer(Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.primary
                                                        )
                                                )
                                            } else {
                                                Spacer(Modifier.height(8.dp))
                                            }
                                        }
                                        
                                        if (taskCount > 1) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp),
                                                contentAlignment = Alignment.TopEnd
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.secondary
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = taskCount.toString(),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                                                else MaterialTheme.colorScheme.onSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (rowDates.size < columns) {
                                val paddingCount = columns - rowDates.size
                                repeat(paddingCount) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        
        // End of swipeable area
        }

        // Selected Day Tasks Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayOfMonthFormat.format(Date(selectedDate)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            val selectedDateTasks = allTasks.filter { isTaskOnDay(it, selectedDate) }
            val selectedDateHabits = allHabits.filter { isHabitOnDay(it, selectedDate) }
            val totalItems = selectedDateTasks.size + selectedDateHabits.size
            if (totalItems > 0) {
                Text(
                    text = "$totalItems item(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // List of tasks for selected day
        val selectedDateTasks = allTasks.filter { isTaskOnDay(it, selectedDate) }
        val selectedDateHabits = allHabits.filter { isHabitOnDay(it, selectedDate) }
        
        if (selectedDateTasks.isEmpty() && selectedDateHabits.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "No tasks",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "No items scheduled",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Plan your day by adding tasks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onAddTaskForDate(selectedDate) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Schedule Task")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedDateHabits.isNotEmpty()) {
                    items(selectedDateHabits, key = { "habit_${it.id}" }) { habit ->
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
                            onClick = { onEditHabit(habit) }
                        )
                    }
                }
                
                if (selectedDateTasks.isNotEmpty()) {
                    items(selectedDateTasks, key = { "task_${it.id}" }) { task ->
                        TaskCard(
                            task = task,
                            onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                            onClick = { onEditTask(task) }
                        )
                    }
                }
            }
        }
    }
}

// Helpers
private fun getDaysOfMonth(monthCal: Calendar): List<Calendar?> {
    val cal = Calendar.getInstance().apply {
        timeInMillis = monthCal.timeInMillis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1 (Sun) to 7 (Sat)
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val days = mutableListOf<Calendar?>()
    
    // Add null elements for days before the first day of the week
    for (i in 1 until firstDayOfWeek) {
        days.add(null)
    }
    
    // Add days of the month
    for (i in 1..maxDays) {
        val dayCal = Calendar.getInstance().apply {
            timeInMillis = cal.timeInMillis
            set(Calendar.DAY_OF_MONTH, i)
        }
        days.add(dayCal)
    }
    
    return days
}

private fun getDaysOfWeek(selectedDate: Long): List<Calendar?> {
    val cal = Calendar.getInstance().apply { timeInMillis = selectedDate }
    cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
    val days = mutableListOf<Calendar?>()
    for (i in 0..6) {
        val dayCal = Calendar.getInstance().apply {
            timeInMillis = cal.timeInMillis
            add(Calendar.DAY_OF_YEAR, i)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        days.add(dayCal)
    }
    return days
}

private fun getDaysOfThreeDay(selectedDate: Long): List<Calendar?> {
    val days = mutableListOf<Calendar?>()
    for (i in 0..2) {
        val dayCal = Calendar.getInstance().apply {
            timeInMillis = selectedDate
            add(Calendar.DAY_OF_YEAR, i)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        days.add(dayCal)
    }
    return days
}

private fun getDaysOfDay(selectedDate: Long): List<Calendar?> {
    return listOf(Calendar.getInstance().apply { 
        timeInMillis = selectedDate
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    })
}

private fun isSameDay(t1: Long, t2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun isTaskOnDay(task: Task, dayTime: Long): Boolean {
    if (task.dueDate == null) return false
    if (isSameDay(task.dueDate, dayTime)) return true
    
    // Check if it's a future occurrence
    if (task.repeatDays > 0) {
        val calTask = Calendar.getInstance().apply { timeInMillis = task.dueDate }
        val calDay = Calendar.getInstance().apply { timeInMillis = dayTime }
        
        calTask.set(Calendar.HOUR_OF_DAY, 0)
        calTask.set(Calendar.MINUTE, 0)
        calTask.set(Calendar.SECOND, 0)
        calTask.set(Calendar.MILLISECOND, 0)
        
        calDay.set(Calendar.HOUR_OF_DAY, 0)
        calDay.set(Calendar.MINUTE, 0)
        calDay.set(Calendar.SECOND, 0)
        calDay.set(Calendar.MILLISECOND, 0)
        
        val diffPureMillis = calDay.timeInMillis - calTask.timeInMillis
        if (diffPureMillis > 0) {
            val pureDays = Math.round(diffPureMillis / 86_400_000.0).toInt()
            return pureDays % task.repeatDays == 0
        }
    }
    return false
}
