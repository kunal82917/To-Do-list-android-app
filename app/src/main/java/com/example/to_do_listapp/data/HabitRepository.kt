package com.example.to_do_listapp.data

import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitDao: HabitDao) {
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()

    suspend fun insertHabit(habit: Habit) {
        habitDao.insertHabit(habit)
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
    }

    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit)
    }

    fun getHabitLogsForDate(date: Long): Flow<List<HabitLog>> {
        return habitDao.getHabitLogsForDate(date)
    }
    
    fun getHabitLogsForHabit(habitId: Int): Flow<List<HabitLog>> {
        return habitDao.getHabitLogsForHabit(habitId)
    }

    suspend fun insertHabitLog(log: HabitLog) {
        habitDao.insertHabitLog(log)
    }

    suspend fun updateHabitLog(log: HabitLog) {
        habitDao.updateHabitLog(log)
    }
}
