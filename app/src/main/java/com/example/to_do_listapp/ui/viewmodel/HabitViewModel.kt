package com.example.to_do_listapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.to_do_listapp.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {
    val allHabits: StateFlow<List<Habit>> = repository.allHabits.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedDate = MutableStateFlow(getStartOfDay(System.currentTimeMillis()))
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    // Logs for the selected date
    val logsForSelectedDate = _selectedDate.flatMapLatest { date ->
        repository.getHabitLogsForDate(date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSelectedDate(date: Long) {
        _selectedDate.value = getStartOfDay(date)
    }

    fun addHabit(
        name: String, description: String, freqType: HabitFrequencyType, freqVal: String,
        goalType: HabitGoalType, goalAmt: Int, startDate: Long, goalDays: Int, reminderTime: Long?
    ) {
        viewModelScope.launch {
            repository.insertHabit(Habit(
                name = name, description = description, frequencyType = freqType,
                frequencyValue = freqVal, goalType = goalType, goalAmount = goalAmt,
                startDate = startDate, goalDays = goalDays, reminderTime = reminderTime
            ))
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch { repository.updateHabit(habit) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun toggleHabitCompletion(habit: Habit, log: HabitLog?, date: Long) {
        viewModelScope.launch {
            if (log == null) {
                // Create new log
                val newLog = HabitLog(
                    habitId = habit.id, date = date,
                    completedAmount = if (habit.goalType == HabitGoalType.BOOLEAN) 1 else 0,
                    isCompleted = habit.goalType == HabitGoalType.BOOLEAN
                )
                repository.insertHabitLog(newLog)
            } else {
                if (habit.goalType == HabitGoalType.BOOLEAN) {
                    repository.updateHabitLog(log.copy(
                        isCompleted = !log.isCompleted,
                        completedAmount = if (!log.isCompleted) 1 else 0
                    ))
                }
            }
        }
    }

    fun incrementHabitProgress(habit: Habit, log: HabitLog?, date: Long) {
        viewModelScope.launch {
            if (habit.goalType == HabitGoalType.NUMERIC) {
                if (log == null) {
                    val newAmt = 1
                    repository.insertHabitLog(HabitLog(
                        habitId = habit.id, date = date,
                        completedAmount = newAmt,
                        isCompleted = newAmt >= habit.goalAmount
                    ))
                } else {
                    val newAmt = log.completedAmount + 1
                    repository.updateHabitLog(log.copy(
                        completedAmount = newAmt,
                        isCompleted = newAmt >= habit.goalAmount
                    ))
                }
            }
        }
    }
    
    fun decrementHabitProgress(habit: Habit, log: HabitLog?, date: Long) {
        viewModelScope.launch {
            if (habit.goalType == HabitGoalType.NUMERIC && log != null && log.completedAmount > 0) {
                val newAmt = log.completedAmount - 1
                repository.updateHabitLog(log.copy(
                    completedAmount = newAmt,
                    isCompleted = newAmt >= habit.goalAmount
                ))
            }
        }
    }

    private fun getStartOfDay(time: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = time
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

class HabitViewModelFactory(private val repository: HabitRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
