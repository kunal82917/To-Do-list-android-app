package com.example.to_do_listapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HabitFrequencyType {
    DAILY_SPECIFIC_DAYS,
    WEEKLY_COUNT,
    INTERVAL_DAYS
}

enum class HabitGoalType {
    BOOLEAN,
    NUMERIC
}

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String = "",
    val frequencyType: HabitFrequencyType,
    val frequencyValue: String, // e.g. "1,3,5" for Mon/Wed/Fri, "3" for 3 times a week, "2" for every 2 days
    val goalType: HabitGoalType,
    val goalAmount: Int = 1, // 1 for boolean, N for numeric
    val startDate: Long,
    val goalDays: Int = 0, // 0 means forever
    val reminderTime: Long? = null
)

@Entity(tableName = "habit_logs")
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val date: Long, // Start of the day timestamp
    val completedAmount: Int = 0,
    val isCompleted: Boolean = false,
    val isSkipped: Boolean = false
)

fun isHabitOnDay(habit: Habit, dayTime: Long): Boolean {
    val startCal = java.util.Calendar.getInstance().apply { 
        timeInMillis = habit.startDate
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val startDayTime = startCal.timeInMillis
    
    val targetCal = java.util.Calendar.getInstance().apply {
        timeInMillis = dayTime
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val targetDayTime = targetCal.timeInMillis
    
    if (targetDayTime < startDayTime) return false

    if (habit.goalDays > 0) {
        val daysDiff = ((targetDayTime - startDayTime) / (1000 * 60 * 60 * 24)).toInt()
        if (daysDiff >= habit.goalDays) return false
    }

    return when (habit.frequencyType) {
        HabitFrequencyType.DAILY_SPECIFIC_DAYS -> {
            val dayOfWeek = targetCal.get(java.util.Calendar.DAY_OF_WEEK)
            val selectedDays = habit.frequencyValue.split(",").mapNotNull { it.toIntOrNull() }
            selectedDays.contains(dayOfWeek)
        }
        HabitFrequencyType.WEEKLY_COUNT -> {
            true
        }
        HabitFrequencyType.INTERVAL_DAYS -> {
            val interval = habit.frequencyValue.toIntOrNull() ?: 1
            val daysDiff = ((targetDayTime - startDayTime) / (1000 * 60 * 60 * 24)).toInt()
            daysDiff % interval == 0
        }
    }
}
