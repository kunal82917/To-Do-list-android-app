package com.example.to_do_listapp.data

import com.example.to_do_listapp.reminder.AlarmScheduler
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val alarmScheduler: AlarmScheduler
) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val activeTasks: Flow<List<Task>> = taskDao.getActiveTasks()
    val completedTasks: Flow<List<Task>> = taskDao.getCompletedTasks()
    val totalCount: Flow<Int> = taskDao.getTotalCount()
    val completedCount: Flow<Int> = taskDao.getCompletedCount()

    fun searchTasks(query: String): Flow<List<Task>> = taskDao.searchTasks(query)

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun insert(task: Task): Long {
        val id = taskDao.insertTask(task)
        val insertedTask = task.copy(id = id.toInt())
        if (!insertedTask.isCompleted && (insertedTask.isReminderSet || insertedTask.dueDate != null)) {
            alarmScheduler.schedule(insertedTask)
        }
        return id
    }

    suspend fun update(task: Task) {
        taskDao.updateTask(task)
        if (task.isCompleted) {
            alarmScheduler.cancel(task)
        } else if (task.isReminderSet || task.dueDate != null) {
            alarmScheduler.schedule(task)
        } else {
            alarmScheduler.cancel(task)
        }
    }

    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
        alarmScheduler.cancel(task)
    }

    suspend fun deleteCompletedTasks() {
        taskDao.deleteCompletedTasks()
    }
}
