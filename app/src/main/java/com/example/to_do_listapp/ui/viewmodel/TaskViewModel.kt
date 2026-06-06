package com.example.to_do_listapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.to_do_listapp.data.Task
import com.example.to_do_listapp.data.TaskPriority
import com.example.to_do_listapp.data.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

enum class DateFilter {
    INBOX, TODAY, NEXT_7_DAYS
}

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _selectedPriority = MutableStateFlow<TaskPriority?>(null)
    val selectedPriority: StateFlow<TaskPriority?> = _selectedPriority.asStateFlow()

    private val _dateFilter = MutableStateFlow(DateFilter.INBOX)
    val dateFilter: StateFlow<DateFilter> = _dateFilter.asStateFlow()

    val allTasks: StateFlow<List<Task>> = repository.allTasks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val filteredTasks: StateFlow<List<Task>> = combine(
        repository.allTasks,
        _searchQuery,
        _selectedCategory,
        _selectedPriority,
        _dateFilter
    ) { tasks, query, category, priority, dateFilter ->
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val tomorrowStart = todayStart + 86_400_000L
        val next7DaysEnd = todayStart + (86_400_000L * 7)

        tasks.filter { task ->
            val matchesQuery = query.isEmpty() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true) ||
                    task.notes.contains(query, ignoreCase = true)
            val matchesCategory = category == null || task.category == category
            val matchesPriority = priority == null || task.priority == priority
            val matchesDate = when (dateFilter) {
                DateFilter.INBOX -> true
                DateFilter.TODAY -> task.dueDate != null && task.dueDate in todayStart until tomorrowStart
                DateFilter.NEXT_7_DAYS -> task.dueDate != null && task.dueDate in todayStart until next7DaysEnd
            }
            matchesQuery && matchesCategory && matchesPriority && matchesDate
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completionStats: StateFlow<Pair<Int, Int>> = repository.allTasks.map { tasks ->
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val tomorrow = today + 86_400_000L
        val todayTasks = tasks.filter { it.dueDate != null && it.dueDate in today until tomorrow }
        Pair(todayTasks.count { it.isCompleted }, todayTasks.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0, 0))

    val overallStats: StateFlow<Pair<Int, Int>> = combine(
        repository.completedCount,
        repository.totalCount
    ) { completed, total -> Pair(completed, total) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0, 0))

    val categories: StateFlow<List<String>> = repository.allTasks.map { tasks ->
        val defaults = mutableListOf("Work", "Personal", "Shopping", "Urgent", "Wellness")
        tasks.map { it.category }.distinct().filter { it.isNotBlank() }.forEach {
            if (!defaults.contains(it)) defaults.add(it)
        }
        defaults
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Work", "Personal", "Shopping", "Urgent", "Wellness"))

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun selectCategory(category: String?) { _selectedCategory.value = category }
    fun selectPriority(priority: TaskPriority?) { _selectedPriority.value = priority }
    fun setDateFilter(filter: DateFilter) { _dateFilter.value = filter }

    fun addTask(
        title: String, description: String, notes: String, dueDate: Long?,
        priority: TaskPriority, category: String, colorLabel: String,
        isReminderSet: Boolean, reminderTime: Long?,
        repeatDays: Int, subtasks: String,
        isUrgent: Boolean, isImportant: Boolean
    ) {
        viewModelScope.launch {
            repository.insert(Task(
                title = title, description = description, notes = notes,
                dueDate = dueDate, priority = priority, category = category,
                colorLabel = colorLabel, isCompleted = false,
                isReminderSet = isReminderSet,
                reminderTime = if (isReminderSet) reminderTime else null,
                repeatDays = repeatDays, subtasks = subtasks,
                isUrgent = isUrgent, isImportant = isImportant
            ))
        }
    }

    fun updateTask(task: Task) { viewModelScope.launch { repository.update(task) } }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch { 
            val newIsCompleted = !task.isCompleted
            repository.update(task.copy(isCompleted = newIsCompleted)) 
            if (newIsCompleted && task.repeatDays > 0 && task.dueDate != null) {
                val nextDueDate = task.dueDate + (task.repeatDays * 86_400_000L)
                repository.insert(task.copy(id = 0, isCompleted = false, dueDate = nextDueDate))
            }
        }
    }

    fun deleteTask(task: Task) { viewModelScope.launch { repository.delete(task) } }

    fun deleteCompletedTasks() { viewModelScope.launch { repository.deleteCompletedTasks() } }
}

class TaskViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
