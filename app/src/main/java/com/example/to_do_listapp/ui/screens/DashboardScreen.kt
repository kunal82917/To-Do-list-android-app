package com.example.to_do_listapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_do_listapp.data.Task
import com.example.to_do_listapp.data.TaskPriority
import com.example.to_do_listapp.data.isHabitOnDay
import com.example.to_do_listapp.ui.components.AddEditTaskSheet
import com.example.to_do_listapp.ui.components.AddEditHabitSheet
import com.example.to_do_listapp.ui.components.TaskCard
import com.example.to_do_listapp.ui.screens.HabitCard
import com.example.to_do_listapp.ui.viewmodel.TaskViewModel
import com.example.to_do_listapp.ui.viewmodel.HabitViewModel
import com.example.to_do_listapp.ui.viewmodel.DateFilter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: TaskViewModel, habitViewModel: HabitViewModel, modifier: Modifier = Modifier) {
    val tasks by viewModel.filteredTasks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedPriority by viewModel.selectedPriority.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val completionStats by viewModel.completionStats.collectAsState()
    val overallStats by viewModel.overallStats.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    var showHabitBottomSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val habitSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var currentTab by remember { mutableStateOf(0) } // 0 = Tasks, 1 = Matrix, 2 = Calendar, 3 = Habits
    var preFilledDueDate by remember { mutableStateOf<Long?>(null) }
    var selectedDate by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val dateFilter by viewModel.dateFilter.collectAsState()

    val habits by habitViewModel.allHabits.collectAsState()
    val logs by habitViewModel.logsForSelectedDate.collectAsState()

    LaunchedEffect(currentTab, selectedDate) {
        if (currentTab == 0 || currentTab == 1 || currentTab == 3) {
            habitViewModel.setSelectedDate(System.currentTimeMillis())
        } else if (currentTab == 2) {
            habitViewModel.setSelectedDate(selectedDate)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                Spacer(Modifier.height(24.dp))
                Text("Filters", modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Inbox (All)") },
                    selected = dateFilter == DateFilter.INBOX,
                    onClick = {
                        viewModel.setDateFilter(DateFilter.INBOX)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Today") },
                    selected = dateFilter == DateFilter.TODAY,
                    onClick = {
                        viewModel.setDateFilter(DateFilter.TODAY)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Next 7 Days") },
                    selected = dateFilter == DateFilter.NEXT_7_DAYS,
                    onClick = {
                        viewModel.setDateFilter(DateFilter.NEXT_7_DAYS)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
        topBar = {
            if (currentTab == 0) {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("My Organizer", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                            Text("Plan your day, achieve your goals", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (currentTab == 3) {
                        showHabitBottomSheet = true
                    } else {
                        editingTask = null
                        preFilledDueDate = if (currentTab == 2) selectedDate else null
                        showBottomSheet = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Icon(Icons.Default.Add, if (currentTab == 3) "Add Habit" else "Add Task") }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Tasks") },
                    label = { Text("Tasks") }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Matrix") },
                    label = { Text("Matrix") }
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar") },
                    label = { Text("Calendar") }
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Habits") },
                    label = { Text("Habits") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (currentTab == 0) {
                // Search + Filters
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery, onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search tasks...") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                        ), singleLine = true
                    )

                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = selectedCategory == null, onClick = { viewModel.selectCategory(null) }, label = { Text("All") })
                        categories.forEach { cat ->
                            FilterChip(selected = selectedCategory == cat, onClick = { viewModel.selectCategory(cat) }, label = { Text(cat) })
                        }
                    }

                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = selectedPriority == null, onClick = { viewModel.selectPriority(null) }, label = { Text("All Priorities") })
                        TaskPriority.values().forEach { prio ->
                            FilterChip(selected = selectedPriority == prio, onClick = { viewModel.selectPriority(prio) }, label = { Text(prio.name) })
                        }
                    }
                }

                // Task List
                val todayHabits = if (dateFilter == DateFilter.TODAY || dateFilter == DateFilter.INBOX) {
                    habits.filter { isHabitOnDay(it, System.currentTimeMillis()) }
                } else emptyList()

                if (tasks.isEmpty() && todayHabits.isEmpty()) {
                    EmptyState(Modifier.weight(1f).fillMaxWidth())
                } else {
                    val groupedTasks = groupTasks(tasks)
                    LazyColumn(
                        Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (todayHabits.isNotEmpty()) {
                            item {
                                Text("Habits for Today", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp), color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                            }
                            items(todayHabits, key = { "habit_${it.id}" }) { habit ->
                                val log = logs.find { it.habitId == habit.id }
                                HabitCard(
                                    habit = habit,
                                    isCompleted = log?.isCompleted ?: false,
                                    completedAmount = log?.completedAmount ?: 0,
                                    onToggle = { habitViewModel.toggleHabitCompletion(habit, log, System.currentTimeMillis()) },
                                    onIncrement = { habitViewModel.incrementHabitProgress(habit, log, System.currentTimeMillis()) },
                                    onDecrement = { habitViewModel.decrementHabitProgress(habit, log, System.currentTimeMillis()) },
                                    onDelete = { habitViewModel.deleteHabit(habit) }
                                )
                            }
                        }

                        groupedTasks.forEach { (header, list) ->
                            item {
                                Text(header, style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp
                                ), color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                            }
                            items(list, key = { it.id }) { task ->
                                TaskCard(task = task,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                    onDelete = { viewModel.deleteTask(task) },
                                    onClick = { editingTask = task; preFilledDueDate = null; showBottomSheet = true }
                                )
                            }
                        }
                    }
                }
            } else if (currentTab == 1) {
                EisenhowerMatrixScreen(
                    viewModel = viewModel,
                    habitViewModel = habitViewModel,
                    onEditTask = { task ->
                        editingTask = task
                        preFilledDueDate = task.dueDate
                        showBottomSheet = true
                    },
                    modifier = Modifier.weight(1f)
                )
            } else if (currentTab == 2) {
                CalendarScreen(
                    viewModel = viewModel,
                    habitViewModel = habitViewModel,
                    selectedDate = selectedDate,
                    onSelectedDateChange = { selectedDate = it },
                    onEditTask = { task ->
                        editingTask = task
                        preFilledDueDate = task.dueDate
                        showBottomSheet = true
                    },
                    onAddTaskForDate = { date ->
                        editingTask = null
                        preFilledDueDate = date
                        showBottomSheet = true
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                HabitsScreen(
                    habitViewModel = habitViewModel,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            AddEditTaskSheet(
                taskToEdit = editingTask,
                preFilledDueDate = preFilledDueDate,
                onDismiss = { showBottomSheet = false },
                onSave = { title, description, notes, dueDate, priority, category, colorLabel, isReminderSet, reminderTime, repeatDays, subtasks, isUrgent, isImportant ->
                    if (editingTask == null) {
                        viewModel.addTask(title, description, notes, dueDate, priority, category, colorLabel, isReminderSet, reminderTime, repeatDays, subtasks, isUrgent, isImportant)
                    } else {
                        viewModel.updateTask(editingTask!!.copy(
                            title = title, description = description, notes = notes,
                            dueDate = dueDate, priority = priority, category = category,
                            colorLabel = colorLabel, isReminderSet = isReminderSet,
                            reminderTime = reminderTime, repeatDays = repeatDays, subtasks = subtasks,
                            isUrgent = isUrgent, isImportant = isImportant
                        ))
                    }
                    showBottomSheet = false
                }
            )
        }
    }

    if (showHabitBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHabitBottomSheet = false },
            sheetState = habitSheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            AddEditHabitSheet(
                onDismiss = { showHabitBottomSheet = false },
                onSave = { name, description, freqType, freqVal, goalType, goalAmt, startDate, goalDays, reminderTime ->
                    habitViewModel.addHabit(name, description, freqType, freqVal, goalType, goalAmt, startDate, goalDays, reminderTime)
                    showHabitBottomSheet = false
                }
            )
        }
    }
}


@Composable
fun EmptyState(modifier: Modifier = Modifier) {
    Column(modifier.padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), modifier = Modifier.size(80.dp))
        Spacer(Modifier.height(16.dp))
        Text("All caught up!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        Text("Create a task by tapping the + button.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), textAlign = TextAlign.Center)
    }
}

private fun groupTasks(tasks: List<Task>): List<Pair<String, List<Task>>> {
    val groups = mutableListOf<Pair<String, List<Task>>>()
    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val todayEnd = todayStart + 86_400_000L
    val tomorrowEnd = todayEnd + 86_400_000L

    val overdue = tasks.filter { it.dueDate != null && it.dueDate < todayStart && !it.isCompleted }
    val today = tasks.filter { it.dueDate != null && it.dueDate in todayStart until todayEnd }
    val tomorrow = tasks.filter { it.dueDate != null && it.dueDate in todayEnd until tomorrowEnd }
    val upcoming = tasks.filter { it.dueDate != null && it.dueDate >= tomorrowEnd }
    val someday = tasks.filter { it.dueDate == null }

    if (overdue.isNotEmpty()) groups.add("⚠ Overdue" to overdue)
    if (today.isNotEmpty()) groups.add("Today" to today)
    if (tomorrow.isNotEmpty()) groups.add("Tomorrow" to tomorrow)
    if (upcoming.isNotEmpty()) groups.add("Upcoming" to upcoming)
    if (someday.isNotEmpty()) groups.add("Someday" to someday)
    return groups
}
